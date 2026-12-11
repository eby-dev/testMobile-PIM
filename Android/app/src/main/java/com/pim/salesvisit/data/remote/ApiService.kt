package com.pim.salesvisit.data.remote

import com.pim.salesvisit.data.dto.auth.LoginRequest
import com.pim.salesvisit.data.dto.auth.LoginResponse
import com.pim.salesvisit.data.dto.common.MessageResponse
import com.pim.salesvisit.data.dto.customer.CustomerEnvelope
import com.pim.salesvisit.data.dto.customer.CustomerPage
import com.pim.salesvisit.data.dto.product.ProductList
import com.pim.salesvisit.data.dto.visit.CancelVisitRequest
import com.pim.salesvisit.data.dto.visit.CheckInRequest
import com.pim.salesvisit.data.dto.visit.CoordinatesRequest
import com.pim.salesvisit.data.dto.visit.SaveVisitProductsRequest
import com.pim.salesvisit.data.dto.visit.VisitEnvelope
import com.pim.salesvisit.data.dto.visit.VisitPage

import android.content.Context
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.File

interface ApiService {
    @POST("login") suspend fun login(@Body request: LoginRequest): LoginResponse
    @POST("logout") suspend fun logout(): MessageResponse
    @GET("customers") suspend fun customers(
        @Query("search") search: String = "",
        @Query("page") page: Int = 1,
    ): CustomerPage
    @GET("customers/{id}") suspend fun customer(@Path("id") id: Long): CustomerEnvelope
    @Multipart @POST("customers") suspend fun createCustomer(
        @Part("name") name: okhttp3.RequestBody,
        @Part("address") address: okhttp3.RequestBody,
        @Part("city") city: okhttp3.RequestBody,
        @Part("contact_person") contactPerson: okhttp3.RequestBody,
        @Part photo: MultipartBody.Part?,
    ): CustomerEnvelope
    @Multipart @POST("customers/{id}") suspend fun updateCustomer(
        @Path("id") id: Long,
        @Part("_method") method: okhttp3.RequestBody,
        @Part("name") name: okhttp3.RequestBody,
        @Part("address") address: okhttp3.RequestBody,
        @Part("city") city: okhttp3.RequestBody,
        @Part("contact_person") contactPerson: okhttp3.RequestBody,
        @Part photo: MultipartBody.Part?,
    ): CustomerEnvelope
    @GET("products") suspend fun products(): ProductList
    @GET("visits/active") suspend fun activeVisit(): VisitEnvelope
    @GET("visits") suspend fun visits(@Query("page") page: Int = 1): VisitPage
    @GET("visits/{id}") suspend fun visit(@Path("id") id: Long): VisitEnvelope
    @POST("visits/check-in") suspend fun checkIn(@Body request: CheckInRequest): VisitEnvelope
    @PUT("visits/{id}/products") suspend fun saveProducts(@Path("id") id: Long, @Body request: SaveVisitProductsRequest): VisitEnvelope
    @POST("visits/{id}/check-out") suspend fun checkOut(@Path("id") id: Long, @Body request: CoordinatesRequest): VisitEnvelope
    @POST("visits/{id}/cancel") suspend fun cancel(@Path("id") id: Long, @Body request: CancelVisitRequest): VisitEnvelope
}

class TokenStore(context: Context) {
    private val preferences = context.getSharedPreferences("pim_session", Context.MODE_PRIVATE)
    var token: String?
        get() = preferences.getString("token", null)
        set(value) { preferences.edit().putString("token", value).apply() }
    var userName: String?
        get() = preferences.getString("user_name", null)
        set(value) { preferences.edit().putString("user_name", value).apply() }
}

object ApiClient {
    fun create(context: Context): ApiService {
        val store = TokenStore(context.applicationContext)
        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Accept", "application/json")
                .apply { store.token?.let { header("Authorization", "Bearer $it") } }
                .build()
            chain.proceed(request)
        }
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (com.pim.salesvisit.BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
        return Retrofit.Builder()
            .baseUrl(com.pim.salesvisit.BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

fun String.asTextPart() = trim().toRequestBody("text/plain".toMediaType())

fun File.asPhotoPart() = MultipartBody.Part.createFormData("photo", name, asRequestBody("image/jpeg".toMediaType()))
