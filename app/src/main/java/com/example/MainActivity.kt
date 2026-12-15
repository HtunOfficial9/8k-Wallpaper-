package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.WallpaperRepository
import com.example.ui.ai.AiWallpaperViewModel
import com.example.ui.navigation.NavGraph
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.configureAppCheck
import com.google.firebase.FirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private val repository = WallpaperRepository()
    private val aiViewModel: AiWallpaperViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
            configureAppCheck(this, intent)
        } catch (e: Exception) {
            Log.e("MainActivity", "Initialization error", e)
        }

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                var isAuthenticated by remember {
                    mutableStateOf(
                        try {
                            Firebase.auth.currentUser != null
                        } catch (e: Exception) {
                            true
                        }
                    )
                }

                if (!isAuthenticated) {
                    AuthScreen(
                        onSignInSuccess = {
                            isAuthenticated = true
                        }
                    )
                } else {
                    NavGraph(
                        repository = repository,
                        aiViewModel = aiViewModel
                    )
                }
            }
        }
    }
}
