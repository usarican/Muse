package android.database

/**
 * Stands in for the class in android.jar, whose methods are empty in host tests: it loses the
 * message. Room reads that message to turn a failed insert into an update, and
 * `toLocalDataError()` reads the error code from it. On a device the real class is used.
 */
open class SQLException(message: String? = null, cause: Throwable? = null) :
    RuntimeException(message, cause) {
    constructor(message: String?) : this(message, null)
}
