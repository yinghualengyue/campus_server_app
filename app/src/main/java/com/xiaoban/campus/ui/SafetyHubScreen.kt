package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xiaoban.campus.data.SafetyCase

@Composable
fun SafetyHubScreen(padding: PaddingValues, onBack: ()->Unit, initialType: String, initialId: String,
    cases: List<SafetyCase>, onReport: (String,Long,String,String)->Unit, onAppeal: (Long?,String)->Unit,onDecisionAppeal:(()->Unit)?=null,onCampusInformation:(()->Unit)?=null,onEvidenceReport:(()->Unit)?=null) {
    var tab by rememberSaveable { mutableIntStateOf(if(initialId.isNotBlank()) 0 else 2) }
    var reason by rememberSaveable { mutableStateOf("虚假或误导内容") }
    var detail by rememberSaveable { mutableStateOf("") }
    var originalReport by rememberSaveable {mutableStateOf("")}
    val reasons=listOf("虚假或误导内容","骚扰或人身攻击","违规代考代写","广告或垃圾信息","泄露个人隐私","其他")
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("安全与帮助",onBack)

        LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            item { Box(Modifier.fillMaxWidth().background(TealPale,RoundedCornerShape(12.dp))) {
                ReferenceArtwork(ReferenceArt.SafetyScene,Modifier.align(Alignment.BottomEnd).width(145.dp).height(100.dp))
                Column(Modifier.fillMaxWidth(.6f).heightIn(min=105.dp).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("让每一次校园连接\n更安心",style=MaterialTheme.typography.titleMedium,color=TealDark);Text("友善互助，共建美好校园",style=MaterialTheme.typography.bodySmall)}
            } }
            item {Row(Modifier.fillMaxWidth()){listOf("举报","申诉","使用帮助").forEachIndexed {i,t->LineTab(t,tab==i,Modifier.weight(1f)){tab=i}}}}
            if(tab==2) {
                if(onCampusInformation!=null)item{OutlinedButton(onCampusInformation,Modifier.fillMaxWidth()){Text("校园公告与帮助规则")}}
                item {WhiteCard {Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text("遇到问题，先在这里看看",style=MaterialTheme.typography.titleMedium);Text("举报：从内容详情进入，自动关联要举报的内容。\n申诉：对审核或处理结果有异议时，说明具体情况。\n业务沟通：通过搭子或互助申请后开启会话。",style=MaterialTheme.typography.bodyMedium);SecondaryAction("查看我的处理记录",{tab=3},Modifier.fillMaxWidth())}}}
            }
            if(tab==0) {
                if(initialId.isBlank())item{Text("请从帖子、搭子或互助详情右上角选择“举报”，系统会自动关联内容。",color=Muted)}
                else {
                    if(onEvidenceReport!=null)item{OutlinedButton(onEvidenceReport,Modifier.fillMaxWidth()){Text("附图举报（私有附件）")}}
                    item { Text("举报当前${when(initialType){"ACTIVITY"->"搭子活动";"HELP"->"互助需求";else->"帖子"}}",style=MaterialTheme.typography.titleLarge) }
                    item { WhiteCard {Column(Modifier.padding(12.dp)){Text("举报原因",style=MaterialTheme.typography.bodyMedium);reasons.forEach {value->Row(Modifier.fillMaxWidth().clickable{reason=value},verticalAlignment=Alignment.CenterVertically){RadioButton(reason==value,{reason=value},Modifier.size(36.dp));Text(value,fontSize=13.sp)}}}} }
                    item { AppTextField(detail,{detail=it.take(200)},"补充说明","描述具体情况，帮助管理员核验") }
                    item { Text("${detail.length}/200",style=MaterialTheme.typography.bodySmall);Text("举报仅用于平台核查，请如实说明。",style=MaterialTheme.typography.bodySmall) }
                    item { PrimaryAction("提交举报",{initialId.toLongOrNull()?.let{onReport(initialType,it,reason,detail)}},Modifier.fillMaxWidth());TextButton({tab=3},Modifier.fillMaxWidth()){Text("查看我的处理记录  ›")} }
                }
            }
            if(tab==1) {
                if(onDecisionAppeal!=null)item{OutlinedButton(onDecisionAppeal,Modifier.fillMaxWidth()){Text("关联原决定与补充证据")}}
                item{AppTextField(originalReport,{originalReport=it.filter(Char::isDigit)},"原举报编号","举报处理结果中可查看")}

                item { Text("对审核或处理结果有异议，可在这里说明情况。管理员会查看你的历史处理记录。",color=Muted) }
                item { AppTextField(detail,{detail=it.take(200)},"申诉说明","请填写具体原因及相关内容标题") }
                item { PrimaryAction("提交申诉",{if(detail.isNotBlank()&&originalReport.toLongOrNull()!=null)onAppeal(originalReport.toLongOrNull(),detail.trim())},Modifier.fillMaxWidth()) }
            }
            if(tab==3) {
                if(cases.isEmpty())item{EmptyState("暂无处理记录", "从内容详情发起举报，或在这里提交申诉。", ReferenceIcons.Shield)}
                items(cases,key={"${it.kind}-${it.id}"}){item->
                    Column(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(16.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Row { Text(item.kind,modifier=Modifier.weight(1f),style=MaterialTheme.typography.titleMedium);Pill(when(item.status){"PENDING"->"待处理";"RESOLVED"->"已处理";"APPROVED"->"申诉通过";"REJECTED"->"未通过";"DISMISSED"->"未发现违规";else->item.status}) }
                        Text(item.reason);if(item.resolution.isNotBlank()&&item.resolution!="null")Text("处理结论：${item.resolution}",color=TealDark)
                        Text(item.time,color=Muted,style=MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
