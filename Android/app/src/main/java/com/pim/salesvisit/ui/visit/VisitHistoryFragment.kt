package com.pim.salesvisit.ui.visit

import com.pim.salesvisit.ui.common.addCard
import com.pim.salesvisit.ui.common.formatJakarta


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import com.pim.salesvisit.viewmodel.visit.VisitViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.data.dto.visit.VisitDto
import com.pim.salesvisit.databinding.FragmentHistoryBinding

class VisitHistoryFragment : StateFragment() {
    private val visitViewModel: VisitViewModel by activityViewModels()
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private var renderedVisits: List<VisitDto>? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.refreshLayout.setColorSchemeResources(com.pim.salesvisit.R.color.pim_red_dark)
        binding.refreshLayout.setOnRefreshListener { visitViewModel.refreshHistory() }
        binding.loadMoreVisitsButton.setOnClickListener { visitViewModel.loadMoreHistory() }
        observeState { state ->
            binding.refreshLayout.isRefreshing = state.loading
            if (renderedVisits != state.visits) {
                renderedVisits = state.visits
                binding.visitList.removeAllViews()
                state.visits.forEach { visit ->
                    addCard(binding.visitList, visit.customer?.name ?: "Customer #${visit.customer_id}", "${visit.check_in_at.formatJakarta()} · ${visit.status}") {
                        visitViewModel.showVisit(visit)
                    }
                }
            }
            binding.emptyMessage.visibility = if (state.visits.isEmpty() && !state.loading) View.VISIBLE else View.GONE
            binding.loadMoreVisitsButton.visibility =
                if (state.visitCurrentPage in 1 until state.visitLastPage) View.VISIBLE else View.GONE
            binding.loadMoreVisitsButton.isEnabled = !state.loading
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

