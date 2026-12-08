package com.onlyflows.ui.screens.task

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onlyflows.OnlyFlowsApp
import com.onlyflows.data.debug.AppLog
import com.onlyflows.domain.model.ChecklistItem
import com.onlyflows.domain.model.Goal
import com.onlyflows.domain.model.Project
import com.onlyflows.domain.model.RecurrenceRule
import com.onlyflows.domain.model.Tag
import com.onlyflows.domain.model.Task
import com.onlyflows.domain.model.TaskGroup
import com.onlyflows.domain.model.TaskPriority
import com.onlyflows.domain.model.TaskDifficulty
import com.onlyflows.domain.model.TaskImpact
import com.onlyflows.domain.model.Attachment
import com.onlyflows.domain.model.Comment
import com.onlyflows.domain.model.Reminder
import com.onlyflows.domain.model.TimeEntry
import com.onlyflows.data.repository.AttachmentRepository
import com.onlyflows.data.repository.CommentRepository
import com.onlyflows.data.repository.GoalRepository
import com.onlyflows.data.repository.ProjectRepository
import com.onlyflows.data.repository.ReminderRepository
import com.onlyflows.data.repository.TagRepository
import com.onlyflows.data.repository.TaskRepository
import com.onlyflows.data.repository.TimeEntryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.onlyflows.data.notifications.ReminderScheduler
import kotlinx.coroutines.flow.first
import java.time.temporal.ChronoUnit
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class TimerState(
    val activeEntry: TimeEntry? = null,          // non-null = timer running
    val totalCompletedSeconds: Long = 0L,        // sum of finished entries
    val displaySeconds: Long = 0L,               // totalCompleted + current elapsed, ticks every 1s
)

data class TaskDetailUiState(
    val task: Task?                   = null,
    val tags: List<Tag>               = emptyList(),
    val projectName: String?          = null,
    val blockingTask: Task?           = null,        // task this one depends on
    val dependingTasks: List<Task>    = emptyList(), // tasks that depend on this one
    val allTasks: List<Task>          = emptyList(), // for dependency picker
    val showDatePicker: Boolean       = false,
    val showTagsPicker: Boolean       = false,
    val showWhenPicker: Boolean       = false,
    val showPriorityPicker: Boolean   = false,
    val showDifficultyPicker: Boolean = false,
    val showImpactPicker: Boolean     = false,
    val showStartDatePicker: Boolean  = false,
    val showRecurrencePicker: Boolean = false,
    val showReminderPicker: Boolean           = false,
    val showDependencyPicker: Boolean         = false,
    val checklistDatePickerItemId: String?    = null,
    val isLoading: Boolean                    = true,
    val convertedProjectId: String?           = null,
    val comments: List<Comment>               = emptyList(),
    val reminders: List<Reminder>             = emptyList(),
    val attachments: List<Attachment>         = emptyList(),
    /** Transient — set when a picked file could not be copied into app storage. */
    val attachmentError: String?              = null,
    val showSmartMove: Boolean                = false,
    val projects: List<Project>               = emptyList(),
    val showGoalPicker: Boolean               = false,
    val showAddGoal: Boolean                  = false,
    val allGoals: List<Goal>                  = emptyList(),
    val checklistSections: List<com.onlyflows.domain.model.ChecklistSection> = emptyList(),
    val checklistItemReminders: List<com.onlyflows.domain.model.ChecklistItemReminder> = emptyList(),
)

