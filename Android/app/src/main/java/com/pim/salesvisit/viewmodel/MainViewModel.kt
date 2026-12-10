package com.pim.salesvisit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParser
import com.pim.salesvisit.data.remote.ApiClient
import com.pim.salesvisit.data.dto.visit.CancelVisitRequest
import com.pim.salesvisit.data.dto.visit.CheckInRequest
import com.pim.salesvisit.data.dto.visit.CoordinatesRequest
import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.data.dto.auth.LoginRequest
import com.pim.salesvisit.data.dto.visit.SaveVisitProductsRequest
import com.pim.salesvisit.data.remote.TokenStore
import com.pim.salesvisit.data.dto.visit.VisitDto
import com.pim.salesvisit.data.remote.asPhotoPart
import com.pim.salesvisit.data.remote.asTextPart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.File

enum class AppPage { LOGIN, DASHBOARD, CUSTOMERS, CUSTOMER_DETAIL, CUSTOMER_FORM, ACTIVE_VISIT, HISTORY, VISIT_DETAIL, PROFILE }

data class AppState(
    val page: AppPage = AppPage.LOGIN,
    val loading: Boolean = false,
    val message: String? = null,
    val userName: String = "",
    val customers: List<CustomerDto> = emptyList(),
    val selectedCustomer: CustomerDto? = null,
    val editingCustomer: CustomerDto? = null,
    val products: List<com.pim.salesvisit.data.dto.product.ProductDto> = emptyList(),
    val activeVisit: VisitDto? = null,
    val visits: List<VisitDto> = emptyList(),
    val selectedVisit: VisitDto? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val api = ApiClient.create(application)
    private val tokenStore = TokenStore(application)
    private val mutableState = MutableStateFlow(
        AppState(
            page = if (tokenStore.token.isNullOrBlank()) AppPage.LOGIN else AppPage.DASHBOARD,
            userName = tokenStore.userName.orEmpty(),
        ),
    )
    val state: StateFlow<AppState> = mutableState.asStateFlow()

    fun initialize() {
        if (!tokenStore.token.isNullOrBlank()) loadDashboard()
    }

    fun login(email: String, password: String) = request {
        val result = api.login(LoginRequest(email.trim(), password))
        tokenStore.token = result.token
        tokenStore.userName = result.user.name
        update { it.copy(page = AppPage.DASHBOARD, userName = result.user.name, message = result.message) }
        loadDashboardData()
    }

    fun logout() = request {
        // Invalidate the local session first so logout still works when the
        // server rejects an expired or revoked token.
        runCatching { api.logout() }
        clearSession("Logout berhasil.")
    }

    fun loadDashboard() = request { loadDashboardData() }

    private suspend fun loadDashboardData() {
        val active = api.activeVisit().data
        val visits = api.visits().data
        update { it.copy(page = AppPage.DASHBOARD, activeVisit = active, visits = visits) }
    }

    fun openCustomers(search: String = "") = request {
        val customers = api.customers(search).data
        update { it.copy(page = AppPage.CUSTOMERS, customers = customers) }
    }

    fun searchCustomers(search: String) = request {
        val customers = api.customers(search).data
        update { it.copy(customers = customers, page = AppPage.CUSTOMERS) }
    }

    fun showCustomer(customer: CustomerDto) = request {
        val selected = api.customer(customer.id).data
        update { it.copy(page = AppPage.CUSTOMER_DETAIL, selectedCustomer = selected) }
    }

    fun newCustomer() = update { it.copy(page = AppPage.CUSTOMER_FORM, editingCustomer = null, message = null) }

    fun editCustomer() = update { it.copy(page = AppPage.CUSTOMER_FORM, editingCustomer = it.selectedCustomer, message = null) }

    fun saveCustomer(name: String, address: String, city: String, contact: String, photoFile: File?) = request {
        val editing = mutableState.value.editingCustomer
        val result = if (editing == null) {
            api.createCustomer(name.asTextPart(), address.asTextPart(), city.asTextPart(), contact.asTextPart(), photoFile?.asPhotoPart())
        } else {
            api.updateCustomer(editing.id, "PUT".asTextPart(), name.asTextPart(), address.asTextPart(), city.asTextPart(), contact.asTextPart(), photoFile?.asPhotoPart())
        }
        update {
            it.copy(
                page = AppPage.CUSTOMER_DETAIL,
                selectedCustomer = result.data,
                message = result.message ?: "Customer berhasil disimpan.",
            )
        }
        if (result.possible_duplicate) update { it.copy(message = "Customer tersimpan. Nama dan kota mirip dengan data lain.") }
    }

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

    fun saveVisitProducts(
        competitorText: String,
        productIds: List<Long>,
        competitorConfirmed: Boolean,
        pimConfirmed: Boolean,
        onSaved: (() -> Unit)? = null,
    ) = request {
        val visit = mutableState.value.activeVisit ?: return@request
        val names = competitorText.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val saved = api.saveProducts(visit.id, SaveVisitProductsRequest(competitorConfirmed, names, pimConfirmed, productIds)).data
        update { it.copy(activeVisit = saved, message = "Informasi produk tersimpan.") }
        onSaved?.invoke()
    }

    fun checkout(latitude: Double, longitude: Double) = request {
        val visit = mutableState.value.activeVisit ?: return@request
        api.checkOut(visit.id, CoordinatesRequest(latitude, longitude))
        update { it.copy(activeVisit = null, page = AppPage.DASHBOARD, message = "Check-out berhasil.") }
        loadDashboardData()
    }

    fun cancelVisit(reason: String) = request {
        val visit = mutableState.value.activeVisit ?: return@request
        api.cancel(visit.id, CancelVisitRequest(reason.trim()))
        update { it.copy(activeVisit = null, page = AppPage.DASHBOARD, message = "Kunjungan dibatalkan.") }
        loadDashboardData()
    }

    fun openHistory() = request {
        val visits = api.visits().data
        update { it.copy(page = AppPage.HISTORY, visits = visits) }
    }

    fun showVisit(visit: VisitDto) = request {
        val fullVisit = api.visit(visit.id).data
        update { it.copy(page = AppPage.VISIT_DETAIL, selectedVisit = fullVisit) }
    }

    fun openProfile() = update { it.copy(page = AppPage.PROFILE) }
    fun backToDashboard() = loadDashboard()

    private fun request(action: suspend () -> Unit) {
        if (mutableState.value.loading) return
        update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (error: Exception) {
                if (error is HttpException && error.code() == 401 && !tokenStore.token.isNullOrBlank()) {
                    clearSession("Sesi berakhir. Silakan login kembali.")
                } else {
                    update { it.copy(message = errorMessage(error)) }
                }
            } finally {
                update { it.copy(loading = false) }
            }
        }
    }

    private fun clearSession(message: String) {
        tokenStore.token = null
        tokenStore.userName = null
        update { AppState(page = AppPage.LOGIN, message = message) }
    }

    private fun errorMessage(error: Exception): String {
        if (error is HttpException) {
            val body = error.response()?.errorBody()?.string()
            if (!body.isNullOrBlank()) {
                runCatching {
                    val root = JsonParser.parseString(body).asJsonObject
                    val errors = root.getAsJsonObject("errors")
                    if (errors != null) return errors.entrySet().firstOrNull()?.value?.asJsonArray?.firstOrNull()?.asString ?: "Permintaan gagal."
                    return root.get("message")?.asString ?: "Permintaan gagal (${error.code()})."
                }
            }
            return "Permintaan gagal (${error.code()})."
        }
        return error.localizedMessage ?: "Tidak dapat terhubung ke server. Periksa internet dan alamat API."
    }

    private fun update(transform: (AppState) -> AppState) {
        mutableState.value = transform(mutableState.value)
    }
}
