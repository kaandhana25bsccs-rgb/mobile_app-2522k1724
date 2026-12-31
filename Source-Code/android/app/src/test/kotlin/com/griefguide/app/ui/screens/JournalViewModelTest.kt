package com.griefguide.app.ui.screens

import com.griefguide.app.data.local.JournalEntryEntity
import com.griefguide.app.data.local.JournalEntryType
import com.griefguide.app.data.repository.JournalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeJournalRepository
    private lateinit var viewModel: JournalViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeJournalRepository()
        viewModel = JournalViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveEntry rejects empty title and content`() = runTest {
        viewModel.saveEntry(null, "   ", "   ", JournalEntryType.MEMORY)
        advanceUntilIdle()
        assertTrue(repository.entries.value.isEmpty())
    }

    @Test
    fun `saveEntry stores memory and unsent letter`() = runTest {
        viewModel.saveEntry(null, "Walk in the park", "Sunny afternoon", JournalEntryType.MEMORY)
        viewModel.saveEntry(null, "", "Thinking of you today", JournalEntryType.UNSENT_LETTER)
        advanceUntilIdle()

        val all = repository.observeAllEntries().first()
        assertEquals(2, all.size)
        assertEquals(1, all.count { it.entryType == JournalEntryType.MEMORY })
        assertEquals(1, all.count { it.entryType == JournalEntryType.UNSENT_LETTER })
    }

    @Test
    fun `saveEntry updates existing memory and deleteEntry removes it`() = runTest {
        viewModel.saveEntry(null, "Original", "First draft", JournalEntryType.MEMORY)
        advanceUntilIdle()

        val saved = repository.entries.value.first()
        viewModel.saveEntry(saved, "Updated", "Revised memory", JournalEntryType.MEMORY)
        advanceUntilIdle()

        assertEquals("Updated", repository.entries.value.first().title)

        viewModel.deleteEntry(repository.entries.value.first())
        advanceUntilIdle()
        assertTrue(repository.entries.value.isEmpty())
    }

    private class FakeJournalRepository : JournalRepository {
        val entries = MutableStateFlow<List<JournalEntryEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAllEntries(): Flow<List<JournalEntryEntity>> = entries

        override fun observeEntriesByType(type: JournalEntryType): Flow<List<JournalEntryEntity>> =
            entries.map { list -> list.filter { it.entryType == type } }

        override suspend fun getEntryById(id: Long): JournalEntryEntity? =
            entries.value.firstOrNull { it.id == id }

        override suspend fun saveEntry(entry: JournalEntryEntity): Long {
            val current = entries.value.toMutableList()
            return if (entry.id == 0L) {
                val created = entry.copy(id = nextId++)
                current.add(created)
                entries.value = current
                created.id
            } else {
                val index = current.indexOfFirst { it.id == entry.id }
                if (index >= 0) current[index] = entry
                entries.value = current
                entry.id
            }
        }

        override suspend fun deleteEntry(entry: JournalEntryEntity) {
            entries.value = entries.value.filterNot { it.id == entry.id }
        }

        override suspend fun deleteAllEntries() {
            entries.value = emptyList()
        }
    }
}
