package com.example.absensikaryawan.data

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

interface ApiService {

    @POST("login.php")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("forgot_password.php")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<ForgotPasswordResponse>

    @POST("reset_password.php")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): Response<BasicResponse>

    @POST("logout.php")
    suspend fun logout(@Header("Authorization") auth: String): Response<BasicResponse>

    @GET("attendance_today.php")
    suspend fun today(@Header("Authorization") auth: String): Response<TodayResponse>

    @POST("check_in.php")
    suspend fun checkIn(@Header("Authorization") auth: String): Response<BasicResponse>

    @POST("check_out.php")
    suspend fun checkOut(@Header("Authorization") auth: String): Response<BasicResponse>

    @GET("attendance_history.php")
    suspend fun history(@Header("Authorization") auth: String): Response<HistoryResponse>

    @POST("leave_create.php")
    suspend fun createLeave(
        @Header("Authorization") auth: String,
        @Body body: LeaveRequestBody
    ): Response<BasicResponse>

    @GET("leave_list.php")
    suspend fun leaves(@Header("Authorization") auth: String): Response<LeaveListResponse>
}

object ApiClient {
    val service: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
