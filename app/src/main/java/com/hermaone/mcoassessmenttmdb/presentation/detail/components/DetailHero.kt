package com.hermaone.mcoassessmenttmdb.presentation.detail.components

import android.content.Context
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.detail.model.VideoKind
import com.hermaone.mcoassessmenttmdb.presentation.common.ShimmerBox
import com.hermaone.mcoassessmenttmdb.presentation.detail.TrailerPlayback
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbDarkBlue
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbLightBlue
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

private const val HERO_RATIO = 16f / 9f

/**
 * The 16:9 top of the Detail screen: the trailer when there is one, played inline on tap,
 * otherwise the backdrop. Waits on the videos call, and on the detail call for the backdrop.
 */
@Composable
fun DetailHero(
    trailer: ScreenState<Video?>,
    detail: ScreenState<MediaDetail>,
    playback: TrailerPlayback,
    onPlay: () -> Unit,
    onPlaybackError: () -> Unit,
    onWatchOnYouTube: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(HERO_RATIO)
            .background(TmdbDarkBlue),
    ) {
        val video = (trailer as? ScreenState.Success)?.data
        when {
            trailer is ScreenState.Loading || trailer is ScreenState.Default -> HeroSkeleton()
            video != null -> when (playback) {
                TrailerPlayback.IDLE -> TrailerThumbnail(video, onPlay)
                TrailerPlayback.PLAYING -> InlineYouTubePlayer(
                    videoKey = video.key,
                    onError = onPlaybackError,
                    modifier = Modifier.fillMaxSize(),
                )

                TrailerPlayback.FAILED -> TrailerUnplayable(video, onWatchOnYouTube)
            }

            // No trailer, or the videos call failed: the landscape cover takes its place
            else -> Backdrop(detail)
        }
    }
}

@Composable
private fun HeroSkeleton() {
    ShimmerBox(shape = RectangleShape, modifier = Modifier.fillMaxSize())
}

@Composable
private fun TrailerThumbnail(video: Video, onPlay: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
        )
        Surface(
            onClick = onPlay,
            shape = CircleShape,
            color = TmdbLightBlue,
            contentColor = TmdbDarkBlue,
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_play),
                    contentDescription = stringResource(R.string.detail_play_trailer),
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

/** The player failed, usually because the owner blocks embedding. YouTube itself can still play it. */
@Composable
private fun TrailerUnplayable(video: Video, onWatchOnYouTube: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TmdbDarkBlue.copy(alpha = 0.85f)),
        )
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.detail_trailer_unplayable_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.detail_trailer_unplayable_message),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onWatchOnYouTube,
                colors = ButtonDefaults.buttonColors(containerColor = TmdbLightBlue, contentColor = TmdbDarkBlue),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(stringResource(R.string.detail_watch_on_youtube))
            }
        }
    }
}

@Composable
private fun Backdrop(detail: ScreenState<MediaDetail>) {
    when (detail) {
        is ScreenState.Success -> {
            val backdropUrl = detail.data.backdropUrl
            if (backdropUrl == null) {
                HeroPlaceholder()
            } else {
                AsyncImage(
                    model = backdropUrl,
                    contentDescription = stringResource(R.string.detail_backdrop, detail.data.title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        ScreenState.Loading, ScreenState.Default -> HeroSkeleton()
        else -> HeroPlaceholder()
    }
}

@Composable
private fun HeroPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
            painter = painterResource(R.drawable.ic_movie),
            contentDescription = null,
            tint = TmdbLightBlue.copy(alpha = 0.6f),
            modifier = Modifier.size(48.dp),
        )
    }
}

/**
 * YouTube's IFrame player. Created only once the user taps Play, and it starts right away.
 * It follows the screen's lifecycle, so it pauses when the app goes to the background.
 */
@Composable
private fun InlineYouTubePlayer(videoKey: String, onError: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnError by rememberUpdatedState(onError)

    val playerView = remember(videoKey) {
        YouTubePlayerView(context).apply {
            enableAutomaticInitialization = false
            val options = IFramePlayerOptions.Builder(context)
                .controls(1)
                .rel(0)
                .fullscreen(0)
                .build()
            initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        youTubePlayer.loadVideo(videoKey, 0f)
                    }

                    override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                        currentOnError()
                    }
                },
                options,
            )
        }
    }

    DisposableEffect(lifecycle, playerView) {
        lifecycle.addObserver(playerView)
        onDispose {
            lifecycle.removeObserver(playerView)
            playerView.release()
        }
    }

    AndroidView(
        factory = { TouchOwningFrameLayout(it).apply { addView(playerView) } },
        modifier = modifier,
    )
}

/**
 * Keeps the page's scroll from taking over drags that start on the player, which its settings
 * menus and seek bar need.
 */
private class TouchOwningFrameLayout(context: Context) : FrameLayout(context) {
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            parent?.requestDisallowInterceptTouchEvent(true)
        }
        return super.dispatchTouchEvent(event)
    }
}

@Preview
@Composable
private fun DetailHeroPreview() {
    val video = Video("key", "Official Trailer", VideoKind.TRAILER, official = true)
    MCOAssessmentTMDBTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailHero(ScreenState.Success(video), ScreenState.Loading, TrailerPlayback.IDLE, {}, {}, {})
            DetailHero(ScreenState.Success(video), ScreenState.Loading, TrailerPlayback.FAILED, {}, {}, {})
            DetailHero(ScreenState.Loading, ScreenState.Loading, TrailerPlayback.IDLE, {}, {}, {})
        }
    }
}
