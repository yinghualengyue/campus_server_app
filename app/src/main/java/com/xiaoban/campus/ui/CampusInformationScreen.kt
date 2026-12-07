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

@Composable fun CampusInformationScreen(api:CampusApiClient?,onBack:()->Unit) {
 val scope=rememberCoroutineScope();var rows by remember{mutableStateOf<List<JSONObject>>(emptyList())};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf("")};var kind by rememberSaveable{mutableStateOf("NOTICE")}
 fun load(){if(busy)return;busy=true;error="";scope.launch{try{val data=(api?:throw IllegalStateException("请先登录真实后台")).campusConfiguration();val list=data.optJSONArray("published");rows=(0 until (list?.length()?:0)).mapNotNull{list?.optJSONObject(it)}}catch(e:Exception){error=e.message?:"读取失败，请重试"}finally{busy=false}}}
 LaunchedEffect(api){load()}
 AccountPage("校园公告与帮助规则",onBack){
  OutlinedButton({load()},Modifier.fillMaxWidth(),enabled=!busy){Text("刷新当前发布版")}
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){OutlinedButton({kind="NOTICE"},Modifier.weight(1f)){Text("校园公告")};OutlinedButton({kind="PAGE"},Modifier.weight(1f)){Text("帮助与规则")}}
  if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
  val visible=rows.filter{it.optString("kind")==kind}
  if(visible.isEmpty()&&!busy&&error.isBlank())Text(if(kind=="PAGE")"学校尚未发布帮助、规则或联系方式，请稍后刷新；此处不提供虚构客服。" else "当前没有有效的校园公告。",color=Muted)
  visible.forEach{row->val body=row.optJSONObject("body")?:JSONObject();WhiteCard{Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   Text(body.optString("title"),style=MaterialTheme.typography.titleLarge);Text(body.optString("organization"),color=Muted);Text("发布版 ${row.optInt("version")} · ${row.optString("publishedAt").replace('T',' ')}",style=MaterialTheme.typography.bodySmall,color=Muted);Text(body.optString("text"));val images=body.optJSONArray("images");for(i in 0 until (images?.length()?:0))MediaImage(images!!.optString(i),Modifier.fillMaxWidth().heightIn(min=140.dp,max=300.dp),"公告配图")
  }}}
 }
}

@Composable fun ConfiguredCategoryPicker(current:String,options:List<Pair<String,String>>,onSelect:(String)->Unit) {
 var expanded by remember{mutableStateOf(false)}
 Box{OutlinedButton({expanded=true},Modifier.fillMaxWidth(),enabled=options.isNotEmpty()){Text(options.firstOrNull{it.first==current}?.second?:if(options.isEmpty())"暂无启用分类，请稍后刷新" else "请选择当前可用分类")};DropdownMenu(expanded,{expanded=false}){options.forEach{(code,name)->DropdownMenuItem(text={Text(name)},onClick={onSelect(code);expanded=false})}}}
}
