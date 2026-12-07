@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package com.xiaoban.campus.ui

import android.view.ViewGroup
import android.widget.NumberPicker
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.util.Locale

@Composable
internal fun rememberPublishClock(): LocalDateTime {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { now = LocalDateTime.now(); delay(1000) } }
    return now
}

@Composable
fun DateTimePickerField(value: String, onChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, period: Boolean = false, compact: Boolean = false,
    minimum: LocalDateTime? = null, maximum: LocalDateTime? = null,
    enabled: Boolean = true, unavailableHint: String = "请先选择前一项时间", optional: Boolean = false,
    ruleHint: String = "只能选择未来的时间") {
    val focus = LocalFocusManager.current
    val configuration = LocalConfiguration.current
    val keyboard = LocalSoftwareKeyboardController.current
    var open by rememberSaveable { mutableStateOf(false) }
    var selection by rememberSaveable { mutableStateOf("") }
    var startValue by rememberSaveable { mutableStateOf("") }
    var endStep by rememberSaveable { mutableStateOf(false) }
    Box(modifier.semantics { contentDescription = label }.clickable(enabled = enabled) {
        focus.clearFocus(force = true)
        keyboard?.hide()
        selection = (PublishTimeRules.parse(value.take(16)) ?: LocalDateTime.now().plusHours(1)).toString()
        startValue = ""
        endStep = false
        open = true
    }) {
        val placeholder = if (enabled) "选择日期和时间" else unavailableHint
        if (compact) Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).background(Canvas, RoundedCornerShape(10.dp))
            .border(1.dp, Line, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(ReferenceIcons.Calendar, null, tint = if (enabled) TealDark else Muted, modifier = Modifier.size(20.dp))
            Text(value.ifBlank { placeholder }, style = MaterialTheme.typography.bodySmall, color = if (value.isBlank()) Muted else Ink)
        } else OutlinedTextField(value, {}, Modifier.fillMaxWidth(), readOnly = true, enabled = false,
            label = { Text(label) }, placeholder = { Text(placeholder) }, leadingIcon = { Icon(ReferenceIcons.Calendar, null) },
            shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Ink,
                disabledBorderColor = Line, disabledLabelColor = Muted, disabledPlaceholderColor = Muted, disabledLeadingIconColor = TealDark))
    }
    if (open) {
        val now = rememberPublishClock()
        fun currentWindow(at: LocalDateTime): MinuteWindow? {
            if (!enabled) return null
            val start = startValue.takeIf { it.isNotEmpty() }?.let(LocalDateTime::parse)
            if (endStep && start != null && start <= PublishTimeRules.nextMinute(at)) return null
            return if (endStep && start != null) PublishTimeRules.window(at, start.plusMinutes(1), start.toLocalDate().atTime(23, 59))
            else PublishTimeRules.window(at, minimum, maximum, activityStart = period)
        }
        val window = currentWindow(now)
        val selected = window?.clamp(LocalDateTime.parse(selection))
        LaunchedEffect(selected) { if (selected != null && selected.toString() != selection) selection = selected.toString() }
        val heading = if (endStep) "选择同日结束时间" else if (period) "选择开始时间" else label
        Dialog(onDismissRequest = { open = false }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
            BoxWithConstraints(Modifier.fillMaxWidth()
                .heightIn(max = (configuration.screenHeightDp - 64).coerceAtLeast(160).dp)
                .safeDrawingPadding().padding(12.dp)) {
                val wide = maxWidth >= 580.dp && maxHeight < 520.dp
                Surface(Modifier.widthIn(max = if (wide) 760.dp else 520.dp).fillMaxWidth().align(Alignment.Center),
                    shape = RoundedCornerShape(24.dp), color = TealPale) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleLarge, color = TealDark)
                        Text(if (endStep) "结束须晚于开始，且在同一天" else ruleHint, style = MaterialTheme.typography.bodySmall, color = Muted)
                        if (selected != null) {
                            Text(selected.format(PublishTimeRules.format), style = MaterialTheme.typography.titleMedium, color = Ink)
                            val change: (LocalDateTime) -> Unit = { selection = window.clamp(it).toString() }
                            if (wide) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                if (!endStep) DateWheels(selected, window, Modifier.weight(3f), change)
                                ClockWheels(selected, window, Modifier.weight(2f), change)
                            } else {
                                if (!endStep) DateWheels(selected, window, Modifier.fillMaxWidth(), change)
                                ClockWheels(selected, window, Modifier.fillMaxWidth(), change)
                            }
                        } else Text("当前没有可选时间，请返回重新选择前一项时间。", color = MaterialTheme.colorScheme.error)
                      }
                      FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            if (optional) TextButton(onClick = { onChange(""); open = false }) { Text("清空") }
                            if (endStep) TextButton(onClick = { selection = startValue; endStep = false }) { Text("上一步") }
                            TextButton(onClick = { open = false }) { Text("取消") }
                            TextButton(enabled = selected != null, onClick = {
                                val fresh = currentWindow(LocalDateTime.now())
                                val chosen = selected ?: return@TextButton
                                if (fresh == null || fresh.clamp(chosen) != chosen) {
                                    fresh?.let { selection = it.clamp(chosen).toString() }
                                    return@TextButton
                                }
                                if (period && !endStep) {
                                    startValue = chosen.toString()
                                    val oldEnd = PublishTimeRules.period(value)?.second
                                    selection = (oldEnd?.takeIf { it.toLocalDate() == chosen.toLocalDate() && it > chosen }
                                        ?: minOf(chosen.plusHours(2), chosen.toLocalDate().atTime(23, 59))).toString()
                                    endStep = true
                                } else {
                                    onChange(if (period) "${LocalDateTime.parse(startValue).format(PublishTimeRules.format)}-${chosen.toLocalTime()}"
                                        else chosen.format(PublishTimeRules.format))
                                    open = false
                                }
                            }) { Text(if (period && !endStep) "下一步" else "完成") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateWheels(value: LocalDateTime, range: MinuteWindow, modifier: Modifier, change: (LocalDateTime) -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Wheel("年", range.years(), value.year, Modifier.weight(1.4f)) { change(value.withYear(it)) }
        Wheel("月", range.months(value), value.monthValue, Modifier.weight(1f)) { change(value.withMonth(it)) }
        Wheel("日", range.days(value), value.dayOfMonth, Modifier.weight(1f)) { change(value.withDayOfMonth(it)) }
    }
}

