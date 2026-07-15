package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.EmailDatabase
import com.example.data.EmailRepository
import com.example.service.GeminiTextTransformer
import com.example.ui.ToneTransformerScreen
import com.example.ui.ToneTransformerViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Database & Repository (SOLID: Dependency Inversion)
        val database = EmailDatabase.getDatabase(this)
        val repository = EmailRepository(database.emailDao())

        // 2. Instantiate our concrete AI Text Transformer
        val textTransformer = GeminiTextTransformer()

        // 3. Create our ViewModel using Factory Injection
        val viewModelFactory = ToneTransformerViewModel.Factory(repository, textTransformer)
        val viewModel: ToneTransformerViewModel by viewModels { viewModelFactory }

        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ToneTransformerScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
