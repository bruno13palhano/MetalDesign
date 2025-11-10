package com.bruno13palhano.data.di

import com.bruno13palhano.data.repository.ProjectRepository
import com.bruno13palhano.data.usecase.CalculateCostUseCase
import com.bruno13palhano.data.usecase.ExportProjectUseCase
import com.bruno13palhano.data.usecase.GetProjectsUseCase
import com.bruno13palhano.data.usecase.SaveProjectUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object UseCaseModule {

    @Provides
    fun provideCalculateCostUseCase(repository: ProjectRepository) =
        CalculateCostUseCase(repository = repository)

    @Provides
    fun provideSaveProjectUseCase(repository: ProjectRepository) =
        SaveProjectUseCase(repository = repository)

    @Provides
    fun provideExportProjectUseCase(repository: ProjectRepository) =
        ExportProjectUseCase(repository = repository)

    @Provides
    fun provideGetProjectsUseCase(repository: ProjectRepository) =
        GetProjectsUseCase(repository = repository)
}