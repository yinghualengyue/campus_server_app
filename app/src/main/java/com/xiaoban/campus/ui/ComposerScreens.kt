@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun ActivityComposerScreen(
    padding: PaddingValues,
    onBack: () -> Unit,
    onSubmit: (title: String, description: String, category: String, eventTime: String, location: String, maxMembers: Int, deadline: String, requirement: String) -> Unit,configuredCategories:List<Pair<String,String>>?=null
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var eventTime by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var maxMembers by rememberSaveable { mutableStateOf("4") }
    var deadline by rememberSaveable { mutableStateOf("") }
    var requirement by rememberSaveable { mutableStateOf("") }
    var timeNotice by rememberSaveable { mutableStateOf("") }
    val now = rememberPublishClock()
    val activityStart = PublishTimeRules.period(eventTime)?.first
    val timeValid = PublishTimeRules.activityValid(eventTime, deadline, now)
    val categories = configuredCategories?.map{it.second} ?: listOf("学习自习", "运动健身", "竞赛组队", "游戏娱乐", "探店出行")

    ComposerPage(padding, "找搭子", "找到同频伙伴，让校园生活更精彩", onBack, "发布搭子活动", {
        onSubmit(title.trim(), description.trim(), (configuredCategories?.getOrNull(categoryIndex)?.first ?: categories.getOrNull(categoryIndex).orEmpty()), eventTime.trim(), location.trim(), maxMembers.toIntOrNull() ?: 0, deadline.trim(), requirement.trim())
    }, submitEnabled = timeValid) {
        FormRow("活动标题") { FormInput(title, { if (it.length <= 30) title = it }, "例如：周三晚羽毛球", it) }
        FormRow("活动类型") { ChoiceRow(categories, categoryIndex, it) { categoryIndex = it } }
        FormRow("活动介绍") { FormInput(description, { if (it.length <= 500) description = it }, "介绍内容、费用与注意事项", it, minLines = 3) }
        FormRow("活动时间") { DateTimePickerField(eventTime, { chosen ->
            eventTime = chosen
            val start = PublishTimeRules.period(chosen)?.first
            val cutoff = PublishTimeRules.parse(deadline)
            if (cutoff != null && (start == null || cutoff >= start || cutoff <= java.time.LocalDateTime.now())) {
                deadline = ""; timeNotice = "活动时间已变更，请重新选择报名截止时间"
            } else timeNotice = ""
        }, "活动时间", it, period = true, compact = true, ruleHint = "先选开始，再选同日结束；报名截止须早于开始") }
        FormRow("公开地点") { FormInput(location, { location = it }, "例如：东校区体育馆", it) }
        FormRow("总人数") { CountInput(maxMembers, { maxMembers = it }, 99, 2, it) }
        Text("总人数包含发起人", Modifier.align(Alignment.End), style = MaterialTheme.typography.bodySmall)
        FormRow("报名截止") { DateTimePickerField(deadline, { deadline = it; timeNotice = "" }, "报名截止", it, compact = true,
            maximum = activityStart?.minusMinutes(1), enabled = activityStart != null,
            unavailableHint = "先选择活动时间", ruleHint = "须晚于当前时间，且早于活动开始") }
        if (timeNotice.isNotBlank()) Text(timeNotice, color = TealDark, style = MaterialTheme.typography.bodySmall)
        if (eventTime.isNotBlank() && activityStart != null && activityStart <= PublishTimeRules.nextMinute(now))
            Text("活动时间已临近或过期，请重新选择", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        else if (deadline.isNotBlank() && !timeValid)
            Text("报名截止时间已过期，请重新选择", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        FormRow("参与要求") { FormInput(requirement, { requirement = it }, "例如：不限水平，自带球拍", it) }
        SafePublishHint("报名通过前隐藏联系方式；活动发起后可在“我的发布”中管理成员。")
    }
}

@Composable
fun HelpComposerScreen(
    padding: PaddingValues,
    onBack: () -> Unit,
    onSubmit: (title: String, description: String, category: String, expectedTime: String, location: String, points: Int, returnTime: String,completeTime:String,returnDue:String) -> Unit,configuredCategories:List<Pair<String,String>>?=null
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var expectedTime by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var points by rememberSaveable { mutableStateOf("0") }
    var completeTime by rememberSaveable {mutableStateOf("")}
    var returnDue by rememberSaveable {mutableStateOf("")}
    var returnTime by rememberSaveable { mutableStateOf("") }
    var timeNotice by rememberSaveable { mutableStateOf("") }
    val now = rememberPublishClock()
    val cutoff = PublishTimeRules.parse(expectedTime)
    val completion = PublishTimeRules.parse(completeTime)
    val cutoffValid = cutoff != null && cutoff > now
    val completionValid = cutoffValid && completion != null && completion >= cutoff
    val timeValid = PublishTimeRules.helpValid(expectedTime, completeTime, returnDue, now)
    val categories = configuredCategories?.map{it.second} ?: listOf("临时借物", "代取代办", "学习答疑", "校园指路", "其他互助")

    ComposerPage(padding, "校园互助", "一点善意，让校园更温暖", onBack, "发布互助需求", {
        onSubmit(title.trim(), description.trim(), (configuredCategories?.getOrNull(categoryIndex)?.first ?: categories.getOrNull(categoryIndex).orEmpty()), expectedTime.trim(), location.trim(), points.toIntOrNull() ?: 0, returnTime.trim(),completeTime.trim(),returnDue.trim())
    }, submitEnabled = timeValid) {
        FormRow("需求标题") { FormInput(title, { if (it.length <= 30) title = it }, "例如：急借一把雨伞", it) }
        FormRow("互助类型") { ChoiceRow(categories, categoryIndex, it) { categoryIndex = it } }
        FormRow("需求说明") { FormInput(description, { if (it.length <= 500) description = it }, "说明物品、任务要求和完成标准", it, minLines = 3) }
        FormRow("接取截止") { DateTimePickerField(expectedTime, { chosen ->
            expectedTime = chosen
            val first = PublishTimeRules.parse(chosen)!!
            if (completion != null && completion < first) {
                completeTime = ""; returnDue = ""; timeNotice = "接取截止已变更，请重新选择完成时间及可选归还时间"
            } else timeNotice = ""
        }, "接取截止时间", it, compact = true) }
        FormRow("期望完成") { DateTimePickerField(completeTime, { chosen ->
            completeTime = chosen
            val last = PublishTimeRules.parse(returnDue)
            if (last != null && last < PublishTimeRules.parse(chosen)!!) {
                returnDue = ""; timeNotice = "完成时间已变更，请重新选择可选归还时间"
            } else timeNotice = ""
        }, "期望完成时间", it, compact = true, minimum = cutoff, enabled = cutoffValid,
            unavailableHint = "先选择有效的接取截止", ruleHint = "不能早于接取截止时间") }
        FormRow("独立归还") { DateTimePickerField(returnDue, { returnDue = it; timeNotice = "" }, "归还时间（可选）", it,
            compact = true, minimum = completion, enabled = completionValid, optional = true,
            unavailableHint = "先选择有效的期望完成", ruleHint = "可不填；填写时不能早于期望完成时间") }
        if (timeNotice.isNotBlank()) Text(timeNotice, color = TealDark, style = MaterialTheme.typography.bodySmall)
        if (expectedTime.isNotBlank() && !cutoffValid)
            Text("接取截止时间已过期，请重新选择", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        FormRow("公开区域") { FormInput(location, { location = it }, "只填写公共区域", it) }
        FormRow("感谢积分") { CountInput(points, { points = it }, 9999, 0, it) }
        FormRow("完成约定") { FormInput(returnTime, { returnTime = it }, "例如：今晚21点前", it) }
        Text("发布时冻结奖励积分，确认完成后结算。积分不可兑换现金。", style = MaterialTheme.typography.bodySmall)
        SafePublishHint("具体交接地点和联系方式仅在双方建立互助关系后可见。")
    }
}

@Composable
fun SearchScreen(
    padding: PaddingValues,
    posts: List<Post>,
    activities: List<PartnerActivity>,
    helpTasks: List<HelpTask>,
    onBack: () -> Unit,
    onPost: (Long) -> Unit,
    onActivity: (Long) -> Unit,
    onHelp: (Long) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    fun String.matchesQuery() = query.isBlank() || contains(query.trim(), ignoreCase = true)
    val visiblePosts = posts.filter { it.title.matchesQuery() || it.body.matchesQuery() || it.category.matchesQuery() }
    val visibleActivities = activities.filter { it.title.matchesQuery() || it.description.matchesQuery() || it.location.matchesQuery() }
    val visibleHelp = helpTasks.filter { it.title.matchesQuery() || it.description.matchesQuery() || it.location.matchesQuery() }

    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        CampusSearchHeader(query,{query=it},onBack)
        Row(Modifier.fillMaxWidth()){listOf("全部","帖子","搭子","互助").forEachIndexed{i,name->LineTab(name,tab==i,Modifier.weight(1f)){tab=i}}}
        Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=10.dp)){Pill("本校公开内容");Spacer(Modifier.weight(1f));Text("共 ${visiblePosts.size+visibleActivities.size+visibleHelp.size} 条结果",style=MaterialTheme.typography.bodySmall)}
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            if(tab in listOf(0,1))items(visiblePosts,key={"POST-${it.id}"}){SearchResultCard(it.title,it.body,it.author,"POST",{onPost(it.id)},post=it)}
            if(tab in listOf(0,2))items(visibleActivities,key={"ACTIVITY-${it.id}"}){SearchResultCard(it.title,it.description,it.author,"ACTIVITY",{onActivity(it.id)},activity=it)}
            if(tab in listOf(0,3))items(visibleHelp,key={"HELP-${it.id}"}){SearchResultCard(it.title,it.description,it.author,"HELP",{onHelp(it.id)},task=it)}
        }
    }
}

