package com.xiaoban.campus.ui
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.CampusApiClient
import com.xiaoban.campus.data.prepareImageUpload
import kotlinx.coroutines.launch

@Composable fun ReportEvidenceScreen(api:CampusApiClient?,type:String,id:Long,onBack:()->Unit){
 val context=LocalContext.current;val scope=rememberCoroutineScope();var reason by rememberSaveable{mutableStateOf("其他")};var detail by rememberSaveable{mutableStateOf("")};var images by rememberSaveable(stateSaver=listSaver<List<Pair<String,Uri>>,String>(save={rows->rows.flatMap{listOf(it.first,it.second.toString())}},restore={rows->rows.chunked(2).filter{it.size==2}.map{it[0] to Uri.parse(it[1])}})){mutableStateOf<List<Pair<String,Uri>>>(emptyList())};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf("")};var sent by rememberSaveable{mutableStateOf(false)};var confirm by remember{mutableStateOf(false)}
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null&&api!=null&&!busy&&images.size<3){busy=true;error="";scope.launch{try{val asset=api.uploadHelpImage(prepareImageUpload(context,uri));images=images+(asset to uri)}catch(e:Exception){error=e.message?:"附件上传失败"}finally{busy=false}}}}
 if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text("确认提交此对象的举报")},text={Text("举报将关联当前对象、补充说明和${images.size}张私有附件。请如实提交，附件仅用于授权案件核查。")},dismissButton={TextButton({confirm=false}){Text("取消")}},confirmButton={TextButton({confirm=false;busy=true;error="";scope.launch{try{(api?:throw IllegalStateException("请先登录真实后台")).report(type,id,reason.trim(),detail.trim(),images.map{it.first});sent=true}catch(e:Exception){error=e.message?:"提交失败，请核对处理记录"}finally{busy=false}}}){Text("提交举报")}})
 AccountPage("举报说明与私有附件",{if(!busy)onBack()}){
  Text("关联${when(type){"POST"->"帖子";"ACTIVITY"->"搭子活动";"HELP"->"互助任务";"COMMENT"->"评论";"MESSAGE"->"单条消息";"REVIEW"->"履约评价";else->"账号"}} #$id")
  Text("可提交0—3张本人选择的图片。图片不会生成公开链接，也不会公开整段聊天。",color=Muted)
  if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
  if(sent)Text("举报已提交，请返回安全与帮助查看处理记录。",color=TealDark)
  else {AppTextField(reason,{reason=it.take(40)},"举报原因","");AppTextField(detail,{detail=it.take(500)},"补充说明（最多500字）","")
   images.forEach{(asset,uri)->WhiteCard{Column(Modifier.padding(10.dp)){MediaImage(uri.toString(),Modifier.fillMaxWidth().height(160.dp),"本次选中的举报附件");TextButton({images=images.filterNot{it.first==asset}},enabled=!busy){Text("移除此附件")}}}}
   OutlinedButton({picker.launch("image/*")},Modifier.fillMaxWidth(),enabled=!busy&&images.size<3&&api!=null){Text("添加私有附件（${images.size}/3）")}
   Button({confirm=true},Modifier.fillMaxWidth(),enabled=!busy&&api!=null&&id>0&&reason.isNotBlank()){Text("提交举报与附件")}
  }
 }
}
