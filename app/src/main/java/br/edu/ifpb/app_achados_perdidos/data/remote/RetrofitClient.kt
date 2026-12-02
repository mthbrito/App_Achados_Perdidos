package br.edu.ifpb.app_achados_perdidos.data.remote

import android.os.Build
import android.util.Log
import br.edu.ifpb.app_achados_perdidos.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val PORTA = 8080

    private fun ehEmulador() =
        Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.contains("emulator") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for") ||
                Build.PRODUCT.contains("sdk") ||
                Build.HARDWARE.contains("ranchu") ||
                Build.HARDWARE.contains("goldfish")

    // Emulador usa 10.0.2.2; celular usa o IP do PC (definidos no local.properties).
    val BASE_URL: String = "http://" +
            (if (ehEmulador()) BuildConfig.API_HOST_EMULADOR else BuildConfig.API_HOST_CELULAR) +
            ":$PORTA/"

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor()) // Authorization: Bearer <token>
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: AchadosApi = retrofit.create(AchadosApi::class.java)
    val authApi: AuthApi = retrofit.create(AuthApi::class.java)

    init {
        Log.d("API", "BASE_URL = $BASE_URL")
    }
}