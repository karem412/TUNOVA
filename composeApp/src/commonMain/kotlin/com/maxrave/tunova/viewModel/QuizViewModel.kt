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
    /** Top row of 10 drifting artist circles (2000-2026 legends). */
    val row1: List<ArtistsResult> = emptyList(),
    /** Second row of 10, shown below the first. */
    val row2: List<ArtistsResult> = emptyList(),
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
        // Two rows of 10 drifting circles: top singers of 2000-2026.
        // Each name is resolved individually so the rows are always full and curated.
        viewModelScope.launch {
            val names = listOf(
                "Beyoncé", "Rihanna", "Taylor Swift", "Adele", "Bruno Mars",
                "Ed Sheeran", "Lady Gaga", "Drake", "Ariana Grande", "The Weeknd",
                "Billie Eilish", "Justin Bieber", "Eminem", "Katy Perry", "Shakira",
                "Usher", "Dua Lipa", "Post Malone", "Bad Bunny", "Kendrick Lamar",
            )
            val resolved = mutableListOf<com.maxrave.domain.data.model.searchResult.artists.ArtistsResult>()
            names.forEach { name ->
                launch {
                    searchRepository.getSearchDataArtist(name).collect { resource ->
                        if (resource is Resource.Success) {
                            val artist = resource.data?.firstOrNull { it.browseId.isNotEmpty() && !it.thumbnails.isNullOrEmpty() }
                            if (artist != null) {
                                synchronized(resolved) {
                                    if (resolved.none { it.browseId == artist.browseId }) resolved.add(artist)
                                }
                                val snapshot = synchronized(resolved) { resolved.toList() }
                                _state.update { it.copy(row1 = snapshot.take(10), row2 = snapshot.drop(10).take(10)) }
                            }
                        }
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
