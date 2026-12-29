package com.buzigrowth.notifyme.widgets

import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import com.buzigrowth.notifyme.ui.theme.LightBlue


@Composable
fun NotifyComponent(modifier: Modifier= Modifier,prefs: SharedPreferences,power: PowerManager,notificationGranted: MutableState<Boolean>){

    val context = LocalContext.current
    val packageName = context.packageName

    val mainSwitch = remember { mutableStateOf(prefs.getBoolean("main_switch",true)) }
    val callerSwitch = remember { mutableStateOf(prefs.getBoolean("caller_switch",true)) }



    val unrestricted = power.isIgnoringBatteryOptimizations(packageName)

    if (!notificationGranted.value|| !unrestricted) {
        Column(modifier = modifier
            .fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            if (!notificationGranted.value){
                Text("Allow notification access ")
                Button(onClick = {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }) {
                    Text("Allow access")
                }
            }else{
                Text("Prevent app from battery restriction")
                Button(onClick = {
                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }) {
                    Text("Allow access")
                }
            }

        }
    }else {
        Column(
            modifier = modifier
                .padding(20.dp), verticalArrangement = Arrangement.SpaceBetween
        ) {

            Headline(prefs = prefs, text = "Announce callers", subText = "Say who is calling you", switchVal = callerSwitch.value ,bgColor = LightBlue, onClick = {
                callerSwitch.value = !callerSwitch.value
                prefs.edit {
                    putBoolean(
                        "caller_switch",
                        callerSwitch.value
                    )
                }
            })
            Headline(prefs = prefs, text = "Speaking is on", subText = "Chosen apps notification will be read out loud", switchVal = mainSwitch.value, bgColor = LightBlue, onClick = {
                mainSwitch.value = !mainSwitch.value
                prefs.edit {
                    putBoolean(
                        "main_switch",
                        mainSwitch.value
                    )
                }
            })
            Text("Reading aloud", color = LightBlue)

            AppList(prefs = prefs, false)

            Text("Other apps", color= Color.Gray)
            AppList(prefs = prefs)
        }
    }
}