package com.xiaoban.campus.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.json.JSONArray

private fun JSONObject.value(key:String,fallback:String="历史未填写"):String = optString(key).takeUnless{it.isBlank()||it=="null"} ?: fallback
private fun JSONArray.rows():List<JSONObject> = (0 until length()).mapNotNull{optJSONObject(it)}
private data class HelpConfirmation(val title:String,val message:String,val action:suspend ()->Unit)

@Composable
fun HelpFulfilmentScreen(api:CampusApiClient?,taskId:Long,currentUserId:Long,onBack:()->Unit,onChanged:()->Unit,previewData:JSONObject?=null) {
 val context=LocalContext.current;val scope=rememberCoroutineScope();val snack=remember{SnackbarHostState()}
 var data by remember(taskId){mutableStateOf(previewData)}
 var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf("")}
 var body by rememberSaveable(taskId){mutableStateOf("")};var reason by rememberSaveable(taskId){mutableStateOf("")}
 var images by remember(taskId){mutableStateOf(emptyList<String>())}
 var pending by remember{mutableStateOf<HelpConfirmation?>(null)}
 fun perform(message:String,action:suspend ()->Unit){if(busy)return;busy=true;error="";scope.launch{var feedback=message;try{action();if(api!=null)data=api.helpPrivate(taskId);onChanged()}catch(e:Exception){error=e.message ?: "操作失败，请刷新后重试";feedback=error}finally{busy=false};if(feedback.isNotBlank())snack.showSnackbar(feedback)}}
 LaunchedEffect(taskId){if(api!=null)perform("") {}}
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null&&api!=null)perform("私有图片已上传，提交后才关联材料"){images=images+api.uploadHelpImage(prepareImageUpload(context,uri))}}
 pending?.let{p->AlertDialog(onDismissRequest={pending=null},title={Text(p.title)},text={Text(p.message)},confirmButton={TextButton({pending=null;perform("处理已保存",p.action)}){Text("确认")}},dismissButton={TextButton({pending=null}){Text("取消")}})}
 Box(Modifier.fillMaxSize()) {
 AccountPage("互助履约与案件",{if(!busy)onBack()}) {
  OutlinedButton({if(api!=null)perform("已刷新"){}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null){Text("刷新任务与处理进度")}
  if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
  val item=data?.optJSONObject("item")
  if(item==null)Text("正在读取；失败后可刷新。",color=Muted)
  else {
   val status=item.value("status","");val version=item.optInt("version");val publisher=item.optLong("publisherId");val assignee=item.optLong("assigneeId")
   val cases=data?.optJSONArray("cases")?.rows().orEmpty();val active=cases.firstOrNull{it.value("status","") in listOf("OPEN","REVIEW_REQUIRED")}
   val stage=data?.optJSONObject("stage");val receipts=data?.optJSONArray("receipts")?.rows().orEmpty()
   Text(item.value("title"),style=MaterialTheme.typography.titleLarge)
   Text("任务 #$taskId · 版本 $version · ${helpStatus(status)}")
   Text("接取截止：${item.value("applyDeadline")}\n期望完成：${item.value("completeDue")}\n独立归还：${item.value("returnDue")}\n完成／归还约定：${item.value("agreement")}",style=MaterialTheme.typography.bodyMedium)
   Text("奖励 ${item.optInt("rewardPoints")} 积分；取消须另一方明确同意，不回复不等于同意。超时只提醒，不自动支付或判责。",color=Muted)
   Text("完成说明与私有凭证",style=MaterialTheme.typography.titleMedium)
   if(receipts.isEmpty())Text("历史未提交完成凭证，不补造证明。",color=Muted)
   receipts.forEach{r->WhiteCard{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("版本 ${r.optInt("version")} · ${r.value("createdAt")}");Text(r.value("body"));val ids=r.optString("imagesJson","[]").let{runCatching{JSONArray(it)}.getOrDefault(JSONArray())};if(ids.length()==0)Text("未上传图片",color=Muted)
    for(i in 0 until ids.length())HelpPrivatePhoto(api,ids.optString(i))
   }}}
   if(currentUserId==assignee&&status in listOf("ASSIGNED","COMPLETION_PENDING")&&active==null){
    AssistanceField(body,{body=it.take(2000)},"完成说明（必填，最多2000字）",busy,multiline=true)
    Text("本次私有图片 ${images.size}/3，只供双方及案件授权人员查看。",color=Muted)
    images.forEachIndexed{i,id->Row(verticalAlignment=Alignment.CenterVertically){Text("凭证 ${i+1}",Modifier.weight(1f));TextButton({images=images.filter{it!=id}},enabled=!busy){Text("移除")}}}
    OutlinedButton({picker.launch("image/*")},enabled=!busy&&api!=null&&images.size<3){Text("添加私有图片")}
    Button({if(api!=null)pending=HelpConfirmation("提交完成说明与凭证？","提交后等待发布者核对并确认，不会自动支付。"){api.helpReceipt(taskId,version,body,images);body="";images=emptyList()}},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy&&api!=null&&body.isNotBlank()){Text("提交完成说明与凭证")}
   }
   if(currentUserId==publisher&&status=="COMPLETION_PENDING"&&active==null)Button({if(api!=null)pending=HelpConfirmation("确认实际完成并结算？","请先核对当前版本的说明及凭证。确认后奖励会结算给帮助者。"){api.confirmHelpVersion(taskId,version)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null){Text("核对当前版本后确认完成")}
   if(status=="OPEN"&&currentUserId==publisher)OutlinedButton({if(api!=null)pending=HelpConfirmation("取消未接取互助并退款？","仅尚未选人时可直接取消，冻结奖励整笔退回一次。") {api.cancelHelp(taskId)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null){Text("取消未接取互助并退款")}
   Text("协商取消与争议",style=MaterialTheme.typography.titleMedium)
   AssistanceField(reason,{reason=it.take(1000)},"原因／补证说明／申诉说明",busy,multiline=true)
   if(active==null&&status in listOf("ASSIGNED","COMPLETION_PENDING")){
    OutlinedButton({if(api!=null)pending=HelpConfirmation("请求协商取消？","24小时内由另一方明确答复；同意才整笔退款，拒绝或失效恢复原流程。"){api.openHelpCase(taskId,version,"CANCEL",reason)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null&&reason.isNotBlank()){Text("请求协商取消")}
    OutlinedButton({if(api!=null)pending=HelpConfirmation("发起履约争议？","登记后暂停冲突操作，奖励继续冻结。请填写真实事实，受理后可补证。"){api.openHelpCase(taskId,version,"DISPUTE",reason)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null&&reason.isNotBlank()){Text("发起履约争议")}
   }
   active?.let{c->
    val id=c.optLong("id");val caseVersion=c.optInt("version");val type=c.value("type","")
    Text("当前案件 #$id · ${helpCaseStatus(c.value("status",""))} · ${if(c.value("source","")=="ADMIN")"管理员依据投诉登记" else "学生发起"}")
    if(type=="CANCEL"){
     Text("取消原因：${c.value("reason")}\n答复截止：${c.value("expiresAt")}")
     if(c.optLong("initiatorId")!=currentUserId&&c.value("status","")=="OPEN"){
      Button({if(api!=null)pending=HelpConfirmation("同意取消并退款？","整笔奖励退回发布者，不会支付给帮助者。"){api.answerHelpCase(id,caseVersion,true)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null){Text("同意取消并退款")}
      OutlinedButton({if(api!=null)pending=HelpConfirmation("拒绝协商取消？","任务恢复原流程，奖励继续冻结。"){api.answerHelpCase(id,caseVersion,false)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null){Text("拒绝取消，继续原流程")}
     }
    }else{
     val stageName=stage?.value("stage","").orEmpty();Text("阶段：${when(stageName){"REQUESTED"->"待受理";"ACCEPTED"->"补证中";"CLOSED"->"补证结束";else->stageName}}；负责人 #${stage?.value("ownerId","尚未分配")}")
     if(stageName=="REQUESTED"&&c.value("source","")=="STUDENT"&&c.optLong("initiatorId")==currentUserId)OutlinedButton({if(api!=null)pending=HelpConfirmation("撤回本人争议？","仅未受理时可撤回，原履约恢复，奖励不自动退款。"){api.withdrawHelpCase(id,caseVersion,reason.take(300))}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null&&reason.isNotBlank()){Text("撤回未受理争议")}
     if(stageName=="ACCEPTED"){
      Text("48小时补证截止 ${stage?.value("deadline")}；每方最多3次，每次0—3张私有图片。")
      Text("本次补证图片 ${images.size}/3")
      OutlinedButton({picker.launch("image/*")},enabled=!busy&&api!=null&&images.size<3){Text("添加补证图片")}
      images.forEachIndexed{i,id->TextButton({images=images.filter{it!=id}},enabled=!busy){Text("移除补证图片 ${i+1}")}}
      Button({if(api!=null)pending=HelpConfirmation("提交本轮补证？","材料会保留提交时间和证据版本，双方及案件授权管理员可查看。"){api.addHelpEvidence(id,caseVersion,stage?.optInt("evidenceVersion") ?: 0,reason,images);images=emptyList();reason=""}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null&&reason.isNotBlank()){Text("提交私有补证")}
     }
     data?.optJSONArray("evidence")?.rows().orEmpty().forEach{e->WhiteCard{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("提交人 #${e.optLong("authorId")} · 证据版本 ${e.optInt("version")} · ${e.value("createdAt")}");Text(e.value("body"));val ids=runCatching{JSONArray(e.optString("imagesJson","[]"))}.getOrDefault(JSONArray());for(i in 0 until ids.length())HelpPrivatePhoto(api,ids.optString(i))}}}
    }
   }
   Text("案件历史与处理结果",style=MaterialTheme.typography.titleMedium)
   if(cases.isEmpty())Text("暂无案件",color=Muted)
   cases.forEach{c->Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
    Text("案件 #${c.optLong("id")} · ${helpCaseStatus(c.value("status",""))} · ${c.value("createdAt")}")
    if(c.value("proposal","").isNotBlank())Text("方案：${when(c.value("proposal","")){"PAY"->"整笔支付帮助者";"REFUND"->"整笔退回发布者";"RELEASE"->"恢复原流程";else->"以已执行记录为准"}}（仅已执行状态代表结果）")
    if(c.value("status","")=="EXECUTED")OutlinedButton({if(api!=null)pending=HelpConfirmation("提交本案结果申诉？","原结算不会自动倒回，由有权限的其他处理人复核答复。本人每案一次，可刷新查看答复。"){api.appealHelpCase(c.optLong("id"),reason)}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null&&reason.isNotBlank()){Text("申诉此案件结果")}
   }}
   data?.optJSONArray("appeals")?.rows().orEmpty().forEach{a->Text("申诉 #${a.optLong("id")} · ${if(a.value("status","")=="ANSWERED")"已答复" else "待答复"}\n${a.value("reply","尚未答复")}")}
  }
 }
 SnackbarHost(snack,Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(16.dp))
 }
}

@Composable private fun HelpPrivatePhoto(api:CampusApiClient?,id:String){
 var expanded by remember(id){mutableStateOf(false)};var bitmap by remember(id){mutableStateOf<android.graphics.Bitmap?>(null)};var error by remember(id){mutableStateOf("")}
 LaunchedEffect(id,expanded){if(expanded&&api!=null)try{val bytes=api.helpImageBytes(id);bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.size);if(bitmap==null)error="图片无法显示"}catch(e:Exception){error="私有图片读取失败或无权访问"}}
 if(!expanded)OutlinedButton({expanded=true},enabled=api!=null){Text("查看私有图片")}
 else if(bitmap!=null)Image(bitmap!!.asImageBitmap(),"私有完成或补证图片",Modifier.fillMaxWidth().heightIn(min=100.dp,max=260.dp))
 else Text(error.ifBlank{"正在读取私有图片"},color=Muted)
}
private fun helpStatus(s:String)=when(s){"OPEN"->"待接取";"ASSIGNED"->"已接取";"COMPLETION_PENDING"->"待确认";"DONE"->"已完成";"CANCELLED"->"已取消";"EXPIRED"->"已过期";else->s}
private fun helpCaseStatus(s:String)=when(s){"OPEN"->"待处理";"REVIEW_REQUIRED"->"待另一管理员复核";"EXECUTED"->"已执行";"AGREED"->"双方同意取消";"DECLINED"->"对方拒绝取消";"EXPIRED"->"24小时未答复失效";"WITHDRAWN"->"本人已撤回";"NOT_ACCEPTED"->"未受理";else->s}
