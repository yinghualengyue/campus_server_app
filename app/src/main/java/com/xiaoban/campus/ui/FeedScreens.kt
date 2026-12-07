@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaoban.campus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R

@Composable
fun HomeScreen(
    padding: PaddingValues,
    nickname: String,
    campus: String,
    posts: List<Post>,
    activities: List<PartnerActivity>,
    helpTasks: List<HelpTask>,
    onSearch: () -> Unit,
    onPost: (Long) -> Unit,
    onActivity: (Long) -> Unit,
    onHelp: (Long) -> Unit,
    onPublish: () -> Unit,
    onNotifications: () -> Unit,
    onSquareTab: (Int) -> Unit,
    onRefresh: () -> Unit,announcementTitle:String?=null,onCampusInformation:(()->Unit)?=null
) {
    var selectedFeed by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).background(Canvas),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().padding(horizontal=4.dp).padding(bottom=4.dp)) {
                val showCampusArt=LocalDensity.current.fontScale<=1.05f
                if(showCampusArt)ReferenceArtwork(ReferenceArt.HomeCampus, Modifier.align(Alignment.BottomEnd).width(110.dp).height(52.dp))
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(Modifier.fillMaxWidth().padding(end=48.dp),verticalAlignment = Alignment.CenterVertically) {
                        Text("校伴", color = TealDark, fontSize = ReferenceGeometry.HomeBrand, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(18.dp)); Text("校园生活 · 因你更美好", fontSize = 11.sp, color = Muted)
                    }
                    Text("${if(LocalReferencePreview.current) "早上好" else when(java.time.LocalTime.now().hour){in 5..11->"早上好";in 12..17->"下午好";else->"晚上好"}}，${nickname.ifBlank { "同学" }}", modifier=Modifier.padding(end=if(showCampusArt)118.dp else 0.dp),fontSize = ReferenceGeometry.Greeting, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().padding(end=if(showCampusArt)118.dp else 0.dp),verticalAlignment = Alignment.CenterVertically) {
                        Icon(ReferenceIcons.Location, null, tint = Teal, modifier = Modifier.size(19.dp))
                        Text(if (LocalReferencePreview.current) "示例大学 · $campus" else campus.ifBlank { "校园" }, fontSize = 13.sp, color = Muted)
                    }
                }
                IconButton(onClick = onNotifications, modifier = Modifier.align(Alignment.TopEnd)) { Icon(ReferenceIcons.Bell, "通知", tint = Ink, modifier = Modifier.size(21.dp)) }
            }
        }
        item { Column(Modifier.padding(horizontal=4.dp)) { SearchBar("搜索校园里的新鲜事", onSearch);Spacer(Modifier.height(6.dp)) } }
        item { CampusBanner("让校园里的\n连接更可靠", "真实校园 · 真诚互助 · 更好同行") }
        item {
            WhiteCard { BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                val columns = if (maxWidth / LocalDensity.current.fontScale < 300.dp) 2 else 3
                if (columns == 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickEntry("校园帖子", "分享校园生活", ReferenceIcons.Edit, TealPale, TealDark, Modifier.weight(1f), { onSquareTab(0) })
                        QuickEntry("找搭子", "遇见同频伙伴", ReferenceIcons.People, BluePale, Color(0xFF517E9E), Modifier.weight(1f), { onSquareTab(1) })
                        QuickEntry("校园互助", "互帮互助成长", ReferenceIcons.Heart, Color(0xFFFAECE6), Color(0xFFB06C54), Modifier.weight(1f), { onSquareTab(2) })
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuickEntry("校园帖子", "分享校园生活", ReferenceIcons.Edit, TealPale, TealDark, Modifier.weight(1f), { onSquareTab(0) })
                            QuickEntry("找搭子", "遇见同频伙伴", ReferenceIcons.People, BluePale, Color(0xFF517E9E), Modifier.weight(1f), { onSquareTab(1) })
                        }
                        QuickEntry("校园互助", "互帮互助成长", ReferenceIcons.Heart, Color(0xFFFAECE6), Color(0xFFB06C54), Modifier.fillMaxWidth(), { onSquareTab(2) }, horizontal = true)
                    }
                }
            } }
        }
        item {
            Row(Modifier.fillMaxWidth().background(AmberPale, RoundedCornerShape(10.dp)).clickable(onClick = onCampusInformation ?: onNotifications).padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(ReferenceIcons.Announcement, null, tint = Amber, modifier = Modifier.size(16.dp))
                Text("校园公告", Modifier.padding(horizontal = 6.dp), fontSize = 11.sp, color = Amber)
                Text(if (LocalReferencePreview.current) "关于图书馆期末开放时间的通知" else announcementTitle ?: "查看当前有效校园公告", Modifier.weight(1f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(ReferenceIcons.Next, null, modifier = Modifier.size(12.dp), tint = Ink)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal=4.dp).heightIn(min=38.dp),verticalAlignment=Alignment.CenterVertically) { Text("校园动态",Modifier.weight(1f),fontSize=19.sp,fontWeight=FontWeight.Bold);Text("查看更多 ›",Modifier.clickable{onRefresh();onSquareTab(0)}.padding(vertical=10.dp),fontSize=11.sp,color=Muted) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("帖子", "搭子", "互助").forEachIndexed { index, label ->
                    LineTab(label, selectedFeed == index, Modifier.weight(1f)) { selectedFeed = index }
                }
            }
        }
        if (selectedFeed == 0 && posts.isNotEmpty()) {
            item { PostCard(posts.first(), onOpen = { onPost(posts.first().id) }, compact = true) }
        }
        if ((selectedFeed == 0 || selectedFeed == 1) && activities.isNotEmpty()) {
            item { ActivityCard(activities.first(), onOpen = { onActivity(activities.first().id) }, compact = true) }
        }
        if (selectedFeed == 2 && helpTasks.isNotEmpty()) {
            item { HelpCard(helpTasks.first(), onOpen = { onHelp(helpTasks.first().id) }) }
        }
    }
}

