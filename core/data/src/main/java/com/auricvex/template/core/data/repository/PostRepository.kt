package com.auricvex.template.core.data.repository

import com.auricvex.template.core.data.api.PostApi
import com.auricvex.template.core.data.db.PostDao
import com.auricvex.template.core.data.db.toEntity
import com.auricvex.template.core.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostRepository
    @Inject
    constructor(
        private val api: PostApi,
        private val dao: PostDao,
    ) {
        fun observePosts(): Flow<List<Post>> = dao.observePosts().map { entities -> entities.map { it.toModel() } }

        fun observePost(id: Int): Flow<Post?> = dao.observePost(id).map { it?.toModel() }

        suspend fun syncPosts() {
            val posts = api.getPosts()
            dao.insertAll(posts.map { it.toEntity() })
        }

        suspend fun syncPost(id: Int): Post {
            val post = api.getPost(id)
            dao.insertAll(listOf(post.toEntity()))
            return post
        }
    }
