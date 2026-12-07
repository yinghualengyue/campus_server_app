# 校伴 UI V3 设计图生成记录

日期：2026-10-12。生成方式：Codex 内置 image_gen（ui-mockup），非 CLI。共7张设计板，包含25个学生端页面及1张后台工作台。仅生成视觉方案，本轮未修改App或后端代码。

## 设计方向

青绿 #14867E、米白 #F6F8F5、深蓝文字 #172D3B、薄荷浅色 #E6F2EB、少量暖黄 #EFBF70。保留校园帖子、搭子、互助及五项导航；登录主表单移除后端地址与学校数字编号，将连接配置放到次级入口。

图中学校、账号、数据、照片、文字均为设计示例。人工找回、协商取消和争议流程按V3需求规划绘制，不代表现有接口已完成。位图不是尺寸规范，开发时需要校正中文、图标、字阶和交互。生成图中的小字和状态可能有偏差，以PRD和角色权限为准。

## 文件与页面

- [校伴 · 全新校园界面](01_primary_navigation.png)：01–05 首页、发现、发布、消息、我的
- [账号与校园身份](02_account_and_identity.png)：06–09 登录、注册、校园认证、找回账号
- [发现与内容详情](03_browse_and_details.png)：10–13 搜索、帖子详情、搭子详情、互助详情
- [三类发布 · 清晰好用](04_three_publish_forms.png)：14–17 帖子发布、搭子发布、互助发布、审核与草稿
- [从申请到完成 · 协作全流程](05_collaboration_flows.png)：18–21 活动管理与签到、互助进度、业务会话、合作评价
- [个人中心 · 记录与安心](06_profile_and_support.png)：22–25 我的业务、积分、设置、安全与帮助
- [校伴运营后台](07_admin_workbench.png)：后台工作台

## 完整生成提示词

通用提示：

```text
Use case: ui-mockup. Create a polished high-fidelity visual design for 校伴, a Chinese Android campus community app. This is a cohesive V3 redesign for an existing Kotlin Jetpack Compose app. All UI Chinese simplified, professionally typeset, large crisp readable words, contemporary Chinese sans serif, navy ink #172D3B, muted slate #7A8C96, warm porcelain background #F6F8F5, deep teal primary #14867E, light mint #E6F2EB, tiny amber #EFBF70 accents. Strong spacing rhythm, 20dp page gutters, restrained 16-20dp corner radii, thin borders and very soft shadows, outlined consistent icons. Editorial native Android layouts, comfortable density, varied content structures rather than identical card stacks. Campus photography used sparingly, tasteful subtle flat campus illustrations. Five primary nav labels 首页 / 发现 / 发布 / 消息 / 我的, middle plus button subdued dark teal. Native Android status bar 9:41 and bottom gesture bar. No iOS device notches. Product does NOT offer social following, cash payments, verified phone SMS, stranger private messaging, fake trust score rings or ecommerce. Certification is campus document review; profile shows actual mean star rating + evaluation count, never a made-up credit total. School example label 示例大学 where needed. Public info avoids private dorm room/student IDs. No backend addresses or numeric school IDs in primary forms. Finished visual design bitmap, not code, not wireframes. Composition: premium pale sage presentation board with title in Chinese top left, generous external margins, evenly aligned completely visible portrait Android app screens, each screen roughly 9:20, no perspective or bulky physical phone frames, straight-on full screen rectangles with subtly rounded outer corners and slight shadow. Render landscape 3840x2160 if available. Captions outside screens numbered and Chinese, not dense annotation. All key functions and bottom actions visible, no cropped screens, no English filler, no watermarks.
```

### 01_primary_navigation.png

首张独立生成。

