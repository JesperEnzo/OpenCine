package com.opencapture.opencine.appkit

import androidx.compose.runtime.Composable
import com.opencapture.monitorui.MonitorAssistTool
import com.opencapture.monitorui.settings.MonitorDisplaySectionStyle
import com.opencapture.monitorui.settings.MonitorDisplaySections
import com.opencapture.monitorui.settings.MonitorDisplayToggle
import com.opencapture.monitorui.settings.MonitorDisplaySection as DisplaySection

/** Common display composition over existing, app-namespaced preference values, one section per
 * DISP mode the source offers. [focusAccessory]: the host composes an on-picture focus accessory, so its
 * Focus Panel row shows; without one the row never appears, whatever [available] holds. */
@Composable
public fun MonitorOperatorDisplaySections(
    modes: List<MonitorDisplayMode>,
    chrome: (MonitorDisplayMode) -> MonitorDisplayChrome,
    assist: MonitorAssistState,
    onChange: (MonitorDisplayMode, MonitorDisplayChrome) -> Unit,
    available: Set<MonitorDisplaySection> = MonitorDisplaySection.entries.toSet(),
    pinnable: Set<MonitorAssistTool> = assist.cleanPinTools,
    onPinsChanged: ((Set<MonitorAssistTool>) -> Unit)? = null,
    edit: ((MonitorDisplayMode) -> Unit)? = null,
    feedback: () -> Unit = {},
    focusAccessory: Boolean = false,
): Unit {
    val order = listOf(MonitorDisplaySection.STATUS_BAR, MonitorDisplaySection.TOOL_BAR,
        MonitorDisplaySection.CAMERA_VALUES, MonitorDisplaySection.LOCK_BUTTON, MonitorDisplaySection.BATTERIES,
        MonitorDisplaySection.REC_READOUT, MonitorDisplaySection.TIMECODE, MonitorDisplaySection.FORMAT,
        MonitorDisplaySection.CODEC, MonitorDisplaySection.COLOR, MonitorDisplaySection.STORAGE, MonitorDisplaySection.FPS,
        MonitorDisplaySection.RAIL_RECORD, MonitorDisplaySection.RAIL_MEDIA, MonitorDisplaySection.RAIL_SETTINGS,
        MonitorDisplaySection.ZOOM_CHIP, MonitorDisplaySection.GIMBAL_STICK, MonitorDisplaySection.FOCUS_BOX,
        MonitorDisplaySection.FOCUS_ACCESSORY)
    val offered = if (focusAccessory) available + MonitorDisplaySection.FOCUS_ACCESSORY
        else available - MonitorDisplaySection.FOCUS_ACCESSORY
    MonitorDisplaySections(modes.map { mode ->
        val value = chrome(mode)
        DisplaySection(id = mode.name, title = mode.settingsTitle, caption = mode.settingsCaption,
            reset = {
                feedback()
                onChange(mode, MonitorDisplayChrome.defaults(mode))
            }, editHint = "直接在监看画面上排布各工具条、读数与按钮。",
            edit = edit?.let { action -> { action(mode) } },
            unavailableEditHelp = "连接相机后可在监看画面上排布。",
            visibility = order.filter { it in offered && MonitorDisplayChrome.isConfigurable(it, mode) }.map { section ->
                MonitorDisplayToggle(id = mode.name + "." + section.name,
                    title = if (section == MonitorDisplaySection.FOCUS_BOX) "对焦框" else section.title,
                    isOn = value.isVisible(section), help = displayHelp(section)) {
                    feedback(); onChange(mode, value.toggling(section))
                }
            }, pinsTitle = "纯净视图中保持开启的辅助工具",
            pins = if (mode != MonitorDisplayMode.CLEAN) emptyList() else assist.cleanPinTools.filter { it in pinnable }.map { tool ->
                MonitorDisplayToggle(id = "clean.pin." + tool.name, title = tool.title,
                    isOn = tool in assist.pinned, accessibilityLabel = "Keep ${tool.title} in clean view") {
                    feedback()
                    if (onPinsChanged == null) assist.togglePin(tool)
                    else {
                        val next = if (tool in assist.pinned) assist.pinned - tool else assist.pinned + tool
                        assist.pinned = next; onPinsChanged(next)
                    }
                }
            }, style = MonitorDisplaySectionStyle.CONTROLS)
    })
}

private fun displayHelp(section: MonitorDisplaySection): String = when (section) {
    MonitorDisplaySection.STATUS_BAR -> "顶部的 REC、时间码、分辨率与 FPS。"
    MonitorDisplaySection.TOOL_BAR -> "画面下方的辅助工具条。"
    MonitorDisplaySection.CAMERA_VALUES -> "ISO、快门、白平衡等拍摄参数条。"
    MonitorDisplaySection.LOCK_BUTTON -> "侧栏锁定按钮，界面锁定后仍可重新挂载。"
    MonitorDisplaySection.BATTERIES -> "手机与相机电量簇。"
    MonitorDisplaySection.REC_READOUT -> "状态栏上的待机/录制标识。"
    MonitorDisplaySection.TIMECODE -> "状态栏上的运行时间码。"
    MonitorDisplaySection.FORMAT -> "录制分辨率与帧率。"
    MonitorDisplaySection.CODEC -> "状态栏上的编码格式标识。"
    MonitorDisplaySection.COLOR -> "状态栏上的色彩模式标识。"
    MonitorDisplaySection.STORAGE -> "状态栏上的剩余媒体时长。"
    MonitorDisplaySection.FPS -> "实时画面帧率与链路条。"
    MonitorDisplaySection.RAIL_RECORD -> "侧栏录制指示灯，录制中保持可用。"
    MonitorDisplaySection.RAIL_MEDIA -> "侧栏媒体按钮。"
    MonitorDisplaySection.RAIL_SETTINGS -> "侧栏设置按钮，随时可退出。"
    MonitorDisplaySection.ZOOM_CHIP -> "画面上的实时变焦倍率。"
    MonitorDisplaySection.GIMBAL_STICK -> "画面上的虚拟摇杆。"
    MonitorDisplaySection.FOCUS_BOX -> "画面上的对焦与人脸跟踪框。"
    MonitorDisplaySection.FOCUS_ACCESSORY ->
        "画面上的对焦设置与控制。录制中的运镜会在所有视图保留停止与暂停。"
}
