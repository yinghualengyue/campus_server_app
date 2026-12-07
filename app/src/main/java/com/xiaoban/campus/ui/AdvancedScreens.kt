@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaoban.campus.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.data.*

@Composable
fun IdentityScreen(padding: PaddingValues, state: IdentityState?, onBack: () -> Unit, onSubmit: (String, String, Uri?) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") };var number by rememberSaveable {mutableStateOf("")};var proof by rememberSaveable {mutableStateOf<Uri?>(null)}
    var error by rememberSaveable {mutableStateOf("")}
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){proof=it}
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("校园身份认证",onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            ReferenceArtwork(ReferenceArt.IdentityScene,Modifier.fillMaxWidth().aspectRatio(363f/150f),crop=true)
            Column(Modifier.padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Text("认证后，开始发布与协作",Modifier.fillMaxWidth(),fontSize=20.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                Text("完成校园身份认证，享受完整的校园服务",Modifier.fillMaxWidth(),style=MaterialTheme.typography.bodySmall,textAlign=TextAlign.Center)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    listOf("填写资料","提交证明","人工审核").forEachIndexed {i,t->
                        Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(26.dp).background(if(i==0)Teal else Color(0xFF9CB0BC),CircleShape),contentAlignment=Alignment.Center){Text("${i+1}",color=Color.White,fontSize=14.sp)}
                            Text(t,fontSize=12.sp)
                        }
                        if(i<2)HorizontalDivider(Modifier.width(28.dp),color=Line)
                    }
                }
                if(state!=null) Pill(when(state.status){"APPROVED"->"已通过校园认证";"PENDING"->"资料审核中";"REJECTED"->"未通过：${state.reason.orEmpty()}";"REVOKED"->"校园认证已撤销";else->"尚未认证"})
                if(state?.status=="REVOKED")Text("撤销原因：${state.reason.orEmpty()}\n原有业务和积分保留。重新提交认证并通过后，可恢复新的发布与参与资格。",style=MaterialTheme.typography.bodySmall,color=Muted)
                Text("所在学校",style=MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().background(TealPale,RoundedCornerShape(9.dp)).padding(14.dp),verticalAlignment=Alignment.CenterVertically) {Icon(ReferenceIcons.School,null,tint=TealDark);Spacer(Modifier.width(12.dp));Text(if(LocalReferencePreview.current)"示例大学" else "校园账号",fontSize=14.sp)}
                AppTextField(name,{name=it.take(40)},"真实姓名","请与学生证信息一致")
                AppTextField(number,{number=it.take(40)},"学号","请输入学号")
                Column(verticalArrangement=Arrangement.spacedBy(4.dp)){Text("学生证或校园卡",fontSize=14.sp,fontWeight=FontWeight.SemiBold);Text("请上传清晰完整的证件照片",style=MaterialTheme.typography.bodySmall)}
                Box(Modifier.fillMaxWidth().heightIn(min=86.dp).border(1.dp,Line,RoundedCornerShape(10.dp)).clickable{picker.launch("image/*")},contentAlignment=Alignment.Center) {
                    Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {Icon(ReferenceIcons.Camera,null,tint=TealDark,modifier=Modifier.size(28.dp));Column {Text(if(proof==null)"点击上传照片" else "已选择认证图片",fontSize=14.sp);Text("支持 JPG、PNG 格式",style=MaterialTheme.typography.bodySmall)}}
                }
                Text("证件用于人工审核，请勿发布到公开内容。",style=MaterialTheme.typography.bodySmall)
                if(error.isNotEmpty())Text(error,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
                PrimaryAction("提交认证",{if(name.isBlank()||number.isBlank()||proof==null)error="请填写姓名、学号并选择证件图片" else onSubmit(name,number,proof)},Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun PointsScreen(padding: PaddingValues, account: PointAccount, ledger: List<PointLedger>, onBack: () -> Unit) {
    var tab by rememberSaveable {mutableIntStateOf(0)}
    val visible=ledger.filter {when(tab){1->it.delta>0;2->it.type.contains("FREEZE",true);else->true}}
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("校园积分",onBack)
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            item {
                Box(Modifier.fillMaxWidth().background(Teal,RoundedCornerShape(12.dp)).padding(24.dp)) {
                    Icon(ReferenceIcons.Coin,null,tint=Color.White.copy(alpha=.55f),modifier=Modifier.align(Alignment.CenterEnd).size(46.dp))
                    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text("可用积分",color=Color.White,fontSize=16.sp)
                        Text(account.available.toString(),fontSize=48.sp,fontWeight=FontWeight.Bold,color=Color.White)
                        HorizontalDivider(color=Color.White.copy(alpha=.3f))
                        Text("冻结  ${account.frozen}      |      总计  ${account.available.toLong()+account.frozen}",color=Color.White,fontSize=14.sp)
                        Text("积分用于校园互助，不可兑换现金。",style=MaterialTheme.typography.bodySmall,color=Color.White)
                    }
                }
            }
            item { Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(10.dp))) { listOf("全部","收入","冻结").forEachIndexed {i,t->LineTab(t,tab==i,Modifier.weight(1f)){tab=i}} } }
            if(visible.isEmpty())item {EmptyState("暂无积分变动","完成校园互助后可在这里查看结算记录。",ReferenceIcons.Coin)}
            item { WhiteCard { Column { visible.forEach {entry->
                Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(44.dp).background(TealPale,CircleShape),contentAlignment=Alignment.Center){Icon(when {entry.type.contains("FREEZE",true)->ReferenceIcons.Lock;entry.type=="REGISTER"->ReferenceIcons.Gift;else->ReferenceIcons.Check},null,tint=TealDark,modifier=Modifier.size(25.dp))}
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)){Text(entry.remark.ifBlank{entry.type},fontSize=15.sp,fontWeight=FontWeight.SemiBold);Text("变动后可用 ${entry.balance}",style=MaterialTheme.typography.bodySmall);Text(entry.time,style=MaterialTheme.typography.bodySmall)}
                    Text((if(entry.delta>0)"+" else "")+entry.delta,fontSize=18.sp,fontWeight=FontWeight.Bold,color=if(entry.delta>0)Teal else Ink)
                }
                if(entry!=visible.last())HorizontalDivider(Modifier.padding(start=70.dp,end=14.dp),color=Line)
            } } } }
        }
    }
}