@Composable
fun SquareScreen(
    padding: PaddingValues,
    posts: List<Post>,
    activities: List<PartnerActivity>,
    helpTasks: List<HelpTask>,
    initialTab: Int,
    onTabChanged: (Int) -> Unit,
    onPost: (Long) -> Unit,
    onActivity: (Long) -> Unit,
    onHelp: (Long) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var filters by remember { mutableStateOf(false) }
    var sort by rememberSaveable { mutableIntStateOf(0) }
    var category by rememberSaveable { mutableIntStateOf(0) }
    val categoryNames = listOf("全部", "校园生活", "学习经验", "竞赛交流", "运动健身", "兴趣爱好")
    val visiblePosts = posts.filter { category == 0 || it.category == categoryNames[category] }
        .let { list -> when (sort) { 1 -> list.sortedByDescending { it.likes + it.comments * 2 }; else -> list.sortedByDescending { it.id } } }
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 11.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("发现", fontSize = ReferenceGeometry.DiscoverTitle, fontWeight = FontWeight.Bold)
                Text("发现校园里的更多精彩", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            IconButton(onClick = onSearch) { Icon(ReferenceIcons.Search, contentDescription = "搜索", tint = Ink, modifier=Modifier.size(21.dp)) }
            
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            val tabs = listOf(Triple("帖子", ReferenceIcons.Edit, 0), Triple("找搭子", ReferenceIcons.People, 1), Triple("校园互助", ReferenceIcons.Heart, 2))
            tabs.forEach { (label, icon, index) ->
                SquareTab(label, icon, tab == index, Modifier.weight(1f)) { tab = index; onTabChanged(index) }
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if(tab==0)item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("最新", "热门").forEachIndexed { index, label ->
                        SelectChip(label, sort == index) { sort = index }
                    }
                }
            }
            if (tab == 0) {
                item {
                    WhiteCard { Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1, 2, 4, 5).forEachIndexed { artIndex, index ->
                            Column(Modifier.weight(1f).heightIn(min = 80.dp).clickable { category = if(category == index) 0 else index }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                ReferenceArtwork(listOf(ReferenceArt.LivingIcon, ReferenceArt.StudyIcon, ReferenceArt.SportIcon, ReferenceArt.HobbyIcon)[artIndex], Modifier.size(48.dp))
                                Text(listOf("生活", "学习", "运动", "兴趣")[artIndex], fontSize = 12.sp, color = if (category == index) Teal else Ink)
                            }
                        }
                    } }
                }
                itemsIndexed(visiblePosts, key = { _, post -> post.id }) { index, post -> PostCard(post, onOpen = { onPost(post.id) }, compact=index>0, photoRight=index>0) }
                                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (category == 0) "校园里的新鲜事" else categoryNames[category], Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Box {
                            IconButton({ filters = true }) { Icon(ReferenceIcons.Filter, "全部分类", tint = Muted, modifier = Modifier.size(18.dp)) }
                            DropdownMenu(filters, { filters = false }) { categoryNames.forEachIndexed { index, label -> DropdownMenuItem(text = { Text(label) }, onClick = { category = index; filters = false }) } }
                        }
                        IconButton(onRefresh) { Icon(ReferenceIcons.Refresh, "刷新", tint = Muted, modifier = Modifier.size(18.dp)) }
                    }
                }
                if (visiblePosts.isEmpty()) item { PrototypeEmptyState(ReferenceIcons.Edit, "还没有相关帖子", "换个分类看看，或者发布第一条内容。") }
            } else if (tab == 1) {
                items(activities, key = { it.id }) { activity -> ActivityCard(activity, onOpen = { onActivity(activity.id) }) }
                if (activities.isEmpty()) item { PrototypeEmptyState(ReferenceIcons.People, "还没有搭子活动", "发起一个活动，找到同频的校园伙伴。") }
            } else {
                items(helpTasks, key = { it.id }) { task -> HelpCard(task, onOpen = { onHelp(task.id) }) }
                if (helpTasks.isEmpty()) item { PrototypeEmptyState(ReferenceIcons.Heart, "还没有互助需求", "需要帮助时可以在这里发布，校园温暖就在身边。") }
            }
        }
    }
}

