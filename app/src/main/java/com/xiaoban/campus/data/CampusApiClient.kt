package com.xiaoban.campus.data

import android.content.Context
import com.xiaoban.campus.ui.HelpTask
import com.xiaoban.campus.ui.PartnerActivity
import com.xiaoban.campus.ui.Post
import com.xiaoban.campus.ui.CampusComment
import com.xiaoban.campus.ui.CampusNotification
import com.xiaoban.campus.ui.CampusApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.UUID
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

data class CampusProfile(
    val id: Long,
    val nickname: String,
    val campus: String,
    val grade: String,
    val certificationStatus: String = "UNVERIFIED",
    val avatarUrl: String = "",
    val accountStatus: String = "ACTIVE"
)

data class PointAccount(val available: Int, val frozen: Int)
data class PointLedger(val id: Long, val type: String, val delta: Int, val balance: Int, val remark: String, val time: String)
data class IdentityState(val id: Long, val status: String, val reason: String?)
data class Conversation(val id: Long, val title: String, val lastMessage: String, val unread: Int, val time: String, val readOnly: Boolean = false, val businessType: String = "", val businessId: Long = 0)
data class ChatMessage(val id: Long, val senderId: Long, val sender: String, val type: String, val content: String, val time: String)
data class TrustSummary(val rating: Double, val reviewCount: Int)
data class ActivityMember(val userId: Long, val nickname: String, val checkedIn: Boolean)
data class ActivityLifecycle(val status: String, val myApplication: String, val checkedIn: Boolean, val members: List<ActivityMember>)
data class ActivityCode(val code: String, val expires: String)
data class SafetyCase(val id: Long, val kind: String, val reason: String, val status: String, val resolution: String, val time: String)
data class SearchItem(val id: Long, val title: String, val summary: String, val author: String, val category: String, val businessType: String = "")
data class SearchPage(val items: List<SearchItem>, val hasMore: Boolean)
data class AccountCase(val id: Long,val type: String,val status: String,val version: Int,val createdAt: String,val withdrawUntil: String,val canWithdraw: Boolean,val reason: String)
data class AccountAccess(val status: String,val limited: Boolean,val reason: String,val appeals: List<SafetyCase>)
data class PhoneRecoveryChallenge(val challenge: String,val resendAfterSeconds: Int,val mockMode: Boolean,val message: String)
data class ClosurePreview(val help: Int,val activities: Int,val cases: Int,val identity: Int,val frozen: Int,val available: Int,val ledgerMismatch: Boolean) {
    val blocked: Boolean get() = help+activities+cases+identity+frozen>0 || frozen<0 || available<0 || ledgerMismatch
}

data class PostRevision(val id: Long,val status: String,val reason: String,val title: String,val content: String,val category: String,val topics: List<String>,val images: List<String>)

class CampusApiException(message: String, val code: Int = -1) : Exception(message)

class CampusApiClient(context: Context) {
    private val preferences = context.getSharedPreferences("campus_api_v1", Context.MODE_PRIVATE)
    private val connection = LocalConnection.get(context)

    val baseUrl: String get() = connection.displayBase
    val connectionSetting: String get() = connection.setting
    val connectionStatus: String get() = if(connection.automatic) connection.status else "手动连接"
    val connectionReady: Boolean get() = connection.ready
    suspend fun refreshConnection(): String = connection.resolve()

    private var token: String?
        get() = preferences.getString("access_token", null)
        set(value) {
            preferences.edit().apply {
                if (value == null) remove("access_token") else putString("access_token", value)
            }.apply()
        }

    val hasSession: Boolean get() = !token.isNullOrBlank()
    var limitedSession by androidx.compose.runtime.mutableStateOf(preferences.getBoolean("limited_session",false))
        private set
    var sessionExpired by androidx.compose.runtime.mutableStateOf(false)
        private set
    val savedProfile: CampusProfile?
        get() {
            val id = preferences.getLong("user_id", 0)
            if (id <= 0) return null
            return CampusProfile(id, preferences.getString("nickname", "") ?: "",
                preferences.getString("campus", "") ?: "", preferences.getString("grade", "") ?: "",
                preferences.getString("certification", "UNVERIFIED") ?: "UNVERIFIED",
                preferences.getString("avatar_url", "") ?: "",preferences.getString("account_status","ACTIVE") ?: "ACTIVE")
        }

    suspend fun login(server: String, schoolId: Long, mobile: String, password: String): CampusProfile {
        configureServer(server)
        val body = JSONObject()
            .put("schoolId", schoolId)
            .put("mobile", mobile.trim())
            .put("password", password)
        return storeLogin(request("POST", "/auth/login", body, authenticated = false))
    }