@Composable
fun SafetyScreen(padding:PaddingValues,onBack:()->Unit,onReport:(String,Long,String,String)->Unit,onAppeal:(Long?,String)->Unit){var mode by rememberSaveable{mutableIntStateOf(0)};var type by rememberSaveable{mutableStateOf("POST")};var id by rememberSaveable{mutableStateOf("")};var reason by rememberSaveable{mutableStateOf("")};var detail by rememberSaveable{mutableStateOf("")};Column(Modifier.fillMaxSize().padding(padding).background(Canvas)){ScreenBar("安全与申诉",onBack);Column(Modifier.weight(1f).padding(20.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)){Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(50.dp)).padding(4.dp)){listOf("内容举报","处理申诉").forEachIndexed{i,t->Box(Modifier.weight(1f).background(if(mode==i)TealPale else Color.Transparent,RoundedCornerShape(50.dp)).clickable{mode=i}.padding(10.dp),contentAlignment=Alignment.Center){Text(t,color=if(mode==i)TealDark else Muted)}}};if(mode==0){LabeledField("对象类型（POST / ACTIVITY / HELP / COMMENT / MESSAGE / USER）",type){type=it.uppercase()};LabeledField("对象 ID",id){id=it.filter(Char::isDigit)};LabeledField("举报原因",reason){reason=it};LabeledField("详细说明",detail,true){detail=it};PrimaryAction("提交举报",{id.toLongOrNull()?.let{onReport(type,it,reason,detail)}},Modifier.fillMaxWidth())}else{LabeledField("关联举报 ID（可选）",id){id=it.filter(Char::isDigit)};LabeledField("申诉说明",detail,true){detail=it};PrimaryAction("提交申诉",{if(detail.isNotBlank())onAppeal(id.toLongOrNull(),detail)},Modifier.fillMaxWidth())}}}}

