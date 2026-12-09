package com.pim.salesvisit.ui.visitimport com.pim.salesvisit.ui.common.formatJakarta

import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import com.pim.salesvisit.viewmodel.MainViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.data.dto.visit.VisitDto
import com.pim.salesvisit.databinding.FragmentVisitDetailBinding

class VisitDetailFragment : StateFragment() {
    private var _binding: FragmentVisitDetailBinding? = null
    private val binding get() = _binding!!
    private var renderedVisit: VisitDto? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentVisitDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        observeState { state ->
            val visit = state.selectedVisit
            binding.emptyMessage.visibility = if (visit == null) View.VISIBLE else View.GONE
            if (visit == null) return@observeState
            if (renderedVisit == visit) return@observeState
            renderedVisit = visit
            binding.customerName.text = visit.customer?.name ?: "Customer #${visit.customer_id}"
            binding.visitInfo.text = buildString {
                append("Status: ${visit.status}\n")
                append("Check-in: ${visit.check_in_at.formatJakarta()}\n")
                append("Lokasi check-in: ${visit.check_in_latitude}, ${visit.check_in_longitude}\n")
                append("Check-out: ${visit.check_out_at?.formatJakarta() ?: "—"}")
                visit.check_out_latitude?.let { append("\nLokasi check-out: $it, ${visit.check_out_longitude}") }
                visit.cancellation_reason?.takeIf(String::isNotBlank)?.let { append("\nAlasan pembatalan: $it") }
            }
            binding.competitorProducts.text = visit.competitor_products.joinToString("\n") { it.product_name }.ifBlank { "Tidak ada" }
            binding.pimProducts.text = visit.products.joinToString("\n") { "${it.item_code} · ${it.description}" }.ifBlank { "Tidak ada" }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

