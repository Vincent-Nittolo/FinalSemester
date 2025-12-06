package com.example.semester.pages

import com.example.semester.MainViewModel
import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.semester.Footer
import com.example.semester.Header
import com.example.semester.R


@SuppressLint("DiscouragedApi")
@Composable
fun Mons(viewModel: MainViewModel) {

    val context = LocalContext.current
    val collected = viewModel.collected
    val colorList = viewModel.colorList
    Scaffold(
        topBar = { Header(viewModel) },
        bottomBar = { Footer(viewModel) }
    ) { innerPadding ->  // <-- capture the padding here
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)  // <-- apply the padding to your content
        ) {
            Image(
                painter = painterResource(id = R.drawable.background2),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            for (i in 1..9) {
                Row {
                    val id1 = "mon$i"
                    val imageId =
                        context.resources.getIdentifier(id1, "drawable", context.packageName)
                    Image(
                        painter = painterResource(id = imageId),
                        contentDescription = null,
                        modifier = Modifier
                            .size(50.dp)
                            .offset(x = 0.dp, y = (80 * (i) - 60).dp)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 30.dp, start = 60.dp, end = 15.dp),
                    verticalArrangement = Arrangement.spacedBy(56.dp)
                ) {
                    var index = 10
                    for (i in 1..9) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (j in 0..9) {

                                val id1 = "mon$i"
                                val imageId = context.resources.getIdentifier(
                                    id1,
                                    "drawable",
                                    context.packageName
                                )

                                val tint = if (collected[index] == 0)
                                    Color.Black
                                else
                                    colorList[j]

                                Image(
                                    painter = painterResource(id = imageId),
                                    contentDescription = null,
                                    modifier = Modifier.size(25.dp),
                                    colorFilter = ColorFilter.tint(tint)
                                )
                                index++
                            }
                        }
                    }
                }
            }
        }
    }
}
