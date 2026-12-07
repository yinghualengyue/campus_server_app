"""Local database/media backup and isolated restore verification. Never overwrites the live schema."""
from pathlib import Path
import argparse,datetime,hashlib,json,re,subprocess,sys,uuid,zipfile

ROOT=Path(__file__).resolve().parents[1]
BACKEND=Path('E:/TRAE项目/ruoyi/ruoyi')
sys.path.insert(0,str(BACKEND/'tools/.venv/Lib/site-packages'))
import pymysql

def digest(path):
 h=hashlib.sha256()
 with path.open('rb') as f:
  for chunk in iter(lambda:f.read(1024*1024),b''):h.update(chunk)
 return h.hexdigest()

def connection():
 text=(BACKEND/'ruoyi-admin/src/main/resources/application-druid.yml').read_text(encoding='utf-8-sig').split('master:',1)[1].split('slave:',1)[0]
 def value(key):return re.search(r'(?m)^[ \t]*'+key+r':[ \t]*([^\r\n]*)',text)[1].strip().strip('"\'')
 host,port,schema=re.search(r'jdbc:mysql://([^:/]+):(\d+)/([^?]+)',value('url')).groups()
 return dict(host=host,port=int(port),user=value('username'),password=value('password'),charset='utf8mb4',autocommit=True),schema

def executables():
 base=Path('E:/MySQL 5.6/mysql-5.6.21-winx64/mysql-5.6.21-winx64/bin')
 for name in ['mysql.exe','mysqldump.exe']:
  if not (base/name).is_file():raise RuntimeError('Configure the installed MySQL client location in this script')
 return base

def private_options(config):
 path=ROOT/'.runtime'/('backup-client-private-'+uuid.uuid4().hex+'.cnf')
 def quote(s):return '"'+str(s).replace('\\','\\\\').replace('"','\\"')+'"'
 path.write_text('[client]\n'+'\n'.join(k+'='+quote(config[k]) for k in ['host','port','user','password'])+'\n',encoding='utf-8')
 return path

def media_roots():
 text=(BACKEND/'ruoyi-admin/src/main/resources/application.yml').read_text(encoding='utf-8-sig')
 profile=re.search(r'(?m)^\s*profile:\s*([^\r\n]+)',text)[1].strip().strip('"\'')
 # Match the deployed Java profile and its two private sibling stores.
 return {'public':Path(profile),'identity-private':Path(profile+'-private'),'help-private':Path(profile+'-help-private'),'app-releases':Path(profile+'-app-releases')}

