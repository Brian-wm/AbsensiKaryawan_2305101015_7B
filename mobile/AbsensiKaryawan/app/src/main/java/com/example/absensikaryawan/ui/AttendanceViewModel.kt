package com.example.absensikaryawan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.absensikaryawan.data.ApiClient
import com.example.absensikaryawan.data.AttendanceDto
import com.example.absensikaryawan.data.BasicResponse
import com.example.absensikaryawan.data.EmployeeDto
import com.example.absensikaryawan.data.ForgotPasswordRequest
import com.example.absensikaryawan.data.LeaveDto
import com.example.absensikaryawan.data.LeaveRequestBody
import com.example.absensikaryawan.data.LoginRequest
import com.example.absensikaryawan.data.ResetPasswordRequest
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

/** Hasil pemanggilan API: berhasil (Ok) atau gagal dengan pesan (Err). */
private sealed interface ApiResult<out T> {
    data class Ok<T>(val value: T) : ApiResult<T>
    data class Err(val message: String) : ApiResult<Nothing>
}

class AttendanceViewModel : ViewModel() {

    private val api = ApiClient.service
    private var token: String? = null

    private val _employee = MutableStateFlow<EmployeeDto?>(null)
    val employee: StateFlow<EmployeeDto?> = _employee.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    /** Pesan singkat untuk ditampilkan sebagai Snackbar. */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _today = MutableStateFlow<AttendanceDto?>(null)
    val today: StateFlow<AttendanceDto?> = _today.asStateFlow()

    private val _history = MutableStateFlow<List<AttendanceDto>>(emptyList())
    val history: StateFlow<List<AttendanceDto>> = _history.asStateFlow()

    private val _leaves = MutableStateFlow<List<LeaveDto>>(emptyList())
    val leaves: StateFlow<List<LeaveDto>> = _leaves.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    // ----------------------------------------------------- Lupa password

    /** Pesan sukses di layar login (misalnya setelah password berhasil diubah). */
    private val _loginInfo = MutableStateFlow<String?>(null)
    val loginInfo: StateFlow<String?> = _loginInfo.asStateFlow()

    /** 1 = isi NIK dan email, 2 = isi kode dan password baru. */
    private val _resetStep = MutableStateFlow(1)
    val resetStep: StateFlow<Int> = _resetStep.asStateFlow()

    private val _resetInfo = MutableStateFlow<String?>(null)
    val resetInfo: StateFlow<String?> = _resetInfo.asStateFlow()

    private val _resetError = MutableStateFlow<String?>(null)
    val resetError: StateFlow<String?> = _resetError.asStateFlow()

    private val _resetDone = MutableStateFlow(false)
    val resetDone: StateFlow<Boolean> = _resetDone.asStateFlow()

    /** Dipanggil saat layar lupa password dibuka atau ditutup. */
    fun resetForgotState() {
        _resetStep.value = 1
        _resetInfo.value = null
        _resetError.value = null
        _resetDone.value = false
    }

    fun consumeResetDone() {
        _resetDone.value = false
    }

    fun clearLoginInfo() {
        _loginInfo.value = null
    }

    fun requestResetCode(nik: String, email: String) {
        if (nik.isBlank() || email.isBlank()) {
            _resetError.value = "NIK dan email wajib diisi"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _resetError.value = null
            when (val r = call { api.forgotPassword(ForgotPasswordRequest(nik.trim(), email.trim())) }) {
                is ApiResult.Ok -> {
                    val demo = r.value.debugCode?.let { "\nKode (mode demo): $it" } ?: ""
                    _resetInfo.value = (r.value.message ?: "Kode reset telah dikirim") + demo
                    _resetStep.value = 2
                }
                is ApiResult.Err -> _resetError.value = r.message
            }
            _loading.value = false
        }
    }

    fun confirmReset(nik: String, code: String, newPassword: String) {
        viewModelScope.launch {
            _loading.value = true
            _resetError.value = null
            when (val r = call { api.resetPassword(ResetPasswordRequest(nik.trim(), code.trim(), newPassword)) }) {
                is ApiResult.Ok -> {
                    _loginInfo.value = r.value.message ?: "Password berhasil diubah, silakan login"
                    _resetDone.value = true
                }
                is ApiResult.Err -> _resetError.value = r.message
            }
            _loading.value = false
        }
    }

    // ------------------------------------------------------------- Sesi

