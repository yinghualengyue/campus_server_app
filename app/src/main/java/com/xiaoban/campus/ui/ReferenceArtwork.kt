package com.xiaoban.campus.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.xiaoban.campus.R
import kotlin.math.max
import kotlin.math.roundToInt

/** Original artwork only. Text, controls, cards and navigation are rendered natively.
 * Rectangles refer to the unmodified 1672 x 941 reference boards, in source pixels.
 */
enum class ReferenceArt(val board: Int, val x: Int, val y: Int, val w: Int, val h: Int) {
    HomeCampus(R.drawable.reference_primary_v3, 237, 191, 94, 42),
    BannerCampus(R.drawable.reference_primary_v3, 170, 285, 153, 66),
    PublishCampus(R.drawable.reference_primary_v3, 694, 202, 286, 79),
    PublishPhotos(R.drawable.reference_primary_v3, 875, 295, 86, 95),
    PublishStudents(R.drawable.reference_primary_v3, 895, 448, 83, 87),
    PublishHelp(R.drawable.reference_primary_v3, 883, 562, 85, 72),
    PublishPostIcon(R.drawable.reference_primary_v3, 711, 302, 46, 43),
    PublishPartnerIcon(R.drawable.reference_primary_v3, 711, 432, 46, 43),
    PublishHelpIcon(R.drawable.reference_primary_v3, 711, 565, 46, 43),
    PostIcon(R.drawable.reference_primary_v3, 70, 387, 38, 39),
    PartnerIcon(R.drawable.reference_primary_v3, 164, 387, 39, 39),
    HelpIcon(R.drawable.reference_primary_v3, 259, 387, 40, 39),
    LivingIcon(R.drawable.reference_primary_v3, 377, 298, 54, 40),
    StudyIcon(R.drawable.reference_primary_v3, 447, 298, 55, 40),
    SportIcon(R.drawable.reference_primary_v3, 519, 298, 54, 40),
    HobbyIcon(R.drawable.reference_primary_v3, 590, 298, 53, 40),
    CommentIcon(R.drawable.reference_primary_v3, 1031, 209, 50, 50),
    EventIcon(R.drawable.reference_primary_v3, 1102, 209, 50, 50),
    ProgressIcon(R.drawable.reference_primary_v3, 1174, 209, 50, 50),
    NoticeIcon(R.drawable.reference_primary_v3, 1246, 209, 50, 50),
    LibraryThumb(R.drawable.reference_primary_v3, 54, 631, 84, 68),
    StudyPhoto(R.drawable.reference_primary_v3, 375, 421, 273, 111),
    EveningPhoto(R.drawable.reference_primary_v3, 550, 692, 99, 84),
    ProfilePortrait(R.drawable.reference_primary_v3, 1354, 176, 78, 78),
    AuthorPortrait(R.drawable.reference_primary_v3, 378, 383, 32, 32),
    ChatPortrait1(R.drawable.reference_primary_v3, 1029, 360, 48, 48),
    ChatPortrait2(R.drawable.reference_primary_v3, 1029, 435, 48, 48),
    ChatPortrait3(R.drawable.reference_primary_v3, 1029, 525, 48, 48),
    ChatPortrait4(R.drawable.reference_primary_v3, 1029, 613, 48, 48),
    LoginHero(R.drawable.reference_account_v3, 66, 135, 361, 309),
    RegisterHero(R.drawable.reference_account_v3, 459, 166, 363, 176),
    LoginSky(R.drawable.reference_account_v3, 66, 136, 361, 127),
    LoginScene(R.drawable.reference_account_v3, 66, 263, 361, 181),
    LoginCanopy(R.drawable.reference_account_v3, 66, 174, 97, 89),
    LoginTower(R.drawable.reference_account_v3, 368, 180, 59, 83),
    RegisterScene(R.drawable.reference_account_v3, 459, 267, 363, 75),
    IdentityScene(R.drawable.reference_account_v3, 852, 166, 363, 150),
    RecoveryScene(R.drawable.reference_account_v3, 1453, 165, 155, 160),
    LibraryDetail(R.drawable.reference_details_v3, 475, 267, 336, 230),
    SearchLibrary(R.drawable.reference_details_v3, 93, 284, 115, 119),
    SearchBadminton(R.drawable.reference_details_v3, 93, 466, 115, 115),
    SearchBooks(R.drawable.reference_details_v3, 93, 645, 115, 114),
    PublishPlane(R.drawable.reference_primary_v3, 934, 148, 31, 29),
    BadmintonDetail(R.drawable.reference_details_v3, 850, 164, 357, 180),
    HelpDetail(R.drawable.reference_details_v3, 1238, 164, 356, 166),
    PartnerForm(R.drawable.reference_publish_v3, 608, 195, 105, 74),
    HelpForm(R.drawable.reference_publish_v3, 925, 195, 148, 77),
    ReviewScene(R.drawable.reference_collaboration_v3, 1237, 294, 343, 168),
    CooperationIcon(R.drawable.reference_collaboration_v3, 1258, 214, 48, 56),
    SettingsAvatar(R.drawable.reference_support_v3, 1009, 169, 61, 61),
    SafetyScene(R.drawable.reference_support_v3, 1458, 174, 137, 86)
}

