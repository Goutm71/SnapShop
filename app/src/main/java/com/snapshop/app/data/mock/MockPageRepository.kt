package com.snapshop.app.data.mock

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.PageContent
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.PageRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPageRepository @Inject constructor() : BaseRepository(), PageRepository {

    override suspend fun getPrivacyPolicy(): ApiResult<PageContent> = safeApiCall {
        simulateNetworkLatency()
        PageContent(
            title = "Privacy Policy",
            descriptionHtml = """
                <h2>Privacy Policy</h2>
                <p>At <strong>Snap Shop</strong>, we value your privacy.</p>
                <p>We collect only the information necessary to provide our services.</p>
            """.trimIndent(),
        )
    }

    override suspend fun getTermsConditions(): ApiResult<PageContent> = safeApiCall {
        simulateNetworkLatency()
        PageContent(
            title = "Terms & Conditions",
            descriptionHtml = """
                <h2>Terms &amp; Conditions</h2>
                <p>By using <strong>Snap Shop</strong>, you agree to use the application responsibly.</p>
                <p>We reserve the right to update these terms at any time.</p>
            """.trimIndent(),
        )
    }
}
