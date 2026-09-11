package com.revapps.awady.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.revapps.awady.data.local.AppDatabase
import com.revapps.awady.data.repository.AudioDownloadManager
import com.revapps.awady.data.repository.ManifestSyncRepository
import com.revapps.awady.playback.PlayerController
import com.revapps.awady.ui.list.LectureListScreen
import com.revapps.awady.ui.list.LectureListViewModel
import com.revapps.awady.ui.player.PlayerScreen
import com.revapps.awady.ui.player.PlayerViewModel
import com.revapps.awady.ui.splash.SplashScreen
import com.revapps.awady.ui.theme.AwadyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(applicationContext)
        val syncRepository = ManifestSyncRepository(db)
        val downloadManager = AudioDownloadManager(applicationContext, db.lectureDao())
        val playerController = PlayerController(applicationContext).also { it.connect() }

        setContent {
            AwadyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "splash") {
                        composable("splash") {
                            SplashScreen(
                                onNavigateToHome = {
                                    navController.navigate("list") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                },
                            )
                        }
                        composable("list") {
                            val viewModel = remember {
                                LectureListViewModel(db.lectureDao(), syncRepository, downloadManager)
                            }
                            LectureListScreen(
                                viewModel = viewModel,
                                onLectureClick = { lectureId ->
                                    navController.navigate("player/$lectureId")
                                },
                            )
                        }
                        composable("player/{lectureId}") { backStackEntry ->
                            val lectureId = backStackEntry.arguments?.getString("lectureId")
                            if (lectureId != null) {
                                val viewModel = remember {
                                    PlayerViewModel(db.lectureDao(), db.lectureTopicDao(), playerController)
                                }
                                PlayerScreen(
                                    lectureId = lectureId,
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    onWatchVideo = { navController.navigate("video/$lectureId") },
                                )
                            }
                        }
                        composable("video/{lectureId}") { backStackEntry ->
                            val lectureId = backStackEntry.arguments?.getString("lectureId")
                            if (lectureId != null) {
                                var lecture by remember {
                                    mutableStateOf<com.revapps.awady.data.local.LectureEntity?>(null)
                                }
                                LaunchedEffect(lectureId) {
                                    lecture = db.lectureDao().getById(lectureId)
                                }
                                lecture?.let { l ->
                                    com.revapps.awady.ui.video.VideoPlayerScreen(
                                        title = l.title,
                                        videoUrl = l.videoUrl.ifBlank { null },
                                        youtubeVideoId = l.sourceVideoId,
                                        onBack = { navController.popBackStack() },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
