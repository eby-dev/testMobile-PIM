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

class VisitViewModel(application: Application) : FeatureViewModel(application) {
    private var historyRequestId = 0

    fun startVisit(customer: CustomerDto, latitude: Double, longitude: Double) = request {
        val visit = api.checkIn(CheckInRequest(customer.id, latitude, longitude)).data
        val products = api.products().data
        update { it.copy(page = AppPage.ACTIVE_VISIT, activeVisit = visit, products = products, message = "Check-in berhasil.") }
    }

    fun openActiveVisit() = request {
        val visit = api.activeVisit().data
        val products = api.products().data
        update { it.copy(page = AppPage.ACTIVE_VISIT, activeVisit = visit, products = products) }
    }

    fun saveVisitProducts(competitorText: String, productIds: List<Long>, competitorConfirmed: Boolean, pimConfirmed: Boolean, onSaved: (() -> Unit)? = null) = request {
        val visit = AppStateStore.state.value.activeVisit ?: return@request
        val names = competitorText.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val saved = api.saveProducts(visit.id, SaveVisitProductsRequest(competitorConfirmed, names, pimConfirmed, productIds)).data
        update { it.copy(activeVisit = saved, message = "Informasi produk tersimpan.") }
        onSaved?.invoke()
    }

    fun checkout(latitude: Double, longitude: Double) = request {
        val visit = AppStateStore.state.value.activeVisit ?: return@request
        api.checkOut(visit.id, CoordinatesRequest(latitude, longitude))
        update { it.copy(activeVisit = null, page = AppPage.DASHBOARD, message = "Check-out berhasil.") }
        loadDashboardData()
    }

    fun cancelVisit(reason: String) = request {
        val visit = AppStateStore.state.value.activeVisit ?: return@request
        api.cancel(visit.id, CancelVisitRequest(reason.trim()))
        update { it.copy(activeVisit = null, page = AppPage.DASHBOARD, message = "Kunjungan dibatalkan.") }
        loadDashboardData()
    }

    fun openHistory() {
        val requestId = ++historyRequestId
        update {
            it.copy(
                page = AppPage.HISTORY,
                visitCurrentPage = 0,
                visitLastPage = 1,
                visits = emptyList(),
            )
        }
        request(allowConcurrent = true) {
            val result = api.visits(1)
            if (requestId != historyRequestId) return@request
            update {
                if (it.page != AppPage.HISTORY) it else it.copy(
                    visits = result.data,
                    visitCurrentPage = result.current_page ?: 1,
                    visitLastPage = result.last_page ?: 1,
                )
            }
        }
    }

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
                )
            }
        }
    }

    fun showVisit(visit: com.pim.salesvisit.data.dto.visit.VisitDto) = request {
        val fullVisit = api.visit(visit.id).data
        update { it.copy(page = AppPage.VISIT_DETAIL, selectedVisit = fullVisit) }
    }

    private suspend fun loadDashboardData() {
        val active = api.activeVisit().data
        val visits = api.visits().data
        update { it.copy(activeVisit = active, visits = visits) }
    }
}
