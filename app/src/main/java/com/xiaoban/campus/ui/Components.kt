@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaoban.campus.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.Page
import com.xiaoban.campus.R

@Composable
fun BottomBar(selected: Page, onSelect: (Page) -> Unit) {
    val items = listOf(Page.HOME to "首页", Page.SQUARE to "发现", Page.PUBLISH to "发布", Page.MESSAGES to "消息", Page.MY to "我的")
    Column(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding()) {
        HorizontalDivider(color = Line)
        Row(Modifier.fillMaxWidth()) {
            items.forEach { (page, label) ->
                Column(Modifier.weight(1f).heightIn(min = 48.dp).clickable { onSelect(page) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val tint = if (selected == page) Teal else Color(0xFF556579)
                    if (page == Page.PUBLISH) Box(Modifier.size(26.dp).background(Teal, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(ReferenceIcons.Plus, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    } else Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                        Icon(when (page) { Page.HOME -> if (selected == page) ReferenceIcons.HomeFilled else ReferenceIcons.Home; Page.SQUARE -> if (selected == page) ReferenceIcons.DiscoverFilled else ReferenceIcons.Discover; Page.MESSAGES -> if (selected == page) ReferenceIcons.ChatFilled else ReferenceIcons.Chat; else -> if (selected == page) ReferenceIcons.PersonFilled else ReferenceIcons.Person }, null, tint = tint, modifier = Modifier.size(22.dp))
                    }
                    Text(label, fontSize = 11.sp, lineHeight = 14.sp, color = tint, fontWeight = if (selected == page) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

/** Compact underline tabs grow with accessibility fonts. */
@Composable
fun LineTab(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.heightIn(min = 40.dp).clickable(onClick = onClick).padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = if (selected) TealDark else Muted, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Box(Modifier.fillMaxWidth(.86f).height(2.dp).background(if (selected) Teal else Color.Transparent, CircleShape))
    }
}

@Composable
fun ColoredBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color = TealPale, tint: Color = TealDark) {
    Box(Modifier.size(36.dp).background(color, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun ScreenBar(title: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Text(title, modifier = Modifier.fillMaxWidth().padding(horizontal = 56.dp, vertical = 10.dp), style = referenceTextStyle(ReferenceGeometry.ScreenTitle,24.sp,FontWeight.SemiBold), maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) { Icon(ReferenceIcons.Back, contentDescription = "返回", tint = Ink, modifier = Modifier.size(22.dp)) }
        Box(Modifier.align(Alignment.CenterEnd).widthIn(min = 48.dp, max = 80.dp), contentAlignment = Alignment.Center) { trailing() }
    }
}

@Composable
fun RoundAvatar(letter: String, color: Color = BluePale, modifier: Modifier = Modifier) {
    Box(modifier.size(40.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
        if (LocalReferencePreview.current) ReferenceArtwork(when (letter) {
            "林", "我" -> ReferenceArt.ProfilePortrait
            "夏", "羽" -> ReferenceArt.ChatPortrait4
            "学" -> ReferenceArt.ChatPortrait1
            "图" -> ReferenceArt.ChatPortrait2
            "阳" -> ReferenceArt.ChatPortrait3
            else -> ReferenceArt.AuthorPortrait
        }, Modifier.fillMaxSize().clip(CircleShape), crop = true)
        else Text(letter, style = MaterialTheme.typography.titleMedium, color = TealDark)
    }
}

@Composable
fun PrimaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Teal)) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun SecondaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Line)) {
        Text(label, color = TealDark, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun PostCard(post: Post, onOpen: () -> Unit, compact: Boolean = false, photoRight: Boolean = false) {
    WhiteCard(Modifier.fillMaxWidth().clickable(onClick=onOpen)) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                RoundAvatar(post.author.take(1),modifier=Modifier.size(32.dp))
                Column(Modifier.weight(1f)){Text(post.author,fontSize=12.sp,fontWeight=FontWeight.SemiBold);Text("${post.time} · ${post.category}",fontSize=10.sp,lineHeight=14.sp,color=Muted)}
                if(post.moderationStatus!="APPROVED")Pill(moderationLabel(post.moderationStatus),Amber,AmberPale)
                else Icon(ReferenceIcons.More,null,tint=Ink,modifier=Modifier.size(17.dp))
            }
            val hasPhoto=post.image!=null||post.imageUrls.isNotEmpty()||post.referencePhoto!=null
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val side=compact&&hasPhoto&&maxWidth/LocalDensity.current.fontScale>=240.dp
                if(side)Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    if(!photoRight) PostPhoto(post,Modifier.width(100.dp).height(84.dp).clip(RoundedCornerShape(7.dp)),compact=true)
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text(post.title,fontSize=14.sp,lineHeight=20.sp,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)
                        Text(post.body,fontSize=11.sp,lineHeight=16.sp,color=Muted,maxLines=2,overflow=TextOverflow.Ellipsis)
                        PostMetrics(post)
                    }
                    if(photoRight) PostPhoto(post,Modifier.width(100.dp).height(84.dp).clip(RoundedCornerShape(7.dp)),compact=true)
                } else Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    if(hasPhoto)PostPhoto(post,Modifier.fillMaxWidth().aspectRatio(2.46f).clip(RoundedCornerShape(7.dp)))
                    Text(post.title,fontSize=15.sp,lineHeight=21.sp,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)
                    Text(post.body,style=MaterialTheme.typography.bodySmall,maxLines=if(compact)2 else 3,overflow=TextOverflow.Ellipsis)
                    if(post.activityLink)Pill("找搭子",TealDark,TealPale)
                    PostMetrics(post)
                }
            }
        }
    }
}

