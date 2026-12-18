package com.opencapture.opencine.cameracontrols

import android.content.Context
import com.opencapture.monitorui.MonitorLinkHealth
import com.opencapture.opencine.vocabulary.ConnectionPhase
import com.opencapture.opencine.vocabulary.LutLookResolver
import com.opencapture.opencine.vocabulary.MediaClipFormatting
import java.io.File
import java.util.Locale

/** Live link health for the settings link tile and the FPS chip. */
object OperatorLinkHealth {
    const val TARGET_FPS = 25.0

    fun bars(
        isLive: Boolean,
        videoPackets: Int,
        hasVideoFormat: Boolean,
        measuredFps: Double = -1.0,
    ): Int {
        if (!isLive) return 0
        if (measuredFps > 0.0) {
            val score = ((measuredFps / TARGET_FPS) * 100.0).coerceIn(0.0, 100.0)
            val rounded = kotlin.math.round(score).toInt()
            if (rounded <= 0) return 1
            return ((rounded + 24) / 25).coerceIn(1, 4)
        }
        return when {
            hasVideoFormat && videoPackets > 0 -> 4
            videoPackets >= 400 -> 4
            videoPackets >= 120 -> 3
            videoPackets >= 1 -> 2
            else -> 1
        }
    }

    fun score(bars: Int): Int = MonitorLinkHealth.score(bars)

    fun caption(isLive: Boolean, bars: Int): String {
        if (!isLive) return "无实时链路。"
        if (bars <= 0) return "等待链路建立…"
        return when (MonitorLinkHealth.band(score(bars))) {
            MonitorLinkHealth.Band.STABLE -> "链路良好 · 稳定"
            MonitorLinkHealth.Band.WATCH -> "链路有丢包 · 留意"
            MonitorLinkHealth.Band.POOR -> "链路较弱 · 较差"
        }
    }

    @Deprecated("Use MonitorLinkMeter.compactFPS")
    fun compactFps(incoming: String): String = MonitorLinkMeter.compactFPS(incoming)

    @Deprecated("Use MonitorLinkMeter.formatMeasuredFPS")
    fun formatMeasuredFps(fps: Double): String = MonitorLinkMeter.formatMeasuredFPS(fps)

    @Deprecated("Use MonitorLinkMeter.chipLabel")
    fun fpsChipLabel(isLive: Boolean, recovering: Boolean, measuredFps: Double,
        phase: ConnectionPhase): String {
        val label = MonitorLinkMeter.chipLabel(phase, recovering, false,
            MonitorLinkMeter.compactFPS(MonitorLinkMeter.formatMeasuredFPS(measuredFps)), measuredFps)
        return if (isLive && phase == ConnectionPhase.IDLE && !recovering && measuredFps <= 0.0) "LINK" else label
    }

    fun liveTileDetail(
        isLive: Boolean,
        cameraName: String,
        fpsLabel: String,
        phaseLabel: String,
    ): String = if (isLive) "$cameraName · BLE + Wi-Fi · $fpsLabel FPS" else phaseLabel
}

fun connectionPhaseLabel(phase: ConnectionPhase, failure: String?): String =
    when (phase) {
        ConnectionPhase.IDLE -> "空闲"
        ConnectionPhase.SCANNING -> "正在扫描相机…"
        ConnectionPhase.CONNECTING_GATT -> "正在连接（蓝牙）…"
        ConnectionPhase.PAIRING -> "配对中…"
        ConnectionPhase.AWAITING_APPROVAL -> "请在相机屏幕上确认"
        ConnectionPhase.READING_WIFI_CREDS -> "读取 Wi-Fi 凭据…"
        ConnectionPhase.JOINING_WIFI -> "正在加入相机 Wi-Fi…"
        ConnectionPhase.OPENING_DATALINK -> "正在打开数据链路…"
        ConnectionPhase.LIVE -> "已连接"
        ConnectionPhase.FAILED ->
            if (failure.isNullOrBlank()) "失败" else "失败：$failure"
    }

/** The assists a clean view can keep pinned, by stored key. */
enum class CleanPinTool(val key: String, val title: String) {
    LUT("LUT", "LUT"),
    PEAKING("PEAK", "峰值对焦"),
    FALSE_COLOR("FALSE", "伪色"),
    ZEBRA("ZEBRA", "斑马线"),
    WAVEFORM("WAVE", "波形图"),
    PARADE("PARADE", "分量示波器"),
    HISTOGRAM("HISTO", "直方图"),
    VECTORSCOPE("VECTOR", "矢量示波器"),
    TRAFFIC_LIGHTS("LIGHTS", "交通灯"),
    ND("ND", "ND 建议"),
    GUIDES("GUIDES", "参考线"),
    GRID("GRID", "网格"),
    CROSSHAIR("CROSS", "十字准线"),
    DESQUEEZE("DESQ", "宽银幕还原"),
    MIRROR("MIRROR", "镜像"),
    AUDIO("AUDIO", "音频电平"),
}

