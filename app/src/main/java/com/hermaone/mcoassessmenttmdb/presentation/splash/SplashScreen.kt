package com.hermaone.mcoassessmenttmdb.presentation.splash

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.ui.theme.SplashAttribution
import com.hermaone.mcoassessmenttmdb.ui.theme.SplashProgressTrack
import com.hermaone.mcoassessmenttmdb.ui.theme.SplashTagline
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbDarkBlue
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbLightBlue
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val SPLASH_DURATION_MILLIS = 1_500L

/** Branded splash shown after the system splash screen. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MILLIS.milliseconds)
        currentOnFinished()
    }

    // The splash is dark in both themes, so force light system bar icons while it is visible
    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity) {
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        onDispose { activity?.enableEdgeToEdge() }
    }

    SplashBody()
}

@Composable
private fun SplashBody() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TmdbDarkBlue)
            .safeDrawingPadding()
            .padding(start = 32.dp, end = 32.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        ) {
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(120.dp),
            )
            Text(
                text = stringResource(R.string.splash_tagline),
                color = SplashTagline,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
            LinearProgressIndicator(
                modifier = Modifier
                    .width(120.dp)
                    .height(4.dp),
                color = TmdbLightBlue,
                trackColor = SplashProgressTrack,
            )
        }
        Text(
            text = stringResource(R.string.splash_attribution),
            color = SplashAttribution,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview
@Composable
private fun SplashContentPreview() {
    SplashBody()
}
