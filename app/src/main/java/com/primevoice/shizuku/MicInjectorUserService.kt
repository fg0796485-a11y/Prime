package com.primevoice.shizuku

import android.annotation.SuppressLint
import android.content.Context
import android.media.*

class MicInjectorUserService(private val context: Context) {
    private var audioPolicy: Any? = null
    private var injectTrack: AudioTrack? = null

    @SuppressLint("MissingPermission", "PrivateApi")
    fun startInjection(targetUid: Int) {
        try {
            val audioMixingRuleClass = Class.forName("android.media.audiopolicy.AudioMixingRule")
            val audioMixClass = Class.forName("android.media.audiopolicy.AudioMix")
            val audioPolicyClass = Class.forName("android.media.audiopolicy.AudioPolicy")

            val ruleBuilderClass = Class.forName("android.media.audiopolicy.AudioMixingRule\$Builder")
            val ruleBuilder = ruleBuilderClass.getConstructor().newInstance()

            val ruleMatchUid = audioMixingRuleClass.getField("RULE_MATCH_UID").getInt(null)
            val ruleMatchPreset = audioMixingRuleClass.getField("RULE_MATCH_ATTRIBUTE_CAPTURE_PRESET").getInt(null)
            val addMixRuleMethod = ruleBuilderClass.getMethod("addMixRule", Int::class.javaPrimitiveType, Any::class.java)
            
            addMixRuleMethod.invoke(ruleBuilder, ruleMatchUid, targetUid)

            // Reflection se setCapturePreset call kar rahe hain
            val audioAttributesBuilderClass = AudioAttributes.Builder::class.java
            val setCapturePresetMethod = audioAttributesBuilderClass.getMethod("setCapturePreset", Int::class.javaPrimitiveType)

            val micAttrBuilder = AudioAttributes.Builder()
            setCapturePresetMethod.invoke(micAttrBuilder, MediaRecorder.AudioSource.MIC)
            val micAttr = micAttrBuilder.build()
            addMixRuleMethod.invoke(ruleBuilder, ruleMatchPreset, micAttr)
            
            val voiceAttrBuilder = AudioAttributes.Builder()
            setCapturePresetMethod.invoke(voiceAttrBuilder, MediaRecorder.AudioSource.VOICE_COMMUNICATION)
            val voiceCommAttr = voiceAttrBuilder.build()
            addMixRuleMethod.invoke(ruleBuilder, ruleMatchPreset, voiceCommAttr)

            val buildRuleMethod = ruleBuilderClass.getMethod("build")
            val audioMixingRule = buildRuleMethod.invoke(ruleBuilder)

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

            val policyBuilderClass = Class.forName("android.media.audiopolicy.AudioPolicy\$Builder")
            val policyBuilder = policyBuilderClass.getConstructor(Context::class.java).newInstance(context)

            val addMixMethod = policyBuilderClass.getMethod("addMix", audioMixClass)
            addMixMethod.invoke(policyBuilder, audioMix)

            val buildPolicyMethod = policyBuilderClass.getMethod("build")
            audioPolicy = buildPolicyMethod.invoke(policyBuilder)

            val registerMethod = audioPolicyClass.getMethod("register")
            val status = registerMethod.invoke(audioPolicy) as Int
            
            val audioManagerSuccess = Class.forName("android.media.AudioManager").getField("SUCCESS").getInt(null)
            if (status != audioManagerSuccess) {
                throw IllegalStateException("AudioPolicy registration failed: $status")
            }

            // Reflection se USAGE_VIRTUAL_SOURCE nikal rahe hain
            val usageVirtualSourceField = AudioAttributes::class.java.getField("USAGE_VIRTUAL_SOURCE")
            val usageVirtualSource = usageVirtualSourceField.getInt(null)

            val injectAttrBuilder = AudioAttributes.Builder()
            val setUsageMethod = AudioAttributes.Builder::class.java.getMethod("setUsage", Int::class.javaPrimitiveType)
            setUsageMethod.invoke(injectAttrBuilder, usageVirtualSource)

            injectTrack = AudioTrack.Builder()
                .setAudioAttributes(injectAttrBuilder.build())
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(8820)
                .build()
            injectTrack?.play()

        } catch (e: Exception) {
            e.printStackTrace()
            throw IllegalStateException("Injection setup failed: ${e.message}", e)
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
