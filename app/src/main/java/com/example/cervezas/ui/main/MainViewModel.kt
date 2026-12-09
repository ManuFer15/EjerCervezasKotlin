package com.example.cervezas.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Item
import com.example.usecases.GetItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla principal de listado y búsqueda de cervezas.
 * Gestiona la paginación, búsqueda por nombre y estados de UI (Loading, Content, Error, Navigation).
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val getItemsUseCase: GetItemsUseCase
) : ViewModel() {

    /**
     * Estados posibles de la interfaz de usuario en la pantalla principal.
     */
    sealed class UiModel {
        data object Loading : UiModel()
        data class Content(val items: List<Item>, val isLastPage: Boolean) : UiModel()
        data class Error(val message: String) : UiModel()
        data class Navigation(val item: Item) : UiModel()
    }

    private val _uiModel = MutableLiveData<UiModel>()
    val uiModel: LiveData<UiModel>
        get() {
            if (_uiModel.value == null) refresh()
            return _uiModel
        }

    private var searchJob: Job? = null
    private val currentItems = mutableListOf<Item>()
    private var currentPage = 1
    private var currentQuery: String? = null
    private var isLastPage = false
    private var isLoadingPage = false

    /** Carga inicial del catálogo. */
    fun refresh() {
        search(null)
    }

    /**
     * Ejecuta la búsqueda de cervezas reiniciando la paginación a la página 1.
     *
     * @param query Término escrito por el usuario en el buscador.
     */
    fun search(query: String?) {
        searchJob?.cancel()
        currentQuery = query
        currentPage = 1
        isLastPage = false
        currentItems.clear()

        searchJob = viewModelScope.launch {
            _uiModel.value = UiModel.Loading
            isLoadingPage = true
            try {
                val items = getItemsUseCase.invoke(page = currentPage, query = currentQuery)
                if (items.size < PAGE_SIZE) {
                    isLastPage = true
                }
                currentItems.addAll(items)
                _uiModel.value = UiModel.Content(currentItems.toList(), isLastPage = isLastPage)
            } catch (e: Exception) {
                _uiModel.value = UiModel.Error("Error al conectar con el servidor: ${e.localizedMessage ?: "Comprueba tu conexión"}")
            } finally {
                isLoadingPage = false
            }
        }
    }

    /**
     * Carga la siguiente página del catálogo al hacer scroll si aún quedan elementos disponibles.
     */
    fun loadNextPage() {
        if (isLoadingPage || isLastPage) return

        viewModelScope.launch {
            isLoadingPage = true
            currentPage++
            try {
                val newItems = getItemsUseCase.invoke(page = currentPage, query = currentQuery)
                if (newItems.size < PAGE_SIZE) {
                    isLastPage = true
                }
                currentItems.addAll(newItems)
                _uiModel.value = UiModel.Content(currentItems.toList(), isLastPage = isLastPage)
            } catch (_: Exception) {
                isLastPage = true
            } finally {
                isLoadingPage = false
            }
        }
    }

    /**
     * Notifica la selección de una cerveza para navegar a su detalle.
     */
    fun onItemClicked(item: Item) {
        _uiModel.value = UiModel.Navigation(item)
    }

    companion object {
        private const val PAGE_SIZE = 30
    }
}
