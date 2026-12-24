package com.novaweather.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.novaweather.app.ui.theme.NovaTheme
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
    val lavender = NovaTheme.colors.textSecondary

    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = NovaTheme.colors.card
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
                    color = NovaTheme.colors.textPrimary,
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
                        NovaTheme.colors.highlight
                    else lavender,
                    fontSize = 28.sp
                )
            }
            }
        }
    }
}
