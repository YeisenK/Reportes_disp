package com.pryfinadisp.reportes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pryfinadisp.reportes.ui.navigation.ReportesApp
import com.pryfinadisp.reportes.ui.theme.ReportesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReportesTheme {
                ReportesApp()
            }
        }
    }
}
