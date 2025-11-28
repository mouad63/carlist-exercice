package com.webupclose.carslist.di

import com.webupclose.carslist.data.remote.CarApiService
import com.webupclose.carslist.data.repository.CarRepositoryImpl
import com.webupclose.carslist.domain.repository.CarRepository
import com.webupclose.carslist.domain.usecase.GetCarModelsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://www.carqueryapi.com/api/0.3/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideCarApiService(retrofit: Retrofit): CarApiService {
        return retrofit.create(CarApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCarRepository(api: CarApiService): CarRepository {
        return CarRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideGetCarModelsUseCase(repo: CarRepository): GetCarModelsUseCase {
        return GetCarModelsUseCase(repo)
    }

    // <-- Add this
    @Provides
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
