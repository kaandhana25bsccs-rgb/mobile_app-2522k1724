package com.griefguide.app.ui.screens

import com.griefguide.app.data.model.SupportResourceType
import com.griefguide.app.data.repository.LocalSupportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class SupportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: SupportViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = SupportViewModel(LocalSupportRepository())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `filtering by city and type narrows results and clearFilters restores all`() = runTest {
        viewModel.updateCityQuery("Seattle")
        viewModel.selectType(SupportResourceType.COUNSELLOR)
        advanceUntilIdle()

        val filtered = viewModel.uiState.first { it.resources.size == 1 }
        assertEquals("Seattle", filtered.resources.first().city)

        viewModel.clearFilters()
        advanceUntilIdle()

        val restored = viewModel.uiState.first { it.resources.size == 4 }
        assertTrue(restored.nameQuery.isEmpty())
        assertTrue(restored.cityQuery.isEmpty())
    }
}
