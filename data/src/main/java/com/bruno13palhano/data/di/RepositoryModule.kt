package com.bruno13palhano.data.di

import com.bruno13palhano.data.repository.MaterialRepository
import com.bruno13palhano.data.repository.MaterialRepositoryImpl
import com.bruno13palhano.data.repository.ProjectRepository
import com.bruno13palhano.data.repository.ProjectRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProjectRepository(repository: ProjectRepositoryImpl): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindMaterialRepository(repository: MaterialRepositoryImpl): MaterialRepository
}
