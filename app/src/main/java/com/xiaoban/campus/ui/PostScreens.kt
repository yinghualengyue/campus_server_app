@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaoban.campus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image as ImageIcon
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray


@Composable
fun PublishChoiceScreen(padding: PaddingValues, onBack: () -> Unit, onPost: () -> Unit, onActivity: () -> Unit, onHelp: () -> Unit, draftTitle: String = "") {
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("分享，让校园更有温度",Modifier.weight(1f),fontSize=22.sp,fontWeight=FontWeight.Bold);ReferenceArtwork(ReferenceArt.PublishPlane,Modifier.size(34.dp))}
                Text("记录生活 · 找到伙伴 · 传递善意", style = MaterialTheme.typography.bodySmall)
                ReferenceArtwork(ReferenceArt.PublishCampus, Modifier.fillMaxWidth().height(104.dp), crop = true)
            }
            PublishOption("发帖子", "分享校园新鲜事", onPost)
            PublishOption("找搭子", "一起自习、运动、参加活动", onActivity)
            PublishOption("校园互助", "借物、代取、答疑", onHelp)
            SectionHeading("最近草稿")
            if (draftTitle.isNotBlank()) WhiteCard(Modifier.fillMaxWidth().clickable(onClick = onPost)) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (LocalReferencePreview.current) ReferenceArtwork(ReferenceArt.LibraryThumb, Modifier.size(44.dp).clip(RoundedCornerShape(6.dp)), crop = true) else Icon(ReferenceIcons.Edit, null, tint = TealDark); Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(draftTitle, style = MaterialTheme.typography.titleMedium); Text("本机保存 · 继续编辑", style = MaterialTheme.typography.bodySmall) }
                    Icon(ReferenceIcons.Arrow, null, tint = Muted)
                }
            } else Text("还没有草稿。编辑帖子时可随时保存。", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Row(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ReferenceIcons.Shield, null, tint = TealDark)
                Text("完成校园认证后可发布。内容审核通过后公开展示，请保护个人隐私。", style = MaterialTheme.typography.bodySmall, color = TealDark)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PublishOption(title: String, caption: String, onClick: () -> Unit) {
    WhiteCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val sideArt = maxWidth / LocalDensity.current.fontScale >= 270.dp
            Box(Modifier.fillMaxWidth().heightIn(min = 136.dp).padding(14.dp)) {
                if (sideArt) ReferenceArtwork(when (title) { "发帖子" -> ReferenceArt.PublishPhotos; "找搭子" -> ReferenceArt.PublishStudents; else -> ReferenceArt.PublishHelp }, Modifier.align(Alignment.BottomEnd).width(if(title=="校园互助")112.dp else 124.dp).height(110.dp))
                Column(Modifier.fillMaxWidth(if (sideArt) .58f else 1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ReferenceArtwork(when (title) { "发帖子" -> ReferenceArt.PublishPostIcon; "找搭子" -> ReferenceArt.PublishPartnerIcon; else -> ReferenceArt.PublishHelpIcon }, Modifier.size(44.dp))
                        Column { Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text(caption, fontSize = 10.sp, color = Ink, maxLines = 2) }
                    }
                    Text(when (title) { "发帖子" -> "分享你的校园生活、学习心得、校园见闻，记录美好时刻。"; "找搭子" -> "寻找志同道合的伙伴，\n让校园生活更加有趣。"; else -> "发布你的互助需求，\n也用自己的力量帮助他人。" }, fontSize = 11.sp, lineHeight = 16.sp, color = Muted)
                }
                Box(Modifier.align(Alignment.BottomEnd).size(34.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) { Icon(ReferenceIcons.Arrow, null, tint = Ink, modifier = Modifier.size(19.dp)) }
            }
        }
    }
}

