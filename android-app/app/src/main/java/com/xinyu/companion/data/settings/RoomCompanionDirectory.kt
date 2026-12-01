package com.xinyu.companion.data.settings

import android.content.Context
import androidx.room.withTransaction
import com.xinyu.companion.data.local.AppDatabase
import com.xinyu.companion.data.local.CompanionEntity
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.workspace.CompanionDirectory
import java.util.UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomCompanionDirectory @Inject constructor(
    private val databaseProvider: Provider<AppDatabase>,
    @ApplicationContext context: Context,
) : CompanionDirectory {
    private val database by lazy { databaseProvider.get() }
    private val dao by lazy { database.workspaceDao() }
    private val legacyPreferences = context.getSharedPreferences(
        LEGACY_PROFILE_PREFERENCES,
        Context.MODE_PRIVATE,
    )
    private val importPreferences = context.getSharedPreferences(
        IMPORT_PREFERENCES,
        Context.MODE_PRIVATE,
    )

    override val companions: Flow<List<CompanionProfile>> =
        dao.observeCompanions().map { rows -> rows.map(CompanionEntity::toDomain) }

    override suspend fun ensureDefault(): CompanionProfile = database.withTransaction {
        val existing = dao.getCompanion(CompanionProfile.MAIN_COMPANION_ID)
        val legacy = readLegacyProfile()
        val imported = importPreferences.getBoolean(KEY_LEGACY_IMPORTED, false)
        val now = System.currentTimeMillis()
        val entity = when {
            existing == null -> {
                val profile = legacy ?: CompanionProfile()
                profile.copy(id = CompanionProfile.MAIN_COMPANION_ID).toEntity(now)
            }
            !imported && legacy != null -> {
                existing.copy(
                    name = legacy.displayName,
                    avatarPath = legacy.avatarPath,
                    backgroundPath = legacy.backgroundPath ?: existing.backgroundPath,
                    updatedAt = now,
                )
            }
            else -> existing
        }
        if (existing == null) {
            dao.insertCompanion(entity)
        } else if (entity != existing) {
            dao.updateCompanion(entity)
        }
        importPreferences.edit().putBoolean(KEY_LEGACY_IMPORTED, true).apply()
        entity.toDomain()
    }

    override suspend fun load(companionId: String): CompanionProfile? =
        dao.getCompanion(companionId)?.toDomain()

    override suspend fun save(profile: CompanionProfile): CompanionProfile {
        val clean = profile.normalized()
        val now = System.currentTimeMillis()
        val existing = dao.getCompanion(clean.id)
        val entity = clean.toEntity(
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        )
        if (existing == null) dao.insertCompanion(entity) else dao.updateCompanion(entity)
        return entity.toDomain()
    }

    override suspend fun create(name: String): CompanionProfile {
        val now = System.currentTimeMillis()
        val profile = CompanionProfile(
            id = "companion-${UUID.randomUUID()}",
            name = name.normalizedCompanionName(),
        )
        dao.insertCompanion(profile.toEntity(now))
        return profile
    }

    override suspend fun delete(companionId: String) {
        require(companionId != CompanionProfile.MAIN_COMPANION_ID) {
            "默认角色不能删除"
        }
        database.withTransaction {
            val memoryDao = database.memoryDao()
            memoryDao.deleteJobsForCompanion(companionId)
            memoryDao.deleteSummariesForCompanion(companionId)
            dao.deleteConversationsForCompanion(companionId)
            memoryDao.deleteMemoriesForCompanion(companionId)
            dao.deleteCompanion(companionId)
            memoryDao.expireMemoriesWithoutEvidence(System.currentTimeMillis())
        }
    }

    private fun readLegacyProfile(): CompanionProfile? {
        val name = legacyPreferences.getString(LEGACY_KEY_NAME, null)
            ?.trim()
            ?.takeIf(String::isNotBlank)
            ?: return null
        return CompanionProfile(
            id = CompanionProfile.MAIN_COMPANION_ID,
            name = name,
            avatarPath = legacyPreferences.getString(LEGACY_KEY_AVATAR_PATH, null),
        )
    }

    private companion object {
        const val LEGACY_PROFILE_PREFERENCES = "xinyu_companion_profile"
        const val LEGACY_KEY_NAME = "companion_name"
        const val LEGACY_KEY_AVATAR_PATH = "companion_avatar_path"
        const val IMPORT_PREFERENCES = "workspace_import"
        const val KEY_LEGACY_IMPORTED = "legacy_companion_imported_v7"
    }
}

internal fun CompanionEntity.toDomain(): CompanionProfile = CompanionProfile(
    id = id,
    name = name,
    avatarPath = avatarPath,
    backgroundPath = backgroundPath,
    persona = persona,
    speakingStyle = speakingStyle,
    boundaries = boundaries
        .lineSequence()
        .map(String::trim)
        .filter(String::isNotBlank)
        .toList(),
)

internal fun CompanionProfile.toEntity(
    createdAt: Long,
    updatedAt: Long = createdAt,
): CompanionEntity = CompanionEntity(
    id = id,
    name = displayName,
    avatarPath = avatarPath?.trim()?.takeIf(String::isNotBlank),
    backgroundPath = backgroundPath?.trim()?.takeIf(String::isNotBlank),
    persona = persona,
    speakingStyle = speakingStyle,
    boundaries = boundaries.joinToString("\n"),
    createdAt = createdAt,
    updatedAt = updatedAt,
)

private fun CompanionProfile.normalized(): CompanionProfile = copy(
    name = displayName,
    avatarPath = avatarPath?.trim()?.takeIf(String::isNotBlank),
    backgroundPath = backgroundPath?.trim()?.takeIf(String::isNotBlank),
    persona = persona.trim(),
    speakingStyle = speakingStyle.trim(),
    boundaries = boundaries
        .map(String::trim)
        .filter(String::isNotBlank)
        .distinct(),
)

private fun String.normalizedCompanionName(): String =
    trim().take(CompanionProfile.MAX_NAME_LENGTH).ifBlank { "新的角色" }
