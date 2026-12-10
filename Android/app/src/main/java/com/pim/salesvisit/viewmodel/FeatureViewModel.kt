package com.pim.salesvisit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParser
import com.pim.salesvisit.data.remote.ApiClient
import com.pim.salesvisit.data.remote.TokenStore
import kotlinx.coroutines.launch
import retrofit2.HttpException

abstract class FeatureViewModel(application: Application) : AndroidViewModel(application) {
    protected val api = ApiClient.create(application)
    protected val tokenStore = TokenStore(application)
    protected fun update(transform: (AppState) -> AppState) = AppStateStore.update(transform)

    protected fun request(action: suspend () -> Unit) {
        if (AppStateStore.state.value.loading) return
        update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (error: Exception) {
                if (error is HttpException && error.code() == 401 && !tokenStore.token.isNullOrBlank()) {
                    tokenStore.token = null
                    tokenStore.userName = null
                    update { AppState(page = AppPage.LOGIN, message = "Sesi berakhir. Silakan login kembali.") }
                } else {
                    update { it.copy(message = errorMessage(error)) }
                }
            } finally {
                update { it.copy(loading = false) }
            }
        }
    }

    protected fun errorMessage(error: Exception): String {
        if (error is HttpException) {
            val body = error.response()?.errorBody()?.string()
            if (!body.isNullOrBlank()) runCatching {
                val root = JsonParser.parseString(body).asJsonObject
                val errors = root.getAsJsonObject("errors")
                if (errors != null) return errors.entrySet().firstOrNull()?.value?.asJsonArray?.firstOrNull()?.asString ?: "Permintaan gagal."
                return root.get("message")?.asString ?: "Permintaan gagal (${error.code()})."
            }
            return "Permintaan gagal (${error.code()})."
        }
        return error.localizedMessage ?: "Tidak dapat terhubung ke server. Periksa internet dan alamat API."
    }
}
