package com.xiaoban.campus.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.xiaoban.campus.BuildConfig
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class AppRelease(val code: Int, val name: String, val minimum: Int, val notes: String, val bytes: Long, val hash: String, val path: String) {
    val required get() = BuildConfig.VERSION_CODE < minimum
    companion object {
        fun parse(j: JSONObject): AppRelease {
            val r=AppRelease(j.getInt("versionCode"),j.getString("versionName"),j.getInt("minSupportedCode"),j.getString("notes"),j.getLong("bytes"),j.getString("sha256"),j.getString("path"))
            require(r.code>0 && r.minimum in 0..r.code && r.bytes in 1..268435456 && r.hash.matches(Regex("[a-f0-9]{64}")) && r.path.matches(Regex("/app/v1/updates/apk/[a-f0-9-]{36}"))) {"版本信息无效，请联系管理员"}
            return r
        }
    }
}

/** Process-scoped state keeps downloads and dialogs stable through rotation. No account token is sent. */
object AppUpdates {
    private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    var release by mutableStateOf<AppRelease?>(null); private set
    var visible by mutableStateOf(false)
    var busy by mutableStateOf(false); private set
    var status by mutableStateOf(""); private set
    var progress by mutableFloatStateOf(0f); private set
    var ready by mutableStateOf<File?>(null); private set
    private var source=""
    private var checkedSource=""
    private var checkedAt=0L
    private var job: Job?=null
    private fun connection(url:String)=(URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout=10000;readTimeout=20000;instanceFollowRedirects=false;useCaches=false
    }
    fun check(base:String, manual:Boolean=false) {
        val now=android.os.SystemClock.elapsedRealtime()
        if(busy || (!manual && checkedSource==base && now-checkedAt<600000))return
        checkedSource=base;checkedAt=now;busy=true;status="正在检查新版本…"
        if(manual)visible=true
        job=scope.launch {
            try {
                val found=withContext(Dispatchers.IO) {
                    val c=connection(base.trimEnd('/')+"/app/v1/updates/latest")
                    try {require(c.responseCode==200){"无法检查更新，请确认后台连接后重试"}
                        val text=c.inputStream.use{input-> val out=java.io.ByteArrayOutputStream();val buffer=ByteArray(4096);while(true){val n=input.read(buffer);if(n<0)break;require(out.size()+n<=65536);out.write(buffer,0,n)};out.toString("UTF-8")}
                        val j=JSONObject(text);require(j.optInt("code",-1)==0){"版本服务暂不可用"}
                        val data=j.getJSONObject("data");if(data.optBoolean("available"))AppRelease.parse(data) else null
                    } finally{c.disconnect()}
                }
                source=base.trimEnd('/');release=found?.takeIf{it.code>BuildConfig.VERSION_CODE};ready=null
                status=if(found==null)"暂无发布的更新，当前版本 ${BuildConfig.VERSION_NAME}" else if(release==null)"当前已是最新版本（${BuildConfig.VERSION_NAME}）" else "发现新版本"
                if(release!=null)visible=true
            } catch(e:Exception) {if(e is CancellationException)throw e;status=e.message?:"检查更新失败，请重试"}
            finally{busy=false}
        }
    }
    fun download(context:Context) {
        val r=release?:return;if(busy)return
        val app=context.applicationContext
        busy=true;status="正在下载安装包…";progress=0f
        job=scope.launch {
            try {
                val file=withContext(Dispatchers.IO) {
                    val folder=File(app.cacheDir,"updates").apply{mkdirs()}
                    val target=File(folder,"${r.code}-${r.hash}.apk")
                    fun verified(file:File):Boolean=file.isFile && file.length()==r.bytes && file.inputStream().use{input->val digest=MessageDigest.getInstance("SHA-256");val b=ByteArray(65536);while(true){val n=input.read(b);if(n<0)break;digest.update(b,0,n)};digest.digest().joinToString(""){"%02x".format(it)}}==r.hash
                    if(!verified(target)) {
                        target.delete();val temp=File(folder,"download.part");val c=connection(source+r.path)
                        try {
                            require(c.responseCode==200){"下载失败，请重试"}
                            require(c.contentLengthLong<0 || c.contentLengthLong==r.bytes){"安装包大小不匹配"}
                            var count=0L;var lastPercent=-1
                            c.inputStream.use{input->temp.outputStream().use{out->val b=ByteArray(65536);while(true){currentCoroutineContext().ensureActive();val n=input.read(b);if(n<0)break;count+=n;require(count<=r.bytes){"安装包超过预期大小"};out.write(b,0,n);val percent=(count*100/r.bytes).toInt();if(percent!=lastPercent){lastPercent=percent;withContext(Dispatchers.Main){progress=percent/100f}}}}}
                            require(verified(temp)){"安装包校验失败，请重新下载"}
                            require(temp.renameTo(target)){"保存安装包失败，请检查空间"}
                        } finally {c.disconnect();temp.delete()}
                    }
                    validateArchive(app,target,r.code)
                    folder.listFiles()?.filter{it!=target}?.forEach{it.delete()}
                    target
                }
                ready=file;progress=1f;status="下载完成，请点击安装更新"
            } catch(e:Exception) {if(e is CancellationException){status="下载已取消，可重新下载"}else {if(BuildConfig.DEBUG)android.util.Log.e("CampusUpdate","Update download failed",e);status=if(e is java.io.IOException)"下载中断，请检查网络或剩余空间后重试" else e.message?:"下载失败，请重试"}}
            finally {busy=false}
        }
    }
    fun cancel(){job?.cancel()}
    @Suppress("DEPRECATION")
    private fun validateArchive(context:Context,file:File,code:Int) {
        val flags=if(Build.VERSION.SDK_INT>=28)PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val archive=context.packageManager.getPackageArchiveInfo(file.path,flags)?:error("无法识别安装包")
        val installed=context.packageManager.getPackageInfo(context.packageName,flags)
        require(archive.packageName==context.packageName && (if(Build.VERSION.SDK_INT>=28)archive.longVersionCode else archive.versionCode.toLong())==code.toLong()){ "安装包与发布版本不匹配" }
        fun signatures(p:android.content.pm.PackageInfo)=if(Build.VERSION.SDK_INT>=28)p.signingInfo?.apkContentsSigners?.toList().orEmpty() else p.signatures?.toList().orEmpty()
        require(signatures(archive).isNotEmpty() && signatures(archive).toSet()==signatures(installed).toSet()){ "安装包签名不一致，请联系管理员" }
    }
    fun install(context:Context) {
        try {
            val file=ready?:return;val r=release?:return
            validateArchive(context,file,r.code)
            if(!context.packageManager.canRequestPackageInstalls()) {
                status="请允许校伴安装应用，返回后点击安装更新";return
            }
            val uri=FileProvider.getUriForFile(context,context.packageName+".updates",file)
            context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
            status="请在系统界面确认安装；取消后可再次点击安装更新"
        } catch(e:Exception){status=e.message?:"无法打开安装程序，请重试"}
    }
}

