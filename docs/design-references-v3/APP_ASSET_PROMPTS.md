# V3 原稿风格的 App 装饰素材

生成方式：内置 `image_gen.imagegen`，以原稿设计板作为风格参考。只生成插画，文字、表单、导航和卡片全部由 Compose 实现。原始生成文件保留在 Codex 的 generated_images 目录，以下副本已进入工程。

| 素材 | 工程路径 | 参考 | 用途 |
|---|---|---|---|
| 登录校园 | `app/src/main/res/drawable-nodpi/campus_auth_v3.png` | 02_account_and_identity.png | 登录／注册顶部校园场景 |
| 校园全景 | `app/src/main/res/drawable-nodpi/campus_panorama_v3.png` | 01_primary_navigation.png | 首页横幅、发布页、表单装饰 |
| 互助物品 | `app/src/main/res/drawable-nodpi/campus_help_v3.png` | 03_browse_and_details.png | 互助详情头图 |
| 同行学生 | `app/src/main/res/drawable-nodpi/campus_students_v3.png` | 01_primary_navigation.png | 发布搭子入口；透明背景 |

## 提示词关键约束

- 登录：landscape 3:2, detailed soft watercolor anime Chinese university, cream clock tower on RIGHT, mint foliage, two students wearing backpacks seen from behind at lower left/center, upper 35% empty sky for native title, bottom fades into #F6F8F5; no text, UI or frame.
- 全景：wide 3:1 banner, finely painted soft watercolor university, tower on RIGHT 55%, trees, path, small students; LEFT 40% mint negative copy space; edges #E6F2EB; no UI, typography or border.
- 互助：wide 3:1 watercolor anime, folded ochre umbrella, navy student backpack and textbooks on RIGHT, pale university and foliage behind, airy mint #E6F2EB on LEFT for native copy, low contrast background; no typography or interface.
- 同行：transparent cutout only, two university students seen from behind, pale blue shirt/navy backpack on left, cream shirt/brown backpack on right; soft watercolor, upper body and hips, minimal space, gently faded lower edge; no scenery, text or frame.

Compose 使用 ContentScale.Crop / Fit 和 Alignment 控制显示裁切；未通过脚本修改生成图像。


## 1.3.2 原稿直接复用（2026-10-12）

用户要求严格复刻。本轮不再用此前生成素材替代原稿：六张 App 设计板原样复制为 `reference_primary_v3.png`、`reference_account_v3.png`、`reference_details_v3.png`、`reference_publish_v3.png`、`reference_collaboration_v3.png`、`reference_support_v3.png`，逐一 SHA256 与原图匹配。

`ReferenceArtwork.kt` 在原生 Canvas 中指定源区域显示插画、照片、分类图标和品牌横幅；不是重新生成或修饰位图。原稿里的未读点、箭头和头像相机控制像素从绘图区域排除，由实时状态和原生控件呈现。登录／注册静态品牌横幅保留原稿绘制字样并提供内容描述，大字体使用原生标题。其他操作、业务文字和数据继续原生渲染。

原稿头像和示例内容只用于 Debug 本地预览。在线页面采用实际初字头像和后端图片。上方四个独立生成素材及提示词保留为 1.3.1 历史记录，当前页面不再引用它们。
