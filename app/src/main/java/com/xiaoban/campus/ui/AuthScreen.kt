@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaoban.campus.ui

import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.School
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

data class AuthForm(val server: String, val schoolId: Long, val mobile: String, val password: String,
    val nickname: String, val campus: String, val grade: String, val register: Boolean)

@Composable
fun AuthScreen(defaultServer: String, loading: Boolean, error: String?, onSubmit: (AuthForm) -> Unit,
    onDemo: () -> Unit, onProbe: (String, (String, Boolean) -> Unit) -> Unit, initialRegister: Boolean = false,
    recoveryApi: com.xiaoban.campus.data.CampusApiClient? = null) {
    var catalog by remember {mutableStateOf(emptyList<org.json.JSONObject>())};var catalogError by remember{mutableStateOf("")}
    var register by rememberSaveable { mutableStateOf(initialRegister) }
    var server by rememberSaveable { mutableStateOf(defaultServer) }
    var schoolId by rememberSaveable { mutableStateOf("1") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmation by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var campus by rememberSaveable { mutableStateOf("东校区") }
    var grade by rememberSaveable { mutableStateOf("大三") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showConnection by rememberSaveable { mutableStateOf(false) }
    var probing by remember { mutableStateOf(false) }
    var probeResult by remember { mutableStateOf("") }
    var probeSuccess by remember { mutableStateOf(false) }
    var showCampus by rememberSaveable { mutableStateOf(false) }
    var showHelp by rememberSaveable { mutableStateOf(false) }
    var policy by rememberSaveable { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }
    var validationError by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(register,showConnection,server){if(register&&!showConnection&&recoveryApi!=null){runCatching{recoveryApi.registrationCatalog(server)}.onSuccess{a->catalog=(0 until a.length()).map{a.getJSONObject(it)};catalogError=""}.onFailure{catalogError="学校校区配置暂未读取，可检查连接后重新进入注册"}}}
    val schools=catalog.filter{it.optString("kind")=="SCHOOL"&&it.optInt("enabled")==1}
    val campuses=catalog.filter{it.optString("kind")=="CAMPUS"&&it.optLong("schoolId")==schoolId.toLongOrNull()&&it.optInt("enabled")==1}
    if (showHelp) {
        androidx.activity.compose.BackHandler {showHelp=false}
        AccountRecoveryScreen({ showHelp = false }, mobile,recoveryApi,server,schoolId.toLongOrNull() ?: 0)
        return
    }

    Box(Modifier.fillMaxSize().background(Canvas).safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            if (register) ScreenBar("注册", { register = false; validationError = "" })
            BoxWithConstraints(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFEEF9F6), Canvas)))) {
                val configuration=LocalConfiguration.current
                val landscape=configuration.screenWidthDp>configuration.screenHeightDp
                val sceneHeight = minOf(maxWidth * if (register) (75f / 363f) else (181f / 361f), if(landscape)configuration.screenHeightDp.dp*.28f else androidx.compose.ui.unit.Dp.Infinity)
                val brandingHeight=minOf(maxWidth * if(register)(176f/363f) else (309f/361f),if(landscape)configuration.screenHeightDp.dp*.45f else androidx.compose.ui.unit.Dp.Infinity)
                // The static branding banner retains the original painted lettering.
                // Accessibility fonts use native headings and a separate illustration.
                if(LocalDensity.current.fontScale <= 1.05f) {
                    ReferenceArtwork(if(register)ReferenceArt.RegisterHero else ReferenceArt.LoginHero,
                        Modifier.fillMaxWidth().height(brandingHeight).semantics {
                            contentDescription=if(register)"开启你的校园生活，同一个校园，更多可能" else "校伴，欢迎回到校伴，让校园里的连接更可靠"
                        },crop=false)
                } else Column(Modifier.fillMaxWidth()) {
                    Box {
                    Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = if (register) 12.dp else 18.dp, bottom = if (register) 14.dp else 8.dp), horizontalAlignment = if (register) Alignment.Start else Alignment.CenterHorizontally) {
                        if (!register) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(ReferenceIcons.School, null, tint = TealDark, modifier = Modifier.size(32.dp))
                            Text("校伴", style = MaterialTheme.typography.headlineMedium, color = TealDark)
                        }
                        if (!register) Spacer(Modifier.height(12.dp))
                        Text(if (register) "开启你的校园生活" else "欢迎回到校伴", style = MaterialTheme.typography.headlineMedium, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text(if (register) "同一个校园，更多可能" else "让校园里的连接更可靠", fontSize = 16.sp, color = TealDark)
                    }
                    }
                    ReferenceArtwork(if (register) ReferenceArt.RegisterScene else ReferenceArt.LoginScene, Modifier.fillMaxWidth().height(sceneHeight), crop = true)
                }
            }
            Column(Modifier.fillMaxWidth().background(Canvas, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column { Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).border(1.dp, Line, RoundedCornerShape(9.dp)).clickable { showConnection = true }.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(ReferenceIcons.School, null, tint = TealDark, modifier = Modifier.size(26.dp)); Spacer(Modifier.width(14.dp))
                    Text(if (LocalReferencePreview.current) "示例大学" else "校园账号", modifier = Modifier.weight(1f), fontSize = 14.sp, color = Ink)
                    Icon(ReferenceIcons.Next, "学校配置", tint = Ink, modifier = Modifier.size(20.dp))
                };Spacer(Modifier.height(4.dp)) }
                ReplicaAuthField(mobile, { if (it.length <= 11 && it.all(Char::isDigit)) mobile = it }, "手机号", "请输入手机号", ReferenceIcons.Phone, KeyboardType.Phone, enabled = !loading)
                if(register&&schools.isNotEmpty()){Text("选择学校",style=MaterialTheme.typography.labelMedium);FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){schools.forEach{s->FilterChip(selected=schoolId==s.optLong("schoolId").toString(),onClick={schoolId=s.optLong("schoolId").toString();campus=""},label={Text(s.optString("name"))})}}}
                if(register&&campuses.isNotEmpty()){Text("选择校区",style=MaterialTheme.typography.labelMedium);FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){campuses.forEach{c->FilterChip(selected=campus==c.optString("name"),onClick={campus=c.optString("name")},label={Text(c.optString("name"))})}}}
                if(register&&catalogError.isNotBlank())Text(catalogError,color=MaterialTheme.colorScheme.error)
                if (register) ReplicaAuthField(nickname, { nickname = it.take(30) }, "昵称", "请输入昵称", ReferenceIcons.Person, enabled = !loading)
                ReplicaAuthField(password, { password = it }, "密码", if (register) "设置密码" else "请输入密码", ReferenceIcons.Lock, KeyboardType.Password, !loading,
                    if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), trailing = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) ReferenceIcons.EyeOff else ReferenceIcons.Eye, if (passwordVisible) "隐藏密码" else "显示密码", modifier = Modifier.size(20.dp)) }
                    })
                if (register) {
                    ReplicaAuthField(confirmation, { confirmation = it }, "确认密码", "请再次输入密码", ReferenceIcons.Lock, KeyboardType.Password, !loading, PasswordVisualTransformation())
                    Text("密码至少8位。完善校区、年级方便找到同校伙伴。", style = MaterialTheme.typography.bodySmall)
                    if(showCampus) AdaptivePair(first = { OutlinedTextField(campus, { campus = it.take(40) }, it, enabled = !loading, label = { Text("校区") }, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium, shape = RoundedCornerShape(9.dp)) },
                        second = { OutlinedTextField(grade, { grade = it.take(20) }, it, enabled = !loading, label = { Text("年级") }, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium, shape = RoundedCornerShape(9.dp)) })
                    TextButton({showCampus=!showCampus},contentPadding=PaddingValues(0.dp)){Text("校园资料 · $campus · $grade  ›",style=MaterialTheme.typography.bodySmall)}
                }
                val displayedError = validationError.ifBlank { error.orEmpty() }
                if (displayedError.isNotBlank()) Text(displayedError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                val submit: () -> Unit = {
                    if (register && confirmation != password) validationError = "两次输入的密码不一致"
                    else if (!accepted) validationError = "请先阅读并同意使用与隐私说明"
                    else { validationError = ""; onSubmit(AuthForm(server, schoolId.toLongOrNull() ?: 0, mobile, password, nickname, campus, grade, register)) }
                }
                if (register) ConsentRow(accepted, { accepted = it }, { policy = it })
                Button(submit, enabled = !loading, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(50)) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Text(if (loading) "请稍候…" else if (register) "注册并进入校伴" else "登录", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                if (!register) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton({ register = true; validationError = "" }, contentPadding = PaddingValues(0.dp)) { Text("还没有账号？  注册", fontSize = 12.sp) }
                        Spacer(Modifier.weight(1f))
                        TextButton({ showHelp = true }, contentPadding = PaddingValues(0.dp)) { Text("忘记账号？", fontSize = 12.sp) }
                    }
                    ConsentRow(accepted, { accepted = it }, { policy = it })
                } else TextButton({ register = false; validationError = "" }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("已有账号？  去登录") }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    HorizontalDivider(Modifier.width(26.dp), color = Line)
                    TextButton(onDemo, enabled = !loading, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("演示体验", style = MaterialTheme.typography.bodySmall) }
                    Text("·", color = Muted)
                    TextButton({ showConnection = true }, enabled = !loading, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("连接设置", style = MaterialTheme.typography.bodySmall) }
                    HorizontalDivider(Modifier.width(26.dp), color = Line)
                }
            }
        }
    }
    if (policy.isNotBlank()) UsageInformationDialog(policy) { policy = "" }
    if (showConnection) AlertDialog(onDismissRequest = { if (!probing) showConnection = false },
        title = { Text("本地连接设置") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("电脑后台开着即可。同一 Wi-Fi 自动发现；插上已授权的 USB 后自动直连，拔线后自动尝试 Wi-Fi。", color = Muted)
                OutlinedButton({server="auto";probeResult=""},Modifier.fillMaxWidth(),enabled=!probing){Text(if(server=="auto")"✓ 自动连接（推荐）" else "使用自动连接")}
                if(server=="auto"){
                    Text(recoveryApi?.connectionStatus ?: "正在查找电脑后台…",color=TealDark,style=MaterialTheme.typography.bodySmall)
                    TextButton({server=recoveryApi?.baseUrl ?: "http://127.0.0.1:8082";probeResult=""},enabled=!probing){Text("高级：手动填写地址")}
                }else AppTextField(server, { server = it; probeResult = "" }, "手动服务地址", "http://127.0.0.1:8082")
                AppTextField(schoolId, { if (it.all(Char::isDigit)) schoolId = it }, "学校编号", "1", keyboardType = KeyboardType.Number)
                Text("学校编号用于连接配置，学生账号与后台管理员账号相互独立。", style = MaterialTheme.typography.bodySmall)
                if (probeResult.isNotBlank()) Text(probeResult, color = if (probeSuccess) TealDark else MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { probing = true; probeResult = ""; onProbe(server) { message, success -> probeResult = message; probeSuccess = success; probing = false } },
                    enabled = !probing, modifier = Modifier.fillMaxWidth()) { Text(if (probing) "检测中…" else "检测连接") }
            }
        }, confirmButton = { TextButton({ showConnection = false }, enabled = !probing) { Text("完成") } })
}

