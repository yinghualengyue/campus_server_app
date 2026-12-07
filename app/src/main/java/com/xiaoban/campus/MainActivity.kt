package com.xiaoban.campus

import com.xiaoban.campus.ui.PublishTimeRules

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.isActive
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import com.xiaoban.campus.ui.ResponsiveAppFrame
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.xiaoban.campus.data.CampusApiClient
import com.xiaoban.campus.data.CampusApiException
import com.xiaoban.campus.data.PointAccount
import com.xiaoban.campus.data.PointLedger
import com.xiaoban.campus.data.IdentityState
import com.xiaoban.campus.data.Conversation
import com.xiaoban.campus.data.ChatMessage
import com.xiaoban.campus.ui.AuthForm
import com.xiaoban.campus.ui.AuthScreen
import com.xiaoban.campus.ui.ActivityDetailScreen
import com.xiaoban.campus.ui.ActivityComposerScreen
import com.xiaoban.campus.ui.CampusStore
import com.xiaoban.campus.ui.CampusComment
import com.xiaoban.campus.ui.CampusNotification
import com.xiaoban.campus.ui.CampusApplication
import com.xiaoban.campus.ui.BottomBar
import com.xiaoban.campus.ui.HelpDetailScreen
import com.xiaoban.campus.ui.HelpComposerScreen
import com.xiaoban.campus.ui.HomeScreen
import com.xiaoban.campus.ui.ReceivedReviewsScreen
import com.xiaoban.campus.ui.ReportEvidenceScreen
import com.xiaoban.campus.ui.CampusInformationScreen
import com.xiaoban.campus.ui.DecisionAppealScreen
import com.xiaoban.campus.ui.ModerationResultsScreen
import com.xiaoban.campus.ui.PublishingResultScreen
import com.xiaoban.campus.ui.MessageScreen
import com.xiaoban.campus.ui.MyScreen
import com.xiaoban.campus.ui.PostComposerScreen
import com.xiaoban.campus.ui.HelpFulfilmentScreen
import com.xiaoban.campus.ui.PostRevisionScreen
import com.xiaoban.campus.ui.PostDetailScreen
import com.xiaoban.campus.ui.PublishChoiceScreen
import com.xiaoban.campus.ui.SearchScreen
import com.xiaoban.campus.ui.OnlineSearchScreen
import com.xiaoban.campus.ui.SquareScreen
import com.xiaoban.campus.ui.XiaoBanTheme
import com.xiaoban.campus.ui.IdentityScreen
import com.xiaoban.campus.ui.PointsScreen
import com.xiaoban.campus.ui.SafetyScreen
import com.xiaoban.campus.ui.ConversationListScreen
import com.xiaoban.campus.ui.ChatScreen
import com.xiaoban.campus.ui.ReviewScreen
import com.xiaoban.campus.ui.ActivityManageScreen
import com.xiaoban.campus.ui.MyContentScreen
import com.xiaoban.campus.ui.SettingsScreen
import com.xiaoban.campus.ui.AccountClosureScreen
import com.xiaoban.campus.ui.RestrictedAccountScreen
import com.xiaoban.campus.ui.EmptyDetailScreen
import com.xiaoban.campus.ui.SafetyHubScreen
import com.xiaoban.campus.data.ActivityLifecycle
import com.xiaoban.campus.data.ActivityCode
import com.xiaoban.campus.data.prepareImageUpload
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

enum class Page { HOME, SQUARE, SEARCH, PUBLISH, POST_COMPOSER, ACTIVITY_COMPOSER, HELP_COMPOSER, ACTIVITY_DETAIL, HELP_DETAIL, POST_DETAIL, MESSAGES, MY, IDENTITY, POINTS, SAFETY, CONVERSATIONS, CHAT, REVIEW, ACTIVITY_MANAGE, SETTINGS, MY_CONTENT, PUBLISH_RESULT, ACCOUNT_CLOSURE, POST_REVISION, HELP_FULFILMENT, MODERATION_RESULTS, DECISION_APPEAL, CAMPUS_INFORMATION, REPORT_EVIDENCE, RECEIVED_REVIEWS }

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                val client=CampusApiClient(applicationContext)
                while(isActive){
                    runCatching{client.refreshConnection()}.onSuccess{com.xiaoban.campus.update.AppUpdates.check(it)}
                    delay(4000)
                }
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(0xFFF6F8F5.toInt(), 0xFFF6F8F5.toInt())
        )
        setContent { XiaoBanTheme { ResponsiveAppFrame { XiaoBanApp() } } }
    }
}

