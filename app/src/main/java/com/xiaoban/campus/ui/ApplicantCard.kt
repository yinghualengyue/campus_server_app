package com.xiaoban.campus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ApplicantCard(application: CampusApplication, primaryLabel: String, onPrimary: () -> Unit,
    canChoose: Boolean = true, onReject: (() -> Unit)? = null) {
    WhiteCard {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoundAvatar(application.applicant.take(1))
                Text(application.applicant, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            }
            Text(application.message.ifBlank { "希望参与这次校园协作" }, fontSize = 12.sp, lineHeight = 18.sp, color = Muted)
            if (application.status == "PENDING" && canChoose) {
                if (onReject != null) ActionPair("拒绝", onReject, primaryLabel, onPrimary)
                else PrimaryAction(primaryLabel, onPrimary, Modifier.fillMaxWidth())
            } else Pill(when (application.status) {
                "APPROVED" -> "已通过"; "WITHDRAWN" -> "已撤回"; "REJECTED" -> "未通过"; "PENDING" -> "待处理"; else -> "已取消"
            })
        }
    }
}
