package com.example.WGuard

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.WGuard.ui.navigate.Navigate
import com.example.WGuard.ui.theme.ThemePreferences
import com.example.WGuard.ui.theme.WGuardTheme
class MainActivity : ComponentActivity() {

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkMode by rememberSaveable {
                mutableStateOf(
                    ThemePreferences.isDarkMode(this)
                )
            }
            WGuardTheme(
                darkTheme = isDarkMode,
                dynamicColor = true
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Navigate(
                        onThemeChanged = { enabled ->
                            ThemePreferences.setDarkMode(
                                this@MainActivity,
                                enabled
                            )
                            isDarkMode = enabled
                        }
                    )
                }
            }
        }
    }
}