package com.example.cervezas.ui.main

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.data.repository.ItemRepository
import com.example.data.source.RemoteDataSource
import com.example.domain.model.Item
import com.example.testshared.mockedBeerList
import com.example.usecases.GetItemsUseCase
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
 * Pruebas unitarias para el [MainViewModel].
 * Evalúa el cambio de estados de la UI (Cargando, Contenido y Navegación)
 * ante las acciones de búsqueda y selección del usuario.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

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
    fun `search updates uiModel with Content state when items exist`() = runTest {
        val fakeDataSource = object : RemoteDataSource {
            override suspend fun getItems(page: Int, query: String?): List<Item> = mockedBeerList
            override suspend fun findItemById(id: Int): Item? = null
        }
        val repository = ItemRepository(fakeDataSource)
        val getItemsUseCase = GetItemsUseCase(repository)
        val viewModel = MainViewModel(getItemsUseCase)

        viewModel.search("punk")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiModel.value
        assertTrue(state is MainViewModel.UiModel.Content)
        assertEquals(mockedBeerList, (state as MainViewModel.UiModel.Content).items)
    }

    @Test
    fun `onItemClicked emits Navigation state with selected beer`() {
        val fakeDataSource = object : RemoteDataSource {
            override suspend fun getItems(page: Int, query: String?): List<Item> = emptyList()
            override suspend fun findItemById(id: Int): Item? = null
        }
        val repository = ItemRepository(fakeDataSource)
        val getItemsUseCase = GetItemsUseCase(repository)
        val viewModel = MainViewModel(getItemsUseCase)

        val beer = mockedBeerList[0]
        viewModel.onItemClicked(beer)

        val state = viewModel.uiModel.value
        assertTrue(state is MainViewModel.UiModel.Navigation)
        assertEquals(beer, (state as MainViewModel.UiModel.Navigation).item)
    }

    @Test
    fun `search updates uiModel with Error state on exception`() = runTest {
        val fakeDataSource = object : RemoteDataSource {
            override suspend fun getItems(page: Int, query: String?): List<Item> {
                throw RuntimeException("Network error")
            }
            override suspend fun findItemById(id: Int): Item? = null
        }
        val repository = ItemRepository(fakeDataSource)
        val getItemsUseCase = GetItemsUseCase(repository)
        val viewModel = MainViewModel(getItemsUseCase)

        viewModel.search("punk")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiModel.value
        assertTrue(state is MainViewModel.UiModel.Error)
    }
}
