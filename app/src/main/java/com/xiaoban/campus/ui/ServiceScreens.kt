package com.xiaoban.campus.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material3.TextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R

@Composable
fun ActivityDetailScreen(padding: PaddingValues, activity: PartnerActivity, currentUserId: Long,
    applications: List<CampusApplication>, onBack: () -> Unit, onApply: () -> Unit,
    onApprove: (Long) -> Unit, onContact: () -> Unit, onManage: () -> Unit, onReject: (Long)->Unit,
    onReport: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar("找搭子", onBack, trailing = { androidx.compose.material3.TextButton(onClick=onReport){Text("举报",color=Muted)} })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            if (activity.image == R.drawable.badminton) ReferenceArtwork(ReferenceArt.BadmintonDetail,Modifier.fillMaxWidth().aspectRatio(357f/198f),crop=true)
            else if(activity.image != null) Image(painterResource(activity.image),"活动配图",Modifier.fillMaxWidth().aspectRatio(357f/198f),contentScale=ContentScale.Crop)
            else CampusArtwork(Modifier.fillMaxWidth().height(110.dp))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {Pill(activity.category,Color.White,Teal);Pill(when(activity.status){"DONE"->"已完成";"CANCELLED"->"已取消";"TERMINATED"->"平台已终止";"ARCHIVED"->"结束未确认归档";else->"招募中"})}
                Text(activity.title, fontSize=20.sp,fontWeight=FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundAvatar(activity.author.take(1), modifier = Modifier.size(46.dp)); Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) { Text(activity.author, style = MaterialTheme.typography.titleMedium); Text("${activity.currentMembers}名正式成员", fontSize = 12.sp, color = Muted) }
                }

                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdaptivePair(first = { FactCell(ReferenceIcons.Clock, "活动时间", activity.eventTime, it) }, second = { FactCell(ReferenceIcons.Location, "活动地点", activity.location, it) })
                    AdaptivePair(first = { FactCell(ReferenceIcons.People, "活动人数", "${activity.currentMembers}/${activity.maxMembers}人", it) }, second = { FactCell(ReferenceIcons.Calendar, "报名截止", activity.deadline, it) })
                }
                EditorialHeading("活动介绍")
                Text(activity.description,fontSize=12.sp,lineHeight=18.sp)
                HorizontalDivider(color = Line)
                Row(Modifier.fillMaxWidth().clickable(onClick=onManage),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("已有 ${activity.currentMembers} 位同学加入",fontSize=13.sp,fontWeight=FontWeight.SemiBold);RoundAvatar(activity.author.take(1),modifier=Modifier.size(36.dp))}
                    Text("查看成员与签到 ›",style=MaterialTheme.typography.bodySmall,color=TealDark)
                }
                HorizontalDivider(color = Line)
                EditorialHeading("参与流程")
                StepFlow(listOf("1. 申请", "2. 审核", "3. 参加"))
                if(activity.requirement.isNotBlank())Text("参与要求：${activity.requirement}",style=MaterialTheme.typography.bodySmall)
                if (activity.creatorId == currentUserId) {
                    HorizontalDivider(color = Line); EditorialHeading("报名申请")
                    if (applications.isEmpty()) Text("暂无报名申请", color = Muted)
                    applications.forEach { application -> ApplicantCard(application, "通过申请", { onApprove(application.id) }, onReject = { onReject(application.id) }) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (activity.creatorId == currentUserId) PrimaryAction("活动管理与签到", onManage, Modifier.fillMaxWidth())
            else if(activity.status in listOf("DONE","CANCELLED","TERMINATED","ARCHIVED")) PrimaryAction(if(activity.status=="DONE")"成员与评价" else "活动已结束，历史安排保留",onManage,Modifier.fillMaxWidth())
            else {
                Column(Modifier.weight(1f)) {Text("剩余 ${(activity.maxMembers-activity.currentMembers).coerceAtLeast(0)} 个名额",fontSize=13.sp,color=TealDark);Text("联系发起人",Modifier.clickable(onClick=onContact).padding(vertical=6.dp),fontSize=11.sp,color=Muted)}
                PrimaryAction(if(activity.applied)"撤回申请" else "申请加入",onApply,Modifier.weight(1.4f))
            }
        }
    }
}

