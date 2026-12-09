package com.pim.salesvisit.ui.dashboard

import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import com.pim.salesvisit.viewmodel.MainViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.databinding.FragmentDashboardBinding
import java.time.Instant
import java.time.ZoneId

class DashboardFragment : StateFragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val jakarta = ZoneId.of("Asia/Jakarta")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.checkInButton.setOnClickListener { viewModel.openCustomers() }
        binding.historyButton.setOnClickListener { viewModel.openHistory() }
        binding.continueVisitButton.setOnClickListener { viewModel.openActiveVisit() }
        observeState { state ->
            binding.greeting.text = "Halo, ${state.userName}"
            val today = java.time.LocalDate.now(jakarta)
            val count = state.visits.count { visit ->
                visit.status == "completed" && runCatching { Instant.parse(visit.check_in_at).atZone(jakarta).toLocalDate() == today }.getOrDefault(false)
            }
            binding.todayCount.text = count.toString()
            binding.activeVisitCard.visibility = if (state.activeVisit == null) View.GONE else View.VISIBLE
            binding.activeVisitCustomer.text = state.activeVisit?.customer?.name ?: ""
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

