package app.lade.backup.internal.di

import app.lade.backup.api.BackupExportUseCase
import app.lade.backup.api.BackupImportUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object BackupModule {

    @Provides
    @Singleton
    fun providesBackupExportUseCase(
        export: BackupExportUseCase,
    ): BackupExportUseCase = export

    @Provides
    @Singleton
    fun providesBackupImportUseCase(
        import: BackupImportUseCase,
    ): BackupImportUseCase = import
}
