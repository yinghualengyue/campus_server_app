"""Read-only UI interactions on the emulator; never submits business forms."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree as ET

ADB = 'E:/Android/SDK/platform-tools/adb.exe'
parser = argparse.ArgumentParser()
parser.add_argument('--serial', default='emulator-5556')
parser.add_argument('--output', default='docs/runtime-screenshots/ui-v3-replica/interactions')
args = parser.parse_args()
SERIAL = args.serial
if not SERIAL.startswith('emulator-'): raise SystemExit('UI interactions are isolated to emulators.')
OUT = Path(args.output)
OUT.mkdir(parents=True, exist_ok=True)

def adb(*args):
    return subprocess.run([ADB, '-s', SERIAL, *args], check=True, stdout=subprocess.PIPE,
                          stderr=subprocess.PIPE, timeout=50).stdout

def tree():
    adb('shell', 'uiautomator', 'dump', '/sdcard/ui-v3-interact.xml')
    return ET.fromstring(adb('shell', 'cat', '/sdcard/ui-v3-interact.xml'))

def tap(node):
    x1, y1, x2, y2 = map(int, re.findall(r'\d+', node.get('bounds')))
    adb('shell', 'input', 'tap', str((x1+x2)//2), str((y1+y2)//2))
    time.sleep(.5)

def seek(text=None, resource=None, desc=None):
    for _ in range(6):
        root = tree()
        node = next((n for n in root.iter('node') if
                    (text is not None and n.get('text') == text) or
                    (resource is not None and n.get('resource-id') == resource) or
                    (desc is not None and n.get('content-desc') == desc)), None)
        if node is not None: return node
        scroll = next((n for n in root.iter('node') if n.get('scrollable') == 'true'), None)
        if scroll is None: break
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', scroll.get('bounds')))
        x = (x1+x2)//2
        adb('shell', 'input', 'swipe', str(x), str(y1+(y2-y1)*3//4), str(x), str(y1+(y2-y1)//4), '180')
    raise AssertionError(f'Control not reachable: {text or resource or desc}')

def nav(label):
    # Profile statistics also say "发布". Select the bottom navigation label.
    nodes=[n for n in tree().iter('node') if n.get('text')==label]
    if not nodes: raise AssertionError(f'Navigation absent: {label}')
    tap(max(nodes,key=lambda n:int(re.findall(r'\d+',n.get('bounds'))[1])))

def capture(name):
    root = tree()
    (OUT/(name+'.xml')).write_bytes(ET.tostring(root, encoding='utf-8'))
    (OUT/(name+'.png')).write_bytes(adb('exec-out', 'screencap', '-p'))
    return root

def launch(route):
    adb('shell', 'am', 'start', '-S', '-W', '-n', 'com.xiaoban.campus/.UiPreviewActivity', '--es', 'route', route)

results = []
old_ime = adb('shell', 'settings', 'get', 'secure', 'show_ime_with_hard_keyboard').decode().strip()
try:
    adb('shell', 'settings', 'put', 'secure', 'show_ime_with_hard_keyboard', '1')
    launch('auth')
    tap(seek(text='还没有账号？  注册'))
    assert seek(text='请再次输入密码') is not None
    root = tree()
    password = [n for n in root.iter('node') if n.get('class') == 'android.widget.EditText'][2]
    tap(password)
    adb('shell', 'input', 'text', 'local-ui-check')
    adb('shell', 'input', 'keyevent', '4')
    tap(seek(desc='显示密码'))
    assert seek(desc='隐藏密码') is not None
    tap(seek(text='注册并进入校伴'))
    assert seek(text='两次输入的密码不一致') is not None
    capture('register-local-validation')
    tap(seek(text='已有账号？  去登录'))
    assert seek(text='登录') is not None
    results.append({'check': 'auth-register-toggle-password-and-local-validation', 'status': 'passed'})
    print('Auth local interactions passed', flush=True)

    launch('activity-composer')
    tap(seek(desc='活动时间'))
    capture('date-picker')
    tap(seek(resource='android:id/button1'))
    assert seek(text='选择开始时间') is not None
    capture('start-time-picker')
    tap(seek(text='下一步'))
    assert seek(text='选择同日结束时间') is not None
    tap(seek(text='完成'))
    root = capture('activity-time-selected')
    dates = [n.get('text') for n in root.iter('node') if re.fullmatch(r'\d{4}-\d{2}-\d{2} \d{2}:\d{2}-\d{2}:\d{2}', n.get('text', ''))]
    assert dates, 'Date/time picker did not emit the existing API format'
    results.append({'check': 'activity-date-time-picker', 'status': 'passed', 'value': dates[0]})
    print('Date/time picker format passed', flush=True)

    tap(seek(text='学习自习'))
    tap(seek(text='运动健身'))
    assert seek(text='运动健身') is not None
    tap(seek(desc='增加'))
    assert seek(text='5') is not None
    capture('activity-category-and-count')
    tap(seek(desc='减少'))
    assert seek(text='4') is not None
    results.append({'check': 'category-selector-and-member-stepper', 'status': 'passed'})
    print('Category and member controls passed', flush=True)

    launch('chat')
    tap(next(n for n in tree().iter('node') if n.get('class') == 'android.widget.EditText'))
    adb('shell', 'input', 'text', 'layout-check')
    root = capture('chat-keyboard')
    ime = adb('shell', 'dumpsys', 'input_method').decode()
    assert 'mInputShown=true' in ime and any(n.get('text') == 'layout-check' for n in root.iter('node'))
    assert any(n.get('content-desc') == '发送' for n in root.iter('node'))
    results.append({'check': 'chat-input-with-keyboard', 'status': 'passed'})
    print('Chat keyboard/input passed', flush=True)
    adb('shell', 'input', 'keyevent', '4')

    launch('settings')
    tap(seek(text='昵称'))
    field=next(n for n in tree().iter('node') if n.get('class')=='android.widget.EditText')
    tap(field);adb('shell','input','text','cancel-check');adb('shell','input','keyevent','4')
    tap(seek(text='取消'))
    assert seek(text='林小满') is not None
    assert not any('cancel-check' in n.get('text','') for n in tree().iter('node'))
    tap(seek(text='修改密码'));tap(seek(text='修改并退出所有登录'))
    assert seek(text='密码至少8位') is not None
    capture('settings-cancel-and-validation');tap(seek(text='取消'))
    results.append({'check':'settings-cancel-keeps-profile-and-local-password-validation','status':'passed'})
    print('Settings cancel/local validation passed',flush=True)

    launch('recovery');tap(seek(text='提交协助申请'))
    assert seek(text='请填写11位手机号并说明问题') is not None
    capture('recovery-local-validation')
    results.append({'check':'recovery-requires-phone-and-description-without-submission','status':'passed'})
    print('Recovery local validation passed',flush=True)

    launch('search')
    field=next(n for n in tree().iter('node') if n.get('class')=='android.widget.EditText')
    tap(field);adb('shell','input','text','no-local-match');adb('shell','input','keyevent','4')
    tap(seek(desc='清除搜索'));tap(seek(text='搭子'))
    assert seek(text='周末羽毛球，来一起挥拍') is not None
    capture('search-filter-and-clear')
    results.append({'check':'search-query-clear-and-business-type-filter','status':'passed'})
    print('Search interactions passed',flush=True)

    launch('activity-manage');tap(seek(text='查看签到'))
    assert seek(text='生成签到码') is not None
    capture('activity-manage-checkin-controls')
    results.append({'check':'activity-management-checkin-tab-without-generating-code','status':'passed'})
    print('Activity management tab passed',flush=True)

    launch('review');tap(seek(desc='3 星'))
    assert seek(text='基本满意') is not None
    tap(seek(text='✓ 沟通及时'))
    assert seek(text='沟通及时') is not None
    capture('review-rating-and-tags')
    results.append({'check':'review-rating-and-tag-selection-without-submission','status':'passed'})
    print('Review rating/tags passed',flush=True)

    launch('post-detail');tap(seek(desc='更多操作'))
    assert seek(text='举报') is not None and seek(text='分享') is not None
    capture('post-detail-more-menu');adb('shell','input','keyevent','4')
    field=next(n for n in tree().iter('node') if n.get('class')=='android.widget.EditText')
    tap(field);adb('shell','input','text','local-styled-comment')
    capture('post-detail-comment-keyboard');adb('shell','input','keyevent','4')
    assert seek(text='local-styled-comment') is not None
    results.append({'check':'post-detail-more-menu-and-unsent-styled-comment','status':'passed'})
    print('Post details menu/comment input passed',flush=True)

    adb('shell', 'am', 'start', '-S', '-W', '-n', 'com.xiaoban.campus/.MainActivity')
    root = tree()
    demo = next((n for n in root.iter('node') if n.get('text') == '演示体验'), None)
    if demo is not None: tap(demo)
    elif any(n.get('text') == '登录' for n in root.iter('node')): tap(seek(text='演示体验'))
    for label, name in [('首页', 'home'), ('发现', 'discover'), ('发布', 'publish'), ('消息', 'messages'), ('我的', 'profile')]:
        nav(label)
        capture('main-'+name)
    nav('发布')
    tap(seek(text='找搭子'))
    assert seek(text='活动标题') is not None
    capture('main-activity-composer')
    tap(seek(desc='返回'))
    nav('首页')
    results.append({'check': 'MainActivity-navigation-and-composer', 'status': 'passed'})
    print('MainActivity navigation passed', flush=True)
    nav('消息');tap(seek(desc='全部业务会话'))
    assert seek(text='业务会话') is not None
    capture('main-all-conversations-from-banner')
    tap(seek(desc='返回'));nav('首页')
    results.append({'check':'all-conversations-entry-relocated-to-message-banner','status':'passed'})
    print('Message banner conversation entry passed',flush=True)
    (OUT/'results.json').write_text(json.dumps(results, ensure_ascii=False, indent=2), encoding='utf-8')
finally:
    if old_ime == 'null': adb('shell', 'settings', 'delete', 'secure', 'show_ime_with_hard_keyboard')
    else: adb('shell', 'settings', 'put', 'secure', 'show_ime_with_hard_keyboard', old_ime)
    adb('shell', 'rm', '/sdcard/ui-v3-interact.xml')