    suspend fun register(
        server: String,
        schoolId: Long,
        mobile: String,
        password: String,
        nickname: String,
        campus: String,
        grade: String
    ): CampusProfile {
        configureServer(server)
        val body = JSONObject()
            .put("schoolId", schoolId)
            .put("mobile", mobile.trim())
            .put("password", password)
            .put("nickname", nickname.trim())
            .put("campus", campus.trim())
            .put("grade", grade.trim())
        return storeLogin(request("POST", "/auth/register", body, authenticated = false))
    }

    suspend fun verifySession(): CampusProfile = request("GET", "/auth/me").toProfile().also(::saveProfile)
    suspend fun registrationCatalog(server:String):JSONArray = requestData("GET","/configuration/registration",null,false,null,normalizeServer(server)) as? JSONArray ?: JSONArray()
    suspend fun probeServer(server: String): String {
        val normalized=normalizeServer(server)
        val json=requestData("GET","/status",null,false,null,normalized) as? JSONObject
            ?: throw CampusApiException("不是校伴后台，请检查地址")
        if(json.optString("service")!="campus-api" || json.optString("database")!="UP" || json.optString("redis")!="UP")
            throw CampusApiException("后台尚未就绪，请检查数据库和Redis")
        return "连接成功 · 数据库与Redis正常，可以注册或登录"
    }

    suspend fun logout() {
        runCatching { request("POST", "/auth/logout", JSONObject()) }
        token = null
        sessionExpired=false
        limitedSession=false
        preferences.edit().remove("limited_session").remove("account_status").apply()
        preferences.edit().remove("user_id").remove("nickname").remove("campus").remove("grade").remove("certification").remove("avatar_url").apply()
    }

    suspend fun sendRecoveryCode(server: String,school: Long,mobile: String): PhoneRecoveryChallenge {
        val json=requestData("POST","/account-assistance/phone/code",JSONObject().put("schoolId",school).put("mobile",mobile),false,null,normalizeServer(server)) as JSONObject
        return PhoneRecoveryChallenge(json.getString("challenge"),json.optInt("resendAfterSeconds",60),json.optBoolean("mockMode"),json.optString("message"))
    }
    suspend fun verifyRecoveryCode(server: String,school: Long,mobile: String,challenge: String,code: String): String =
        (requestData("POST","/account-assistance/phone/verify",JSONObject().put("schoolId",school).put("mobile",mobile).put("challenge",challenge).put("code",code),false,null,normalizeServer(server)) as JSONObject).getString("resetCredential")
    suspend fun resetPhonePassword(server: String,school: Long,mobile: String,credential: String,password: String){
        requestData("POST","/account-assistance/phone/reset",JSONObject().put("schoolId",school).put("mobile",mobile).put("credential",credential).put("password",password),false,null,normalizeServer(server))
    }
    @android.annotation.SuppressLint("ApplySharedPref") // Persist before sending so a process restart can retry the same request.
    suspend fun recoverAccount(server: String,school: Long,mobile: String,reason: String): String {
        val normalized=normalizeServer(server)
        val proposed=savedRecoveryQuery(server,school,mobile).ifBlank{java.util.UUID.randomUUID().toString().replace("-","")}
        withContext(Dispatchers.IO) {
            if(!preferences.edit().putString(recoveryPreference(normalized,school,mobile),proposed).commit())
                throw CampusApiException("无法保存查询码，本次未提交，请检查手机存储后重试")
        }
        val data=requestData("POST","/account-assistance/recover",JSONObject().put("schoolId",school).put("mobile",mobile).put("reason",reason).put("queryKey",proposed),false,null,normalized) as JSONObject
        val key=data.getString("queryKey")
        preferences.edit().putString(recoveryPreference(normalized,school,mobile),key).apply()
        return key
    }
    private fun recoveryPreference(server: String,school: Long,mobile: String): String = "recovery_query_"+java.security.MessageDigest.getInstance("SHA-256").digest("${normalizeServer(server)}|$school|$mobile".toByteArray()).joinToString(""){"%02x".format(it)}
    fun savedRecoveryQuery(server: String,school: Long,mobile: String): String = runCatching{preferences.getString(recoveryPreference(server,school,mobile),"").orEmpty()}.getOrDefault("")
    fun clearRecoveryQuery(server: String,school: Long,mobile: String){preferences.edit().remove(recoveryPreference(server,school,mobile)).apply()}
    suspend fun trackRecovery(server: String,key: String): String = (requestData("POST","/account-assistance/track",JSONObject().put("queryKey",key),false,null,normalizeServer(server)) as JSONObject).getString("status")
    suspend fun resetRecoveredPassword(server: String,credential: String,password: String){requestData("POST","/account-assistance/reset",JSONObject().put("credential",credential).put("password",password),false,null,normalizeServer(server))}
    suspend fun accountCases(): List<AccountCase> = requestArray("/account-assistance/mine").toObjects().map {
        AccountCase(it.getLong("id"),it.getString("type"),it.getString("status"),it.getInt("version"),displayTime(it.optString("createdAt")),displayTime(it.optString("withdrawUntil")),it.optInt("canWithdraw")==1 || it.optBoolean("canWithdraw"),it.optString("reason"))
    }
    suspend fun closurePreview(): ClosurePreview = request("GET","/account-assistance/closure-preview").let {
        ClosurePreview(it.optInt("help"),it.optInt("activities"),it.optInt("cases"),it.optInt("identityPending"),it.optInt("frozen",-1),it.optInt("available",-1),it.optInt("ledgerMismatch")==1||it.optBoolean("ledgerMismatch"))
    }
    suspend fun requestClosure(password: String,reason: String,surrender: Boolean): String = request("POST","/account-assistance/closure",JSONObject().put("password",password).put("reason",reason).put("surrender",surrender)).getString("queryKey")
    suspend fun withdrawClosure(item: AccountCase){request("POST","/account-assistance/closure/${item.id}/withdraw",JSONObject().put("version",item.version))}
    suspend fun accountAccess(): AccountAccess = request("GET","/account-access").let {json ->
        val limited=json.optBoolean("limitedSession");limitedSession=limited;preferences.edit().putBoolean("limited_session",limited).apply()
        AccountAccess(json.getString("accountStatus"),limited,json.optString("reason"),json.optJSONArray("appeals")?.toObjects().orEmpty().map {SafetyCase(it.getLong("id"),"账号申诉",it.optString("reason"),it.optString("status"),it.optString("resolution").takeUnless{v->v=="null"}.orEmpty(),displayTime(it.optString("createdAt")))})
    }
    suspend fun appealAccount(reason: String){request("POST","/account-access/appeals",JSONObject().put("reason",reason))}