@Composable
fun PostComposerScreen(
    padding: PaddingValues,
    onBack: () -> Unit,
    onSaveDraft: () -> Unit,
    onSubmit: (String, String, String, List<String>, List<String>) -> Unit,
    userId: Long = 0,
    submitting: Boolean = false,
    previewSeed: Boolean = false,configuredCategories:List<Pair<String,String>>?=null
) {
    val context = LocalContext.current
    val drafts = remember(userId) { context.getSharedPreferences("campus_post_draft_$userId", Context.MODE_PRIVATE) }
    var title by rememberSaveable { mutableStateOf(if(previewSeed)"给图书馆自习区的一点建议" else drafts.getString("title", "").orEmpty()) }
    var body by rememberSaveable { mutableStateOf(if(previewSeed)"最近在图书馆自习时，发现靠窗的区域下午阳光比较强，部分同学会有些不适。建议可以考虑增加一些遮光帘或调整座位安排，让大家有更舒适的学习环境。图书馆一直是我们学习的好地方，希望能变得更好！" else drafts.getString("body", "").orEmpty()) }
    var category by rememberSaveable { mutableStateOf(drafts.getString("category", "校园生活").orEmpty()) }
    var topics by rememberSaveable { mutableStateOf(drafts.getString("topics", "").orEmpty()) }
    var photoJson by rememberSaveable { mutableStateOf(drafts.getString("photos", "[]").orEmpty()) }
    val photos = runCatching { JSONArray(photoJson).let { a -> List(a.length()) { a.getString(it) } } }.getOrDefault(emptyList())
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.take(3).forEach { uri -> runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
        photoJson = JSONArray((photos + uris.map { it.toString() }).distinct().take(3)).toString()
    }
    Column(Modifier.fillMaxSize().padding(padding).background(Color.White)) {
        ScreenBar("发帖子", onBack, trailing = { Text("存草稿", color = Teal, modifier = Modifier.clickable {
            drafts.edit().putString("title",title).putString("body",body).putString("category",category).putString("topics",topics).putString("photos",photoJson).apply(); onSaveDraft()
        }, fontWeight = FontWeight.SemiBold) })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BasicTextField(value = title, onValueChange = { title = it }, textStyle = MaterialTheme.typography.titleLarge.copy(color = Ink),
                decorationBox = { inner -> Box(Modifier.fillMaxWidth().padding(vertical = 14.dp)) { if (title.isBlank()) Text("给帖子起个标题", style = MaterialTheme.typography.titleLarge, color = Muted); inner() } })
            HorizontalDivider(color = Line)

            BasicTextField(value = body, onValueChange = { if (it.length <= 3000) body = it }, textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink), modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                decorationBox = { inner -> Box { if (body.isBlank()) Text("说说你想分享的内容…", style = MaterialTheme.typography.bodyLarge, color = Muted); inner() } })
            Text("${body.length}/3000", style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.End))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("添加照片", style = MaterialTheme.typography.titleMedium)
                Text("（${photos.size}/3）", style = MaterialTheme.typography.bodyMedium, color = Muted)
                Spacer(Modifier.weight(1f)); Text("最多3张", fontSize = 12.sp, color = Muted)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if(previewSeed&&photos.isEmpty())ReferenceArtwork(ReferenceArt.LibraryDetail,Modifier.size(112.dp).clip(RoundedCornerShape(9.dp)),crop=true)
                photos.forEach { uri -> MediaImage(uri, Modifier.size(112.dp).clip(RoundedCornerShape(12.dp)).clickable { photoJson = JSONArray(photos.filter { it != uri }).toString() }) }
                if (photos.size < 3) Box(Modifier.size(112.dp).border(1.dp, Line, RoundedCornerShape(12.dp)).clickable { picker.launch(arrayOf("image/*")) }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("＋", fontSize = 30.sp, color = Teal)
                        Text("添加照片", fontSize = 12.sp, color = Teal)
                    }
                }
            }
            if (photos.isNotEmpty()) Text("点击图片可移除", fontSize = 12.sp, color = Muted)
            HorizontalDivider(color = Line)
            if(configuredCategories!=null)ConfiguredCategoryPicker(category,configuredCategories){category=it} else ComposerSetting(ReferenceIcons.Category, "分类", category, { category = if (category == "校园生活") "学习经验" else "校园生活" })
            AppTextField(topics, { topics = it.take(150) }, "话题", "多个话题用空格分隔")
            Text("ⓘ 请勿发布联系方式、代写代考等违规内容", fontSize = 12.sp, color = Amber, modifier = Modifier.fillMaxWidth().background(AmberPale, RoundedCornerShape(12.dp)).padding(11.dp))
        }
        Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("提交后审核通过即可见", Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.bodySmall)
            PrimaryAction(if(submitting) "正在上传和发布…" else "提交审核", onClick = { if(!submitting) onSubmit(title, body, category, photos, topics.split(Regex("\\s+")).filter(String::isNotBlank).map { it.removePrefix("#") }.take(5)) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ComposerStep(number: String, label: String, selected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(20.dp).background(if (selected) Teal else Line, CircleShape), contentAlignment = Alignment.Center) { Text(number, fontSize = 12.sp, color = Color.White) }
        Text(label, fontSize = 12.sp, color = if (selected) TealDark else Muted)
    }
}

