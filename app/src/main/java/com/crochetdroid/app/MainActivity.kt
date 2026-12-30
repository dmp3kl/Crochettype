package com.crochetdroid.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.crochetdroid.app.ui.CrochetAppViewModel
import com.crochetdroid.app.ui.crochetmode.CrochetModeScreen
import com.crochetdroid.app.ui.editor.EditorScreen
import com.crochetdroid.app.ui.home.HomeScreen
import com.crochetdroid.app.ui.theme.CrochetDroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrochetDroidTheme {
                CrochetDroidApp()
            }
        }
    }
}

@Composable
private fun CrochetDroidApp(viewModel: CrochetAppViewModel = viewModel()) {
    val navController = rememberNavController()
    val projects by viewModel.projects.collectAsState()
    val editorState by viewModel.editorState.collectAsState()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                projects = projects,
                onOpenEditor = { id ->
                    viewModel.openProject(id)
                    navController.navigate("editor/$id")
                },
                onOpenCrochetMode = { id ->
                    viewModel.openProject(id)
                    navController.navigate("crochet/$id")
                },
                onCreateProject = { name, mode, cols, rows, rounds, sym, order, hook, palId ->
                    val created = viewModel.createNewProject(
                        name = name,
                        canvasMode = mode,
                        gridCols = cols,
                        gridRows = rows,
                        radialRounds = rounds,
                        symmetryMode = sym,
                        radialOrder = order,
                        hookSizeMm = hook,
                        paletteId = palId
                    )
                    navController.navigate("editor/${created.id}")
                },
                onDuplicateProject = { viewModel.duplicateProject(it) },
                onDeleteProject = { viewModel.deleteProject(it) }
            )
        }

        composable(
            route = "editor/{projectId}",
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            LaunchedEffect(projectId) {
                if (editorState.project?.id != projectId) {
                    viewModel.openProject(projectId)
                }
            }
            EditorScreen(
                state = editorState,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenCrochetMode = { id -> navController.navigate("crochet/$id") }
            )
        }

        composable(
            route = "crochet/{projectId}",
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            LaunchedEffect(projectId) {
                if (editorState.project?.id != projectId) {
                    viewModel.openProject(projectId)
                }
            }
            editorState.project?.let { project ->
                CrochetModeScreen(
                    project = project,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
