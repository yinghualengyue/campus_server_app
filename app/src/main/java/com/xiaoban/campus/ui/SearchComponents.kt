package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R

@Composable
fun CampusSearchHeader(query:String,onQuery:(String)->Unit,onBack:()->Unit) {
    Row(Modifier.fillMaxWidth().padding(start=4.dp,end=14.dp,top=4.dp,bottom=4.dp),verticalAlignment=Alignment.CenterVertically) {
        IconButton(onBack){Icon(ReferenceIcons.Back,"返回",tint=Ink)}
        Row(Modifier.weight(1f).heightIn(min=42.dp).background(Color(0xFFF0F3F5),RoundedCornerShape(24.dp)).padding(start=14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Icon(ReferenceIcons.Search,null,tint=Ink,modifier=Modifier.size(20.dp))
            BasicTextField(query,{onQuery(it.take(60))},Modifier.weight(1f).padding(vertical=10.dp),singleLine=true,textStyle=MaterialTheme.typography.bodyMedium.copy(color=Ink),decorationBox={inner->Box{if(query.isEmpty())Text("搜索校园里的新鲜事",fontSize=12.sp,color=Muted);inner()}})
            if(query.isNotBlank())IconButton({onQuery("")}){Icon(ReferenceIcons.Close,"清除搜索",tint=Muted,modifier=Modifier.size(18.dp))}else Spacer(Modifier.width(14.dp))
        }
    }
}

@Composable
fun SearchResultCard(title:String,summary:String,author:String,type:String,onOpen:()->Unit,
    post:Post?=null,activity:PartnerActivity?=null,task:HelpTask?=null) {
    WhiteCard(Modifier.fillMaxWidth().clickable(onClick=onOpen)) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement=Arrangement.spacedBy(14.dp),verticalAlignment=Alignment.Top) {
                val imageModifier=Modifier.width(104.dp).height(110.dp).clip(RoundedCornerShape(8.dp))
                when {
                    post!=null && (post.image!=null||post.imageUrls.isNotEmpty()) -> PostPhoto(post,imageModifier,compact=true)
                    activity?.image==R.drawable.badminton -> ReferenceArtwork(ReferenceArt.SearchBadminton,imageModifier,crop=true)
                    task!=null && LocalReferencePreview.current -> ReferenceArtwork(ReferenceArt.SearchBooks,imageModifier,crop=true)
                    else -> Box(imageModifier.background(TealPale),contentAlignment=Alignment.Center){Icon(when(type){"ACTIVITY"->ReferenceIcons.People;"HELP"->ReferenceIcons.Heart;else->ReferenceIcons.Document},null,tint=TealDark,modifier=Modifier.size(32.dp))}
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {Pill(when(type){"ACTIVITY"->"搭子";"HELP"->"互助";else->"帖子"});if(task!=null)Pill("+${task.points} 积分",Amber,AmberPale)}
                    Text(title,fontSize=16.sp,lineHeight=22.sp,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)
                    Text(summary,fontSize=12.sp,lineHeight=18.sp,color=Muted,maxLines=2,overflow=TextOverflow.Ellipsis)
                }
            }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                RoundAvatar(author.take(1),modifier=Modifier.size(24.dp));Text(author,Modifier.weight(1f),fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                if(post!=null){Icon(ReferenceIcons.Heart,null,tint=Ink,modifier=Modifier.size(14.dp));Text(post.likes.toString(),fontSize=10.sp);Spacer(Modifier.width(8.dp));Icon(ReferenceIcons.Chat,null,tint=Ink,modifier=Modifier.size(14.dp));Text(post.comments.toString(),fontSize=10.sp)}
            }
        }
    }
}
