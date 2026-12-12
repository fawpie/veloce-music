package com.metrolist.shared.ui.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object VeloceAudioEnergy {
    private val _bass = MutableStateFlow(0f)
    val bass: StateFlow<Float> = _bass.asStateFlow()

    private val _mid = MutableStateFlow(0f)
    val mid: StateFlow<Float> = _mid.asStateFlow()

    private val _treble = MutableStateFlow(0f)
    val treble: StateFlow<Float> = _treble.asStateFlow()

    private val _energy = MutableStateFlow(0f)
    val energy: StateFlow<Float> = _energy.asStateFlow()

    fun update(bass: Float, mid: Float, treble: Float) {
        val b = bass.coerceIn(0f, 1f)
        val m = mid.coerceIn(0f, 1f)
        val t = treble.coerceIn(0f, 1f)
        _bass.value = b
        _mid.value = m
        _treble.value = t
        _energy.value = (b * 0.50f + m * 0.30f + t * 0.20f).coerceIn(0f, 1f)
    }

    fun reset() {
        _bass.value = 0f
        _mid.value = 0f
        _treble.value = 0f
        _energy.value = 0f
    }
}