    fun login(nik: String, password: String) {
        if (nik.isBlank() || password.isBlank()) {
            _loginError.value = "NIK dan password wajib diisi"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            when (val r = call { api.login(LoginRequest(nik.trim(), password)) }) {
                is ApiResult.Ok -> {
                    val body = r.value
                    if (body.success && body.token != null && body.employee != null) {
                        token = body.token
                        _loginError.value = null
                        _employee.value = body.employee
                        refreshAll()
                    } else {
                        _loginError.value = body.message ?: "Login gagal"
                    }
                }
                is ApiResult.Err -> _loginError.value = r.message
            }
            _loading.value = false
        }
    }

    fun logout() {
        val t = token
        clearSession(null)
        if (t != null) {
            // Beri tahu server agar token dicabut; hasilnya tidak perlu ditunggu.
            viewModelScope.launch {
                try {
                    api.logout("Bearer $t")
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun clearSession(errorMessage: String?) {
        token = null
        _employee.value = null
        _today.value = null
        _history.value = emptyList()
        _leaves.value = emptyList()
        _loginError.value = errorMessage
    }

    // ------------------------------------------------------------ Absensi

    fun refreshAll() {
        viewModelScope.launch {
            _loading.value = true
            loadToday()
            loadHistory()
            loadLeaves()
            _loading.value = false
        }
    }

    fun checkIn() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = authed { api.checkIn(it) }) {
                is ApiResult.Ok -> _message.value = r.value.message ?: "Absen masuk berhasil"
                is ApiResult.Err -> _message.value = r.message
            }
            loadToday()
            loadHistory()
            _loading.value = false
        }
    }

    fun checkOut() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = authed { api.checkOut(it) }) {
                is ApiResult.Ok -> _message.value = r.value.message ?: "Absen pulang berhasil"
                is ApiResult.Err -> _message.value = r.message
            }
            loadToday()
            loadHistory()
            _loading.value = false
        }
    }

    private suspend fun loadToday() {
        when (val r = authed { api.today(it) }) {
            is ApiResult.Ok -> _today.value = r.value.attendance
            is ApiResult.Err -> _message.value = r.message
        }
    }

    private suspend fun loadHistory() {
        when (val r = authed { api.history(it) }) {
            is ApiResult.Ok -> _history.value = r.value.data ?: emptyList()
            is ApiResult.Err -> _message.value = r.message
        }
    }

    // --------------------------------------------------------- Izin/Cuti

    fun submitLeave(type: String, startDate: String, endDate: String, reason: String) {
        viewModelScope.launch {
            _loading.value = true
            val body = LeaveRequestBody(type, startDate, endDate, reason.trim())
            when (val r = authed { api.createLeave(it, body) }) {
                is ApiResult.Ok -> _message.value = r.value.message ?: "Pengajuan berhasil dikirim"
                is ApiResult.Err -> _message.value = r.message
            }
            loadLeaves()
            _loading.value = false
        }
    }

    private suspend fun loadLeaves() {
        when (val r = authed { api.leaves(it) }) {
            is ApiResult.Ok -> _leaves.value = r.value.data ?: emptyList()
            is ApiResult.Err -> _message.value = r.message
        }
    }

    // ----------------------------------------------------------- Jaringan

    /** Memanggil endpoint yang membutuhkan login (menyertakan header Authorization). */
    private suspend fun <T> authed(block: suspend (String) -> Response<T>): ApiResult<T> {
        val t = token ?: return ApiResult.Err("Anda belum login")
        return call { block("Bearer $t") }
    }

    private suspend fun <T> call(block: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val resp = block()
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                ApiResult.Ok(body)
            } else {
                if (resp.code() == 401 && token != null) {
                    clearSession("Sesi berakhir, silakan login ulang")
                }
                ApiResult.Err(errorMessage(resp))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            ApiResult.Err("Tidak dapat terhubung ke server. Periksa koneksi dan alamat server (ApiConfig.kt).")
        } catch (e: Exception) {
            ApiResult.Err("Terjadi kesalahan: ${e.message}")
        }
    }

    private fun errorMessage(resp: Response<*>): String {
        val raw = try {
            resp.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val msg = try {
            Gson().fromJson(raw, BasicResponse::class.java)?.message
        } catch (_: Exception) {
            null
        }
        return msg ?: "Server mengembalikan kesalahan (${resp.code()})"
    }
}
