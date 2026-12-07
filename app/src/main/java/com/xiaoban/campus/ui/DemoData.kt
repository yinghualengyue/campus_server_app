package com.xiaoban.campus.ui

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject

data class Post(
    val id: Long,
    val author: String,
    val authorTag: String,
    val time: String,
    val category: String,
    val title: String,
    val body: String,
    val topics: List<String>,
    val likes: Int,
    val comments: Int,
    val image: Int? = null,
    val activityLink: Boolean = false,
    val moderationStatus: String = "APPROVED",
    val authorId: Long = 0,
    val liked: Boolean = false,
    val favorited: Boolean = false,
    val imageUrls: List<String> = emptyList(),
    val referencePhoto: ReferenceArt? = null,
    val version: Int = 0,val postStatus: String = "PUBLISHED",val restricted: Boolean = false
)

data class PartnerActivity(
    val id: Long,
    val author: String,
    val authorTag: String = "校园认证",
    val time: String = "刚刚",
    val category: String,
    val title: String,
    val description: String,
    val eventTime: String,
    val location: String,
    val currentMembers: Int,
    val maxMembers: Int,
    val deadline: String,
    val requirement: String,
    val image: Int? = null,
    val applied: Boolean = false,
    val moderationStatus: String = "APPROVED",
    val creatorId: Long = 0,
    val restricted: Boolean = false,
    val status: String = "RECRUITING"
)

data class HelpTask(
    val id: Long,
    val author: String,
    val time: String = "刚刚",
    val category: String,
    val title: String,
    val description: String,
    val expectedTime: String,
    val location: String,
    val points: Int,
    val returnTime: String,
    val status: String = "待接取",
    val applied: Boolean = false,
    val moderationStatus: String = "APPROVED",
    val publisherId: Long = 0,
    val assigneeId: Long? = null,
    val restricted:Boolean = false,
    val completeDue:String="",val returnDue:String=""
)

data class CampusComment(val id: Long, val author: String, val content: String, val time: String,val authorId: Long = 0,val version: Int = 0)
data class CampusNotification(val id: Long, val type: String, val title: String, val body: String,
    val businessType: String, val businessId: Long?, val read: Boolean, val time: String)
data class CampusApplication(val id: Long, val applicant: String, val message: String, val status: String)

val defaultPosts = listOf(
    Post(
        id = 1,
        author = "晚风同学",
        authorTag = "大三",
        time = "3小时前",
        category = "校园生活",
        title = "图书馆四楼新开了自习区",
        body = "最近图书馆四楼新开放了一个自习区，环境很安静，桌面宽敞，还有电源和护眼灯。期末复习的同学可以去看看～",
        topics = listOf("图书馆", "学习日常"),
        likes = 286,
        comments = 42,
        image = com.xiaoban.campus.R.drawable.library_study
    ),
    Post(
        id = 2,
        author = "阿澈",
        authorTag = "研一",
        time = "5小时前",
        category = "竞赛交流",
        title = "大创项目组招募设计搭档",
        body = "我们正在做一个面向校园的学习效率工具，想找1–2名喜欢设计和产品的同学，一起头脑风暴、打磨产品。",
        topics = listOf("大创项目", "产品设计", "找搭子"),
        likes = 124,
        comments = 28,
        activityLink = true
    )
)

val defaultActivities = listOf(
    PartnerActivity(
        id = 101,
        author = "羽你同行",
        time = "3小时前",
        category = "运动健身",
        title = "周三晚羽毛球，差1人",
        description = "每周三晚固定场，欢迎喜欢打羽毛球的同学加入！不限水平，重在运动、交朋友～",
        eventTime = "周三 19:00–21:00",
        location = "东校区 · 体育馆",
        currentMembers = 3,
        maxMembers = 4,
        deadline = "周三 18:00",
        requirement = "不限水平，自带球拍",
        image = com.xiaoban.campus.R.drawable.badminton
    )
)

val defaultHelpTasks = listOf(
    HelpTask(
        id = 201,
        author = "小雨同学",
        time = "20分钟前",
        category = "临时借物",
        title = "急借一把雨伞，今晚归还",
        description = "下午去实验楼上课，忘带雨伞；希望在东校区图书馆附近借用，今晚归还。",
        expectedTime = "今天 14:30前",
        location = "东校区 · 图书馆附近",
        points = 5,
        returnTime = "今晚 21:00前"
    )
)

/**
 * UI 缓存与演示模式数据源。在线模式由 CampusApiClient 同步，演示模式继续在本机持久化。
 */
class CampusStore(context: Context, private val cacheKey: String = "demo") {
    private val preferences = context.getSharedPreferences("campus_store_$cacheKey", Context.MODE_PRIVATE)
    val posts = mutableStateListOf<Post>()
    val activities = mutableStateListOf<PartnerActivity>()
    val helpTasks = mutableStateListOf<HelpTask>()

