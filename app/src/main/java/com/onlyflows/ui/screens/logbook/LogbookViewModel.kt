package com.onlyflows.ui.screens.logbook

import com.onlyflows.ui.components.statusLabel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onlyflows.OnlyFlowsApp
import com.onlyflows.domain.model.ActionLog
import com.onlyflows.domain.model.Project
import com.onlyflows.domain.model.Task
import com.onlyflows.data.repository.ActionLogRepository
import com.onlyflows.data.repository.ProjectRepository
import com.onlyflows.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArchivedTaskGroup(
    val project: Project?,    // null = Inbox
    val projectId: String?,   // kept for stable key even when project not resolved
    val tasks: List<Task>,
)

data class LogbookUiState(
    val archivedProjects: List<Project>           = emptyList(),
    val archivedTaskGroups: List<ArchivedTaskGroup> = emptyList(),
    val expandedTaskGroups: Set<String>           = emptySet(), // projectId or "inbox"
    val journalEntries: List<ActionLog>           = emptyList(),
    val isLoading: Boolean                        = true,
    val selectedTab: Int                          = 0,          // 0=Archived, 1=Journal
)

class LogbookViewModel(app: Application) : AndroidViewModel(app) {

    private val projectRepo: ProjectRepository =
        (app as OnlyFlowsApp).container.projectRepository
    private val taskRepo: TaskRepository =
        (app as OnlyFlowsApp).container.taskRepository
    private val actionLogRepo: ActionLogRepository =
        (app as OnlyFlowsApp).container.actionLogRepository

    private val _uiState = MutableStateFlow(LogbookUiState())
    val uiState: StateFlow<LogbookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                projectRepo.observeArchived(),
                projectRepo.observeAll(),
                taskRepo.observeAllArchived(),
            ) { archivedProjects, allProjects, archivedTasks ->
                val projectMap = (allProjects + archivedProjects).associateBy { it.id }
                val grouped = archivedTasks
                    .groupBy { it.projectId }
                    .map { (projectId, tasks) ->
                        ArchivedTaskGroup(
                            project   = projectId?.let { projectMap[it] },
                            projectId = projectId,
                            tasks     = tasks,
                        )
                    }
                    .sortedWith(compareBy(nullsLast()) { it.project?.title })
                Triple(archivedProjects, grouped, false)
            }.collect { (projects, groups, loading) ->
                _uiState.update { it.copy(
                    archivedProjects   = projects,
                    archivedTaskGroups = groups,
                    isLoading          = loading,
                ) }
            }
        }

        // The log stores ids for some entries (and raw enum names): show names people recognise
        combine(
            actionLogRepo.observeAll(),
            projectRepo.observeAllItems(),
            projectRepo.observeArchived(),
            taskRepo.observeAll(),
        ) { entries, active, archived, tasks ->
            val names = HashMap<String, String>()
            (active + archived).forEach { p -> names[p.id] = p.title; p.sections.forEach { names[it.id] = it.title } }
            tasks.forEach { names[it.id] = it.title }
            entries.map { e -> e.copy(label = readable(e.label, names), extra = e.extra?.let { readable(it, names) }) }
        }
            .onEach { entries -> _uiState.update { it.copy(journalEntries = entries) } }
            .launchIn(viewModelScope)
    }

    private fun readable(value: String, names: Map<String, String>): String {
        names[value]?.let { return it }
        runCatching { com.onlyflows.domain.model.ProjectStatus.valueOf(value) }.getOrNull()?.let {
            return it.statusLabel
        }
        return when {
            value == "inbox"                -> "Inbox"
            value.startsWith("project_")    -> "a deleted list"
            value.startsWith("section_")    -> "a deleted section"
            value.startsWith("task_")       -> "a deleted task"
            Regex("\\d+s").matches(value)   -> value.dropLast(1).toLong().let { s -> if (s < 60) "${s}s" else "${s / 60} min" }
            else                            -> value
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun toggleTaskGroup(key: String) {
        _uiState.update { state ->
            val expanded = state.expandedTaskGroups.toMutableSet()
            if (key in expanded) expanded.remove(key) else expanded.add(key)
            state.copy(expandedTaskGroups = expanded)
        }
    }

    fun unarchiveTask(taskId: String) {
        viewModelScope.launch {
            taskRepo.setArchived(taskId, false)
        }
    }
}
