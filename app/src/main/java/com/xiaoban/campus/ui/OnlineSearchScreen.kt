package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@Composable
fun OnlineSearchScreen(padding: PaddingValues, api: CampusApiClient, onBack: ()->Unit,
    posts: List<Post> = emptyList(), activities: List<PartnerActivity> = emptyList(), tasks: List<HelpTask> = emptyList(), onSelect: (String,Long)->Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var page by remember { mutableIntStateOf(1) }
    var more by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }
    val items=remember{mutableStateListOf<SearchItem>()}
    val type=listOf("ALL","POST","ACTIVITY","HELP")[tab]
    LaunchedEffect(query,tab,page,retry) {
        loading=true;error=""
        if(page==1)items.clear()
        try {
            delay(350)
            val results=coroutineScope { (if(type=="ALL")listOf("POST","ACTIVITY","HELP") else listOf(type)).map {kind->async {kind to api.search(kind,query.trim(),page)}}.awaitAll() }
            val rows=results.flatMap { (kind,result)->result.items.map{it.copy(businessType=kind)} }
            items.addAll(rows.filter {item->items.none{it.id==item.id&&it.businessType==item.businessType}})
            more=results.any{it.second.hasMore}
        } catch(e: CancellationException) { throw e }
          catch(e: Exception) {error=e.message ?: "搜索失败，请重试"}
        finally {loading=false}
    }
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        CampusSearchHeader(query,{query=it;page=1},onBack)
        Row(Modifier.fillMaxWidth()){listOf("全部","帖子","搭子","互助").forEachIndexed{i,name->LineTab(name,tab==i,Modifier.weight(1f)){tab=i;page=1}}}
        Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=10.dp)) {Pill("本校公开内容");Spacer(Modifier.weight(1f));Text(if(more)"已加载 ${items.size} 条" else "共 ${items.size} 条结果",style=MaterialTheme.typography.bodySmall)}
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            items(items,key={"${it.businessType}-${it.id}"}) { item->
                SearchResultCard(item.title,item.summary,item.author,item.businessType,{onSelect(item.businessType,item.id)},post=posts.firstOrNull{it.id==item.id&&item.businessType=="POST"},activity=activities.firstOrNull{it.id==item.id&&item.businessType=="ACTIVITY"},task=tasks.firstOrNull{it.id==item.id&&item.businessType=="HELP"})
            }
            if(loading)item{LinearProgressIndicator(Modifier.fillMaxWidth())}
            if(error.isNotBlank())item{Text(error,color=MaterialTheme.colorScheme.error);SecondaryAction("重新搜索",{retry++},Modifier.fillMaxWidth())}
            if(!loading && error.isBlank() && items.isEmpty())item{Text("没有找到相关内容，试试其他关键词",color=Muted,modifier=Modifier.padding(vertical=32.dp))}
            if(!loading && error.isBlank() && more)item{SecondaryAction("加载更多",{page++},Modifier.fillMaxWidth())}
        }
    }
}
