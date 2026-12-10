package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AlphaDatabase
import com.example.data.remote.NetworkModule
import com.example.data.repository.AlphaRepository
import com.example.ui.AlphaApp
import com.example.ui.theme.AlphaPlusTheme
import com.example.ui.viewmodel.AlphaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val database = AlphaDatabase.getInstance(applicationContext)
        val repository = AlphaRepository(
            api = NetworkModule.xtreamApiService,
            dao = database.alphaDao()
        )

        setContent {
            AlphaPlusTheme {
                val alphaViewModel: AlphaViewModel = viewModel(
                    factory = AlphaViewModel.Factory(repository)
                )
                AlphaApp(viewModel = alphaViewModel)
            }
        }
    }
}
