"""V3 original / previous native build / current native build, with zoomable details."""
import ast,json,hashlib,re,html
from pathlib import Path
spec={node.targets[0].id:ast.literal_eval(node.value)
    for node in ast.parse(Path('scripts/build-ui-replica-gallery.py').read_text(encoding='utf-8')).body
    if isinstance(node,ast.Assign) and isinstance(node.targets[0],ast.Name) and node.targets[0].id in {'PAGES','BOARDS','PROFILES'}}
out=Path('docs/runtime-screenshots/ui-v3-geometry');out.mkdir(exist_ok=True)
pages,boards=spec['PAGES'],spec['BOARDS']
profiles=[]
for key,label in spec['PROFILES'].items():
    file=out/key/'results.json'
    if file.exists():
        data=json.loads(file.read_text(encoding='utf-8'))
        profiles.append({'profile':key,'label':label,'display':data['display'],'count':len(data['results'])})
checks=out/'interactions/results.json'
interactions=json.loads(checks.read_text(encoding='utf-8')) if checks.exists() else []
sections=[]
for key,label,board,rect in pages:
    if not (out/'reference'/f'{key}.png').exists():continue
    x,y,w,h=rect
    svg=f'<svg viewBox="{x} {y} {w} {h}" role="img" aria-label="{label}原稿"><image href="../../design-references-v3/{boards[board-1]}" width="1672" height="941"/></svg>'
    before=f'../ui-v3-details/reference/{key}.png'
    sections.append(f'<section id="{key}"><h2>{label}</h2><div class="pair"><figure><figcaption>V3 原稿</figcaption><div class="viewport">{svg}</div></figure><figure><figcaption>1.3.3 · 修改前</figcaption><div class="viewport"><img src="{before}" alt="{label}修改前" loading="lazy"></div></figure><figure><figcaption>1.3.4 · 当前原生实拍</figcaption><div class="viewport"><img src="reference/{key}.png" alt="{label}当前实拍" loading="lazy"></div><a href="reference/{key}.png" target="_blank">打开原始截图</a></figure></div></section>')
adaptive=[]
for p in profiles:
    if p['profile']=='reference':continue
    data=json.loads((out/p['profile']/'results.json').read_text(encoding='utf-8'))
    imgs=''.join(f'<a href="{p["profile"]}/{r["route"]}.png" target="_blank"><img loading="lazy" src="{p["profile"]}/{r["route"]}.png" alt="{r["route"]}">{r["route"]}</a>' for r in data['results'])
    adaptive.append(f'<details><summary>{p["label"]} · {p["count"]} 页</summary><div class="adaptive">{imgs}</div></details>')
iconfile=Path('app/src/main/java/com/xiaoban/campus/ui/ReferenceIcons.kt')
names=re.findall(r'val (\w+) = ',iconfile.read_text(encoding='utf-8'))
icon_source=iconfile.read_text(encoding='utf-8')
icon_cards=[]
for name,mode,body in re.findall(r'    val (\w+) = (outline|solid)\("Reference\.[^"]+", (.*)\)',icon_source):
    width=re.search(r'width = ([\d.]+)f',body)
    attrs='fill="currentColor" fill-rule="evenodd"' if mode=='solid' else f'fill="none" stroke="currentColor" stroke-width="{width[1] if width else "1.65"}" stroke-linecap="round" stroke-linejoin="round"'
    paths=''.join(f'<path d="{html.escape(path,quote=True)}" {attrs}/>' for path in re.findall(r'"([^"]+)"',body))
    icon_cards.append(f'<figure><svg viewBox="0 0 24 24" aria-label="{name}">{paths}</svg><figcaption>{name}</figcaption></figure>')
