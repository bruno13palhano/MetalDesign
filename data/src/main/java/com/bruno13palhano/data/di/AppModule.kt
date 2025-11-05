package com.bruno13palhano.data.di

import android.content.Context
import androidx.room.Room
import com.bruno13palhano.data.local.dao.MaterialDao
import com.bruno13palhano.data.local.dao.ProjectDao
import com.bruno13palhano.data.local.database.AppDatabase
import com.bruno13palhano.data.repository.MaterialRepositoryImpl
import com.bruno13palhano.data.repository.ProjectRepositoryImpl
import com.bruno13palhano.domain.repository.MaterialRepository
import com.bruno13palhano.domain.repository.ProjectRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context = context,
        klass = AppDatabase::class.java,
        name = "metal_design_db",
    )
        .fallbackToDestructiveMigration(false)
        .build()

    @Provides
    fun provideProjectDao(db: AppDatabase): ProjectDao = db.projectDao()

    @Provides
    fun provideMaterialDao(db: AppDatabase): MaterialDao = db.materialDao()

    @Provides
    @Singleton
    fun provideProjectRepository(dao: ProjectDao): ProjectRepository = ProjectRepositoryImpl(dao = dao)

    @Provides
    @Singleton
    fun provideMaterialRepository(dao: MaterialDao): MaterialRepository = MaterialRepositoryImpl(dao = dao)
}