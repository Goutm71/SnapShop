package com.snapshop.app.data.repository.remote

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.PageContent
import com.snapshop.app.data.mapper.toPageContent
import com.snapshop.app.data.remote.api.PageApi
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.PageRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemotePageRepository @Inject constructor(
    private val pageApi: PageApi,
) : BaseRepository(), PageRepository {

    override suspend fun getPrivacyPolicy(): ApiResult<PageContent> = safeApiCall {
        pageApi.getPrivacyPolicy().toPageContent()
    }

    override suspend fun getTermsConditions(): ApiResult<PageContent> = safeApiCall {
        pageApi.getTermsConditions().toPageContent()
    }
}
