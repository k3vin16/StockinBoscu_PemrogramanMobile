package com.pnm.stockinboscu.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.POST

// Data class untuk menangkap respon dari Fonnte
data class FonnteResponse(val status: Boolean, val detail: String)

interface FonnteApiService {
    // TODO: Ganti TOKEN_KAMU dengan token asli dari akun Fonnte kamu nanti
    @Headers("Authorization: WrAmn3ysiBMyYNGimNtj")
    @FormUrlEncoded
    @POST("send")
    suspend fun sendWhatsApp(
        @Field("target") target: String,
        @Field("message") message: String
    ): retrofit2.Response<FonnteResponse>

    companion object {
        fun create(): FonnteApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl("https://api.fonnte.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return retrofit.create(FonnteApiService::class.java)
        }
    }
}