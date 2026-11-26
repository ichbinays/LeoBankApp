package com.example.leobank.util

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.leobank.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLockManager @Inject constructor(
    private val sessionRepository: SessionRepository
) : DefaultLifecycleObserver {

    private val _isLocked = MutableStateFlow(true)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private var backgroundedAt = 0L
    private var externalFlowDeadline = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val inactivityLock = Runnable { lock() }

    override fun onStop(owner: LifecycleOwner) {
        backgroundedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart(owner: LifecycleOwner) {
        val now = SystemClock.elapsedRealtime()
        if (backgroundedAt == 0L) return

        val inExternalFlow = now <= externalFlowDeadline
        val awayTooLong = now - backgroundedAt >= BACKGROUND_TIMEOUT_MS

        if (!inExternalFlow && awayTooLong) {
            lock()
        }
        backgroundedAt = 0L
    }

    fun markExternalFlow() {
        externalFlowDeadline = SystemClock.elapsedRealtime() + EXTERNAL_FLOW_GRACE_MS
    }

    fun onScreenOff() = lock()

    fun onUserInteraction() {
        handler.removeCallbacks(inactivityLock)
        if (!_isLocked.value) {
            handler.postDelayed(inactivityLock, INACTIVITY_TIMEOUT_MS)
        }
    }

    fun lock() {
        if (sessionRepository.isLoggedIn() && sessionRepository.hasPin()) {
            _isLocked.value = true
        }
    }

    fun unlock() {
        _isLocked.value = false
        onUserInteraction()
    }

    fun resetLockState() {
        _isLocked.value = false
        handler.removeCallbacks(inactivityLock)
    }

    private companion object {
        const val BACKGROUND_TIMEOUT_MS = 30_000L
        const val INACTIVITY_TIMEOUT_MS = 3 * 60_000L
        const val EXTERNAL_FLOW_GRACE_MS = 2 * 60_000L
    }
}