/** The cache size line: the shared decimal byte label, "Empty" for nothing cached. */
fun formatCacheSize(bytes: Long): String = if (bytes <= 0L) "空" else MediaClipFormatting.byteLabel(bytes)

fun formatAppVersion(versionName: String, versionCode: Long): String = "$versionName ($versionCode)"

/** The operator setup help copy both apps show; [appName] fills the lines that name the app. */
@Suppress("PropertyName")
open class OperatorHelpCopy(appName: String) {
    val CURRENT_TRANSPORT =
        "Pocket 通过蓝牙配对，随后用相机自身 Wi-Fi 传输 HEVC。本版本不含 USB-C、热点与 HDMI 采集。"
    val PHASE = "BLE → Wi-Fi → 数据链路握手当前所处阶段。"
    val CAMERA_WIFI =
        "本次会话加入的 SSID。密码保存在本机 Android 密钥库。"
    val SAVED_CAMERAS =
        "从首页列表配对。设置内不会发起新配对，配对在“你的相机”中完成。"
    val EDIT_VIEW = "打开监看界面，逐项查看可显示 / 隐藏的元素。"
    val FRAME_IO =
        "登录后从分享弹窗上传片段。Frame.io 需要联网，因此上传时手机会断开相机 Wi-Fi。"
    val RECORD_CONFIRMATION = "开始或停止录制前先确认，防止误触。"
    val SHOOTING_MODE =
        "在视频、照片及延时类模式间切换。相机会回传模式状态，因此机身本地改动也会同步显示。"
    val HAPTICS =
        "开关、设置与云台限位时的短促确认震动。连接的遥控器在停止时也会震动。"
    val JOYSTICK_SENSITIVITY =
        "摇杆行程对应云台移动幅度，含屏幕摇杆与连接的游戏遥控器。小行程慢速；满行程最快。4 为采集手感，5 更早达到全速，1 最慢。"
    val VIRTUAL_JOYSTICK_SIZE =
        "屏幕摇杆大小。默认为中。大更容易抓取；小保留更多画面。"
    val VIRTUAL_JOYSTICK_INVERT_PAN =
        "翻转屏幕摇杆左右。默认关闭。游戏遥控器不受影响。"
    val VIRTUAL_JOYSTICK_INVERT_TILT =
        "翻转屏幕摇杆上下。默认关闭。游戏遥控器不受影响。"
    val VIRTUAL_JOYSTICK_DEADZONE =
        "忽略中心附近的微小移动。默认 8%；调高可降低中心灵敏度。"
    val VIRTUAL_JOYSTICK_RESPONSE =
        "标准保留当前手感；线性响应均匀；精细让小位移更平缓。"
    val GIMBAL_JOYSTICK =
        "用哪个模拟摇杆控制左右与俯仰。默认左摇杆；另一摇杆不移动云台。"
    val GAMEPAD =
        "已连接的游戏遥控器。所选云台摇杆控制左右与俯仰。Cross/A 录制，Circle/B 回中，Square/X 旋转 180°，Triangle/Y 人脸追踪。L1/R1 快速缩放出 / 入，L2/R2 按住缩放（越深越快）。方向键上下调 ISO，左右调快门。拔线后摇杆回到静置；按住屏幕摇杆时以屏幕摇杆为准。"
    val KEEP_SCREEN_AWAKE =
        MonitorSettingsCopy.keepScreenAwake
    val HDR_DISPLAY =
        "户外面板亮度，并非调色。WAVE、HISTO、PARADE、VECTOR、斑马线与伪色读取的仍是解码后的相机信号，请以这些为准判断曝光，而非画面观感亮度。屏幕录制会回到普通 SDR 画面，避免文件被 HDR 提亮。这不是相机的 HDR/HLG 色彩模式。默认关闭。"
    val THEME = "炭黑现场监看风格，天蓝点缀，为现场低反光调校。"
    val SUPPORT = "连接、监看、控制与故障排查。"
    val REPORT = "在本项目的 GitHub 上打开公开 issue 表单。"
    val REPORT_PROBLEM =
        "说明发生的情况。技术细节默认不上传，除非你一并附上。最多可附三张照片。发送不会开启自动上报。"
    val RELIABILITY_REPORTS = MonitorSettingsCopy.automaticReports
    val RELIABILITY_UNAVAILABLE =
        "本版本无法发送自动上报。仍可分享或删除本机存储的上报。"
    val FEATURE = "在本项目的功能建议讨论中发起新想法。"
    val SOURCE =
        "在 GitHub 上查看 $appName 项目。若相机 Wi-Fi 是唯一网络，打开时可能会断开它。"
    val LINK_HEALTH = "当前相机链路健康度：指投递质量，而非无线电 RSSI。"
    val CLEAR_CACHE =
        "清除所有相机的缓存片段、缩略图与相机索引。相机重连时会重新加载素材库。"
    val LUT_LOOK = "调色在本机应用，相机上的文件不变。"
    val APP_VERSION = "来自原生项目元数据的当前 $appName 构建版本。"
    val LOCAL_CACHE = "本机上所有相机的缓存片段、缩略图与相机索引。"
    val CACHE_FULL_RESOLUTION =
        "打开片段时下载相机原始文件。关闭则仅保留 720p 代理以节省空间。分享需要原始文件，若未缓存请连接相机。"
    val FEED_UPSCALER = MonitorSettingsCopy.feedUpscaler
    val FALSE_COLOR_SCALE =
        "相机色彩模式自动选择 D-Log、D-Log2、Rec.709 或 HLG。" +
            "CineStop 以 18% 灰为中心绘制五档，经相机 Log 曲线读取：深绿 −2，黄绿 −1，18% 灰，浅粉 +1（肤色），柔黄 +2（肤色上限）。红色为裁切，紫色为压暗；其余暗部为平深灰，其余亮部为平浅灰。" +
            "Video 在亮度灰度上叠加视频级 IRE 条纹（绿 41–48，粉 61–70，红裁切）。IRE 在亮度灰度上绘制六个视频级区间：紫压暗、蓝近黑、绿 18% 灰、粉过一档、黄近裁切、红裁切。在 Log 下，Video 与 IRE 读取相机的 Rec.709 外观（709）或原始信号（LOG），在读取项中设置。Limits 仅绘制暗部与亮部警告，其余颜色不变。"
    val FALSE_COLOR_REFERENCE =
        "伪色开启时，在监看画面上显示精简色标。"
    val PEAKING_SENSITIVITY =
        "灵敏度越高，越能捕捉细边缘，但细节丰富的场景可能出现噪点。"
    val PEAKING_COLOR = "选择在典型场景下仍清晰可辨的边缘颜色。"
    val PEAKING_MONO_BACKGROUND =
        "峰值对焦开启时将画面转为黑白，突出边缘。LUT 保持选中。"
    val ZEBRA_UNITS =
        "在原生 0–255 编码值与 0–100 监看 IRE 标度之间切换。"
    val ZEBRA_HIGHLIGHT =
        "高光斑马线：在当前 Log 曲线补偿后，明亮细节接近裁切时发出警告。"
    val ZEBRA_MIDTONE =
        "中间调斑马线：为人脸或主体曝光提供经曲线补偿的参考带。"
    val WAVEFORM_BRIGHTNESS =
        "光线明亮、波形难以辨认时，提高波形迹线强度。"
    val PARADE_BRIGHTNESS = "通道分离不明显时，提高迹线强度。"
    val VECTORSCOPE_ZOOM =
        "仅放大色度迹线；网格保持原比例。矢量示波器经内置显示色调映射读取相机信号，无论当前 LUT 为何，色度始终有效。"
    val VECTORSCOPE_BRIGHTNESS =
        "色度曲线难以辨认时，提高迹线强度。"
    val TRAFFIC_LIGHTS_COMPENSATION =
        "通道指示灯亮起前的压暗 / 裁切宽容度档位。与直方图交通灯共用。"}

