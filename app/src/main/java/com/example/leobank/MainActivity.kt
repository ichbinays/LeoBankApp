package com.example.leobank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.leobank.presentation.navigation.LeoBankApp
import com.example.leobank.ui.theme.LeoBankTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LeoBankTheme {
                LeoBankApp()
            }
        }
    }
}
