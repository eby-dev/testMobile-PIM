package com.pim.salesvisit.ui.customerimport com.pim.salesvisit.ui.common.addCard

import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import com.pim.salesvisit.viewmodel.MainViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.databinding.FragmentCustomersBinding

class CustomerListFragment : StateFragment() {
    private var _binding: FragmentCustomersBinding? = null
    private val binding get() = _binding!!
    private var renderedCustomers: List<CustomerDto>? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.searchLayout.setEndIconOnClickListener { searchCustomers() }        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            searchCustomers(); true        }
        binding.addCustomerButton.setOnClickListener { viewModel.newCustomer() }
        observeState { state ->
            if (renderedCustomers != state.customers) {
                renderedCustomers = state.customers
                renderCustomers(state.customers)
            }
        }
    }
    private fun searchCustomers() {        viewModel.searchCustomers(binding.searchInput.text?.toString().orEmpty())    }
    private fun renderCustomers(customers: List<CustomerDto>) {
        binding.customerList.removeAllViews()
        binding.emptyMessage.visibility = if (customers.isEmpty()) View.VISIBLE else View.GONE
        customers.forEach { customer ->
            addCard(binding.customerList, customer.name, "${customer.city} · ${customer.contact_person}") {
                viewModel.showCustomer(customer)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

