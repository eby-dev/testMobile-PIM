package com.pim.salesvisit.viewmodel.customer

import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.FeatureViewModel

import android.app.Application
import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.data.remote.asPhotoPart
import com.pim.salesvisit.data.remote.asTextPart
import java.io.File

class CustomerViewModel(application: Application) : FeatureViewModel(application) {
    private var customerListRequestId = 0

    fun openCustomers(search: String = "") {
        val requestId = ++customerListRequestId
        update {
            it.copy(
                page = AppPage.CUSTOMERS,
                customerSearch = search,
                customerCurrentPage = 0,
                customerLastPage = 1,
                customers = emptyList(),
            )
        }
        request(allowConcurrent = true) {
            val result = api.customers(search, 1)
            if (requestId != customerListRequestId) return@request
            update {
                if (it.page != AppPage.CUSTOMERS) it else it.copy(
                    customers = result.data,
                    customerCurrentPage = result.current_page ?: 1,
                    customerLastPage = result.last_page ?: 1,
                )
            }
        }
    }

    fun searchCustomers(search: String) {
        val requestId = ++customerListRequestId
        update {
            it.copy(
                page = AppPage.CUSTOMERS,
                customerSearch = search,
                customerCurrentPage = 0,
                customerLastPage = 1,
                customers = emptyList(),
            )
        }
        request(allowConcurrent = true) {
            val result = api.customers(search, 1)
            if (requestId != customerListRequestId) return@request
            update {
                if (it.page != AppPage.CUSTOMERS) it else it.copy(
                    customers = result.data,
                    customerCurrentPage = result.current_page ?: 1,
                    customerLastPage = result.last_page ?: 1,
                )
            }
        }
    }

    fun loadMoreCustomers() {
        val state = AppStateStore.state.value
        if (state.customerCurrentPage >= state.customerLastPage) return
        val search = state.customerSearch
        val page = state.customerCurrentPage + 1
        val requestId = customerListRequestId
        request {
            val result = api.customers(search, page)
            update {
                if (requestId != customerListRequestId || it.page != AppPage.CUSTOMERS || it.customerSearch != search) it
                else it.copy(
                    customers = (it.customers + result.data).distinctBy(CustomerDto::id),
                    customerCurrentPage = result.current_page ?: page,
                    customerLastPage = result.last_page ?: it.customerLastPage,
                )
            }
        }
    }

    fun showCustomer(customer: CustomerDto) = request {
        val selected = api.customer(customer.id).data
        update { it.copy(page = AppPage.CUSTOMER_DETAIL, selectedCustomer = selected) }
    }

    fun newCustomer() = update { it.copy(page = AppPage.CUSTOMER_FORM, editingCustomer = null, message = null) }
    fun editCustomer() = update { it.copy(page = AppPage.CUSTOMER_FORM, editingCustomer = it.selectedCustomer, message = null) }

    fun saveCustomer(name: String, address: String, city: String, contact: String, photoFile: File?) = request {
        val editing = AppStateStore.state.value.editingCustomer
        val result = if (editing == null) {
            api.createCustomer(name.asTextPart(), address.asTextPart(), city.asTextPart(), contact.asTextPart(), photoFile?.asPhotoPart())
        } else {
            api.updateCustomer(editing.id, "PUT".asTextPart(), name.asTextPart(), address.asTextPart(), city.asTextPart(), contact.asTextPart(), photoFile?.asPhotoPart())
        }
        update { it.copy(page = AppPage.CUSTOMER_DETAIL, selectedCustomer = result.data, message = result.message ?: "Customer berhasil disimpan.") }
        if (result.possible_duplicate) update { it.copy(message = "Customer tersimpan. Nama dan kota mirip dengan data lain.") }
    }
}
