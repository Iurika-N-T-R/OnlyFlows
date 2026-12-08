package com.onlyflows

import android.app.Application
import com.onlyflows.data.debug.AppLog
import com.onlyflows.data.notifications.ReminderReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class OnlyFlowsApp : Application() {
    lateinit var container: AppContainer
        private set

    private val _addTaskRequested = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val addTaskRequested: SharedFlow<Unit> = _addTaskRequested.asSharedFlow()

    fun requestAddTask() { _addTaskRequested.tryEmit(Unit) }

    /** A done action that can be taken back: shown as a snackbar with "Undo" on whatever screen is next. */
    class UndoOffer(val message: String, val undo: suspend () -> Unit)
    private val _undoOffers = MutableSharedFlow<UndoOffer>(extraBufferCapacity = 4)
    val undoOffers: SharedFlow<UndoOffer> = _undoOffers.asSharedFlow()
    fun offerUndo(message: String, undo: suspend () -> Unit) { _undoOffers.tryEmit(UndoOffer(message, undo)) }

    override fun onCreate() {
        super.onCreate()
        AppLog.init(filesDir)
        installUncaughtExceptionLogger()
        container = AppContainer(this)
        container.lanSyncCoordinator.start()
        // Drop the periodic work left behind by the removed Syncthing import worker
        androidx.work.WorkManager.getInstance(this).cancelUniqueWork("syncthing_periodic_import")
        // Schedule RSS sync with the saved interval (default 30 min)
        CoroutineScope(Dispatchers.IO).launch {
            val interval = container.appPreferences.rssRefreshIntervalMinutes.first()
            if (interval > 0L) com.onlyflows.data.rss.RssSyncWorker.schedule(this@OnlyFlowsApp, interval)
        }
        // Saved colours moved from DataStore to Room in 0.83.0 so they sync; carry over
        // whatever the previous version had stored. No-op once the table has rows.
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                container.savedColorRepository.importLegacy(
                    container.appPreferences.savedColors.first()
                )
            }.onFailure { AppLog.e("OnlyFlowsApp", "Saved colour import failed", it) }
        }
        // Tasks orphaned by project deletes before 0.84.1 still show in widgets and views
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                container.syncDao.softDeleteOfDeletedProjects(java.time.LocalDateTime.now().toString())
                com.onlyflows.ui.widget.WidgetUpdater.updateAll(this@OnlyFlowsApp)
            }
        }
        ReminderReceiver.ensureChannels(this)
        // Alarms are volatile (wiped by force-stop / OEM killers); re-arm everything from DB state.
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { com.onlyflows.data.notifications.AlarmReconciler.reconcile(this@OnlyFlowsApp) }
                .onFailure { AppLog.e("OnlyFlowsApp", "Alarm reconcile failed", it) }
        }
        AppLog.i("OnlyFlowsApp", "App started")
    }

    private fun installUncaughtExceptionLogger() {
        val default = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            AppLog.e("Crash", "Uncaught exception on ${thread.name}", throwable)
            default?.uncaughtException(thread, throwable)
        }
    }
}
