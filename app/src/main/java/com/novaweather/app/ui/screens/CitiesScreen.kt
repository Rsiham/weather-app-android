package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.City
import com.novaweather.app.ui.viewmodel.WeatherUiState

@Composable
fun CitiesScreen(
    state: WeatherUiState,
    onSearch: (String) -> Unit,
    onSelectCity: (City) -> Unit
) {
    val lavender = Color(0xFFE9D5FF)
    val panel = Color.White.copy(alpha = 0.12f)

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
                "Cities",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Find your next destination",
                color = lavender
            )
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearch,
                placeholder = {
                    Text("Search a city...", color = lavender)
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
                Text(error, color = lavender)
            }
        }

        items(state.cities, key = { it.id }) { city ->
            Card(
                onClick = { onSelectCity(city) },
                colors = CardDefaults.cardColors(
                    containerColor = panel
                )
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        city.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        listOfNotNull(city.region, city.country)
                            .joinToString(", "),
                        color = lavender
                    )
                }
            }
        }

        state.selectedCity?.let { city ->
            item {
                Text(
                    "Selected city",
                    color = lavender,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(10.dp))

                Card(
                    onClick = { onSelectCity(city) },
                    colors = CardDefaults.cardColors(
                        containerColor = panel
                    )
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            city.name,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            listOfNotNull(city.region, city.country)
                                .joinToString(", "),
                            color = lavender
                        )
                    }
                }
            }
        }
    }
}
