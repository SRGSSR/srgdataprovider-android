package ch.srgssr.dataprovider.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import ch.srgssr.dataprovider.demo.ui.theme.DemoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        setContent {
            DemoTheme {
                val viewModel: LatestEpisodesViewModel = viewModel()

                LatestEpisodesScreen(medias = viewModel.latestEpisodes.collectAsLazyPagingItems())
            }
        }
    }
}
