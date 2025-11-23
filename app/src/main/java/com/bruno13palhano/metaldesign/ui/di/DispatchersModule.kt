package com.bruno13palhano.metaldesign.ui.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class DispatcherIO

@Module
@InstallIn(SingletonComponent::class)
object DispatchersModule {
    @DispatcherIO
    @Provides
    fun provideDispatcherIO(): CoroutineDispatcher = Dispatchers.IO
}