@Composable
fun ConversationListScreen(padding:PaddingValues,conversations:List<Conversation>,onBack:()->Unit,onOpen:(Long)->Unit){Column(Modifier.fillMaxSize().padding(padding).background(Canvas)){ScreenBar("业务会话",onBack);LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){if(conversations.isEmpty())item{Text("通过搭子或互助申请后，可以与对方实时沟通。",color=Muted)};items(conversations){c->Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(16.dp)).clickable{onOpen(c.id)}.padding(14.dp),verticalAlignment=Alignment.CenterVertically){RoundAvatar("聊",modifier=Modifier.size(44.dp));Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(c.title,fontWeight=FontWeight.SemiBold);Text(c.lastMessage.ifBlank{"暂无消息"},fontSize=12.sp,color=Muted)};if(c.unread>0)Pill(c.unread.toString())}}}}}

@Composable
fun ChatScreen(padding: PaddingValues, currentUserId: Long, title: String, messages: List<ChatMessage>, onBack: ()->Unit,
    readOnly: Boolean, onImage: (Uri,(Boolean)->Unit)->Unit, onSend: (String,(Boolean)->Unit)->Unit,
    onReportMessage: ((Long)->Unit)? = null, onReportUser: ((Long)->Unit)? = null, businessTitle: String = "", businessSubtitle: String = "", businessArt: ReferenceArt? = null, onBusiness: (() -> Unit)? = null) {
    var text by rememberSaveable {mutableStateOf("")};var sending by remember {mutableStateOf(false)}
    val listState=androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(messages.size){if(messages.isNotEmpty())listState.animateScrollToItem(messages.lastIndex)}
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null&&!sending){sending=true;onImage(uri){sending=false}}}
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar(title,onBack)
        if(businessTitle.isNotBlank()) Box(Modifier.padding(horizontal=12.dp,vertical=4.dp)){BusinessSummary(businessTitle,businessSubtitle,if(readOnly)"已结束" else "业务会话",businessArt,onBusiness)}
        LazyColumn(Modifier.weight(1f),state=listState,contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
            items(messages,key={it.id}) {m->
                val own=m.senderId==currentUserId
                Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text(m.time,Modifier.fillMaxWidth(),fontSize=11.sp,color=Muted,textAlign=TextAlign.Center)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=if(own)Arrangement.End else Arrangement.Start,verticalAlignment=Alignment.Top) {
                        if(!own){RoundAvatar(m.sender.take(1),modifier=Modifier.size(38.dp));Spacer(Modifier.width(8.dp))}
                        Column(Modifier.weight(1f,fill=false).widthIn(max=260.dp).background(if(own)Color(0xFFD4F3E8) else Color.White,RoundedCornerShape(12.dp)).padding(12.dp)) {
                            if(m.type=="IMAGE")MediaImage(m.content,Modifier.size(200.dp)) else Text(m.content,style=MaterialTheme.typography.bodyMedium)
                        }
                        if(own){Spacer(Modifier.width(8.dp));RoundAvatar("我",modifier=Modifier.size(38.dp))}
                    }
                    if(!own)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Start){if(onReportMessage!=null)TextButton({onReportMessage(m.id)}){Text("举报此消息")};if(onReportUser!=null)TextButton({onReportUser(m.senderId)}){Text("举报该账号")}
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            HorizontalDivider(Modifier.weight(1f),color=Line);Text(if(readOnly)"业务已结束，会话仅供查看" else "仅活动或互助参与者可沟通",fontSize=11.sp,color=Muted);HorizontalDivider(Modifier.weight(1f),color=Line)
        }
        if(!readOnly)Row(Modifier.fillMaxWidth().background(Color.White).padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            IconButton({picker.launch("image/*")},enabled=!sending){Icon(ReferenceIcons.Photo,"发送图片",tint=Ink)}
            BasicTextField(text,{text=it.take(2000)},enabled=!sending,modifier=Modifier.weight(1f).border(1.dp,Line,RoundedCornerShape(24.dp)).padding(12.dp),textStyle=MaterialTheme.typography.bodyMedium.copy(color=Ink),decorationBox={inner->Box {if(text.isBlank())Text("输入消息…",style=MaterialTheme.typography.bodyMedium,color=Muted);inner()}})
            IconButton(onClick={if(text.isNotBlank()&&!sending){sending=true;onSend(text.trim()){success->sending=false;if(success)text=""}}},enabled=!sending,modifier=Modifier.size(44.dp).background(Teal,CircleShape).semantics {contentDescription="发送"}){if(sending)CircularProgressIndicator(Modifier.size(20.dp),color=Color.White,strokeWidth=2.dp) else Icon(ReferenceIcons.Send,"发送",tint=Color.White)}
        }
    }
}

