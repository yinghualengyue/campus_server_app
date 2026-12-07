package com.xiaoban.campus.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Native, tintable outlines traced against the V3 boards; no raster UI controls. */
object ReferenceIcons {
    private fun outline(name: String, vararg paths: String, width: Float = 1.65f) =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { addPath(addPathNodes(it), fill = null, stroke = SolidColor(Color.Black),
                strokeLineWidth = width, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) }
        }.build()
    private fun solid(name: String, path: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes(path), fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd).build()

    val Home = outline("Reference.Home", "M3 10.5L12 3L21 10.5M5.5 9V21H10V14H14V21H18.5V9")
    val HomeFilled = solid("Reference.HomeFilled", "M2 11L12 2.5L22 11H19V21H14V14H10V21H5V11Z")
    val Discover = outline("Reference.Discover", "M20.5 11.5C20.5 6.5 17 3 12 3S3.5 6.5 3.5 11.5C3.5 13.5 4.1 15.2 5.3 16.6L4 21L8.6 19.8C9.7 20.2 10.8 20.5 12 20.5C17 20.5 20.5 16.5 20.5 11.5Z", "M15.7 8.1L13.2 13.6L8 15.4L10.4 10.4Z")
    val DiscoverFilled = solid("Reference.DiscoverFilled", "M21 11.5C21 6.2 17.2 2.5 12 2.5S3 6.2 3 11.5C3 13.6 3.6 15.5 4.8 17L3.5 21.5L8.6 20.2C9.7 20.6 10.8 21 12 21C17.2 21 21 16.7 21 11.5ZM16 7.5L13.7 13.7L7.8 16L10.2 10Z")
    val Chat = outline("Reference.Chat", "M8 3.5H16C19.6 3.5 21 5.6 21 9V12.5C21 16 19 18 15.5 18H8L3 21L4 16.3C3.3 15.3 3 14 3 12.5V9C3 5.5 5 3.5 8 3.5Z", "M7.5 10.5H7.6M11.9 10.5H12M16.3 10.5H16.4", width = 1.55f)
    val ChatFilled = solid("Reference.ChatFilled", "M8 3H16C19.6 3 21.5 5.3 21.5 9V12.5C21.5 16 19.3 18.5 15.5 18.5H8L2.5 21.5L3.5 16.4C2.8 15.3 2.5 14 2.5 12.5V9C2.5 5.3 4.7 3 8 3ZM6.6 10.5A.9 .9 0 1 0 8.4 10.5A.9 .9 0 1 0 6.6 10.5ZM11.1 10.5A.9 .9 0 1 0 12.9 10.5A.9 .9 0 1 0 11.1 10.5ZM15.6 10.5A.9 .9 0 1 0 17.4 10.5A.9 .9 0 1 0 15.6 10.5Z")
    val Person = outline("Reference.Person", "M16 7A4 4 0 1 1 8 7A4 4 0 1 1 16 7ZM4.5 21V18.5C4.5 15.6 7.6 13.5 12 13.5S19.5 15.6 19.5 18.5V21Z")
    val PersonFilled = solid("Reference.PersonFilled", "M16.2 7A4.2 4.2 0 1 1 7.8 7A4.2 4.2 0 1 1 16.2 7ZM4 21V18.5C4 15.2 7.3 13 12 13S20 15.2 20 18.5V21Z")
    val Plus = outline("Reference.Plus", "M12 5V19M5 12H19", width = 1.8f)
    val Minus = outline("Reference.Minus", "M5 12H19")
    val Back = outline("Reference.Back", "M14.5 5L7.5 12L14.5 19", width = 1.8f)
    val Next = outline("Reference.Next", "M9.5 5L16.5 12L9.5 19")
    val Search = outline("Reference.Search", "M18 10.5A7.5 7.5 0 1 1 3 10.5A7.5 7.5 0 1 1 18 10.5ZM16 16L21.5 21.5", width = 1.7f)
    val More = solid("Reference.More", "M5.3 12A1.3 1.3 0 1 1 2.7 12A1.3 1.3 0 1 1 5.3 12ZM13.3 12A1.3 1.3 0 1 1 10.7 12A1.3 1.3 0 1 1 13.3 12ZM21.3 12A1.3 1.3 0 1 1 18.7 12A1.3 1.3 0 1 1 21.3 12Z")
    val Heart = outline("Reference.Heart", "M12 21L3.8 13.2C-1 8.3 5.5 1.5 10.3 6.2L12 7.8L13.7 6.2C18.5 1.5 25 8.3 20.2 13.2Z", width = 1.55f)
    val HeartFilled = solid("Reference.HeartFilled", "M12 21L3.8 13.2C-1 8.3 5.5 1.5 10.3 6.2L12 7.8L13.7 6.2C18.5 1.5 25 8.3 20.2 13.2Z")
    val Bookmark = outline("Reference.Bookmark", "M6 3.5H18V21L12 17L6 21Z", width = 1.65f)
    val BookmarkFilled = solid("Reference.BookmarkFilled", "M6 3H18V21L12 17L6 21Z")
    val Bell = outline("Reference.Bell", "M10 3.5C10 1.5 14 1.5 14 3.5M12 4C8.4 4 6 6.6 6 10.5V15L3.8 18H20.2L18 15V10.5C18 6.6 15.6 4 12 4ZM9.5 21H14.5", width = 1.55f)
    val Location = outline("Reference.Location", "M19 9C19 14 12 21 12 21S5 14 5 9A7 7 0 1 1 19 9ZM14.5 9A2.5 2.5 0 1 1 9.5 9A2.5 2.5 0 1 1 14.5 9Z")
    val Clock = outline("Reference.Clock", "M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12ZM12 6V12L16 14.5")
    val Calendar = outline("Reference.Calendar", "M4 5H20V21H4ZM8 2.5V7M16 2.5V7M4 10H20M8 14H10M14 14H16M8 17.5H10")
    val People = outline("Reference.People", "M14.5 7A3.5 3.5 0 1 1 7.5 7A3.5 3.5 0 1 1 14.5 7ZM3 21V18C3 15 6.4 13 11 13S19 15 19 18V21ZM18 4C21 4.5 21.5 9 18 10M20 14C21.5 15 22 16.5 22 18.5V21")
    val Lock = outline("Reference.Lock", "M5 10H19V21H5ZM8 10V6A4 4 0 0 1 16 6V10M12 14V17")
    val Camera = outline("Reference.Camera", "M3 7H7L9 4H15L17 7H21V20H3ZM16 13.5A4 4 0 1 1 8 13.5A4 4 0 1 1 16 13.5Z")
    val Shield = outline("Reference.Shield", "M12 2.5L20 6V11.5C20 16.5 16 20 12 22C8 20 4 16.5 4 11.5V6ZM8.5 11.5L11 14L15.5 9.5")
    val Document = outline("Reference.Document", "M5 3H14L19 8V21H5ZM14 3V8H19M9 12H15M9 16H15")
    val Edit = outline("Reference.Edit", "M13 4H5V21H19V13M10 14L11 10L18.5 2.5L21.5 5.5L14 13ZM16 5L19 8")
    val Clipboard = outline("Reference.Clipboard", "M8 5H4V21H20V5H16M8 3H16V7H8ZM8 12H16M8 16H13")
    val Check = outline("Reference.Check", "M4 12L9 17L20 6", width = 2f)
    val CheckCircle = outline("Reference.CheckCircle", "M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12ZM7.5 12L10.5 15L16.5 9")
    val Coin = outline("Reference.Coin", "M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12ZM18 12A6 6 0 1 1 6 12A6 6 0 1 1 18 12ZM10 8H13A3 3 0 0 1 13 14H10ZM10 14V17")
    val Gift = outline("Reference.Gift", "M3 8H21V12H3ZM5 12V21H19V12M12 8V21M12 8C5 8 5 2 8 3C10 3.5 12 8 12 8ZM12 8C19 8 19 2 16 3C14 3.5 12 8 12 8Z")
    val Help = outline("Reference.Help", "M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12ZM9 8.5C9 5.5 15 5.5 15 8.5C15 11 12 11 12 14M12 17H12.01")
    val Info = outline("Reference.Info", "M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12ZM12 10.5V17M12 7H12.01")
    val Settings = outline("Reference.Settings", "M10 2H14L14.8 4.5L17 5.5L19.4 4.6L21.4 8L19.8 10L20 12L21.5 14L19.5 17.5L17 17L15 18L14 21H10L9 18L7 17L4.5 17.5L2.5 14L4 12L4.2 10L2.6 8L4.6 4.6L7 5.5L9.2 4.5ZM15.5 11.5A3.5 3.5 0 1 1 8.5 11.5A3.5 3.5 0 1 1 15.5 11.5Z", width = 1.45f)
    val Send = outline("Reference.Send", "M2 10L22 2L15 22L10 14ZM10 14L22 2M10 14V20L13 17")
    val Share = outline("Reference.Share", "M13 3L22 11L13 18V13C7 13 4 15 2 20C2 12 5 8 13 8Z")
    val Photo = outline("Reference.Photo", "M3 4H21V20H3ZM3 16L8 11L12 15L16 10L21 16M9 8H9.01")
    val Eye = outline("Reference.Eye", "M2 12C7 4 17 4 22 12C17 20 7 20 2 12ZM15 12A3 3 0 1 1 9 12A3 3 0 1 1 15 12Z", width = 1.5f)
    val EyeOff = outline("Reference.EyeOff", "M3 3L21 21M2 12C4 8.7 6 7 8 6.3M12 6C16 6 19 8 22 12C21 13.8 19.5 15 18 16M14 17.8C9 19 5 17 2 12M10 10C8 12 10 16 13 14")
    val Circle = outline("Reference.Circle", "M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12Z")
    val Star = outline("Reference.Star", "M12 2L15 8.2L22 9.2L17 14.1L18.2 21L12 17.7L5.8 21L7 14.1L2 9.2L9 8.2Z")
    val StarFilled = solid("Reference.StarFilled", "M12 2L15 8.2L22 9.2L17 14.1L18.2 21L12 17.7L5.8 21L7 14.1L2 9.2L9 8.2Z")
    val StarHalf = ImageVector.Builder("Reference.StarHalf", 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes("M12 2L15 8.2L22 9.2L17 14.1L18.2 21L12 17.7L5.8 21L7 14.1L2 9.2L9 8.2Z"), fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.65f, strokeLineJoin = StrokeJoin.Round)
        .addPath(addPathNodes("M12 2V17.7L5.8 21L7 14.1L2 9.2L9 8.2Z"), fill = SolidColor(Color.Black)).build()
    val Phone = outline("Reference.Phone", "M7 2.5H17V21.5H7ZM10 5H14M11 18.5H13")
    val School = outline("Reference.School", "M12 2.5L19 6.5L12 10.5L5 6.5ZM6 10V21H18V10M10 21V15H14V21M3 12H6M18 12H21M3 12V21M21 12V21M12 2.5V.5")
    val Announcement = outline("Reference.Announcement", "M3 9H8L17 5V19L8 15H3ZM6 15L7 21H10L9 15M20 9L22 8M20 15L22 16M20 12H23")
    val Arrow = outline("Reference.Arrow", "M3 12H21M14 5L21 12L14 19")
    val Close = solid("Reference.Close", "M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12ZM9 8L8 9L11 12L8 15L9 16L12 13L15 16L16 15L13 12L16 9L15 8L12 11Z")
    val Filter = outline("Reference.Filter", "M3 6H21M6 12H18M9 18H15")
    val Refresh = outline("Reference.Refresh", "M20 8A8.5 8.5 0 1 0 20.5 15M20 3V8H15")
    val Category = outline("Reference.Category", "M3 3H10V10H3ZM14 3H21V10H14ZM3 14H10V21H3ZM14 14H21V21H14Z")
}
