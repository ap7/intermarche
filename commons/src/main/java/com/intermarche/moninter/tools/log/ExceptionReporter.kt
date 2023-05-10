package com.intermarche.moninter.tools.log

/**
 * An interface to provide error reports in production, to declare grave unexpected errors happening when we cannot have logs for this.
 */
interface ExceptionReporter {
    companion object {
        lateinit var defaultReporter: ExceptionReporter
    }

    /**
     * Log an error that was handled by the code (and won't crash) but should be reported to the crash tool.
     */
    fun reportError(error: String)

    /**
     * Log an exception
     */
    fun reportException(throwable: Throwable, log: String? = null)
}