```text
Board title (verbatim): 校伴 · 全新校园界面
Exactly FIVE full portrait screens in one evenly spaced row, each equally sized. 01 首页: greeting "早上好，林小满", school "示例大学 · 主校区", search bar "搜索校园里的新鲜事", elegant low-height mint illustrated hero "让校园里的连接更可靠", three icon service entries 校园帖子 / 找搭子 / 校园互助, compact announcement strip, "校园动态" with tabs 帖子 搭子 互助; library post thumbnail card and badminton partner compact card; home nav active. 02 发现: large title, search icon, underline tabs 帖子 / 找搭子 / 校园互助, 最新 / 热门 sorting, category icon row 生活 学习 运动 兴趣, natural photo feed library study post and second compact text post, likes comments bookmarks only, no follow; discover nav active. 03 发布: inviting header "分享，让校园更有温度", asymmetric editorial three launch sections 发帖子 with photo strip and caption 分享校园新鲜事, 找搭子 一起自习、运动、参加活动, 校园互助 借物、代取、答疑; 最近草稿 plus small moderation note; publish nav active. 04 消息: title and 全部已读, four colored small shortcut icons 评论互动 / 活动申请 / 互助进度 / 系统通知, segmented 会话 / 通知, restrained chat rows with avatars unread dot timestamps and associated badminton/help labels, mint small note 通过申请后开启业务会话; messages nav active. 05 我的: avatar 林小满, 示例大学 大二 校园已认证 badge, three actual counts 发布 12 / 参与 8 / 收藏 16, "合作评价" 4.9 stars and 12条评价 (no numerical trust score), points summary 可用 180 冻结 20, list 我的发布 我的申请 收藏与草稿 校园身份认证 积分记录 设置; my nav active.
```

### 02_account_and_identity.png

独立生成，共享统一视觉规范。07后台最终使用01_primary_navigation.png作为风格参考。

```text
Board title (verbatim): 账号与校园身份
Exactly FOUR equally sized complete portrait Android screens in one row. 06 登录: airy but purposeful hero occupying top 30%, tasteful teal/mint flat illustration of campus buildings and two students, tiny graduation-cap emblem and 校伴, heading "欢迎回到校伴", subtitle "让校园里的连接更可靠", school selector 示例大学 with chevron, 手机号 and 密码 fields, eye icon, deep teal button 登录, text 还没有账号？注册, small recover-account link, consent checkbox with 用户协议 隐私政策, bottom quiet 演示体验 · 连接设置. No SMS/SSO/social login. 07 注册: back nav, heading "开启你的校园生活", school selector 示例大学, 手机号, 昵称, 密码, 确认密码, short clear password hint, consent checkbox, teal 注册 button, bottom 已有账号？去登录; no bogus verified phone claim. 08 校园身份认证: header with back, mint illustration student card, "认证后，开始发布与协作", subtle three-step indicator 填写资料 / 提交证明 / 人工审核, school 示例大学 read-only, 真实姓名 / 学号 editable inputs, outlined upload area 学生证或校园卡 and photo icon, privacy note 证明仅供授权审核员查看, deep teal 提交认证 fixed button. 09 账号帮助: header 找回账号, short text 无短信验证，请联系校园运营协助找回, account field 手机号, support process three compact steps 提交信息 / 核验身份 / 重置密码, question box 说明你的问题, optional proof upload, button 提交协助申请, muted tiny 用于V3规划中的人工找回流程. Avoid fabricated contacts.
```

### 03_browse_and_details.png

独立生成，共享统一视觉规范。07后台最终使用01_primary_navigation.png作为风格参考。

```text
Board title (verbatim): 发现与内容详情
Exactly FOUR equally sized complete portrait screens one row. 10 校园搜索: back and filled search "图书馆", category tabs 全部 帖子 搭子 互助, chips 最新 主校区, result count and 3 compact mixed result cards library photo post, study partner, academic help with point tag; relevant readable Chinese and no global cross-school result. 11 帖子详情: back 帖子详情 and ellipsis menu, avatar "晚风同学" 校园已认证 time, title "图书馆四楼，新开的安静角落", large natural library photo 4:3, two short readable paragraphs, tags #学习日常 #图书馆, counts, comment section two users and reply text, fixed write comment bar + outlined heart and bookmark. No follow button. 12 搭子详情: back 找搭子 and report menu, badminton hero photo, small tag 运动 and 招募中, heading "周末羽毛球，来一起挥拍", author compact certified row and 4.9★ rating, fact grid 周六 15:00–17:00 / 体育馆 / 2/4人 / 主校区, 介绍 brief, two avatar participants, process 申请 → 审核 → 参加, fixed bottom 剩余2个名额 + 申请加入 teal. 13 互助详情: back 校园互助 and menu, warm small bag/umbrella illustration icon header not giant hero, badge 待选帮助者, title "雨天帮忙取一份资料", author certified, amber +20积分 reward tag, deadline and public meeting place 图书馆入口, short task explanation, shield privacy note 通过申请后再交换必要信息, flow 申请 / 选人 / 完成确认, fixed button 申请帮忙 with tiny 由发布者选择1位帮助者.
```

