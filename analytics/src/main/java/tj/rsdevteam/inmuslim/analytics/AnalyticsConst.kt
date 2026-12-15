package tj.rsdevteam.inmuslim.analytics

internal object AnalyticsConst {

    const val UNKNOWN = "unknown"

    /** Firebase caps an event parameter's string value at 100 characters. */
    const val MAX_VALUE_LENGTH = 100

    /** A user property value has a tighter cap, and Firebase drops a longer one outright. */
    const val MAX_PROPERTY_VALUE_LENGTH = 36
}
