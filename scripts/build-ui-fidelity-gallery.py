"""Build a local HTML gallery from untouched Android screenshots."""
from pathlib import Path
from html import escape

ROOT = Path('docs/runtime-screenshots/ui-v3-fidelity')
LABELS = {'auth':'登录','register':'注册','home':'首页','discover':'发现','publish':'发布入口',
    'messages':'消息（预览数据）','messages-empty':'消息空状态','profile':'我的',
    'post-composer':'帖子编辑','activity-composer':'发起搭子','help-composer':'发布互助',
    'post-detail':'帖子详情','activity-detail':'搭子详情','help-detail':'互助详情',
    'identity':'校园认证','points':'积分','settings':'设置','safety':'安全与申诉',
    'review':'评价','activity-manage':'活动管理','chat':'会话','my-content':'我的内容'}
PROFILES = {'phone':'手机 · 1080×2400 / 440dpi / 字体1.0',
    'short':'短屏 · 1080×1920 / 480dpi / 字体1.0',
    'narrow-large':'窄屏大字体 · 960×1920 / 480dpi / 字体1.3',
    'phone-large':'手机大字体 · 1080×2400 / 440dpi / 字体1.5',
    'landscape':'横屏 · 1600×900 / 320dpi / 字体1.0',
    'tablet':'平板 · 1600×2560 / 320dpi / 字体1.0',
    'interactions':'真实交互 / MainActivity'}
cards=[]
for profile,label in PROFILES.items():
    for path in sorted((ROOT/profile).glob('*.png')):
        base=path.stem.removesuffix('-bottom')
        title=LABELS.get(base,path.stem)+(' · 滚动到底部' if path.stem.endswith('-bottom') else '')
        cards.append(f'<figure data-profile="{profile}"><a href="{profile}/{path.name}" target="_blank"><img loading="lazy" src="{profile}/{path.name}" alt="{escape(title)}"></a><figcaption>{escape(title)}<small>{escape(label)}</small></figcaption></figure>')
comparison=[]
for name in ['auth','home','discover','publish','profile']:
    comparison.append(f'<article><h3>{LABELS[name]}</h3><div class="pair"><figure><img loading="lazy" src="../ui-v3/phone/{name}.png"><figcaption>1.3.0 · 调整前</figcaption></figure><figure><img loading="lazy" src="phone/{name}.png"><figcaption>1.3.1 · 调整后</figcaption></figure></div></article>')
options=''.join(f'<option value="{k}">{v}</option>' for k,v in PROFILES.items())
html='''<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>校伴 1.3.1 · 实际界面对照</title>
<style>*{box-sizing:border-box}body{margin:0;background:#f6f8f5;color:#172d3b;font:15px/1.6 system-ui,"Microsoft Yahei",sans-serif}header,main{max-width:1440px;margin:auto;padding:24px}h1{font-size:27px;margin:0}p{color:#627882}a{color:#106b65}nav{display:flex;gap:20px;flex-wrap:wrap}select{padding:12px;border:1px solid #d8e4de;border-radius:10px;background:white;font:inherit;max-width:100%}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(240px,1fr));gap:24px;margin-top:24px}figure{margin:0;background:white;border-radius:14px;border:1px solid #e4ebe7;overflow:hidden}figure img{width:100%;height:auto;display:block}figcaption{padding:12px;font-weight:600}small{display:block;font-weight:400;color:#627882}figure[hidden]{display:none}details{margin-top:32px;border-top:1px solid #d8e4de;padding-top:20px}summary{cursor:pointer;font-size:20px;font-weight:600}.compare{display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:24px}.pair{display:grid;grid-template-columns:1fr 1fr;gap:12px}.pair img{max-height:680px;object-fit:contain;background:#f6f8f5}article h3{font-size:17px}section h2{font-size:20px}</style>
<header><h1>校伴 1.3.1 · 实际界面对照</h1><p>图片来自运行中的 Android 界面，保留原始截图。预览页面使用独立样例，不连接后台；“真实交互”中的主页面来自 MainActivity。长昵称、长地点和大字体用于检查适配。点击图片可查看原图。</p><nav><a href="../../design-references-v3/index.html">V3 设计参考</a><a href="../ui-v3/index.html">上一版截图</a><a href="../../UI美化与适配验收_V1.3.1.md">本次验证记录</a><a href="../../任务记忆.md">任务记忆</a></nav></header>
<main><label for="profile">选择设备与字体：</label><select id="profile">OPTIONS</select><section class="grid">CARDS</section><details><summary>查看主要页面改动前后</summary><div class="compare">COMPARE</div></details><p>设计稿中的示例头像、学校名称和消息，实际应用使用真实数据或相应空状态。截图不等于后端业务验收。</p></main>
<script>const select=document.querySelector('#profile');function show(){document.querySelectorAll('[data-profile]').forEach(x=>x.hidden=x.dataset.profile!==select.value)}select.addEventListener('change',show);show();</script></html>'''
ROOT.mkdir(parents=True,exist_ok=True)
(ROOT/'index.html').write_text(html.replace('OPTIONS',options).replace('CARDS',''.join(cards)).replace('COMPARE',''.join(comparison)),encoding='utf-8')
print(f'Gallery saved: {len(cards)} screenshots')
