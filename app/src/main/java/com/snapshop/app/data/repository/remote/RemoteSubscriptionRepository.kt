package com.snapshop.app.data.repository.remote

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.SubscriptionPlan
import com.snapshop.app.data.mapper.toSubscriptionPlans
import com.snapshop.app.data.remote.api.SubscriptionApi
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteSubscriptionRepository @Inject constructor(
    private val subscriptionApi: SubscriptionApi,
) : BaseRepository(), SubscriptionRepository {

    override fun getPlans(): Flow<ApiResult<List<SubscriptionPlan>>> =
        safeFlowApiCall {
            subscriptionApi.getSubscriptionSettings()
        }.map { result ->
            when (result) {
                is ApiResult.Success -> ApiResult.Success(result.data.toSubscriptionPlans())
                is ApiResult.Error -> result
                is ApiResult.Loading -> ApiResult.Loading
            }
        }
}
