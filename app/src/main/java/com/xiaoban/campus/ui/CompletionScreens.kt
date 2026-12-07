package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.*
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun ActivityManageScreen(padding: PaddingValues, activity: PartnerActivity?, lifecycle: ActivityLifecycle?, currentUserId: Long,
    code: ActivityCode?, onBack: ()->Unit, onCode: ()->Unit, onCheckin: (String)->Unit, onComplete: ()->Unit,
    onCancel: (String)->Unit, onReview: (Long)->Unit, applications: List<CampusApplication> = emptyList(),
    onApprove: (Long)->Unit = {}, onReject: (Long)->Unit = {}) {
    var tab by rememberSaveable {mutableIntStateOf(if(activity?.creatorId==currentUserId)0 else 1)}
    var input by rememberSaveable {mutableStateOf("")};var reason by rememberSaveable {mutableStateOf("")};var cancelConfirm by remember {mutableStateOf(false)}
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("活动管理",onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            activity?.let{BusinessSummary(it.title,"${it.eventTime} · ${it.location}",when(lifecycle?.status){"DONE"->"已完成";"CANCELLED"->"已取消";"TERMINATED"->"平台已终止";"ARCHIVED"->"结束未确认归档";else->"招募中"},if(it.image==com.xiaoban.campus.R.drawable.badminton)ReferenceArt.BadmintonDetail else null)}
            Row(Modifier.fillMaxWidth()){listOf("申请 ${applications.count{it.status=="PENDING"}}","成员 ${lifecycle?.members?.size ?: 0}","签到").forEachIndexed{i,t->LineTab(t,tab==i,Modifier.weight(1f)){tab=i}}}
            if(lifecycle==null)Text("正在获取成员信息…",style=MaterialTheme.typography.bodySmall)
            if(tab==0) {
                Text("待处理的申请（${applications.count{it.status=="PENDING"}}）",style=MaterialTheme.typography.titleMedium)
                if(applications.none{it.status=="PENDING"})Text("暂无待处理申请",style=MaterialTheme.typography.bodySmall)
                applications.filter{it.status=="PENDING"}.forEach {a->ApplicantCard(a,"通过",{onApprove(a.id)},canChoose=activity?.creatorId==currentUserId,onReject={onReject(a.id)})}
                Text("已通过的成员（${lifecycle?.members?.size ?: 0}）",style=MaterialTheme.typography.titleMedium)
            }
            if(tab in listOf(0,1)) {
                lifecycle?.members.orEmpty().forEach {member->Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(12.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    RoundAvatar(member.nickname.take(1),modifier=Modifier.size(40.dp))
                    Column(Modifier.weight(1f)){Text(member.nickname,fontSize=14.sp,fontWeight=FontWeight.SemiBold);Text(if(member.checkedIn)"已签到" else "尚未签到",style=MaterialTheme.typography.bodySmall)}
                    if(lifecycle?.status=="DONE"&&lifecycle.checkedIn&&member.checkedIn&&member.userId!=currentUserId)TextButton({onReview(member.userId)}){Text("评价")}
                } }
            }
            if(tab==2 && lifecycle?.status=="RECRUITING") {
                if(activity?.creatorId==currentUserId) {
                    PrimaryAction("生成签到码",onCode,Modifier.fillMaxWidth())
                    code?.let{Text(it.code,style=MaterialTheme.typography.headlineLarge,color=TealDark);Text("有效至 ${it.expires} · 请现场告知正式成员",style=MaterialTheme.typography.bodySmall)}
                    Text("签到窗口为活动开始前30分钟至结束后30分钟；每个签到码有效20分钟。",style=MaterialTheme.typography.bodySmall)
                    PrimaryAction("确认活动完成",onComplete,Modifier.fillMaxWidth())
                    SecondaryAction("取消尚未开始的活动",{cancelConfirm=true},Modifier.fillMaxWidth())
                } else if(lifecycle.myApplication=="APPROVED") {
                    AppTextField(input,{input=it.filter(Char::isDigit).take(6)},"现场签到码","六位数字")
                    PrimaryAction(if(lifecycle.checkedIn)"已签到，可再次确认" else "签到",{if(input.length==6)onCheckin(input)},Modifier.fillMaxWidth())
                } else Text("申请通过后可参与签到",style=MaterialTheme.typography.bodySmall)
            }
            if(tab==2 && lifecycle?.status in listOf("DONE","CANCELLED","TERMINATED","ARCHIVED"))Text(if(lifecycle?.status=="DONE")"活动已完成" else "活动已结束，历史安排保留",style=MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
        }
        if(tab!=2)Column(Modifier.fillMaxWidth().background(Color.White).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("活动开始前可生成现场签到码",Modifier.fillMaxWidth(),style=MaterialTheme.typography.bodySmall,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
            PrimaryAction("查看签到",{tab=2},Modifier.fillMaxWidth())
        }
    }
    if(cancelConfirm)AlertDialog(onDismissRequest={cancelConfirm=false},title={Text("取消活动")},text={AppTextField(reason,{reason=it.take(300)},"取消原因","至少两个字，将通知成员")},confirmButton={TextButton({if(reason.trim().length>=2){onCancel(reason.trim());cancelConfirm=false}}){Text("确认取消")}},dismissButton={TextButton({cancelConfirm=false}){Text("返回")}})
}

@Composable
fun SettingsScreen(padding: PaddingValues, profile: CampusProfile?, onBack: () -> Unit,
    onProfile: (String,String,String) -> Unit, onPassword: (String,String) -> Unit,
    onLogout: (() -> Unit)? = null, onSafety: () -> Unit = {}, serverAddress: String = "",
    onAvatar: ((Uri, (Boolean) -> Unit) -> Unit)? = null, onClosure: (() -> Unit)? = null, connectionStatus: String = "") {
    var name by rememberSaveable { mutableStateOf(profile?.nickname.orEmpty()) }
    var campus by rememberSaveable { mutableStateOf(profile?.campus.orEmpty()) }
    var grade by rememberSaveable { mutableStateOf(profile?.grade.orEmpty()) }
    var dialog by rememberSaveable { mutableStateOf("") }
    var editValue by rememberSaveable { mutableStateOf("") }
    var selectedAvatar by rememberSaveable { mutableStateOf<String?>(null) }
    var avatarSaving by remember { mutableStateOf(false) }
    var avatarError by remember { mutableStateOf("") }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { selectedAvatar = uri.toString(); avatarError = "" }
    }
    LaunchedEffect(profile) { name=profile?.nickname.orEmpty();campus=profile?.campus.orEmpty();grade=profile?.grade.orEmpty() }
    var old by rememberSaveable { mutableStateOf("") }; var new by rememberSaveable { mutableStateOf("") }
    var newAgain by rememberSaveable { mutableStateOf("") }; var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("设置", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(60.dp).clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = "更换头像") { selectedAvatar = null; avatarError = ""; dialog = "更换头像" }) {
                    if(LocalReferencePreview.current)ReferenceArtwork(ReferenceArt.SettingsAvatar,Modifier.fillMaxSize().clip(CircleShape),crop=true)
                    else if(!profile?.avatarUrl.isNullOrBlank())MediaImage(profile!!.avatarUrl.let{if(it.startsWith("/profile/"))serverAddress.trimEnd('/')+it else it},Modifier.fillMaxSize().clip(CircleShape),"我的头像")
                    else RoundAvatar(name.take(1),modifier=Modifier.fillMaxSize())
                    Box(Modifier.align(Alignment.BottomEnd).size(22.dp).background(Teal,CircleShape),contentAlignment=Alignment.Center){Icon(ReferenceIcons.Camera,"更换头像",tint=Color.White,modifier=Modifier.size(13.dp))}
                }
                Text("点击更换头像", Modifier.padding(top = 6.dp), fontSize = 11.sp, color = Muted)
            }
            WhiteCard { Column {
                SettingsEntry("昵称", name) { editValue = name; dialog = "昵称" }
                SettingsEntry("学校", if(LocalReferencePreview.current) "示例大学" else "校园账号") { dialog = "学校" }
                SettingsEntry("校区", campus) { editValue = campus; dialog = "校区" }
                SettingsEntry("年级", grade, last = true) { editValue = grade; dialog = "年级" }
            } }
            Text("账号与隐私", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            WhiteCard { Column {
                SettingsEntry("修改密码", "", ReferenceIcons.Lock) { dialog = "修改密码" }
                if(onClosure!=null)SettingsEntry("账号注销", "申请与进度", ReferenceIcons.Shield, onClick=onClosure)
                SettingsEntry("使用说明", "", ReferenceIcons.Shield) { dialog = "使用说明" }
                SettingsEntry("隐私说明", "", ReferenceIcons.Document, last = true) { dialog = "隐私说明" }
            } }
            Text("应用", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            WhiteCard { Column {
                SettingsEntry("安全与帮助", "", ReferenceIcons.Help, onClick = onSafety)
                SettingsEntry("关于校伴", "", ReferenceIcons.Info) { dialog = "关于校伴" }
                SettingsEntry("检查更新", com.xiaoban.campus.BuildConfig.VERSION_NAME, ReferenceIcons.Info) { com.xiaoban.campus.update.AppUpdates.check(serverAddress, true) }
                SettingsEntry("连接设置", "", ReferenceIcons.Settings, last = true) { dialog = "连接设置" }
            } }
            if (onLogout != null || LocalReferencePreview.current) OutlinedButton(onClick = { dialog = "退出登录" }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF6470))) { Text("退出登录", color = Color(0xFFEC404C)) }
            Spacer(Modifier.height(12.dp))
        }
    }
    if (dialog == "更换头像") AlertDialog(
        onDismissRequest = { if (!avatarSaving) { dialog = ""; selectedAvatar = null } },
        properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = !avatarSaving, dismissOnClickOutside = !avatarSaving),
        title = { Text("更换头像") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val preview = selectedAvatar ?: profile?.avatarUrl.orEmpty()
            if (preview.isNotBlank()) MediaImage(preview, Modifier.size(144.dp).clip(CircleShape), "头像预览")
            else RoundAvatar(name.take(1), modifier = Modifier.size(96.dp))
            Text(if (onAvatar == null) "登录后可修改头像。" else "选择图片后预览，保存时将居中裁成正方形。", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { avatarPicker.launch("image/*") }, enabled = !avatarSaving && onAvatar != null) { Text(if (selectedAvatar == null) "从相册选择" else "重新选择图片") }
            if (avatarSaving) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            if (avatarError.isNotBlank()) Text(avatarError, color = MaterialTheme.colorScheme.error)
        } },
        confirmButton = { TextButton(onClick = {
            val candidate = selectedAvatar
            if (candidate != null && !avatarSaving && onAvatar != null) {
                avatarSaving = true; avatarError = ""
                onAvatar(Uri.parse(candidate)) { success ->
                    avatarSaving = false
                    if (success) { selectedAvatar = null; dialog = "" } else avatarError = "未能确认保存结果，请检查网络后重试。"
                }
            }
        }, enabled = selectedAvatar != null && !avatarSaving && onAvatar != null) { Text(if (avatarSaving) "保存中…" else "保存头像") } },
        dismissButton = { TextButton(onClick = { selectedAvatar = null; dialog = "" }, enabled = !avatarSaving) { Text("取消") } }
    )
    if (dialog in listOf("昵称", "校区", "年级")) AlertDialog(onDismissRequest = { dialog = "" }, title = { Text("修改$dialog") },
        text = { AppTextField(editValue, { editValue=it.take(if(dialog=="校区")40 else 20) }, dialog, "请输入$dialog") },
        confirmButton = { TextButton({ if(dialog!="昵称" || editValue.isNotBlank()) { onProfile(if(dialog=="昵称")editValue.trim() else name, if(dialog=="校区")editValue.trim() else campus, if(dialog=="年级")editValue.trim() else grade);dialog="" } }) { Text("保存资料") } }, dismissButton = { TextButton({ dialog="" }) { Text("取消") } })
    if (dialog == "修改密码") AlertDialog(onDismissRequest = { dialog="" }, title = { Text("修改密码") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(old,{old=it.take(32)},singleLine=true,label={Text("原密码")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
            OutlinedTextField(new,{new=it.take(32)},singleLine=true,label={Text("新密码（8–32位）")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
            OutlinedTextField(newAgain,{newAgain=it.take(32)},singleLine=true,label={Text("再次输入新密码")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
            if(error.isNotEmpty())Text(error,color=MaterialTheme.colorScheme.error)
            Text("修改密码后需要重新登录。", style = MaterialTheme.typography.bodySmall)
        } }, confirmButton = { TextButton({ when { new.length < 8 || old.length < 8 -> error="密码至少8位"; new != newAgain -> error="两次新密码不一致"; else -> { error="";onPassword(old,new) } } }) { Text("修改并退出所有登录") } }, dismissButton = { TextButton({ dialog="" }) { Text("取消") } })
    if (dialog in listOf("使用说明", "隐私说明")) UsageInformationDialog(dialog) { dialog = "" }
    if (dialog in listOf("学校", "关于校伴", "连接设置", "退出登录")) AlertDialog(onDismissRequest = { dialog="" }, title = { Text(dialog) },
        text = { Text(when(dialog) { "学校" -> "账号所属学校由服务端配置确定。如需更换学校，请联系校园服务管理员。"; "连接设置" -> "${connectionStatus.ifBlank { "本地视觉预览" }}\n电脑后台运行时，同一 Wi-Fi 或插入已授权的 USB 即可自动连接；换网不用手动改 IP。"; "退出登录" -> "确认退出当前账号？本机草稿会保留。"; else -> "校伴 ${com.xiaoban.campus.BuildConfig.VERSION_NAME}\n校园生活 · 因你更美好\n分享生活，找到同频伙伴，传递一份帮助。" }) },
        confirmButton = { TextButton({ if(dialog=="退出登录") onLogout?.invoke(); dialog="" }) { Text(if(dialog=="退出登录") "确认退出" else "知道了") } },
        dismissButton = { if(dialog=="退出登录") TextButton({dialog=""}) {Text("取消")} })
}

@Composable
private fun SettingsEntry(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, last: Boolean = false, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 36.dp).clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if(icon != null) { Icon(icon, null, tint = Ink, modifier = Modifier.size(19.dp));Spacer(Modifier.width(12.dp)) }
            Text(title, Modifier.weight(1f), fontSize = 12.sp, lineHeight = 18.sp)
            Text(value, Modifier.widthIn(max=160.dp), style = MaterialTheme.typography.bodySmall)
            Icon(ReferenceIcons.Next, null, tint=Muted, modifier=Modifier.size(14.dp))
        }
        if(!last) HorizontalDivider(color = Line)
    }
}

@Composable
fun MyContentScreen(padding: PaddingValues, kind: String, posts: List<Post>, activities: List<PartnerActivity>,
    tasks: List<HelpTask>, onBack: () -> Unit, onPost: (Long)->Unit, onActivity: (Long)->Unit, onHelp: (Long)->Unit,
    onDraft: ()->Unit, currentUserId: Long = 0) {
    var tab by rememberSaveable(kind) { mutableIntStateOf(when(kind){"ACTIVITY", "APPLIED"->1;"HELP"->2;else->0}) }
    var mode by rememberSaveable(kind) { mutableIntStateOf(if(kind=="APPLIED") 1 else 0) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val visibleActivities = activities.filter { (if(mode==0) it.creatorId==currentUserId else it.creatorId!=currentUserId && it.applied) && when(filter) {1->it.status !in listOf("DONE","CANCELLED","TERMINATED","ARCHIVED");2->it.status=="DONE";else->true} }
    val visibleTasks = tasks.filter { (if(mode==0) it.publisherId==currentUserId else it.publisherId!=currentUserId && (it.applied||it.assigneeId==currentUserId)) && when(filter) {1->it.status !in listOf("已完成","已取消","已过期");2->it.status=="已完成";else->true} }
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar(if(kind=="FAVORITES") "收藏与草稿" else "我的发布与参与", onBack)
        if(kind!="FAVORITES") {
            Row(Modifier.fillMaxWidth().padding(horizontal=16.dp)) { listOf("帖子","搭子","互助").forEachIndexed { i,t->LineTab(t,tab==i,Modifier.weight(1f)){tab=i} } }
            Row(Modifier.padding(horizontal=16.dp,vertical=12.dp).background(Line,RoundedCornerShape(10.dp))) { listOf("我发布的","我参与的").forEachIndexed { i,t->SelectChip(t,mode==i,Modifier.weight(1f)){mode=i} } }
            Row(Modifier.padding(horizontal=16.dp), horizontalArrangement=Arrangement.spacedBy(10.dp)) { listOf("全部","进行中","已完成").forEachIndexed { i,t->SelectChip(t,filter==i){filter=i} } }
        }
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            if(kind=="FAVORITES") item { SecondaryAction("打开本机帖子草稿",onDraft,Modifier.fillMaxWidth()) }
            if((tab==0 && mode==0) || kind=="FAVORITES") {
                if(posts.isEmpty())item { EmptyState("暂无内容","发布或收藏的帖子会出现在这里。",ReferenceIcons.Document) }
                items(posts,key={it.id}){PostCard(it,{onPost(it.id)},compact=true)}
            } else if(tab==0) item { Text("帖子不需要申请；参与的搭子和互助可在对应分类查看。",color=Muted) }
            if(tab==1 && kind!="FAVORITES") {
                if(visibleActivities.isEmpty())item{EmptyState("暂无相关活动","发布或申请搭子活动后可在这里查看。",ReferenceIcons.People)}
                items(visibleActivities,key={it.id}){ a-> BusinessSummary(a.title,a.eventTime,when(a.status){"DONE"->"已完成";"CANCELLED"->"已取消";"TERMINATED"->"平台已终止";"ARCHIVED"->"结束未确认归档";else->"进行中"},if(a.image==com.xiaoban.campus.R.drawable.badminton)ReferenceArt.BadmintonDetail else null,{onActivity(a.id)}) }
            }
            if(tab==2 && kind!="FAVORITES") {
                if(visibleTasks.isEmpty())item{EmptyState("暂无相关互助","发布或申请互助后可在这里查看。",ReferenceIcons.Heart)}
                items(visibleTasks,key={it.id}){ t-> BusinessSummary(t.title,t.expectedTime,t.status,null,{onHelp(t.id)}) }
            }
        }
    }
}

