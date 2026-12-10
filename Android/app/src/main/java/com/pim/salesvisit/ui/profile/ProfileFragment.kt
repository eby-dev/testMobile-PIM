package com.pim.salesvisit.ui.profile


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import com.pim.salesvisit.viewmodel.auth.AuthViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pim.salesvisit.databinding.FragmentProfileBinding

class ProfileFragment : StateFragment() {
    private val authViewModel: AuthViewModel by activityViewModels()
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        binding.logoutButton.setOnClickListener { authViewModel.logout() }
        observeState { binding.userName.text = it.userName }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

