package com.onlyflows.ui.screens.goals

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.onlyflows.OnlyFlowsApp
import com.onlyflows.domain.model.Goal
import com.onlyflows.domain.model.GoalLog
import com.onlyflows.data.repository.GoalLogRepository
import com.onlyflows.data.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class GoalDetailUiState(
    val goal: Goal? = null,
    val logs: List<GoalLog> = emptyList(),
    val commentDraft: String = "",
    val showAddLog: Boolean = false,
    val showEditGoal: Boolean = false,
)

sealed interface GoalDetailEvent {
    data class SetComment(val text: String) : GoalDetailEvent
    data object ShowAddLog : GoalDetailEvent
    data object HideAddLog : GoalDetailEvent
    data class AddLog(val label: String, val note: String, val tags: List<String>, val amount: Int = 1) : GoalDetailEvent
    data class DeleteLog(val logId: String) : GoalDetailEvent
    data class ToggleStar(val logId: String, val starred: Boolean) : GoalDetailEvent
    data object ShowEditGoal : GoalDetailEvent
    data object HideEditGoal : GoalDetailEvent
    data class UpdateGoal(
        val title: String,
        val frequency: com.onlyflows.domain.model.GoalFrequency,
        val targetCount: Int,
        val colorHex: String,
        val emoji: String,
        val deadline: java.time.LocalDate?,
        val tags: List<String>,
    ) : GoalDetailEvent
    data object DeleteGoal : GoalDetailEvent
}

class GoalDetailViewModel(
    app: Application,
    savedState: SavedStateHandle,
) : AndroidViewModel(app) {

    private val goalId: String = savedState["goalId"] ?: ""
    private val goalRepo: GoalRepository = (app as OnlyFlowsApp).container.goalRepository
    private val logRepo: GoalLogRepository = (app as OnlyFlowsApp).container.goalLogRepository

    init {
        // Reset this goal's period if it rolled over since last visit
        viewModelScope.launch { goalRepo.getById(goalId)?.let { goalRepo.rolloverIfExpired(it) } }
    }

    private val _commentDraft = MutableStateFlow("")
    private val _showAddLog = MutableStateFlow(false)

    private val _showEditGoal = MutableStateFlow(false)

    val uiState: StateFlow<GoalDetailUiState> = combine(
        goalRepo.observeById(goalId),
        logRepo.observeByGoal(goalId),
        _commentDraft,
        _showAddLog,
        _showEditGoal,
    ) { goal, logs, draft, showAdd, showEdit ->
        GoalDetailUiState(goal = goal, logs = logs, commentDraft = draft, showAddLog = showAdd, showEditGoal = showEdit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalDetailUiState())

    fun onEvent(event: GoalDetailEvent) {
        when (event) {
            is GoalDetailEvent.SetComment -> _commentDraft.value = event.text
            GoalDetailEvent.ShowAddLog -> _showAddLog.value = true
            GoalDetailEvent.HideAddLog -> _showAddLog.value = false
            is GoalDetailEvent.AddLog -> {
                _showAddLog.value = false
                viewModelScope.launch {
                    logRepo.insert(
                        GoalLog(
                            id     = UUID.randomUUID().toString(),
                            goalId = goalId,
                            label  = event.label,
                            note   = event.note,
                            tags   = event.tags,
                        )
                    )
                    // An entry is progress: it moves the counter like ticking a linked task does
                    val goal = uiState.value.goal ?: return@launch
                    if (event.amount > 0) {
                        val next = (goal.currentCount + event.amount).coerceAtMost(goal.targetCount)
                        goalRepo.setProgress(goalId, next)
                        if (next >= goal.targetCount) goalRepo.setCompleted(goalId, true)
                    }
                }
            }
            is GoalDetailEvent.DeleteLog -> viewModelScope.launch { logRepo.softDelete(event.logId) }
            is GoalDetailEvent.ToggleStar -> viewModelScope.launch { logRepo.setStarred(event.logId, event.starred) }
            GoalDetailEvent.ShowEditGoal -> _showEditGoal.value = true
            GoalDetailEvent.HideEditGoal -> _showEditGoal.value = false
            is GoalDetailEvent.UpdateGoal -> viewModelScope.launch {
                val current = uiState.value.goal ?: return@launch
                goalRepo.update(
                    current.copy(
                        title       = event.title,
                        frequency   = event.frequency,
                        targetCount = event.targetCount,
                        colorHex    = event.colorHex,
                        emoji       = event.emoji,
                        deadline    = event.deadline,
                        tags        = event.tags,
                        updatedAt   = java.time.LocalDateTime.now(),
                    )
                )
                _showEditGoal.value = false
            }
            GoalDetailEvent.DeleteGoal -> viewModelScope.launch {
                goalRepo.softDelete(goalId)
            }
        }
    }
}
