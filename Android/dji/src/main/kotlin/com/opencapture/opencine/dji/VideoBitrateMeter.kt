package com.opencapture.opencine.dji

import android.os.SystemClock
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicLong

/**
 * Sliding-window video arrival bitrate over the UDP datagrams the datalink receives.
 *
 * The receive loop calls [record] for every accepted video datagram; the HUD reads [bps] on the
 * main thread. The window defaults to 2.5 s so a single burst does not read as a sharp spike and
 * a briefly dropped packet still averages against the retained samples.
 */
internal class VideoBitrateMeter(private val windowMs: Long = 2_500L) {
    private class Sample(val atMs: Long, val bytes: Int)

    private val samples = ConcurrentLinkedQueue<Sample>()
    private val windowBytes = AtomicLong(0)

    fun record(bytes: Int) {
        if (bytes <= 0) return
        samples.add(Sample(SystemClock.elapsedRealtime(), bytes))
        windowBytes.addAndGet(bytes.toLong())
        evict(SystemClock.elapsedRealtime())
    }

    private fun evict(now: Long) {
        val cutoff = now - windowMs
        while (true) {
            val oldest = samples.peek() ?: break
            if (oldest.atMs >= cutoff) break
            if (samples.poll() != null) windowBytes.addAndGet(-oldest.bytes.toLong())
        }
    }

    /** Arrival bitrate over the retained window, in bits per second; 0 when no recent video arrived. */
    val bps: Int
        get() {
            val now = SystemClock.elapsedRealtime()
            evict(now)
            val oldest = samples.peek()?.atMs ?: return 0
            // Avoid dividing over a sub-second span right after start, which would overstate a burst.
            val spanMs = (now - oldest).coerceAtLeast(1_000L)
            val bytes = windowBytes.get()
            if (bytes <= 0) return 0
            return (bytes * 8.0 / (spanMs / 1_000.0)).toInt()
        }

    fun reset() {
        samples.clear()
        windowBytes.set(0)
    }
}
