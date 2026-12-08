package com.onlyflows.data.repository

import com.onlyflows.data.local.dao.FolderDao
import com.onlyflows.data.local.dao.ProjectDao
import com.onlyflows.data.local.dao.SectionDao
import com.onlyflows.data.local.dao.StatusLogDao
import com.onlyflows.data.local.dao.SyncDao
import com.onlyflows.data.local.dao.TagDao
import com.onlyflows.data.local.dao.TaskDao
import com.onlyflows.data.local.entity.DeletedEntityEntity
import com.onlyflows.data.local.entity.StatusLogEntity
import com.onlyflows.data.local.entity.toDomain
import com.onlyflows.data.local.entity.toEntity
import com.onlyflows.data.lan.LanSyncWriter
import com.onlyflows.domain.model.ActionLog
import com.onlyflows.domain.model.ActionType
import com.onlyflows.domain.model.Folder
import com.onlyflows.domain.model.Project
import com.onlyflows.domain.model.ProjectStatus
import com.onlyflows.domain.model.Section
import com.onlyflows.domain.model.StatusLogEntry
import com.onlyflows.domain.model.Tag
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val sectionDao: SectionDao,
    private val statusLogDao: StatusLogDao,
    private val taskDao: TaskDao,
    private val actionLog: ActionLogRepository,
    private val syncDao: SyncDao,
    private val lanSyncWriter: LanSyncWriter,
    private val onTaskMutated: suspend () -> Unit,
) {

    private suspend fun tombstone(id: String, type: String) {
        val now = LocalDateTime.now()
        syncDao.insertTombstone(DeletedEntityEntity("tomb_$id", type, id, now))
        lanSyncWriter.writeTombstone(type, id, now)
    }

    private suspend fun log(type: ActionType, projectId: String, label: String, extra: String? = null) {
        actionLog.insert(
            ActionLog(
                id         = "al_${System.currentTimeMillis()}_${type.name}",
                actionType = type,
                entityId   = projectId,
                entityType = "project",
                label      = label,
                extra      = extra,
                occurredAt = LocalDateTime.now(),
            )
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAll(): Flow<List<Project>> =
        projectDao.observeActiveProjects().flatMapLatest { projects ->
            val flows = projects.map { project ->
                sectionDao.observeByProject(project.id).map { sections ->
                    project.toDomain(sections)
                }
            }
            if (flows.isEmpty()) kotlinx.coroutines.flow.flowOf(emptyList())
            else combine(flows) { it.toList() }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllItems(): Flow<List<Project>> =
        projectDao.observeActive().flatMapLatest { projects ->
            val flows = projects.map { project ->
                sectionDao.observeByProject(project.id).map { sections ->
                    project.toDomain(sections)
                }
            }
            if (flows.isEmpty()) kotlinx.coroutines.flow.flowOf(emptyList())
            else combine(flows) { it.toList() }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllProjectsAndLists(): Flow<List<Project>> =
        projectDao.observeActiveProjectsAndLists().flatMapLatest { projects ->
            val flows = projects.map { project ->
                sectionDao.observeByProject(project.id).map { sections ->
                    project.toDomain(sections)
                }
            }
            if (flows.isEmpty()) kotlinx.coroutines.flow.flowOf(emptyList())
            else combine(flows) { it.toList() }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeById(id: String): Flow<Project?> =
        projectDao.observeById(id).flatMapLatest { entity ->
            if (entity == null) kotlinx.coroutines.flow.flowOf(null)
            else sectionDao.observeByProject(id).map { sections -> entity.toDomain(sections) }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeChildren(parentId: String): Flow<List<Project>> =
        projectDao.observeChildren(parentId).flatMapLatest { projects ->
            val flows = projects.map { project ->
                sectionDao.observeByProject(project.id).map { sections ->
                    project.toDomain(sections)
                }
            }
            if (flows.isEmpty()) kotlinx.coroutines.flow.flowOf(emptyList())
            else combine(flows) { it.toList() }
        }

    suspend fun insert(project: Project) {
        projectDao.insert(project.toEntity())
        project.sections.forEach { sectionDao.insert(it.toEntity()) }
        statusLogDao.insert(
            StatusLogEntity(
                id        = "log_${project.id}_${System.currentTimeMillis()}",
                projectId = project.id,
                status    = project.status.name,
                changedAt = LocalDateTime.now().toString(),
            )
        )
        lanSyncWriter.writeProject(project.toEntity())
        project.sections.forEach { lanSyncWriter.writeSection(it.toEntity()) }
        log(ActionType.PROJECT_CREATED, project.id, project.title)
    }

    suspend fun update(project: Project) {
        val entity = project.copy(updatedAt = LocalDateTime.now()).toEntity()
        projectDao.update(entity)
        lanSyncWriter.writeProject(entity)
    }

    suspend fun delete(id: String) {
        val title = projectDao.getById(id)?.title ?: id
        tombstone(id, "projects")
        projectDao.delete(id)
        syncDao.softDeleteOfDeletedProjects(LocalDateTime.now().toString())
        log(ActionType.PROJECT_DELETED, id, title)
        onTaskMutated()
    }

    suspend fun archive(id: String) {
        projectDao.archive(id, LocalDateTime.now().toString())
        projectDao.getById(id)?.let { lanSyncWriter.writeProject(it) }
    }

    suspend fun unarchive(id: String) {
        projectDao.unarchive(id, LocalDateTime.now().toString())
        projectDao.getById(id)?.let { lanSyncWriter.writeProject(it) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeArchived(): Flow<List<Project>> =
        projectDao.observeArchived().flatMapLatest { projects ->
            val flows = projects.map { project ->
                sectionDao.observeByProject(project.id).map { sections ->
                    project.toDomain(sections)
                }
            }
            if (flows.isEmpty()) kotlinx.coroutines.flow.flowOf(emptyList())
            else combine(flows) { it.toList() }
        }

    suspend fun updateStatus(id: String, status: ProjectStatus) {
        val now = LocalDateTime.now()
        // Keep the original completion timestamp when DONE is re-applied; clear it on any
        // move back out of DONE so the deadline badge resumes counting.
        val completedAt = when {
            status != ProjectStatus.DONE -> null
            else -> projectDao.getById(id)?.completedAt ?: now.toString()
        }
        projectDao.updateStatus(id, status.name, completedAt, now.toString())
        statusLogDao.insert(
            StatusLogEntity(
                id        = "log_${id}_${System.currentTimeMillis()}",
                projectId = id,
                status    = status.name,
                changedAt = LocalDateTime.now().toString(),
            )
        )
        val project = projectDao.getById(id)
        project?.let { lanSyncWriter.writeProject(it) }
        log(ActionType.PROJECT_STATUS_CHANGED, id, project?.title ?: id, extra = status.name)
    }

    suspend fun insertSection(section: Section) {
        sectionDao.insert(section.toEntity())
        lanSyncWriter.writeSection(section.toEntity())
        log(ActionType.SECTION_CREATED, section.id, section.title)
    }

    suspend fun updateSection(section: Section) {
        val entity = section.toEntity().copy(updatedAt = LocalDateTime.now())
        sectionDao.update(entity)
        lanSyncWriter.writeSection(entity)
    }

    suspend fun deleteSection(sectionId: String) {
        tombstone(sectionId, "sections")
        val now = LocalDateTime.now().toString()
        taskDao.softDeleteBySection(sectionId, now)
        sectionDao.delete(sectionId)
        log(ActionType.SECTION_DELETED, sectionId, sectionId)
        onTaskMutated()
    }

    fun observeStatusLog(projectId: String): Flow<List<StatusLogEntry>> =
        statusLogDao.observeByProject(projectId).map { list -> list.map { it.toDomain() } }
}

class FolderRepository(
    private val folderDao: FolderDao,
    private val syncDao: SyncDao,
    private val lanSyncWriter: LanSyncWriter,
) {

    fun observeAll(): Flow<List<Folder>> =
        folderDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun insert(folder: Folder) {
        folderDao.insert(folder.toEntity())
        lanSyncWriter.writeFolder(folder.toEntity())
    }

    suspend fun update(folder: Folder) {
        folderDao.update(folder.toEntity())
        lanSyncWriter.writeFolder(folder.toEntity())
    }

    suspend fun delete(id: String) {
        val now = LocalDateTime.now()
        syncDao.insertTombstone(DeletedEntityEntity("tomb_$id", "folders", id, now))
        lanSyncWriter.writeTombstone("folders", id, now)
        folderDao.delete(id)
    }
}

class TagRepository(
    private val tagDao: TagDao,
    private val syncDao: SyncDao,
    private val lanSyncWriter: LanSyncWriter,
) {

    fun observeAll(): Flow<List<Tag>> =
        tagDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeUnused(): Flow<List<Tag>> =
        tagDao.observeUnused().map { list -> list.map { it.toDomain() } }

    fun observeUsageCount(tagId: String): Flow<Int> =
        tagDao.observeUsageCount(tagId)

    suspend fun insert(tag: Tag) {
        tagDao.insert(tag.toEntity())
        lanSyncWriter.writeTag(tag.toEntity())
    }

    suspend fun update(tag: Tag) {
        tagDao.update(tag.toEntity())
        lanSyncWriter.writeTag(tag.toEntity())
    }

    suspend fun delete(id: String) {
        val now = LocalDateTime.now()
        syncDao.insertTombstone(DeletedEntityEntity("tomb_$id", "tags", id, now))
        lanSyncWriter.writeTombstone("tags", id, now)
        tagDao.removeFromTasks(id, now.toString())
        tagDao.delete(id)
    }

    suspend fun deleteUnused() {
        val now = LocalDateTime.now()
        tagDao.getUnusedIds().forEach { id ->
            syncDao.insertTombstone(DeletedEntityEntity("tomb_$id", "tags", id, now))
            lanSyncWriter.writeTombstone("tags", id, now)
        }
        tagDao.deleteUnused()
    }

    /** Renames a folder across every tag in it; a blank [newName] dissolves the folder. */
    suspend fun renameGroup(oldName: String, newName: String?) {
        val now     = LocalDateTime.now()
        val cleaned = newName?.trim()?.takeIf { it.isNotEmpty() }
        tagDao.renameGroup(oldName, cleaned, now)
        tagDao.getAll().filter { it.groupName == cleaned }.forEach { lanSyncWriter.writeTag(it) }
    }
}
