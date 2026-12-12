package com.auricvex.template.core.data.di

import android.content.Context
import androidx.room.Room
import com.auricvex.template.core.data.api.PostApi
import com.auricvex.template.core.data.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import tech.auricvex.spectro.SpectroOkHttpInterceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideSpectroInterceptor(): SpectroOkHttpInterceptor =
        SpectroOkHttpInterceptor(routeProvider = { request -> routePattern(request.url.pathSegments) })

    @Provides
    @Singleton
    fun provideOkHttpClient(spectroInterceptor: SpectroOkHttpInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        return OkHttpClient
            .Builder()
            .addInterceptor(spectroInterceptor)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit
            .Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun providePostApi(retrofit: Retrofit): PostApi = retrofit.create(PostApi::class.java)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, "template.db").build()

    @Provides
    fun providePostDao(db: AppDatabase) = db.postDao()
}

/**
 * Route pattern for span names: numeric path segments (IDs) collapse
 * to `{id}`, so span names stay low-cardinality and carry no concrete
 * IDs — `posts/42` becomes `/posts/{id}`. Replace with your real
 * route patterns when paths carry non-numeric IDs.
 */
internal fun routePattern(pathSegments: List<String>): String =
    pathSegments
        .filter { it.isNotEmpty() }
        .joinToString(separator = "/", prefix = "/") { segment ->
            if (segment.all { it.isDigit() }) "{id}" else segment
        }
