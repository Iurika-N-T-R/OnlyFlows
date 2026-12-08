package com.onlyflows.ui.layout

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.onlyflows.MainActivity
import com.onlyflows.OnlyFlowsApp
import com.onlyflows.ui.components.sidebar.AppSidebar
import com.onlyflows.ui.components.sidebar.navigateTab
import com.onlyflows.ui.components.sidebar.navigateToProjectTop
import com.onlyflows.ui.navigation.AppNavigation
import com.onlyflows.ui.navigation.Screen
import com.onlyflows.ui.overlays.QuickFindPopup
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun AdaptiveAppLayout(
    navController: NavHostController,
    isTablet: Boolean,
    modifier: Modifier = Modifier,
) {
    var showQuickFind by remember { mutableStateOf(false) }

    // 2d — in-app overdue banner (once per session)
    val context = LocalContext.current
    val taskRepo = remember { (context.applicationContext as OnlyFlowsApp).container.taskRepository }
    val overdueCount by taskRepo.observeOverdueCount().collectAsStateWithLifecycle(initialValue = 0)
    val snackbarHostState = remember { SnackbarHostState() }
    var bannerShown by remember { mutableStateOf(false) }
    LaunchedEffect(overdueCount) {
        if (overdueCount > 0 && !bannerShown) {
            bannerShown = true
            val result = snackbarHostState.showSnackbar(
                message     = "$overdueCount task${if (overdueCount != 1) "s" else ""} overdue",
                actionLabel = "View",
                duration    = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                navController.navigate(Screen.Upcoming.route)
            }
        }
    }

    // Undo for actions taken anywhere (delete from a task page, a project…)
    LaunchedEffect(Unit) {
        val app = context.applicationContext as OnlyFlowsApp
        app.undoOffers.collect { offer ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(offer.message, actionLabel = "Undo", duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { offer.undo() }
            }
        }
    }

    // Tablet-only: currently selected detail pane
    var detailPane by remember { mutableStateOf<DetailPane>(DetailPane.None) }

    // Register hardware keyboard shortcuts at Activity level so they fire regardless of focus
    val activity = LocalContext.current as? MainActivity
    DisposableEffect(navController) {
        activity?.keyShortcutHandler = { event ->
            when {
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_F -> { showQuickFind = true; true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_T -> { navController.navigate(Screen.Today.route); true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_U -> { navController.navigate(Screen.Upcoming.route); true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_I -> { navController.navigate(Screen.Inbox.route); true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_A -> { navController.navigate(Screen.Anytime.route); true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_P -> { navController.navigate(Screen.Projects.route); true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_L -> { navController.navigate(Screen.Logbook.route); true }
                event.isCtrlPressed && event.keyCode == AndroidKeyEvent.KEYCODE_S -> { navController.navigate(Screen.Someday.route); true }
                event.keyCode == AndroidKeyEvent.KEYCODE_ESCAPE && showQuickFind -> { showQuickFind = false; true }
                else -> false
            }
        }
        onDispose { activity?.keyShortcutHandler = null }
    }

    // Root Box — QuickFind overlay is placed LAST so it renders on top of everything
    Box(modifier = modifier) {
        if (isTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Column 1 — sidebar (fixed width)
                // Projects always navigate in the middle NavHost; only tasks open the right pane
                val navigateToProject = { id: String -> navigateToProjectTop(navController, id) }
                AppSidebar(
                    navController        = navController,
                    onProjectClick       = { navigateToProject(it) },
                    onSettingsClick      = { navigateTab(navController, Screen.Settings.route) },
                    onNewGroup           = {},
                    onAddProjectToFolder = {},
                    onQuickFindClick     = { showQuickFind = true },
                )
                VerticalDivider()
                if (detailPane == DetailPane.None) {
                    // Nothing selected: master list fills all remaining space
                    AppNavigation(
                        navController     = navController,
                        onOpenDrawer      = {},
                        onSearchClick     = { showQuickFind = true },
                        isTablet          = true,
                        onTaskSelected    = { detailPane = DetailPane.Task(it) },
                        onProjectSelected = { navigateToProject(it) },
                        onNoteSelected    = { nId, pId -> detailPane = DetailPane.Note(nId, pId) },
                        modifier          = Modifier.weight(1f),
                    )
                } else {
                    // Task selected: master list 38 % + task detail panel 62 %
                    AppNavigation(
                        navController     = navController,
                        onOpenDrawer      = {},
                        onSearchClick     = { showQuickFind = true },
                        isTablet          = true,
                        onTaskSelected    = { detailPane = DetailPane.Task(it) },
                        onProjectSelected = { navigateToProject(it) },
                        onNoteSelected    = { nId, pId -> detailPane = DetailPane.Note(nId, pId) },
                        modifier          = Modifier.weight(0.38f),
                    )
                    VerticalDivider()
                    DetailPaneContent(
                        pane           = detailPane,
                        onClose        = { detailPane = DetailPane.None },
                        onProjectClick = { navigateToProject(it) },
                        modifier       = Modifier.weight(0.62f),
                    )
                    // Registered after the screens' own handlers, so Back closes the pane first
                    androidx.activity.compose.BackHandler { detailPane = DetailPane.None }
                }
            }
        } else {
            val drawerState    = rememberDrawerState(DrawerValue.Closed)
            val coroutineScope = rememberCoroutineScope()

            ModalNavigationDrawer(
                drawerState   = drawerState,
                // Drawer and screen are both white: a darker scrim plus a soft edge shadow keeps them apart
                scrimColor    = Color.Black.copy(alpha = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) 0.6f else 0.45f),
                drawerContent = {
                    ModalDrawerSheet(
                        modifier             = Modifier.shadow(16.dp, DrawerDefaults.shape),
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        drawerContentColor   = MaterialTheme.colorScheme.onSurface,
                    ) {
                        AppSidebar(
                            navController        = navController,
                            onProjectClick       = {
                                navigateToProjectTop(navController, it)
                                coroutineScope.launch { drawerState.close() }
                            },
                            onSettingsClick      = {
                                coroutineScope.launch { drawerState.close() }
                                navigateTab(navController, Screen.Settings.route)
                            },
                            onNewGroup           = {},
                            onAddProjectToFolder = {},
                            onItemSelected       = { coroutineScope.launch { drawerState.close() } },
                            onQuickFindClick     = {
                                coroutineScope.launch { drawerState.close() }
                                showQuickFind = true
                            },
                        )
                    }
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                AppNavigation(
                    navController = navController,
                    onOpenDrawer  = { coroutineScope.launch { drawerState.open() } },
                    onSearchClick = { showQuickFind = true },
                )
            }
        }

        // Above the screens (declared after them), clear of the gesture bar and the FAB row
        SnackbarHost(
            hostState = snackbarHostState,
            modifier  = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 72.dp),
        )

        // QuickFind overlay — rendered LAST in the Box so it floats above all content
        if (showQuickFind) {
            QuickFindPopup(
                onDismiss      = { showQuickFind = false },
                onTaskClick    = { taskId ->
                    showQuickFind = false
                    if (isTablet) detailPane = DetailPane.Task(taskId)
                    else navController.navigate(Screen.TaskDetail.createRoute(taskId))
                },
                onProjectClick = { projectId ->
                    showQuickFind = false
                    navigateToProjectTop(navController, projectId)
                },
                onShowMore     = { query ->
                    showQuickFind = false
                    navController.navigate(Screen.Search.createRoute(query))
                },
                onDateClick    = { date ->
                    showQuickFind = false
                    navController.navigate(Screen.DateResults.createRoute(date.toString()))
                },
            )
        }
    }
}
