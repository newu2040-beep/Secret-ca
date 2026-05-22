package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.ui.CalculatorScreen
import com.example.ui.SetupVaultScreen
import com.example.ui.VaultScreen
import com.example.ui.theme.SecretCalcVaultTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.VaultViewModel

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "vault-database"
        ).build()
        
        settingsRepository = SettingsRepository(applicationContext)

        setContent {
            SecretCalcVaultTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "calculator",
                        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) },
                        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) },
                        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) },
                        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) }
                    ) {
                        composable("calculator") {
                            val calculatorViewModel = viewModel<CalculatorViewModel>(
                                factory = object : ViewModelProvider.Factory {
                                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                        return CalculatorViewModel(settingsRepository) as T
                                    }
                                }
                            )
                            CalculatorScreen(
                                viewModel = calculatorViewModel,
                                onNavigateToVault = { navController.navigate("vault") },
                                onNavigateToSetup = { navController.navigate("setup") }
                            )
                        }
                        
                        composable("setup") {
                            SetupVaultScreen(
                                settingsRepository = settingsRepository,
                                onSetupComplete = { 
                                     navController.navigate("vault") {
                                         popUpTo("calculator")
                                     } 
                                }
                            )
                        }

                        composable("vault") {
                            val vaultViewModel = viewModel<VaultViewModel>(
                                factory = object : ViewModelProvider.Factory {
                                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                        return VaultViewModel(application, database) as T
                                    }
                                }
                            )
                            VaultScreen(
                                viewModel = vaultViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
