package br.edu.ifpb.app_achados_perdidos.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import br.edu.ifpb.app_achados_perdidos.BuildConfig

object RetrofitClient {

    // Com 'adb reverse tcp:8080 tcp:8080', 127.0.0.1 redireciona direto para o PC host.
    // Sem adb reverse no emulador: "http://10.0.2.2:8080/"
    // Celular real (sem adb reverse): IP do PC na rede local, ex.: "http://192.168.0.10:8080/"
    // Definido no local.properties (api.baseUrl=...), cada dev usa o seu.
    val BASE_URL: String = BuildConfig.BASE_URL

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    val api: AchadosApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AchadosApi::class.java)
}