package com.example.absensikaryawan.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absensikaryawan.data.AttendanceDto
import com.example.absensikaryawan.data.LeaveDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeId = Locale("id", "ID")
private val Green = Color(0xFF2E7D32)
private val Red = Color(0xFFC62828)
private val Orange = Color(0xFFEF6C00)

/** Ambil bagian jam dari "yyyy-MM-dd HH:mm:ss". */
private fun formatTime(dateTime: String?): String =
    if (dateTime.isNullOrBlank()) "--:--" else dateTime.substringAfter(' ')

private fun formatDate(date: String): String {
    val parsed = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
    } catch (_: Exception) {
        null
    } ?: return date
    return SimpleDateFormat("EEEE, dd MMMM yyyy", localeId).format(parsed)
}

private fun todayString(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

@Composable
fun AbsensiApp(vm: AttendanceViewModel) {
    val employee by vm.employee.collectAsState()
    var showForgot by rememberSaveable { mutableStateOf(false) }
    MaterialTheme {
        if (employee != null) {
            MainScreen(vm)
        } else if (showForgot) {
            ForgotPasswordScreen(vm, onBack = { showForgot = false })
        } else {
            LoginScreen(vm, onForgot = { showForgot = true })
        }
    }
}

// ---------------------------------------------------------------- Login

@Composable
fun LoginScreen(vm: AttendanceViewModel, onForgot: () -> Unit) {
    val error by vm.loginError.collectAsState()
    val info by vm.loginInfo.collectAsState()
    val loading by vm.loading.collectAsState()
    var nik by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Absensi Karyawan", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Silakan login untuk melanjutkan", color = Color.Gray)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = nik,
            onValueChange = { nik = it },
            label = { Text("NIK") },
            singleLine = true,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            enabled = !loading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Red)
        }
        info?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Green)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                vm.clearLoginInfo()
                vm.login(nik, password)
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Login")
            }
        }

        TextButton(onClick = onForgot, enabled = !loading) {
            Text("Lupa password?")
        }

        Spacer(Modifier.height(16.dp))
        Text("Akun contoh: EMP001 / 123456", color = Color.Gray, fontSize = 12.sp)
    }
}

// ------------------------------------------------------- Lupa password

@Composable
fun ForgotPasswordScreen(vm: AttendanceViewModel, onBack: () -> Unit) {
    val step by vm.resetStep.collectAsState()
    val info by vm.resetInfo.collectAsState()
    val error by vm.resetError.collectAsState()
    val loading by vm.loading.collectAsState()
    val done by vm.resetDone.collectAsState()

    var nik by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    // Mulai dari langkah 1 setiap layar dibuka
    LaunchedEffect(Unit) { vm.resetForgotState() }

    // Setelah password berhasil diubah, kembali ke layar login
    LaunchedEffect(done) {
        if (done) {
            vm.consumeResetDone()
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Lupa Password", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            if (step == 1) "Masukkan NIK dan email terdaftar" else "Masukkan kode dan password baru",
            color = Color.Gray
        )
        Spacer(Modifier.height(24.dp))

        if (step == 1) {
            OutlinedTextField(
                value = nik,
                onValueChange = { nik = it },
                label = { Text("NIK") },
                singleLine = true,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                enabled = !loading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            info?.let {
                Text(it, color = Green)
                Spacer(Modifier.height(12.dp))
            }
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("Kode 6 digit") },
                singleLine = true,
                enabled = !loading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("Password baru (minimal 6 karakter)") },
                singleLine = true,
                enabled = !loading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = { Text("Ulangi password baru") },
                singleLine = true,
                enabled = !loading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
        }

        (localError ?: error)?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Red)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                localError = null
                if (step == 1) {
                    vm.requestResetCode(nik, email)
                } else {
                    when {
                        code.length != 6 -> localError = "Kode harus 6 digit"
                        newPassword.length < 6 -> localError = "Password baru minimal 6 karakter"
                        newPassword != confirm -> localError = "Konfirmasi password tidak sama"
                        else -> vm.confirmReset(nik, code, newPassword)
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (step == 1) "Kirim Kode" else "Ubah Password")
            }
        }
        TextButton(onClick = onBack, enabled = !loading) {
            Text("Kembali ke login")
        }
    }
}

// ----------------------------------------------------------- Main (tabs)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: AttendanceViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val message by vm.message.collectAsState()
    val loading by vm.loading.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val titles = listOf("Beranda", "Riwayat Absensi", "Izin & Cuti")

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(titles[tab]) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        IconButton(onClick = { vm.refreshAll() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Riwayat") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                    label = { Text("Izin") }
                )
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            when (tab) {
                0 -> HomeScreen(vm)
                1 -> HistoryScreen(vm)
                else -> LeaveScreen(vm)
            }
        }
    }
}

