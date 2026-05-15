package com.example.kavyakanaja.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.kavyakanaja.data.PoemProvider
import com.example.kavyakanaja.model.Poem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PoemViewModel(application: Application) : AndroidViewModel(application) {
    private val _poems = MutableStateFlow<List<Poem>>(emptyList())
    val poems: StateFlow<List<Poem>> = _poems

    private val _selectedPoem = MutableStateFlow<Poem?>(null)
    val selectedPoem: StateFlow<Poem?> = _selectedPoem

    private val _bookmarkedIds = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarkedIds: StateFlow<Set<Int>> = _bookmarkedIds

    private val _recentlyViewed = MutableStateFlow<List<Poem>>(emptyList())
    val recentlyViewed: StateFlow<List<Poem>> = _recentlyViewed

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    init {
        _poems.value = PoemProvider.loadPoems(application)
    }

    fun selectPoem(poem: Poem) {
        _selectedPoem.value = poem
        addToRecentlyViewed(poem)
    }

    private fun addToRecentlyViewed(poem: Poem) {
        val current = _recentlyViewed.value.toMutableList()
        current.removeAll { it.id == poem.id }
        current.add(0, poem)
        if (current.size > 5) {
            _recentlyViewed.value = current.take(5)
        } else {
            _recentlyViewed.value = current
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSelection() {
        _selectedPoem.value = null
    }

    fun toggleBookmark(poemId: Int) {
        val current = _bookmarkedIds.value
        if (current.contains(poemId)) {
            _bookmarkedIds.value = current - poemId
        } else {
            _bookmarkedIds.value = current + poemId
        }
    }
}
