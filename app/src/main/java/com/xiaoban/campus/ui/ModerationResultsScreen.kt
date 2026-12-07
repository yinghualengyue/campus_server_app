package com.xiaoban.campus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.CampusApiClient
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun ModerationResultsScreen(api:CampusApiClient?,onBack:()->Unit,preview:JSONObject?=null) {
    var items by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var total by remember { mutableLongStateOf(0) };var page by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) };var error by remember { mutableStateOf("") }
    val scope=rememberCoroutineScope()
    fun load(reset:Boolean) {
        if(busy)return
        busy=true;error="";val next=if(reset)1 else page+1
        scope.launch {
            try {
                val data=preview ?: (api ?: throw IllegalStateException("当前未连接后台，请登录后查看真实审核结果")).moderationResults(next)
                val rows=data.optJSONArray("items");val loaded=(0 until (rows?.length() ?: 0)).mapNotNull{rows?.optJSONObject(it)}
                items=if(reset)loaded else (items+loaded).distinctBy{it.optString("contentType")+"-"+it.optLong("contentId")}
                total=data.optLong("total");page=next
            } catch(e:Exception) {error=e.message ?: "读取失败，请重试"} finally {busy=false}
        }
    }
    LaunchedEffect(api){load(true)}
    AccountPage("审核结果与原因",onBack) {
        Text("首次发布与帖子修订分开记录。被新修订替换不代表驳回；审核通过后，其他下架或业务状态限制仍然有效。",style=MaterialTheme.typography.bodySmall,color=Muted)
        OutlinedButton({load(true)},Modifier.fillMaxWidth(),enabled=!busy&&preview==null){Text("刷新审核结果")}
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
        if(items.isEmpty()&&!busy&&error.isBlank())Text("暂无审核记录；提交发布或修订后可在这里查看。",color=Muted)
        items.forEach { row ->
            val type=row.optString("contentType");val state=row.optString("status")
            WhiteCard { Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(row.optString("title"),style=MaterialTheme.typography.titleMedium)
                Text("${when(type){"POST"->"帖子初审";"POST_REVISION"->"帖子修订";"ACTIVITY"->"搭子审核";"HELP"->"互助审核";else->type}} #${row.optLong("contentId")} · ${when(state){"PENDING"->"待审核";"APPROVED"->"已通过";"REJECTED"->"已驳回";"SUPERSEDED"->"已被新修订替换";"CANCELLED"->"已取消修订";else->state}}")
                Text("记录版本 ${row.optInt("version")} · 提交 ${row.optString("submittedAt").replace('T',' ')}",style=MaterialTheme.typography.bodySmall,color=Muted)
                val reviewed=row.optString("reviewedAt").takeUnless{it.isBlank()||it=="null"}
                if(reviewed!=null)Text("审核时间：${reviewed.replace('T',' ')}",style=MaterialTheme.typography.bodySmall)
                if(type=="POST_REVISION")Text("关联帖子 #${row.optLong("parentContentId")}；待审或驳回期间保留原公开版。",style=MaterialTheme.typography.bodySmall)
                val reason=row.optString("reason").takeUnless{it.isBlank()||it=="null"}
                Text(if(reason!=null)"审核理由：$reason" else when(state){"PENDING"->"等待管理员审核；尚无处理理由。";"SUPERSEDED"->"你提交了更新的修订，此份修订不再审核。";"CANCELLED"->"原帖删除等操作取消了本次修订。";else->"历史未记录补充审核理由。"},color=if(state=="REJECTED")MaterialTheme.colorScheme.error else TealDark)
                if(type=="HELP"&&state=="REJECTED")Text("未接取互助审核驳回时退回冻结奖励；可在积分记录核对。",style=MaterialTheme.typography.bodySmall,color=Muted)
            } }
        }
        if(items.size<total)OutlinedButton({load(false)},Modifier.fillMaxWidth(),enabled=!busy){Text("加载更多（${items.size}/$total）")}
    }
}
