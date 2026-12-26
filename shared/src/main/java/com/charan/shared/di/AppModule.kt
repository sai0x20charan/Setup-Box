package com.charan.shared.di

import android.content.Context
import com.charan.shared.data.local.AppDatabase
import com.charan.shared.data.local.AppDatabase.Companion.getDatabase
import com.charan.shared.data.local.dao.ChannelDao
import com.charan.shared.data.remote.SupabaseClient
import com.charan.shared.data.remote.ktor.APIService
import com.charan.shared.data.remote.ktor.KtorClient
import com.charan.shared.data.repository.ChannelLocalRepository
import com.charan.shared.data.repository.DataStoreRepository
import com.charan.shared.data.repository.SupabaseRepo
import com.charan.shared.data.repository.SyncManager
import com.charan.shared.data.repository.TmdbRepository
import com.charan.shared.data.repository.impl.ChannelLocalRepositoryImpl
import com.charan.shared.data.repository.impl.DataStoreRepositoryImpl
import com.charan.shared.data.repository.impl.SupabaseRepoImpl
import com.charan.shared.data.repository.impl.SyncManagerRepositoryImpl
import com.charan.shared.data.repository.impl.TmdbRepositoryImpl
import com.charan.shared.utils.AppLauncher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    @Singleton
    fun provideSupabaseRepo(
        supabaseClient: SupabaseClient,
        @ApplicationContext context : Context
    ) : SupabaseRepo = SupabaseRepoImpl(
        supabaseClient,
        context

    )

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ) = getDatabase(context)

    @Provides
    @Singleton
    fun provideChannelDao(appDatabase: AppDatabase) = appDatabase.channelDao()

    @Provides
    @Singleton
    fun provideSupabaseClient() = SupabaseClient()

    @Provides
    @Singleton
    fun provideChannelLocalRepo(
        channelDao: ChannelDao
    ): ChannelLocalRepository = ChannelLocalRepositoryImpl(channelDao)

    @Provides
    @Singleton
    fun provideSyncManager(
        supabaseRepo: SupabaseRepo,
        channelLocalRepository: ChannelLocalRepository
    ) : SyncManager = SyncManagerRepositoryImpl(channelLocalRepository, supabaseRepo)

    @Provides
    @Singleton
    fun provideAppLauncher(@ApplicationContext context : Context) : AppLauncher = AppLauncher(context)

    @Provides
    @Singleton
    fun provideKtorClient(): KtorClient = KtorClient()

    @Provides
    @Singleton
    fun provideApiService(ktorClient: KtorClient): APIService = APIService(ktorClient)

    @Provides
    @Singleton
    fun provideTmdbRepository(apiService: APIService): TmdbRepository = TmdbRepositoryImpl(apiService)

    @Provides
    @Singleton
    fun provideDataStoreRepository(@ApplicationContext context: Context): DataStoreRepository =
        DataStoreRepositoryImpl(context)

}