@Composable
private fun AuthField(value: String, onChange: (String) -> Unit, label: String, hint: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector, keyboard: KeyboardType = KeyboardType.Text, enabled: Boolean = true) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), enabled = enabled, placeholder = { Text(hint, style = MaterialTheme.typography.bodyMedium) },
        textStyle = MaterialTheme.typography.bodyMedium, leadingIcon = { Icon(icon, null, modifier = Modifier.size(20.dp)) },
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(12.dp))
}

@Composable
private fun ReplicaAuthField(value: String, onChange: (String) -> Unit, label: String, hint: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector, keyboard: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true, transformation: VisualTransformation = VisualTransformation.None, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).border(1.dp, Line, RoundedCornerShape(9.dp)).padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(24.dp),contentAlignment=Alignment.Center) {Icon(icon, null, tint = Ink, modifier = Modifier.size(when(icon){ReferenceIcons.Phone->22.dp;ReferenceIcons.Person->19.dp;else->20.dp}))}; Spacer(Modifier.width(12.dp))
        BasicTextField(value, onChange, Modifier.weight(1f).padding(vertical = 12.dp).semantics { contentDescription = label }, enabled = enabled, singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink), keyboardOptions = KeyboardOptions(keyboardType = keyboard), visualTransformation = transformation,
            decorationBox = { inner -> Box { if (value.isEmpty()) Text(hint, style = MaterialTheme.typography.bodyMedium, color = Muted); inner() } })
        trailing()
    }
}