    suspend fun loadPosts(): List<Post> {
        val feed = request("GET", "/posts?page=1&pageSize=50").getJSONArray("items").toObjects().map(::toPost)
        val mine = requestArray("/posts/mine").toObjects().map(::toPost)
        return (mine + feed).distinctBy { it.id }
    }

    suspend fun search(type: String, keyword: String, page: Int): SearchPage {
        val encoded=java.net.URLEncoder.encode(keyword,"UTF-8")
        val json=request("GET","/discover/search?type=$type&keyword=$encoded&page=$page&pageSize=20")
        return SearchPage(json.getJSONArray("items").toObjects().map {
            SearchItem(it.getLong("id"),it.optString("title"),it.optString("summary"),it.optString("author"),it.optString("category"))
        },json.optBoolean("hasMore"))
    }

    suspend fun loadActivities(): List<PartnerActivity> {
        val feed = request("GET", "/activities?page=1&pageSize=50").getJSONArray("items").toObjects().map(::toActivity)
        val mine = requestArray("/activities/mine").toObjects().map(::toActivity)
        val appliedIds = requestArray("/activities/applications/me").toObjects()
            .filter { it.optString("status") in listOf("PENDING","APPROVED") }.map { it.getLong("activityId") }.toSet()
        val missing=appliedIds.filter { id->(mine+feed).none{it.id==id} }.mapNotNull { id->runCatching{activityDetail(id)}.getOrNull() }
        return (mine + feed + missing).distinctBy { it.id }.map { it.copy(applied = it.id in appliedIds) }
    }

    suspend fun loadHelpTasks(): List<HelpTask> {
        val feed = request("GET", "/help-tasks?page=1&pageSize=50").getJSONArray("items").toObjects().map(::toHelp)
        val mine = requestArray("/help-tasks/mine").toObjects().map(::toHelp)
        val appliedIds = requestArray("/help-tasks/applications/me").toObjects()
            .filter { it.optString("status") in listOf("PENDING","APPROVED") }.map { it.getLong("helpTaskId") }.toSet()
        val missing=appliedIds.filter { id->(mine+feed).none{it.id==id} }.mapNotNull { id->runCatching{helpDetail(id)}.getOrNull() }
        return (mine + feed + missing).distinctBy { it.id }.map { it.copy(applied = it.id in appliedIds) }
    }

    suspend fun publishPost(title: String, content: String, category: String, topics: List<String>, images: List<String> = emptyList()): Post {
        val body = JSONObject().put("title", title).put("content", content).put("category", category)
            .put("topics", JSONArray(topics)).put("images", JSONArray(images))
        return toPost(request("POST", "/posts", body, idempotencyKey = newKey()))
    }

