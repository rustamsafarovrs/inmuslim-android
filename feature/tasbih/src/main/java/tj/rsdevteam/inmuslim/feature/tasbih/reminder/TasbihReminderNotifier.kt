package tj.rsdevteam.inmuslim.feature.tasbih.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import tj.rsdevteam.inmuslim.core.Const
import tj.rsdevteam.inmuslim.feature.tasbih.TasbihConst.REMINDER_CHANNEL_ID
import tj.rsdevteam.inmuslim.feature.tasbih.TasbihConst.REMINDER_NOTIFICATION_ID
import tj.rsdevteam.inmuslim.res.R
import javax.inject.Inject

class TasbihReminderNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {

    fun show(): Boolean {
        val manager = NotificationManagerCompat.from(context)
        val isGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!isGranted || !manager.areNotificationsEnabled()) return false

        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(REMINDER_CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.tasbih_title_reminder))
                .build(),
        )
        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tasbih_24)
            .setContentTitle(context.getString(R.string.tasbih_title_reminder_notification))
            .setContentText(context.getString(R.string.tasbih_description_reminder_notification))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openTasbihListIntent())
            .setAutoCancel(true)
            .build()
        manager.notify(REMINDER_NOTIFICATION_ID, notification)
        return true
    }

    private fun openTasbihListIntent(): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        intent.putExtra(Const.FROM_TASBIH_REMINDER, true)
        return PendingIntent.getActivity(
            context,
            REMINDER_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
