package app.lade.logger.internal

import android.util.Log
import app.lade.logger.api.Logger
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
internal class AndroidLogger @Inject constructor() : Logger {

    override fun warn(message: () -> String) {
        Log.w(TAG, message())
    }

    override fun error(throwable: Throwable?, message: () -> String) {
        Log.e(TAG, message(), throwable)
    }

    private companion object {
        const val TAG = "Lade"
    }
}