package com.example.cervezas.ui.detail

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.example.data.repository.ItemRepository
import com.example.data.source.RemoteDataSource
import com.example.domain.model.Item
import com.example.testshared.mockedItem
import com.example.usecases.FindItemByIdUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas unitarias para el [DetailViewModel].
 * Evalúa la recuperación de datos de una cerveza mediante su ID y la emisión del estado a la UI.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `findItem loads beer detail from savedStateHandle id`() = runTest {
        val fakeDataSource = object : RemoteDataSource {
            override suspend fun getItems(query: String?): List<Item> = emptyList()
            override suspend fun findItemById(id: Int): Item? = if (id == 1) mockedItem else null
        }
        val repository = ItemRepository(fakeDataSource)
        val findItemByIdUseCase = FindItemByIdUseCase(repository)

        val savedStateHandle = SavedStateHandle(mapOf(DetailViewModel.ITEM_ID to 1))
        val viewModel = DetailViewModel(savedStateHandle, findItemByIdUseCase)

        viewModel.findItem()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiModel.value
        assertTrue(state is DetailViewModel.UiModel.Content)
        assertEquals(mockedItem, (state as DetailViewModel.UiModel.Content).beer)
    }
}
