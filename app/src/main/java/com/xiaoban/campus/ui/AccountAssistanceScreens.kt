package com.xiaoban.campus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.*
import kotlinx.coroutines.launch

@Composable
fun AccountClosureScreen(api: CampusApiClient?,onBack: ()->Unit,restricted: Boolean=false,
    previewCases: List<AccountCase> = emptyList(),previewBalance: ClosurePreview? = null) {
    var items by remember {mutableStateOf(previewCases)}
    var preview by remember {mutableStateOf(previewBalance)}
    var password by remember {mutableStateOf("")}
    var reason by rememberSaveable {mutableStateOf("")}
    var surrender by rememberSaveable {mutableStateOf(false)}
    var confirmed by remember {mutableStateOf(false)}
    var withdraw by remember {mutableStateOf<AccountCase?>(null)}
    var busy by remember {mutableStateOf(false)}
    var error by remember {mutableStateOf("")}
    var message by remember {mutableStateOf("")}
    var queryKey by rememberSaveable {mutableStateOf("")}
    val scope=rememberCoroutineScope()
    suspend fun reload(){if(api!=null){items=api.accountCases().filter{it.type=="CLOSURE"};if(!restricted)preview=api.closurePreview()}}
    fun perform(action: suspend ()->String){if(busy)return;busy=true;error="";message="";scope.launch{try{message=action();reload()}catch(e:Exception){error=e.message ?: "请求失败，请刷新后重试"}finally{busy=false}}}
    LaunchedEffect(api){if(api!=null)perform{""}}
    androidx.activity.compose.BackHandler {if(!busy)onBack()}
    AccountPage("账号注销",{if(!busy)onBack()}) {
        Text("注销前，请确认这些影响",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
        Text("提交后有7天撤回期。校园管理员核验并批准后，撤回期结束仍需重新检查未结事项。执行后账号无法登录，公开资料匿名化，剩余测试积分回收；历史业务与必要审计记录保留。",style=MaterialTheme.typography.bodySmall,color=Muted)
        OutlinedButton({perform{"已刷新"}},Modifier.fillMaxWidth(),enabled=!busy){Text("刷新注销状态")}
        preview?.let {p->
            WhiteCard{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text("当前未结事项",fontWeight=FontWeight.SemiBold)
                Text("互助 ${p.help} 项 · 活动 ${p.activities} 项\n待处理案件 ${p.cases} 项 · 待认证 ${p.identity} 项\n可用测试积分 ${p.available} · 冻结 ${p.frozen}")
                if(p.blocked)Text("存在阻塞事项，请先处理；管理员执行前还会再次核查。",color=MaterialTheme.colorScheme.error)
            }}
        }
        if(items.none{it.status in listOf("PENDING","APPROVED")} && !restricted) {
            AssistanceField(password,{password=it.take(32)},"本人当前密码",busy,secret=true)
            AssistanceField(reason,{reason=it.take(1000)},"注销原因（2–1000字）",busy,multiline=true)
            Row {Checkbox(surrender,{surrender=it},enabled=!busy);Text("我确认放弃执行注销时剩余的测试积分",Modifier.weight(1f).padding(top=12.dp))}
            Button({if(password.length !in 8..32||reason.trim().length<2)error="请填写当前密码和注销原因" else confirmed=true},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy&&preview!=null){Text("申请注销账号")}
        }
        if(queryKey.isNotBlank()) {Text("请保存此查询码，注销后仍可在登录页“找回账号 → 查询进度”查询：");SelectionContainer{Text(queryKey)}}
        Text("我的注销申请",fontWeight=FontWeight.SemiBold)
        if(items.isEmpty())Text("暂无注销申请",color=Muted)
        items.forEach {item->WhiteCard{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("申请 #${item.id} · ${accountStatusText(item.status)}",fontWeight=FontWeight.SemiBold)
            Text("提交于 ${item.createdAt}\n撤回截止 ${item.withdrawUntil}",style=MaterialTheme.typography.bodySmall)
            Text(item.reason,style=MaterialTheme.typography.bodySmall)
            if(item.canWithdraw)OutlinedButton({withdraw=item},enabled=!busy){Text("撤回此申请")}
        }}}
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank())Text(message,color=TealDark)
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
    }
    if(confirmed)AlertDialog(onDismissRequest={confirmed=false},title={Text("确认提交注销申请？")},text={Text("提交不代表立即注销。请保存查询码；7天内可撤回，截止后不能再撤回。执行前必须通过人工核验和未结事项检查。")},confirmButton={TextButton({confirmed=false;perform{queryKey=(api ?: throw IllegalStateException("当前仅为界面预览")).requestClosure(password,reason.trim(),surrender);password="";reason="";"申请已提交，请保存查询码。"}}){Text("确认提交")}},dismissButton={TextButton({confirmed=false}){Text("暂不提交")}})
    withdraw?.let{item->AlertDialog(onDismissRequest={withdraw=null},title={Text("撤回注销申请？")},text={Text("撤回申请 #${item.id} 后，后续不会按此申请执行注销。")},confirmButton={TextButton({withdraw=null;perform{(api ?: throw IllegalStateException("当前仅为界面预览")).withdrawClosure(item);"已撤回注销申请"}}){Text("确认撤回")}},dismissButton={TextButton({withdraw=null}){Text("取消")}})}
}

