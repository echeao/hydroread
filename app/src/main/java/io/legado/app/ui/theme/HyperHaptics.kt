package io.legado.app.ui.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * HyperOS 4 家族 X 轴线性马达分层触感反馈（内置全 Android API 版本守卫）。
 *
 * 按交互物理语义提供 6 档振感，低版本系统自动平滑降级，零异常、零权限依赖。
 */
object HyperHaptics {

    /** 常规按钮与键盘按键 */
    fun keyTap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    /** 周期切换、折叠展开、筛选胶囊、开关切换 */
    fun tick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Dock 滑跨 Tab、分段器切换、刻度吸附（API 34+ 专属 SEGMENT_TICK） */
    fun segmentTick(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }

    /** 下拉刷新达标、抽屉下拉关闭达标阈值（API 30+ 专属 GESTURE_START） */
    fun gestureThreshold(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.GESTURE_START
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }

    /** 勾选完成、保存成功、提交主操作（API 30+ 专属 CONFIRM） */
    fun confirm(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    /** 校验失败、越界操作（API 30+ 专属 REJECT） */
    fun reject(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }
}
