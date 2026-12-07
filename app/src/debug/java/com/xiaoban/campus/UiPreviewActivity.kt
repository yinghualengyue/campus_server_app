package com.xiaoban.campus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import com.xiaoban.campus.ui.*
import com.xiaoban.campus.data.*

/** Local visual regression surface. Only compiled into debug builds; no API or account state. */
class UiPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(0, 0), navigationBarStyle = SystemBarStyle.light(0xFFF6F8F5.toInt(), 0xFFF6F8F5.toInt()))
        val route = intent.getStringExtra("route") ?: "auth"
        val stress = intent.getBooleanExtra("stress", false)
        setContent { XiaoBanTheme { CompositionLocalProvider(LocalReferencePreview provides true) { ResponsiveAppFrame {
            val post = defaultPosts.first().copy(author=if(route=="home")"夏天的风" else "晚风同学",time="3小时前",category="校园生活",title=if(route=="home")"图书馆的阳光真好" else "图书馆四楼，新开的安静角落",body="今天在图书馆四楼发现了新开放的自习区域，位置很安静，阳光也很好，氛围特别适合学习。\n\n窗外是校园的银杏树，坐在这里看书，感觉时间都慢下来了。推荐给同样喜欢安静学习的同学～",topics=listOf("学习日常","图书馆"),likes=56,comments=12,referencePhoto=if(route=="home")ReferenceArt.LibraryThumb else ReferenceArt.LibraryDetail).let { if (stress) it.copy(author = "名字稍长的校园同学", topics = listOf("图书馆自习经验分享", "校园生活记录", "期末复习计划")) else it }
            val activity = defaultActivities.first().copy(author="清风少年",title="周末羽毛球，来一起挥拍",eventTime="周六 15:00–17:00",location="体育馆 · 主校区",currentMembers=2,maxMembers=4,description="周末一起打羽毛球～ 不论水平高低，重在运动和交流，放松一下，认识更多同学！").let { if (stress) it.copy(author = "名字稍长的活动发起同学", location = "主校区体育中心二楼羽毛球馆公共集合区") else it }
            val task = defaultHelpTasks.first().copy(author="柠檬同学",title="雨天帮忙取一份资料",description="有一份课程资料放在图书馆，需要今天下午帮忙取一下。因为下雨不方便出门，想找一位同学帮忙，取到后我会当面感谢！",expectedTime="3月22日 20:00",location="图书馆入口（主校区）",points=20,returnTime="今天18:00前")
            if(route=="moderation-results") ModerationResultsScreen(null,{},org.json.JSONObject().put("total",3).put("items",org.json.JSONArray().put(org.json.JSONObject().put("contentType","HELP").put("contentId",71).put("title","图书馆资料交接 · 审核结果界面虚构示例").put("status","REJECTED").put("version",1).put("submittedAt","2026-11-03 10:00").put("reviewedAt","2026-11-03 11:00").put("reason","请补充交付时间、公开地点和资料交接方式。".repeat(14))).put(org.json.JSONObject().put("contentType","POST_REVISION").put("contentId",72).put("parentContentId",31).put("title","自习经验分享的第二版修订").put("status","SUPERSEDED").put("submittedAt","2026-11-03 10:30")).put(org.json.JSONObject().put("contentType","ACTIVITY").put("contentId",73).put("title","周末运动活动").put("status","APPROVED").put("reason","活动安排与人数上限核对通过").put("submittedAt","2026-11-03 10:40"))))
            else if(route in listOf("help-receipt","help-evidence","help-cancel")) HelpFulfilmentScreen(null,7001,22,{},{},helpFulfilmentPreview(route))
            else if (route in listOf("recovery","recovery-track","recovery-reset")) AccountRecoveryScreen({},initialTab=when(route){"recovery-track"->1;"recovery-reset"->2;else->0})
            else if(route=="account-closure") AccountClosureScreen(null,{},previewBalance=ClosurePreview(0,0,0,0,0,100,false),previewCases=listOf(AccountCase(71,"CLOSURE","APPROVED",1,"2026-10-30 10:00","2026-11-06 10:00",true,"界面验证的虚构注销申请")))
            else if(route=="account-closure-new") AccountClosureScreen(null,{},previewBalance=ClosurePreview(1,0,0,0,20,80,false))
            else if(route=="account-restricted") RestrictedAccountScreen(null,{},previewState=AccountAccess("DISABLED",true,"界面验证的虚构停用原因",emptyList()))
            else if (route in listOf("auth", "register")) AuthScreen("http://127.0.0.1:8080", false, null, {}, {}, { _, done -> done("视觉检查：不连接后台", true) }, initialRegister = route == "register")
            else Scaffold(contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = { if (route in listOf("home", "discover", "publish", "messages", "messages-empty", "profile", "post-composer", "activity-composer", "help-composer", "points", "settings", "my-content", "publish-result", "search")) BottomBar(when (route) {
                    "discover", "search" -> Page.SQUARE; "publish", "post-composer", "activity-composer", "help-composer", "publish-result" -> Page.PUBLISH; "messages", "messages-empty" -> Page.MESSAGES; "profile", "points", "settings", "my-content" -> Page.MY; else -> Page.HOME
                }, {}) }) { padding ->
                when (route) {
                    "home" -> HomeScreen(padding, if(stress)"昵称稍长的校园同学" else "林小满", if(stress)"主校区教学中心" else "主校区", listOf(post), listOf(activity), listOf(task), {}, {}, {}, {}, {}, {}, {}, {})
                    "discover" -> SquareScreen(padding, listOf(post.copy(id=2,author="陈同学",title="把平凡的日子\n过成闪闪发光的时光",body="——在图书馆的第N天",referencePhoto=ReferenceArt.StudyPhoto),post.copy(id=1,author="一颗宇宙",title="傍晚的校园真的很治愈",body="走在熟悉的路上，晚风很温柔。",referencePhoto=ReferenceArt.EveningPhoto)), listOf(activity), listOf(task), 0, {}, {}, {}, {}, {}, {})
                    "publish" -> PublishChoiceScreen(padding, {}, {}, {}, {}, "图书馆自习区的小建议")
                    "search" -> SearchScreen(padding,listOf(post.copy(referencePhoto=ReferenceArt.SearchLibrary)),listOf(activity),listOf(task),{},{},{},{})
                    "post-composer" -> PostComposerScreen(padding, {}, {}, { _, _, _, _, _ -> }, userId = -999,previewSeed=!stress)
                    "activity-composer" -> ActivityComposerScreen(padding, {}, { _, _, _, _, _, _, _, _ -> })
                    "help-composer" -> HelpComposerScreen(padding, {}, { _, _, _, _, _, _, _, _, _ -> })
                    "post-detail" -> PostDetailScreen(padding, post, listOf(CampusComment(1, "校园同学", "谢谢分享，明天就去看看。", "刚刚")), {}, {}, {}, {}, {}, {})
                    "post-revision" -> PostRevisionScreen(null,post,{}, {},preview=true)
                    "post-deleted" -> PostDetailScreen(padding,post.copy(postStatus="DELETED"),emptyList(),{},{},{},{},{},{},currentUserId=post.authorId,onEdit={},onDelete={},onDeleteComment={})
                    "post-hidden" -> PostDetailScreen(padding,post.copy(restricted=true),emptyList(),{},{},{},{},{},{},currentUserId=post.authorId,onEdit={},onDelete={},onDeleteComment={})
                    "activity-terminated" -> ActivityDetailScreen(padding,activity.copy(status="TERMINATED"),activity.creatorId,emptyList(),{},{},{},{},{},{},{})
                    "activity-archived" -> ActivityDetailScreen(padding,activity.copy(status="ARCHIVED"),activity.creatorId,emptyList(),{},{},{},{},{},{},{})
                    "activity-detail" -> ActivityDetailScreen(padding, activity, -1, emptyList(), {}, {}, {}, {}, {}, {}, {})
                    "help-detail" -> HelpDetailScreen(padding, task, -1, emptyList(), {}, {}, {}, {}, {}, {}, {}, {})
                    "activity-owner" -> ActivityDetailScreen(padding, activity, activity.creatorId, listOf(CampusApplication(1, "昵称较长的报名同学", "想一起运动，我会提前到体育馆集合。", "PENDING")), {}, {}, {}, {}, {}, {}, {})
                    "help-owner" -> HelpDetailScreen(padding, task, task.publisherId, listOf(CampusApplication(1, "昵称较长的互助申请同学", "我可以帮忙，预计下午五点到。", "PENDING")), {}, {}, {}, {}, {}, {}, {}, {})
                    "messages" -> MessageScreen(padding, emptyList(), {}, {}, {}, conversations = listOf(
                        Conversation(1, "学海同行", "好的，明天下午见！", 2, "09:20"),
                        Conversation(2, "图书馆互助", "我可以借你一本参考书。", 1, "昨天"),
                        Conversation(3,"阳光学姐","没问题！我把笔记发你了",1,"昨天16:40"),Conversation(4,"羽球少年","周六几点在体育馆集合？",1,"周三19:22")
                    ))
                    "messages-empty" -> MessageScreen(padding, emptyList(), {}, {}, {})
                    "profile" -> MyScreen(padding, if (stress) "昵称较长的校园同学" else "林小满", "主校区", "大二", 12, 8, 6, "APPROVED", 180, 4.9, 12, {}, {}, {}, {}, {}, frozenPoints=20,favoriteCount=16)
                    "identity" -> IdentityScreen(padding, null, {}, { _, _, _ -> })
                    "points" -> PointsScreen(padding, PointAccount(180, 20), listOf(PointLedger(1,"REGISTER",100,100,"注册赠送","2024年4月1日 10:24"),PointLedger(2,"HELP_REWARD",20,200,"互助完成","2024年4月8日 16:20"),PointLedger(3,"HELP_FREEZE",-20,180,"发布互助冻结","2024年4月10日 09:15")), {})
                    "settings" -> SettingsScreen(padding, CampusProfile(-999, "林小满", "主校区", "大二"), {}, { _, _, _ -> }, { _, _ -> })
                    "safety" -> SafetyHubScreen(padding, {}, "ACTIVITY", "123", emptyList(), { _, _, _, _ -> }, { _, _ -> })
                    "review" -> ReviewScreen(padding, {}, { _, _ -> },businessTitle=task.title,completedAt="完成时间：2023年3月12日 16:20")
                    "activity-manage" -> ActivityManageScreen(padding, activity, ActivityLifecycle("RECRUITING","APPROVED",false,listOf(ActivityMember(1,"王同学",false),ActivityMember(2,"李同学",false))), activity.creatorId, null, {}, {}, {}, {}, {}, {}, applications=listOf(CampusApplication(1,"林小雨","很喜欢打羽毛球，平时也经常打，希望能认识更多一起运动的同学！","PENDING"),CampusApplication(2,"陈子阳","周末有时间，想一起打球锻炼身体～","PENDING")))
                    "chat" -> ChatScreen(padding, 2, "周末羽毛球活动讨论", listOf(ChatMessage(1, 1, "校园同学", "TEXT", "你好，请问周末在哪里集合？我会提前到。", "2026-10-12 14:00"), ChatMessage(2, 2, "我", "TEXT", "好的，到时候见！", "14:01")), {}, false, { _, done -> done(true) }, { _, done -> done(true) },businessTitle=activity.title,businessSubtitle=activity.eventTime+" · "+activity.location,businessArt=ReferenceArt.BadmintonDetail,onBusiness={})
                    "publish-result" -> PublishingResultScreen(padding,listOf(post.copy(title="给图书馆自习区的一点建议",moderationStatus="PENDING")),listOf(activity.copy(title="周末羽毛球",moderationStatus="REJECTED")),listOf(task),"图书馆自习日常",{},{},{},{},{},{},initialPending=true,onModeration={})
                    "my-content" -> MyContentScreen(padding,"ACTIVITY",listOf(post),listOf(activity),listOf(task),{},{},{},{},{},currentUserId=activity.creatorId)
                    "help-progress" -> HelpDetailScreen(padding,task.copy(status="已接取",assigneeId=2),2,emptyList(),{},{},{},{},{},{},{},{})
                    else -> EmptyDetailScreen(padding, {})
                }
            }
        } } } }
    }
}
