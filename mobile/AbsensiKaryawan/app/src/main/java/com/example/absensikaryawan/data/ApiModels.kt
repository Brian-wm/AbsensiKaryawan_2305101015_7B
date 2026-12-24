package com.example.absensikaryawan.data

import com.google.gson.annotations.SerializedName

data class LoginRequest(val nik: String, val password: String)

data class EmployeeDto(
    val id: Int,
    val nik: String,
    val name: String,
    val position: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String?,
    val token: String?,
    val employee: EmployeeDto?
)

data class BasicResponse(val success: Boolean, val message: String?)

data class AttendanceDto(
    val id: Int,
    /** Format yyyy-MM-dd */
    val date: String,
    /** Format yyyy-MM-dd HH:mm:ss */
    @SerializedName("check_in") val checkIn: String?,
    @SerializedName("check_out") val checkOut: String?,
    /** "tepat_waktu" atau "terlambat" */
    val status: String
)

data class TodayResponse(
    val success: Boolean,
    val today: String?,
    val attendance: AttendanceDto?
)

data class HistoryResponse(val success: Boolean, val data: List<AttendanceDto>?)

data class LeaveRequestBody(
    val type: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    val reason: String
)

data class LeaveDto(
    val id: Int,
    /** izin, sakit, atau cuti */
    val type: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    val reason: String,
    /** menunggu, disetujui, atau ditolak */
    val status: String
)

data class LeaveListResponse(val success: Boolean, val data: List<LeaveDto>?)

data class ForgotPasswordRequest(val nik: String, val email: String)

data class ForgotPasswordResponse(
    val success: Boolean,
    val message: String?,
    /** Hanya terisi jika server dalam mode demo (reset_debug_show_code = true). */
    @SerializedName("debug_code") val debugCode: String?
)

data class ResetPasswordRequest(
    val nik: String,
    val code: String,
    @SerializedName("new_password") val newPassword: String
)
