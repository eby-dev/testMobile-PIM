package com.pim.salesvisit.viewmodel.visit

import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.FeatureViewModel

import android.app.Application
import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.data.dto.visit.CancelVisitRequest
import com.pim.salesvisit.data.dto.visit.CheckInRequest
import com.pim.salesvisit.data.dto.visit.CoordinatesRequest
import com.pim.salesvisit.data.dto.visit.SaveVisitProductsRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class VisitViewModel(application: Application) : FeatureViewModel(application) {
    private companion object {
        const val CACHE_TTL_MS = 60_000L
    }

    private var historyRequestId = 0

    fun startVisit(customer: CustomerDto, latitude: Double, longitude: Double) = request {
        val visit = api.checkIn(CheckInRequest(customer.id, latitude, longitude)).data
        val products = AppStateStore.state.value.products.ifEmpty { api.products().data }
        update {
            it.copy(
                page = AppPage.ACTIVE_VISIT,
                activeVisit = visit,
                products = products,
                visitCachedAtMs = 0,
                dashboardCachedAtMs = 0,
                message = "Check-in berhasil.",
            )
        }
    }

    fun openActiveVisit() = request {
        val (visit, products) = coroutineScope {
            val visitRequest = async { api.activeVisit().data }
            val cachedProducts = AppStateStore.state.value.products
            val productRequest = async { cachedProducts.ifEmpty { api.products().data } }
            visitRequest.await() to productRequest.await()
        }
        update { it.copy(page = AppPage.ACTIVE_VISIT, activeVisit = visit, products = products) }
    }

    fun saveVisitProducts(competitorText: String, productIds: List<Long>, competitorConfirmed: Boolean, pimConfirmed: Boolean, onSaved: (() -> Unit)? = null) = request {
        val visit = AppStateStore.state.value.activeVisit ?: return@request
        val names = competitorText.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val saved = api.saveProducts(visit.id, SaveVisitProductsRequest(competitorConfirmed, names, pimConfirmed, productIds)).data
        update { it.copy(activeVisit = saved, visitCachedAtMs = 0, message = "Informasi produk tersimpan.") }
        onSaved?.invoke()
    }

    fun checkout(latitude: Double, longitude: Double) = request {
        val visit = AppStateStore.state.value.activeVisit ?: return@request
        api.checkOut(visit.id, CoordinatesRequest(latitude, longitude))
        update { it.copy(activeVisit = null, page = AppPage.DASHBOARD, visitCachedAtMs = 0, message = "Check-out berhasil.") }
        loadDashboardData()
    }

    fun cancelVisit(reason: String) = request {
        val visit = AppStateStore.state.value.activeVisit ?: return@request
        api.cancel(visit.id, CancelVisitRequest(reason.trim()))
        update { it.copy(activeVisit = null, page = AppPage.DASHBOARD, visitCachedAtMs = 0, message = "Kunjungan dibatalkan.") }
        loadDashboardData()
    }

    fun openHistory(forceRefresh: Boolean = false) {
        val cachedState = AppStateStore.state.value
        val hasCache = cachedState.visitCurrentPage > 0
        val cacheIsFresh = hasCache && System.currentTimeMillis() - cachedState.visitCachedAtMs < CACHE_TTL_MS
        val requestId = ++historyRequestId
        update { state ->
            if (hasCache) state.copy(page = AppPage.HISTORY)
            else state.copy(
                page = AppPage.HISTORY,
                visitCurrentPage = 0,
                visitLastPage = 1,
                visitCachedAtMs = 0,
                visits = emptyList(),
            )
        }
        if (cacheIsFresh && !forceRefresh) return
        request(allowConcurrent = true) {
            val result = api.visits(1)
            if (requestId != historyRequestId) return@request
            update {
                if (it.page != AppPage.HISTORY) it else it.copy(
                    visits = result.data,
                    visitCurrentPage = result.current_page ?: 1,
                    visitLastPage = result.last_page ?: 1,
                    visitCachedAtMs = System.currentTimeMillis(),
                )
            }
        }
    }

    fun refreshHistory() = openHistory(forceRefresh = true)

    fun loadMoreHistory() {
        val state = AppStateStore.state.value
        if (state.visitCurrentPage >= state.visitLastPage) return
        val page = state.visitCurrentPage + 1
        val requestId = historyRequestId
        request {
            val result = api.visits(page)
            update {
                if (requestId != historyRequestId || it.page != AppPage.HISTORY) it
                else it.copy(
                    visits = (it.visits + result.data).distinctBy { visit -> visit.id },
                    visitCurrentPage = result.current_page ?: page,
                    visitLastPage = result.last_page ?: it.visitLastPage,
                    visitCachedAtMs = System.currentTimeMillis(),
                )
            }
        }
    }

    fun showVisit(visit: com.pim.salesvisit.data.dto.visit.VisitDto) = update {
        it.copy(page = AppPage.VISIT_DETAIL, selectedVisit = visit)
    }

    private suspend fun loadDashboardData() = coroutineScope {
        val activeVisit = async { api.activeVisit().data }
        val visits = async { api.visits() }
        val active = activeVisit.await()
        val history = visits.await()
        val now = System.currentTimeMillis()
        update {
            it.copy(
                activeVisit = active,
                visits = history.data,
                visitCurrentPage = history.current_page ?: 1,
                visitLastPage = history.last_page ?: 1,
                visitCachedAtMs = now,
                dashboardCachedAtMs = now,
            )
        }
    }
}
