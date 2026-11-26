package app.lade.logger.internal

import app.lade.logger.api.Logger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class LoggerModule {

    @Binds
    @Singleton
    internal abstract fun bindLogger(impl: AndroidLogger): Logger
}