package com.example.levelshoesapp.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalConfiguration
import com.example.levelshoesapp.presentation.navigation.RootNavigationGraph
import com.example.levelshoesapp.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                val currentLocale : Locale = LocalConfiguration.current.locales[0]
                RootNavigationGraph(currentLocale)
            }
        }
    }
}
