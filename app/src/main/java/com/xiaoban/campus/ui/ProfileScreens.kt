package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import com.xiaoban.campus.data.Conversation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R

@Composable
fun MyScreen(
    padding: PaddingValues,
    nickname: String,
    campus: String,
    grade: String,
    postCount: Int,
    activityCount: Int,
    helpCount: Int,
    certificationStatus: String,
    points: Int,
    trustRating: Double,
    reviewCount: Int,
    onSetting: () -> Unit,
    onContent: (String) -> Unit,
    onIdentity: () -> Unit,
    onPoints: () -> Unit,
    onSafety: () -> Unit,
    onLogout: (() -> Unit)? = null,
    frozenPoints: Int = 0,
    favoriteCount: Int = 0,
    avatarUrl: String = "",
    onReviews: (() -> Unit)? = null
) {

    LazyColumn(Modifier.fillMaxSize().padding(padding).background(Canvas), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = "编辑个人资料", onClick = onSetting).semantics { contentDescription = "编辑个人资料" }.padding(top = 12.dp, bottom = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (avatarUrl.isNotBlank() && !LocalReferencePreview.current) MediaImage(avatarUrl, Modifier.size(94.dp).clip(CircleShape), "我的头像")
                else RoundAvatar(nickname.take(1), TealPale, Modifier.size(94.dp))
                Column(Modifier.weight(1f).offset(y=2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(nickname.ifBlank { "校园同学" }, style = MaterialTheme.typography.titleLarge)
                    Text("${if(LocalReferencePreview.current) "示例大学" else campus.ifBlank { "校园" }} · ${grade.ifBlank { "学生" }}", style = MaterialTheme.typography.bodySmall)
                Pill(if (certificationStatus == "APPROVED") "校园已认证" else "待校园认证", leadingIcon = if(certificationStatus == "APPROVED") ReferenceIcons.Shield else null)
                }
                Icon(ReferenceIcons.Next, null, modifier = Modifier.size(16.dp), tint = Ink)
            }
        }
        item { WhiteCard { Row(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Stat(postCount.toString(), "发布", Modifier.weight(1f)); Box(Modifier.width(1.dp).height(28.dp).background(Line)); Stat(activityCount.toString(), "参与", Modifier.weight(1f)); Box(Modifier.width(1.dp).height(28.dp).background(Line)); Stat(favoriteCount.toString(), "收藏", Modifier.weight(1f))
        } } }
        item { WhiteCard { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("合作评价", fontSize=ReferenceGeometry.RowLabel, lineHeight=22.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row { repeat(5) { index -> Icon(if (reviewCount == 0 || trustRating <= index) ReferenceIcons.Star else if (trustRating < index + .5) ReferenceIcons.StarHalf else ReferenceIcons.StarFilled, null, tint = Color(0xFFFFB549), modifier = Modifier.size(22.dp)) } }
                Text(if (reviewCount > 0) String.format(java.util.Locale.ROOT, "%.1f", trustRating) else "暂无评价", fontSize=18.sp, fontWeight=FontWeight.SemiBold)
                Text("$reviewCount 条评价", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Icon(ReferenceIcons.Next, null, modifier = Modifier.size(14.dp), tint = Muted)
            }
            Text("真诚互助，让校园更美好", style = MaterialTheme.typography.bodySmall)
        } } }
        item { WhiteCard(Modifier.fillMaxWidth().clickable(onClick=onPoints)) {
            Column(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text("我的积分",fontSize=ReferenceGeometry.RowLabel,fontWeight=FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Icon(ReferenceIcons.Coin,null,tint=Color(0xFFFFB549),modifier=Modifier.size(30.dp))
                    Text("可用",fontSize=12.sp,color=Muted);Text(points.toString(),fontSize=14.sp,color=Ink)
                    Text("|",Modifier.padding(horizontal=8.dp),fontSize=12.sp,color=Line)
                    Text("冻结 $frozenPoints",fontSize=12.sp,color=Muted);Spacer(Modifier.weight(1f));Text("›",fontSize=20.sp,color=Muted)
                }
            }
        } }
        item { WhiteCard { Column(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            ProfileRow(ReferenceIcons.Edit, "我的发布", "", { onContent("POST") }); HorizontalDivider(color = Line)
            ProfileRow(ReferenceIcons.Clipboard, "我的申请", "", { onContent("APPLIED") }); HorizontalDivider(color = Line)
            ProfileRow(ReferenceIcons.Bookmark, "收藏与草稿", "", { onContent("FAVORITES") })
        } } }
        item { WhiteCard { Column(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            ProfileRow(ReferenceIcons.Shield, "校园身份认证", if (certificationStatus == "APPROVED") "已认证" else "完善校园身份", onIdentity); HorizontalDivider(color = Line)
            if(onReviews!=null){ProfileRow(ReferenceIcons.Star,"收到的履约评价","",onReviews);HorizontalDivider(color=Line)}
            ProfileRow(ReferenceIcons.Star, "积分记录", "", onPoints); HorizontalDivider(color = Line)
            ProfileRow(ReferenceIcons.Settings, "设置", "", onSetting)

        } } }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(2.dp)) {
        Text(value, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp, color = Muted)
    }
}

