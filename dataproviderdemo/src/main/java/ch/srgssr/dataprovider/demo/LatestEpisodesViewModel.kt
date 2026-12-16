package ch.srgssr.dataprovider.demo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import ch.srg.dataProvider.integrationlayer.data.remote.Media
import ch.srg.dataProvider.integrationlayer.dependencies.modules.IlServiceModule
import ch.srg.dataProvider.integrationlayer.dependencies.modules.OkHttpModule
import ch.srg.dataProvider.integrationlayer.request.IlHost
import ch.srg.dataProvider.integrationlayer.request.parameters.Bu
import ch.srgssr.dataprovider.paging.DataProviderPaging
import kotlinx.coroutines.flow.Flow

/**
 * Provides the latest RTS TV episodes, one page at a time.
 */
class LatestEpisodesViewModel(application: Application) : AndroidViewModel(application) {

    private val dataProviderPaging = DataProviderPaging(
        ilService = IlServiceModule.createIlService(
            httpClient = OkHttpModule.createOkHttpClient(application),
            ilHost = IlHost.PROD,
        ),
    )

    /**
     * The latest episodes. The next page is loaded when the list gets close to its end.
     */
    val latestEpisodes: Flow<PagingData<Media>> = dataProviderPaging
        .getTvLatestEpisodes(Bu.RTS)
        .cachedIn(viewModelScope)
}
