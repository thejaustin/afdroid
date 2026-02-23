package dev.afdroid.ui.screens.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.afdroid.domain.model.App
import dev.afdroid.domain.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val query: String = "",
    val selectedCategory: String? = null,
    val categories: List<String> = emptyList()
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val appRepository: AppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            appRepository.observeCategories().collect { cats ->
                _uiState.update { state -> state.copy(categories = cats) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val apps: Flow<PagingData<App>> = _uiState
        .debounce(300L)
        .distinctUntilChanged { old, new ->
            old.query == new.query && old.selectedCategory == new.selectedCategory
        }
        .flatMapLatest { state ->
            if (state.query.length >= 2) {
                appRepository.pagingSearch(state.query)
            } else {
                appRepository.pagingApps(category = state.selectedCategory)
            }
        }
        .cachedIn(viewModelScope)

    fun onQueryChange(q: String) = _uiState.update { it.copy(query = q) }
    fun onCategorySelect(cat: String?) = _uiState.update { it.copy(selectedCategory = cat, query = "") }
}
