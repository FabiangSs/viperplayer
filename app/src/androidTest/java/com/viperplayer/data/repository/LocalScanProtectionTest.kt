package com.viperplayer.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.viperplayer.data.local.ViperPlayerDatabase
import com.viperplayer.data.local.dao.CrossRefDao
import com.viperplayer.data.local.dao.SongDao
import com.viperplayer.data.download.AutoDownloader
import com.viperplayer.data.rec.Interaction
import com.viperplayer.data.rec.TasteLearningHooks
import com.viperplayer.data.rec.TasteRepository
import com.viperplayer.data.rec.TasteState
import com.viperplayer.data.source.LocalMediaDataSource
import com.viperplayer.domain.model.MediaId
import com.viperplayer.data.repository.SettingsRepositoryImpl
import com.viperplayer.domain.model.Song
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalScanProtectionTest {

    private lateinit var db: ViperPlayerDatabase
    private lateinit var repository: MediaLibraryRepositoryImpl
    private lateinit var songDao: SongDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ViperPlayerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        songDao = db.songDao()
        repository = MediaLibraryRepositoryImpl(
            artistDao = db.artistDao(),
            albumDao = db.albumDao(),
            songDao = songDao,
            playlistDao = db.playlistDao(),
            genreDao = db.genreDao(),
            crossRefDao = db.crossRefDao(),
            playEventDao = db.playEventDao(),
            pluginRepository = FakePluginRepository(),
            artworkDownloader = ArtworkDownloader(context),
            networkConnectivityChecker = NetworkConnectivityChecker(context),
            localMediaDataSource = LocalMediaDataSource(context),
            libraryPushOutbox = LibraryPushOutbox.NOOP,
            stringProvider = { id, args -> context.getString(id, *args) },
            settingsRepository = SettingsRepositoryImpl(context),
            autoDownloader = lazy { object : AutoDownloader { override fun enqueue(song: Song) {} } },
            tasteLearningHooks = TasteLearningHooks(db.songDao(), NoopTasteRepositoryForScan),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun emptyScanDoesNotDeleteExistingLocalSongs() = runBlocking {
        repository.saveSong(Song(id = MediaId.Local("content://media/external/audio/media/1"), title = "Keep me"))
        assertEquals(1, songDao.getAllLocal().size)

        // On an emulator with no indexed audio this scan returns an empty result; existing rows must survive.
        repository.scanLocalFiles()

        assertEquals(1, songDao.getAllLocal().size)
    }

    private object NoopTasteRepositoryForScan : TasteRepository {
        override suspend fun taste(): TasteState = TasteState.COLD
        override suspend fun currentBucketTaste(): TasteState = TasteState.COLD
        override suspend fun moodCentroids(): List<FloatArray> = emptyList()
        override suspend fun recordServed(servedIds: List<Long>) = Unit
        override suspend fun servedRecency(): Map<Long, Float> = emptyMap()
        override suspend fun servedCounts(): Map<Long, Int> = emptyMap()
        override suspend fun onInteraction(interaction: Interaction) = Unit
        override suspend fun suppressDiscoveryId(id: String) = Unit
        override suspend fun suppressedDiscoveryIds(): Set<String> = emptySet()
        override suspend fun invalidate() = Unit
    }
}
```

Need ensure FakePluginRepository, TasteLearningHooks, etc. exist. PlaylistMutationTest uses them. TasteLearningHooks constructor? It used `TasteLearningHooks(db.songDao(), NoopTasteRepository)`. Good. TasteState, TasteRepository, Interaction imported? Need imports. Let's check imports in PlaylistMutationTest for these.<|end|><|start|> assistants to=code_search<|channel|>analysis <|constrain|>xml<|message|><rfl:parameter name="pattern">
import com.viperplayer.data.rec.TasteLearningHooks|import com.viperplayer.data.rec.TasteRepository|import com.viperplayer.data.rec.TasteState|import com.viperplayer.data.rec.Interaction