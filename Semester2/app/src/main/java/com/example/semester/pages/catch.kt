package com.example.semester.pages

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.semester.Footer
import com.example.semester.Header
import com.example.semester.MainViewModel
import com.example.semester.R
import kotlinx.coroutines.launch


@SuppressLint("DiscouragedApi")
@Composable
fun Catch(viewModel: MainViewModel) {
    LaunchedEffect(Unit) {
        viewModel.startTimer()
        viewModel.generateMonFromInt()
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { Header(viewModel) },
        modifier = Modifier.fillMaxSize(),
        bottomBar = { Footer(viewModel) }

    ) {
        innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
                Image(
                    painter = painterResource(id = R.drawable.background),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

            val mon = viewModel.currentMon
            val drawableId = context.resources.getIdentifier(mon.drawableName, "drawable", context.packageName)

            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = drawableId),
                    contentDescription = "Mon type ${mon.type}",
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.Center)
                        .offset(y = 150.dp)
                )
                Image(
                    painter = painterResource(id = drawableId),
                    contentDescription = "Mon type ${mon.type}",
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.Center)
                        .offset(y = 150.dp)
                        .alpha(0.5f),
                    colorFilter = if (mon.color == Color.Unspecified) null else ColorFilter.tint(mon.color)
                )
            }


            if (viewModel.timeLeft > 1) {
                    Image(
                        painter = painterResource(id = R.drawable.bush),
                        contentDescription = "Clickable Image",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 170.dp)
                            .size(800.dp)
                            .clickable {
                                 viewModel.clickBush()
                                viewModel.playSound(context, R.raw.bush_sound)
                                scope.launch {
                                    viewModel.saveAllSafely()
                                }
                            }
                    )
                }
            }
        }
    }