@Composable
private fun PostMetrics(post: Post) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
        Icon(ReferenceIcons.Heart,null,tint=Ink,modifier=Modifier.size(15.dp));Text(post.likes.toString(),fontSize=10.sp,color=Ink)
        Spacer(Modifier.weight(1f));Icon(ReferenceIcons.Chat,null,tint=Ink,modifier=Modifier.size(15.dp));Text(post.comments.toString(),fontSize=10.sp,color=Ink)
        Spacer(Modifier.weight(1f));Icon(ReferenceIcons.Bookmark,null,tint=Ink,modifier=Modifier.size(15.dp))
        if(LocalReferencePreview.current)Text("28",fontSize=10.sp,color=Ink)
    }
}

@Composable
fun PostPhoto(post: Post, modifier: Modifier, detail: Boolean = false, compact: Boolean = false) {
    if (post.imageUrls.isNotEmpty()) MediaImage(post.imageUrls.first(), modifier)
    else if (post.referencePhoto != null) ReferenceArtwork(post.referencePhoto, modifier, crop = true)
    else if (post.image == R.drawable.library_study) ReferenceArtwork(if (detail) ReferenceArt.LibraryDetail else if (compact) ReferenceArt.LibraryThumb else ReferenceArt.StudyPhoto, modifier, crop = true)
    else post.image?.let { Image(painterResource(it), "帖子配图", modifier, contentScale = ContentScale.Crop) }
}

@Composable
fun ActivityCard(activity: PartnerActivity, onOpen: () -> Unit, compact: Boolean = false) {
    WhiteCard(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundAvatar(activity.author.take(1), modifier = Modifier.size(28.dp)); Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(activity.author, fontSize=12.sp, fontWeight=FontWeight.SemiBold)
                    Text(activity.time, fontSize=10.sp,lineHeight=14.sp,color=Muted)
                }
                Pill(if (activity.moderationStatus == "APPROVED") "找搭子" else moderationLabel(activity.moderationStatus), TealDark, BluePale)
            }
            Text(activity.title, style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
            Text(activity.description, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if(compact) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                Icon(ReferenceIcons.People,null,tint=Muted,modifier=Modifier.size(16.dp));Text("${activity.currentMembers}/${activity.maxMembers} 人",fontSize=11.sp,color=Muted)
                Spacer(Modifier.weight(1f));Text("查看报名 ›",fontSize=11.sp,color=TealDark)
            } else {
                Row(verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(8.dp)){Icon(ReferenceIcons.Clock,null,Modifier.size(18.dp),tint=TealDark);Text(activity.eventTime,Modifier.weight(1f),style=MaterialTheme.typography.bodyMedium)}
                Row(verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(8.dp)){Icon(ReferenceIcons.Location,null,Modifier.size(18.dp),tint=TealDark);Text(activity.location,Modifier.weight(1f),style=MaterialTheme.typography.bodyMedium)}
                Text("${activity.currentMembers}/${activity.maxMembers} 人 · 剩余 ${(activity.maxMembers-activity.currentMembers).coerceAtLeast(0)} 个名额",style=MaterialTheme.typography.bodySmall,color=TealDark)
            }
        }
    }
}

@Composable
fun HelpCard(task: HelpTask, onOpen: () -> Unit) {
    WhiteCard(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundAvatar(task.author.take(1), AmberPale)
                Spacer(Modifier.width(10.dp))
                Text(task.author, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (task.moderationStatus != "APPROVED") {
                    Pill(moderationLabel(task.moderationStatus), tint = Amber, background = AmberPale)
                    Spacer(Modifier.width(6.dp))
                }
                Pill(task.status, tint = Amber, background = AmberPale)
            }
            Text(task.title, style = MaterialTheme.typography.titleLarge)
            Text("${task.expectedTime} · ${task.location}", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("+${task.points}积分", style = MaterialTheme.typography.titleMedium, color = Amber, modifier = Modifier.weight(1f))
                Text("查看详情 ›", style = MaterialTheme.typography.labelLarge, color = Teal)
            }
        }
    }
}

private fun moderationLabel(status: String): String = when (status) {
    "PENDING" -> "审核中"
    "REJECTED" -> "已驳回"
    else -> status
}

@Composable
fun IconInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, extra: String? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = Muted, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.widthIn(max = 86.dp))
        Column(Modifier.weight(1f)) {
            Text(value, style = MaterialTheme.typography.titleMedium)
            if (extra != null) Text(extra, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
    }
}