half=re.search(r'val StarHalf =.*?\.build\(\)',icon_source,re.S)[0]
half_paths=re.findall(r'addPathNodes\("([^"]+)"\)',half)
icon_cards.append('<figure><svg viewBox="0 0 24 24" aria-label="StarHalf">'+f'<path d="{half_paths[0]}" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linejoin="round"/><path d="{half_paths[1]}" fill="currentColor"/></svg><figcaption>StarHalf</figcaption></figure>')
assert len(icon_cards)==len(names)
atlas='''<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>校伴原生矢量轮廓</title><style>body{max-width:1040px;margin:40px auto;padding:24px;background:#f6faf8;color:#075a68;font-family:system-ui}main{display:grid;grid-template-columns:repeat(auto-fit,minmax(130px,1fr));gap:16px}figure{margin:0;padding:24px 8px;text-align:center;background:white;border-radius:14px}svg{width:48px;height:48px}figcaption{margin-top:16px;font-size:12px;color:#607080}p{line-height:1.8}a{color:#098a88}</style><h1>本轮原生矢量轮廓</h1><p>从实际 Kotlin 路径直接生成，检查圆端点、圆连接、填充与空心轮廓。24 单位视口，放大 2 倍展示；实际 App 根据所在位置调整尺寸与颜色。<a href="index.html">返回原稿与截图对照</a></p><main>CARDS</main></html>'''.replace('CARDS',''.join(icon_cards))
(out/'icon-outlines.html').write_text(atlas,encoding='utf-8')
summary={'version':'1.3.4','version_code':12,'layout_checks':sum(p['count'] for p in profiles),'profiles':profiles,'interaction_checks':interactions,'icons':names,'font':json.loads(Path('app/src/main/assets/licenses/font-source.json').read_text(encoding='utf-8')),'physical_phone':'Not connected','pixel_fidelity':'Manual comparison; no certified pixel identity or invented similarity score.'}
apk=Path('release/Campus-v1.3.4-debug.apk')
if apk.exists():summary.update(apk=str(apk),apk_sha256=hashlib.sha256(apk.read_bytes()).hexdigest().upper(),apk_bytes=apk.stat().st_size)
lint=out/'lint-results-debug.txt'
if lint.exists():
    result=re.search(r'\d+ errors, \d+ warnings',lint.read_text(encoding='utf-8'))
    if result:summary['lint']=result.group()
