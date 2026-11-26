package app.lade.logger.api

interface Logger {
    fun warn(message: () -> String)
    fun error(throwable: Throwable? = null, message: () -> String)
}