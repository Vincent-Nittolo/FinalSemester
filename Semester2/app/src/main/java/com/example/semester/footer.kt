package com.example.semester

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalContext


@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun Footer(
    viewModel: MainViewModel
) {
    BottomAppBar(
    modifier = Modifier.height(80.dp),
    containerColor = viewModel.getBottomBarColor()
    ) {
        val context = LocalContext.current

        if (viewModel.isCatchEnabled) {
            Button(
                onClick = {
                    viewModel.handleCatchSafe(context)
                    viewModel.playSound(context, R.raw.caught)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewModel.currentNumber / 100 == 0) Color.Blue else Color.Red
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (viewModel.currentNumber / 100 == 0) "Open" else "Catch!"
                )
            }
        }

        else{
            Button(
                onClick = { viewModel.currentPage = 1 },
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) { Text("Explore") }

            Button(
                onClick = { viewModel.currentPage = 2 },
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) { Text("My Pals") }

            Button(
                onClick = { viewModel.currentPage = 3 },
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) { Text("Shop") }


        }


    }
}