@Composable
fun ReviewScreen(padding: PaddingValues, onBack: () -> Unit, onSubmit: (Int,String)->Unit,
    businessTitle: String = "", completedAt: String = "") {
    var rating by rememberSaveable {mutableIntStateOf(5)};var content by rememberSaveable {mutableStateOf("")}
    val tags=remember {mutableStateListOf("沟通及时","准时完成","乐于助人")}
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("评价本次合作",onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            if(businessTitle.isNotBlank())BusinessSummary(businessTitle,completedAt.ifBlank{"本次合作已完成"},"已完成",null)
            ReferenceArtwork(ReferenceArt.ReviewScene,Modifier.fillMaxWidth().aspectRatio(343f/168f),crop=true)
            Text("这次合作体验怎么样？",fontSize=20.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){(1..5).forEach {value->IconButton({rating=value}){Icon(if(value<=rating)ReferenceIcons.StarFilled else ReferenceIcons.Star,"$value 星",tint=Color(0xFFFFBB43),modifier=Modifier.size(40.dp))}}}
            Text(listOf("","需要改进","不太满意","基本满意","满意","非常满意")[rating],fontSize=15.sp,fontWeight=FontWeight.SemiBold)
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){listOf("沟通及时","准时完成","乐于助人").forEach {tag->SelectChip((if(tag in tags)"✓ " else "")+tag,tag in tags){if(tag in tags)tags.remove(tag) else tags.add(tag)}}}
            Box(Modifier.fillMaxWidth().heightIn(min=108.dp).border(1.dp,Line,RoundedCornerShape(10.dp)).padding(12.dp)) {
                BasicTextField(content,{content=it.take(200)},Modifier.fillMaxWidth().padding(bottom=18.dp),textStyle=MaterialTheme.typography.bodyMedium.copy(color=Ink),minLines=3,decorationBox={inner->Box{if(content.isEmpty())Text("说说本次合作的感受",style=MaterialTheme.typography.bodySmall);inner()}})
                Text("${content.length}/200",Modifier.align(Alignment.BottomEnd),fontSize=11.sp,color=Muted)
            }
            Text("仅实际完成合作的双方可评价",style=MaterialTheme.typography.bodySmall)
        }
        Box(Modifier.fillMaxWidth().background(Color.White).padding(14.dp)){PrimaryAction("提交评价",{onSubmit(rating,(tags.joinToString("、")+if(tags.isNotEmpty()&&content.isNotBlank())"。" else "")+content)},Modifier.fillMaxWidth())}
    }
}

@Composable private fun LabeledField(label:String,value:String,multiline:Boolean=false,onChange:(String)->Unit){Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Text(label,fontSize=12.sp,color=Muted);BasicTextField(value,onChange,singleLine=!multiline,textStyle=MaterialTheme.typography.bodyMedium.copy(color=Ink),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).background(Color.White,RoundedCornerShape(14.dp)).padding(13.dp),decorationBox={inner->if(value.isBlank())Text("请填写",color=Muted);inner()})}}