@Composable
private fun XiaoBanApp() {
    val context = LocalContext.current
    val api = remember { CampusApiClient(context.applicationContext) }
    LaunchedEffect(api.baseUrl,api.connectionReady) { if(api.connectionReady)com.xiaoban.campus.update.AppUpdates.check(api.baseUrl) }
    com.xiaoban.campus.update.AppUpdateDialog(api.baseUrl)
    var appMode by rememberSaveable { mutableStateOf(if (api.hasSession) "ONLINE" else "AUTH") }
    var profile by remember { mutableStateOf(api.savedProfile) }
    val store = remember(appMode, profile?.id) { CampusStore(context.applicationContext, if(appMode=="ONLINE") "user_${profile?.id}" else "demo") }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var pageName by rememberSaveable { mutableStateOf(Page.HOME.name) }
    var lastMainPageName by rememberSaveable { mutableStateOf(Page.HOME.name) }
    val navStack = rememberSaveable(saver = androidx.compose.runtime.saveable.listSaver<androidx.compose.runtime.snapshots.SnapshotStateList<Page>, String>(
        save = { stack -> stack.map { it.name } },
        restore = { names -> mutableStateListOf<Page>().also { stack -> names.forEach { name -> runCatching { Page.valueOf(name) }.getOrNull()?.let(stack::add) } } }
    )) { mutableStateListOf<Page>() }
    var squareTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedPostId by rememberSaveable { mutableLongStateOf(1L) }
    var selectedActivityId by rememberSaveable { mutableLongStateOf(101L) }
    var selectedHelpId by rememberSaveable { mutableLongStateOf(201L) }
    val page = Page.valueOf(pageName)
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var campusConfiguration by remember {mutableStateOf<org.json.JSONObject?>(null)}
    LaunchedEffect(page,appMode,profile?.id) {if(appMode=="ONLINE"&&page in listOf(Page.HOME,Page.POST_COMPOSER,Page.ACTIVITY_COMPOSER,Page.HELP_COMPOSER,Page.SAFETY)){campusConfiguration=null;runCatching{api.campusConfiguration()}.onSuccess{campusConfiguration=it}.onFailure{snackbars.showSnackbar("校园配置读取失败，请稍后重新进入；提交时仍会核对当前规则")}}}
    fun configured(scene:String):List<Pair<String,String>>? {val c=campusConfiguration?:return null;val managed=c.optJSONArray("managedCategoryScenes");if((0 until (managed?.length()?:0)).none{managed?.optString(it)==scene})return null;val rows=c.optJSONArray("categories");return (0 until (rows?.length()?:0)).mapNotNull{rows?.optJSONObject(it)}.filter{it.optString("scene")==scene}.map{it.optString("code") to it.optString("name")}}

    val postComments = remember { mutableStateListOf<CampusComment>() }
    val notifications = remember { mutableStateListOf<CampusNotification>() }
    val activityApplications = remember { mutableStateListOf<CampusApplication>() }
    val helpApplications = remember { mutableStateListOf<CampusApplication>() }
    var pointAccount by remember { mutableStateOf(PointAccount(0, 0)) }
    val pointLedger = remember { mutableStateListOf<PointLedger>() }
    var identityState by remember { mutableStateOf<IdentityState?>(null) }
    var trustRating by remember { mutableStateOf(0.0) }
    var trustCount by remember { mutableIntStateOf(0) }
    var lifecycle by remember { mutableStateOf<ActivityLifecycle?>(null) }
    var checkinCode by remember { mutableStateOf<ActivityCode?>(null) }
    var myContentKind by rememberSaveable { mutableStateOf("POST") }
    val favoritePosts = remember { mutableStateListOf<com.xiaoban.campus.ui.Post>() }
    var reviewType by rememberSaveable { mutableStateOf("HELP") }
    var reviewBusinessId by rememberSaveable { mutableLongStateOf(0L) }
    var reviewUserId by rememberSaveable { mutableLongStateOf(0L) }
    var reportType by rememberSaveable { mutableStateOf("POST") }
    var reportId by rememberSaveable { mutableLongStateOf(0L) }
    var deletePostCandidate by remember {mutableStateOf<com.xiaoban.campus.ui.Post?>(null)}
    var deleteCommentCandidate by remember {mutableStateOf<CampusComment?>(null)}
    var postSubmitting by remember { mutableStateOf(false) }
    val safetyCases=remember{mutableStateListOf<com.xiaoban.campus.data.SafetyCase>()}
    val conversations = remember { mutableStateListOf<Conversation>() }
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    var selectedConversationId by rememberSaveable { mutableLongStateOf(0L) }
    var selectedConversationTitle by rememberSaveable { mutableStateOf("业务会话") }
    var selectedConversationReadOnly by remember { mutableStateOf(false) }

    LaunchedEffect(api.sessionExpired) {
        if(api.sessionExpired && appMode=="ONLINE") {profile=null;navStack.clear();pageName=Page.HOME.name;appMode="AUTH";authError="登录已失效，请重新登录；停用账号可登录后申诉"}
    }

    deletePostCandidate?.let{candidate->androidx.compose.material3.AlertDialog(onDismissRequest={deletePostCandidate=null},title={androidx.compose.material3.Text("删除本人帖子？")},text={androidx.compose.material3.Text("删除后停止公开展示和互动，待审修订取消。历史证据保留，不能通过审核或恢复操作重新公开。")},confirmButton={androidx.compose.material3.TextButton({deletePostCandidate=null;scope.launch{runCatching{api.deletePost(candidate);api.postDetail(candidate.id)}.onSuccess{store.upsert(it);postComments.clear()}.onFailure{snackbars.showSnackbar(it.message ?: "删除失败，请刷新后重试")}}}){androidx.compose.material3.Text("确认删除")}},dismissButton={androidx.compose.material3.TextButton({deletePostCandidate=null}){androidx.compose.material3.Text("取消")}})}
    deleteCommentCandidate?.let{candidate->androidx.compose.material3.AlertDialog(onDismissRequest={deleteCommentCandidate=null},title={androidx.compose.material3.Text("删除本人评论？")},text={androidx.compose.material3.Text("评论将停止公开展示，历史原文仍用于审核与案件记录。")},confirmButton={androidx.compose.material3.TextButton({deleteCommentCandidate=null;scope.launch{runCatching{api.deleteComment(candidate);api.loadComments(selectedPostId)}.onSuccess{postComments.clear();postComments.addAll(it);store.upsert(api.postDetail(selectedPostId))}.onFailure{snackbars.showSnackbar(it.message ?: "删除失败")}}}){androidx.compose.material3.Text("确认删除")}},dismissButton={androidx.compose.material3.TextButton({deleteCommentCandidate=null}){androidx.compose.material3.Text("取消")}})}

    if (appMode == "AUTH") {
        AuthScreen(
            defaultServer = api.connectionSetting,
            recoveryApi = api,
            loading = authLoading,
            error = authError,
            onSubmit = { form: AuthForm ->
                when {
                    form.schoolId <= 0 -> authError = "学校编号不正确"
                    form.mobile.length != 11 -> authError = "请输入 11 位手机号"
                    form.password.length < 8 -> authError = "密码至少需要 8 位"
                    form.register && form.nickname.isBlank() -> authError = "注册时需要填写昵称"
                    else -> scope.launch {
                        authLoading = true
                        authError = null
                        runCatching {
                            if (form.register) api.register(form.server, form.schoolId, form.mobile, form.password, form.nickname, form.campus, form.grade)
                            else api.login(form.server, form.schoolId, form.mobile, form.password)
                        }.onSuccess {
                            profile = it
                            appMode = "ONLINE"
                        }.onFailure { authError = it.message ?: "登录失败" }
                        authLoading = false
                    }
                }
            },
            onDemo = { profile=null;appMode = "DEMO" },
            onProbe = { server,complete -> scope.launch {
                runCatching { api.probeServer(server) }.onSuccess { complete(it,true) }
                    .onFailure { complete(it.message ?: "连接失败，请检查USB调试与后台服务",false) }
            } }
        )
        return
    }

    if(appMode=="ONLINE" && api.limitedSession) {
        RestrictedAccountScreen(api,onLogout={scope.launch{api.logout();profile=null;navStack.clear();pageName=Page.HOME.name;appMode="AUTH"}})
        return
    }

    LaunchedEffect(appMode,api.connectionReady,api.baseUrl) {
        if (appMode == "ONLINE" && api.connectionReady) {
            runCatching {
                val current=api.verifySession()
                profile=current
                if(current.accountStatus=="DISABLED"){api.accountAccess();return@runCatching Triple(emptyList(),emptyList(),emptyList())}
                Triple(api.loadPosts(), api.loadActivities(), api.loadHelpTasks())
            }.onSuccess { (posts, activities, tasks) ->
                profile = api.savedProfile
                store.replaceFromServer(posts, activities, tasks)
            }.onFailure { error ->
                if (error is CampusApiException && error.code in listOf(40101,41003)) {
                    authError = "登录已失效，请重新登录"
                    appMode = "AUTH"
                } else {
                    snackbars.showSnackbar(error.message ?: "同步失败，当前显示缓存数据")
                }
            }
        }
    }

    LaunchedEffect(pageName, selectedPostId, selectedActivityId, selectedHelpId, appMode) {
        if (appMode != "ONLINE") return@LaunchedEffect
        when (Page.valueOf(pageName)) {
            Page.POST_DETAIL -> runCatching { postComments.clear();val latest=api.postDetail(selectedPostId);store.upsert(latest);if(latest.restricted||latest.postStatus=="DELETED"||latest.moderationStatus!="APPROVED")emptyList() else api.loadComments(selectedPostId) }
                .onSuccess { postComments.clear(); postComments.addAll(it) }.onFailure { if(it is CampusApiException && it.code==42004)store.posts.removeAll{p->p.id==selectedPostId};snackbars.showSnackbar(it.message ?: "内容不可见") }
            Page.MESSAGES -> {
                runCatching { api.notifications() }.onSuccess { notifications.clear(); notifications.addAll(it) }
                runCatching { api.conversations() }.onSuccess { conversations.clear(); conversations.addAll(it) }
            }
            Page.ACTIVITY_DETAIL -> runCatching {
                store.upsert(api.activityDetail(selectedActivityId))
                activityApplications.clear()
                if(store.activities.firstOrNull{it.id==selectedActivityId}?.creatorId==profile?.id) activityApplications.addAll(api.activityApplications(selectedActivityId))
            }.onFailure { snackbars.showSnackbar(it.message ?: "活动不可见") }
            Page.HELP_DETAIL -> runCatching {
                store.upsert(api.helpDetail(selectedHelpId));helpApplications.clear()
                if(store.helpTasks.firstOrNull{it.id==selectedHelpId}?.publisherId==profile?.id)helpApplications.addAll(api.helpApplications(selectedHelpId))
            }.onFailure { snackbars.showSnackbar(it.message ?: "互助不可见") }
            Page.MY -> {
                runCatching { api.verifySession() }.onSuccess { profile=it }
                runCatching { api.pointAccount() }.onSuccess { pointAccount = it }
                runCatching { api.favorites() }.onSuccess { favoritePosts.clear();favoritePosts.addAll(it) }
                profile?.id?.let { id -> runCatching { api.trustSummary(id) }.onSuccess { trustRating = it.rating;trustCount=it.reviewCount } }
            }
            Page.IDENTITY -> runCatching { api.identity() }.onSuccess { identityState = it }
            Page.SAFETY -> runCatching { api.safetyCases() }.onSuccess { safetyCases.clear();safetyCases.addAll(it) }.onFailure { snackbars.showSnackbar(it.message ?: "读取记录失败") }
            Page.POINTS -> {
                runCatching { api.pointAccount() }.onSuccess { pointAccount = it }
                runCatching { api.pointLedger() }.onSuccess { pointLedger.clear(); pointLedger.addAll(it) }
            }
            Page.CONVERSATIONS -> runCatching { api.conversations() }.onSuccess { conversations.clear(); conversations.addAll(it) }
            Page.ACTIVITY_MANAGE -> {
                lifecycle=null;checkinCode=null
                runCatching { api.activityLifecycle(selectedActivityId) }.onSuccess { lifecycle=it }.onFailure { snackbars.showSnackbar(it.message ?: "读取活动失败") }
                if(store.activities.firstOrNull{it.id==selectedActivityId}?.creatorId==profile?.id)runCatching{api.activityApplications(selectedActivityId)}.onSuccess{activityApplications.clear();activityApplications.addAll(it)}
            }
            Page.MY_CONTENT, Page.PUBLISH_RESULT -> runCatching {
                if(myContentKind=="FAVORITES") { favoritePosts.clear();favoritePosts.addAll(api.favorites()) }
                else store.replaceFromServer(api.loadPosts(),api.loadActivities(),api.loadHelpTasks())
            }.onFailure { snackbars.showSnackbar(it.message ?: "刷新失败") }
            else -> Unit
        }
    }

    LaunchedEffect(pageName, selectedConversationId, appMode) {
        if (Page.valueOf(pageName) != Page.CHAT || appMode != "ONLINE") return@LaunchedEffect
        runCatching { api.conversations() }.onSuccess { rows ->
            conversations.clear();conversations.addAll(rows)
            rows.firstOrNull{it.id==selectedConversationId}?.let { c->
                selectedConversationTitle=c.title;selectedConversationReadOnly=c.readOnly
                if(c.businessType=="ACTIVITY")runCatching{api.activityDetail(c.businessId)}.onSuccess{store.upsert(it)}
                if(c.businessType=="HELP")runCatching{api.helpDetail(c.businessId)}.onSuccess{store.upsert(it)}
            }
        }
        while (true) {
            runCatching { api.chatMessages(selectedConversationId, chatMessages.lastOrNull()?.id) }
                .onSuccess { rows -> rows.forEach { item -> if (chatMessages.none { it.id == item.id }) chatMessages.add(item) } }
            delay(2_000)
        }
    }

    fun open(next: Page) {
        if (page == Page.HOME || page == Page.SQUARE || page == Page.MESSAGES || page == Page.MY) {
            lastMainPageName = page.name
        }
        navStack.add(page)
        pageName = next.name
    }

    fun back() {
        pageName = if (navStack.isNotEmpty()) navStack.removeAt(navStack.lastIndex).name else lastMainPageName
    }

    BackHandler(enabled = page !in listOf(Page.HOME, Page.SQUARE, Page.MESSAGES, Page.MY)) { back() }

    val showBottom = page in listOf(Page.HOME,Page.SQUARE,Page.PUBLISH,Page.MESSAGES,Page.MY,Page.POST_COMPOSER,Page.ACTIVITY_COMPOSER,Page.HELP_COMPOSER,Page.POINTS,Page.SETTINGS,Page.MY_CONTENT,Page.PUBLISH_RESULT,Page.SEARCH)
    var refreshing by remember { mutableStateOf(false) }
    fun refreshFeed() {
        if(appMode!="ONLINE" || refreshing)return
        scope.launch {
            refreshing=true
            runCatching { store.replaceFromServer(api.loadPosts(),api.loadActivities(),api.loadHelpTasks()) }
                .onSuccess{snackbars.showSnackbar("已刷新校园动态")}
                .onFailure{snackbars.showSnackbar(it.message ?: "刷新失败")}
            refreshing=false
        }
    }
    val feedPosts=store.posts.filter{it.moderationStatus=="APPROVED"&&it.postStatus=="PUBLISHED"&&!it.restricted}
    val feedActivities=store.activities.filter{it.moderationStatus=="APPROVED" && it.status=="RECRUITING" && !it.restricted &&
        (appMode!="ONLINE" || runCatching { LocalDateTime.parse(it.deadline.replace(' ','T')).isAfter(LocalDateTime.now()) }.getOrDefault(false))}
    val feedHelp=store.helpTasks.filter{it.moderationStatus=="APPROVED" && it.status=="待接取"&&!it.restricted}
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbars) },
        bottomBar = {
            if (showBottom) {
                BottomBar(selected = when(page){Page.SEARCH->Page.SQUARE;Page.POST_COMPOSER,Page.ACTIVITY_COMPOSER,Page.HELP_COMPOSER,Page.PUBLISH_RESULT->Page.PUBLISH;Page.POINTS,Page.SETTINGS,Page.MY_CONTENT->Page.MY;else->page}, onSelect = { destination ->
                    if (destination == Page.PUBLISH) {
                        lastMainPageName = page.name
                        navStack.add(page)
                    } else {
                        navStack.clear()
                    }
                    pageName = destination.name
                })
            }
        }
    ) { padding: PaddingValues ->
        when (page) {
            Page.HOME -> HomeScreen(
                padding = padding,
                nickname = profile?.nickname ?: "小林同学",
                campus = profile?.campus ?: "东校区",
                posts = feedPosts,
                activities = feedActivities,
                helpTasks = feedHelp,
                onSearch = { open(Page.SEARCH) },
                onPost = { selectedPostId = it; open(Page.POST_DETAIL) },
                onActivity = { selectedActivityId = it; open(Page.ACTIVITY_DETAIL) },
                onHelp = { selectedHelpId = it; open(Page.HELP_DETAIL) },
                onPublish = { open(Page.PUBLISH) },
                onNotifications = { open(Page.MESSAGES) },
                onSquareTab = { squareTab = it; open(Page.SQUARE) },
                onRefresh = ::refreshFeed,onCampusInformation={open(Page.CAMPUS_INFORMATION)}
            )
            Page.SQUARE -> SquareScreen(
                padding = padding,
                posts = feedPosts,
                activities = feedActivities,
                helpTasks = feedHelp,
                initialTab = squareTab,
                onTabChanged = { squareTab = it },
                onPost = { selectedPostId = it; open(Page.POST_DETAIL) },
                onActivity = { selectedActivityId = it; open(Page.ACTIVITY_DETAIL) },
                onHelp = { selectedHelpId = it; open(Page.HELP_DETAIL) },
                onSearch = { open(Page.SEARCH) },
                onRefresh = ::refreshFeed
            )
            Page.SEARCH -> if(appMode=="ONLINE") OnlineSearchScreen(padding,api,::back,posts=store.posts,activities=store.activities,tasks=store.helpTasks) { type,id ->
                when(type){"POST"->{selectedPostId=id;open(Page.POST_DETAIL)};"ACTIVITY"->{selectedActivityId=id;open(Page.ACTIVITY_DETAIL)};else->{selectedHelpId=id;open(Page.HELP_DETAIL)}}
            } else SearchScreen(
                padding = padding,
                posts = store.posts,
                activities = store.activities,
                helpTasks = store.helpTasks,
                onBack = ::back,
                onPost = { selectedPostId = it; open(Page.POST_DETAIL) },
                onActivity = { selectedActivityId = it; open(Page.ACTIVITY_DETAIL) },
                onHelp = { selectedHelpId = it; open(Page.HELP_DETAIL) }
            )
            Page.PUBLISH -> PublishChoiceScreen(
                padding = padding,
                onBack = ::back,
                onPost = { open(Page.POST_COMPOSER) },
                onActivity = { open(Page.ACTIVITY_COMPOSER) },
                onHelp = { open(Page.HELP_COMPOSER) },
                draftTitle = context.getSharedPreferences("campus_post_draft_${profile?.id ?: 0}",android.content.Context.MODE_PRIVATE).getString("title", "").orEmpty()
            )
            Page.POST_COMPOSER -> PostComposerScreen(
                configuredCategories=configured("POST"),
                padding = padding,
                onBack = ::back,
                userId = profile?.id ?: 0,
                submitting = postSubmitting,
                onSaveDraft = { scope.launch { snackbars.showSnackbar("草稿已保存到本机") } },
                onSubmit = { title, body, category, photos, topics ->
                    if (body.isBlank()) {
                        scope.launch { snackbars.showSnackbar("请先填写帖子正文") }
                    } else {
                        if (appMode == "ONLINE") scope.launch {
                            postSubmitting=true
                            runCatching {
                                val images=photos.map { uriText ->
                                    val uri=android.net.Uri.parse(uriText)
                                    val bytes=prepareImageUpload(context,uri)
                                    api.uploadImage(bytes,"post-${System.currentTimeMillis()}.jpg","image/jpeg")
                                }
                                api.publishPost(title.ifBlank { "我的校园发现" }, body, category, topics, images)
                            }
                                .onSuccess {
                                    context.getSharedPreferences("campus_post_draft_${profile?.id ?: 0}",android.content.Context.MODE_PRIVATE).edit().clear().apply()
                                    store.upsert(it);selectedPostId=it.id;squareTab=0;open(Page.PUBLISH_RESULT)
                                    snackbars.showSnackbar("已提交审核，通过后其他同学可见")
                                }.onFailure { snackbars.showSnackbar(it.message ?: "发布失败") }
                            postSubmitting=false
                        } else {
                            selectedPostId = store.publishPost(title.ifBlank { "我的校园发现" }, body, category, listOf(category))
                            squareTab = 0; pageName = Page.SQUARE.name
                            scope.launch { snackbars.showSnackbar("帖子已保存到演示数据") }
                        }
                    }
                }
            )
            Page.ACTIVITY_COMPOSER -> ActivityComposerScreen(
                configuredCategories=configured("ACTIVITY"),
                padding = padding,
                onBack = ::back,
                onSubmit = { title, description, category, eventTime, location, maxMembers, deadline, requirement ->
                    when {
                        title.isBlank() || description.isBlank() -> scope.launch { snackbars.showSnackbar("请填写活动标题和介绍") }
                        eventTime.isBlank() || location.isBlank() || deadline.isBlank() -> scope.launch { snackbars.showSnackbar("请补充活动时间、地点和报名截止时间") }
                        maxMembers !in 2..50 -> scope.launch { snackbars.showSnackbar("活动人数请填写 2–50 人") }
                        !PublishTimeRules.activityValid(eventTime, deadline, LocalDateTime.now()) -> scope.launch { snackbars.showSnackbar("时间已过期或顺序不正确，请重新选择活动时间和报名截止") }
                        else -> {
                            if (appMode == "ONLINE") scope.launch {
                                val period = runCatching { parseActivityPeriod(eventTime, deadline) }
                                    .getOrElse { snackbars.showSnackbar(it.message ?: "时间格式不正确"); return@launch }
                                runCatching { api.publishActivity(title, description, category, period.first, period.second, location, maxMembers, period.third, requirement.ifBlank { "无特殊要求" }) }
                                    .onSuccess {
                                        store.upsert(it);selectedActivityId=it.id;squareTab=1;open(Page.PUBLISH_RESULT)
                                        snackbars.showSnackbar("活动已提交审核")
                                    }.onFailure { snackbars.showSnackbar(it.message ?: "发布失败") }
                            } else {
                                selectedActivityId = store.publishActivity(title, description, category, eventTime, location, maxMembers, deadline, requirement.ifBlank { "无特殊要求" })
                                squareTab = 1; pageName = Page.SQUARE.name
                                scope.launch { snackbars.showSnackbar("搭子活动已保存到演示数据") }
                            }
                        }
                    }
                }
            )
            Page.HELP_COMPOSER -> HelpComposerScreen(
                configuredCategories=configured("HELP"),
                padding = padding,
                onBack = ::back,
                onSubmit = { title, description, category, expectedTime, location, points, returnTime, completeTime, returnDueTime ->
                    when {
                        title.isBlank() || description.isBlank() -> scope.launch { snackbars.showSnackbar("请填写需求标题和说明") }
                        expectedTime.isBlank() || completeTime.isBlank() || location.isBlank() -> scope.launch { snackbars.showSnackbar("请补充接取截止、完成时间和公开区域") }
                        points !in 0..1000 -> scope.launch { snackbars.showSnackbar("感谢积分请填写 0–1000") }
                        !PublishTimeRules.helpValid(expectedTime, completeTime, returnDueTime, LocalDateTime.now()) -> scope.launch { snackbars.showSnackbar("时间已过期或顺序不正确，请重新选择互助时间") }
                        else -> {
                            if (appMode == "ONLINE") scope.launch {
                                val time = runCatching { parseDateTime(expectedTime) }
                                    .getOrElse { snackbars.showSnackbar(it.message ?: "时间格式不正确"); return@launch }
                                val complete = runCatching {parseDateTime(completeTime)}.getOrElse {snackbars.showSnackbar("完成时间格式不正确");return@launch}
                                val returns = if(returnDueTime.isBlank())null else runCatching {parseDateTime(returnDueTime)}.getOrElse {snackbars.showSnackbar("归还时间格式不正确");return@launch}
                                runCatching { api.publishHelp(title, description, category, time, location, points,complete,returns,returnTime.takeIf{it.isNotBlank()}) }
                                    .onSuccess {
                                        store.upsert(it);selectedHelpId=it.id;squareTab=2;open(Page.PUBLISH_RESULT)
                                        snackbars.showSnackbar("互助需求已提交审核")
                                    }.onFailure { snackbars.showSnackbar(it.message ?: "发布失败") }
                            } else {
                                selectedHelpId = store.publishHelp(title, description, category, expectedTime, location, points, returnTime.ifBlank { "完成后双方确认" })
                                squareTab = 2; pageName = Page.SQUARE.name
                                scope.launch { snackbars.showSnackbar("互助需求已保存到演示数据") }
                            }
                        }
                    }
                }
            )
            Page.ACTIVITY_DETAIL -> { val activity = store.activities.firstOrNull { it.id == selectedActivityId }
                if(activity==null) EmptyDetailScreen(padding,::back) else ActivityDetailScreen(
                padding = padding,
                activity = activity,
                currentUserId = profile?.id ?: 0,
                applications = activityApplications,
                onBack = ::back,
                onApply = {
                    if (appMode == "ONLINE") scope.launch {
                        val current = store.activities.firstOrNull { it.id == selectedActivityId }?.applied == true
                        runCatching { if (current) api.withdrawActivity(selectedActivityId) else api.applyActivity(selectedActivityId) }
                            .onSuccess { store.setActivityApplied(selectedActivityId, !current); snackbars.showSnackbar(if (current) "申请已撤回" else "申请已提交") }
                            .onFailure { snackbars.showSnackbar(it.message ?: "操作失败") }
                    } else {
                        val applied = store.toggleActivityApplication(selectedActivityId)
                        scope.launch { snackbars.showSnackbar(if (applied) "申请已提交，可在消息中查看进度" else "申请已撤回") }
                    }
                },
                onApprove = { applicationId -> scope.launch {
                    runCatching { api.approveActivityApplication(selectedActivityId, applicationId); api.activityApplications(selectedActivityId) }
                        .onSuccess { activityApplications.clear(); activityApplications.addAll(it); store.upsert(api.activityDetail(selectedActivityId)); snackbars.showSnackbar("已通过该申请") }
                        .onFailure { snackbars.showSnackbar(it.message ?: "操作失败") }
                } },
                onContact = { if (appMode == "ONLINE") scope.launch { runCatching { api.openConversation("ACTIVITY", selectedActivityId) }.onSuccess { selectedConversationId=it.id;selectedConversationTitle=it.title;selectedConversationReadOnly=it.readOnly;conversations.removeAll{c->c.id==it.id};conversations.add(it);chatMessages.clear();open(Page.CHAT) }.onFailure { snackbars.showSnackbar(it.message ?: "通过申请后才可开启会话") } } else scope.launch { snackbars.showSnackbar("演示模式不连接会话") } },
                onManage = { open(Page.ACTIVITY_MANAGE) },
                onReject = { appId -> scope.launch { runCatching { api.rejectActivity(selectedActivityId,appId,"本次活动暂不匹配，感谢报名"); api.activityApplications(selectedActivityId) }.onSuccess { activityApplications.clear();activityApplications.addAll(it);snackbars.showSnackbar("申请已拒绝，并通知申请人") }.onFailure { snackbars.showSnackbar(it.message ?: "操作失败") } } },
                onReport = { reportType="ACTIVITY";reportId=selectedActivityId;open(Page.SAFETY) }
            ) }
            Page.HELP_DETAIL -> { val task=store.helpTasks.firstOrNull { it.id==selectedHelpId }
                if(task==null) EmptyDetailScreen(padding,::back) else HelpDetailScreen(
                padding = padding,
                task = task,
                currentUserId = profile?.id ?: 0,
                applications = helpApplications,
                onBack = ::back,
                onApply = {
                    if (appMode == "ONLINE") scope.launch {
                        val current = store.helpTasks.firstOrNull { it.id == selectedHelpId }?.applied == true
                        runCatching { if (current) api.withdrawHelp(selectedHelpId) else api.applyHelp(selectedHelpId) }
                            .onSuccess { store.setHelpApplied(selectedHelpId, !current); snackbars.showSnackbar(if (current) "申请已撤回" else "帮助申请已提交") }
                            .onFailure { snackbars.showSnackbar(it.message ?: "操作失败") }
                    } else {
                        val applied = store.toggleHelpApplication(selectedHelpId)
                        scope.launch { snackbars.showSnackbar(if (applied) "帮助申请已提交" else "申请已撤回") }
                    }
                },
                onApprove = { applicationId -> scope.launch {
                    runCatching { api.approveHelpApplication(selectedHelpId, applicationId); Pair(api.loadHelpTasks(), api.helpApplications(selectedHelpId)) }
                        .onSuccess { (tasks, apps) -> store.replaceFromServer(store.posts.toList(), store.activities.toList(), tasks); helpApplications.clear(); helpApplications.addAll(apps); snackbars.showSnackbar("已选择帮助者") }
                        .onFailure { snackbars.showSnackbar(it.message ?: "操作失败") }
                } },
                onProgress = {if(appMode=="ONLINE")open(Page.HELP_FULFILMENT) else store.upsert(task.copy(status=if(task.status=="待确认")"已完成" else "待确认"))},
                onCancel = {if(appMode=="ONLINE")open(Page.HELP_FULFILMENT) else store.upsert(task.copy(status="已取消"))},
                onFulfilment = if(appMode=="ONLINE")({open(Page.HELP_FULFILMENT)}) else null,
                onReview = { reviewType="HELP";reviewBusinessId=task.id;reviewUserId=(if(task.publisherId==profile?.id)task.assigneeId else task.publisherId) ?: 0;open(Page.REVIEW) },
                onContact = { if (appMode == "ONLINE") scope.launch { runCatching { api.openConversation("HELP", selectedHelpId) }.onSuccess { selectedConversationId=it.id;selectedConversationTitle=it.title;selectedConversationReadOnly=it.readOnly;conversations.removeAll{c->c.id==it.id};conversations.add(it);chatMessages.clear();open(Page.CHAT) }.onFailure { snackbars.showSnackbar(it.message ?: "尚未建立互助关系") } } else scope.launch { snackbars.showSnackbar("演示模式不连接会话") } },
                onReport = { reportType="HELP";reportId=selectedHelpId;open(Page.SAFETY) }
            ) }
            Page.HELP_FULFILMENT -> HelpFulfilmentScreen(if(appMode=="ONLINE")api else null,selectedHelpId,profile?.id ?: 0,::back,{scope.launch{runCatching{api.helpDetail(selectedHelpId)}.onSuccess{store.upsert(it)}}})
            Page.POST_REVISION -> {val post=store.posts.firstOrNull{it.id==selectedPostId};if(post==null)EmptyDetailScreen(padding,::back) else PostRevisionScreen(api,post,::back,{scope.launch{runCatching{api.postDetail(post.id)}.onSuccess{store.upsert(it)}}})}
            Page.POST_DETAIL -> { val post=store.posts.firstOrNull { it.id==selectedPostId }
                if(post==null) EmptyDetailScreen(padding,::back) else PostDetailScreen(
                padding = padding,
                post = post,
                comments = postComments,
                currentUserId=profile?.id ?: 0,
                onEdit=if(appMode=="ONLINE")({open(Page.POST_REVISION)}) else null,
                onDelete=if(appMode=="ONLINE")({deletePostCandidate=post}) else null,
                onReportComment={reportType="COMMENT";reportId=it.id;open(Page.REPORT_EVIDENCE)},onReportUser={reportType="USER";reportId=it;open(Page.REPORT_EVIDENCE)},
                onDeleteComment=if(appMode=="ONLINE")({deleteCommentCandidate=it}) else null,
                onBack = ::back,
                onActivity = { store.activities.firstOrNull()?.let { selectedActivityId=it.id;open(Page.ACTIVITY_DETAIL) } },
                onLike = { scope.launch {
                    val current = store.posts.first { it.id == selectedPostId }
                    runCatching { if (appMode == "ONLINE") api.likePost(current.id, current.liked) else current.copy(liked = !current.liked, likes = current.likes + if (current.liked) -1 else 1) }
                        .onSuccess { store.upsert(it) }.onFailure { snackbars.showSnackbar(it.message ?: "操作失败") }
                } },
                onFavorite = { scope.launch {
                    val current = store.posts.first { it.id == selectedPostId }
                    runCatching { if (appMode == "ONLINE") api.favoritePost(current.id, current.favorited) else current.copy(favorited = !current.favorited) }
                        .onSuccess { store.upsert(it) }.onFailure { snackbars.showSnackbar(it.message ?: "操作失败") }
                } },
                onComment = { content -> scope.launch {
                    if (appMode == "ONLINE") runCatching { api.comment(selectedPostId, content) }
                        .onSuccess { postComments.add(it); store.updatePost(selectedPostId) { post -> post.copy(comments = post.comments + 1) } }
                        .onFailure { snackbars.showSnackbar(it.message ?: "评论失败") }
                    else { postComments.add(CampusComment(System.currentTimeMillis(), profile?.nickname ?: "我", content, "刚刚")); store.updatePost(selectedPostId) { it.copy(comments = it.comments + 1) } }
                } },
                onReport = { reportType="POST";reportId=selectedPostId;open(Page.SAFETY) }
            ) }
            Page.MESSAGES -> MessageScreen(padding = padding, notifications = notifications,
                onRead = { item -> scope.launch {
                    if (appMode == "ONLINE" && !item.read) runCatching { api.markNotificationRead(item.id) }
                    val index = notifications.indexOfFirst { it.id == item.id }; if (index >= 0) notifications[index] = item.copy(read = true)
                    when (item.businessType) { "POST" -> item.businessId?.let { selectedPostId = it; open(Page.POST_DETAIL) }; "ACTIVITY" -> item.businessId?.let { selectedActivityId = it; open(Page.ACTIVITY_DETAIL) }; "HELP" -> item.businessId?.let { selectedHelpId = it; open(Page.HELP_DETAIL) }; "CONVERSATION" -> item.businessId?.let { selectedConversationId=it;chatMessages.clear();open(Page.CHAT) }; "IDENTITY" -> open(Page.IDENTITY); "REPORT","APPEAL" -> open(Page.SAFETY) }
                } }, onReadAll = { scope.launch {
                    if (appMode == "ONLINE") runCatching { api.markAllNotificationsRead() }
                    notifications.indices.forEach { notifications[it] = notifications[it].copy(read = true) }
                } }, onConversations = { open(Page.CONVERSATIONS) }, conversations = conversations,
                onOpenConversation = { selectedConversationId=it.id; selectedConversationTitle=it.title; selectedConversationReadOnly=it.readOnly; chatMessages.clear(); open(Page.CHAT) })
            Page.MY -> MyScreen(
                padding = padding,
                avatarUrl = profile?.avatarUrl.orEmpty().let { if (it.startsWith("/profile/")) api.baseUrl.trimEnd('/') + it else it },
                nickname = profile?.nickname ?: "小林同学",
                campus = profile?.campus ?: "东校区",
                grade = profile?.grade ?: "大三",
                postCount = store.posts.count{it.authorId==profile?.id}+store.activities.count{it.creatorId==profile?.id}+store.helpTasks.count{it.publisherId==profile?.id},
                activityCount = store.activities.count{it.creatorId!=profile?.id&&it.applied}+store.helpTasks.count{it.publisherId!=profile?.id&&(it.applied||it.assigneeId==profile?.id)},
                favoriteCount = favoritePosts.size,
                helpCount = store.helpTasks.count{it.publisherId==profile?.id||it.applied||it.assigneeId==profile?.id},
                certificationStatus = profile?.certificationStatus ?: "UNVERIFIED",
                points = pointAccount.available, frozenPoints = pointAccount.frozen,
                trustRating = trustRating,
                reviewCount = trustCount,
                onReviews=if(appMode=="ONLINE")({open(Page.RECEIVED_REVIEWS)})else null,
                onSetting = { open(Page.SETTINGS) },
                onContent = { myContentKind=it;open(if(it=="POST")Page.PUBLISH_RESULT else Page.MY_CONTENT) },
                onIdentity = { open(Page.IDENTITY) },
                onPoints = { open(Page.POINTS) },
                onSafety = { reportId=0;open(Page.SAFETY) },
                onLogout = if (appMode == "ONLINE") ({
                    scope.launch {
                        api.logout(); profile = null; navStack.clear(); pageName = Page.HOME.name; appMode = "AUTH"
                    }
                }) else null
            )
            Page.IDENTITY -> IdentityScreen(padding, identityState, ::back) { realName, studentNo, uri -> scope.launch {
                if (uri == null) return@launch
                runCatching {
                    val bytes=prepareImageUpload(context,uri)
                    val url = api.uploadImage(bytes, "identity-${System.currentTimeMillis()}.jpg", "image/jpeg", identity=true)
                    api.submitIdentity(realName, studentNo, url)
                }.onSuccess { identityState = it; profile = api.verifySession(); snackbars.showSnackbar("认证资料已提交") }
                    .onFailure { snackbars.showSnackbar(it.message ?: "提交失败") }
            } }
            Page.POINTS -> PointsScreen(padding, pointAccount, pointLedger, ::back)
            Page.SAFETY -> SafetyHubScreen(padding, ::back, initialType=reportType, initialId=reportId.takeIf{it>0}?.toString().orEmpty(), cases=safetyCases,
                onReport = { type, id, reason, detail -> scope.launch { runCatching { api.report(type,id,reason,detail);api.safetyCases() }.onSuccess { safetyCases.clear();safetyCases.addAll(it);snackbars.showSnackbar("举报已提交，可在处理记录中查看") }.onFailure { snackbars.showSnackbar(it.message ?: "提交失败") } } },
                onEvidenceReport={open(Page.REPORT_EVIDENCE)},onCampusInformation={open(Page.CAMPUS_INFORMATION)},onDecisionAppeal=if(appMode=="ONLINE")({open(Page.DECISION_APPEAL)}) else null,onAppeal = { reportId, reason -> scope.launch { runCatching { api.appeal(reportId,null,null,reason);api.safetyCases() }.onSuccess { safetyCases.clear();safetyCases.addAll(it);snackbars.showSnackbar("申诉已提交") }.onFailure { snackbars.showSnackbar(it.message ?: "提交失败") } } })
            Page.CONVERSATIONS -> ConversationListScreen(padding, conversations, ::back) { id ->
                selectedConversationId=id;selectedConversationTitle=conversations.firstOrNull{it.id==id}?.title ?: "业务会话";chatMessages.clear();open(Page.CHAT)
            }
            Page.CHAT -> {
                val chatBusiness=conversations.firstOrNull{it.id==selectedConversationId}
                val chatActivity=if(chatBusiness?.businessType=="ACTIVITY")store.activities.firstOrNull{it.id==chatBusiness.businessId} else null
                val chatTask=if(chatBusiness?.businessType=="HELP")store.helpTasks.firstOrNull{it.id==chatBusiness.businessId} else null
                ChatScreen(padding, profile?.id ?: 0, selectedConversationTitle, chatMessages, ::back,selectedConversationReadOnly,
                onReportMessage={reportType="MESSAGE";reportId=it;open(Page.REPORT_EVIDENCE)},onReportUser={reportType="USER";reportId=it;open(Page.REPORT_EVIDENCE)},
                onImage={uri,done->scope.launch{runCatching{val bytes=prepareImageUpload(context,uri);val url=api.uploadImage(bytes,"chat-${System.currentTimeMillis()}.jpg","image/jpeg");api.sendMessage(selectedConversationId,"IMAGE",url)}.onSuccess{if(chatMessages.none{x->x.id==it.id})chatMessages.add(it);done(true)}.onFailure{done(false);snackbars.showSnackbar(it.message ?: "图片发送失败")}}},
                businessTitle=chatActivity?.title ?: chatTask?.title.orEmpty(),businessSubtitle=chatActivity?.let{"${it.eventTime} · ${it.location}"} ?: chatTask?.let{"${it.expectedTime} · ${it.location}"}.orEmpty(),
                businessArt=if(chatActivity?.image==com.xiaoban.campus.R.drawable.badminton)com.xiaoban.campus.ui.ReferenceArt.BadmintonDetail else null,
                onBusiness=if(chatActivity!=null) ({selectedActivityId=chatActivity.id;open(Page.ACTIVITY_DETAIL)}) else if(chatTask!=null) ({selectedHelpId=chatTask.id;open(Page.HELP_DETAIL)}) else null,
                onSend={content,done->scope.launch{runCatching{api.sendMessage(selectedConversationId,"TEXT",content)}.onSuccess{if(chatMessages.none{x->x.id==it.id})chatMessages.add(it);done(true)}.onFailure{done(false);if(it is CampusApiException&&it.code==47005)selectedConversationReadOnly=true;snackbars.showSnackbar(it.message ?: "发送失败")}}})
            }
            Page.REVIEW -> ReviewScreen(padding, ::back, businessTitle=if(reviewType=="ACTIVITY")store.activities.firstOrNull{it.id==reviewBusinessId}?.title.orEmpty() else store.helpTasks.firstOrNull{it.id==reviewBusinessId}?.title.orEmpty(), onSubmit = { rating, content -> scope.launch {
                if(reviewUserId<=0){snackbars.showSnackbar("找不到评价对象");return@launch}
                runCatching { api.review(reviewUserId,reviewType,reviewBusinessId,rating,content) }.onSuccess { snackbars.showSnackbar("评价已提交");back() }.onFailure { snackbars.showSnackbar(it.message ?: "评价失败") }
            } })
            Page.ACTIVITY_MANAGE -> ActivityManageScreen(padding,store.activities.firstOrNull{it.id==selectedActivityId},lifecycle,profile?.id ?: 0,checkinCode,::back,
                onCode={scope.launch{runCatching{api.generateCheckinCode(selectedActivityId)}.onSuccess{checkinCode=it;lifecycle=api.activityLifecycle(selectedActivityId)}.onFailure{snackbars.showSnackbar(it.message ?: "无法生成签到码")}}},
                onCheckin={code->scope.launch{runCatching{api.checkin(selectedActivityId,code)}.onSuccess{lifecycle=it;snackbars.showSnackbar("签到成功")}.onFailure{snackbars.showSnackbar(it.message ?: "签到失败")}}},
                onComplete={scope.launch{runCatching{api.completeActivity(selectedActivityId)}.onSuccess{lifecycle=it;store.upsert(api.activityDetail(selectedActivityId));snackbars.showSnackbar("活动已完成")}.onFailure{snackbars.showSnackbar(it.message ?: "完成失败")}}},
                onCancel={reason->scope.launch{runCatching{api.cancelActivity(selectedActivityId,reason)}.onSuccess{lifecycle=it;store.upsert(api.activityDetail(selectedActivityId));snackbars.showSnackbar("活动已取消，并通知成员")}.onFailure{snackbars.showSnackbar(it.message ?: "取消失败")}}},
                onReview={uid->reviewType="ACTIVITY";reviewBusinessId=selectedActivityId;reviewUserId=uid;open(Page.REVIEW)},applications=activityApplications,
                onApprove={appId->scope.launch{runCatching{api.approveActivityApplication(selectedActivityId,appId);api.activityApplications(selectedActivityId)}.onSuccess{activityApplications.clear();activityApplications.addAll(it);lifecycle=api.activityLifecycle(selectedActivityId)}.onFailure{snackbars.showSnackbar(it.message ?: "通过失败")}}},
                onReject={appId->scope.launch{runCatching{api.rejectActivity(selectedActivityId,appId,"本次活动暂不匹配，感谢报名");api.activityApplications(selectedActivityId)}.onSuccess{activityApplications.clear();activityApplications.addAll(it)}.onFailure{snackbars.showSnackbar(it.message ?: "拒绝失败")}}})
            Page.ACCOUNT_CLOSURE -> AccountClosureScreen(api,::back)
            Page.SETTINGS -> SettingsScreen(padding,profile,::back,
                onClosure=if(appMode=="ONLINE")({open(Page.ACCOUNT_CLOSURE)}) else null,
                onProfile={name,campus,grade->scope.launch{runCatching{api.updateProfile(name,campus,grade)}.onSuccess{profile=it;snackbars.showSnackbar("资料已保存")}.onFailure{snackbars.showSnackbar(it.message ?: "保存失败")}}},
                onLogout=if(appMode=="ONLINE") ({scope.launch {api.logout();profile=null;navStack.clear();pageName=Page.HOME.name;appMode="AUTH"}}) else null,
                onSafety={reportId=0;open(Page.SAFETY)},serverAddress=api.baseUrl,connectionStatus=api.connectionStatus,
                onAvatar=if(appMode=="ONLINE") ({uri,done->scope.launch{runCatching{val bytes=prepareImageUpload(context,uri);api.updateAvatar(bytes)}.onSuccess{profile=it;done(true);snackbars.showSnackbar("头像已更新")}.onFailure{done(false);snackbars.showSnackbar(it.message ?: "头像保存失败")}}}) else null,
                onPassword={old,new->scope.launch{runCatching{api.changePassword(old,new)}.onSuccess{profile=null;navStack.clear();pageName=Page.HOME.name;appMode="AUTH";authError="密码已修改，请重新登录"}.onFailure{snackbars.showSnackbar(it.message ?: "修改失败")}}})
            Page.RECEIVED_REVIEWS -> ReceivedReviewsScreen(if(appMode=="ONLINE")api else null,profile?.id?:0,::back){reportType="REVIEW";reportId=it;open(Page.REPORT_EVIDENCE)}
            Page.REPORT_EVIDENCE -> ReportEvidenceScreen(if(appMode=="ONLINE")api else null,reportType,reportId,::back)
            Page.CAMPUS_INFORMATION -> CampusInformationScreen(if(appMode=="ONLINE")api else null,::back)
            Page.DECISION_APPEAL -> DecisionAppealScreen(if(appMode=="ONLINE")api else null,::back)
            Page.MODERATION_RESULTS -> ModerationResultsScreen(if(appMode=="ONLINE")api else null,::back)
            Page.PUBLISH_RESULT -> PublishingResultScreen(padding,store.posts.filter{it.authorId==profile?.id},store.activities.filter{it.creatorId==profile?.id},store.helpTasks.filter{it.publisherId==profile?.id},
                context.getSharedPreferences("campus_post_draft_${profile?.id ?: 0}",android.content.Context.MODE_PRIVATE).getString("title","").orEmpty(),::back,
                onPost={selectedPostId=it;open(Page.POST_DETAIL)},onActivity={selectedActivityId=it;open(Page.ACTIVITY_DETAIL)},onHelp={selectedHelpId=it;open(Page.HELP_DETAIL)},onDraft={open(Page.POST_COMPOSER)},onContinue={open(Page.PUBLISH)},
                onModeration=if(appMode=="ONLINE")({open(Page.MODERATION_RESULTS)}) else null,initialPending=store.posts.any{it.authorId==profile?.id&&it.moderationStatus=="PENDING"}||store.activities.any{it.creatorId==profile?.id&&it.moderationStatus=="PENDING"}||store.helpTasks.any{it.publisherId==profile?.id&&it.moderationStatus=="PENDING"})
            Page.MY_CONTENT -> MyContentScreen(padding,myContentKind,
                if(myContentKind=="FAVORITES") favoritePosts else store.posts.filter{it.authorId==profile?.id},
                store.activities.filter{it.creatorId==profile?.id||it.applied},store.helpTasks.filter{it.publisherId==profile?.id||it.applied||it.assigneeId==profile?.id},::back,
                onPost={selectedPostId=it;open(Page.POST_DETAIL)},onActivity={selectedActivityId=it;open(Page.ACTIVITY_DETAIL)},onHelp={selectedHelpId=it;open(Page.HELP_DETAIL)},onDraft={open(Page.POST_COMPOSER)},currentUserId=profile?.id ?: 0)
        }
    }
}