@Composable
fun HelpDetailScreen(padding: PaddingValues, task: HelpTask, currentUserId: Long,
    applications: List<CampusApplication>, onBack: () -> Unit, onApply: () -> Unit,
    onApprove: (Long) -> Unit, onProgress: () -> Unit, onCancel: () -> Unit, onReview: () -> Unit, onContact: () -> Unit, onReport: ()->Unit,onFulfilment:(()->Unit)?=null) {
    val progressView = task.status in listOf("已接取","待确认","已完成")
    Column(Modifier.fillMaxSize().padding(padding).background(Canvas)) {
        ScreenBar(if(progressView) "互助进度" else "校园互助", onBack, trailing = { androidx.compose.material3.TextButton(onClick=onReport){Text("举报",color=Muted)} })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(0.dp)) {
          if(onFulfilment!=null&&(currentUserId==task.publisherId||currentUserId==task.assigneeId))OutlinedButton(onFulfilment,Modifier.fillMaxWidth().padding(16.dp)){Text("履约凭证、协商取消与案件")}
          if(progressView) {
            Box(Modifier.padding(16.dp)) {BusinessSummary(task.title,task.description,task.status,null,subtitleMaxLines=2)}
            HelpTimeline(task)
            Column(Modifier.padding(horizontal=16.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                EditorialHeading("对方信息")
                WhiteCard { Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    RoundAvatar(if(task.assigneeId==currentUserId)task.author.take(1) else "助",modifier=Modifier.size(38.dp))
                    Column(Modifier.weight(1f)) {Text(if(task.assigneeId==currentUserId)task.author else "互助帮助者",fontSize=14.sp,fontWeight=FontWeight.SemiBold);Text("双方已建立互助关系",style=MaterialTheme.typography.bodySmall)}
                    TextButton(onContact){Text("业务会话",fontSize=12.sp)}
                } }
                EditorialHeading("完成约定")
                Text(task.returnTime,style=MaterialTheme.typography.bodyMedium)
                Text("期望完成：${task.completeDue.ifBlank{"历史未填写"}}\n独立归还：${task.returnDue.ifBlank{"历史未填写／无归还约定"}}",style=MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().background(TealPale,RoundedCornerShape(10.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Icon(ReferenceIcons.Coin,null,tint=Amber,modifier=Modifier.size(24.dp))
                    Column {Text("奖励说明",fontSize=13.sp,fontWeight=FontWeight.SemiBold);Text(if(task.status=="已完成")"${task.points} 积分已结算" else "冻结 ${task.points} 积分，完成后结算给帮助者",style=MaterialTheme.typography.bodySmall)}
                }
                Text("仅共享交接所需信息；遇到争议可通过举报申请管理员核查。",style=MaterialTheme.typography.bodySmall)
            }
          } else ReferenceArtwork(ReferenceArt.HelpDetail,Modifier.fillMaxWidth().aspectRatio(356f/166f),crop=true)
          if(!progressView) Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Pill(if(task.assigneeId==null)"待选帮助者" else task.status,Amber,AmberPale)
            Text(task.title,fontSize=20.sp,fontWeight=FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundAvatar(task.author.take(1), AmberPale)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(task.author, style = MaterialTheme.typography.titleMedium)
                        Pill(task.status, tint = TealDark, background = TealPale)
                    }
                    Text("通过业务会话协调交接", style = MaterialTheme.typography.bodySmall)
                }
                Pill("+${task.points} 积分",Color(0xFFC75F00),Color(0xFFFFE6A9))
            }
            AdaptivePair(first = { MiniFact(ReferenceIcons.Clock,"接取截止",task.expectedTime,it) },second = { MiniFact(ReferenceIcons.Location,"见面地点",task.location,it) })
                    EditorialHeading("需求说明")
                    Text(task.description,fontSize=12.sp,lineHeight=18.sp)
                    Text("完成约定：${task.returnTime}\n期望完成：${task.completeDue.ifBlank{"历史未填写"}}\n独立归还：${task.returnDue.ifBlank{"历史未填写／无归还约定"}}",style=MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth().background(TealPale, RoundedCornerShape(14.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) { Icon(ReferenceIcons.Shield, contentDescription = null, tint = TealDark); Spacer(Modifier.width(10.dp)); Column { Text("保护你的隐私信息", style = MaterialTheme.typography.bodyMedium); Text("通过申请后，可在业务会话中协调必要信息", fontSize = 12.sp, color = Muted) } }
                    EditorialHeading("互助流程"); StepFlow(listOf("1. 申请", "2. 选人", "3. 完成确认"))
                    HorizontalDivider(color = Line); EditorialHeading("相关规则")
                    Text("• 仅限校园内的真实互助需求，请勿发布商业或违规内容。\n• 请按约定时间归还物品，保持良好沟通与礼貌。\n• 遇到争议可申请管理员介入。", style = MaterialTheme.typography.bodyMedium, color = Muted, lineHeight = 22.sp)
                    if (task.publisherId == currentUserId) {
                        HorizontalDivider(color = Line); EditorialHeading("帮助申请")
                        if (applications.isEmpty()) Text("暂无帮助申请", color = Muted)
                        applications.forEach { application -> ApplicantCard(application, "选择帮助者", { onApprove(application.id) }, canChoose = task.assigneeId == null && task.status == "待接取") }
                    }
          }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                task.status in listOf("已取消","已过期") -> Text("${task.status} · 未结算的冻结积分已退回",color=Muted,modifier=Modifier.padding(10.dp))
                task.status=="已完成" && task.publisherId!=currentUserId && task.assigneeId!=currentUserId -> Text("该互助已完成",color=Muted,modifier=Modifier.padding(10.dp))
                task.status == "已完成" && (task.publisherId == currentUserId || task.assigneeId == currentUserId) -> PrimaryAction("去评价对方", onReview, Modifier.fillMaxWidth())
                task.publisherId == currentUserId && task.status == "待确认" -> PrimaryAction("确认任务已完成", onProgress, Modifier.fillMaxWidth())
                task.publisherId == currentUserId && task.status == "待接取" -> ActionPair("取消互助", onCancel, "联系帮助者", onContact)
                task.publisherId == currentUserId -> PrimaryAction("联系帮助者",onContact,Modifier.fillMaxWidth())
                task.assigneeId == currentUserId && task.status == "已接取" -> PrimaryAction("提交完成", onProgress, Modifier.fillMaxWidth())
                task.assigneeId == currentUserId && task.status == "待确认" -> SecondaryAction("等待确认 · 联系发布者",onContact,Modifier.fillMaxWidth())
                else -> {
                    Column(Modifier.weight(1f)) {Text("由发布者选择帮助者",style=MaterialTheme.typography.bodySmall);Text("咨询发布者",Modifier.clickable(onClick=onContact).padding(vertical=6.dp),fontSize=11.sp,color=TealDark)}
                    PrimaryAction(if(task.applied)"撤回申请" else "申请帮忙",onApply,Modifier.weight(1.4f))
                }
            }
        }
    }
}

