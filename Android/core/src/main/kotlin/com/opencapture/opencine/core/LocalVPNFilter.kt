package com.opencapture.opencine.core

/**
 * Local VPN / ad-blocker filters (AdGuard, Blokada, RethinkDNS) capture the
 * camera UDP datalink. `bindProcessToNetwork` cannot bypass a VpnService
 * that did not call `allowBypass()`. Swift `LocalVPNFilter` twin: copy and
 * live-wait policy (#239). The platform module's `LocalVPNProbe` detects the tunnel.
 */
public object LocalVPNFilter {
    public const val LIVE_HINT_DELAY_SECONDS: Double = 8.0
    public const val LIVE_HINT_DELAY_MS: Long = 8_000L

    public const val WIZARD_BANNER: String =
        "请暂停 VPN 与广告拦截，或将本应用加入排除名单，否则可能拦截相机实时画面。"

    public const val LIVE_HINT: String =
        "VPN 或广告拦截可能正在拦截实时画面，请暂停或将本应用加入排除名单后重试。"

    public const val JOIN_WIFI_PHONE_STEP: String = "请暂停 VPN 与广告拦截，或将本应用加入排除名单"

    public fun shouldHintOnLiveWait(
        vpnActive: Boolean,
        hadVideo: Boolean,
        secondsWithoutVideo: Double,
    ): Boolean = vpnActive && !hadVideo && secondsWithoutVideo >= LIVE_HINT_DELAY_SECONDS
}