summary['screenshots']=len(list(out.rglob('*.png')))
(out/'verification-summary.json').write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding='utf-8')
options=''.join(f'<option value="{p[0]}">{p[1]}</option>' for p in pages)
page='''<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>校伴 1.3.4 · 字体、图标与细节</title>
<style>*{box-sizing:border-box}body{margin:0;background:#f6faf8;color:#132b40;font-family:system-ui,"Microsoft YaHei",sans-serif}header{padding:40px max(24px,calc((100vw - 1060px)/2));background:#e4f3ed}h1{margin:0 0 12px;font-size:30px}p{line-height:1.8;color:#607586;font-size:14px}a{color:#098a88;text-decoration:none}.controls{position:sticky;top:0;z-index:2;display:flex;gap:18px;flex-wrap:wrap;align-items:center;justify-content:center;background:white;border-bottom:1px solid #dfe9e4;padding:14px}select{padding:8px;border:1px solid #c5d8d2;border-radius:7px}main{max-width:1100px;margin:auto;padding:24px}section{background:white;border-radius:16px;padding:20px;margin-bottom:24px}h2{font-size:19px;margin:0 0 18px}.pair{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:18px;align-items:start}figure{margin:0}figcaption{text-align:center;color:#69818d;font-size:12px;margin-bottom:10px}.viewport{overflow:auto;border-radius:14px;border:1px solid #e1e9e5;scrollbar-width:thin;max-height:900px}.viewport>img,.viewport>svg{display:block;width:calc(100% * var(--zoom,1));height:auto;max-width:none}figure>a{display:block;font-size:12px;margin-top:9px;text-align:center}details{background:white;padding:16px;border-radius:12px;margin:12px 0}.adaptive{display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:16px;margin-top:16px}.adaptive img{display:block;width:100%;max-height:350px;object-fit:contain}.adaptive a{text-align:center;font-size:12px}.note{padding:16px;background:#fff5df;border-radius:12px;font-size:13px;line-height:1.8;margin-bottom:24px}.hide{display:none}@media(max-width:700px){h1{font-size:24px}main{padding:10px}section{padding:12px;overflow:auto}.pair{min-width:700px;gap:10px}header{padding:24px}}</style>
<header><h1>位置与尺寸，按原稿测量校准</h1><p>左：V3 原始设计板；中：1.3.3 原生界面；右：1.3.4 本轮实拍。图片未经修饰。放大后可在各列滚动，检查笔画、轮廓和间距。</p><p>本轮按标注字形包围框校准位置与大小，调整首页横幅、发现标题、账号输入、个人统计与消息列表。保留上一版字体与矢量轮廓。</p></header>
<div class="controls"><label>页面 <select id="page"><option value="all">全部</option>OPTIONS</select></label><label>放大 <input id="zoom" type="range" min="1" max="3" step=".25" value="1"><output id="scale">1×</output></label><a href="icon-outlines.html">53 个矢量轮廓</a><a href="geometry-measurements.json">位置尺寸测量</a><a href="verification-summary.json">验证证据</a><a href="../../UI位置尺寸校准_V1.3.4.md">改动与验收</a></div>
<main><div class="note">字体是按现有 PNG 风格选择并固定的候选字体；原稿没有附字体名称、源矢量或可编辑规格，因此不声称确认了原稿字体。系统状态栏与真实业务数据会随设备变化。百分百仍为目标，不能把构建或布局检查写成像素验收。当前未连接物理手机。</div>SECTIONS<h2>多尺寸与大字体</h2><p>CHECKS 组页面检查，INTERACTIONS 项交互检查；同一版 APK。点击查看原始截图。</p>ADAPTIVE</main>
<script>document.getElementById('page').onchange=e=>document.querySelectorAll('section').forEach(s=>s.classList.toggle('hide',e.target.value!=='all'&&s.id!==e.target.value));document.getElementById('zoom').oninput=e=>{document.documentElement.style.setProperty('--zoom',e.target.value);document.getElementById('scale').value=e.target.value+'×'};</script></html>'''
measure=out/'geometry-measurements.json'
if measure.exists():
    metrics=json.loads(measure.read_text(encoding='utf-8'))
    labels={'brand':'首页品牌','greeting':'问候','search':'搜索文字','banner':'横幅标题','quick-title':'入口标题','section':'校园动态','title':'发现标题','name':'个人昵称','rating':'合作评价'}
    cells=''.join('<tr><td>'+labels[r['anchor']]+'</td><td>'+', '.join(f'{v:+.2f}' for v in r['before_delta_dp'])+'</td><td>'+', '.join(f'{v:+.2f}' for v in r['after_delta_dp'])+'</td></tr>' for r in metrics['anchors'])
    table='<details><summary>9 处文字的位置与尺寸测量</summary><p>单位 dp，依次为 x、y、宽、高与原稿的差值。y 扣除各自状态栏。仅代表所标注文字，不是全 App 还原率。</p><table style="width:100%;font-size:13px;text-align:left;border-spacing:8px"><tr><th>位置</th><th>1.3.3 差值</th><th>1.3.4 差值</th></tr>'+cells+'</table></details>'
    page=page.replace('SECTIONS',table+'SECTIONS')
for a,b in {'OPTIONS':options,'SECTIONS':''.join(sections),'ADAPTIVE':''.join(adaptive),'ICONCOUNT':str(len(names)),'CHECKS':str(summary['layout_checks']),'INTERACTIONS':str(len(interactions))}.items():page=page.replace(a,b)
(out/'index.html').write_text(page,encoding='utf-8')
print('Gallery:',len(sections),'pages;',summary['layout_checks'],'layout checks;',len(interactions),'interactions;',len(names),'icons')
