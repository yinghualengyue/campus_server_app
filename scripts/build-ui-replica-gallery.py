"""Compare untouched reference boards with raw native Android screenshots."""
import html
import json
from pathlib import Path

OUT = Path('docs/runtime-screenshots/ui-v3-replica')
PAGES = [
    ('home', '首页', 1, (35,98,300,778)), ('discover', '发现', 1, (360,98,301,778)),
    ('publish', '发布', 1, (687,98,300,778)), ('messages', '消息', 1, (1013,98,301,778)), ('profile', '我的', 1, (1339,98,300,778)),
    ('auth', '登录', 2, (65,92,365,806)), ('register', '注册', 2, (458,92,365,806)), ('identity', '校园认证', 2, (850,92,365,806)), ('recovery', '找回账号', 2, (1245,92,365,806)),
    ('search', '搜索', 3, (76,87,361,801)), ('post-detail', '帖子详情', 3, (461,87,363,801)), ('activity-detail', '搭子详情', 3, (847,87,363,801)), ('help-detail', '互助详情', 3, (1235,87,363,801)),
    ('post-composer', '发布帖子', 4, (36,116,332,770)), ('activity-composer', '发布搭子', 4, (393,116,333,770)), ('help-composer', '发布互助', 4, (753,116,333,770)), ('publish-result', '发布状态', 4, (1113,116,344,770)),
    ('activity-manage', '活动管理', 5, (86,117,351,738)), ('help-progress', '互助进度', 5, (467,117,351,738)), ('chat', '业务会话', 5, (850,117,350,738)), ('review', '合作评价', 5, (1234,117,351,738)),
    ('my-content', '发布与参与', 6, (64,93,366,787)), ('points', '校园积分', 6, (458,93,365,787)), ('settings', '设置', 6, (851,93,365,787)), ('safety', '安全与帮助', 6, (1244,93,365,787))
]
BOARDS = ['01_primary_navigation.png','02_account_and_identity.png','03_browse_and_details.png','04_three_publish_forms.png','05_collaboration_flows.png','06_profile_and_support.png']
PROFILES = {'reference':'原稿比例','phone':'手机 1080×2400','short':'短屏 1080×1920','narrow-large':'窄屏＋1.3 倍字体','phone-large':'手机＋1.5 倍字体','landscape':'横屏 1600×900','tablet':'平板 1600×2560'}
summary = []
for key, label in PROFILES.items():
    file = OUT/key/'results.json'
    if file.exists():
        data = json.loads(file.read_text(encoding='utf-8-sig'))
        summary.append({'profile':key,'label':label,'count':len(data['results']),'display':data['display']})
checks = OUT/'interactions/results.json'
interaction = json.loads(checks.read_text(encoding='utf-8-sig')) if checks.exists() else []
(OUT/'verification-summary.json').write_text(json.dumps({'profiles':summary,'layout_checks':sum(p['count'] for p in summary),'interaction_checks':interaction,'reference_goal':'100% reproduction is the target; pixel fidelity is not certified.','physical_phone':'not connected during this run'},ensure_ascii=False,indent=2),encoding='utf-8')
sections = []
for key,label,board,rect in PAGES:
    x,y,w,h = rect
    svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{x} {y} {w} {h}" role="img" aria-label="{label}原稿"><image href="../../design-references-v3/{BOARDS[board-1]}" width="1672" height="941"/></svg>'
    bottom = OUT/'reference'/f'{key}-bottom.png'
    link = f'<a href="reference/{key}-bottom.png" target="_blank">查看滚动到底部</a>' if bottom.exists() else ''
    sections.append(f'<section class="comparison" id="{key}"><h2>{label}</h2><div class="pair"><figure><figcaption>V3 原设计图</figcaption>{svg}</figure><figure><figcaption>1.3.2 原生实拍</figcaption><a href="reference/{key}.png" target="_blank"><img src="reference/{key}.png" alt="{label}实拍" loading="lazy"></a></figure></div>{link}</section>')
adaptive = []
labels = {p[0]:p[1] for p in PAGES}
for item in summary:
    if item['profile'] == 'reference': continue
    name = item['profile']
    data = json.loads((OUT/name/'results.json').read_text(encoding='utf-8-sig'))
    images = ''.join(f'<a href="{name}/{r["route"]}.png" target="_blank"><img src="{name}/{r["route"]}.png" loading="lazy" alt="{r["route"]}"><span>{labels.get(r["route"],r["route"])}</span></a>' for r in data['results'])
    adaptive.append(f'<details><summary>{item["label"]} · {item["count"]} 页</summary><div class="shots">{images}</div></details>')
