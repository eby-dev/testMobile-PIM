package com.pim.salesvisit.ui.common


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch

abstract class StateFragment : Fragment() {
    protected fun observeState(action: (AppState) -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppStateStore.state.collect(action)
            }
        }
    }

    protected fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}

abstract class LocationStateFragment : StateFragment() {
    private var pendingAction: ((Double, Double) -> Unit)? = null

    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val allowed = result[Manifest.permission.ACCESS_FINE_LOCATION] == true || result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val action = pendingAction
        pendingAction = null
        if (allowed && action != null) readLocation(action) else toast("Izin lokasi diperlukan untuk merekam kunjungan.")
    }

    protected fun requestLocation(action: (Double, Double) -> Unit) {
        val context = requireContext()
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            pendingAction = action
            permissionRequest.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else readLocation(action)
    }

    private fun readLocation(action: (Double, Double) -> Unit) {
        if (!isAdded) return
        val context = requireContext()
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission) {
            toast("Izin lokasi diperlukan untuk merekam kunjungan.")
            return
        }
        toast("Mengambil lokasi perangkat…")
        try {
            LocationServices.getFusedLocationProviderClient(requireActivity())
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                .addOnSuccessListener { location ->
                    if (location == null) toast("Lokasi tidak tersedia. Periksa GPS dan coba lagi.")
                    else action(location.latitude, location.longitude)
                }
                .addOnFailureListener { toast("Lokasi gagal diperoleh: ${it.localizedMessage ?: "GPS tidak tersedia."}") }
        } catch (_: SecurityException) {
            toast("Izin lokasi diperlukan untuk merekam kunjungan.")
        }
    }
}

