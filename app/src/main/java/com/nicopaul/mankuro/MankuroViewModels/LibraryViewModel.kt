package com.nicopaul.mankuro.MankuroViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nicopaul.mankuro.models.SampleData
import com.nicopaul.mankuro.models.Work

class LibraryViewModel : ViewModel() {

    // Lista original sin filtrar
    private val originalWorks = mutableListOf<Work>()

    // Lista que observará la UI (filtrada)
    private val _works = MutableLiveData<List<Work>>()
    val works: LiveData<List<Work>> = _works

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    // Criterios de filtro
    private var currentSearchQuery: String = ""
    private var currentTypeFilter: String = "Todos"

    init {
        loadWorks()
    }

    private fun loadWorks() {
        if (originalWorks.isEmpty()) {
            originalWorks.addAll(SampleData.libraryWorks())
            applyFilters()
        }
    }

    /**
     * Aplica los filtros actuales (texto y categoría) a la lista original.
     * Esta separación en el ViewModel permite cambiar la lista mostrada 
     * sin alterar o perder los datos reales.
     */
    fun setFilters(query: String, type: String) {
        currentSearchQuery = query
        currentTypeFilter = type
        applyFilters()
    }

    private fun applyFilters() {
        val filteredList = originalWorks.filter { work ->
            val matchesQuery = if (currentSearchQuery.isBlank()) true else {
                work.title.contains(currentSearchQuery, ignoreCase = true)
            }
            val matchesType = if (currentTypeFilter == "Todos") true else {
                work.type.equals(currentTypeFilter, ignoreCase = true)
            }
            matchesQuery && matchesType
        }
        _works.value = filteredList
    }

    fun addWork(work: Work) {
        originalWorks.add(0, work)
        applyFilters()
        _messageEvent.value = "Obra añadida: ${work.title}"
    }

    fun updateWork(updatedWork: Work) {
        val index = originalWorks.indexOfFirst { it.id == updatedWork.id }
        if (index != -1) {
            originalWorks[index] = updatedWork
            applyFilters()
            _messageEvent.value = "Obra actualizada: ${updatedWork.title}"
        }
    }

    fun deleteWork(work: Work) {
        val index = originalWorks.indexOfFirst { it.id == work.id }
        if (index != -1) {
            originalWorks.removeAt(index)
            applyFilters()
            _messageEvent.value = "Obra eliminada: ${work.title}"
        }
    }

    fun clearMessageEvent() {
        _messageEvent.value = null
    }
}
