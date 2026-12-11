package com.pim.salesvisit.ui.customer

import com.pim.salesvisit.ui.common.addCard


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.customer.CustomerViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.databinding.FragmentCustomersBinding

class CustomerListFragment : StateFragment() {
    private val customerViewModel: CustomerViewModel by activityViewModels()
    private var _binding: FragmentCustomersBinding? = null
    private val binding get() = _binding!!
    private var renderedCustomers: List<CustomerDto>? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.refreshLayout.setColorSchemeResources(com.pim.salesvisit.R.color.pim_red_dark)
        binding.refreshLayout.setOnRefreshListener { customerViewModel.refreshCustomers() }
        binding.searchInput.setText(AppStateStore.state.value.customerSearch)
        binding.searchLayout.setEndIconOnClickListener { searchCustomers() }
        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            searchCustomers(); true
        }
        binding.addCustomerButton.setOnClickListener { customerViewModel.newCustomer() }
        binding.loadMoreCustomersButton.setOnClickListener { customerViewModel.loadMoreCustomers() }
        observeState { state ->
            binding.refreshLayout.isRefreshing = state.loading
            if (renderedCustomers != state.customers) {
                renderedCustomers = state.customers
                renderCustomers(state.customers)
            }
            binding.emptyMessage.visibility = if (state.customers.isEmpty() && !state.loading) View.VISIBLE else View.GONE
            binding.loadMoreCustomersButton.visibility =
                if (state.customerCurrentPage in 1 until state.customerLastPage) View.VISIBLE else View.GONE
            binding.loadMoreCustomersButton.isEnabled = !state.loading
        }
    }

    private fun searchCustomers() {
        customerViewModel.searchCustomers(binding.searchInput.text?.toString().orEmpty())
    }
    private fun renderCustomers(customers: List<CustomerDto>) {
        binding.customerList.removeAllViews()
        customers.forEach { customer ->
            addCard(binding.customerList, customer.name, "${customer.city} · ${customer.contact_person}") {
                customerViewModel.showCustomer(customer)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