// ------------------------------------------------------------------ Home

@Composable
fun HomeScreen(vm: AttendanceViewModel) {
    val employee by vm.employee.collectAsState()
    val today by vm.today.collectAsState()
    val loading by vm.loading.collectAsState()
    val e = employee ?: return

    val checkedIn = today?.checkIn != null
    val checkedOut = today?.checkOut != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(e.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${e.nik} • ${e.position}", color = Color.Gray)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(formatDate(todayString()), fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Jam masuk")
                    Text(formatTime(today?.checkIn), fontWeight = FontWeight.Bold)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Jam pulang")
                    Text(formatTime(today?.checkOut), fontWeight = FontWeight.Bold)
                }
                val status = when {
                    !checkedIn -> "Belum absen"
                    checkedOut -> "Absensi hari ini selesai"
                    today?.status == "terlambat" -> "Sedang bekerja (terlambat)"
                    else -> "Sedang bekerja"
                }
                Text("Status: $status", color = if (checkedOut) Green else Color.Unspecified)
            }
        }

        Button(
            onClick = { vm.checkIn() },
            enabled = !checkedIn && !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Absen Masuk")
        }
        Button(
            onClick = { vm.checkOut() },
            enabled = checkedIn && !checkedOut && !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Absen Pulang")
        }

        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = { vm.logout() }, modifier = Modifier.fillMaxWidth()) {
            Text("Logout")
        }
    }
}

// --------------------------------------------------------------- History

@Composable
fun HistoryScreen(vm: AttendanceViewModel) {
    val history by vm.history.collectAsState()

    if (history.isEmpty()) {
        EmptyState("Belum ada riwayat absensi")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(history, key = { it.id }) { item -> HistoryItem(item) }
    }
}

@Composable
private fun HistoryItem(item: AttendanceDto) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(formatDate(item.date), fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Masuk: ${formatTime(item.checkIn)}")
                Text("Pulang: ${formatTime(item.checkOut)}")
            }
            val late = item.status == "terlambat"
            Text(
                text = if (late) "Terlambat" else "Tepat waktu",
                color = if (late) Red else Green,
                fontSize = 13.sp
            )
        }
    }
}

// ------------------------------------------------------------ Izin/Cuti

@Composable
fun LeaveScreen(vm: AttendanceViewModel) {
    val leaves by vm.leaves.collectAsState()
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Button(
            onClick = { showDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Ajukan Izin / Sakit / Cuti")
        }

        if (leaves.isEmpty()) {
            EmptyState("Belum ada pengajuan")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(leaves, key = { it.id }) { item -> LeaveItem(item) }
            }
        }
    }

    if (showDialog) {
        LeaveDialog(
            onDismiss = { showDialog = false },
            onSubmit = { type, start, end, reason ->
                showDialog = false
                vm.submitLeave(type, start, end, reason)
            }
        )
    }
}

@Composable
private fun LeaveItem(item: LeaveDto) {
    val statusColor = when (item.status) {
        "disetujui" -> Green
        "ditolak" -> Red
        else -> Orange
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    item.type.replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    item.status.replaceFirstChar { it.uppercase() },
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Text("${item.startDate} s/d ${item.endDate}", fontSize = 13.sp)
            Text(item.reason, color = Color.Gray, fontSize = 13.sp)
        }
    }
}

@Composable
private fun LeaveDialog(
    onDismiss: () -> Unit,
    onSubmit: (type: String, start: String, end: String, reason: String) -> Unit
) {
    var type by remember { mutableStateOf("izin") }
    var start by remember { mutableStateOf(todayString()) }
    var end by remember { mutableStateOf(todayString()) }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val datePattern = remember { Regex("""\d{4}-\d{2}-\d{2}""") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengajuan Izin / Cuti") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf("izin", "sakit", "cuti").forEach { t ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { type = t }
                        ) {
                            RadioButton(selected = type == t, onClick = { type = t })
                            Text(t.replaceFirstChar { it.uppercase() })
                        }
                    }
                }
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Tanggal mulai (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("Tanggal selesai (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Alasan") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = Red, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val s = start.trim()
                val e = end.trim()
                error = when {
                    !datePattern.matches(s) || !datePattern.matches(e) ->
                        "Format tanggal harus yyyy-MM-dd"
                    e < s -> "Tanggal selesai tidak boleh sebelum tanggal mulai"
                    reason.isBlank() -> "Alasan wajib diisi"
                    else -> null
                }
                if (error == null) onSubmit(type, s, e, reason)
            }) {
                Text("Kirim")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun EmptyState(text: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text, color = Color.Gray)
    }
}
