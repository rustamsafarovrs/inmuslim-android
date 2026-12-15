package tj.rsdevteam.inmuslim.data.preferences

import android.content.Context
import android.content.SharedPreferences
import tj.rsdevteam.inmuslim.data.Const.DEFAULT_TASBIH_REMINDER_MINUTES
import tj.rsdevteam.inmuslim.data.Const.KEY_HAPTIC_ENABLED
import tj.rsdevteam.inmuslim.data.Const.PREFS_DEFAULT_LOCALE_APPLIED
import tj.rsdevteam.inmuslim.data.Const.PREFS_FILE_NAME
import tj.rsdevteam.inmuslim.data.Const.PREFS_FIREBASE_TOKEN
import tj.rsdevteam.inmuslim.data.Const.PREFS_KAHF_REMINDER_ENABLED
import tj.rsdevteam.inmuslim.data.Const.PREFS_REGION_ID
import tj.rsdevteam.inmuslim.data.Const.PREFS_REVIEW_SHOWN
import tj.rsdevteam.inmuslim.data.Const.PREFS_TASBIH_REMINDER_ENABLED
import tj.rsdevteam.inmuslim.data.Const.PREFS_TASBIH_REMINDER_MINUTES
import tj.rsdevteam.inmuslim.data.Const.PREFS_USER_ID
import tj.rsdevteam.inmuslim.data.Const.PREFS_VISIT_DATE
import tj.rsdevteam.inmuslim.data.Const.PREFS_VISIT_DAYS
import tj.rsdevteam.inmuslim.data.Const.UNSET_ID

/**
 * Created by Rustam Safarov on 8/13/23.
 * github.com/rustamsafarovrs
 */

class Preferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = prefs.edit()

    val isEmpty: Boolean
        get() = prefs.all.isEmpty()

    var isDefaultLocaleApplied: Boolean
        get() = prefs.getBoolean(PREFS_DEFAULT_LOCALE_APPLIED, false)
        set(value) {
            editor.putBoolean(PREFS_DEFAULT_LOCALE_APPLIED, value).apply()
        }

    var visitDate: String
        get() = prefs.getString(PREFS_VISIT_DATE, null) ?: ""
        set(value) {
            editor.putString(PREFS_VISIT_DATE, value).apply()
        }

    var visitDays: Int
        get() = prefs.getInt(PREFS_VISIT_DAYS, 0)
        set(value) {
            editor.putInt(PREFS_VISIT_DAYS, value).apply()
        }

    var isKahfReminderEnabled: Boolean
        get() = prefs.getBoolean(PREFS_KAHF_REMINDER_ENABLED, true)
        set(value) {
            editor.putBoolean(PREFS_KAHF_REMINDER_ENABLED, value).apply()
        }

    var isTasbihReminderEnabled: Boolean
        get() = prefs.getBoolean(PREFS_TASBIH_REMINDER_ENABLED, false)
        set(value) {
            editor.putBoolean(PREFS_TASBIH_REMINDER_ENABLED, value).apply()
        }

    var tasbihReminderMinutes: Int
        get() = prefs.getInt(PREFS_TASBIH_REMINDER_MINUTES, DEFAULT_TASBIH_REMINDER_MINUTES)
        set(value) {
            editor.putInt(PREFS_TASBIH_REMINDER_MINUTES, value).apply()
        }

    fun saveRegionId(id: Long) {
        editor.putLong(PREFS_REGION_ID, id).apply()
    }

    fun getRegionId(): Long = prefs.getLong(PREFS_REGION_ID, UNSET_ID)

    fun saveUserId(id: Long) {
        editor.putLong(PREFS_USER_ID, id).apply()
    }

    fun getUserId() = prefs.getLong(PREFS_USER_ID, UNSET_ID)

    fun saveFirebaseToken(token: String) {
        editor.putString(PREFS_FIREBASE_TOKEN, token).apply()
    }

    fun getFirebaseToken(): String {
        return prefs.getString(PREFS_FIREBASE_TOKEN, null) ?: ""
    }

    fun saveReviewShown() {
        editor.putBoolean(PREFS_REVIEW_SHOWN, true).commit()
    }

    fun isReviewShown(): Boolean {
        return prefs.getBoolean(PREFS_REVIEW_SHOWN, false)
    }

    fun isHapticEnabled(): Boolean = prefs.getBoolean(KEY_HAPTIC_ENABLED, false)

    fun setHapticEnabled(enabled: Boolean) {
        editor.putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
    }
}
