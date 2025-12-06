package com.example.semester.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.semester.Footer
import com.example.semester.Header
import com.example.semester.MainViewModel
import com.example.semester.R

@Composable
fun Shop(viewModel: MainViewModel) {
    Scaffold(
        topBar = { Header(viewModel) },
        bottomBar = { Footer(viewModel) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val context = LocalContext.current
        Image(
            painter = painterResource(id = R.drawable.shop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(text = "Welcome to the Shop!", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)

            // Example of shop items
            Text("Scissors Level ${viewModel.upgradeLevelMining.intValue}", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Button(onClick = { viewModel.buyUpgrade(1, context)
                viewModel.playSound(context, R.raw.purchase)},
                enabled = viewModel.gold.intValue >= viewModel.upgradeLevelMining.intValue*10) {
                Text("Upgrade Scissors 1.3x     ${viewModel.upgradeLevelMining.intValue*10} gold")
            }
            Text("Auto Mine Level ${viewModel.upgradeLevelAuto.intValue}", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Button(onClick = { viewModel.buyUpgrade(2, context)
                viewModel.playSound(context, R.raw.purchase)},
                enabled = viewModel.gold.intValue >= viewModel.upgradeLevelAuto.intValue*10) {
                Text("Upgrade Auto Mining Speed +1     ${viewModel.upgradeLevelAuto.intValue*10} gold")
            }
            Text("Gold Rate Level ${viewModel.upgradeLevelGold.intValue}", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Button(onClick = { viewModel.buyUpgrade(3, context)
                viewModel.playSound(context, R.raw.purchase)},
                enabled = viewModel.gold.intValue >= viewModel.upgradeLevelGold.intValue*10) {
                Text("Upgrade Gold Rate 1.1x     ${viewModel.upgradeLevelGold.intValue*10} gold")
            }
            Button(
                onClick = {
                    viewModel.buyUpgrade(4, context)
                    viewModel.playSound(context, R.raw.motion)
                },
                enabled = viewModel.gold.intValue >= 500 && !viewModel.motionSensorEnabled.value
            ) {
                Text(
                    text = if(viewModel.motionSensorEnabled.value) "Motion Sensor Activated"
                    else "Buy Motion Sensor (500 gold)"
                )
            }
            Button(
                onClick = {
                    viewModel.resetGame()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier
                    .padding(vertical = 100.dp)
            ) {
                Text("Reset Game", color = Color.White)
            }
        }
    }
}
