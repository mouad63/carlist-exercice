package com.webupclose.carslist.presentation.carlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CarListScreen(viewModel: CarListViewModel = hiltViewModel()) {

    // Collect UI state from ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing),
        onRefresh = { viewModel.loadCars(isPullToRefresh = true) }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            val screenWidth = maxWidth

            val horizontalPadding = if (screenWidth < 600.dp) 16.dp else 32.dp
            val textSize = if (screenWidth < 600.dp) 16.sp else 20.sp
            val spacingSmall = if (screenWidth < 600.dp) 8.dp else 12.dp
            val spacingLarge = if (screenWidth < 600.dp) 16.dp else 24.dp
            val buttonHeight = if (screenWidth < 600.dp) 40.dp else 50.dp

            when (uiState) {
                is CarListUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is CarListUiState.Success -> {
                    val cars = (uiState as CarListUiState.Success).list
                    if (cars.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Aucune voiture trouvée 🚗", fontSize = textSize)
                                Spacer(modifier = Modifier.height(spacingSmall))
                                Text(
                                    "Essayez de changer les filtres ou rafraîchissez la liste.",
                                    fontSize = textSize
                                )
                                Spacer(modifier = Modifier.height(spacingLarge))
                                Button(
                                    onClick = { viewModel.loadCars() },
                                    modifier = Modifier.height(buttonHeight)
                                ) {
                                    Text("Rafraîchir", fontSize = textSize)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = horizontalPadding, vertical = spacingLarge)
                        ) {
                            items(cars) { car ->
                                Text(
                                    text = car.name,
                                    fontSize = textSize,
                                    modifier = Modifier.padding(vertical = spacingSmall)
                                )
                            }
                        }
                    }
                }

                is CarListUiState.Error -> {
                    val message = (uiState as CarListUiState.Error).message
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Oups! Nous n'avons pas pu charger les voitures 😔", fontSize = textSize)
                            Spacer(modifier = Modifier.height(spacingSmall))
                            Text(message ?: "Erreur inconnue", fontSize = textSize)
                            Button(
                                onClick = { viewModel.loadCars() },
                                modifier = Modifier.height(buttonHeight)
                            ) {
                                Text("Réessayer", fontSize = textSize)
                            }
                        }
                    }
                }
            }
        }
    }
}
