package com.ibrahimutkusarican.muse.presentation

import androidx.paging.PagingData
import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAnswer
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.core.domain.Artwork
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.ArtworkRepository
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.Favorite
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.FavoritesRepository
import com.ibrahimutkusarican.muse.core.domain.RecentSearchRepository
import com.ibrahimutkusarican.muse.core.domain.SavedList
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import com.ibrahimutkusarican.muse.core.domain.Settings
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import com.ibrahimutkusarican.muse.core.domain.TodaysPickRepository
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.flow.update

internal val NOW = Instant.fromEpochSeconds(1_000_000)

internal object FixedClock : Clock {
    override fun now(): Instant = NOW
}

internal fun artwork(id: Long, title: String = "Work $id", description: String? = "About $id") = Artwork(
    id = id,
    title = title,
    artist = "Claude Monet",
    artistDisplay = null,
    date = "1906",
    medium = "Oil on canvas",
    style = null,
    description = description,
    shortDescription = null,
    gallery = null,
    isOnView = false,
    isPublicDomain = true,
    image = null,
)

private val success = DomainResult.Success(Unit)

/** Like the real ones: a failure is the last thing a flow sends. */
private fun <T> Flow<T>.failingWith(error: Flow<DataError.Local?>): Flow<DomainResult<T, DataError.Local>> =
    combine(error) { value, failure ->
        if (failure == null) DomainResult.Success(value) else DomainResult.Failure(failure)
    }.transformWhile {
        emit(it)
        it is DomainResult.Success
    }

internal class FakeArtworkRepository : ArtworkRepository {
    val works = MutableStateFlow<Map<Long, Artwork>>(emptyMap())
    val savedLists = MutableStateFlow<Map<ArtworkList, SavedList>>(emptyMap())
    val cacheSize = MutableStateFlow(0L)

    /** When set, every read fails with it. */
    val readError = MutableStateFlow<DataError.Local?>(null)

    /** When set, [refreshArtwork] fails with it. Otherwise it saves the work. */
    var refreshError: DataError? = null
    var clearError: DataError.Local? = null

    val openedLists = mutableListOf<ArtworkList>()

    override fun pagedArtworks(list: ArtworkList): Flow<PagingData<Artwork>> = flow {
        openedLists += list
        emit(PagingData.empty())
    }

    override fun observeSavedList(list: ArtworkList) = savedLists.map { it[list] }.failingWith(readError)

    override fun observeArtwork(id: Long) = works.map { it[id] }.failingWith(readError)

    override suspend fun refreshArtwork(id: Long): DomainResult<Unit, DataError> {
        refreshError?.let { return DomainResult.Failure(it) }
        works.update { it + (id to artwork(id)) }
        return success
    }

    override fun observeCacheSize() = cacheSize.failingWith(readError)

    override suspend fun clearCache(): DomainResult<Unit, DataError.Local> {
        clearError?.let { return DomainResult.Failure(it) }
        cacheSize.value = 0
        return success
    }
}

internal class FakeTodaysPickRepository : TodaysPickRepository {
    val pick = MutableStateFlow<Artwork?>(null)
    override fun observeTodaysPick() = pick.failingWith(flowOf(null))
}

/** Recent is the order of [Favorite.favoritedAt]. The other two are by title, forwards and backwards. */
internal class FakeFavoritesRepository : FavoritesRepository {
    val favorites = MutableStateFlow<List<Favorite>>(emptyList())
    val readError = MutableStateFlow<DataError.Local?>(null)
    var writeError: DataError.Local? = null

    override fun observeFavorites(sort: FavoriteSort) = favorites.map { list ->
        when (sort) {
            FavoriteSort.Recent -> list.sortedByDescending { it.favoritedAt }
            FavoriteSort.Artist -> list.sortedBy { it.artwork.title }
            FavoriteSort.Date -> list.sortedByDescending { it.artwork.title }
        }
    }.failingWith(readError)

    override fun observeIsFavorite(id: Long) =
        favorites.map { list -> list.any { it.artwork.id == id } }.failingWith(readError)

    override suspend fun add(id: Long) = restore(Favorite(artwork(id), NOW))

    override suspend fun remove(id: Long) = write { list -> list.filterNot { it.artwork.id == id } }

    override suspend fun restore(favorite: Favorite) = write { it + favorite }

    private fun write(change: (List<Favorite>) -> List<Favorite>): DomainResult<Unit, DataError.Local> {
        writeError?.let { return DomainResult.Failure(it) }
        favorites.update(change)
        return success
    }
}

internal class FakeRecentSearchRepository : RecentSearchRepository {
    val searches = MutableStateFlow<List<String>>(emptyList())

    override fun observeRecentSearches() = searches.failingWith(flowOf(null))

    override suspend fun add(text: String): DomainResult<Unit, DataError.Local> {
        searches.update { listOf(text) + (it - text) }
        return success
    }

    override suspend fun clear(): DomainResult<Unit, DataError.Local> {
        searches.value = emptyList()
        return success
    }
}

internal class FakeSettingsRepository : SettingsRepository {
    override val settings = MutableStateFlow(Settings())
    var writeError: DataError.Local? = null

    override suspend fun setThemeMode(mode: ThemeMode) = save { it.copy(themeMode = mode) }
    override suspend fun setGuideEnabled(enabled: Boolean) = save { it.copy(isGuideEnabled = enabled) }
    override suspend fun setDemoGuideOn(on: Boolean) = save { it.copy(isDemoGuideOn = on) }
    override suspend fun setFavoriteSort(sort: FavoriteSort) = save { it.copy(favoriteSort = sort) }

    private fun save(change: (Settings) -> Settings): DomainResult<Unit, DataError.Local> {
        writeError?.let { return DomainResult.Failure(it) }
        settings.update(change)
        return success
    }
}

/** A model that says only what the test tells it to. `FakeArtGuide` plays saved answers by itself. */
internal class ScriptedArtGuide(initial: GuideAvailability = GuideAvailability.Ready) : ArtGuide {
    override val availability = MutableStateFlow(initial)

    /** What the next [prepare] finds. */
    var afterPrepare: GuideAvailability = initial

    /** What the next [check] finds. Null: the same as [prepare]. */
    var afterCheck: GuideAvailability? = null
    var checkCalls = 0
    var prepareCalls = 0

    /** Every [explain], with the channel its answer comes through. Close it to finish the answer. */
    val answers = mutableListOf<Answer>()

    /** Every [interpret], by its query. Complete it to answer. */
    val interpretations = mutableMapOf<String, CompletableDeferred<SearchIntent?>>()

    class Answer(val record: ArtworkRecord, val style: GuideStyle) {
        val channel = Channel<GuideAnswer>(Channel.UNLIMITED)
        var isCollected = true

        fun say(text: String) = channel.trySend(GuideAnswer.Text(text))
    }

    override suspend fun check() {
        checkCalls++
        availability.value = afterCheck ?: afterPrepare
    }

    override suspend fun prepare() {
        prepareCalls++
        availability.value = afterPrepare
    }

    override fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer> = flow {
        val answer = Answer(record, style).also { answers += it }
        try {
            answer.channel.receiveAsFlow().collect { emit(it) }
        } finally {
            answer.isCollected = false
        }
    }

    override suspend fun interpret(query: String): SearchIntent? =
        CompletableDeferred<SearchIntent?>().also { interpretations[query] = it }.await()
}