### 04_three_publish_forms.png

独立生成，共享统一视觉规范。07后台最终使用01_primary_navigation.png作为风格参考。

```text
Board title (verbatim): 三类发布 · 清晰好用
Exactly FOUR equally sized complete portrait screens one row. 14 发布帖子: back, title 发帖子, top 存草稿, large borderless title field "给图书馆自习区的一点建议", body editor with short text and spacious natural line spacing, up to3 image upload strip with library thumbnail and plus, lower structured metadata rows 分类 学习交流 / 话题 #学习日常 / 校区 主校区, word count, tiny 提交后审核通过可见, fixed teal 提交审核. 15 发布搭子: back 找搭子, small warm explanatory header 一起自习、运动、参加活动, title 周末羽毛球, category selector 运动, multiline 介绍, date/time clean picker 周六 15:00–17:00, place 体育馆, campus 主校区, total headcount stepper 4 with helper 包含发起人, optional photo tile, fixed teal 提交审核. 16 发布互助: back 校园互助, gentle hint 借物、代取、答疑，一次一份帮助, title 雨天帮忙取资料, category 代取, 任务说明 editor, deadline date/time picker 今天18:00, public meeting place 图书馆入口, reward 20积分 stepper with 可用180积分 and 提交后冻结20积分, short privacy shield note, fixed teal 提交审核. 17 发布结果与草稿: back 我的发布, tabs 已发布 / 审核中 / 草稿 with 审核中 selected, tasteful compact success banner "已提交，等待审核", three listing rows with different 状态 审核中/需修改/已通过 and clear reason only on needed revision, small thumbnail/title/kind/date; status buttons 查看详情 修改后重提 and subtle CTA 继续发布. Designs must be clearly separate forms, no all-in-one universal form.
```

### 05_collaboration_flows.png

独立生成，共享统一视觉规范。07后台最终使用01_primary_navigation.png作为风格参考。

```text
Board title (verbatim): 从申请到完成 · 协作全流程
Exactly FOUR equally sized portrait Android screens one row. 18 搭子成员与签到: back 活动管理, compact badminton activity summary 招募中, tabs 申请2 / 成员2 / 签到, 申请 selected with two compact applicants avatar certified badge 4.8★ rating and motivation text, separated outlined 拒绝 and teal 通过 buttons; lower accepted members two avatars; small note 活动开始后可生成现场签到码; teal 查看签到 bottom action. 19 互助进度: back 互助进度, title 雨天帮忙取资料, status 进行中, vertical numbered progress 申请已通过 / 双方约定 / 提交完成 / 确认结算, agreed public location and due time, helper compact avatar row, small evidence photo attachment tile, reward summary 冻结20积分，确认完成后结算, secondary 协商取消 / 申请争议 actions, main teal 提交完成凭证; all actions role-consistent screen shown for helper. 20 业务会话: back 周末羽毛球, small activity context banner 已加入 · 周六15:00 · 体育馆 with 查看活动, realistic chat bubbles 你好，周六在哪里集合？ / 体育馆东门，提前十分钟到就好 / 好的，到时候见！ in mint vs white, timestamps, small inline shared activity preview card, lower light separator 仅活动成员可参与会话, bottom composer 输入消息 + photo plus icon and teal send button, no unrelated friends features. 21 合作评价: back 评价本次合作, compact completed task summary, illustration two students waving, heading 这次合作体验怎么样？, five amber stars, caption 非常满意, three optional neutral tags 沟通及时 / 准时完成 / 乐于助人, multiline comment "沟通很顺畅，谢谢你的帮忙！", character count, reminder 仅实际完成合作的双方可评价, fixed teal 提交评价.
```

### 06_profile_and_support.png

独立生成，共享统一视觉规范。07后台最终使用01_primary_navigation.png作为风格参考。

