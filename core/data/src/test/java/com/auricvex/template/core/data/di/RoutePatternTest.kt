package com.auricvex.template.core.data.di

import org.junit.Assert.assertEquals
import org.junit.Test

class RoutePatternTest {
    @Test
    fun numericSegments_collapseToId() {
        assertEquals("/posts/{id}", routePattern(listOf("posts", "42")))
        assertEquals("/users/{id}/posts/{id}", routePattern(listOf("users", "7", "posts", "42")))
    }

    @Test
    fun plainPath_unchanged() {
        assertEquals("/posts", routePattern(listOf("posts")))
    }

    @Test
    fun rootPath_isSlash() {
        assertEquals("/", routePattern(listOf("")))
        assertEquals("/", routePattern(emptyList()))
    }
}
