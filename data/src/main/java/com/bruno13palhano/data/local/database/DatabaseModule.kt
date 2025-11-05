package com.bruno13palhano.data.local.database

import android.content.Context
import androidx.room.Room
import com.bruno13palhano.data.local.dao.MaterialDao
import com.bruno13palhano.data.local.dao.ProjectDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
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
}