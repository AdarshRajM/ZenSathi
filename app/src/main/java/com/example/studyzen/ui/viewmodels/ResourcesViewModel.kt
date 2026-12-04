package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.studyzen.data.model.WellnessResource
import com.example.studyzen.data.model.defaultWellnessResources
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ResourcesUiState(
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val allResources: List<WellnessResource> = defaultWellnessResources,
    val filteredResources: List<WellnessResource> = defaultWellnessResources,
    val bookmarkedIds: Set<String> = setOf("res_1", "res_2"),
    val recentlyViewed: List<WellnessResource> = listOf(defaultWellnessResources[0]),
    val selectedResourceForReading: WellnessResource? = null
)

class ResourcesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ResourcesUiState())
    val uiState: StateFlow<ResourcesUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            val filtered = filterList(state.allResources, state.selectedCategory, query, state.bookmarkedIds)
            state.copy(searchQuery = query, filteredResources = filtered)
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { state ->
            val filtered = filterList(state.allResources, category, state.searchQuery, state.bookmarkedIds)
            state.copy(selectedCategory = category, filteredResources = filtered)
        }
    }

    fun toggleBookmark(resourceId: String) {
        _uiState.update { state ->
            val newBookmarks = if (state.bookmarkedIds.contains(resourceId)) {
                state.bookmarkedIds - resourceId
            } else {
                state.bookmarkedIds + resourceId
            }
            val filtered = filterList(state.allResources, state.selectedCategory, state.searchQuery, newBookmarks)
            state.copy(bookmarkedIds = newBookmarks, filteredResources = filtered)
        }
    }

    fun openResourceForReading(resource: WellnessResource) {
        _uiState.update { state ->
            val updatedRecent = (listOf(resource) + state.recentlyViewed.filter { it.id != resource.id }).take(4)
            state.copy(selectedResourceForReading = resource, recentlyViewed = updatedRecent)
        }
    }

    fun closeResourceReader() {
        _uiState.update { it.copy(selectedResourceForReading = null) }
    }

    private fun filterList(
        all: List<WellnessResource>,
        category: String,
        query: String,
        bookmarks: Set<String>
    ): List<WellnessResource> {
        return all.map { res ->
            res.copy(isBookmarked = bookmarks.contains(res.id))
        }.filter { res ->
            val matchesCategory = category == "All" || res.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    res.title.contains(query, ignoreCase = true) ||
                    res.description.contains(query, ignoreCase = true) ||
                    res.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }
}
