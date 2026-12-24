package com.example.absensikaryawan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.absensikaryawan.ui.AbsensiApp
import com.example.absensikaryawan.ui.AttendanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: AttendanceViewModel = viewModel()
            AbsensiApp(vm)
        }
    }
}
