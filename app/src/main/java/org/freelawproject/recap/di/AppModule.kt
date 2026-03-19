package org.freelawproject.recap.di

import android.content.Context
import androidx.room.Room
import org.freelawproject.recap.data.local.RecapDatabase
import org.freelawproject.recap.data.local.SettingsDataStore
import org.freelawproject.recap.data.local.UploadDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RecapDatabase {
        return Room.databaseBuilder(
            context,
            RecapDatabase::class.java,
            "recap_database"
        ).build()
    }

    @Provides
    fun provideUploadDao(database: RecapDatabase): UploadDao {
        return database.uploadDao()
    }

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore {
        return SettingsDataStore(context)
    }
}
