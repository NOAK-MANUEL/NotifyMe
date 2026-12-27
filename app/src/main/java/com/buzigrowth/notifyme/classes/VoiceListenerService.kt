package com.buzigrowth.notifyme.classes

import android.app.Notification
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener


class VoiceListenerService: NotificationListenerService(){


    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val audioManager = lazy { getSystemService(AudioManager::class.java) }

    var tss: TextToSpeech? = null
    var isReady = false

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val sb = sbn ?:return
        if (!shouldSpeak(sb) || !isReady || tss == null)return
        val packageName = sb.packageName
        val title = sb.notification.extras.getCharSequence(Notification.EXTRA_TITLE)
        val pref = this.getSharedPreferences("settings",MODE_PRIVATE)
        val appsAllowed = pref.getStringSet("allowed_apps",emptySet())
        val isVoiceOn = pref.getBoolean("main_switch", true)
        if(appsAllowed?.contains(packageName)?:false&&isVoiceOn){

            tss!!.speak("New message from $title", TextToSpeech.QUEUE_ADD,null,sb.key)

            }


        super.onNotificationPosted(sbn)
    }
    override fun onCreate() {
        super.onCreate()

        tss = TextToSpeech(this){status->
            isReady= status == TextToSpeech.SUCCESS

            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){
                 val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attributes)
                    .build()
                tss?.setAudioAttributes(attributes)

                //knowing when speech ends

                tss?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onDone(p0: String?) {
                        audioManager.value.abandonAudioFocusRequest(focusRequest)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(p0: String?) {
                        audioManager.value.abandonAudioFocusRequest(focusRequest)
                    }

                    override fun onStart(p0: String?) {
                        audioManager.value.requestAudioFocus(focusRequest)
                    }
                })

            }

        }
    }

    override fun onDestroy() {
        tss?.shutdown()
        super.onDestroy()
    }

    private fun shouldSpeak(sbn: StatusBarNotification): Boolean{
        val flags = sbn.notification.flags
        val isOngoingMsg = flags and Notification.FLAG_ONGOING_EVENT != 0
        val isGroupMsg = flags and Notification.FLAG_GROUP_SUMMARY != 0
        return !(isOngoingMsg || isGroupMsg)


    }
}