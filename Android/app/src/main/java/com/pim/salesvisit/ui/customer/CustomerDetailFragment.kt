package com.pim.salesvisit.ui.customer

import com.pim.salesvisit.ui.common.bindRemoteImage


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.customer.CustomerViewModel
import com.pim.salesvisit.viewmodel.visit.VisitViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.databinding.FragmentCustomerDetailBinding

class CustomerDetailFragment : LocationStateFragment() {
    private val customerViewModel: CustomerViewModel by activityViewModels()
    private val visitViewModel: VisitViewModel by activityViewModels()
    private var _binding: FragmentCustomerDetailBinding? = null
    private val binding get() = _binding!!
    private var renderedCustomerId: Long? = null
    private var renderedPhotoUrl: String? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCustomerDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.checkInButton.setOnClickListener {
            AppStateStore.state.value.selectedCustomer?.let { customer -> requestLocation { lat, lon -> visitViewModel.startVisit(customer, lat, lon) } }
        }
        binding.editCustomerButton.setOnClickListener { customerViewModel.editCustomer() }
        observeState { state ->
            val customer = state.selectedCustomer
            binding.emptyMessage.visibility = if (customer == null) View.VISIBLE else View.GONE
            binding.checkInButton.visibility = if (customer == null) View.GONE else View.VISIBLE
            binding.editCustomerButton.visibility = if (customer == null) View.GONE else View.VISIBLE
            if (customer == null) return@observeState
            binding.customerName.text = customer.name
            binding.customerAddress.text = customer.address
            binding.customerCity.text = "Kota: ${customer.city}"
            binding.customerContact.text = "Contact person: ${customer.contact_person}"
            if (renderedCustomerId != customer.id || renderedPhotoUrl != customer.photo_url) {
                renderedCustomerId = customer.id
                renderedPhotoUrl = customer.photo_url
                bindRemoteImage(customer.photo_url, binding.customerPhoto)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

