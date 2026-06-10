package com.example.mealmateapp.data.api

import com.example.mealmateapp.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val builder = originalRequest.newBuilder()

        // Attach JWT token if available
        sessionManager.getToken()?.let { token ->
            builder.addHeader("Authorization", "Bearer $token")
        }

        val response = chain.proceed(builder.build())

        // Handle 401 Unauthorized globally
        if (response.code == 401) {
            sessionManager.triggerSessionExpiry()
        }

        return response
    }
}
