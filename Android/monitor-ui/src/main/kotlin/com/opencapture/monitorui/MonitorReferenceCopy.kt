package com.opencapture.monitorui

import kotlin.math.roundToInt

/**
 * What the live Reference tool says to the operator and to assistive technologies: its tray chip,
 * its inspector, the replacement confirmation, the failure notice and the split divider.
 *
 * The Compose twin of `MonitorReferenceCopy` (`Sources/MonitorPresentation/MonitorReferenceCopy.swift`).
 * `Fixtures/reference-copy.tsv` lists every string and both platforms' tests read it
 * (`MonitorReferenceCopyVectorTests`, `MonitorReferenceCopyVectorTest`). The paused-clip action in
 * Playback speaks through [MonitorPlaybackCopy].
 */
object MonitorReferenceCopy {
    // Tray chip and inspector.
    const val TITLE = "参考图"
    const val CHIP_LABEL = "REF"
    const val SAVED_REFERENCE = "已保存参考图"
    const val NO_REFERENCE = "未保存参考图"
    const val NO_REFERENCE_HINT = "保存一帧实时画面，或从回放使用暂停帧。"
    const val SAVE_LIVE_FRAME = "保存实时帧"
    const val REPLACE_REFERENCE = "替换参考图"
    const val SHOW_REFERENCE = "显示参考图"
    const val MODE = "模式"
    const val BLEND = "叠加"
    const val SPLIT = "分屏"
    /** The A/B mode: the reference and the live picture take turns (issue #466). */
    const val BLINK = "交替"
    const val BLINK_INTERVAL = "交替间隔"
    const val SIDE = "参考图位置"
    const val LEFT = "左"
    const val RIGHT = "右"
    const val OPACITY = "不透明度"
    const val FRAMING_DIFFERS =
        "参考图画幅不一致。请匹配源画幅与宽银幕还原，或替换参考图。"
    const val WAITING_FOR_PICTURE = "等待实时画面"

    // Replacement confirmation and the failure notice, shared with the Playback action.
    const val REPLACE_TITLE = "替换参考图？"
    const val REPLACE_CONFIRM = "替换"
    const val CANCEL = "取消"
    const val UNAVAILABLE_TITLE = "参考图不可用"
    const val UNAVAILABLE_LIVE = "请等待新的实时画面后重试。"
    const val UNAVAILABLE_PLAYBACK = "请等待暂停帧后重试。"
    const val OK = "确定"

    // The capture action's state, read after its label.
    const val SAVING = "正在保存参考图"
    const val SAVED = "参考图已保存"
    const val EMPTY = "未保存参考图"

    // Split divider.
    const val DIVIDER = "参考图分割线"

    /** The divider's value: the reference side's share of the picture, in whole percent. */
    fun dividerValue(fraction: Double): String {
        val clamped = if (fraction.isFinite()) fraction.coerceIn(0.0, 1.0) else 0.5
        return "${(clamped * 100).roundToInt()}%"
    }

    /** The blink interval's value, in seconds to a tenth ("1.0 s"). */
    fun intervalValue(seconds: Double): String =
        String.format(java.util.Locale.ROOT, "%.1f s", MonitorReferenceBlink.clamped(seconds))

    /** The capture action's state value. */
    fun state(saving: Boolean, hasReference: Boolean): String =
        if (saving) SAVING else if (hasReference) SAVED else EMPTY
}