@Composable
private fun ComposerPage(padding: PaddingValues, title: String, subtitle: String, onBack: () -> Unit, action: String, onSubmit: () -> Unit, submitEnabled: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar(title, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth().background(if(title=="找搭子")AmberPale else TealPale,RoundedCornerShape(10.dp))) {
                ReferenceArtwork(if(title=="找搭子")ReferenceArt.PartnerForm else ReferenceArt.HelpForm,Modifier.align(Alignment.BottomEnd).width(140.dp).height(82.dp))
                Column(Modifier.fillMaxWidth(.60f).heightIn(min=82.dp).padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(if(title=="找搭子")"一起自习、运动、参加活动" else "借物、代取、答疑，一次一份帮助",style=MaterialTheme.typography.bodyMedium,color=Ink)
                    Text(if(title=="找搭子")"在校园遇见志同道合的伙伴" else "让校园生活更方便",style=MaterialTheme.typography.bodySmall,color=TealDark)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
            Spacer(Modifier.height(6.dp))
        }
        Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PrimaryAction(action, onSubmit, Modifier.fillMaxWidth(), enabled = submitEnabled)
            if (!submitEnabled) Text("请先选择完整、有效的时间", color = TealDark, style = MaterialTheme.typography.bodySmall)
            Text("内容审核通过后公开展示", Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FormLabel(label: String) = Text(label, style = MaterialTheme.typography.titleMedium)


@Composable
private fun ChoiceRow(values: List<String>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).background(Canvas, RoundedCornerShape(10.dp)).clickable { expanded = true }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(values.getOrNull(selected) ?: "暂无启用分类", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium); Text("⌄", color = Muted)
        }
        DropdownMenu(expanded, { expanded = false }) { values.forEachIndexed { index, value -> DropdownMenuItem(text = { Text(value) }, onClick = { onSelect(index); expanded = false }) } }
    }
}

