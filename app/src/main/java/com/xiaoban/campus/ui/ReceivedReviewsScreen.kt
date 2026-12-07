package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.CampusApiClient
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun ReceivedReviewsScreen(api: CampusApiClient?,userId:Long,onBack:()->Unit,onReport:(Long)->Unit) {
 val scope=rememberCoroutineScope();var rows by remember{mutableStateOf(emptyList<JSONObject>())};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf("")};var total by remember{mutableIntStateOf(0)}
 fun load(){if(busy)return;busy=true;error="";scope.launch{runCatching{api?.receivedReviews(userId)?:error("请连接后台")}.onSuccess{val a=it.optJSONArray("reviews");rows=(0 until (a?.length()?:0)).map{i->a!!.getJSONObject(i)};total=it.optInt("reviewCount")}.onFailure{error=it.message?:"读取失败，请重试"};busy=false}}
 LaunchedEffect(api,userId){load()}
 Column(Modifier.fillMaxSize().background(Canvas)){ScreenBar("收到的履约评价",onBack);LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  item{Text("有效评价 $total 条；最多展示最近100条。隐藏的评价不计入有效数量和均分。")}
  item{TextButton({load()},enabled=!busy){Text(if(busy)"读取中…" else "刷新")};if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error);if(!busy&&error.isBlank()&&rows.isEmpty())Text("暂无公开有效评价")}
  items(rows,key={it.optLong("id")}){r->WhiteCard{Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(r.optString("reviewer")+" · "+r.optInt("rating")+"星");Text(r.optString("content").ifBlank{"未填写文字"});Text(r.optString("createdAt"));TextButton({onReport(r.optLong("id"))}){Text("举报此评价")}}}}
 }}
}