@Composable
private fun PrototypeEmptyState(icon: ImageVector, title: String, caption: String) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFFF2F9FB), RoundedCornerShape(18.dp)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(Modifier.size(42.dp).background(Color.White, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = TealDark, modifier = Modifier.size(24.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(caption, fontSize = 12.sp, color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}


@Composable
private fun SquareTab(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.heightIn(min = 48.dp).clickable(onClick = onClick).padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = if (selected) TealDark else Muted, textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth(.6f).height(3.dp).background(if (selected) Teal else Color.Transparent, RoundedCornerShape(2.dp)))
    }
}

@Composable
private fun SquarePostCard(post: Post, onOpen: () -> Unit) = PostCard(post, onOpen)

@Composable
private fun CategoryChip(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.width(68.dp).heightIn(min = 68.dp).clickable(onClick = onClick).padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        val color = when(label) { "校园生活" -> AmberPale; "学习经验" -> BluePale; "竞赛交流" -> Color(0xFFF0EBF7); "运动健身" -> TealPale; "兴趣爱好" -> Color(0xFFFAECE6); else -> TealPale }
        val tint = when(label) { "校园生活" -> Amber; "学习经验" -> Color(0xFF517E9E); "竞赛交流" -> Color(0xFF8270A1); "兴趣爱好" -> Color(0xFFB06C54); else -> TealDark }
        ColoredBadge(icon, color, tint)
        Text(label, fontSize = 12.sp, color = if (selected) TealDark else Ink, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SearchBar(placeholder: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 42.dp).background(Color.White, RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ReferenceIcons.Search, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(13.dp))
        Text(placeholder, fontSize = 15.sp, color = Muted)
    }
}

@Composable
private fun QuickEntry(title: String, caption: String, icon: ImageVector, background: Color, tint: Color, modifier: Modifier, onClick: () -> Unit, horizontal: Boolean = false) {
    if (horizontal) {
        Row(modifier.heightIn(min = 64.dp).clickable(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReferenceArtwork(when (title) { "校园帖子" -> ReferenceArt.PostIcon; "找搭子" -> ReferenceArt.PartnerIcon; else -> ReferenceArt.HelpIcon }, Modifier.size(44.dp))
            Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.bodyMedium); Text(caption, style = MaterialTheme.typography.bodySmall) }
        }
    } else Column(modifier.heightIn(min = 100.dp).clickable(onClick = onClick).padding(horizontal = 5.dp, vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ReferenceArtwork(when (title) { "校园帖子" -> ReferenceArt.PostIcon; "找搭子" -> ReferenceArt.PartnerIcon; else -> ReferenceArt.HelpIcon }, Modifier.size(ReferenceGeometry.QuickIcon))
        Text(title, fontSize=ReferenceGeometry.QuickTitle, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(caption, fontSize = 12.sp, color = Muted, maxLines = 2, textAlign = TextAlign.Center)
    }
}

@Composable
fun SelectChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.heightIn(min = 32.dp).background(if (selected) TealPale else Color.White, RoundedCornerShape(50)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) TealDark else Muted, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}