@Composable
private fun FormRow(label: String, content: @Composable (Modifier) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth / LocalDensity.current.fontScale < 280.dp) Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium); content(Modifier.fillMaxWidth())
        } else Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(label, Modifier.width(64.dp).padding(top = 13.dp), style = MaterialTheme.typography.bodySmall, color = Ink)
            content(Modifier.weight(1f))
        }
    }
}

@Composable
private fun FormInput(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier, minLines: Int = 1) {
    BasicTextField(value, onChange, modifier.heightIn(min = if (minLines > 1) 84.dp else 44.dp)
        .border(1.dp, Line, RoundedCornerShape(10.dp)).padding(12.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink), minLines = minLines, singleLine = minLines == 1,
        decorationBox = { inner -> Box { if (value.isBlank()) Text(hint, style = MaterialTheme.typography.bodySmall); inner() } })
}

@Composable
private fun CountInput(value: String, onChange: (String) -> Unit, max: Int, min: Int, modifier: Modifier) {
    Row(modifier.border(1.dp, Line, RoundedCornerShape(10.dp)), verticalAlignment = Alignment.CenterVertically) {
        IconButton({ onChange(((value.toIntOrNull() ?: min) - 1).coerceIn(min, max).toString()) }) { Icon(ReferenceIcons.Minus, "减少", modifier = Modifier.size(18.dp)) }
        BasicTextField(value, { if (it.all(Char::isDigit) && it.length <= max.toString().length) onChange(it) }, Modifier.weight(1f).padding(vertical = 12.dp),
            textStyle = MaterialTheme.typography.titleMedium.copy(color = Ink, textAlign = TextAlign.Center), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        IconButton({ onChange(((value.toIntOrNull() ?: min) + 1).coerceIn(min, max).toString()) }) { Icon(ReferenceIcons.Plus, "增加", modifier = Modifier.size(18.dp)) }
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        textStyle = MaterialTheme.typography.bodyMedium,
        minLines = minLines,
        singleLine = minLines == 1,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun SafePublishHint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = TealDark,
        modifier = Modifier.fillMaxWidth().background(TealPale, RoundedCornerShape(14.dp)).padding(12.dp))
}