@Composable
private fun FactCell(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    Row(modifier.background(Color(0xFFF0F7F4), RoundedCornerShape(9.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(30.dp).background(Color.White.copy(alpha = .7f), CircleShape), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = TealDark, modifier = Modifier.size(20.dp)) }; Spacer(Modifier.width(8.dp)); Column(Modifier.weight(1f)) { Text(label, fontSize = 12.sp, color = Muted); Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) } }
}

@Composable
private fun MiniFact(icon: ImageVector,label:String,value:String,modifier:Modifier){
    Row(modifier.background(Color(0xFFF0F7F4),RoundedCornerShape(9.dp)).padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Icon(icon,null,tint=Teal,modifier=Modifier.size(24.dp));Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(label,fontSize=11.sp,color=Muted);Text(value,fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.SemiBold)}
    }
}

@Composable
private fun HelpTimeline(task: HelpTask) {
    val stage=when(task.status){"已完成"->4;"待确认"->3;else->2}
    Column(Modifier.padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        listOf("申请已通过","双方约定","提交完成","确认结算").forEachIndexed {index,label->
            Row(horizontalArrangement=Arrangement.spacedBy(14.dp)){
                Column(horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(24.dp).background(if(index<stage)Teal else Color(0xFFA7B3BC),CircleShape),contentAlignment=Alignment.Center){Text("${index+1}",color=Color.White,fontSize=14.sp)};if(index<3)Box(Modifier.width(1.dp).height(28.dp).background(Line))}
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(label,fontSize=14.sp,fontWeight=FontWeight.SemiBold);Text(when(index){0->"已建立互助关系";1->"完成约定：${task.returnTime}";2->if(stage>=3)"帮助者已提交完成" else "等待帮助者提交完成";else->if(stage==4)"已确认完成，积分已结算" else "发布者确认后结算积分"},style=MaterialTheme.typography.bodySmall)}
            }
        }
    }
}

@Composable
private fun EditorialHeading(title: String) { Text(title,fontSize=14.sp,fontWeight=FontWeight.SemiBold) }

@Composable
private fun Member(name: String, letter: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        RoundAvatar(letter, modifier = Modifier.size(50.dp))
        Text(name, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DetailHeading(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = TealDark, modifier = Modifier.size(21.dp))
        Text(title,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
    }
}

@Composable
private fun StepFlow(labels: List<String>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { index, label ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(listOf(ReferenceIcons.Clipboard,ReferenceIcons.Person,ReferenceIcons.CheckCircle)[index.coerceAtMost(2)],null,tint=Teal,modifier=Modifier.size(22.dp))
                Text(label, fontSize = 12.sp, color = Ink, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            if (index < labels.lastIndex) Text("→", color = Muted, fontSize = 16.sp)
        }
    }
}
