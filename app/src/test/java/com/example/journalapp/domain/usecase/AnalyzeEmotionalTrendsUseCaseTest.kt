package com.example.journalapp.domain.usecase

import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.domain.repository.JournalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class AnalyzeEmotionalTrendsUseCaseTest {

    @Mock
    private lateinit var repository: JournalRepository

    private lateinit var useCase: AnalyzeEmotionalTrendsUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        useCase = AnalyzeEmotionalTrendsUseCase(repository)
    }

    @Test
    fun `when entries have high burnout risk, burnoutAlert should be true`() = runTest {
        // Given
        val entries = listOf(
            createEntry(burnoutRisk = 8),
            createEntry(burnoutRisk = 7),
            createEntry(burnoutRisk = 9)
        )
        `when`(repository.getAllEntries()).thenReturn(flowOf(entries))

        // When
        val result = useCase().first()

        // Then
        assertTrue(result.burnoutAlert)
        assertEquals(8.0, result.averageBurnoutRisk, 0.1)
    }

    @Test
    fun `when entries have low burnout risk, burnoutAlert should be false`() = runTest {
        // Given
        val entries = listOf(
            createEntry(burnoutRisk = 2),
            createEntry(burnoutRisk = 3),
            createEntry(burnoutRisk = 1)
        )
        `when`(repository.getAllEntries()).thenReturn(flowOf(entries))

        // When
        val result = useCase().first()

        // Then
        assertFalse(result.burnoutAlert)
        assertEquals(2.0, result.averageBurnoutRisk, 0.1)
    }

    @Test
    fun `when entries list is empty, should return default trends`() = runTest {
        // Given
        `when`(repository.getAllEntries()).thenReturn(flowOf(emptyList()))

        // When
        val result = useCase().first()

        // Then
        assertFalse(result.burnoutAlert)
        assertEquals(0.0, result.averageBurnoutRisk, 0.1)
        assertEquals(5.0, result.averageStressLevel, 0.1)
    }

    private fun createEntry(burnoutRisk: Int) = JournalEntry(
        id = 0,
        title = "Test",
        content = "Test content",
        mood = "Neutral",
        moodIntensity = 5,
        stressLevel = 5,
        burnoutRisk = burnoutRisk,
        emotionTags = ""
    )
}
