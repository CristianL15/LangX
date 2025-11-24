package com.langx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.data.repository.UserRepository
import com.langx.app.navigation.NavGraph
import com.langx.app.navigation.Screen
import com.langx.app.ui.auth.AuthState
import com.langx.app.ui.auth.AuthViewModel
import com.langx.app.ui.theme.LangXTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var auth: FirebaseAuth
    
    @Inject
    lateinit var userRepository: UserRepository
    
    private var presenceUpdateJob: Job? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Marcar usuario como online de forma asíncrona (no bloquea onCreate)
        auth.currentUser?.uid?.let { uid ->
            android.util.Log.d("MainActivity", "onCreate: Setting user $uid online")
            lifecycleScope.launch {
                try {
                    userRepository.updateUserOnlineStatus(uid, true)
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Error updating online status", e)
                }
            }
        }
        
        setContent {
            LangXTheme {
                LangXApp()
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Usuario vuelve a la app - marcar como online inmediatamente y comenzar actualizaciones
        auth.currentUser?.uid?.let { uid ->
            android.util.Log.d("MainActivity", "onResume: Setting user $uid online immediately")
            lifecycleScope.launch {
                try {
                    // Actualización inmediata
                    userRepository.updateUserOnlineStatus(uid, true)
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Error updating online status", e)
                }
            }
            // Luego comenzar actualizaciones periódicas
            startPresenceUpdates(uid)
        }
    }
    
    override fun onPause() {
        super.onPause()
        // Usuario sale de la app - detener actualizaciones y marcar como offline
        stopPresenceUpdates()
        auth.currentUser?.uid?.let { uid ->
            android.util.Log.d("MainActivity", "onPause: Setting user $uid offline immediately")
            lifecycleScope.launch {
                try {
                    userRepository.updateUserOnlineStatus(uid, false)
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Error updating offline status", e)
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // App se cierra - detener actualizaciones y marcar como offline
        stopPresenceUpdates()
        auth.currentUser?.uid?.let { uid ->
            android.util.Log.d("MainActivity", "onDestroy: Setting user $uid offline immediately")
            lifecycleScope.launch {
                try {
                    userRepository.updateUserOnlineStatus(uid, false)
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Error updating offline status", e)
                }
            }
        }
    }
    
    private fun startPresenceUpdates(uid: String) {
        // Cancelar job anterior si existe
        presenceUpdateJob?.cancel()
        
        // Crear nuevo job que actualice cada 15 segundos
        presenceUpdateJob = lifecycleScope.launch {
            while (true) {
                userRepository.updateUserOnlineStatus(uid, true)
                android.util.Log.d("MainActivity", "Presence heartbeat for user $uid")
                delay(15000) // Actualizar cada 15 segundos
            }
        }
    }
    
    private fun stopPresenceUpdates() {
        presenceUpdateJob?.cancel()
        presenceUpdateJob = null
        android.util.Log.d("MainActivity", "Stopped presence updates")
    }
}

@Composable
fun LangXApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.authState.collectAsState()
    
    // Determinar pantalla inicial basado en estado de autenticación
    val startDestination = when (authState) {
        is AuthState.Authenticated -> Screen.Main.route
        is AuthState.Unauthenticated -> Screen.Splash.route
        else -> Screen.Splash.route
    }
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (authState) {
                is AuthState.Idle, is AuthState.Loading -> {
                    CircularProgressIndicator()
                }
                else -> {
                    NavGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}