    suspend fun revisePost(post: Post,title: String,content: String,category: String,topics: List<String>,images: List<String>){
        request("POST","/posts/${post.id}/revisions",JSONObject().put("version",post.version).put("content",JSONObject().put("title",title).put("content",content).put("category",category).put("topics",JSONArray(topics)).put("images",JSONArray(images))))
    }
    suspend fun postRevisions(id: Long): List<PostRevision> = requestArray("/posts/$id/revisions").toObjects().map{PostRevision(it.getLong("id"),it.getString("status"),it.optString("reason").takeUnless{v->v=="null"}.orEmpty(),it.getString("title"),it.getString("content"),it.getString("category"),runCatching{JSONArray(it.optString("topicsJson","[]")).strings()}.getOrDefault(emptyList()),runCatching{JSONArray(it.optString("imagesJson","[]")).strings()}.getOrDefault(emptyList()))}
    suspend fun deletePost(post: Post){request("DELETE","/posts/${post.id}",JSONObject().put("version",post.version))}
    suspend fun deleteComment(comment: CampusComment){request("DELETE","/posts/comments/${comment.id}",JSONObject().put("version",comment.version))}

    suspend fun publishActivity(
        title: String,
        description: String,
        category: String,
        startTime: String,
        endTime: String,
        location: String,
        memberLimit: Int,
        deadline: String,
        requirement: String
    ): PartnerActivity {
        val body = JSONObject().put("title", title).put("description", description).put("category", category)
            .put("startTime", startTime).put("endTime", endTime).put("applyDeadline", deadline)
            .put("publicLocation", location).put("memberLimit", memberLimit).put("requirement", requirement)
        return toActivity(request("POST", "/activities", body, idempotencyKey = newKey()))
    }

    suspend fun publishHelp(
        title: String,
        description: String,
        category: String,
        expectedTime: String,
        location: String,
        rewardPoints: Int,completeDue:String?=null,returnDue:String?=null,agreement:String?=null
    ): HelpTask {
        val body = JSONObject().put("title", title).put("description", description).put("category", category)
            .put("expectedTime", expectedTime).put("publicLocation", location).put("rewardPoints", rewardPoints).put("completeDue",completeDue ?: JSONObject.NULL).put("returnDue",returnDue ?: JSONObject.NULL).put("agreement",agreement ?: JSONObject.NULL)
        return toHelp(request("POST", "/help-tasks", body, idempotencyKey = newKey()))
    }

    suspend fun applyActivity(id: Long) {
        request("POST", "/activities/$id/applications", JSONObject().put("message", "想参加这个活动"), idempotencyKey = newKey())
    }

    suspend fun withdrawActivity(id: Long) {
        request("POST", "/activities/$id/applications/me/withdraw", JSONObject())
    }

    suspend fun activityDetail(id: Long): PartnerActivity {
        val detail=toActivity(request("GET", "/activities/$id"))
        val applied=requestArray("/activities/applications/me").toObjects().any { it.optLong("activityId")==id && it.optString("status") in listOf("PENDING","APPROVED") }
        return detail.copy(applied=applied)
    }
    suspend fun helpDetail(id: Long): HelpTask {
        val detail=toHelp(request("GET", "/help-tasks/$id"))
        val applied=requestArray("/help-tasks/applications/me").toObjects().any { it.optLong("helpTaskId")==id && it.optString("status") in listOf("PENDING","APPROVED") }
        return detail.copy(applied=applied)
    }
    suspend fun postDetail(id: Long): Post = toPost(request("GET", "/posts/$id"))
    suspend fun favorites(): List<Post> = requestArray("/posts/favorites").toObjects().map(::toPost)
    suspend fun activityLifecycle(id: Long): ActivityLifecycle = lifecycle(request("GET", "/activities/$id/lifecycle"))
    suspend fun generateCheckinCode(id: Long): ActivityCode = request("POST", "/activities/$id/checkin-code", JSONObject()).let { ActivityCode(it.getString("code"), displayTime(it.getString("expiresAt"))) }
    suspend fun checkin(id: Long, code: String): ActivityLifecycle = lifecycle(request("POST", "/activities/$id/checkin", JSONObject().put("code", code)))
    suspend fun completeActivity(id: Long): ActivityLifecycle = lifecycle(request("POST", "/activities/$id/complete", JSONObject()))
    suspend fun cancelActivity(id: Long, reason: String): ActivityLifecycle = lifecycle(request("POST", "/activities/$id/cancel", JSONObject().put("reason", reason)))
    suspend fun rejectActivity(id: Long, applicationId: Long, reason: String) { request("POST", "/activities/$id/applications/$applicationId/reject", JSONObject().put("reason", reason)) }
    suspend fun updateProfile(nickname: String, campus: String, grade: String): CampusProfile = request("PUT", "/auth/me", JSONObject().put("nickname", nickname).put("campus", campus).put("grade", grade)).toProfile().also(::saveProfile)
    suspend fun changePassword(old: String, new: String) { request("POST", "/auth/password", JSONObject().put("oldPassword", old).put("newPassword", new)); logout() }
    private fun lifecycle(json: JSONObject) = ActivityLifecycle(json.optString("status"), json.optString("myApplicationStatus", ""), json.optBoolean("checkedIn"), json.optJSONArray("members")?.toObjects().orEmpty().map { ActivityMember(it.getLong("userId"), it.optString("nickname"), it.optBoolean("checkedIn")) })