private val inputDateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun parseDateTime(value: String): String = try {
    LocalDateTime.parse(value.trim(), inputDateTimeFormatter).toString()
} catch (_: DateTimeParseException) {
    throw IllegalArgumentException("请按 yyyy-MM-dd HH:mm 填写时间")
}

private fun parseActivityPeriod(value: String, deadline: String): Triple<String, String, String> {
    val normalized = value.replace('—', '-').replace('–', '-')
    val separator = normalized.lastIndexOf('-')
    if (separator <= 10) throw IllegalArgumentException("活动时间格式应为 yyyy-MM-dd HH:mm-HH:mm")
    val startText = normalized.substring(0, separator).trim()
    val endClock = normalized.substring(separator + 1).trim()
    return try {
        val start = LocalDateTime.parse(startText, inputDateTimeFormatter)
        val end = LocalDateTime.parse("${start.toLocalDate()} $endClock", inputDateTimeFormatter)
        Triple(start.toString(), end.toString(), LocalDateTime.parse(deadline.trim(), inputDateTimeFormatter).toString())
    } catch (_: DateTimeParseException) {
        throw IllegalArgumentException("请按 yyyy-MM-dd HH:mm-HH:mm 填写活动时间，截止时间填写 yyyy-MM-dd HH:mm")
    }
}
