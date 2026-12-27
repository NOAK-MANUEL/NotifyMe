package com.buzigrowth.notifyme

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import com.buzigrowth.notifyme.classes.VoiceListenerService
import com.buzigrowth.notifyme.ui.theme.NotifyMeTheme
import androidx.core.content.edit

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

        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent,0)

        setContent {
            val prefs = remember { getSharedPreferences("settings", MODE_PRIVATE) }

             val appsAllowed = remember { mutableStateOf(prefs.getStringSet("allowed_apps",emptySet())?: emptySet()) }
             val mainSwitch = remember { mutableStateOf(prefs.getBoolean("main_switch",true)) }
            NotifyMeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (!notificationGranted.value) {
                        Column(modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(), verticalArrangement = Arrangement.Center) {
                            Text("Allow notification access ")
                            Button(onClick = {
                                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            }) {
                                Text("Allow access")
                            }
                        }
                    }else{
                        Column(modifier = Modifier
                            .padding(innerPadding)
                            .padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Turn on speak audio")
                                Switch(
                                    checked = mainSwitch.value,
                                    onCheckedChange = {
                                        mainSwitch.value = !mainSwitch.value
                                        prefs.edit{
                                            putBoolean(
                                                "main_switch",
                                                mainSwitch.value
                                            )
                                        }
                                    }
                                )
                            }
                            LazyColumn {
                                items(items = apps) { app ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            app.loadLabel(packageManager).toString(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            onCheckedChange = {
                                                val packageName = app.activityInfo.packageName
                                                if (appsAllowed.value.contains(packageName)) {
                                                    appsAllowed.value -= packageName
                                                    prefs.edit {
                                                        putStringSet(
                                                            "allowed_apps",
                                                            appsAllowed.value
                                                        )
                                                    }
                                                } else {
                                                    appsAllowed.value += packageName
                                                    prefs.edit {
                                                        putStringSet(
                                                            "allowed_apps",
                                                            appsAllowed.value
                                                        )
                                                    }

                                                }
                                            },
                                            checked = appsAllowed.value.contains(app.activityInfo.packageName)
                                        )
                                    }

                                }
                            }
                        }
                }
            }
        }
    }
}
}