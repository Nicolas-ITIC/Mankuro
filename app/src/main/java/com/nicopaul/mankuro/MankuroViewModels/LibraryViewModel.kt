package com.nicopaul.mankuro.MankuroViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nicopaul.mankuro.models.SampleData
import com.nicopaul.mankuro.models.Work

class LibraryViewModel : ViewModel() {

    private val _works = MutableLiveData<List<Work>>()
    val works: LiveData<List<Work>> = _works

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    init {
        loadWorks()
    }

    private fun loadWorks() {
        if (_works.value.isNullOrEmpty()) {
            _works.value = SampleData.libraryWorks()
        }
    }

    fun addWork(work: Work) {
        val currentList = _works.value?.toMutableList() ?: mutableListOf()
        currentList.add(0, work)
        _works.value = currentList
        _messageEvent.value = "Obra añadida: ${work.title}"
    }

    fun updateWork(updatedWork: Work) {
        val currentList = _works.value?.toMutableList() ?: return
        val index = currentList.indexOfFirst { it.id == updatedWork.id }
        if (index != -1) {
            currentList[index] = updatedWork
            _works.value = currentList
            _messageEvent.value = "Obra actualizada: ${updatedWork.title}"
        }
    }

    fun deleteWork(work: Work) {
        val currentList = _works.value?.toMutableList() ?: return
        val index = currentList.indexOfFirst { it.id == work.id }
        if (index != -1) {
            currentList.removeAt(index)
            _works.value = currentList
            _messageEvent.value = "Obra eliminada: ${work.title}"
        }
    }

    fun clearMessageEvent() {
        _messageEvent.value = null
    }
}
