
package com.izabelaxavier.treinos.data

import android.util.Base64
import com.izabelaxavier.treinos.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://127.0.0.1:8080/"

    private val autenticacao = "Basic " + Base64.encodeToString(
        "${BuildConfig.API_USERNAME}:${BuildConfig.API_PASSWORD}".toByteArray(),
        Base64.NO_WRAP
    )

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val requisicao = chain.request()
                .newBuilder()
                .header("Authorization", autenticacao)
                .build()

            chain.proceed(requisicao)
        }
        .build()

    val api: ExercicioApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ExercicioApi::class.java)
}