    suspend fun applyHelp(id: Long) {
        request("POST", "/help-tasks/$id/applications", JSONObject().put("message", "我可以提供帮助"), idempotencyKey = newKey())
    }

    suspend fun withdrawHelp(id: Long) {
        request("POST", "/help-tasks/$id/applications/me/withdraw", JSONObject())
    }

    suspend fun likePost(id: Long, liked: Boolean): Post =
        toPost(request(if (liked) "DELETE" else "PUT", "/posts/$id/like"))

    suspend fun favoritePost(id: Long, favorited: Boolean): Post =
        toPost(request(if (favorited) "DELETE" else "PUT", "/posts/$id/favorite"))

    suspend fun loadComments(id: Long): List<CampusComment> = requestArray("/posts/$id/comments").toObjects().map {
        CampusComment(it.getLong("id"), it.optString("author"), it.optString("content"), displayTime(it.optString("createdAt")),it.optLong("authorId"),it.optInt("version"))
    }

    suspend fun comment(id: Long, content: String): CampusComment {
        val data = request("POST", "/posts/$id/comments", JSONObject().put("content", content), idempotencyKey = newKey())
        return CampusComment(data.getLong("id"), data.optString("author"), data.optString("content"), displayTime(data.optString("createdAt")),data.optLong("authorId"),data.optInt("version"))
    }

    suspend fun notifications(): List<CampusNotification> = request("GET", "/notifications")
        .optJSONArray("items")?.toObjects().orEmpty().map {
            CampusNotification(it.getLong("id"), it.optString("type"), it.optString("title"), it.optString("body"),
                it.optString("businessType"), it.optLong("businessId").takeIf { value -> value > 0 },
                it.optBoolean("read"), displayTime(it.optString("createdAt")))
        }

    suspend fun markNotificationRead(id: Long) { request("POST", "/notifications/$id/read", JSONObject()) }
    suspend fun markAllNotificationsRead() { request("POST", "/notifications/read-all", JSONObject()) }

    suspend fun activityApplications(id: Long): List<CampusApplication> = requestArray("/activities/$id/applications").toApplications()
    suspend fun approveActivityApplication(activityId: Long, applicationId: Long) {
        request("POST", "/activities/$activityId/applications/$applicationId/approve", JSONObject())
    }
    suspend fun helpApplications(id: Long): List<CampusApplication> = requestArray("/help-tasks/$id/applications").toApplications()
    suspend fun approveHelpApplication(taskId: Long, applicationId: Long) {
        request("POST", "/help-tasks/$taskId/applications/$applicationId/approve", JSONObject())
    }
    suspend fun appealableDecisions():JSONArray=requestArray("/decision-appeals/decisions")
    suspend fun submitDecisionAppeal(kind:String,id:Long,version:Int,reason:String,evidence:String){request("POST","/decision-appeals",JSONObject().put("kind",kind).put("id",id).put("version",version).put("reason",reason).put("evidence",evidence))}

    suspend fun campusConfiguration():JSONObject=request("GET","/configuration")

    suspend fun moderationResults(page:Int=1):JSONObject=request("GET","/moderation/mine?page=$page&size=30")

    suspend fun helpPrivate(id:Long):JSONObject=request("GET","/help-tasks/$id/private")
    suspend fun uploadHelpImage(bytes:ByteArray):String=uploadMultipart("/help-private/images",bytes,"proof.jpg","image/jpeg").getString("id")
    suspend fun helpReceipt(id:Long,version:Int,body:String,images:List<String>){request("POST","/help-tasks/$id/receipt",JSONObject().put("version",version).put("body",body.trim()).put("images",JSONArray(images)))}
    suspend fun confirmHelpVersion(id:Long,version:Int){request("POST","/help-tasks/$id/private/confirm",JSONObject().put("version",version))}
    suspend fun openHelpCase(id:Long,version:Int,type:String,reason:String){request("POST","/help-tasks/$id/exception",JSONObject().put("taskVersion",version).put("type",type).put("reason",reason.trim()))}
    suspend fun answerHelpCase(id:Long,version:Int,agree:Boolean){request("POST","/help-tasks/exceptions/$id/answer",JSONObject().put("version",version).put("agree",agree))}
    suspend fun withdrawHelpCase(id:Long,version:Int,reason:String){request("POST","/help-tasks/exceptions/$id/withdraw",JSONObject().put("version",version).put("reason",reason.trim()))}
    suspend fun addHelpEvidence(id:Long,caseVersion:Int,evidenceVersion:Int,body:String,images:List<String>){request("POST","/help-tasks/exceptions/$id/evidence",JSONObject().put("caseVersion",caseVersion).put("evidenceVersion",evidenceVersion).put("body",body.trim()).put("images",JSONArray(images)))}
    suspend fun appealHelpCase(id:Long,reason:String){request("POST","/help-tasks/exceptions/$id/appeal",JSONObject().put("reason",reason.trim()))}
    suspend fun helpImageBytes(id:String):ByteArray=withContext(Dispatchers.IO){
        require(id.matches(Regex("[0-9a-f-]{36}")))
        val endpoint=connection.resolve()
        val connection=this@CampusApiClient.connection.open("$endpoint/app/v1/help-private/images/$id").apply{connectTimeout=10000;readTimeout=20000;useCaches=false;setRequestProperty("X-App-Token",token ?: throw CampusApiException("登录已失效",40101))}
        try{if(connection.responseCode !in 200..299||!connection.contentType.orEmpty().startsWith("image/jpeg"))throw CampusApiException("私有图片不存在或无权访问");connection.inputStream.use{it.readBytes()}}finally{connection.disconnect()}
    }
    suspend fun submitHelpCompletion(id: Long): HelpTask = toHelp(request("POST", "/help-tasks/$id/completion/submit", JSONObject()))
    suspend fun confirmHelpCompletion(id: Long): HelpTask = toHelp(request("POST", "/help-tasks/$id/completion/confirm", JSONObject()))
    suspend fun cancelHelp(id: Long): HelpTask = toHelp(request("POST", "/help-tasks/$id/cancel", JSONObject()))