    init {
        posts.addAll(readPosts().ifEmpty { if(cacheKey == "demo") defaultPosts else emptyList() })
        activities.addAll(readActivities().ifEmpty { if(cacheKey == "demo") defaultActivities else emptyList() })
        helpTasks.addAll(readHelpTasks().ifEmpty { if(cacheKey == "demo") defaultHelpTasks else emptyList() })
    }

    fun replaceFromServer(remotePosts: List<Post>, remoteActivities: List<PartnerActivity>, remoteHelpTasks: List<HelpTask>) {
        posts.clear(); posts.addAll(remotePosts)
        activities.clear(); activities.addAll(remoteActivities)
        helpTasks.clear(); helpTasks.addAll(remoteHelpTasks)
        savePosts(); saveActivities(); saveHelpTasks()
    }

    fun upsert(post: Post) {
        posts.removeAll { it.id == post.id }; posts.add(0, post); savePosts()
    }

    fun upsert(activity: PartnerActivity) {
        activities.removeAll { it.id == activity.id }; activities.add(0, activity); saveActivities()
    }

    fun upsert(task: HelpTask) {
        helpTasks.removeAll { it.id == task.id }; helpTasks.add(0, task); saveHelpTasks()
    }

    fun setActivityApplied(id: Long, applied: Boolean) {
        val index = activities.indexOfFirst { it.id == id }
        if (index >= 0) { activities[index] = activities[index].copy(applied = applied); saveActivities() }
    }

    fun setHelpApplied(id: Long, applied: Boolean) {
        val index = helpTasks.indexOfFirst { it.id == id }
        if (index >= 0) { helpTasks[index] = helpTasks[index].copy(applied = applied); saveHelpTasks() }
    }

    fun updatePost(id: Long, transform: (Post) -> Post) {
        val index = posts.indexOfFirst { it.id == id }
        if (index >= 0) { posts[index] = transform(posts[index]); savePosts() }
    }

    fun publishPost(title: String, body: String, category: String, topics: List<String>): Long {
        val id = nextId()
        posts.add(0, Post(id, "小林同学", "大三", "刚刚", category, title, body, topics, 0, 0))
        savePosts()
        return id
    }

    fun publishActivity(title: String, description: String, category: String, eventTime: String, location: String, maxMembers: Int, deadline: String, requirement: String): Long {
        val id = nextId()
        activities.add(0, PartnerActivity(id, "小林同学", category = category, title = title, description = description,
            eventTime = eventTime, location = location, currentMembers = 1, maxMembers = maxMembers,
            deadline = deadline, requirement = requirement))
        saveActivities()
        return id
    }

    fun publishHelp(title: String, description: String, category: String, expectedTime: String, location: String, points: Int, returnTime: String): Long {
        val id = nextId()
        helpTasks.add(0, HelpTask(id, "小林同学", category = category, title = title, description = description,
            expectedTime = expectedTime, location = location, points = points, returnTime = returnTime))
        saveHelpTasks()
        return id
    }

    fun toggleActivityApplication(id: Long): Boolean {
        val index = activities.indexOfFirst { it.id == id }
        if (index < 0) return false
        val updated = activities[index].copy(applied = !activities[index].applied)
        activities[index] = updated
        saveActivities()
        return updated.applied
    }

    fun toggleHelpApplication(id: Long): Boolean {
        val index = helpTasks.indexOfFirst { it.id == id }
        if (index < 0) return false
        val updated = helpTasks[index].copy(applied = !helpTasks[index].applied)
        helpTasks[index] = updated
        saveHelpTasks()
        return updated.applied
    }

    fun search(query: String): Triple<List<Post>, List<PartnerActivity>, List<HelpTask>> {
        val keyword = query.trim()
        if (keyword.isEmpty()) return Triple(posts, activities, helpTasks)
        fun String.matches() = contains(keyword, ignoreCase = true)
        return Triple(
            posts.filter { it.title.matches() || it.body.matches() || it.category.matches() || it.topics.any(String::matches) },
            activities.filter { it.title.matches() || it.description.matches() || it.category.matches() || it.location.matches() },
            helpTasks.filter { it.title.matches() || it.description.matches() || it.category.matches() || it.location.matches() }
        )
    }

    private fun nextId(): Long = maxOf(
        posts.maxOfOrNull { it.id } ?: 0,
        activities.maxOfOrNull { it.id } ?: 0,
        helpTasks.maxOfOrNull { it.id } ?: 0,
        System.currentTimeMillis()
    ) + 1

    private fun readPosts(): List<Post> = readArray("posts") { json ->
        Post(json.getLong("id"), json.getString("author"), json.getString("authorTag"), json.getString("time"),
            json.getString("category"), json.getString("title"), json.getString("body"), json.getStringList("topics"),
            json.optInt("likes"), json.optInt("comments"), readArtwork(json, "POST"), json.optBoolean("activityLink"),
            json.optString("moderationStatus", "APPROVED"), json.optLong("authorId"), json.optBoolean("liked"), json.optBoolean("favorited"), json.getStringList("imageUrls"),version=json.optInt("version"),postStatus=json.optString("postStatus","PUBLISHED"),restricted=json.optBoolean("restricted"))
    }

