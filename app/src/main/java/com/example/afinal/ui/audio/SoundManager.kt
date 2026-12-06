package com.example.afinal.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import com.example.afinal.R

enum class BgmTrack(@param:RawRes val resId: Int) {
    TITLE_MAP(R.raw.bgm_title),
    BATTLE(R.raw.bgm_battle),
    BOSS(R.raw.bgm_boss)
}

enum class SfxType(@param:RawRes val resId: Int) {
    ATTACK(R.raw.sfx_attack),
    HEAVY(R.raw.sfx_heavy),
    BLOCK(R.raw.sfx_block),
    MAGIC(R.raw.sfx_magic),
    LIGHTNING(R.raw.sfx_lightning),
    LASER(R.raw.sfx_laser),
    BUFF(R.raw.sfx_buff),
    DEBUFF(R.raw.sfx_debuff),
    HEAL(R.raw.sfx_heal),
    COIN(R.raw.sfx_coin),
    CLICK(R.raw.sfx_click),
    VICTORY(R.raw.sfx_victory),
    DEFEAT(R.raw.sfx_defeat)
}

/**
 * Mini Spire의 오디오 컨트롤러 (OGG 루프 BGM 3종 + SoundPool 효과음 13종).
 * - [MediaPlayer]로 화면별 배경음악(타이틀/일반전투/보스전)을 끊김 없이 루프 재생합니다.
 * - [SoundPool]로 22050Hz 모노 PCM으로 최적화된 전투/UI 효과음을 최대 6채널 동시 재생합니다.
 * - BGM/SFX 볼륨(0.0~1.0)과 음소거 설정을 `SharedPreferences`에 영구 저장하며 액티비티 생명주기를 안전하게 처리합니다.
 */
class SoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("mini_spire_audio", Context.MODE_PRIVATE)

    var isBgmMuted: Boolean = prefs.getBoolean("bgm_muted", false)
        private set
    var isSfxMuted: Boolean = prefs.getBoolean("sfx_muted", false)
        private set
    var bgmVolume: Float = prefs.getFloat("bgm_volume", 0.7f).coerceIn(0f, 1f)
        private set
    var sfxVolume: Float = prefs.getFloat("sfx_volume", 0.85f).coerceIn(0f, 1f)
        private set

    private var currentTrack: BgmTrack? = null
    private var mediaPlayer: MediaPlayer? = null
    private val soundPool: SoundPool
    private val sfxMap: Map<SfxType, Int>

    private fun effectiveBgmGain(): Float =
        if (isBgmMuted) 0f else (bgmVolume * 0.65f).coerceIn(0f, 1f)

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
        sfxMap = SfxType.entries.associateWith { sfx ->
            soundPool.load(appContext, sfx.resId, 1)
        }
    }

    fun playBgm(track: BgmTrack) {
        if (currentTrack == track && mediaPlayer != null) {
            val g = effectiveBgmGain()
            runCatching { mediaPlayer?.setVolume(g, g) }
            if (!isBgmMuted && bgmVolume > 0f && mediaPlayer?.isPlaying == false) {
                runCatching { mediaPlayer?.start() }
            }
            return
        }
        stopBgm()
        currentTrack = track
        if (isBgmMuted || bgmVolume <= 0f) return
        runCatching {
            val mp = MediaPlayer.create(appContext, track.resId) ?: return
            val g = effectiveBgmGain()
            mp.isLooping = true
            mp.setVolume(g, g)
            mp.start()
            mediaPlayer = mp
        }
    }

    fun setBgmVolume(volume: Float): Float {
        bgmVolume = volume.coerceIn(0f, 1f)
        if (bgmVolume > 0f && isBgmMuted) {
            isBgmMuted = false
            prefs.edit().putBoolean("bgm_muted", false).apply()
        }
        prefs.edit().putFloat("bgm_volume", bgmVolume).apply()
        val g = effectiveBgmGain()
        if (bgmVolume <= 0f) {
            pauseBgm()
        } else if (mediaPlayer != null) {
            runCatching {
                mediaPlayer?.setVolume(g, g)
                if (mediaPlayer?.isPlaying == false) mediaPlayer?.start()
            }
        } else {
            currentTrack?.let { playBgm(it) }
        }
        return bgmVolume
    }

    fun setSfxVolume(volume: Float): Float {
        sfxVolume = volume.coerceIn(0f, 1f)
        if (sfxVolume > 0f && isSfxMuted) {
            isSfxMuted = false
            prefs.edit().putBoolean("sfx_muted", false).apply()
        }
        prefs.edit().putFloat("sfx_volume", sfxVolume).apply()
        return sfxVolume
    }

    fun stopBgm() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun pauseBgm() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun resumeBgm() {
        if (isBgmMuted || bgmVolume <= 0f) return
        val track = currentTrack ?: return
        if (mediaPlayer != null) {
            val g = effectiveBgmGain()
            runCatching {
                mediaPlayer?.setVolume(g, g)
                mediaPlayer?.start()
            }
        } else {
            playBgm(track)
        }
    }

    fun toggleBgmMute(): Boolean {
        isBgmMuted = !isBgmMuted
        prefs.edit().putBoolean("bgm_muted", isBgmMuted).apply()
        if (isBgmMuted) {
            pauseBgm()
        } else {
            if (bgmVolume <= 0f) setBgmVolume(0.7f)
            currentTrack?.let { playBgm(it) }
        }
        return isBgmMuted
    }

    fun toggleSfxMute(): Boolean {
        isSfxMuted = !isSfxMuted
        prefs.edit().putBoolean("sfx_muted", isSfxMuted).apply()
        if (!isSfxMuted) {
            if (sfxVolume <= 0f) setSfxVolume(0.85f)
            playSfx(SfxType.CLICK)
        }
        return isSfxMuted
    }

    fun playSfx(type: SfxType) {
        if (isSfxMuted || sfxVolume <= 0f) return
        val soundId = sfxMap[type] ?: return
        val gain = (sfxVolume * 0.9f).coerceIn(0f, 1f)
        runCatching {
            soundPool.play(soundId, gain, gain, 1, 0, 1.0f)
        }
    }

    fun release() {
        stopBgm()
        runCatching { soundPool.release() }
    }
}