options = ''.join(f'<option value="{key}">{label}</option>' for key,label,_,_ in PAGES)
body = '''<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>校伴 1.3.2 · 原稿与实拍对照</title>
<style>*{box-sizing:border-box}body{margin:0;background:#f5faf8;color:#102c40;font-family:system-ui,"Microsoft YaHei",sans-serif}header{padding:48px max(24px,calc((100vw - 980px)/2));background:#e2f2ed}h1{font-size:30px;margin:0 0 14px}p{line-height:1.8;margin:8px 0;color:#496174}.tag{font-size:12px;letter-spacing:2px;color:#078887;font-weight:700}.controls{position:sticky;top:0;padding:14px 24px;background:#fff;border-bottom:1px solid #dbe7e4;z-index:1;display:flex;gap:18px;justify-content:center;align-items:center;flex-wrap:wrap}select{padding:10px 16px;border:1px solid #c4ded5;border-radius:8px;color:#102c40;background:white;font-size:14px}main{max-width:980px;margin:auto;padding:28px 24px}.comparison{scroll-margin-top:110px;padding:20px;margin-bottom:24px;background:white;border-radius:18px}h2{font-size:20px;margin:0 0 22px}.pair{display:grid;grid-template-columns:1fr 1fr;gap:22px;max-width:760px;margin:auto}.pair figure{margin:0}.pair svg,.pair img{display:block;width:100%;height:auto;border-radius:18px;overflow:hidden;background:#f7faf9;border:1px solid #e0e9e5}.pair figcaption{text-align:center;font-size:13px;color:#56726c;margin-bottom:12px}.comparison>a{display:block;margin:18px auto 0;width:max-content;font-size:12px}a{color:#078887;text-decoration:none}details{padding:18px;background:#fff;border-radius:14px;margin:14px 0}summary{cursor:pointer;font-weight:600}.shots{display:grid;grid-template-columns:repeat(auto-fit,minmax(130px,1fr));gap:16px;margin-top:18px}.shots img{width:100%;max-height:350px;object-fit:contain;background:#f5faf8}.shots a{text-align:center;font-size:12px}.shots span{display:block;margin-top:8px}.note{padding:18px;border-left:3px solid #e4a847;background:#fff8eb;margin:20px 0;font-size:13px}.hidden{display:none}@media(max-width:600px){header{padding:30px 22px}h1{font-size:24px}main{padding:16px 10px}.comparison{padding:12px}.pair{gap:10px}.pair figcaption{font-size:11px}}</style>
<header><div class="tag">CAMPUS / V3 REFERENCE REVIEW</div><h1>原稿与原生界面，逐页对照</h1><p>直接复用原图中的装饰区域，静态品牌横幅保留原稿字样；业务文字、布局、按钮、输入和状态由 Jetpack Compose 渲染。右侧为未经修饰的 Android 原始截图。</p><p>原稿比例截图使用固定的本地预览数据；真实登录模式显示实际账号、图片与业务记录。系统状态栏由 Android 绘制。</p></header>
<div class="controls"><label>页面 <select id="page"><option value="all">全部页面</option>OPTIONS</select></label><a href="../../design-references-v3/index.html">打开完整原稿</a><a href="verification-summary.json">验证记录</a></div><main>
<div class="note">目标为百分百复刻，目前未标记达到该目标。原稿中的字体／图标细节与真实系统栏仍有差异；头像修改、举报附件和搭子图片缺少完整接口。找回账号使用系统分享，需用户自行发送给管理员。真机尚未连接，当前证据均来自独立模拟器。</div>
COMPARISONS
<h2>屏幕适配实拍</h2><p>STATS。各配置测试后恢复模拟器显示与字体参数。</p>
ADAPTIVE
<p>截图仅包含本地样例数据；未向后台发布、发消息或更改真实账号。<a href="../../UI原稿复刻与验收_V1.3.2.md">详细验收说明</a></p></main>
<script>document.getElementById('page').addEventListener('change',e=>document.querySelectorAll('.comparison').forEach(s=>s.classList.toggle('hidden',e.target.value!=='all'&&s.id!==e.target.value)));</script></html>'''
body = body.replace('OPTIONS', options).replace('COMPARISONS',''.join(sections)).replace('STATS',f'{len(summary)} 组配置，共 {sum(p["count"] for p in summary)} 组页面检查；{len(interaction)} 项交互检查').replace('ADAPTIVE',''.join(adaptive))
(OUT/'index.html').write_text(body,encoding='utf-8')
print(f'Gallery: {len(PAGES)} comparisons; {sum(p["count"] for p in summary)} layouts; {len(interaction)} interactions')
