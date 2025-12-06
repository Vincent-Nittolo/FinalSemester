
package com.example.semester.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.semester.Footer
import com.example.semester.Header
import com.example.semester.MainViewModel
import kotlinx.coroutines.launch


@Composable
fun Settings(viewModel: MainViewModel) {
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { Header(viewModel) },
        bottomBar = { Footer(viewModel) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Volume
            Text("Volume: ${(viewModel.volume.floatValue * 100).toInt()}%", fontSize = 20.sp)
            Slider(
                value = viewModel.volume.floatValue * 100,
                onValueChange = { newValue ->
                    viewModel.setVolumeFromPercent(newValue)
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..100f
            )

            // Notifications
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enable Notifications", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Switch(
                    checked = viewModel.notificationsEnabled.value,
                    onCheckedChange = { enabled ->
                        viewModel.notificationsEnabled.value = enabled
                        scope.launch {
                            viewModel.saveAllSafely()
                        }
                    }
                )
            }

            // Top bar color sliders
            Text("Top Bar Color (RGB)", fontSize = 20.sp)
            Slider(
                value = viewModel.topBarColorR.floatValue,
                onValueChange = { newValue ->
                    viewModel.topBarColorR.floatValue = newValue
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = Color.Red)
            )
            Slider(
                value = viewModel.topBarColorG.floatValue,
                onValueChange = { newValue ->
                    viewModel.topBarColorG.floatValue = newValue
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = Color.Green)
            )
            Slider(
                value = viewModel.topBarColorB.floatValue,
                onValueChange = { newValue ->
                    viewModel.topBarColorB.floatValue = newValue
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = Color.Blue)
            )

            // Bottom bar color sliders
            Text("Bottom Bar Color (RGB)", fontSize = 20.sp)
            Slider(
                value = viewModel.bottomBarColorR.floatValue,
                onValueChange = { newValue ->
                    viewModel.bottomBarColorR.floatValue = newValue
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = Color.Red)
            )
            Slider(
                value = viewModel.bottomBarColorG.floatValue,
                onValueChange = { newValue ->
                    viewModel.bottomBarColorG.floatValue = newValue
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = Color.Green)
            )
            Slider(
                value = viewModel.bottomBarColorB.floatValue,
                onValueChange = { newValue ->
                    viewModel.bottomBarColorB.floatValue = newValue
                    scope.launch {
                        viewModel.saveAllSafely()
                    }
                },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(thumbColor = Color.Blue)
            )
        }
    }
}