@Composable
private fun ClockWheels(value: LocalDateTime, range: MinuteWindow, modifier: Modifier, change: (LocalDateTime) -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Wheel("时", range.hours(value), value.hour, Modifier.weight(1f)) { change(value.withHour(it)) }
        Wheel("分", range.minutes(value), value.minute, Modifier.weight(1f)) { change(value.withMinute(it)) }
    }
}

@Composable
private fun Wheel(label: String, range: IntRange, value: Int, modifier: Modifier, change: (Int) -> Unit) {
    val density = LocalDensity.current
    Column(modifier.semantics { contentDescription = "$label，当前$value，可选${range.first}至${range.last}" }, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TealDark)
        AndroidView(modifier = Modifier.fillMaxWidth().height((112 * density.fontScale.coerceAtLeast(1f)).dp), factory = { context ->
            ScrollNumberPicker(context).apply {
                descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                wrapSelectorWheel = false
            }
        }, update = { picker ->
            picker.setOnValueChangedListener(null)
            if (picker.tag != range) {
                picker.displayedValues = null
                picker.minValue = 0
                picker.maxValue = range.last - range.first
                picker.displayedValues = range.map { if (label == "年") it.toString() else String.format(Locale.ROOT, "%02d", it) }.toTypedArray()
                picker.tag = range
            }
            val index = value - range.first
            if (picker.value != index) picker.value = index
            picker.wrapSelectorWheel = false
            if (android.os.Build.VERSION.SDK_INT >= 29) picker.textSize = (if (label == "年") 16 else 20) * density.density * density.fontScale
            picker.contentDescription = "$label，当前$value，可选${range.first}至${range.last}"
            picker.setOnValueChangedListener { _, _, new -> change(range.first + new) }
        })
    }
}

private class ScrollNumberPicker(context: android.content.Context) :
    NumberPicker(android.view.ContextThemeWrapper(context, android.R.style.Theme_Material_Light_NoActionBar)) {
    override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean {
        parent?.requestDisallowInterceptTouchEvent(event.actionMasked != android.view.MotionEvent.ACTION_UP &&
            event.actionMasked != android.view.MotionEvent.ACTION_CANCEL)
        return super.dispatchTouchEvent(event)
    }
}
