package com.xiaoban.campus.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.data.CampusApiClient
import kotlinx.coroutines.launch

@Composable
fun AccountRecoveryScreen(onBack: () -> Unit, initialMobile: String = "", api: CampusApiClient? = null,
    server: String = "", school: Long = 1, initialTab: Int = 0) {
    var step by remember { mutableIntStateOf(initialTab.coerceIn(0,2)) }
    var mobile by rememberSaveable { mutableStateOf(initialMobile) }
    var challenge by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var credential by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var cooldown by remember { mutableIntStateOf(0) }
    var mockMode by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var complete by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var showQuery by remember { mutableStateOf(false) }
    var queryKey by rememberSaveable { mutableStateOf("") }
    val scope=rememberCoroutineScope()
    LaunchedEffect(cooldown){if(cooldown>0){kotlinx.coroutines.delay(1000);cooldown--}}
    BackHandler {if(!busy){if(showQuery)showQuery=false else onBack()}}
    fun perform(block: suspend () -> String){
        if(busy)return
        busy=true;error="";message=""
        scope.launch{try{message=block()}catch(e:Exception){error=e.message ?: "请求失败，请稍后重试"}finally{busy=false}}
    }
    fun send(){
        if(school<=0||mobile.length!=11){error="请检查学校和11位手机号";return}
        perform{
            val result=(api ?: throw IllegalStateException("当前仅为界面预览")).sendRecoveryCode(server,school,mobile)
            challenge=result.challenge;cooldown=result.resendAfterSeconds;mockMode=result.mockMode;code="";credential="";step=1
            result.message
        }
    }
    AccountPage(if(showQuery)"申请进度查询" else "找回账号",{if(!busy){if(showQuery)showQuery=false else onBack()}}) {
        if(showQuery){
            Text("用于查询已有注销或历史人工找回申请，不是短信验证码。",style=MaterialTheme.typography.bodySmall,color=Muted)
            AssistanceField(queryKey,{queryKey=it.trim().take(100)},"申请查询码",busy)
            Button({if(queryKey.length<20)error="请输入完整查询码" else perform{accountStatusText((api ?: throw IllegalStateException("当前仅为界面预览")).trackRecovery(server,queryKey))}},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy){Text("查询处理进度")}
        } else {
            Row(Modifier.fillMaxWidth().heightIn(min=145.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                Column(Modifier.weight(1f).padding(vertical=16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Text("找回账号\n重新连接校园",fontSize=20.sp,fontWeight=FontWeight.Bold)
                    Text("验证手机号后，\n设置新的登录密码",fontSize=12.sp,color=Muted)
                }
                ReferenceArtwork(ReferenceArt.RecoveryScene,Modifier.width(110.dp).height(140.dp))
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf("填写手机号","验证手机号","设置新密码").forEachIndexed{i,title->
                    Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)){
                        Text("${i+1}",color=if(step==i)TealDark else Muted,fontWeight=FontWeight.Bold)
                        Text(title,fontSize=12.sp,color=if(step==i)TealDark else Muted,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
            if(mockMode)Text("本地测试模式：暂未发送真实短信，任意非空验证码均可验证通过。",Modifier.fillMaxWidth(),color=TealDark,style=MaterialTheme.typography.bodySmall)
            if(complete){
                Text("密码已重置",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
                Text("旧登录已失效，请使用新密码登录。停用账号仍需申诉恢复。",style=MaterialTheme.typography.bodySmall,color=Muted)
                Button(onBack,Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("返回登录")}
            }else when(step){
                0->{
                    Text("请输入注册账号时使用的手机号",style=MaterialTheme.typography.bodySmall,color=Muted)
                    AssistanceField(mobile,{mobile=it.filter(Char::isDigit).take(11)},"账号手机号",busy,phone=true)
                    Button({send()},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy){Text("获取验证码")}
                }
                1->{
                    Text("验证手机号：${mobile.take(3)}****${mobile.takeLast(4)}",style=MaterialTheme.typography.bodyMedium)
                    AssistanceField(code,{code=it.take(100)},"短信验证码",busy)
                    Button({if(code.isBlank())error="请输入验证码" else perform{
                        credential=(api ?: throw IllegalStateException("当前仅为界面预览")).verifyRecoveryCode(server,school,mobile,challenge,code)
                        code="";challenge="";step=2;"手机号验证通过，请设置新密码。"
                    }},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy){Text("验证并继续")}
                    OutlinedButton({send()},Modifier.fillMaxWidth(),enabled=!busy&&cooldown==0){Text(if(cooldown>0)"${cooldown}秒后重新获取" else "重新获取验证码")}
                    TextButton({step=0;challenge="";credential="";code="";message="";error=""},enabled=!busy){Text("修改手机号")}
                }
                else->{
                    Text("请设置8–32位新密码",style=MaterialTheme.typography.bodySmall,color=Muted)
                    AssistanceField(password,{password=it.take(32)},"新密码（8–32位）",busy,secret=true)
                    AssistanceField(again,{again=it.take(32)},"再次输入新密码",busy,secret=true)
                    Button({if(password.length !in 8..32||password!=again)error="请检查密码长度及两次输入是否一致" else perform{
                        (api ?: throw IllegalStateException("当前仅为界面预览")).resetPhonePassword(server,school,mobile,credential,password)
                        credential="";password="";again="";complete=true;"密码已重置成功。"
                    }},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!busy){Text("确认重置密码")}
                    TextButton({step=0;credential="";challenge="";code="";password="";again="";message="";error=""},enabled=!busy){Text("重新验证手机号")}
                }
            }
            if(!complete)TextButton({showQuery=true;error="";message=""},Modifier.fillMaxWidth(),enabled=!busy){Text("查询已有申请进度")}
        }
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank())Text(message,color=TealDark)
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
    }
}

@Composable
internal fun AccountPage(title: String,onBack: ()->Unit,content: @Composable ColumnScope.()->Unit) {
    Box(Modifier.fillMaxSize().background(Canvas).safeDrawingPadding().imePadding(),contentAlignment=Alignment.TopCenter) {
        Column(Modifier.widthIn(max=560.dp).fillMaxWidth()) {
            ScreenBar(title,onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=18.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(14.dp),content=content)
        }
    }
}

@Composable
internal fun AssistanceField(value: String,onChange: (String)->Unit,label: String,busy: Boolean=false,multiline: Boolean=false,secret: Boolean=false,phone: Boolean=false) {
    OutlinedTextField(value,onChange,Modifier.fillMaxWidth(),enabled=!busy,label={Text(label)},singleLine=!multiline,minLines=if(multiline)3 else 1,
        visualTransformation=if(secret)PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions=KeyboardOptions(keyboardType=if(secret)KeyboardType.Password else if(phone)KeyboardType.Phone else KeyboardType.Text))
}
internal fun accountStatusText(status: String): String = when(status){
    "PENDING"->"等待人工核验";"RESET_READY"->"已核验，请通过校园核验渠道领取重置凭证";"APPROVED"->"已批准，等待撤回期结束后再次检查并执行";
    "REJECTED"->"未通过核验，请联系校园管理员了解原因";"WITHDRAWN"->"已撤回申请";"DONE"->"处理已完成";else->"状态：$status"
}