@Composable
private fun TrustBar(icon: ImageVector, title: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text(title, fontSize = 12.sp, modifier = Modifier.width(60.dp))
        Box(Modifier.weight(1f).height(7.dp).background(Color.White.copy(alpha = .8f), CircleShape)) { Box(Modifier.fillMaxWidth(value / 100f).height(7.dp).background(color, CircleShape)) }
        Spacer(Modifier.width(7.dp)); Text(value.toString(), fontSize = 12.sp, color = Muted)
    }
}

@Composable
private fun ServiceTile(icon: ImageVector, title: String, caption: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Row(modifier.heightIn(min = 88.dp).background(color, RoundedCornerShape(17.dp)).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(Color.White.copy(alpha = .68f), CircleShape), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = TealDark, modifier = Modifier.size(21.dp)) }
        Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Text(caption, fontSize = 12.sp, color = Muted) }; Text("›", fontSize = 22.sp, color = Muted)
    }
}

@Composable
private fun ProfileHeading(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 3.dp)) {
        Icon(icon, contentDescription = null, tint = TealDark, modifier = Modifier.size(21.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, title: String, caption: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).clickable(onClick = onClick).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Ink, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(14.dp))
        Text(title, Modifier.weight(1f), fontSize=ReferenceGeometry.RowLabel, lineHeight=22.sp)
        if (caption.isNotBlank()) Text(caption, Modifier.widthIn(max = 100.dp).padding(end = 8.dp), style = MaterialTheme.typography.bodySmall)
        Icon(ReferenceIcons.Next, null, modifier = Modifier.size(16.dp), tint = Muted)
    }
}