    private fun readActivities(): List<PartnerActivity> = readArray("activities") { json ->
        PartnerActivity(json.getLong("id"), json.getString("author"), json.optString("authorTag", "校园认证"),
            json.optString("time", "刚刚"), json.getString("category"), json.getString("title"), json.getString("description"),
            json.getString("eventTime"), json.getString("location"), json.getInt("currentMembers"), json.getInt("maxMembers"),
            json.getString("deadline"), json.getString("requirement"), readArtwork(json, "ACTIVITY"), json.optBoolean("applied"),
            json.optString("moderationStatus", "APPROVED"), json.optLong("creatorId"), restricted=json.optBoolean("restricted"),status=json.optString("status", "RECRUITING"))
    }

    // Resource integers can change when artwork is added. Persist stable names and
    // migrate only the two legacy demo fixtures; user photos remain in imageUrls.
    private fun artworkName(image: Int?): String = when(image) {
        com.xiaoban.campus.R.drawable.library_study -> "library_study"
        com.xiaoban.campus.R.drawable.badminton -> "badminton"
        else -> ""
    }
    private fun readArtwork(json: JSONObject, type: String): Int? = when(json.optString("imageName")) {
        "library_study" -> com.xiaoban.campus.R.drawable.library_study
        "badminton" -> com.xiaoban.campus.R.drawable.badminton
        else -> if(cacheKey=="demo" && json.optInt("image")!=0) when {
            type=="POST" && json.optLong("id")==1L -> com.xiaoban.campus.R.drawable.library_study
            type=="ACTIVITY" && json.optLong("id")==101L -> com.xiaoban.campus.R.drawable.badminton
            else -> null
        } else null
    }

    private fun readHelpTasks(): List<HelpTask> = readArray("helpTasks") { json ->
        HelpTask(json.getLong("id"), json.getString("author"), json.optString("time", "刚刚"), json.getString("category"),
            json.getString("title"), json.getString("description"), json.getString("expectedTime"), json.getString("location"),
            json.getInt("points"), json.getString("returnTime"), json.optString("status", "待接取"), json.optBoolean("applied"),
            json.optString("moderationStatus", "APPROVED"), json.optLong("publisherId"), json.optLong("assigneeId").takeIf { it > 0 },restricted=json.optBoolean("restricted"),completeDue=json.optString("completeDue"),returnDue=json.optString("returnDue"))
    }

    private fun <T> readArray(key: String, mapper: (JSONObject) -> T): List<T> = runCatching {
        val array = JSONArray(preferences.getString(key, "[]"))
        List(array.length()) { mapper(array.getJSONObject(it)) }
    }.getOrDefault(emptyList())

    private fun savePosts() = saveArray("posts", posts.map { post ->
        JSONObject().put("id", post.id).put("author", post.author).put("authorTag", post.authorTag).put("time", post.time)
            .put("category", post.category).put("title", post.title).put("body", post.body)
            .put("topics", JSONArray(post.topics)).put("likes", post.likes).put("comments", post.comments)
            .put("imageName", artworkName(post.image)).put("image", post.image ?: 0).put("activityLink", post.activityLink).put("moderationStatus", post.moderationStatus).put("version",post.version).put("postStatus",post.postStatus).put("restricted",post.restricted)
            .put("authorId", post.authorId).put("liked", post.liked).put("favorited", post.favorited).put("imageUrls", JSONArray(post.imageUrls))
    })

    private fun saveActivities() = saveArray("activities", activities.map { item ->
        JSONObject().put("id", item.id).put("author", item.author).put("authorTag", item.authorTag).put("time", item.time)
            .put("category", item.category).put("title", item.title).put("description", item.description)
            .put("eventTime", item.eventTime).put("location", item.location).put("currentMembers", item.currentMembers)
            .put("maxMembers", item.maxMembers).put("deadline", item.deadline).put("requirement", item.requirement)
            .put("imageName", artworkName(item.image)).put("image", item.image ?: 0).put("applied", item.applied).put("moderationStatus", item.moderationStatus).put("creatorId", item.creatorId).put("status", item.status).put("restricted",item.restricted)
    })

    private fun saveHelpTasks() = saveArray("helpTasks", helpTasks.map { item ->
        JSONObject().put("id", item.id).put("author", item.author).put("time", item.time).put("category", item.category)
            .put("title", item.title).put("description", item.description).put("expectedTime", item.expectedTime)
            .put("location", item.location).put("points", item.points).put("returnTime", item.returnTime)
            .put("status", item.status).put("applied", item.applied).put("moderationStatus", item.moderationStatus)
            .put("publisherId", item.publisherId).put("assigneeId", item.assigneeId ?: 0).put("restricted",item.restricted).put("completeDue",item.completeDue).put("returnDue",item.returnDue)
    })

    private fun saveArray(key: String, values: List<JSONObject>) {
        preferences.edit().putString(key, JSONArray(values).toString()).apply()
    }
}

private fun JSONObject.getStringList(key: String): List<String> {
    val array = optJSONArray(key) ?: return emptyList()
    return List(array.length()) { array.optString(it) }
}