    suspend fun pointAccount(): PointAccount = request("GET", "/points").let { PointAccount(it.optInt("available"), it.optInt("frozen")) }
    suspend fun pointLedger(): List<PointLedger> = requestArray("/points/ledger").toObjects().map {
        PointLedger(it.getLong("id"), it.optString("type"), it.optInt("delta"), it.optInt("balanceAfter"), it.optString("remark"), displayTime(it.optString("createdAt")))
    }
    suspend fun identity(): IdentityState? = requestData("GET", "/safety/identity/me", null, true, null).let { raw ->
        (raw as? JSONObject)?.let { IdentityState(it.getLong("verificationId"), it.optString("verificationStatus"), it.optString("rejectReason").takeIf(String::isNotBlank)) }
    }
    suspend fun submitIdentity(realName: String, studentNo: String, proofUrl: String): IdentityState {
        val it = request("POST", "/safety/identity", JSONObject().put("realName", realName).put("studentNo", studentNo).put("proofUrl", proofUrl))
        return IdentityState(it.getLong("verificationId"), it.optString("verificationStatus"), it.optString("rejectReason").takeIf(String::isNotBlank))
    }
    suspend fun report(type: String, id: Long, reason: String, detail: String,attachments:List<String> = emptyList()) {
        request("POST", "/safety/reports", JSONObject().put("contentType", type).put("contentId", id).put("reasonCode", reason).put("detail", detail).put("attachments",JSONArray(attachments)))
    }
    suspend fun appeal(reportId: Long?, type: String?, contentId: Long?, reason: String) {
        request("POST", "/safety/appeals", JSONObject().put("reportId", reportId ?: JSONObject.NULL).put("contentType", type ?: JSONObject.NULL).put("contentId", contentId ?: JSONObject.NULL).put("reason", reason))
    }
    suspend fun safetyCases(): List<SafetyCase> = requestArray("/safety/reports/me").toObjects().map {
        SafetyCase(it.getLong("reportId"),"举报",it.optString("reasonCode"),it.optString("reportStatus"),it.optString("resolution"),displayTime(it.optString("createdAt")))
    } + requestArray("/safety/appeals/me").toObjects().map {
        SafetyCase(it.getLong("appealId"),"申诉",it.optString("reason"),it.optString("appealStatus"),it.optString("resolution"),displayTime(it.optString("createdAt")))
    }
    suspend fun conversations(): List<Conversation> = requestArray("/conversations").toObjects().map {
        Conversation(it.getLong("id"), it.optString("title"), it.optString("lastMessage"), it.optInt("unreadCount"), displayTime(it.optString("updatedAt")), it.optBoolean("readOnly"), it.optString("businessType"), it.optLong("businessId"))
    }
    suspend fun openConversation(type: String, id: Long): Conversation = request("POST", "/conversations/open/$type/$id", JSONObject()).let {
        Conversation(it.getLong("id"), it.optString("title"), it.optString("lastMessage"), it.optInt("unreadCount"), displayTime(it.optString("updatedAt")), it.optBoolean("readOnly"), it.optString("businessType"), it.optLong("businessId"))
    }
    suspend fun chatMessages(id: Long, afterId: Long? = null): List<ChatMessage> = requestArray("/conversations/$id/messages${afterId?.let { "?afterId=$it" } ?: ""}").toObjects().map {
        ChatMessage(it.getLong("id"), it.getLong("senderId"), it.optString("sender"), it.optString("type"), it.optString("content"), displayTime(it.optString("createdAt")))
    }
    suspend fun sendMessage(id: Long, type: String, content: String): ChatMessage = request("POST", "/conversations/$id/messages", JSONObject().put("type", type).put("content", content)).let {
        ChatMessage(it.getLong("id"), it.getLong("senderId"), it.optString("sender"), it.optString("type"), it.optString("content"), displayTime(it.optString("createdAt")))
    }
    suspend fun receivedReviews(userId:Long):JSONObject = request("GET", "/reviews/users/$userId")
    suspend fun trustSummary(userId: Long): TrustSummary = request("GET", "/reviews/users/$userId").let { TrustSummary(it.optDouble("rating"), it.optInt("reviewCount")) }
    suspend fun review(revieweeId: Long, businessType: String, businessId: Long, rating: Int, content: String) {
        request("POST", "/reviews", JSONObject().put("revieweeId", revieweeId).put("businessType", businessType).put("businessId", businessId).put("rating", rating).put("tags", JSONArray()).put("content", content))
    }

    suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String, identity: Boolean = false): String =
        uploadMultipart("/media/${if(identity) "identity-images" else "images"}", bytes, fileName, mimeType).getString("url")

    suspend fun updateAvatar(bytes: ByteArray): CampusProfile =
        uploadMultipart("/auth/avatar", bytes, "avatar.jpg", "image/jpeg").toProfile().also(::saveProfile)

    private suspend fun uploadMultipart(path: String, bytes: ByteArray, fileName: String, mimeType: String): JSONObject = withContext(Dispatchers.IO) {
        val boundary = "Campus${UUID.randomUUID()}"
        val endpoint=connection.resolve()
        val connection = this@CampusApiClient.connection.open("$endpoint/app/v1$path").apply {
            requestMethod = "POST"; doOutput = true; connectTimeout = 10_000; readTimeout = 20_000
            setRequestProperty("X-App-Token", token ?: throw CampusApiException("登录已失效", 40101))
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        try {
            connection.outputStream.use { out ->
                out.write("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"$fileName\"\r\nContent-Type: $mimeType\r\n\r\n".toByteArray())
                out.write(bytes); out.write("\r\n--$boundary--\r\n".toByteArray())
            }
            val raw = (if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
            val envelope = JSONObject(raw); if (envelope.optInt("code") != 0) throw CampusApiException(envelope.optString("message", "上传失败"), envelope.optInt("code"))
            envelope.getJSONObject("data")
        } finally { connection.disconnect() }
    }

    private fun configureServer(server: String) {
        connection.configure(normalizeServer(server))
    }

    private fun normalizeServer(server: String): String {
        val normalized = server.trim().trimEnd('/')
        if(normalized=="auto")return normalized
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://"))
            throw CampusApiException("服务器地址需要以 http:// 或 https:// 开头")
        val url = runCatching { java.net.URI(normalized) }.getOrNull()
        if (url?.host.isNullOrBlank() || url?.rawUserInfo != null || url?.rawQuery != null || url?.rawFragment != null)
            throw CampusApiException("请填写有效的后端地址，不要包含账号、查询参数或片段")
        return normalized
    }

    private fun storeLogin(data: JSONObject): CampusProfile {
        sessionExpired=false
        token = data.getString("accessToken")
        limitedSession=data.optBoolean("limitedSession")
        preferences.edit().putBoolean("limited_session",limitedSession).apply()
        return data.getJSONObject("user").toProfile().also(::saveProfile)
    }

    private fun saveProfile(profile: CampusProfile) {
        preferences.edit().putLong("user_id", profile.id).putString("nickname", profile.nickname)
            .putString("campus", profile.campus).putString("grade", profile.grade).putString("certification", profile.certificationStatus).putString("avatar_url", profile.avatarUrl).putString("account_status",profile.accountStatus).apply()
    }

    private suspend fun request(
        method: String,
        path: String,
        body: JSONObject? = null,
        authenticated: Boolean = true,
        idempotencyKey: String? = null
    ): JSONObject = requestData(method, path, body, authenticated, idempotencyKey) as? JSONObject ?: JSONObject()

    private suspend fun requestArray(path: String): JSONArray =
        requestData("GET", path, null, true, null) as? JSONArray ?: JSONArray()

    private suspend fun requestData(
        method: String,
        path: String,
        body: JSONObject?,
        authenticated: Boolean,
        idempotencyKey: String?,
        serverOverride: String? = null
    ): Any? = withContext(Dispatchers.IO) {
        val endpoint=connection.resolve(serverOverride)
        val connection = this@CampusApiClient.connection.open("$endpoint/app/v1$path").apply {
            requestMethod = method
            connectTimeout = 8_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            if (authenticated) {
                val currentToken = token ?: throw CampusApiException("登录已失效，请重新登录", 40101)
                setRequestProperty("X-App-Token", currentToken)
            }
            idempotencyKey?.let { setRequestProperty("Idempotency-Key", it) }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
        }
        try {
            if (body != null) connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            val envelope = runCatching { JSONObject(raw) }.getOrElse {
                throw CampusApiException("服务器响应异常（HTTP ${connection.responseCode}）")
            }
            val code = envelope.optInt("code", connection.responseCode)
            if (connection.responseCode !in 200..299 || code != 0) {
                if (authenticated && (code == 40101 || code==41003 && connection.responseCode==401)) {token = null;sessionExpired=true}
                if (code==41003 && connection.responseCode==403) {limitedSession=true;preferences.edit().putBoolean("limited_session",true).apply()}
                throw CampusApiException(envelope.optString("message", "请求失败"), code)
            }
            envelope.opt("data").takeUnless { it == null || it == JSONObject.NULL }
        } catch (error: CampusApiException) {
            throw error
        } catch (error: Exception) {
            throw CampusApiException("无法连接服务器，请检查地址和后台服务：${error.message ?: "网络错误"}")
        } finally {
            connection.disconnect()
        }
    }

    private fun toPost(json: JSONObject) = Post(
        id = json.getLong("id"), author = json.optString("author", "校园同学"), authorTag = "校园同学",
        time = displayTime(json.optString("publishedAt")), category = json.optString("category"),
        title = json.optString("title"), body = json.optString("content"), topics = json.optJSONArray("topics").strings(),
        likes = json.optInt("likes", json.optInt("likeCount")), comments = json.optInt("comments", json.optInt("commentCount")),
        moderationStatus = json.optString("moderationStatus", "APPROVED"), authorId = json.optLong("authorId"),
        liked = json.optBoolean("liked"), favorited = json.optBoolean("favorited"), imageUrls = json.optJSONArray("images").strings(),version=json.optInt("version"),postStatus=json.optString("postStatus","PUBLISHED"),restricted=json.optBoolean("restricted")
    )

    private fun toActivity(json: JSONObject) = PartnerActivity(
        id = json.getLong("id"), author = json.optString("creator", "校园同学"), category = json.optString("category"),
        title = json.optString("title"), description = json.optString("description"),
        eventTime = "${displayTime(json.optString("startTime"))}—${displayTime(json.optString("endTime"))}",
        location = json.optString("publicLocation"), currentMembers = json.optInt("memberCount"),
        maxMembers = json.optInt("memberLimit"), deadline = displayTime(json.optString("applyDeadline")),
        requirement = json.optString("requirement", "无特殊要求"),
        moderationStatus = json.optString("moderationStatus", "APPROVED"), creatorId = json.optLong("creatorId"), authorTag = "校园同学", restricted=json.optBoolean("restricted"),status = json.optString("status", "RECRUITING")
    )

    private fun toHelp(json: JSONObject) = HelpTask(
        id = json.getLong("id"), author = json.optString("publisher", "校园同学"), category = json.optString("category"),
        title = json.optString("title"), description = json.optString("description"),
        expectedTime = displayTime(json.optString("expectedTime")), location = json.optString("publicLocation"),
        points = json.optInt("rewardPoints"), returnTime = json.optString("agreement").takeUnless{it.isBlank()||it=="null"} ?: "历史未填写",
        status = when (json.optString("status")) { "ASSIGNED" -> "已接取"; "COMPLETION_PENDING" -> "待确认"; "DONE" -> "已完成"; "CANCELLED" -> "已取消"; "EXPIRED" -> "已过期"; else -> "待接取" },
        moderationStatus = json.optString("moderationStatus", "APPROVED"), restricted=json.optBoolean("restricted"), publisherId = json.optLong("publisherId"),
        assigneeId = json.optLong("assigneeId").takeIf { it > 0 },completeDue=json.optString("completeDue").takeUnless{it=="null"}.orEmpty(),returnDue=json.optString("returnDue").takeUnless{it=="null"}.orEmpty()
    )

    private fun JSONObject.toProfile() = CampusProfile(
        id = optLong("id", optLong("userId")), nickname = optString("nickname"),
        campus = optString("campus"), grade = optString("grade"), certificationStatus = optString("certificationStatus", "UNVERIFIED"),
        avatarUrl = optString("avatarUrl").takeUnless { it == "null" }.orEmpty(),accountStatus=optString("accountStatus","ACTIVE")
    )

    private fun displayTime(value: String): String = value.replace('T', ' ').take(16).ifBlank { "刚刚" }
    private fun newKey(): String = UUID.randomUUID().toString()

    companion object { const val DEFAULT_BASE_URL = "http://10.0.2.2:8080" }
}

private fun JSONArray?.strings(): List<String> = if (this == null) emptyList() else List(length()) { optString(it) }
private fun JSONArray.toObjects(): List<JSONObject> = List(length()) { getJSONObject(it) }
private fun JSONArray.toApplications(): List<CampusApplication> = toObjects().map {
    CampusApplication(it.getLong("id"), it.optString("applicant", "校园同学"), it.optString("message"), it.optString("status"))
}
