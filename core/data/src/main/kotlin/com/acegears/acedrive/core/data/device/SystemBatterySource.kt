package com.acegears.acedrive.core.data.device

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.acegears.acedrive.core.domain.device.BatteryStatus
import com.acegears.acedrive.core.domain.device.DeviceBatterySource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

@Singleton
class SystemBatterySource @Inject constructor(
    @ApplicationContext private val context: Context,
) : DeviceBatterySource {

    override val status: Flow<BatteryStatus?> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(intent.toBatteryStatus())
            }
        }
        // ACTION_BATTERY_CHANGED is sticky, so registering returns the current level immediately.
        val sticky = ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        trySend(sticky?.toBatteryStatus())
        awaitClose { runCatching { context.unregisterReceiver(receiver) } }
    }.distinctUntilChanged()

    private fun Intent.toBatteryStatus(): BatteryStatus? {
        val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return null
        val plugged = getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        return BatteryStatus(percent = level * 100 / scale, charging = plugged)
    }
}
