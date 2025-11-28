package com.webupclose.carslist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.webupclose.carslist.presentation.carlist.CarListScreen
import com.webupclose.carslist.presentation.carlist.CarListScreenTest
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "car_list"
                    ) {
                        composable("car_list") {
                            CarListScreen()
                        }

                        // Tu peux ajouter d'autres écrans ici
                        // composable("car_detail/{carId}") { ... }
                    }
                }
            }
        }
    }
}