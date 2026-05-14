package com.onemediat.test.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.onemediat.test.data.analytics.AnalyticsTrackerImpl
import com.onemediat.test.data.content.ContentGateRepositoryImpl
import com.onemediat.test.domain.repository.AnalyticsTracker
import com.onemediat.test.domain.repository.ContentGateRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindAnalyticsTracker(impl: AnalyticsTrackerImpl): AnalyticsTracker

    @Binds
    @Singleton
    abstract fun bindContentGateRepository(impl: ContentGateRepositoryImpl): ContentGateRepository

    companion object {
        @Provides
        @Singleton
        fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.dataStore
    }
}