@Composable
private fun ConsentRow(accepted: Boolean, onChange: (Boolean) -> Unit, onPolicy: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min=44.dp), verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(4.dp))
        IconButton({onChange(!accepted)},Modifier.size(32.dp)){Icon(if(accepted)ReferenceIcons.CheckCircle else ReferenceIcons.Circle,"同意使用与隐私说明",tint=if(accepted)Teal else Muted,modifier=Modifier.size(22.dp))}
        androidx.compose.foundation.layout.FlowRow(Modifier.weight(1f)) {
            Text("我已阅读并同意",fontSize=13.sp,color=Muted)
            Text("《使用说明》",Modifier.clickable{onPolicy("使用说明")},fontSize=13.sp,color=TealDark)
            Text("和《隐私说明》",Modifier.clickable{onPolicy("隐私说明")},fontSize=13.sp,color=TealDark)
        }
    }
}

@Composable
fun UsageInformationDialog(title: String, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) },
        text = { Text(if (title == "隐私说明") "本开发版向连接设置指定的校园服务提交登录与业务资料。本机保存会话和帖子草稿；图片仅在你主动选择后上传。身份认证图片用于人工审核。请勿在公开内容中填写联系方式或身份信息。退出登录不会删除本机草稿。" else "校伴提供校园交流、搭子活动和互助。发布与申请需要校园认证，公开内容须经过审核。积分用于互助结算，不可兑换现金。请发布真实内容，按约定合作；遇到问题可从内容详情举报或在安全与帮助页提交申诉。") },
        confirmButton = { TextButton(onDismiss) { Text("已阅读") } })
}