def backup(directory):
 directory=directory.resolve()
 if directory.exists():raise RuntimeError('Use a new backup directory; existing backups are never replaced')
 directory.mkdir(parents=True)
 cfg,schema=connection();options=private_options(cfg);sql=directory/'database.sql'
 try:
  with sql.open('wb') as output:
   result=subprocess.run([str(executables()/'mysqldump.exe'),'--defaults-file='+str(options),'--single-transaction','--skip-lock-tables','--skip-add-locks','--skip-extended-insert','--skip-triggers','--hex-blob','--default-character-set=utf8mb4',schema],stdout=output,stderr=subprocess.PIPE)
  if result.returncode:raise RuntimeError('Database backup failed; no credentials or SQL response were printed')
 finally:options.unlink(missing_ok=True)
 expected={};tables=[]
 with sql.open('r',encoding='utf-8') as f:
  for line in f:
   m=re.match(r'CREATE TABLE `([^`]+)`',line)
   if m:tables.append(m[1]);expected.setdefault(m[1],0)
   m=re.match(r'INSERT INTO `([^`]+)` VALUES ',line)
   if m:expected[m[1]]=expected.get(m[1],0)+1
 if not tables:raise RuntimeError('Database backup has no table definitions')
 files=[]
 with zipfile.ZipFile(directory/'media.zip','w',compression=zipfile.ZIP_DEFLATED) as z:
  for label,folder in media_roots().items():
   if not folder.exists():continue
   for p in folder.rglob('*'):
    if p.is_symlink():raise RuntimeError('Media backup refuses symbolic links')
    if not p.is_file():continue
    name=label+'/'+p.relative_to(folder).as_posix();sha=digest(p);z.write(p,name);files.append({'path':name,'sha256':sha,'bytes':p.stat().st_size})
 manifest={'format':'campus-local-backup-v1','createdAt':datetime.datetime.now().isoformat(),'databaseSha256':digest(sql),'mediaSha256':digest(directory/'media.zip'),'expectedRows':expected,'tables':tables,'files':files,'containsPrivateUserData':True}
 (directory/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
 print(json.dumps({'backup':str(directory),'tables':len(tables),'mediaFiles':len(files),'verifiedDigests':True},ensure_ascii=False))

def restore_check(directory,keep=False):
 directory=directory.resolve();manifest=json.loads((directory/'manifest.json').read_text(encoding='utf-8'))
 if manifest.get('format')!='campus-local-backup-v1':raise RuntimeError('Unknown backup format')
 sql=directory/'database.sql';archive=directory/'media.zip'
 if digest(sql)!=manifest['databaseSha256'] or digest(archive)!=manifest['mediaSha256']:raise RuntimeError('Backup integrity check failed')
 # The mysql client is bound to a generated isolated schema, and the dump may not redirect it.
 with sql.open('r',encoding='utf-8') as f:
  for line in f:
   if re.match(r'\s*(USE\s|CREATE\s+DATABASE|DROP\s+DATABASE)',line,re.I):raise RuntimeError('Dump contains a database redirection; restore refused')
 config,live=connection();schema='campus_restore_'+uuid.uuid4().hex[:16]
 if not re.fullmatch(r'campus_restore_[a-f0-9]{16}',schema) or schema==live:raise RuntimeError('Invalid isolated target')
 conn=pymysql.connect(**config);options=private_options(config)
 target=(ROOT/'.runtime'/'backup-restore-check'/schema).resolve();allowed=(ROOT/'.runtime'/'backup-restore-check').resolve()
 if not target.is_relative_to(allowed):raise RuntimeError('Invalid media restore target')
 target.mkdir(parents=True,exist_ok=False)
 created=False
 try:
  with conn.cursor() as c:c.execute('CREATE DATABASE `'+schema+'` CHARACTER SET utf8mb4');created=True
  with sql.open('rb') as source:
   result=subprocess.run([str(executables()/'mysql.exe'),'--defaults-file='+str(options),'--default-character-set=utf8mb4','--database='+schema],stdin=source,stdout=subprocess.DEVNULL,stderr=subprocess.PIPE)
  if result.returncode:raise RuntimeError('Isolated SQL import failed; original database was not selected')
  with conn.cursor() as c:
   c.execute('USE `'+schema+'`')
   for table in manifest['tables']:
    if not re.fullmatch(r'[A-Za-z0-9_]+',table):raise RuntimeError('Invalid table name in backup manifest')
    c.execute('SELECT COUNT(*) FROM `'+table+'`')
    if c.fetchone()[0]!=manifest['expectedRows'][table]:raise RuntimeError('Restored row count does not match dump')
  with zipfile.ZipFile(archive) as z:
   for info in z.infolist():
    dest=(target/info.filename).resolve()
    if not dest.is_relative_to(target) or info.is_dir():raise RuntimeError('Unsafe archive member')
    dest.parent.mkdir(parents=True,exist_ok=True)
    with z.open(info) as source,dest.open('wb') as out:
     import shutil
     shutil.copyfileobj(source,out)
  for item in manifest['files']:
   p=(target/item['path']).resolve()
   if not p.is_relative_to(target) or digest(p)!=item['sha256']:raise RuntimeError('Restored media digest mismatch')
  report={'restoredTables':len(manifest['tables']),'rowCountsMatchDump':True,'restoredMedia':len(manifest['files']),'mediaDigestsMatch':True,'liveSchemaUnchanged':True,'isolatedSchemaKept':keep}
  (directory/'restore-verification.json').write_text(json.dumps(report,indent=2),encoding='utf-8');print(json.dumps(report))
 finally:
  options.unlink(missing_ok=True)
  if created and not keep:
   with conn.cursor() as c:c.execute('DROP DATABASE `'+schema+'`')
  conn.close()
  if not keep:
   # Exact task directory was resolved and constrained before creation.
   import shutil
   if target.is_relative_to(allowed) and target.name==schema:shutil.rmtree(target)

if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('mode',choices=['backup','restore-check']);p.add_argument('--directory',type=Path);p.add_argument('--keep-isolated',action='store_true');args=p.parse_args()
 folder=args.directory or ROOT/'backups'/('campus-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S'))
 try:
  if args.mode=='backup':backup(folder)
  else:restore_check(folder,args.keep_isolated)
 except Exception as e:print('FAILED: '+str(e),file=sys.stderr);sys.exit(1)
