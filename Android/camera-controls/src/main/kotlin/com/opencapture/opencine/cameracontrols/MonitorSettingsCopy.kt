package com.opencapture.opencine.cameracontrols

/** Operator help shared by the settings compositions (Swift `MonitorSettingsCopy`). */
public object MonitorSettingsCopy {
    /** The Feed Upscaler help on the Link tab's Processing card, in every app (A2-78). */
    public const val feedUpscaler: String =
        "监看画面如何放大填满面板。相机送出的像素远少于面板，因此总有环节在做放大。关闭为直接采样，快速为固定锐化内核，质量为系统空间放大器。\n\nAI 性质不同：它是机器学习模型，会推断相机并未拍到的细节。画面看起来最锐利，但添加的细微纹理是生成的（看似合理而非真实），可能呈现镜头并未记录的清晰度。关键对焦判断请用质量或快速，把 AI 仅视为观看辅助而非依据。\n\n仅显示本机支持的选项。"

    public const val keepScreenAwake: String =
        "应用处于活动状态时保持屏幕常亮。关闭则使用设备默认的自动锁屏。设备过热时系统仍可能调暗屏幕。"

    /** The REC border switch's help (Settings > Display). Swift `MonitorSettingsCopy.recordingBorder`. */
    public const val recordingBorder: String =
        "录制时在屏幕四周显示红色边框，隔场可见。仅显示。"

    /** The device battery switch's help (Settings > Display). Swift `MonitorSettingsCopy.deviceBattery`. */
    public const val deviceBattery: String =
        "在相机电量旁显示本机（手机 / 平板）电量，因为监看时系统状态栏被隐藏。关闭则只显示相机电量。"

    /**
     * Automatic reports, one disclosure on every platform (A2-37). It states what the shared
     * reporter sends: crashes and hangs, live-feed reports and session health counts, with no
     * images, footage or location.
     */
    public const val automaticReports: String =
        "可选：通过 Sentry 向 OpenCapture 发送崩溃、卡死、监看上报与会话健康计数。默认关闭。可随时关闭，不影响应用功能。上传在离开相机 Wi-Fi 后进行。自动上报不含任何图像，不含素材或 GPS 位置。Sentry 会收到连接 IP。详见下方上报隐私。"

    /**
     * Shown in place of the false colour and zebra settings while the camera has not named its colour
     * curve (product ruling 2026-10-16). Swift twin: `MonitorSettingsCopy.sourceCurveUnknown`.
     */
    public const val sourceCurveUnknown: String =
        "等待相机上报色彩曲线。收到后伪色、斑马线与 LUT 曝光会自行恢复。"

    /**
     * The reliability-report paragraph of every app's bundled privacy text, the same facts as the
     * websites: the random install identifier made on opt-in and deleted on opt-out, and the toggle's place.
     */
    public const val reliabilityReportsPrivacy: String =
        "Optional reliability reports\nWith your consent, configured builds send crash, hang, feed and failed-connection diagnostics (a closed failure class, never the error text), app/OS/device versions and session health counts through Sentry, with a random install identifier that is created when you opt in and deleted when you opt out. Automatic reports exclude all images. No footage, screenshots, raw camera packets or GPS location are included. Sentry receives the connection IP. Event storage uses Germany. Some provider processing may occur internationally.\nTurn reporting off in Operator Setup > System at any time without losing app features. This clears pending SDK uploads and deletes the install identifier, but does not delete reports already received. Contact us privately to request deletion. The website policy explains retention, transfers and your rights."
}