@Composable
fun AppUpdateDialog(base:String) {
    if(!AppUpdates.visible)return
    val context=androidx.compose.ui.platform.LocalContext.current
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){if(context.packageManager.canRequestPackageInstalls())AppUpdates.install(context)}
    val r=AppUpdates.release
    AlertDialog(onDismissRequest={if(r?.required!=true && !AppUpdates.busy)AppUpdates.visible=false},
        properties=androidx.compose.ui.window.DialogProperties(dismissOnBackPress=r?.required!=true && !AppUpdates.busy,dismissOnClickOutside=false),
        title={Text(if(r==null)"检查更新" else "发现新版本 ${r.name}")},
        text={Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("当前版本 ${BuildConfig.VERSION_NAME}")
            if(r!=null){Text(r.notes);Text("安装包 %.1f MB".format(r.bytes/1048576.0));if(r.required)Text("当前版本需要更新后继续使用")}
            Text(AppUpdates.status)
            if(AppUpdates.busy){LinearProgressIndicator(progress={AppUpdates.progress},modifier=Modifier.fillMaxWidth());if(r!=null)Text("${(AppUpdates.progress*100).toInt()}%")}
        }},
        confirmButton={TextButton(enabled=!AppUpdates.busy,onClick={
            when {r==null->AppUpdates.check(base,true);AppUpdates.ready==null->AppUpdates.download(context)
                !context.packageManager.canRequestPackageInstalls()->runCatching{permission.launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:${context.packageName}")))}.onFailure{AppUpdates.install(context)}
                else->AppUpdates.install(context)}
        }){Text(if(r==null)"重新检查" else if(AppUpdates.ready!=null)"安装更新" else "下载更新")}},
        dismissButton={TextButton(onClick={if(AppUpdates.busy)AppUpdates.cancel() else if(r?.required!=true)AppUpdates.visible=false},enabled=AppUpdates.busy||r?.required!=true){Text(if(AppUpdates.busy)"取消下载" else "稍后再说")}})
}