sealed interface TaskDetailEvent {
    data class ToggleChecklistItem(val itemId: String, val current: Boolean) : TaskDetailEvent
    data class AddChecklistItem(val title: String, val sectionId: String? = null) : TaskDetailEvent
    data class ReorderChecklistItems(val items: List<ChecklistItem>)            : TaskDetailEvent
    data class UpdateTitle(val title: String)                                : TaskDetailEvent
    data class UpdateNote(val note: String)                                  : TaskDetailEvent
    data class SetDueDate(val date: LocalDate?, val dueTime: LocalTime? = null, val endTime: LocalTime? = null) : TaskDetailEvent
    data class SetScheduledGroup(val group: TaskGroup?)                      : TaskDetailEvent
    /** "When" set to a day: the task shows in Today from that date (start date), no bucket. */
    data class SetWhenDate(val date: LocalDate)                              : TaskDetailEvent
    data class ToggleTag(val tagId: String)                                  : TaskDetailEvent
    data class CreateTag(val name: String)                                   : TaskDetailEvent
    data class DeleteTag(val tagId: String)                                  : TaskDetailEvent
    data object ToggleStar                                                   : TaskDetailEvent
    data object ToggleComplete                                               : TaskDetailEvent
    data object ShowDatePicker                                               : TaskDetailEvent
    data object HideDatePicker                                               : TaskDetailEvent
    data object ShowTagsPicker                                               : TaskDetailEvent
    data object HideTagsPicker                                               : TaskDetailEvent
    data object ShowWhenPicker                                               : TaskDetailEvent
    data object HideWhenPicker                                               : TaskDetailEvent
    data class SetPriority(val priority: TaskPriority)                       : TaskDetailEvent
    data object ShowPriorityPicker                                           : TaskDetailEvent
    data object HidePriorityPicker                                           : TaskDetailEvent
    data class SetDifficulty(val difficulty: TaskDifficulty)                 : TaskDetailEvent
    data object ShowDifficultyPicker                                         : TaskDetailEvent
    data object HideDifficultyPicker                                        : TaskDetailEvent
    data class SetImpact(val impact: TaskImpact)                             : TaskDetailEvent
    data object ShowImpactPicker                                             : TaskDetailEvent
    data object HideImpactPicker                                            : TaskDetailEvent
    data object Delete                                                       : TaskDetailEvent
    data object Duplicate                                                    : TaskDetailEvent
    data class SetStartDate(val date: LocalDate?, val time: LocalTime? = null) : TaskDetailEvent
    data class SetRecurrence(val rule: RecurrenceRule?)                      : TaskDetailEvent
    data class AddReminder(
        val at: LocalDateTime,
        val locationId: String? = null,
        val recurrenceType: com.onlyflows.domain.model.ReminderRecurrence = com.onlyflows.domain.model.ReminderRecurrence.NONE,
    ) : TaskDetailEvent
    data class DeleteReminder(val id: String)                               : TaskDetailEvent
    data object ShowStartDatePicker                                          : TaskDetailEvent
    data object HideStartDatePicker                                          : TaskDetailEvent
    data object ShowRecurrencePicker                                         : TaskDetailEvent
    data object HideRecurrencePicker                                         : TaskDetailEvent
    data object ShowReminderPicker                                              : TaskDetailEvent
    data object HideReminderPicker                                              : TaskDetailEvent
    data class ShowChecklistDatePicker(val itemId: String)                      : TaskDetailEvent
    data object HideChecklistDatePicker                                         : TaskDetailEvent
    data class SetChecklistItemDates(
        val itemId: String,
        val startDate: LocalDate?,
        val dueDate: LocalDate?,
    ) : TaskDetailEvent
    data class SetDependsOn(val taskId: String?)                                : TaskDetailEvent
    data object ShowDependencyPicker                                            : TaskDetailEvent
    data object HideDependencyPicker                                            : TaskDetailEvent
    data object ShowSmartMove                                                   : TaskDetailEvent
    data object HideSmartMove                                                   : TaskDetailEvent
    data class  MoveTask(
        val scheduledGroup: TaskGroup?,
        val projectId: String?,
        val sectionId: String?,
    ) : TaskDetailEvent
    data class SetSection(val sectionId: String?)                               : TaskDetailEvent
    data object ConvertToProject                                                : TaskDetailEvent
    data object StartTimer                                                      : TaskDetailEvent
    data object PauseTimer                                                      : TaskDetailEvent
    data object StopTimer                                                       : TaskDetailEvent
    data class AddComment(val content: String)                                  : TaskDetailEvent
    data class EditComment(val id: String, val content: String)                 : TaskDetailEvent
    data class DeleteComment(val id: String)                                    : TaskDetailEvent
    data class AddAttachment(
        val uri: String,
        val fileName: String,
        val mimeType: String,
        val fileSize: Long,
    ) : TaskDetailEvent
    data class DeleteAttachment(val id: String)                                 : TaskDetailEvent
    data object ClearAttachmentError                                            : TaskDetailEvent
    data object ShowGoalPicker                                                  : TaskDetailEvent
    data object HideGoalPicker                                                  : TaskDetailEvent
    data class SetGoals(val goalIds: List<String>)                              : TaskDetailEvent
    data object ShowAddGoal                                                     : TaskDetailEvent
    data object HideAddGoal                                                     : TaskDetailEvent
    data class CreateAndAttachGoal(
        val title: String,
        val frequency: com.onlyflows.domain.model.GoalFrequency,
        val targetCount: Int,
        val colorHex: String,
        val emoji: String,
        val deadline: java.time.LocalDate?,
        val tags: List<String>,
    ) : TaskDetailEvent

    data class AddChecklistSection(val title: String)                            : TaskDetailEvent
    data class RenameChecklistSection(val sectionId: String, val title: String)   : TaskDetailEvent
    data class DeleteChecklistSection(val sectionId: String)                      : TaskDetailEvent
    data class SetChecklistItemSection(val itemId: String, val sectionId: String?) : TaskDetailEvent
    data class SetChecklistItemReminder(val itemId: String, val at: LocalDateTime?) : TaskDetailEvent
}

class TaskDetailViewModel(app: Application) : AndroidViewModel(app) {

