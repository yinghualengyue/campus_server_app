"""Install the App version menu after MySQL is started; existing role grants stay unchanged."""
from pathlib import Path
import runpy,argparse

root=Path(__file__).resolve().parents[1]
helpers=runpy.run_path(str(root/'scripts/backup-local.py'))
parser=argparse.ArgumentParser();parser.add_argument('--backend-root',type=Path,default=helpers['BACKEND']);args=parser.parse_args()
helpers['connection'].__globals__['BACKEND']=args.backend_root
config,schema=helpers['connection']()
conn=helpers['pymysql'].connect(**config,database=schema)
try:
 with conn.cursor() as c:
  c.execute('SELECT path,component,perms FROM sys_menu WHERE menu_id=2255')
  existing=c.fetchone()
  if existing and existing!=('app-releases','campus/appReleases/index','campus:release:manage'):
   raise RuntimeError('Menu 2255 is already used; no existing menu or role grant was changed')
  c.execute('SELECT COUNT(*) FROM sys_menu WHERE menu_id=2200')
  if c.fetchone()[0]!=1:raise RuntimeError('Campus parent menu does not exist')
  sql=(args.backend_root/'sql/campus_v22_app_updates.sql').read_text(encoding='utf-8-sig')
  c.execute(sql)
 print('App update menu installed; re-login as platform super administrator to refresh menus')
finally:conn.close()
