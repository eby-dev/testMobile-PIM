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
    fun openCustomers(search: String = "") {
        update { it.copy(page = AppPage.CUSTOMERS) }
        request(allowConcurrent = true) {
            val customers = api.customers(search).data
            update { it.copy(customers = customers) }
        }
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