val LocalReferencePreview = staticCompositionLocalOf { false }
private val referenceBitmaps = object : android.util.LruCache<Int, ImageBitmap>(24 * 1024 * 1024) {
    override fun sizeOf(key: Int, value: ImageBitmap) = value.width * value.height * 4
}

@Composable
fun ReferenceArtwork(art: ReferenceArt, modifier: Modifier = Modifier, crop: Boolean = false) {
    val resources = LocalContext.current.resources
    val bitmap = remember(art.board) { referenceBitmaps.get(art.board) ?: ImageBitmap.imageResource(resources, art.board).also { referenceBitmaps.put(art.board, it) } }
    Canvas(modifier) {
        val factor = if (crop) max(size.width / art.w, size.height / art.h) else minOf(size.width / art.w, size.height / art.h)
        val width = (art.w * factor).roundToInt().coerceAtLeast(1)
        val height = (art.h * factor).roundToInt().coerceAtLeast(1)
        clipRect {
            translate((size.width - width) / 2f, (size.height - height) / 2f) {
                // Exclude prototype state/control pixels. Their live equivalents are native.
                val exclusions = when (art) {
                    ReferenceArt.CommentIcon -> listOf(floatArrayOf(36f, 0f, 50f, 16f))
                    ReferenceArt.PublishPhotos -> listOf(floatArrayOf(58f, 65f, 86f, 95f))
                    ReferenceArt.PublishStudents -> listOf(floatArrayOf(49f, 0f, 76f, 17f))
                    ReferenceArt.SettingsAvatar -> listOf(floatArrayOf(37f, 39f, 61f, 61f))
                    ReferenceArt.LoginSky -> listOf(floatArrayOf(131f, 14f, 231f, 48f), floatArrayOf(102f, 62f, 260f, 93f), floatArrayOf(96f, 99f, 264f, 124f))
                    else -> emptyList()
                }
                val drawArtwork: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit = {
                    drawImage(bitmap, IntOffset(art.x, art.y), IntSize(art.w, art.h), IntOffset.Zero,
                        IntSize(width, height), filterQuality = FilterQuality.High)
                }
                if (exclusions.isEmpty()) drawArtwork()
                else {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                        addRect(androidx.compose.ui.geometry.Rect(0f,0f,width.toFloat(),height.toFloat()))
                        exclusions.forEach { e ->
                            if(art==ReferenceArt.CommentIcon) addOval(androidx.compose.ui.geometry.Rect(36f*factor,3f*factor,48f*factor,15f*factor))
                            else addRect(androidx.compose.ui.geometry.Rect(e[0]*factor,e[1]*factor,e[2]*factor,e[3]*factor))
                        }
                    }
                    clipPath(path) { drawArtwork() }
                }
            }
        }
    }
}

