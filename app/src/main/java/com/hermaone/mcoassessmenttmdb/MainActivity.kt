package com.hermaone.mcoassessmenttmdb

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hermaone.mcoassessmenttmdb.presentation.discover.DiscoverMovieRoute
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MCOAssessmentTMDBTheme {
                DiscoverMovieRoute(
                    // TODO: replace with navigation to the movie detail screen
                    onNavigateToDetail = { movieId ->
                        Toast.makeText(this, "Movie $movieId", Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }
    }
}
