"""Readiness, local-only listeners (checked separately), CORS and dev-console checks.

Run only against the script-owned local demo. The optional rate check consumes
the localhost login quota for 60 seconds; it never registers or edits students.
"""
import argparse
import requests

parser = argparse.ArgumentParser()
parser.add_argument('--rate-limit', action='store_true')
args = parser.parse_args()
base = 'http://127.0.0.1:8080'
checks = 0


def check(label, condition):
    global checks
    assert condition, label
    checks += 1
    print('PASS', label, flush=True)


response = requests.get(base + '/app/v1/status', timeout=10)
envelope = response.json()
check('campus readiness and dependencies', response.status_code == 200 and envelope['code'] == 0
      and envelope['data'] == {'service': 'campus-api', 'apiVersion': 'v1', 'database': 'UP', 'redis': 'UP'})
check('readiness is not cached', response.headers.get('Cache-Control') == 'no-store')
response = requests.get(base + '/app/v1/status', headers={'Origin': 'http://127.0.0.1:8081'}, timeout=10)
check('local admin origin allowed', response.headers.get('Access-Control-Allow-Origin') == 'http://127.0.0.1:8081')
response = requests.get(base + '/app/v1/status', headers={'Origin': 'https://example.invalid'}, timeout=10)
check('other browser origin denied', response.status_code == 403 and 'Access-Control-Allow-Origin' not in response.headers)
for path in ['/v3/api-docs', '/swagger-ui/index.html', '/druid/index.html']:
    response = requests.get(base + path, timeout=10)
    # RuoYi's existing global handler wraps missing static resources as HTTP 200/code 500.
    missing = response.status_code == 404
    if not missing and response.headers.get('Content-Type', '').startswith('application/json'):
        error = response.json()
        missing = error.get('code') == 500 and error.get('msg', '').startswith('No static resource ')
    check('development console unavailable: ' + path, missing)
response = requests.get('http://127.0.0.1:8081/', timeout=10)
check('admin preview reachable', response.status_code == 200 and '<html' in response.text.lower())
response = requests.get('http://127.0.0.1:8081/prod-api/captchaImage', timeout=10)
check('admin API proxy reachable', response.status_code == 200 and response.json().get('code') == 200)
if args.rate_limit:
    # Invalid account/password only; does not authenticate even if the number exists.
    codes = []
    for _ in range(31):
        response = requests.post(base + '/app/v1/auth/login',
                                 json={'schoolId': 0, 'mobile': '10000000000', 'password': 'invalid-test-password'}, timeout=10)
        codes.append(response.json())
    check('login rate limit enforced', codes[-1].get('code') == 40000 and '频繁' in codes[-1].get('message', ''))
print('TOTAL', checks, 'checks passed', flush=True)
