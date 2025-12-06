package com.example.semester

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Header(
    viewModel: MainViewModel,
    //onSettingsClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Gold
                Text(
                    text = "Gold: ${viewModel.gold.intValue}",
                    color = Color.White,
                    fontSize = 20.sp
                )
                Text(
                    text = "Speed: ${"%.1f".format(1.3.pow(viewModel.upgradeLevelMining.intValue-1))}",
                    color = Color.White,
                    fontSize = 20.sp
                )


                // Center: Timer
                Text(
                    text = viewModel.formatTime(viewModel.timeLeft),
                    color = Color.White,
                    fontSize = 20.sp
                )

                // Right: Settings button
                IconButton(onClick = { viewModel.currentPage = 4 }) {
                    Icon(
                       imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = viewModel.getTopBarColor()
        )
    )
}


