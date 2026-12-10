package com.pim.salesvisit.ui.visit

import com.pim.salesvisit.ui.common.formatJakarta


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import androidx.core.widget.doAfterTextChanged
import com.pim.salesvisit.viewmodel.visit.VisitViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pim.salesvisit.data.dto.product.ProductDto
import com.pim.salesvisit.data.dto.visit.VisitDto
import com.pim.salesvisit.databinding.FragmentActiveVisitBinding
import com.pim.salesvisit.databinding.DialogCancelVisitBinding
import com.pim.salesvisit.databinding.ItemProductSelectionBinding

class ActiveVisitFragment : LocationStateFragment() {
    private val visitViewModel: VisitViewModel by activityViewModels()
    private var _binding: FragmentActiveVisitBinding? = null
    private val binding get() = _binding!!
    private var renderedVisit: VisitDto? = null
    private var renderedProducts: List<ProductDto>? = null
    private val productChecks = mutableListOf<Pair<ProductDto, CheckBox>>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentActiveVisitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.saveProductsButton.setOnClickListener { saveProductConfirmation() }
        binding.checkOutButton.setOnClickListener {
            if (!binding.competitorConfirmed.isChecked || !binding.pimConfirmed.isChecked) {
                toast("Konfirmasi kedua bagian produk sebelum check-out.")
            } else saveProductConfirmation {
                requestLocation { lat, lon -> visitViewModel.checkout(lat, lon) }
            }
        }
        binding.cancelVisitButton.setOnClickListener { showCancelDialog() }
        binding.cancelVisitButton.visibility = View.GONE
        observeState { state ->
            if (renderedVisit != state.activeVisit || renderedProducts != state.products) {
                renderedVisit = state.activeVisit
                renderedProducts = state.products
                renderVisit(state.activeVisit, state.products)
            }
        }
    }

    private fun renderVisit(visit: VisitDto?, products: List<ProductDto>) {
        binding.emptyMessage.visibility = if (visit == null) View.VISIBLE else View.GONE
        val contentVisibility = if (visit == null) View.GONE else View.VISIBLE
        binding.visitCustomer.visibility = contentVisibility
        binding.checkInInfo.visibility = contentVisibility
        binding.competitorInput.visibility = contentVisibility
        binding.competitorConfirmed.visibility = contentVisibility
        binding.productList.visibility = contentVisibility
        binding.emptyProductsMessage.visibility = contentVisibility
        binding.pimConfirmed.visibility = contentVisibility
        binding.saveProductsButton.visibility = contentVisibility
        binding.checkOutButton.visibility = contentVisibility
        binding.cancelVisitButton.visibility = View.GONE
        if (visit == null) return
        binding.visitCustomer.text = visit.customer?.name ?: "Customer #${visit.customer_id}"
        binding.checkInInfo.text = "Check-in ${visit.check_in_at.formatJakarta()}\n${visit.check_in_latitude}, ${visit.check_in_longitude}"
        binding.competitorInput.setText(visit.competitor_products.joinToString("\n") { it.product_name })
        binding.competitorConfirmed.isChecked = visit.competitor_confirmed
        binding.pimConfirmed.isChecked = visit.pim_confirmed
        binding.productList.removeAllViews()
        productChecks.clear()
        val selected = visit.products.map { it.id }.toSet()
        binding.emptyProductsMessage.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
        products.forEach { product ->
            val row = ItemProductSelectionBinding.inflate(layoutInflater, binding.productList, false)
            row.productCode.text = product.item_code
            row.productDescription.text = product.description
            row.productUnit.text = product.unit
            row.selectProductCheckBox.contentDescription = "Produk ${product.description}, ${product.unit}"
            row.selectProductCheckBox.isChecked = product.id in selected
            binding.productList.addView(row.root)
            val checkbox = row.selectProductCheckBox
            productChecks += product to checkbox
        }
    }

    private fun saveProductConfirmation(onSaved: (() -> Unit)? = null) {
        visitViewModel.saveVisitProducts(
            binding.competitorInput.text?.toString().orEmpty(),
            productChecks.filter { it.second.isChecked }.map { it.first.id },
            binding.competitorConfirmed.isChecked,
            binding.pimConfirmed.isChecked,
            onSaved,
        )
    }

    private fun showCancelDialog() {
        val dialogBinding = DialogCancelVisitBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Batalkan kunjungan?")
            .setView(dialogBinding.root)
            .setNegativeButton("Kembali", null)
            .setPositiveButton("Batalkan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val reason = dialogBinding.reasonInput.text?.toString().orEmpty().trim()
                if (reason.isBlank()) {
                    dialogBinding.reasonLayout.error = "Alasan pembatalan wajib diisi."
                    dialogBinding.reasonInput.requestFocus()
                } else {
                    visitViewModel.cancelVisit(reason)
                    dialog.dismiss()
                }
            }
            dialogBinding.reasonInput.doAfterTextChanged {
                if (!it.isNullOrBlank()) dialogBinding.reasonLayout.error = null
            }
        }
        dialog.show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

