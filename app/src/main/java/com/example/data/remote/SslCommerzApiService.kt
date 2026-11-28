package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SslCommerzInitiateRequest(
    val bookingId: String,
    val amount: Long,
    val currency: String = "BDT",
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val preferredChannel: String,
    val sandboxMode: Boolean = true
)

@JsonClass(generateAdapter = true)
data class SslCommerzInitiateResponse(
    val status: String,
    val gatewayPageUrl: String? = null,
    val sessionKey: String? = null,
    val tranId: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class SslCommerzValidateRequest(
    val bookingId: String,
    val tranId: String,
    val valId: String,
    val sandboxMode: Boolean = true
)

@JsonClass(generateAdapter = true)
data class SslCommerzValidateResponse(
    val status: String,
    val validated: Boolean = false,
    val receiptNumber: String? = null,
    val paymentMethod: String? = null,
    val amount: Long = 0L,
    val message: String? = null
)

interface SslCommerzBackendApi {
    @POST("api/payments/sslcommerz/initiate")
    suspend fun initiatePayment(
        @Header("Authorization") bearerToken: String,
        @Body request: SslCommerzInitiateRequest
    ): Response<SslCommerzInitiateResponse>

    @POST("api/payments/sslcommerz/validate")
    suspend fun validatePayment(
        @Header("Authorization") bearerToken: String,
        @Body request: SslCommerzValidateRequest
    ): Response<SslCommerzValidateResponse>
}

object PaymentBackendConfig {
    /**
     * Public HTTPS backend URL for SSLCOMMERZ server-side initiation & validation.
     * Injected from AI Studio Secrets via BuildConfig.SSLCOMMERZ_BACKEND_URL.
     * Secret SSLCOMMERZ store_id / store_passwd must reside exclusively on the backend server.
     */
    val DEFAULT_BACKEND_URL: String
        get() = com.example.BuildConfig.SSLCOMMERZ_BACKEND_URL
            .trim()
            .takeUnless { it.equals("UNCONFIGURED", ignoreCase = true) }
            .orEmpty()

    fun isConfigured(url: String = DEFAULT_BACKEND_URL): Boolean =
        url.isNotBlank() &&
            !url.equals("UNCONFIGURED", ignoreCase = true) &&
            url.startsWith("https://", ignoreCase = true)

    val allowedGatewayHosts = setOf(
        "sandbox.sslcommerz.com",
        "securepay.sslcommerz.com",
        "epay.sslcommerz.com"
    )

    fun isAllowedHttpsGatewayUrl(url: String): Boolean {
        val uri = runCatching { android.net.Uri.parse(url) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        return allowedGatewayHosts.any { host == it || host.endsWith(".$it") }
    }

    fun createApi(baseUrl: String): SslCommerzBackendApi {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SslCommerzBackendApi::class.java)
    }
}