@Composable
fun MessageScreen(padding: PaddingValues, notifications: List<CampusNotification>, onRead: (CampusNotification) -> Unit,
    onReadAll: () -> Unit, onConversations: () -> Unit, conversations: List<Conversation> = emptyList(), onOpenConversation: (Conversation) -> Unit = {}) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var category by rememberSaveable { mutableIntStateOf(-1) }
    val filtered = notifications.filter { category == -1 || when (category) {
        0 -> it.businessType == "POST"
        1 -> it.businessType == "ACTIVITY"
        2 -> it.businessType == "HELP"
        else -> it.businessType !in listOf("POST", "ACTIVITY", "HELP")
    } }
    LazyColumn(Modifier.fillMaxSize().padding(padding).background(Canvas), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Row(Modifier.padding(bottom=6.dp),verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("消息", fontSize = ReferenceGeometry.MessageTitle, fontWeight = FontWeight.Bold); Text("不错过任何重要的校园互动", style = MaterialTheme.typography.bodySmall) }
            TextButton(onReadAll) { Text("全部已读", fontSize = 12.sp, color = Muted) }
        } }
        item { WhiteCard { Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val labels = listOf("评论互动", "活动申请", "互助进度", "系统通知")
            val icons = listOf(ReferenceIcons.Chat, ReferenceIcons.People, ReferenceIcons.Clipboard, ReferenceIcons.Bell)
            labels.forEachIndexed { index, label ->
                Column(Modifier.weight(1f).clickable { selected = 1; category = index }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(Modifier.size(60.dp).background(listOf(TealPale,Color(0xFFFFF0E9),BluePale,Color(0xFFF2EAFE))[index],RoundedCornerShape(14.dp))) {
                        ReferenceArtwork(listOf(ReferenceArt.CommentIcon,ReferenceArt.EventIcon,ReferenceArt.ProgressIcon,ReferenceArt.NoticeIcon)[index],Modifier.fillMaxSize())
                        val hasUnread=notifications.any{!it.read && when(index){0->it.businessType=="POST";1->it.businessType=="ACTIVITY";2->it.businessType=="HELP";else->it.businessType !in listOf("POST","ACTIVITY","HELP")}}
                        if(hasUnread || (index==0&&LocalReferencePreview.current))Box(Modifier.align(Alignment.TopEnd).padding(top=6.dp,end=5.dp).size(9.dp).background(Color(0xFFFF4358),CircleShape))
                    }
                    Text(label, fontSize=13.sp, color = Ink, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        } } }
        item { Row(Modifier.fillMaxWidth()) {
            listOf("会话", "通知").forEachIndexed { index, label -> LineTab(label, selected == index, Modifier.weight(1f)) { selected = index; category = -1 } }
        } }
        if (selected == 0) {
            items(conversations, key = { it.id }) { conversation ->
                MessagePreview(conversation.title.take(1), conversation.title, conversation.lastMessage.ifBlank { "开始沟通吧" }, conversation.time, conversation.unread, onClick = { onOpenConversation(conversation) })
            }
            if (conversations.isEmpty()) item { EmptyState("暂时没有会话", "建立搭子或互助关系后，与同学在这里沟通。", ReferenceIcons.Chat) }

            item { Row(Modifier.fillMaxWidth().background(TealPale, RoundedCornerShape(14.dp)).clickable(onClick=onConversations).semantics {contentDescription="全部业务会话"}.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(ReferenceIcons.Chat, null, tint = Teal.copy(alpha = .55f), modifier = Modifier.size(48.dp))
                Column(Modifier.weight(1f)) { Text("通过申请后开启业务会话", style = MaterialTheme.typography.bodyMedium, color = TealDark, fontWeight = FontWeight.SemiBold); Text("为保护大家的隐私与安全，请在校园场景下友好沟通。", style = MaterialTheme.typography.bodySmall) }
            } }
        } else {
            if (category != -1) item { TextButton({ category = -1 }) { Text("查看全部通知") } }
            if (filtered.isEmpty()) item { EmptyState("暂无相关通知", "审核结果、申请进度和互动消息会出现在这里。", ReferenceIcons.Bell) }
            items(filtered, key = { it.id }) { notification ->
                MessagePreview(notification.title.take(1), notification.title, notification.body, notification.time, if (notification.read) 0 else 1, onClick = { onRead(notification) })
            }
        }
    }
}

@Composable
private fun MessagePreview(letter: String, title: String, preview: String, time: String, unread: Int, image: Int? = null,
    onClick: () -> Unit = {}) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (image != null) Image(painterResource(image), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(ReferenceGeometry.MessageAvatar).clip(CircleShape)) else RoundAvatar(letter, if (letter == "雨") AmberPale else BluePale, Modifier.size(ReferenceGeometry.MessageAvatar))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(preview, fontSize = 13.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(time, fontSize = 12.sp, color = Muted, maxLines = 2, modifier = Modifier.widthIn(max = 86.dp))
                if (unread > 0) Box(Modifier.size(10.dp).background(Color(0xFFFF4358), CircleShape))
            }
        }
        HorizontalDivider(color = Line)
}
