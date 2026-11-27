package com.maxrave.tunova.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizHubState(
    val query: String = "",
    val searching: Boolean = false,
    val results: List<ArtistsResult> = emptyList(),
    /** Four artist thumbnails for the purple collage at the top of the hub. */
    val collage: List<ArtistsResult> = emptyList(),
)

class QuizViewModel(
    private val searchRepository: SearchRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizHubState())
    val state: StateFlow<QuizHubState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        @OptIn(FlowPreview::class)
        viewModelScope.launch {
            queryFlow.debounce(300).collectLatest { q ->
                if (q.isBlank()) {
                    _state.update { it.copy(searching = false, results = emptyList()) }
                    return@collectLatest
                }
                _state.update { it.copy(searching = true) }
                searchRepository.getSearchDataArtist(q).collect { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            _state.update {
                                it.copy(
                                    searching = false,
                                    results =
                                        resource.data
                                            ?.filter { r -> r.browseId.isNotEmpty() }
                                            .orEmpty(),
                                )
                            }
                        }

                        else -> {
                            _state.update { it.copy(searching = false) }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            // The collage: a handful of well-known artists so the hub looks alive before you search.
            searchRepository.getSearchDataArtist("top music artists").collect { resource ->
                if (resource is Resource.Success) {
                    _state.update {
                        it.copy(
                            collage =
                                resource.data
                                    ?.filter { r -> r.browseId.isNotEmpty() && !r.thumbnails.isNullOrEmpty() }
                                    ?.take(4)
                                    .orEmpty(),
                        )
                    }
                }
            }
        }
    }

    fun setQuery(q: String) {
        _state.update { it.copy(query = q) }
        queryFlow.value = q
    }
}