    private val container          = (app as OnlyFlowsApp).container
    private val taskRepo: TaskRepository                              = container.taskRepository
    private val projectRepo: ProjectRepository                        = container.projectRepository
    private val tagRepo: TagRepository                                = container.tagRepository
    private val scheduler: com.onlyflows.data.notifications.ReminderScheduler = container.reminderScheduler
    private val timeRepo: TimeEntryRepository                         = container.timeEntryRepository
    private val commentRepo: CommentRepository                        = container.commentRepository
    private val reminderRepo: ReminderRepository                      = container.reminderRepository
    private val attachmentRepo: AttachmentRepository                  = container.attachmentRepository
    private val locationRepo                                          = container.savedLocationRepository
    private val geofenceManager                                       = container.geofenceManager
    private val goalRepo: GoalRepository                              = container.goalRepository
    private val checklistReminderRepo: com.onlyflows.data.repository.ChecklistItemReminderRepository = container.checklistItemReminderRepository

    private val _uiState    = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    init {
        // Ticker: updates displaySeconds every second when timer is running
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_timerState.value.activeEntry == null) continue
                _timerState.update { state ->
                    val elapsed = state.activeEntry?.startedAt?.let {
                        ChronoUnit.SECONDS.between(it, LocalDateTime.now())
                    } ?: 0L
                    state.copy(displaySeconds = state.totalCompletedSeconds + elapsed)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun loadTask(taskId: String) {
        AppLog.d("TaskDetailVM", "loadTask: id=$taskId")
        viewModelScope.launch {
            combine(
                taskRepo.observeById(taskId).filterNotNull(),
                tagRepo.observeAll(),
                taskRepo.observeDependents(taskId),
                taskRepo.observeAll(),
            ) { task, tags, dependingTasks, allTasks ->
                object {
                    val task = task
                    val tags = tags
                    val dependingTasks = dependingTasks
                    val allTasks = allTasks
                }
            }
            .flatMapLatest { snapshot ->
                val projectFlow = snapshot.task.projectId?.let { pid ->
                    projectRepo.observeById(pid).map { it?.title }
                } ?: flowOf(null)
                val blockingFlow = snapshot.task.dependsOnTaskId?.let { bid ->
                    taskRepo.observeById(bid)
                } ?: flowOf(null)
                val commentsFlow = commentRepo.observeByTask(taskId)
                combine(projectFlow, blockingFlow, commentsFlow) { projectName, blockingTask, comments ->
                    TaskDetailUiState(
                        task           = snapshot.task,
                        tags           = snapshot.tags,
                        projectName    = projectName,
                        blockingTask   = blockingTask,
                        dependingTasks = snapshot.dependingTasks,
                        allTasks       = snapshot.allTasks,
                        comments       = comments,
                        isLoading      = false,
                        // preserve picker visibility
                        showDatePicker       = _uiState.value.showDatePicker,
                        showTagsPicker       = _uiState.value.showTagsPicker,
                        showWhenPicker       = _uiState.value.showWhenPicker,
                        showPriorityPicker   = _uiState.value.showPriorityPicker,
                        showDifficultyPicker = _uiState.value.showDifficultyPicker,
                        showImpactPicker     = _uiState.value.showImpactPicker,
                        showStartDatePicker  = _uiState.value.showStartDatePicker,
                        showRecurrencePicker = _uiState.value.showRecurrencePicker,
                        showReminderPicker   = _uiState.value.showReminderPicker,
                        showDependencyPicker = _uiState.value.showDependencyPicker,
                        showSmartMove        = _uiState.value.showSmartMove,
                    )
                }
            }
            .collect { newState ->
                _uiState.update { current ->
                    newState.copy(
                        reminders      = current.reminders,
                        attachments     = current.attachments,
                        attachmentError = current.attachmentError,
                        allGoals       = current.allGoals,
                        projects       = current.projects,
                        showGoalPicker            = current.showGoalPicker,
                        showAddGoal               = current.showAddGoal,
                        checklistSections         = current.checklistSections,
                        checklistItemReminders    = current.checklistItemReminders,
                    )
                }
            }
        }
    }

    fun loadReminders(taskId: String) {
        viewModelScope.launch {
            reminderRepo.observeByTask(taskId).collect { reminders ->
                _uiState.update { it.copy(reminders = reminders) }
            }
        }
    }

    fun loadAttachments(taskId: String) {
        viewModelScope.launch {
            attachmentRepo.observeByTask(taskId).collect { attachments ->
                _uiState.update { it.copy(attachments = attachments) }
            }
        }
    }

    fun loadProjects() {
        viewModelScope.launch {
            projectRepo.observeAllProjectsAndLists().collect { projects ->
                _uiState.update { it.copy(projects = projects) }
            }
        }
    }

    fun loadGoals() {
        viewModelScope.launch {
            goalRepo.observeActive().collect { goals ->
                _uiState.update { it.copy(allGoals = goals) }
            }
        }
    }

    fun loadChecklistSections(taskId: String) {
        viewModelScope.launch {
            taskRepo.observeChecklistSections(taskId).collect { sections ->
                _uiState.update { it.copy(checklistSections = sections) }
            }
        }
    }

    fun loadChecklistItemReminders(taskId: String) {
        viewModelScope.launch {
            combine(
                taskRepo.observeById(taskId).filterNotNull(),
                checklistReminderRepo.observeAll(),
            ) { task, reminders ->
                val itemIds = task.checklistItems.map { it.id }.toSet()
                reminders.filter { it.checklistItemId in itemIds }
            }.collect { filtered ->
                _uiState.update { it.copy(checklistItemReminders = filtered) }
            }
        }
    }

    fun loadTimer(taskId: String) {
        viewModelScope.launch {
            timeRepo.observeByTask(taskId).collect { entries ->
                val active    = entries.firstOrNull { it.endedAt == null }
                val completed = entries.filter { it.endedAt != null }
                val totalSecs = completed.sumOf { ChronoUnit.SECONDS.between(it.startedAt, it.endedAt!!) }
                val elapsed   = active?.startedAt?.let { ChronoUnit.SECONDS.between(it, LocalDateTime.now()) } ?: 0L
                _timerState.value = TimerState(
                    activeEntry            = active,
                    totalCompletedSeconds  = totalSecs,
                    displaySeconds         = totalSecs + elapsed,
                )
            }
        }
    }

    fun onEvent(event: TaskDetailEvent) {
        val task = _uiState.value.task ?: return
        when (event) {
            is TaskDetailEvent.ToggleChecklistItem -> viewModelScope.launch {
                taskRepo.toggleChecklistItem(event.itemId, !event.current)
            }
            is TaskDetailEvent.AddChecklistItem -> viewModelScope.launch {
                if (event.title.isBlank()) return@launch
                val item = ChecklistItem(
                    id        = "ci_${System.currentTimeMillis()}",
                    taskId    = task.id,
                    title     = event.title,
                    sortOrder = task.checklistItems.count { it.sectionId == event.sectionId },
                    sectionId = event.sectionId,
                )
                taskRepo.addChecklistItem(item)
            }
            is TaskDetailEvent.ReorderChecklistItems -> viewModelScope.launch {
                taskRepo.reorderChecklistItems(event.items)
            }
            is TaskDetailEvent.AddChecklistSection -> viewModelScope.launch {
                if (event.title.isBlank()) return@launch
                taskRepo.addChecklistSection(
                    com.onlyflows.domain.model.ChecklistSection(
                        id        = "cs_${System.currentTimeMillis()}",
                        taskId    = task.id,
                        title     = event.title,
                        sortOrder = _uiState.value.checklistSections.size,
                    )
                )
            }
            is TaskDetailEvent.RenameChecklistSection -> viewModelScope.launch {
                val section = _uiState.value.checklistSections.find { it.id == event.sectionId } ?: return@launch
                taskRepo.renameChecklistSection(section.copy(title = event.title, updatedAt = LocalDateTime.now()))
            }
            is TaskDetailEvent.DeleteChecklistSection -> viewModelScope.launch {
                taskRepo.deleteChecklistSection(event.sectionId)
            }
            is TaskDetailEvent.SetChecklistItemSection -> viewModelScope.launch {
                taskRepo.setChecklistItemSection(event.itemId, event.sectionId)
            }
            is TaskDetailEvent.SetChecklistItemReminder -> viewModelScope.launch {
                val item = taskRepo.getChecklistItemById(event.itemId) ?: return@launch
                if (event.at == null) {
                    checklistReminderRepo.clear(event.itemId)
                    scheduler.cancelChecklistReminder("cir_${event.itemId}")
                } else {
                    val reminder = com.onlyflows.domain.model.ChecklistItemReminder(
                        id              = "cir_${event.itemId}",
                        checklistItemId = event.itemId,
                        scheduledAt     = event.at,
                    )
                    checklistReminderRepo.set(reminder)
                    scheduler.scheduleChecklistReminder(
                        reminderId = reminder.id,
                        itemId     = item.id,
                        taskId     = item.taskId,
                        title      = item.title,
                        at         = event.at,
                    )
                }
            }
            is TaskDetailEvent.UpdateTitle -> viewModelScope.launch {
                AppLog.d("TaskDetailVM", "UpdateTitle: \"${task.title}\" → \"${event.title}\" id=${task.id}")
                taskRepo.update(task.copy(title = event.title, updatedAt = LocalDateTime.now()))
            }
            is TaskDetailEvent.UpdateNote -> viewModelScope.launch {
                AppLog.d("TaskDetailVM", "UpdateNote: id=${task.id} len=${event.note.length}")
                taskRepo.update(task.copy(note = event.note, updatedAt = LocalDateTime.now()))
            }
            is TaskDetailEvent.SetDueDate -> {
                AppLog.d("TaskDetailVM", "SetDueDate: \"${task.title}\" date=${event.date} time=${event.dueTime} prevDue=${task.dueDate} group=${task.scheduledGroup}")
                viewModelScope.launch {
                    var updated = task.copy(
                        dueDate   = event.date,
                        dueTime   = event.dueTime,
                        endTime   = event.endTime,
                        updatedAt = LocalDateTime.now(),
                    )
                    // Clearing the due date on a floating task (no project, no group) would drop
                    // it into Inbox. Assign a default group to keep it accessible.
                    if (event.date == null && task.startDate == null
                        && task.projectId == null && task.scheduledGroup == null) {
                        updated = updated.copy(
                            scheduledGroup = TaskGroup.ANYTIME
                        )
                        AppLog.d("TaskDetailVM", "SetDueDate null→floating: assigned group=${updated.scheduledGroup}")
                    }
                    taskRepo.update(updated)

                    // Schedule imminence alarm
                    val scheduler = ReminderScheduler(getApplication())
                    val alarmId = "imm_${task.id}"
                    val dt = event.date
                    val time = event.dueTime
                    if (dt != null && time != null) {
                        val lead = container.notificationPreferences.imminenceLeadMinutes.first()
                        val fireAt = LocalDateTime.of(dt, time).minusMinutes(lead.toLong())
                        if (fireAt.isAfter(LocalDateTime.now())) {
                            scheduler.scheduleImminence(alarmId, task.id, task.title, fireAt)
                        } else {
                            scheduler.cancelImminence(alarmId)
                        }
                    } else {
                        scheduler.cancelImminence(alarmId)
                    }
                }
                _uiState.update { it.copy(showDatePicker = false) }
            }
            is TaskDetailEvent.SetScheduledGroup -> {
                AppLog.d("TaskDetailVM", "SetScheduledGroup: \"${task.title}\" ${task.scheduledGroup} → ${event.group}")
                viewModelScope.launch {
                    taskRepo.update(task.copy(scheduledGroup = event.group, updatedAt = LocalDateTime.now()))
                }
                _uiState.update { it.copy(showWhenPicker = false) }
            }
            is TaskDetailEvent.SetWhenDate -> {
                viewModelScope.launch {
                    taskRepo.update(task.copy(startDate = event.date, scheduledGroup = null, updatedAt = LocalDateTime.now()))
                }
                _uiState.update { it.copy(showWhenPicker = false) }
            }
            is TaskDetailEvent.ToggleTag -> viewModelScope.launch {
                val tagIds = task.tagIds.toMutableList()
                if (event.tagId in tagIds) tagIds.remove(event.tagId) else tagIds.add(event.tagId)
                taskRepo.update(task.copy(tagIds = tagIds, updatedAt = LocalDateTime.now()))
            }
            is TaskDetailEvent.CreateTag -> viewModelScope.launch {
                val newTag = com.onlyflows.domain.model.Tag(
                    id   = "tag_${System.currentTimeMillis()}",
                    name = event.name,
                )
                tagRepo.insert(newTag)
                // A tag made from a task is meant for that task
                taskRepo.update(task.copy(tagIds = task.tagIds + newTag.id, updatedAt = LocalDateTime.now()))
            }
            is TaskDetailEvent.DeleteTag -> viewModelScope.launch {
                tagRepo.delete(event.tagId)
            }
            TaskDetailEvent.ToggleStar     -> viewModelScope.launch {
                AppLog.d("TaskDetailVM", "${if (!task.isStarred) "star" else "unstar"}: \"${task.title}\"")
                taskRepo.setStarred(task.id, !task.isStarred)
            }
            TaskDetailEvent.ToggleComplete -> viewModelScope.launch {
                val completing = !task.isCompleted
                AppLog.d("TaskDetailVM", "toggleComplete: \"${task.title}\" ${task.isCompleted} → $completing recurrence=${task.recurrence != null}")
                // Recurring tasks keep their reminders: completeRecurring() moves them onto
                // the next occurrence (or clears them when the recurrence ends).
                if (completing && task.recurrence == null) {
                    // Cancel each reminder alarm individually (keyed by reminderId)
                    _uiState.value.reminders.forEach { scheduler.cancelByReminderId(it.id) }
                    // Legacy cancel for any alarm keyed by taskId (pre-v31 reminders)
                    scheduler.cancel(task.id)
                    reminderRepo.deleteByTask(task.id)
                    taskRepo.update(task.copy(hasReminders = false, updatedAt = LocalDateTime.now()))
                }
                // endCount + linked-goal progress are handled inside TaskRepository (all completion paths)
                if (completing && task.recurrence != null) {
                    taskRepo.completeRecurring(task.id)
                } else {
                    taskRepo.setCompleted(task.id, completing)
                }
            }
            TaskDetailEvent.Duplicate -> viewModelScope.launch {
                // Same list, dates, tags and subtasks, not done, no history (timers, comments, reminders)
                val now = LocalDateTime.now()
                val copyId = java.util.UUID.randomUUID().toString()
                taskRepo.insert(task.copy(
                    id = copyId, title = task.title, isCompleted = false, completedAt = null,
                    checklistItems = emptyList(), createdAt = now, updatedAt = now,
                    hasReminders = false, hasAttachments = false, hasComments = false, hasTimeEntries = false,
                ))
                task.checklistItems.forEachIndexed { i, item ->
                    taskRepo.addChecklistItem(item.copy(id = "cli_${System.currentTimeMillis()}_$i", taskId = copyId, isCompleted = false))
                }
                getApplication<OnlyFlowsApp>().offerUndo("\"${task.title}\" duplicated") { taskRepo.softDelete(copyId) }
            }
            TaskDetailEvent.Delete -> viewModelScope.launch {
                AppLog.d("TaskDetailVM", "delete: \"${task.title}\" id=${task.id}")
                timeRepo.getActiveEntry(task.id)?.let { timeRepo.stopEntry(it.id) }
                taskRepo.softDelete(task.id)
                getApplication<OnlyFlowsApp>().offerUndo("\"${task.title}\" deleted") { taskRepo.restoreFromTrash(task.id) }
            }
            TaskDetailEvent.ShowDatePicker -> _uiState.update { it.copy(showDatePicker = true) }
            TaskDetailEvent.HideDatePicker -> _uiState.update { it.copy(showDatePicker = false) }
            TaskDetailEvent.ShowTagsPicker -> _uiState.update { it.copy(showTagsPicker = true) }
            TaskDetailEvent.HideTagsPicker -> _uiState.update { it.copy(showTagsPicker = false) }
            TaskDetailEvent.ShowWhenPicker -> _uiState.update { it.copy(showWhenPicker = true) }
            TaskDetailEvent.HideWhenPicker -> _uiState.update { it.copy(showWhenPicker = false) }
            is TaskDetailEvent.SetSection -> viewModelScope.launch {
                taskRepo.update(task.copy(sectionId = event.sectionId, updatedAt = LocalDateTime.now()))
            }
            is TaskDetailEvent.SetPriority -> viewModelScope.launch {
                AppLog.d("TaskDetailVM", "SetPriority: \"${task.title}\" ${task.priority} → ${event.priority}")
                taskRepo.update(task.copy(priority = event.priority, updatedAt = LocalDateTime.now()))
                _uiState.update { it.copy(showPriorityPicker = false) }
            }
            TaskDetailEvent.ShowPriorityPicker -> _uiState.update { it.copy(showPriorityPicker = true) }
            TaskDetailEvent.HidePriorityPicker -> _uiState.update { it.copy(showPriorityPicker = false) }
            is TaskDetailEvent.SetDifficulty -> viewModelScope.launch {
                taskRepo.update(task.copy(difficulty = event.difficulty, updatedAt = LocalDateTime.now()))
                _uiState.update { it.copy(showDifficultyPicker = false) }
            }
            TaskDetailEvent.ShowDifficultyPicker -> _uiState.update { it.copy(showDifficultyPicker = true) }
            TaskDetailEvent.HideDifficultyPicker -> _uiState.update { it.copy(showDifficultyPicker = false) }
            is TaskDetailEvent.SetImpact -> viewModelScope.launch {
                taskRepo.update(task.copy(impact = event.impact, updatedAt = LocalDateTime.now()))
                _uiState.update { it.copy(showImpactPicker = false) }
            }
            TaskDetailEvent.ShowImpactPicker -> _uiState.update { it.copy(showImpactPicker = true) }
            TaskDetailEvent.HideImpactPicker -> _uiState.update { it.copy(showImpactPicker = false) }
            is TaskDetailEvent.SetStartDate -> {
                AppLog.d("TaskDetailVM", "SetStartDate: \"${task.title}\" ${task.startDate} → ${event.date} time=${event.time}")
                viewModelScope.launch {
                    var updated = task.copy(
                        startDate = event.date,
                        startTime = if (event.date != null) event.time else null,
                        updatedAt = LocalDateTime.now(),
                    )
                    if (event.date == null && task.dueDate == null
                        && task.projectId == null && task.scheduledGroup == null) {
                        updated = updated.copy(
                            scheduledGroup = TaskGroup.ANYTIME
                        )
                        AppLog.d("TaskDetailVM", "SetStartDate null→floating: assigned group=${updated.scheduledGroup}")
                    }
                    taskRepo.update(updated)

                    // Arm/cancel the "starts now" alert
                    val startScheduler = ReminderScheduler(getApplication())
                    val fireAt = if (event.date != null && event.time != null)
                        LocalDateTime.of(event.date, event.time) else null
                    if (fireAt != null && fireAt.isAfter(LocalDateTime.now())) {
                        startScheduler.scheduleImminence(
                            "start_${task.id}", task.id, task.title, fireAt,
                            kind = com.onlyflows.data.notifications.ImminenceReceiver.KIND_START,
                        )
                    } else {
                        startScheduler.cancelImminence("start_${task.id}")
                    }
                }
                _uiState.update { it.copy(showStartDatePicker = false) }
            }
            is TaskDetailEvent.SetRecurrence -> {
                AppLog.d("TaskDetailVM", "SetRecurrence: \"${task.title}\" rule=${event.rule}")
                viewModelScope.launch { taskRepo.update(task.copy(recurrence = event.rule, updatedAt = LocalDateTime.now())) }
                _uiState.update { it.copy(showRecurrencePicker = false) }
            }
            is TaskDetailEvent.AddReminder -> viewModelScope.launch {
                AppLog.d("TaskDetailVM", "AddReminder: at=${event.at} recurrence=${event.recurrenceType} for \"${task.title}\" id=${task.id}")
                val reminderId = "rem_${System.currentTimeMillis()}"
                val reminder = Reminder(
                    id             = reminderId,
                    taskId         = task.id,
                    scheduledAt    = event.at,
                    locationId     = event.locationId,
                    recurrenceType = event.recurrenceType,
                )
                reminderRepo.add(reminder)
                scheduler.schedule(reminderId, task.id, task.title, task.note, event.at, event.recurrenceType)
                // Register geofence if a location is attached
                event.locationId?.let { locId ->
                    locationRepo.getById(locId)?.let { loc ->
                        geofenceManager.register(loc.id, loc.latitude, loc.longitude, loc.radiusMeters)
                    }
                }
                taskRepo.update(task.copy(hasReminders = true, updatedAt = LocalDateTime.now()))
                _uiState.update { it.copy(showReminderPicker = false) }
            }
            is TaskDetailEvent.DeleteReminder -> viewModelScope.launch {
                // Unregister geofence if this was a location-based reminder
                _uiState.value.reminders.find { it.id == event.id }
                    ?.locationId?.let { geofenceManager.unregister(it) }
                reminderRepo.delete(event.id)
                val remaining = _uiState.value.reminders.filter { it.id != event.id }
                scheduler.cancel(task.id)
                remaining.forEach { r ->
                    scheduler.schedule(r.id, task.id, task.title, task.note, r.scheduledAt, r.recurrenceType)
                }
                taskRepo.update(task.copy(hasReminders = remaining.isNotEmpty(), updatedAt = LocalDateTime.now()))
            }
            TaskDetailEvent.ShowStartDatePicker  -> _uiState.update { it.copy(showStartDatePicker = true) }
            TaskDetailEvent.HideStartDatePicker  -> _uiState.update { it.copy(showStartDatePicker = false) }
            TaskDetailEvent.ShowRecurrencePicker -> _uiState.update { it.copy(showRecurrencePicker = true) }
            TaskDetailEvent.HideRecurrencePicker -> _uiState.update { it.copy(showRecurrencePicker = false) }
            TaskDetailEvent.ShowReminderPicker   -> _uiState.update { it.copy(showReminderPicker = true) }
            TaskDetailEvent.HideReminderPicker   -> _uiState.update { it.copy(showReminderPicker = false) }
            is TaskDetailEvent.ShowChecklistDatePicker -> _uiState.update {
                it.copy(checklistDatePickerItemId = event.itemId)
            }
            TaskDetailEvent.HideChecklistDatePicker -> _uiState.update {
                it.copy(checklistDatePickerItemId = null)
            }
            is TaskDetailEvent.SetChecklistItemDates -> viewModelScope.launch {
                val task = _uiState.value.task ?: return@launch
                val item = task.checklistItems.find { it.id == event.itemId } ?: return@launch
                taskRepo.updateChecklistItem(
                    item.copy(startDate = event.startDate, dueDate = event.dueDate)
                )
                _uiState.update { it.copy(checklistDatePickerItemId = null) }
            }
            is TaskDetailEvent.SetDependsOn -> viewModelScope.launch {
                taskRepo.setDependsOn(task.id, event.taskId)
                _uiState.update { it.copy(showDependencyPicker = false) }
            }
            TaskDetailEvent.ShowDependencyPicker -> _uiState.update { it.copy(showDependencyPicker = true) }
            TaskDetailEvent.HideDependencyPicker -> _uiState.update { it.copy(showDependencyPicker = false) }
            TaskDetailEvent.StartTimer -> viewModelScope.launch {
                // Stop any running entry first (safety)
                timeRepo.getActiveEntry(task.id)?.let { timeRepo.stopEntry(it.id) }
                timeRepo.insert(TimeEntry(
                    id        = "te_${System.currentTimeMillis()}",
                    taskId    = task.id,
                    startedAt = LocalDateTime.now(),
                ))
            }
            TaskDetailEvent.PauseTimer -> viewModelScope.launch {
                timeRepo.getActiveEntry(task.id)?.let { timeRepo.stopEntry(it.id) }
            }
            TaskDetailEvent.StopTimer -> viewModelScope.launch {
                timeRepo.getActiveEntry(task.id)?.let { timeRepo.stopEntry(it.id) }
            }
            is TaskDetailEvent.AddComment -> viewModelScope.launch {
                if (event.content.isBlank()) return@launch
                commentRepo.add(Comment(
                    id        = "cmt_${System.currentTimeMillis()}",
                    taskId    = task.id,
                    content   = event.content.trim(),
                ))
            }
            is TaskDetailEvent.EditComment -> viewModelScope.launch {
                commentRepo.edit(event.id, event.content.trim())
            }
            is TaskDetailEvent.DeleteComment -> viewModelScope.launch {
                commentRepo.delete(event.id)
            }
            is TaskDetailEvent.AddAttachment -> viewModelScope.launch {
                val attachment = Attachment(
                    id       = "att_${System.currentTimeMillis()}",
                    taskId   = task.id,
                    fileName = event.fileName,
                    mimeType = event.mimeType,
                    uri      = event.uri,
                    fileSize = event.fileSize,
                )
                // The repository copies the bytes into app storage; a failed copy must not
                // leave the task flagged as having an attachment that does not exist.
                if (attachmentRepo.add(attachment)) {
                    taskRepo.update(task.copy(hasAttachments = true, updatedAt = LocalDateTime.now()))
                } else {
                    _uiState.update { it.copy(attachmentError = "Could not copy \"${event.fileName}\"") }
                }
            }
            TaskDetailEvent.ClearAttachmentError -> _uiState.update { it.copy(attachmentError = null) }
            is TaskDetailEvent.DeleteAttachment -> viewModelScope.launch {
                attachmentRepo.delete(event.id)
                val remaining = _uiState.value.attachments.filter { it.id != event.id }
                if (remaining.isEmpty()) {
                    taskRepo.update(task.copy(hasAttachments = false, updatedAt = LocalDateTime.now()))
                }
            }
            TaskDetailEvent.ShowSmartMove -> _uiState.update { it.copy(showSmartMove = true) }
            TaskDetailEvent.HideSmartMove -> _uiState.update { it.copy(showSmartMove = false) }
            is TaskDetailEvent.MoveTask -> viewModelScope.launch {
                if (event.projectId != null) {
                    taskRepo.moveTask(task.id, event.projectId, event.sectionId)
                } else {
                    taskRepo.moveTask(task.id, null, null)
                    taskRepo.setScheduledGroup(task.id, event.scheduledGroup)
                }
                _uiState.update { it.copy(showSmartMove = false) }
            }
            TaskDetailEvent.ConvertToProject -> viewModelScope.launch {
                val newProject = Project(
                    id    = "proj_${UUID.randomUUID()}",
                    title = task.title,
                    note  = task.note ?: "",
                    dueDate = task.dueDate,
                )
                projectRepo.insert(newProject)
                task.checklistItems.forEachIndexed { index, item ->
                    val newTask = Task(
                        id        = UUID.randomUUID().toString(),
                        title     = item.title,
                        projectId = newProject.id,
                        sortOrder = index,
                        isCompleted = item.isCompleted,
                    )
                    taskRepo.insert(newTask)
                }
                taskRepo.delete(task.id)
                _uiState.update { it.copy(convertedProjectId = newProject.id) }
            }
            TaskDetailEvent.ShowGoalPicker -> _uiState.update { it.copy(showGoalPicker = true) }
            TaskDetailEvent.HideGoalPicker -> _uiState.update { it.copy(showGoalPicker = false) }
            is TaskDetailEvent.SetGoals -> viewModelScope.launch {
                taskRepo.setGoals(task.id, event.goalIds)
                _uiState.update { it.copy(showGoalPicker = false) }
            }
            TaskDetailEvent.ShowAddGoal -> _uiState.update { it.copy(showGoalPicker = false, showAddGoal = true) }
            TaskDetailEvent.HideAddGoal -> _uiState.update { it.copy(showAddGoal = false, showGoalPicker = true) }
            is TaskDetailEvent.CreateAndAttachGoal -> viewModelScope.launch {
                val newGoalId = UUID.randomUUID().toString()
                goalRepo.insert(
                    Goal(
                        id          = newGoalId,
                        title       = event.title,
                        frequency   = event.frequency,
                        targetCount = event.targetCount,
                        colorHex    = event.colorHex,
                        emoji       = event.emoji,
                        deadline    = event.deadline,
                        tags        = event.tags,
                    )
                )
                val newIds = task.goalIds + newGoalId
                taskRepo.setGoals(task.id, newIds)
                _uiState.update { it.copy(showAddGoal = false) }
            }
        }
    }
}
