package com.pim.salesvisit.viewmodel

import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.data.dto.product.ProductDto
import com.pim.salesvisit.data.dto.visit.VisitDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppPage { LOGIN, DASHBOARD, CUSTOMERS, CUSTOMER_DETAIL, CUSTOMER_FORM, ACTIVE_VISIT, HISTORY, VISIT_DETAIL, PROFILE }

data class AppState(
    val page: AppPage = AppPage.LOGIN,
    val loading: Boolean = false,
    val message: String? = null,
    val userName: String = "",
    val customers: List<CustomerDto> = emptyList(),
    val customerSearch: String = "",
    val customerCurrentPage: Int = 0,
    val customerLastPage: Int = 1,
    val customerCachedAtMs: Long = 0,
    val selectedCustomer: CustomerDto? = null,
    val editingCustomer: CustomerDto? = null,
    val products: List<ProductDto> = emptyList(),
    val activeVisit: VisitDto? = null,
    val visits: List<VisitDto> = emptyList(),
    val visitCurrentPage: Int = 0,
    val visitLastPage: Int = 1,
    val visitCachedAtMs: Long = 0,
    val dashboardCachedAtMs: Long = 0,
    val selectedVisit: VisitDto? = null,
)

/** Shared screen state; feature ViewModels own the operations that update it. */
object AppStateStore {
    private val mutableState = MutableStateFlow(AppState())
    private var pendingRequests = 0
    val state = mutableState.asStateFlow()

    fun update(transform: (AppState) -> AppState) {
        mutableState.value = transform(mutableState.value)
    }

    @Synchronized
    fun beginRequest() {
        pendingRequests++
        update { it.copy(loading = true, message = null) }
    }

    @Synchronized
    fun endRequest() {
        pendingRequests = (pendingRequests - 1).coerceAtLeast(0)
        update { it.copy(loading = pendingRequests > 0) }
    }
}
