package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PublishingResultScreen(padding: PaddingValues, posts: List<Post>, activities: List<PartnerActivity>, tasks: List<HelpTask>,
    draftTitle: String, onBack: ()->Unit, onPost: (Long)->Unit, onActivity: (Long)->Unit, onHelp: (Long)->Unit,
    onDraft: ()->Unit, onContinue: ()->Unit, initialPending: Boolean = false,onModeration: (()->Unit)? = null) {
    var tab by rememberSaveable { mutableIntStateOf(if(initialPending) 1 else 0) }
    data class Entry(val key: String,val title: String,val category: String,val time: String,val status: String,val art: ReferenceArt?,val post: Post?,val open: ()->Unit)
    val entries=posts.map{p->Entry("POST-${p.id}",p.title,p.category,p.time,if(p.postStatus=="DELETED")"DELETED" else p.moderationStatus,null,p,{onPost(p.id)})}+
        activities.map{a->Entry("ACTIVITY-${a.id}",a.title,a.category,a.time,a.moderationStatus,if(a.image==com.xiaoban.campus.R.drawable.badminton)ReferenceArt.BadmintonDetail else null,null,{onActivity(a.id)})}+
        tasks.map{t->Entry("HELP-${t.id}",t.title,t.category,t.time,t.moderationStatus,ReferenceArt.SearchBooks,null,{onHelp(t.id)})}
    val visible=entries.filter{if(tab==0)it.status in listOf("APPROVED","DELETED") else it.status !in listOf("APPROVED","DELETED")}
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("我的发布",onBack)
        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp)) {listOf("已发布","审核中 ${entries.count{it.status !in listOf("APPROVED","DELETED")}}","草稿 ${if(draftTitle.isBlank())0 else 1}").forEachIndexed {i,t->LineTab(t,tab==i,Modifier.weight(1f)){tab=i}}}
        if(onModeration!=null)OutlinedButton(onModeration,Modifier.fillMaxWidth().padding(horizontal=14.dp)){Text("查看审核结果与原因")}
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            if(tab==1 && visible.any{it.status=="PENDING"})item {
                Row(Modifier.fillMaxWidth().background(TealPale,RoundedCornerShape(10.dp)).padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Icon(ReferenceIcons.CheckCircle,null,tint=Teal,modifier=Modifier.size(30.dp))
                    Column{Text("已提交，等待审核",fontSize=14.sp,fontWeight=FontWeight.SemiBold,color=TealDark);Text("审核通过后将公开展示。",style=MaterialTheme.typography.bodySmall)}
                }
            }
            if(tab<2) {
                if(visible.isEmpty())item{EmptyState("暂无相关发布","你提交的校园内容会在这里显示审核状态。",ReferenceIcons.Document)}
                items(visible,key={it.key}) {entry->WhiteCard {
                    Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        if(entry.post!=null&&(entry.post.image!=null||entry.post.imageUrls.isNotEmpty()))PostPhoto(entry.post,Modifier.size(76.dp).clip(RoundedCornerShape(7.dp)),compact=true)
                        else if(entry.art!=null)ReferenceArtwork(entry.art,Modifier.size(76.dp).clip(RoundedCornerShape(7.dp)),crop=true)
                        else Box(Modifier.size(76.dp).background(TealPale,RoundedCornerShape(7.dp)),contentAlignment=Alignment.Center){Icon(ReferenceIcons.Document,null,tint=TealDark)}
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            Text(entry.title,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                            Row(verticalAlignment=Alignment.CenterVertically){Text(entry.category,Modifier.weight(1f),fontSize=11.sp,color=Muted);Pill(when(entry.status){"PENDING"->"审核中";"REJECTED"->"需修改";"DELETED"->"作者已删除";else->"已通过"},if(entry.status=="REJECTED")Color(0xFFE95160) else if(entry.status=="PENDING")Amber else Teal,if(entry.status=="REJECTED")Color(0xFFFFEAEC) else if(entry.status=="PENDING")AmberPale else TealPale)}
                            if(entry.post?.restricted==true)Text("存在下架限制，暂不公开",fontSize=11.sp,color=Muted)
                            Text(entry.time,fontSize=10.sp,color=Muted)
                            if(entry.status=="REJECTED")Text("请查看通知中的审核说明",fontSize=11.sp,color=Color(0xFFE95160))
                            OutlinedButton(entry.open,Modifier.align(Alignment.End).heightIn(min=36.dp),shape=RoundedCornerShape(8.dp),contentPadding=PaddingValues(horizontal=14.dp,vertical=4.dp)){Text("查看详情",fontSize=12.sp)}
                        }
                    }
                } }
            } else item {
                if(draftTitle.isBlank())EmptyState("还没有草稿","编辑帖子时可保存本机草稿。",ReferenceIcons.Edit)
                else BusinessSummary(draftTitle,"本机保存 · 继续编辑","草稿",null,onDraft)
            }
            item {SecondaryAction("继续发布",onContinue,Modifier.fillMaxWidth())}
        }
    }
}
