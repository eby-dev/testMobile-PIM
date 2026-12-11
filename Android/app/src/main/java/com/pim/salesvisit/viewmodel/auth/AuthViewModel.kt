package com.pim.salesvisit.viewmodel.auth

import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.FeatureViewModel

import android.app.Application
import com.pim.salesvisit.data.dto.auth.LoginRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class AuthViewModel(application: Application) : FeatureViewModel(application) {
    fun login(email: String, password: String) = request {
        val result = api.login(LoginRequest(email.trim(), password))
        tokenStore.token = result.token
        tokenStore.userName = result.user.name
        update { it.copy(page = AppPage.DASHBOARD, userName = result.user.name, message = result.message) }
        loadDashboardData()
    }

    fun logout() = request {
        // Attempt server revocation with the current token, then always clear
        // the local session even if the token has expired or the request fails.
        runCatching { api.logout() }
        tokenStore.token = null
        tokenStore.userName = null
        update { AppState(page = AppPage.LOGIN, message = "Logout berhasil.") }
    }

    fun initialize() {
        val name = tokenStore.userName.orEmpty()
        update { it.copy(page = if (tokenStore.token.isNullOrBlank()) AppPage.LOGIN else AppPage.DASHBOARD, userName = name) }
        if (!tokenStore.token.isNullOrBlank()) request { loadDashboardData() }
    }

    private suspend fun loadDashboardData() = coroutineScope {
        val activeVisit = async { api.activeVisit().data }
        val visits = async { api.visits() }
        val active = activeVisit.await()
        val history = visits.await()
        val now = System.currentTimeMillis()
        update {
            it.copy(
                page = AppPage.DASHBOARD,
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
