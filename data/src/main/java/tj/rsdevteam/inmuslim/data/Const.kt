package tj.rsdevteam.inmuslim.data

/**
 * Created by Rustam Safarov on 8/21/23.
 * github.com/rustamsafarovrs
 */

object Const {

    const val DEFAULT_TIMEOUT = 20L
    const val UNAUTHORIZED = 403
    const val MIDDLE_DELAY = 600L

    const val UNSET_ID = -1L

    const val PREFS_FILE_NAME = "prefs"

    const val PREFS_REGION_ID = "region_id"
    const val PREFS_USER_ID = "user_id"
    const val PREFS_FIREBASE_TOKEN = "firebase_token"
    const val PREFS_REVIEW_SHOWN = "review_shown"
    const val KEY_HAPTIC_ENABLED = "haptic_enabled"
    const val PREFS_DEFAULT_LOCALE_APPLIED = "default_locale_applied"
    const val PREFS_VISIT_DATE = "visit_date"
    const val PREFS_VISIT_DAYS = "visit_days"
    const val PREFS_KAHF_REMINDER_ENABLED = "kahf_reminder_enabled"
    const val PREFS_TASBIH_REMINDER_ENABLED = "tasbih_reminder_enabled"
    const val PREFS_TASBIH_REMINDER_MINUTES = "tasbih_reminder_minutes"

    const val DEFAULT_TASBIH_REMINDER_MINUTES = 20 * 60
}
