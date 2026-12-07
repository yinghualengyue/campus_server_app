# 校伴 1.3.3：字体、图标与细节

用户明确字体、图标和细节是复刻重点，本轮继续按 V3 原稿收敛。版本 1.3.3 / versionCode 11，保留登录与业务流程、真实数据和多尺寸适配。

## 字体

- 固定应用字体为 Noto Sans SC 可变字体，原文件原样放入 `app/src/main/res/font/campus_sans_sc.ttf`；常规 400、Medium 500、SemiBold 600、Bold 700 均使用字体的真实 wght 轴。
- 15 个 Material 排版角色和默认文字样式使用同一字体。输入、聊天、评论、表单的 BasicTextField 也显式使用应用样式，避免输入后切回系统字体。
- 默认字距为零，关闭额外字体内边距；指定行高的文字使用居中行框与上下修整。小字行高 12/16、正文 14/20、次标题 16/22、标题 20/26，保留系统字体缩放。
- 原稿是合成 PNG，没有附字体名称或字体文件。当前字体是根据字形风格选定的候选，不能声称已确认原稿字体。登录与注册的静态品牌横幅继续保留原稿字样。
- 来源：[Noto CJK 官方字体](https://github.com/notofonts/noto-cjk/blob/main/Sans/Variable/TTF/Subset/NotoSansSC-VF.ttf)，许可：[SIL OFL 1.1](https://github.com/notofonts/noto-cjk/blob/main/Sans/LICENSE)。应用资源 `assets/licenses` 保存完整许可和来源、SHA256。字体 SHA256：`D68BAFCB48A2707749396AA12BBBD833CB70401F3A9A689FD2902C7E0D295964`。
- 字体原文件 17,773,132 字节；保留完整官方 SC 字符映射，没有仅按样例文案裁字。未覆盖的特殊字符由 Android 回退字体显示，系统状态栏、键盘和原生选择器仍使用系统字体。

## 图标与细节

- `ReferenceIcons.kt` 重绘 53 个可缩放、可着色的原生矢量，包括导航选中／未选中状态、返回／箭头、三点、爱心、气泡、收藏、通知、定位、时间、日历、成员、锁、眼睛、相机、盾牌、编辑、清单、积分、星级、分享和发送。
- 发现图标改为带气泡外框与指南针内形，消息为圆角气泡与三点；列表省略号改为横向三点；常用描边统一为圆端点和圆连接。
- 底导航调整图标盒、间距与非选中颜色；标签下划线从短线改为接近标签宽度的长线，厚度 2dp。
- 页面标题独立居中，侧边操作不再将标题推偏；返回图标缩小为 19dp，行内箭头使用矢量。
- 卡片圆角统一为 14dp；头像图片铺满圆形区域；个人页缩短顶部空白，统计加入细分隔线，认证标签加入盾牌，并修正发布／申请入口图标。
- 帖子作者、评论标题、评论作者及正文按原稿收紧字级。顶部更多菜单保留举报与分享；正文后显示真实点赞／评论数与分享入口；底部点赞、收藏和评论仍可用。没有伪造认证或评论数据。

## 验证与交付

- 最终 `:app:assembleDebug :app:lintDebug` 成功；Lint 0 errors, 12 warnings，未增加忽略规则。编译阶段无 Kotlin 图标弃用警告。
- 同一份最终 APK 上重新运行七组配置，共 131 组页面检查；25 个原稿 App 页面另加空状态与所有者页面。本轮 228 张截图均重新采集，没有把上一版本截图计入本轮通过数量。
- 11 项交互检查通过：注册／密码本地校验、日期时间、分类与人数、聊天键盘、设置取消与密码、找回本地校验、搜索清除与分类、活动签到入口、星级与标签、帖子更多菜单及未发送评论输入、MainActivity 五个导航与表单返回。
- 原稿比例截图已人工核对首页、发现、个人页、登录、帖子详情和设置；大字体／横屏／平板另检查关键页面。检查包含当前 Activity 焦点、非空控件树和主要操作可达；没有伪造像素相似度评分。
- APK：`release/Campus-v1.3.3-debug.apk`，54,078,003 字节；SHA256 `C19E8270B84C7C8DF1D271F8D458A39B044C0770C756C922D983242C6FD05BCD`。
- 字体、许可和来源清单已确认包含在 APK；实际输出字符映射包含常用简繁汉字、拉丁字母和数字。SC 字体选择不代表已确认原稿字体身份。
- 没有修改后端或执行真实账号写入。本轮来自 Debug 预览和独立模拟器演示模式，不是完整后端联调或真机验收。

| 配置 | 分辨率 / dpi / 字体 | 页面检查 |
|---|---|---|
| 原稿比例 | 1080x2796 / 480 / 1.0 | 28 |
| 手机 1080×2400 | 1080x2400 / 440 / 1.0 | 28 |
| 短屏 1080×1920 | 1080x1920 / 480 / 1.0 | 15 |
| 窄屏＋1.3 倍字体 | 960x1920 / 480 / 1.3 | 15 |
| 手机＋1.5 倍字体 | 1080x2400 / 440 / 1.5 | 15 |
| 横屏 1600×900 | 1600x900 / 320 / 1.0 | 15 |
| 平板 1600×2560 | 1600x2560 / 320 / 1.0 | 15 |

复查命令（先覆盖安装最终构建，再逐配置执行）：

```powershell
$env:JAVA_HOME='E:\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:lintDebug
& 'E:\Android\SDK\platform-tools\adb.exe' -s emulator-5556 install -r release/Campus-v1.3.3-debug.apk
python scripts/check-ui-layout.py --output docs/runtime-screenshots/ui-v3-details --profile reference
# 同样执行 phone / short / narrow-large / phone-large / landscape / tablet
python scripts/check-ui-interactions.py --output docs/runtime-screenshots/ui-v3-details/interactions
python scripts/build-ui-detail-gallery.py
```

独立 emulator-5556 的显示与字体、键盘设置由脚本 finally 恢复；保留真实账号数据，未使用共享设备。 最后实查为 1344×2992 / 480dpi / fontScale 1.0 / 硬件键盘显示输入法 0。保留的 crash-log.txt 没有校伴进程崩溃标记；其中有模拟器冷启动时的蓝牙系统进程崩溃，与 App 无关。

首轮横屏设置检查只覆盖滚动顶部与底部，漏掉中段的修改密码入口。脚本已增加分段滚动并采集 `landscape/settings-action.png`，确认入口可达后重新完成横屏和后续配置；失败未算通过。

逐页对照：[`runtime-screenshots/ui-v3-details/index.html`](runtime-screenshots/ui-v3-details/index.html)。每页同时显示原稿、1.3.2 和本轮原生截图，支持 1～3 倍放大。旧版证据保留在独立目录。

修改前备份：`.codex-ui-backup/20261013-details/src`；APK 交付位置：`release/Campus-v1.3.3-debug.apk`；记忆文件：`docs/任务记忆.md`。

## 下一轮仍需核对

百分百仍是目标，本轮不以测试数量声称已经达标。原稿字体名称和精确轮廓未知，矢量仍需按原稿逐页细看；不同设计板的底导航形状本身有变化。真实内容长度、系统栏、原生键盘和日期选择器随设备变化。无完整接口的头像修改、搭子图片、举报附件等边界沿用 1.3.2 记录，本轮未修改后端。

当前没有物理手机连接。模拟器证据不能算作真机检查；接通后允许 `install -r` 保留数据并复查，不清空账号、不代用户发送或发布业务内容。