@Composable
fun BusinessSummary(title: String, subtitle: String, status: String, art: ReferenceArt?, onOpen: (() -> Unit)? = null, subtitleMaxLines: Int = 2) {
    WhiteCard {
        Row(Modifier.fillMaxWidth().then(if(onOpen!=null) Modifier.clickable(onClick=onOpen) else Modifier).padding(12.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            if(art!=null) ReferenceArtwork(art,Modifier.size(80.dp).clip(RoundedCornerShape(7.dp)),crop=true)
            else ReferenceArtwork(ReferenceArt.CooperationIcon,Modifier.size(54.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {Text(title,Modifier.weight(1f),fontSize=14.sp,lineHeight=20.sp,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis);if(status.isNotBlank())Pill(status)}
                Text(subtitle,fontSize=11.sp,lineHeight=16.sp,color=Muted,maxLines=subtitleMaxLines,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                if(onOpen!=null)Text("查看详情 ›",style=MaterialTheme.typography.bodySmall,color=Teal)
            }
        }
    }
}

@Composable
fun EmptyDetailScreen(padding: PaddingValues,onBack:()->Unit) {
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) { ScreenBar("内容详情",onBack);Text("正在获取内容；若内容已删除或不可见，请返回列表刷新。",color=Muted,modifier=Modifier.padding(24.dp)) }
}

