"""Visual regression on an emulator only. Keeps real account data untouched.

Run after assembleDebug/install: python scripts/check-ui-layout.py --profile phone
Profiles change emulator display/font settings temporarily and restore them afterwards.
"""
import argparse
import json
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ADB = Path('E:/Android/SDK/platform-tools/adb.exe')
OUT = Path('docs/runtime-screenshots/ui-v3')
PROFILES = {
    'reference': ('1080x2796', '480', '1.0'),
    'phone': ('1080x2400', '440', '1.0'),
    'short': ('1080x1920', '480', '1.0'),
    'narrow-large': ('960x1920', '480', '1.3'),
    'phone-large': ('1080x2400', '440', '1.5'),
    'landscape': ('1600x900', '320', '1.0'),
    'tablet': ('1600x2560', '320', '1.0'),
}
BASE_ROUTES = ['auth', 'register', 'home', 'discover', 'publish', 'messages', 'messages-empty', 'profile', 'post-composer',
    'activity-composer', 'help-composer', 'post-detail', 'activity-detail', 'help-detail',
    'identity', 'points', 'settings', 'safety', 'review', 'activity-manage', 'chat', 'my-content', 'recovery', 'search', 'publish-result', 'help-progress', 'activity-owner', 'help-owner']
ADAPTIVE_ROUTES = ['auth', 'register', 'home', 'publish', 'profile', 'activity-composer', 'help-composer', 'help-detail', 'chat', 'review', 'settings', 'search', 'discover', 'activity-manage', 'help-progress', 'messages']

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--output', default='docs/runtime-screenshots/ui-v3-replica')
    parser.add_argument('--serial', default='emulator-5556')
    parser.add_argument('--profile', choices=PROFILES, default='phone')
    parser.add_argument('--routes', nargs='*')
    args = parser.parse_args()
    if not args.serial.startswith('emulator-'):
        raise SystemExit('Display overrides are intentionally limited to emulators.')
    def adb(*parts, binary=False):
        result = subprocess.run([str(ADB), '-s', args.serial, *parts], check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=55)
        return result.stdout if binary else result.stdout.decode('utf-8', errors='replace')
    def override(kind):
        result = adb('shell', 'wm', kind)
        match = re.search(r'Override (?:size|density): (\S+)', result)
        return match.group(1) if match else 'reset'
    old_size, old_density = override('size'), override('density')
    old_font = adb('shell', 'settings', 'get', 'system', 'font_scale').strip()
    output = Path(args.output) / args.profile
    output.mkdir(parents=True, exist_ok=True)
    results = []
    previous_results = json.loads((output/'results.json').read_text(encoding='utf-8-sig')).get('results', []) if args.routes and (output/'results.json').exists() else []
    def tree():
        adb('shell', 'uiautomator', 'dump', '/sdcard/ui-v3-check.xml')
        raw = adb('shell', 'cat', '/sdcard/ui-v3-check.xml')
        return raw, ET.fromstring(raw)
    def capture(name):
        raw, nodes = tree()
        (output / (name+'.xml')).write_text(raw, encoding='utf-8')
        png = adb('exec-out', 'screencap', '-p', binary=True)
        if not png.startswith(b'\x89PNG'):
            raise AssertionError('Invalid screenshot')
        (output / (name+'.png')).write_bytes(png)
        focus = adb('shell', 'dumpsys', 'window')
        focused = next((line for line in focus.splitlines() if 'mCurrentFocus=' in line), '')
        if 'com.xiaoban.campus' not in focused or 'UiPreviewActivity' not in focused:
            raise AssertionError('Preview activity no longer focused; check for a crash or unexpected dialog')
        visible = [n.attrib.get('text') or n.attrib.get('content-desc') for n in nodes.iter('node') if n.attrib.get('package') == 'com.xiaoban.campus' and (n.attrib.get('text') or n.attrib.get('content-desc'))]
        if not visible:
            raise AssertionError('Empty app hierarchy')
        return nodes, visible
    def scroll_to_bottom(nodes):
        scroll = next((n for n in nodes.iter('node') if n.attrib.get('scrollable') == 'true'), None)
        if scroll is None: return
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', scroll.attrib['bounds']))
        x = (x1+x2)//2
        for _ in range(5):
            adb('shell', 'input', 'swipe', str(x), str(y1+(y2-y1)*4//5), str(x), str(y1+(y2-y1)//5), '180')
    try:
        width, density, font = PROFILES[args.profile]
        adb('shell', 'wm', 'size', width)
        adb('shell', 'wm', 'density', density)
        adb('shell', 'settings', 'put', 'system', 'font_scale', font)
        routes = args.routes or (BASE_ROUTES if args.profile in ['phone', 'reference'] else ADAPTIVE_ROUTES)
        for route in routes:
            if args.profile == 'reference':
                height = 2796 if route in ['home','discover','publish','messages','messages-empty','profile'] else 2385 if route in ['auth','register','identity','recovery'] else 2388 if route in ['post-detail','activity-detail','help-detail','search'] else 2511 if route in ['post-composer','activity-composer','help-composer','publish-result'] else 2271 if route in ['activity-manage','help-progress','chat','review'] else 2325
                adb('shell', 'wm', 'size', f'1080x{height}')
            adb('shell', 'am', 'start', '-S', '-W', '-n', 'com.xiaoban.campus/.UiPreviewActivity', '--es', 'route', route, '--ez', 'stress', 'false' if args.profile == 'reference' else 'true')
            time.sleep(.5)
            nodes, visible = capture(route)
            if route in ['auth', 'register', 'publish', 'profile', 'post-composer', 'activity-composer', 'help-composer', 'settings', 'identity', 'safety', 'review', 'activity-detail', 'help-detail', 'activity-owner', 'help-owner', 'recovery', 'recovery-track', 'recovery-reset', 'account-closure', 'account-closure-new', 'account-restricted', 'post-revision','moderation-results','help-receipt','help-evidence','help-cancel']:
                scroll_to_bottom(nodes)
                _, bottom = capture(route+'-bottom')
            else: bottom = []
            required = {'moderation-results':'刷新审核结果','publish-result':'查看审核结果与原因','help-receipt':'提交完成说明与凭证','help-evidence':'提交私有补证','help-cancel':'同意取消并退款','post-revision':'提交修订审核', 'auth': '登录', 'register': '注册并进入校伴', 'post-composer': '提交审核', 'activity-composer': '发布搭子活动', 'help-composer': '发布互助需求', 'settings': '修改密码', 'identity': '提交认证', 'safety': '提交举报', 'review': '提交评价', 'recovery': '获取验证码', 'help-progress': '提交完成', 'activity-manage': '查看签到', 'recovery-track':'验证并继续', 'recovery-reset':'确认重置密码', 'account-closure':'撤回此申请', 'account-closure-new':'申请注销账号', 'account-restricted':'提交账号申诉'}
            action_texts = []
            # A short landscape viewport may show an action only in the middle.
            # Starting from the end, inspect overlapping slices without clicking it.
            if route in required and required[route] not in visible + bottom:
                scroll = next((n for n in nodes.iter('node') if n.attrib.get('scrollable') == 'true'), None)
                if scroll is not None:
                    x1,y1,x2,y2=map(int,re.findall(r'\d+',scroll.attrib['bounds']))
                    for _ in range(8):
                        adb('shell','input','swipe',str((x1+x2)//2),str(y1+(y2-y1)//4),str((x1+x2)//2),str(y1+(y2-y1)*3//4),'180')
                        _, action_texts = capture(route+'-action')
                        if required[route] in action_texts:break
            if route in required and required[route] not in visible + bottom + action_texts:
                raise AssertionError(f'Primary action unreachable: {route}: {required[route]}')
            results.append({'route': route, 'status': 'captured', 'texts': visible, 'bottom_texts': bottom, 'action_texts':action_texts})
            print(f'{args.profile}: {route} captured', flush=True)
        if previous_results:
            updated = {r['route'] for r in results}
            results = [r for r in previous_results if r['route'] not in updated] + results
        (output/'results.json').write_text(json.dumps({'profile': args.profile, 'display': PROFILES[args.profile], 'results': results}, ensure_ascii=False, indent=2), encoding='utf-8')
    finally:
        adb('shell', 'wm', 'size', old_size)
        adb('shell', 'wm', 'density', old_density)
        if old_font == 'null': adb('shell', 'settings', 'delete', 'system', 'font_scale')
        else: adb('shell', 'settings', 'put', 'system', 'font_scale', old_font)
        adb('shell', 'rm', '/sdcard/ui-v3-check.xml')

if __name__ == '__main__': main()

