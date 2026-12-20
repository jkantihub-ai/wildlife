package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.WildlifeViewModel
import com.example.ui.screens.WildlifeApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enables edge-to-edge rendering with immersive window insets
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val model: WildlifeViewModel = viewModel()
                
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    WildlifeApp(
                        viewModel = model,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
