package com.xiaoban.campus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun CampusArtwork(modifier: Modifier = Modifier) = ReferenceArtwork(ReferenceArt.PublishCampus, modifier, crop = true)

@Composable
fun CampusBanner(title: String, caption: String, modifier: Modifier = Modifier, compact: Boolean = false) {
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(TealPale)) {
        ReferenceArtwork(ReferenceArt.BannerCampus, Modifier.align(Alignment.CenterEnd).fillMaxWidth(.57f).height(if (compact) 72.dp else 80.dp))
        Column(Modifier.fillMaxWidth(.58f).heightIn(min = if (compact) 84.dp else ReferenceGeometry.HeroHeight).padding(start=28.dp,end=4.dp,top=18.dp,bottom=24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontSize=if(compact)16.sp else ReferenceGeometry.HeroTitle, lineHeight=if(compact)22.sp else 30.sp, fontWeight=FontWeight.Bold, color = TealDark)
        }
        Text(caption, Modifier.align(Alignment.BottomStart).padding(horizontal = 12.dp, vertical = 10.dp), fontSize = 9.sp, color = TealDark)
    }
}