@Composable
private fun RowScope.StepLine() { Box(Modifier.weight(1f).padding(horizontal = 8.dp).height(1.dp).background(Line)) }

@Composable
private fun ComposerSetting(icon: ImageVector, title: String, selected: String, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Teal, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text(selected, style = MaterialTheme.typography.bodyMedium, color = Muted); Spacer(Modifier.width(8.dp)); Text("›", fontSize = 22.sp, color = Muted)
    }
    HorizontalDivider(color = Line)
}

@Composable
fun PostDetailScreen(padding: PaddingValues, post: Post, comments: List<CampusComment>, onBack: () -> Unit,
    onActivity: () -> Unit, onLike: () -> Unit, onFavorite: () -> Unit, onComment: (String) -> Unit, onReport: () -> Unit = {},currentUserId: Long=0,onEdit: (() -> Unit)?=null,onDelete: (() -> Unit)?=null,onDeleteComment: ((CampusComment)->Unit)?=null,onReportComment:((CampusComment)->Unit)?=null,onReportUser:((Long)->Unit)?=null) {
    val context = LocalContext.current
    var commentText by rememberSaveable { mutableStateOf("") }
    var more by remember { mutableStateOf(false) }
    val sharePost = { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type="text/plain";putExtra(Intent.EXTRA_TEXT,"${post.title}\n${post.body}\n校伴帖子 #${post.id}") },"分享帖子")) }
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("帖子详情", onBack, trailing = { Box {
            IconButton({more=true}) { Icon(ReferenceIcons.More, "更多操作", tint=Ink, modifier=Modifier.size(19.dp)) }
            DropdownMenu(more,{more=false}) {
                if(currentUserId==post.authorId && onEdit!=null)DropdownMenuItem(text={Text("修订与审核记录")},onClick={more=false;onEdit()})
                if(currentUserId==post.authorId && post.postStatus!="DELETED" && onDelete!=null)DropdownMenuItem(text={Text("删除本人帖子")},onClick={more=false;onDelete()})
                DropdownMenuItem(text={Text("举报")},onClick={more=false;onReport()})
                DropdownMenuItem(text={Text("分享")},onClick={more=false;sharePost()})
            }
        } })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundAvatar(post.author.take(1), modifier = Modifier.size(40.dp)); Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) { Text(post.author, fontSize=14.sp, fontWeight=FontWeight.SemiBold); Text("${post.time} · ${post.category}", fontSize=11.sp, lineHeight=16.sp, color=Muted) }
            }
            if(post.postStatus=="DELETED")Text("此帖子已由作者删除，当前仅展示本人的历史内容，不能恢复或互动。",color=Muted)
            else if(post.restricted)Text("此帖子存在下架限制，公开展示与互动已停止。",color=Muted)
            Text(post.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (post.image != null && post.imageUrls.isEmpty()) PostPhoto(post, Modifier.fillMaxWidth().aspectRatio(1.46f).clip(RoundedCornerShape(7.dp)), detail = true)
            post.imageUrls.forEach { MediaImage(it, Modifier.fillMaxWidth().aspectRatio(1.5f).clip(RoundedCornerShape(16.dp))) }
            Text(post.body, fontSize=12.sp,lineHeight=18.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { post.topics.forEach { Pill("#${it}", tint = TealDark, background = TealPale) } }
            if (post.activityLink) {
                Row(Modifier.fillMaxWidth().background(BluePale, RoundedCornerShape(14.dp)).clickable(onClick = onActivity).padding(13.dp), verticalAlignment = Alignment.CenterVertically) { Icon(ReferenceIcons.People, contentDescription = null, tint = TealDark); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("关联搭子活动", style = MaterialTheme.typography.titleMedium); Text("打开与本帖关联的搭子活动", fontSize = 12.sp, color = Muted) }; Text("查看详情 ›", color = TealDark, fontSize = 12.sp) }
            }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                Icon(ReferenceIcons.Heart,null,tint=Ink,modifier=Modifier.size(18.dp));Text(post.likes.toString(),fontSize=12.sp)
                Spacer(Modifier.width(18.dp));Icon(ReferenceIcons.Chat,null,tint=Ink,modifier=Modifier.size(18.dp));Text(post.comments.toString(),fontSize=12.sp)
                Spacer(Modifier.weight(1f));TextButton(sharePost) {Icon(ReferenceIcons.Share,null,tint=Ink,modifier=Modifier.size(18.dp));Spacer(Modifier.width(5.dp));Text("分享",fontSize=12.sp,color=Ink)}
            }
            HorizontalDivider(color = Line)
            Row(verticalAlignment = Alignment.CenterVertically) { Text("全部评论（${post.comments}）", fontSize=14.sp, fontWeight=FontWeight.SemiBold); Spacer(Modifier.weight(1f)); Text("按热度", fontSize = 11.sp, color = Muted) }
            if (comments.isEmpty()) Text("还没有评论，来留下第一条友善评论吧", color = Muted)
            comments.forEach { item ->
                CommentRow(item.author, item.content, item.time)
                if(item.authorId!=currentUserId&&onReportComment!=null)Row{TextButton({onReportComment(item)}){Text("举报评论")};if(onReportUser!=null&&item.authorId>0)TextButton({onReportUser(item.authorId)}){Text("举报账号")}}
                if(item.authorId==currentUserId&&onDeleteComment!=null)TextButton({onDeleteComment(item)}){Text("删除本人评论")}
                HorizontalDivider(color = Line)
            }
        }
        if(!post.restricted&&post.postStatus=="PUBLISHED"&&post.moderationStatus=="APPROVED")Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicTextField(commentText, { commentText = it.take(500) }, singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color=Ink),
                modifier = Modifier.weight(1f).background(Canvas, RoundedCornerShape(24.dp)).padding(horizontal = 14.dp, vertical = 11.dp),
                decorationBox = { inner -> if (commentText.isBlank()) Text("友善评论一下…", color = Muted); inner() })
            Text("发送", color = TealDark, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { if (commentText.isNotBlank()) { onComment(commentText.trim()); commentText = "" } }.padding(6.dp))
            IconButton(onClick = onLike) { Icon(if (post.liked) ReferenceIcons.HeartFilled else ReferenceIcons.Heart,
                contentDescription = "点赞", tint = if (post.liked) Color(0xFFE45D6A) else Muted) }
            IconButton(onClick = onFavorite) { Icon(if (post.favorited) ReferenceIcons.BookmarkFilled else ReferenceIcons.Bookmark,
                contentDescription = "收藏", tint = if (post.favorited) TealDark else Muted) }
        }
    }
}

@Composable
private fun CommentRow(author: String, content: String, time: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        RoundAvatar(author.take(1), modifier = Modifier.size(32.dp)); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Row { Text(author, fontSize=12.sp, fontWeight=FontWeight.SemiBold, modifier = Modifier.weight(1f)); Text(time, fontSize = 10.sp, color = Muted) }; Text(content, fontSize=12.sp, lineHeight=18.sp) }
    }
}

@Composable
private fun DetailAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(Modifier.clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = Muted)
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

