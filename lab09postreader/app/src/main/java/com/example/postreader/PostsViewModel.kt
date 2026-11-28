package com.example.postreader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PostsUiState {
    data object Loading : PostsUiState
    data class Content(val posts: List<Post>) : PostsUiState
    data class Error(val failure: PostsResult.Failure) : PostsUiState
}

class PostsViewModel(private val repository: PostsRepository) : ViewModel() {
    private val _ui = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val ui: StateFlow<PostsUiState> = _ui.asStateFlow()
    private var request: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (request?.isActive == true) return
        _ui.value = PostsUiState.Loading
        request = viewModelScope.launch {
            _ui.value = when (val result = repository.load()) {
                is PostsResult.Success -> PostsUiState.Content(result.posts)
                is PostsResult.Failure -> PostsUiState.Error(result)
            }
        }
    }
}

class PostsFactory(private val repository: PostsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == PostsViewModel::class.java)
        return PostsViewModel(repository) as T
    }
}
