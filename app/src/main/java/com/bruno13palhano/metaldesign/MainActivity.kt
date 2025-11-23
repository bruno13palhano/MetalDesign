package com.bruno13palhano.metaldesign

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bruno13palhano.metaldesign.ui.navigation.AppNavigation
import com.bruno13palhano.metaldesign.ui.theme.MetalDesignTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MetalDesignTheme {
                AppNavigation()
            }
        }
    }
}