```text
Board title (verbatim): 个人中心 · 记录与安心
Exactly FOUR equally sized complete portrait Android screens in one row. 22 我的业务: back 我的发布与参与, tabs 帖子 / 搭子 / 互助, secondary 我发布的 / 我参与的 with 我参与的 selected, status chips 全部 进行中 已完成, three clean compact cards badminton 进行中, library study 已完成, campus walk 待审核, actual status action 查看进度 / 查看评价 / 撤回申请; no fictional metrics. 23 校园积分: back 校园积分, restrained deep teal balance panel 可用积分180 with white text, small 冻结20 / 总计200, text 积分用于校园互助，不可兑换现金, tabs 全部 收入 支出 冻结, clear transaction rows 注册赠送+100, 互助完成+20, 发布互助冻结20 with semantics and times; no recharge/cash/withdrawal. 24 资料与设置: back 设置, profile avatar change section, rows 昵称 林小满 / 学校 示例大学 / 校区 主校区 / 年级 大二, separate labeled 账号与隐私 section 修改密码 用户协议 隐私政策, app section 使用帮助 关于校伴 连接设置; bottom outlined red toned 退出登录, calm grouped flat rows, no raw server URL fields. 25 安全与帮助: back 安全与帮助, compact mint shield illustration header 让每一次校园连接更安心, tabs 举报 / 申诉 / 使用帮助 with 举报 selected, associated content preview "周末羽毛球" (resolved target, no numeric object IDs), reason radio rows 不当内容 / 欺诈或骚扰 / 泄露隐私 / 其他, textarea 详细说明, evidence upload max3 tile strip, subtle privacy note 举报信息仅用于平台核查, fixed teal 提交举报, bottom text 查看我的处理记录. No abstract object type enums or numeric IDs.
```

### 07_admin_workbench.png

独立生成，共享统一视觉规范。07后台最终使用01_primary_navigation.png作为风格参考。

```text
Board title (verbatim): 校伴运营后台
Create ONE wide desktop web application dashboard, not phone screens. Same teal/porcelain/navy visual system with readable simplified Chinese. Large almost-full-canvas framed app screenshot on board with tiny title above. At least 1600px visual workspace content. Left sidebar 224px dark navy teal toned with simple campus emblem 校伴 and subtext 运营管理, menu 工作台 学生与认证 帖子与评论 搭子活动 互助任务 统一审核 举报与申诉 互助争议 积分账务 公告与配置 操作日志; workbench selected subtle mint. Top white breadcrumb 校园管理 / 工作台 and school selector 示例大学 and user 校园运营员. Main title 工作台 subtitle 校园业务与待办，一目了然; quiet date range 最近7天. Four realistic numeric summary cards 活跃学生128 / 待审核内容12 / 进行中搭子18 / 进行中互助9; clearly design example data not asserted runtime. Second row 2/3 width clean restrained teal 7-day line chart 内容发布趋势 and 1/3 width 待处理事项 list 校园认证8 内容审核12 举报申诉3 争议待复核2 with navigation chevrons. Lower width full table 最近业务动态 with columns 类型 内容 发起人 状态 更新时间 操作 and 4 readable example rows post library study, badminton partner, materials help, academic assistance and 查看 action; appropriate thin dividers readable typography. Small secondary announcement panel bottom. Footer small design caption V3视觉方案 · 示例数据. Admin layout mature functional, no marketing hero, glass, big fake KPI gauges, noisy gradients or irrelevant framework menus.
```


## 视觉检查与落地校正

七张输出已检查：主页面五屏、其余学生模块四屏、后台单屏均完整可见，主要标题、输入、状态和行动区可辨识。

- AI图片的小字、日期、头像及图标存在变化，不作为最终文案或精确组件规范。
- 二级详情、表单及设置页的底部主导航按实际导航规则保留或隐藏，避免编辑中误离开。
- 17页审核中页签混入已通过示例，开发时必须按真实筛选条件显示。
- 22页互助页签混入搭子示例，开发时必须按业务类型显示。
- 23页冻结显示为“-20”，实际应明确标注“可用转冻结20”，冻结不能作为最终支出。
- 25页运动搭子示例不能标为互助，内容来源应按真实关联对象显示。
- 后台争议待办按管理员授权显示，校园运营员不具备裁定权限。

最终01–06采用独立生成；07采用首张作为风格参考。早期带参考图的批量调用部分未返回可用结果，最终全部输出已保存，不使用CLI。