package com.pim.salesvisit.ui.customer

import com.pim.salesvisit.ui.common.bindRemoteImage


import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.customer.CustomerViewModel

import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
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
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CustomerFormFragment : StateFragment() {
    private companion object {
        const val MAX_PHOTO_BYTES = 2L * 1024 * 1024
        const val MAX_PHOTO_DIMENSION = 1600
    }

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
        val resolver = requireContext().contentResolver
        val cacheDir = requireContext().cacheDir
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    val bitmap = decodePhoto(resolver, uri)
                    try {
                        compressPhoto(bitmap, cacheDir)
                    } finally {
                        bitmap.recycle()
                    }
                }
                if (_binding == null) file.delete() else showSelectedPhoto(file)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (_binding != null) toast(error.message ?: "Foto tidak dapat dibaca atau dikompres.")
            }
        }
    }

    private fun saveCameraPhoto(bitmap: Bitmap) {
        val cacheDir = requireContext().cacheDir
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    try {
                        compressPhoto(bitmap, cacheDir)
                    } finally {
                        bitmap.recycle()
                    }
                }
                if (_binding == null) file.delete() else showSelectedPhoto(file)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (_binding != null) toast(error.message ?: "Foto tidak dapat disimpan.")
            }
        }
    }

    private fun decodePhoto(resolver: ContentResolver, uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = resolver.openInputStream(uri) ?: error("Foto tidak bisa dibaca")
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Format foto tidak didukung." }

        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_PHOTO_DIMENSION) sampleSize *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: error("Foto tidak bisa dibaca")

        val orientation = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL
        val oriented = orientBitmap(decoded, orientation)
        if (oriented !== decoded) decoded.recycle()
        return oriented
    }

    private fun orientBitmap(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun compressPhoto(source: Bitmap, cacheDir: File): File {
        var current = source
        var quality = 88
        var attempts = 0
        try {
            while (attempts < 10) {
                val file = File(cacheDir, "customer-${System.currentTimeMillis()}-$attempts.jpg")
                file.outputStream().use { output ->
                    check(current.compress(Bitmap.CompressFormat.JPEG, quality, output)) { "Foto gagal dikompres." }
                }
                if (file.length() <= MAX_PHOTO_BYTES) return file
                file.delete()

                if (quality > 64) {
                    quality -= 8
                } else {
                    val nextWidth = (current.width * 0.8f).roundToInt().coerceAtLeast(1)
                    val nextHeight = (current.height * 0.8f).roundToInt().coerceAtLeast(1)
                    if (nextWidth < 64 || nextHeight < 64) break
                    val resized = Bitmap.createScaledBitmap(current, nextWidth, nextHeight, true)
                    if (current !== source) current.recycle()
                    current = resized
                    quality = 80
                }
                attempts++
            }
        } finally {
            if (current !== source) current.recycle()
        }
        error("Foto masih lebih dari 2 MB setelah dikompres. Pilih foto lain.")
    }

    private fun showSelectedPhoto(file: File) {
        selectedPhotoFile = file
        binding.photoPreview.visibility = View.VISIBLE
        binding.photoInfo.text = "Foto siap diunggah (${file.length() / 1024} KB)."
        Glide.with(binding.photoPreview).load(file).centerCrop().into(binding.photoPreview)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

