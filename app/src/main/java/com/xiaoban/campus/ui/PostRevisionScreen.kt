package com.xiaoban.campus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.xiaoban.campus.data.*
import kotlinx.coroutines.launch

@Composable
fun PostRevisionScreen(api: CampusApiClient?,initial: Post,onBack: ()->Unit,onChanged: ()->Unit,preview: Boolean=false) {
    val context=LocalContext.current;val scope=rememberCoroutineScope();val feedback=remember{SnackbarHostState()}
    var post by remember{mutableStateOf(initial)}
    var title by rememberSaveable{mutableStateOf(initial.title)}
    var content by rememberSaveable{mutableStateOf(initial.body)}
    var category by rememberSaveable{mutableStateOf(initial.category)}
    var topics by rememberSaveable{mutableStateOf(initial.topics.joinToString("，"))}
    var images by remember{mutableStateOf(initial.imageUrls)}
    var history by remember{mutableStateOf(emptyList<PostRevision>())}
    var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf("")};var message by remember{mutableStateOf("")}
    LaunchedEffect(message,error){val text=error.ifBlank{message};if(text.isNotBlank())feedback.showSnackbar(text,duration=SnackbarDuration.Long)}
    fun run(action:suspend ()->String){if(busy)return;busy=true;error="";message="";scope.launch{try{message=action();if(api!=null){post=api.postDetail(initial.id);history=api.postRevisions(initial.id)}}catch(e:Exception){error=e.message ?: "请求失败，请刷新后重试"}finally{busy=false}}}
    LaunchedEffect(initial.id){if(api!=null)run{""}}
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null&&api!=null)run{val bytes=prepareImageUpload(context,uri);images=images+api.uploadImage(bytes,"post-revision.jpg","image/jpeg");"图片已上传，提交修订后才会送审。"}}
    Box(Modifier.fillMaxSize()) {
    AccountPage("帖子修订与审核",{if(!busy)onBack()}) {
        Text("帖子 #${initial.id} · 当前版本 ${post.version}",style=MaterialTheme.typography.titleMedium)
        Text("待审修订不会替换旧公开内容；通过后切换，驳回保留原版。已有下架限制不会因修订审核而解除。",style=MaterialTheme.typography.bodySmall,color=Muted)
        if(post.postStatus=="DELETED")Text("作者已删除此帖子，仅可查看历史修订。",color=MaterialTheme.colorScheme.error)
        else if(post.moderationStatus in listOf("APPROVED","REJECTED")) {
            AssistanceField(title,{title=it.take(80)},"帖子标题（最多80字）",busy)
            AssistanceField(content,{content=it.take(3000)},"帖子正文（最多3000字）",busy,multiline=true)
            AssistanceField(category,{category=it.take(40)},"分类",busy)
            AssistanceField(topics,{topics=it.take(150)},"话题（逗号分隔，最多5个）",busy)
            Text("图片 ${images.size}/3，提交后按新修订一起审核。",style=MaterialTheme.typography.bodySmall)
            images.forEachIndexed{i,url->Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){MediaImage(url,Modifier.size(90.dp),"修订图片 ${i+1}");TextButton({images=images.filterIndexed{index,_->index!=i}},enabled=!busy){Text("移除此图")}}}
            OutlinedButton({picker.launch("image/*")},enabled=!busy&&images.size<3){Text("添加图片")}
            Button({
                val tags=topics.split(',', '，').map{it.trim()}.filter{it.isNotBlank()}
                if(title.isBlank()||content.isBlank()||category.isBlank()||tags.size>5||tags.any{it.length>30})error="请填写标题、正文和分类，话题最多5个、每个30字。"
                else run{(api ?: throw IllegalStateException("当前仅为界面预览")).revisePost(post,title.trim(),content.trim(),category.trim(),tags,images);onChanged();"修订已提交，等待管理员审核。"}
            },Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy){Text("提交修订审核")}
        } else Text("原帖仍在待审，本次暂不能提交修订。",color=Muted)
        OutlinedButton({run{"已刷新"}},Modifier.fillMaxWidth(),enabled=!busy&&api!=null){Text("刷新审核结果")}
        Text("我的修订记录",style=MaterialTheme.typography.titleMedium)
        if(history.isEmpty())Text("暂无修订记录",color=Muted)
        history.forEach{v->WhiteCard{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("修订 #${v.id} · ${when(v.status){"PENDING"->"待审核";"APPROVED"->"已通过";"REJECTED"->"已驳回";"SUPERSEDED"->"已被新修订替换";"CANCELLED"->"已取消";else->v.status}}")
            Text(v.title);if(v.reason.isNotBlank())Text("处理说明：${v.reason}",style=MaterialTheme.typography.bodySmall)
            if(post.postStatus!="DELETED")TextButton({title=v.title;content=v.content;category=v.category;topics=v.topics.joinToString("，");images=v.images},enabled=!busy){Text("载入此修订继续编辑")}
        }}}
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank())Text(message,color=TealDark)
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
    }
    SnackbarHost(feedback,Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(16.dp))
    }
}
