package com.buzigrowth.notifyme.widgets

import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import com.buzigrowth.notifyme.ui.theme.LightBlue
import kotlin.collections.minus
import kotlin.collections.plus

@Composable
fun AppList(prefs: SharedPreferences, listAll: Boolean=true){
    val context = LocalContext.current
    val packageManager = context.packageManager

    val appsAllowed = remember { mutableStateOf(prefs.getStringSet("allowed_apps",emptySet())?: emptySet()) }
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)


    val apps = packageManager.queryIntentActivities(intent,0)


    LazyColumn {
        items(items = apps) { app ->
          if (!listAll && appsAllowed.value.contains(app.activityInfo.packageName))  Card(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        app.loadLabel(packageManager).toString(),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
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
                    }) {
                        var text = "Off"
                        if (appsAllowed.value.contains(app.activityInfo.packageName)) {
                            text = "On"
                        }
                        Text(text, color = if (text == "On") LightBlue else Color.Gray)
                    }


                }
            }

        }
    }

}