@Composable
fun RestrictedAccountScreen(api: CampusApiClient?,onLogout: ()->Unit,previewState: AccountAccess?=null) {
    var state by remember {mutableStateOf(previewState)}
    var closure by rememberSaveable {mutableStateOf(false)}
    var reason by rememberSaveable {mutableStateOf("")}
    var busy by remember {mutableStateOf(false)}
    var error by remember {mutableStateOf("")}
    var message by remember {mutableStateOf("")}
    val scope=rememberCoroutineScope()
    fun perform(action: suspend ()->String){if(busy)return;busy=true;error="";message="";scope.launch{try{message=action();if(api!=null)state=api.accountAccess()}catch(e:Exception){error=e.message ?: "请求失败"}finally{busy=false}}}
    LaunchedEffect(api){if(api!=null)perform{""}}
    if(closure){AccountClosureScreen(api,{closure=false},restricted=true);return}
    AccountPage("账号状态",{if(!busy)onLogout()}) {
        Text(if(state?.status=="ACTIVE")"账号已恢复，请重新登录" else "账号当前已停用",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
        Text("当前会话仅可查看本人账号状态、提交申诉和撤回注销申请。停用不会替你取消业务或扣减积分。",style=MaterialTheme.typography.bodySmall,color=Muted)
        state?.reason?.takeIf{it.isNotBlank()}?.let {Text("停用原因：$it")}
        OutlinedButton({perform{"已刷新"}},Modifier.fillMaxWidth(),enabled=!busy){Text("刷新账号状态")}
        if(state?.status=="DISABLED") {
            AssistanceField(reason,{reason=it.take(1000)},"申诉说明（2–1000字）",busy,multiline=true)
            Button({if(reason.trim().length<2)error="请填写至少2字申诉说明" else perform{(api ?: throw IllegalStateException("当前仅为界面预览")).appealAccount(reason.trim());reason="";"申诉已提交，请等待人工核验。"}},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy&&state?.appeals?.none{it.status=="PENDING"}==true){Text("提交账号申诉")}
            if(state?.appeals?.any{it.status=="PENDING"}==true)Text("已有待处理申诉，请等待管理员核验。",color=TealDark)
        }
        state?.appeals.orEmpty().forEach {a->WhiteCard{Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
            Text("申诉 #${a.id} · ${if(a.status=="APPROVED")"申诉已采纳" else if(a.status=="REJECTED")"申诉已驳回" else accountStatusText(a.status)}",fontWeight=FontWeight.SemiBold);Text(a.reason)
            if(a.resolution.isNotBlank())Text("处理结论：${a.resolution}",style=MaterialTheme.typography.bodySmall)
        }}}
        OutlinedButton({closure=true},Modifier.fillMaxWidth(),enabled=!busy){Text("查看或撤回注销申请")}
        Button(onLogout,Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy){Text("退出并返回登录")}
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank())Text(message,color=TealDark)
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
    }
}
