package com.pim.salesvisit.ui.customer

import com.pim.salesvisit.ui.common.bindRemoteImage


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.customer.CustomerViewModel

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import com.bumptech.glide.Glide
import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.databinding.FragmentCustomerFormBinding
import java.io.File

class CustomerFormFragment : StateFragment() {
    private val customerViewModel: CustomerViewModel by activityViewModels()
    private var _binding: FragmentCustomerFormBinding? = null
    private val binding get() = _binding!!
    private var selectedPhotoFile: File? = null
    private var editingCustomer: CustomerDto? = null

    private val galleryPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let(::copyPhoto) }
    private val cameraResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val bitmap = result.data?.let { IntentCompat.getParcelableExtra(it, "data", Bitmap::class.java) }
        if (result.resultCode == Activity.RESULT_OK && bitmap != null) saveCameraPhoto(bitmap)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCustomerFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        editingCustomer = AppStateStore.state.value.editingCustomer
        binding.nameInput.setText(editingCustomer?.name.orEmpty())
        binding.addressInput.setText(editingCustomer?.address.orEmpty())
        binding.cityInput.setText(editingCustomer?.city.orEmpty())
        binding.contactInput.setText(editingCustomer?.contact_person.orEmpty())
        bindRemoteImage(editingCustomer?.photo_url, binding.photoPreview)
        binding.cameraButton.setOnClickListener { cameraResult.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }
        binding.galleryButton.setOnClickListener { galleryPicker.launch("image/*") }
        binding.saveCustomerButton.text = if (editingCustomer == null) "Simpan customer" else "Simpan perubahan"
        binding.saveCustomerButton.setOnClickListener {
            val name = binding.nameInput.text?.toString().orEmpty()
            val address = binding.addressInput.text?.toString().orEmpty()
            val city = binding.cityInput.text?.toString().orEmpty()
            val contact = binding.contactInput.text?.toString().orEmpty()
            if (listOf(name, address, city, contact).any { it.isBlank() }) {
                toast("Nama, alamat, kota, dan contact person wajib diisi.")
            } else customerViewModel.saveCustomer(name, address, city, contact, selectedPhotoFile)
        }
    }

    private fun copyPhoto(uri: Uri) {
        runCatching {
            val file = File(requireContext().cacheDir, "customer-${System.currentTimeMillis()}.jpg")
            requireContext().contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                ?: error("Foto tidak bisa dibaca")
            selectedPhotoFile = file
            binding.photoPreview.visibility = View.VISIBLE
            Glide.with(binding.photoPreview).load(uri).centerCrop().into(binding.photoPreview)
        }.onFailure { toast("Foto tidak dapat dibaca.") }
    }

    private fun saveCameraPhoto(bitmap: Bitmap) {
        runCatching {
            val file = File(requireContext().cacheDir, "customer-${System.currentTimeMillis()}.jpg")
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            selectedPhotoFile = file
            binding.photoPreview.visibility = View.VISIBLE
            Glide.with(binding.photoPreview).load(file).centerCrop().into(binding.photoPreview)
        }.onFailure { toast("Foto tidak dapat disimpan.") }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

