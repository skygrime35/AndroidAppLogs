package com.androidapplogs.domain

import com.androidapplogs.domain.model.AppInfo
import com.androidapplogs.domain.model.LogEntry
import com.androidapplogs.domain.repository.LogRepository
import com.androidapplogs.domain.usecase.GetAppsUseCase
import com.androidapplogs.domain.usecase.GetLogsForAppUseCase
import com.androidapplogs.domain.usecase.PurgeOldLogsUseCase
import com.androidapplogs.domain.usecase.SettingsUseCase
import io.mockk.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DomainUseCasesTest {

    private val repository: LogRepository = mockk(relaxed = true)

    private lateinit var getAppsUseCase: GetAppsUseCase
    private lateinit var getLogsForAppUseCase: GetLogsForAppUseCase
    private lateinit var purgeOldLogsUseCase: PurgeOldLogsUseCase
    private lateinit var settingsUseCase: SettingsUseCase

    @Before
    fun setUp() {
        getAppsUseCase = GetAppsUseCase(repository)
        getLogsForAppUseCase = GetLogsForAppUseCase(repository)
        purgeOldLogsUseCase = PurgeOldLogsUseCase(repository)
        settingsUseCase = SettingsUseCase(repository)
    }

    @Test
    fun testGetAppsUseCase() {
        val expectedApps = listOf(
            AppInfo("com.test.app1", "Test App 1", 10),
            AppInfo("com.test.app2", "Test App 2", 20)
        )
        every { repository.getApps("test") } returns expectedApps

        val result = getAppsUseCase("test")

        assertEquals(2, result.size)
        assertEquals("Test App 1", result[0].appName)
        verify { repository.getApps("test") }
    }

    @Test
    fun testGetLogsForAppUseCase() {
        val expectedLogs = listOf(
            LogEntry(1, "com.test.app1", "Test App 1", 1000L, "I", "Tag", "Message 1"),
            LogEntry(2, "com.test.app1", "Test App 1", 2000L, "D", "Tag", "Message 2")
        )
        every { repository.getLogsForApp("com.test.app1", 50) } returns expectedLogs

        val result = getLogsForAppUseCase("com.test.app1", 50)

        assertEquals(2, result.size)
        assertEquals("Message 1", result[0].message)
        verify { repository.getLogsForApp("com.test.app1", 50) }
    }

    @Test
    fun testPurgeOldLogsUseCase() {
        every { repository.getRetentionDays() } returns 30
        
        val now = System.currentTimeMillis()
        val expectedCutoff = now - (30L * 24L * 60L * 60L * 1000L)

        val slot = slot<Long>()
        every { repository.purgeLogsOlderThan(capture(slot)) } just Runs

        purgeOldLogsUseCase()

        val difference = expectedCutoff - slot.captured
        assertTrue(Math.abs(difference) < 5000L) // 5 second tolerance for execution time
        verify { repository.purgeLogsOlderThan(any()) }
    }

    @Test
    fun testSettingsUseCase() {
        every { repository.getRetentionDays() } returns 15
        every { repository.isMockModeEnabled() } returns false

        assertEquals(15, settingsUseCase.getRetentionDays())
        assertEquals(false, settingsUseCase.isMockModeEnabled())

        settingsUseCase.saveRetentionDays(7)
        settingsUseCase.setMockModeEnabled(true)
        settingsUseCase.clearAllLogs()

        verify { repository.saveRetentionDays(7) }
        verify { repository.setMockModeEnabled(true) }
        verify { repository.clearAllLogs() }
    }
}
