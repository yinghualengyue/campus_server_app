package com.xiaoban.campus.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.CampusApiClient
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable fun DecisionAppealScreen(api:CampusApiClient?,onBack:()->Unit) {
 val scope=rememberCoroutineScope();var rows by remember{mutableStateOf<List<JSONObject>>(emptyList())};var selected by remember{mutableStateOf<JSONObject?>(null)};var reason by rememberSaveable{mutableStateOf("")};var evidence by rememberSaveable{mutableStateOf("")};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf("")};var confirmation by remember{mutableStateOf(false)};var sent by remember{mutableStateOf(false)}
 fun refresh(){if(busy)return;busy=true;error="";scope.launch{try{val a=(api?:throw IllegalStateException("请先登录真实后台")).appealableDecisions();rows=(0 until a.length()).mapNotNull{a.optJSONObject(it)};selected=null}catch(e:Exception){error=e.message?:"读取失败"}finally{busy=false}}}
 LaunchedEffect(api){refresh()}
 if(confirmation)AlertDialog(onDismissRequest={confirmation=false},title={Text("确认关联此决定提交申诉")},text={Text("只关联当前版本与本次新证据；提交后等待另一管理员复核。")},dismissButton={TextButton({confirmation=false}){Text("取消")}},confirmButton={TextButton({confirmation=false;val s=selected?:return@TextButton;busy=true;scope.launch{try{api!!.submitDecisionAppeal(s.optString("kind"),s.optLong("id"),s.optInt("version"),reason.trim(),evidence.trim());sent=true}catch(e:Exception){error=e.message?:"提交失败，请刷新后核对"}finally{busy=false}}}){Text("提交")}})
 AccountPage("原决定与申诉证据",{if(!busy)onBack()}){
  Text("此入口用于本人的认证驳回／撤销和单独内容隐藏决定。处理后14天内可按原版本提交一次；请填写具体异议和新证据。举报决定申诉及账号停用申诉保留原入口。",color=Muted)
  OutlinedButton({refresh()},Modifier.fillMaxWidth(),enabled=!busy){Text("刷新可申诉决定")}
  if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
  if(sent)Text("申诉已提交。请返回安全与帮助的处理记录查看结果；采纳认证申诉后仍需重新提交认证材料。",color=TealDark)
  if(rows.isEmpty()&&!busy&&error.isBlank())Text("当前没有期限内可申诉的此类决定。",color=Muted)
  rows.forEach{r->OutlinedButton({selected=r;sent=false},Modifier.fillMaxWidth(),enabled=!busy){Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)){Text(r.optString("title"));Text("${if(r.optString("kind")=="IDENTITY")"认证决定" else "内容隐藏"} #${r.optLong("id")} · 版本 ${r.optInt("version")}");Text("原原因：${r.optString("reason")}");Text("申诉截止：${r.optString("expiresAt").replace('T',' ')}");if(selected===r)Text("已选择此决定",color=TealDark)}}}
  if(selected!=null&&!sent){AppTextField(reason,{reason=it.take(1000)},"异议原因（2—1000字）","");AppTextField(evidence,{evidence=it.take(2000)},"新证据或补充事实（2—2000字）","");Button({confirmation=true},Modifier.fillMaxWidth(),enabled=!busy&&reason.trim().length>=2&&evidence.trim().length>=2){Text("提交关联决定申诉")}}
 }
}
