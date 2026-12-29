package com.buzigrowth.notifyme

import android.content.ComponentName
import android.os.Bundle
import android.os.PowerManager
import android.service.notification.NotificationListenerService
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationManagerCompat
import com.buzigrowth.notifyme.classes.VoiceListenerService
import com.buzigrowth.notifyme.ui.theme.NotifyMeTheme
import com.buzigrowth.notifyme.widgets.AlarmScreen
import com.buzigrowth.notifyme.widgets.NotifyComponent

class MainActivity : ComponentActivity() {

    private val notificationGranted = mutableStateOf(false)

    override fun onResume() {
        super.onResume()

        notificationGranted.value = NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)

        println(notificationGranted.value)
        NotificationListenerService.requestRebind(
            ComponentName(this, VoiceListenerService::class.java)
        )
    }
    override fun onCreate(savedInstanceState: Bundle?) {
           super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val power = getSystemService(PowerManager::class.java)

        setContent {
            val page = remember { mutableIntStateOf(1) }

            val prefs = remember { getSharedPreferences("settings", MODE_PRIVATE) }

            NotifyMeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(){
                        if (page.intValue==1){
                            NotifyComponent(modifier = Modifier.padding(innerPadding),prefs=prefs, power = power, notificationGranted = notificationGranted)

                        }else {
                            AlarmScreen()
                        }

                        Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                            Button(onClick = {}) {
                                Text("Notify")
                            }
                            Button(onClick = {}) {
                                Text("Alarm")
                            }
                        }
                    }
                }
            }
        }
    }
}
