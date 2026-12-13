package com.primevoice.shizuku

import android.annotation.SuppressLint
import android.content.Context
import android.media.*
import java.lang.reflect.Constructor

class MicInjectorUserService(private val context: Context) {
    private var audioPolicy: Any? = null
    private var injectTrack: AudioTrack? = null

    @SuppressLint("MissingPermission", "PrivateApi")
    fun startInjection(targetUid: Int) {
        try {
            // Reflection se hidden classes load kar rahe hain
            val audioMixingRuleClass = Class.forName("android.media.audiopolicy.AudioMixingRule")
            val audioMixClass = Class.forName("android.media.audiopolicy.AudioMix")
            val audioPolicyClass = Class.forName("android.media.audiopolicy.AudioPolicy")

            // Rule Builder
            val ruleBuilderClass = Class.forName("android.media.audiopolicy.AudioMixingRule\$Builder")
            val ruleBuilder = ruleBuilderClass.getConstructor().newInstance()

            val ruleMatchUid = audioMixingRuleClass.getField("RULE_MATCH_UID").getInt(null)
            val ruleMatchPreset = audioMixingRuleClass.getField("RULE_MATCH_ATTRIBUTE_CAPTURE_PRESET").getInt(null)

            val addMixRuleMethod = ruleBuilderClass.getMethod("addMixRule", Int::class.javaPrimitiveType, Any::class.java)
            
            addMixRuleMethod.invoke(ruleBuilder, ruleMatchUid, targetUid)

            val audioAttributes = AudioAttributes.Builder()
                .setCapturePreset(MediaRecorder.AudioSource.MIC).build()
            addMixRuleMethod.invoke(ruleBuilder, ruleMatchPreset, audioAttributes)
            
            val voiceCommAttr = AudioAttributes.Builder()
                .setCapturePreset(MediaRecorder.AudioSource.VOICE_COMMUNICATION).build()
            addMixRuleMethod.invoke(ruleBuilder, ruleMatchPreset, voiceCommAttr)

            val buildRuleMethod = ruleBuilderClass.getMethod("build")
            val audioMixingRule = buildRuleMethod.invoke(ruleBuilder)

            // AudioMix Builder
            val mixBuilderClass = Class.forName("android.media.audiopolicy.AudioMix\$Builder")
            val mixBuilder = mixBuilderClass.getConstructor(audioMixingRuleClass).newInstance(audioMixingRule)

            val mixRoleField = audioMixClass.getField("MIX_ROLE_INJECTOR")
            val setTargetMixRoleMethod = mixBuilderClass.getMethod("setTargetMixRole", Int::class.javaPrimitiveType)
            setTargetMixRoleMethod.invoke(mixBuilder, mixRoleField.getInt(null))

            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(44100)
                .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                .build()
            val setFormatMethod = mixBuilderClass.getMethod("setFormat", AudioFormat::class.java)
            setFormatMethod.invoke(mixBuilder, format)

            val buildMixMethod = mixBuilderClass.getMethod("build")
            val audioMix = buildMixMethod.invoke(mixBuilder)

            // AudioPolicy Builder
            val policyBuilderClass = Class.forName("android.media.audiopolicy.AudioPolicy\$Builder")
            val policyBuilder = policyBuilderClass.getConstructor(Context::class.java).newInstance(context)

            val addMixMethod = policyBuilderClass.getMethod("addMix", audioMixClass)
            addMixMethod.invoke(policyBuilder, audioMix)

            val buildPolicyMethod = policyBuilderClass.getMethod("build")
            audioPolicy = buildPolicyMethod.invoke(policyBuilder)

            // Policy Register
            val registerMethod = audioPolicyClass.getMethod("register")
            val status = registerMethod.invoke(audioPolicy) as Int
            
            val audioManagerSuccess = Class.forName("android.media.AudioManager").getField("SUCCESS").getInt(null)
            if (status != audioManagerSuccess) {
                throw IllegalStateException("AudioPolicy registration failed: $status")
            }

            // AudioTrack to write data
            injectTrack = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_VIRTUAL_SOURCE).build())
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(8820)
                .build()
            injectTrack?.play()

        } catch (e: Exception) {
            e.printStackTrace()
            throw IllegalStateException("Injection setup failed", e)
        }
    }

    fun writePcm(buffer: ShortArray, length: Int) {
        injectTrack?.write(buffer, 0, length)
    }

    fun stopInjection() {
        try {
            injectTrack?.stop()
            injectTrack?.release()
            injectTrack = null
            
            audioPolicy?.let { policy ->
                val unregisterMethod = policy.javaClass.getMethod("unregister")
                unregisterMethod.invoke(policy)
            }
            audioPolicy = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
