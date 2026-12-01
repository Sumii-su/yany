package com.xinyu.companion.data.settings

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.xinyu.companion.data.local.AppDatabase
import com.xinyu.companion.domain.CompanionProfile
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomCompanionDirectoryTest {
    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var directory: RoomCompanionDirectory

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        directory = RoomCompanionDirectory({ database }, context)
    }

    @After
    fun tearDown() {
        database.close()
        context.getSharedPreferences("xinyu_companion_profile", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        context.getSharedPreferences("workspace_import", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun `creates multiple companions and preserves their independent appearance`() = runTest {
        val default = directory.ensureDefault()
        val other = directory.create("清屿")
        val updated = directory.save(
            other.copy(
                backgroundPath = "/data/user/0/app/files/backgrounds/blue.jpg",
                persona = "冷静、直接、有边界",
            ),
        )

        assertThat(default.id).isEqualTo(CompanionProfile.MAIN_COMPANION_ID)
        assertThat(directory.companions.first()).hasSize(2)
        assertThat(updated.backgroundPath).endsWith("blue.jpg")
        assertThat(directory.load(default.id)!!.backgroundPath).isNull()
        assertThat(directory.load(other.id)!!.persona).isEqualTo("冷静、直接、有边界")
    }

    @Test
    fun `imports legacy nickname and avatar only once`() = runTest {
        val avatar = "/data/user/0/app/files/avatars/legacy.jpg"
        context.getSharedPreferences("xinyu_companion_profile", Context.MODE_PRIVATE)
            .edit()
            .putString("companion_name", "旧昵称")
            .putString("companion_avatar_path", avatar)
            .commit()

        val imported = directory.ensureDefault()
        assertThat(imported.displayName).isEqualTo("旧昵称")
        assertThat(imported.avatarPath).isEqualTo(avatar)

        directory.save(imported.copy(name = "后来改名"))
        val afterSecondOpen = RoomCompanionDirectory({ database }, context).ensureDefault()

        assertThat(afterSecondOpen.displayName).isEqualTo("后来改名")
        assertThat(afterSecondOpen.avatarPath).isEqualTo(avatar)
    }

    @Test
    fun `deleting a secondary companion leaves the default intact`() = runTest {
        val default = directory.ensureDefault()
        val other = directory.create("临时角色-${UUID.randomUUID()}")

        directory.delete(other.id)

        assertThat(directory.load(other.id)).isNull()
        assertThat(directory.load(default.id)).isNotNull()
    }
}