/**
 * The clip cache directories: the app's [mediaRoots] (per-camera folders, each keeping its `index.json`)
 * first, then the older flat caches.
 */
open class OperatorMediaCacheDirs(private val mediaRoots: (Context) -> List<File>) {
    fun candidates(context: Context): List<File> =
        mediaRoots(context) + listOf(
            File(context.filesDir, "media-cache"),
            File(context.cacheDir, "media-cache"),
        )

    fun existingDir(context: Context): File? = candidates(context).firstOrNull { it.isDirectory }

    fun byteCount(context: Context): Long {
        val dir = existingDir(context) ?: return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun clear(context: Context) {
        val mediaRoot = mediaRoots(context).firstOrNull { it.isDirectory }
        if (mediaRoot != null) {
            mediaRoot.listFiles()?.forEach { cameraDir ->
                if (!cameraDir.isDirectory) return@forEach
                cameraDir.listFiles()?.forEach { child ->
                    if (child.name != "index.json") child.deleteRecursively()
                }
            }
            return
        }
        existingDir(context)?.listFiles()?.forEach { it.deleteRecursively() }
    }
}

fun lutLookLabel(
    selection: String,
    enabled: Boolean = true,
    colorMode: Int = -1,
    profile: com.opencapture.opencine.vocabulary.CameraLUTProfile? = null,
): String {
    val source =
        LutLookResolver.resolve(
            selection = selection,
            lutOn = true,
            colorMode = colorMode,
            profile = profile,
        )
    return LutLookResolver.statusLabel(enabled, selection, source)
}
