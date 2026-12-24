package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.novaweather.app.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.City
import com.novaweather.app.ui.components.FavoriteCityCard
import com.novaweather.app.ui.viewmodel.WeatherUiState

@Composable
fun CitiesScreen(
    state: WeatherUiState,
    onSearch: (String) -> Unit,
    onSelectCity: (City) -> Unit,
    onSetFavorite: (City, Boolean) -> Unit
) {
    val lavender = Color(0xFFE9D5FF)
    val favoriteIds = state.favorites.map { it.id }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF21133D),
                        Color(0xFF6842A9)
                    )
                )
            ),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                stringResource(R.string.nav_cities),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                stringResource(R.string.find_destination),
                color = lavender
            )
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearch,
                placeholder = {
                    Text(stringResource(R.string.search_city), color = lavender)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = lavender,
                    unfocusedBorderColor = lavender.copy(alpha = 0.5f),
                    cursorColor = Color.White
                )
            )
        }

        if (state.isSearching) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = lavender
                )
            }
        }

        state.searchError?.let { error ->
            item {
                Text(stringResource(error), color = lavender)
            }
        }

        state.favoritesError?.let { error ->
            item {
                Text(stringResource(error), color = Color(0xFFFFB4AB))
            }
        }

        if (state.searchQuery.isNotBlank()) {
            items(
                state.cities,
                key = { "search-${it.id}" }
            ) { city ->
                val isFavorite = city.id in favoriteIds

                FavoriteCityCard(
                    city = city,
                    isFavorite = isFavorite,
                    onSelect = { onSelectCity(city) },
                    onToggleFavorite = {
                        onSetFavorite(city, !isFavorite)
                    }
                )
            }
        } else {
            state.selectedCity?.let { city ->
                item {
                    Text(
                        stringResource(R.string.selected_city),
                        color = lavender,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    val isFavorite = city.id in favoriteIds

                    FavoriteCityCard(
                        city = city,
                        isFavorite = isFavorite,
                        onSelect = { onSelectCity(city) },
                        onToggleFavorite = {
                            onSetFavorite(city, !isFavorite)
                        }
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.my_favorites),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${state.favorites.size} cities",
                        color = lavender,
                        fontSize = 13.sp
                    )
                }
            }

            if (state.favoritesLoading) {
                item {
                    CircularProgressIndicator(color = lavender)
                }
            } else if (state.favorites.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Text(
                            stringResource(R.string.no_favorites),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            stringResource(R.string.favorites_hint),
                            color = lavender,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            items(
                state.favorites,
                key = { "favorite-${it.id}" }
            ) { city ->
                FavoriteCityCard(
                    city = city,
                    isFavorite = true,
                    onSelect = { onSelectCity(city) },
                    onToggleFavorite = {
                        onSetFavorite(city, false)
                    }
                )
            }
        }
    }
}
