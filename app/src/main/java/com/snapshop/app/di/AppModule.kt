package com.snapshop.app.di

import com.snapshop.app.BuildConfig
import com.snapshop.app.core.analytics.DefaultSearchResultAnalyticsTracker
import com.snapshop.app.core.analytics.SearchResultAnalyticsTracker
import com.snapshop.app.core.location.DefaultLocationPermissionManager
import com.snapshop.app.core.location.DefaultLocationProvider
import com.snapshop.app.core.location.LocationPermissionManager
import com.snapshop.app.core.location.LocationProvider
import com.snapshop.app.core.merchant.DefaultMerchantAutomationLogger
import com.snapshop.app.core.merchant.MerchantAutomationLogger
import com.snapshop.app.core.network.NetworkClient
import com.snapshop.app.core.util.DefaultDispatcherProvider
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.mock.MockAuthRepository
import com.snapshop.app.data.mock.MockHistoryRepository
import com.snapshop.app.data.mock.MockItemSearchRepository
import com.snapshop.app.data.mock.MockPageRepository
import com.snapshop.app.data.mock.MockProfileRepository
import com.snapshop.app.data.mock.MockSearchRepository
import com.snapshop.app.data.mock.MockSubscriptionRepository
import com.snapshop.app.data.remote.api.AuthApi
import com.snapshop.app.data.remote.api.HistoryApi
import com.snapshop.app.data.remote.api.PageApi
import com.snapshop.app.data.remote.api.ProfileApi
import com.snapshop.app.data.remote.api.SearchApi
import com.snapshop.app.data.remote.api.SubscriptionApi
import com.snapshop.app.data.repository.AuthRepository
import com.snapshop.app.data.repository.HistoryRepository
import com.snapshop.app.data.repository.PageRepository
import com.snapshop.app.data.repository.ProfileRepository
import com.snapshop.app.data.repository.SearchRepository
import com.snapshop.app.data.repository.SubscriptionRepository
import com.snapshop.app.feature.search.processing.ItemSearchRepository
import com.snapshop.app.data.repository.remote.RemoteAuthRepository
import com.snapshop.app.data.repository.remote.RemoteHistoryRepository
import com.snapshop.app.data.repository.remote.RemoteItemSearchRepository
import com.snapshop.app.data.repository.remote.RemotePageRepository
import com.snapshop.app.data.repository.remote.RemoteProfileRepository
import com.snapshop.app.data.repository.remote.RemoteSearchRepository
import com.snapshop.app.data.repository.remote.RemoteSubscriptionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class UseMockApi

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @UseMockApi
    fun provideUseMockApiFlag(): Boolean = BuildConfig.USE_MOCK_API

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideSearchResultAnalyticsTracker(
        tracker: DefaultSearchResultAnalyticsTracker,
    ): SearchResultAnalyticsTracker = tracker

    @Provides
    @Singleton
    fun provideMerchantAutomationLogger(
        logger: DefaultMerchantAutomationLogger,
    ): MerchantAutomationLogger = logger

    @Provides
    @Singleton
    fun provideLocationProvider(
        provider: DefaultLocationProvider,
    ): LocationProvider = provider

    @Provides
    @Singleton
    fun provideLocationPermissionManager(
        manager: DefaultLocationPermissionManager,
    ): LocationPermissionManager = manager

    @Provides
    @Singleton
    fun provideAuthApi(networkClient: NetworkClient): AuthApi =
        networkClient.retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideProfileApi(networkClient: NetworkClient): ProfileApi =
        networkClient.retrofit.create(ProfileApi::class.java)

    @Provides
    @Singleton
    fun provideSearchApi(networkClient: NetworkClient): SearchApi =
        networkClient.retrofit.create(SearchApi::class.java)

    @Provides
    @Singleton
    fun provideHistoryApi(networkClient: NetworkClient): HistoryApi =
        networkClient.retrofit.create(HistoryApi::class.java)

    @Provides
    @Singleton
    fun provideSubscriptionApi(networkClient: NetworkClient): SubscriptionApi =
        networkClient.retrofit.create(SubscriptionApi::class.java)

    @Provides
    @Singleton
    fun providePageApi(networkClient: NetworkClient): PageApi =
        networkClient.retrofit.create(PageApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        @UseMockApi useMockApi: Boolean,
        mockAuthRepository: MockAuthRepository,
        remoteAuthRepository: RemoteAuthRepository,
    ): AuthRepository = if (useMockApi) mockAuthRepository else remoteAuthRepository

    @Provides
    @Singleton
    fun provideSearchRepository(
        @UseMockApi useMockApi: Boolean,
        mockSearchRepository: MockSearchRepository,
        remoteSearchRepository: RemoteSearchRepository,
    ): SearchRepository = if (useMockApi) mockSearchRepository else remoteSearchRepository

    @Provides
    @Singleton
    fun provideProfileRepository(
        @UseMockApi useMockApi: Boolean,
        mockProfileRepository: MockProfileRepository,
        remoteProfileRepository: RemoteProfileRepository,
    ): ProfileRepository = if (useMockApi) mockProfileRepository else remoteProfileRepository

    @Provides
    @Singleton
    fun provideItemSearchRepository(
        @UseMockApi useMockApi: Boolean,
        mockItemSearchRepository: MockItemSearchRepository,
        remoteItemSearchRepository: RemoteItemSearchRepository,
    ): ItemSearchRepository = if (useMockApi) mockItemSearchRepository else remoteItemSearchRepository

    @Provides
    @Singleton
    fun provideSubscriptionRepository(
        @UseMockApi useMockApi: Boolean,
        mockSubscriptionRepository: MockSubscriptionRepository,
        remoteSubscriptionRepository: RemoteSubscriptionRepository,
    ): SubscriptionRepository = if (useMockApi) mockSubscriptionRepository else remoteSubscriptionRepository

    @Provides
    @Singleton
    fun provideHistoryRepository(
        @UseMockApi useMockApi: Boolean,
        mockHistoryRepository: MockHistoryRepository,
        remoteHistoryRepository: RemoteHistoryRepository,
    ): HistoryRepository = if (useMockApi) mockHistoryRepository else remoteHistoryRepository

    @Provides
    @Singleton
    fun providePageRepository(
        @UseMockApi useMockApi: Boolean,
        mockPageRepository: MockPageRepository,
        remotePageRepository: RemotePageRepository,
    ): PageRepository = if (useMockApi) mockPageRepository else remotePageRepository
}
