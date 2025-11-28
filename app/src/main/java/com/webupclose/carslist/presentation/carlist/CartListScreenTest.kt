package com.webupclose.carslist.presentation.carlist

// Assure-toi d'ajouter la dépendance dans build.gradle (module):
// implementation "com.google.accompanist:accompanist-swiperefresh:0.30.1"

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

@Composable
fun CarListScreenTest(viewModel: CarListViewModel = hiltViewModel()) {

    var isRefreshing by remember { mutableStateOf(false) }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing),
        onRefresh = {
            isRefreshing = true
            viewModel.loadCars()
        }
    ) {
        when (val state = viewModel.uiState.value) {
            is CarListUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is CarListUiState.Success -> {
                LaunchedEffect(state.list) { isRefreshing = false }

                if (state.list.isEmpty()) {
                    // Affichage convivial si la liste est vide
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Aucune voiture trouvée 🚗")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Essayez de changer les filtres ou rafraîchissez la liste.")
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadCars() }) {
                                Text(text = "Rafraîchir")
                            }
                        }
                    }
                } else {
                    // Affichage normal des éléments
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        items(state.list) { car ->
                            Text(text = car.name, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            is CarListUiState.Error -> {
                LaunchedEffect(state.message) { isRefreshing = false }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Oups! Nous n'avons pas pu charger les voitures 😔")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = state.message ?: "Erreur inconnue", modifier = Modifier.padding(bottom = 16.dp))
                        Button(onClick = { viewModel.loadCars() }) {
                            Text(text = "Réessayer")
                        }
                    }
                }
            }
        }
    }
}