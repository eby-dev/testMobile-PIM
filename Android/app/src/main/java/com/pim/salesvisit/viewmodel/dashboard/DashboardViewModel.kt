package com.pim.salesvisit.viewmodel.dashboard

import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.FeatureViewModel

import android.app.Application

class DashboardViewModel(application: Application) : FeatureViewModel(application) {
    fun loadDashboard() {
        update { it.copy(page = AppPage.DASHBOARD) }
        request(allowConcurrent = true) { loadDashboardData() }
    }

    fun backToDashboard() = loadDashboard()

    fun openDashboard() = loadDashboard()

    fun openProfile() = update { it.copy(page = AppPage.PROFILE) }

    private suspend fun loadDashboardData() {
        val active = api.activeVisit().data
        val visits = api.visits().data
        update { it.copy(activeVisit = active, visits = visits) }
    }
}
