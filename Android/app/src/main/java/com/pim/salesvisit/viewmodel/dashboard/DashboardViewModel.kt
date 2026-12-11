package com.pim.salesvisit.viewmodel.dashboard

import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.FeatureViewModel

import android.app.Application
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class DashboardViewModel(application: Application) : FeatureViewModel(application) {
    private companion object {
        const val CACHE_TTL_MS = 60_000L
    }

    fun loadDashboard(forceRefresh: Boolean = false) {
        update { it.copy(page = AppPage.DASHBOARD) }
        val cachedAt = AppStateStore.state.value.dashboardCachedAtMs
        if (!forceRefresh && cachedAt > 0 && System.currentTimeMillis() - cachedAt < CACHE_TTL_MS) return
        request(allowConcurrent = true) { loadDashboardData() }
    }

    fun refreshDashboard() = loadDashboard(forceRefresh = true)

    fun backToDashboard() = loadDashboard()

    fun openDashboard() = loadDashboard()

    fun openProfile() = update { it.copy(page = AppPage.PROFILE) }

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
