package com.auricvex.template.feature.posts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.auricvex.template.core.data.repository.PostRepository
import com.auricvex.template.core.model.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data class PostDetail(
    val postId: Int,
)

@HiltViewModel
class PostDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val repository: PostRepository,
    ) : ViewModel() {
        private val detail: PostDetail = savedStateHandle.toRoute()
        val post: StateFlow<Post?> =
            repository
                .observePost(detail.postId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(WHILE_SUBSCRIBED_TIMEOUT_MS), null)

        init {
            viewModelScope.launch { runCatching { repository.syncPost(detail.postId) } }
        }
    }
