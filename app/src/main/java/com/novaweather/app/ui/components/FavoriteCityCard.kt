package com.novaweather.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.City

@Composable
fun FavoriteCityCard(
    city: City,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val lavender = Color(0xFFE9D5FF)

    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = city.name,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = listOfNotNull(
                        city.region,
                        city.country
                    ).joinToString(", "),
                    color = lavender,
                    fontSize = 13.sp
                )
            }

            if (city.id != -1L) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.semantics {
                    contentDescription =
                        if (isFavorite)
                            "Remove ${city.name} from favorites"
                        else
                            "Add ${city.name} to favorites"
                }
            ) {
                Text(
                    text = if (isFavorite) "♥" else "♡",
                    color = if (isFavorite)
                        Color(0xFFFFD166)
                    else lavender,
                    fontSize = 28.sp
                )
            }
            }
        }
    }
}
