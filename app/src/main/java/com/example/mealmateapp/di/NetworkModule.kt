package com.example.mealmateapp.di

import android.content.Context
import android.content.SharedPreferences
import com.example.mealmateapp.data.api.AuthApiService
import com.example.mealmateapp.data.api.AuthInterceptor
import com.example.mealmateapp.data.api.GroceryApiService
import com.example.mealmateapp.data.api.RecipeApiService
import com.example.mealmateapp.data.repository.GroceryRepositoryImpl
import com.example.mealmateapp.data.repository.RecipeRepositoryImpl
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.domain.repository.RecipeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

import com.example.mealmateapp.data.api.MealApiService
import com.example.mealmateapp.data.repository.MealRepositoryImpl
import com.example.mealmateapp.domain.repository.MealRepository
import com.example.mealmateapp.data.api.DashboardApiService
import com.example.mealmateapp.data.repository.DashboardRepositoryImpl
import com.example.mealmateapp.domain.repository.DashboardRepository

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

//    private const val BASE_URL = "http://10.0.2.2:8080/"
    private const val BASE_URL = "https://postgres-production-bb97.up.railway.app"

    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences("mealmate_prefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGroceryApiService(retrofit: Retrofit): GroceryApiService {
        return retrofit.create(GroceryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGroceryRepository(apiService: GroceryApiService): GroceryRepository {
        return GroceryRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideRecipeApiService(retrofit: Retrofit): RecipeApiService {
        return retrofit.create(RecipeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRecipeRepository(apiService: RecipeApiService): RecipeRepository {
        return RecipeRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideMealApiService(retrofit: Retrofit): MealApiService {
        return retrofit.create(MealApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideMealRepository(apiService: MealApiService): MealRepository {
        return MealRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideDashboardApiService(retrofit: Retrofit): DashboardApiService {
        return retrofit.create(DashboardApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDashboardRepository(apiService: DashboardApiService): DashboardRepository {
        return DashboardRepositoryImpl(apiService)
    }
}



