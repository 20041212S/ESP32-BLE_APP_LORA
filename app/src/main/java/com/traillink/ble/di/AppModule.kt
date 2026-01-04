package com.traillink.ble.di

import android.content.Context
import com.traillink.ble.ble.BLEService
import com.traillink.ble.data.AppDatabase
import com.traillink.ble.data.MessageDao
import com.traillink.ble.data.MessageRepository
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }
    
    @Provides
    fun provideMessageDao(database: AppDatabase): MessageDao {
        return database.messageDao()
    }
    
    @Provides
    @Singleton
    fun provideMessageRepository(messageDao: MessageDao): MessageRepository {
        return MessageRepository(messageDao)
    }
    
    @Provides
    @Singleton
    fun provideBLEService(@ApplicationContext context: Context): BLEService {
        return BLEService(context)
    }
}






