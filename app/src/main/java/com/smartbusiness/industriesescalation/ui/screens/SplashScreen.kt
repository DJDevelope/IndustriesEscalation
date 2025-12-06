package com.smartbusiness.industriesescalation.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import com.smartbusiness.industriesescalation.R


@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {

    LaunchedEffect(Unit) {
        delay(2000L) // Show splash for 2 seconds
        onSplashFinished()
    }

    Box(
        modifier = Modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.indus),
            contentDescription = "Splash Image",
            modifier = Modifier
                .fillMaxHeight()      // Height fills completely
                .fillMaxWidth(),  // Width adjusts automatically
            contentScale = ContentScale.FillBounds  // No cropping, full image visible
        )
    }
}
