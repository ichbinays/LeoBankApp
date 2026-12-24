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

    private val _isLocked = MutableStateFlow(shouldLock())
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private var backgroundedAt = 0L
    private var externalFlowDeadline = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val inactivityLock = Runnable { lock() }

    private fun shouldLock(): Boolean {
        return sessionRepository.isLoggedIn() && sessionRepository.hasPin()
    }

    override fun onStop(owner: LifecycleOwner) {
        if (shouldLock()) {
            backgroundedAt = SystemClock.elapsedRealtime()
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        if (!shouldLock()) {
            _isLocked.value = false
            backgroundedAt = 0L
            externalFlowDeadline = 0L
            return
        }

        val now = SystemClock.elapsedRealtime()
        val inExternalFlow = externalFlowDeadline > 0L && now <= externalFlowDeadline
        val wasBackgroundedLongEnough = backgroundedAt > 0L && (now - backgroundedAt >= BACKGROUND_TIMEOUT_MS)

        if (!inExternalFlow || wasBackgroundedLongEnough) {
            lock()
        }
        backgroundedAt = 0L
    }

    fun markExternalFlow() {
        externalFlowDeadline = SystemClock.elapsedRealtime() + EXTERNAL_FLOW_GRACE_MS
    }

    fun onScreenOff() {
        if (shouldLock()) {
            lock()
        }
    }

    fun onUserInteraction() {
        handler.removeCallbacks(inactivityLock)
        if (shouldLock()) {
            if (!_isLocked.value) {
                handler.postDelayed(inactivityLock, INACTIVITY_TIMEOUT_MS)
            }
        } else {
            _isLocked.value = false
        }
    }

    fun lock() {
        if (shouldLock()) {
            _isLocked.value = true
        } else {
            _isLocked.value = false
        }
    }

    fun unlock() {
        externalFlowDeadline = 0L
        _isLocked.value = false
        onUserInteraction()
    }

    fun resetLockState() {
        externalFlowDeadline = 0L
        backgroundedAt = 0L
        _isLocked.value = false
        handler.removeCallbacks(inactivityLock)
    }

    private companion object {
        const val BACKGROUND_TIMEOUT_MS = 30_000L
        const val INACTIVITY_TIMEOUT_MS = 3 * 60_000L
        const val EXTERNAL_FLOW_GRACE_MS = 2 * 60_000L
    }
}
