// One managed process owns automatic Wi-Fi rebinding, signed discovery and USB recovery.
import {createGateway,inSubnet} from './app-wifi-gateway.mjs';
import {generateKeyPairSync,createPublicKey,sign,verify,createHash} from 'node:crypto';
import {existsSync,readFileSync,writeFileSync,mkdirSync,renameSync} from 'node:fs';
import path from 'node:path';
import os from 'node:os';
import dgram from 'node:dgram';
import {execFile} from 'node:child_process';
import {promisify} from 'node:util';
import {pathToFileURL} from 'node:url';
const execute=promisify(execFile);
export const HTTP_PORT=8082, DISCOVERY_PORT=42482;
const readJson=(file,fallback)=>{try{return JSON.parse(readFileSync(file,'utf8').replace(/^\uFEFF/,''));}catch{return fallback;}};
export function atomicJson(file,value){writeFileSync(file+'.tmp',JSON.stringify(value,null,2),{mode:0o600});renameSync(file+'.tmp',file);}
export function loadIdentity(root){
  const privateFile=path.join(root,'.runtime/local-connection-key.pem'),publicFile=path.join(root,'config/local-connection.json');
  mkdirSync(path.dirname(privateFile),{recursive:true});mkdirSync(path.dirname(publicFile),{recursive:true});
  if(!existsSync(privateFile)&&!existsSync(publicFile)){
    const keys=generateKeyPairSync('ec',{namedCurve:'prime256v1'});
    writeFileSync(privateFile,keys.privateKey.export({type:'pkcs8',format:'pem'}),{mode:0o600,flag:'wx'});
    atomicJson(publicFile,{protocol:1,publicKey:keys.publicKey.export({type:'spki',format:'der'}).toString('base64')});
  }
  if(!existsSync(privateFile)||!existsSync(publicFile))throw Error('Local connection identity is incomplete; restore its existing key files instead of regenerating.');
  const privateKey=readFileSync(privateFile,'utf8'),publicKey=readJson(publicFile,null)?.publicKey;
  if(createPublicKey(privateKey).export({type:'spki',format:'der'}).toString('base64')!==publicKey)throw Error('Local connection identity mismatch; existing files left unchanged.');
  return {privateKey,publicKey,id:createHash('sha256').update(Buffer.from(publicKey,'base64')).digest('hex')};
}
export function signedProof(identity,nonce,port=HTTP_PORT){
  if(!/^[a-f0-9]{32}$/.test(nonce))throw Error('Invalid discovery nonce');
  const bytes=Buffer.from(JSON.stringify({service:'campus-local-v1',nonce,port,id:identity.id}));
  return {payload:bytes.toString('base64'),signature:sign('sha256',bytes,identity.privateKey).toString('base64')};
}
export function verifyProof(proof,publicKey,nonce){
  try {const bytes=Buffer.from(proof.payload,'base64'),data=JSON.parse(bytes);return data.service==='campus-local-v1'&&data.nonce===nonce&&data.port===HTTP_PORT&&verify('sha256',bytes,createPublicKey({key:Buffer.from(publicKey,'base64'),type:'spki',format:'der'}),Buffer.from(proof.signature,'base64'));}catch{return false;}
}
export function wifiInterface(interfaces,alias='WLAN'){
  const names=Object.keys(interfaces).filter(n=>n===alias || (alias==='auto'&&/wlan|wi-?fi|无线/i.test(n)));
  for(const name of names)for(const item of interfaces[name]||[]){
    const prefix=Number(item.cidr?.split('/')[1]);
    if(item.family!=='IPv4'||item.internal||!Number.isInteger(prefix)||prefix<8||prefix>30)continue;
    const p=item.address.split('.').map(Number);if(!(p[0]===10||p[0]===192&&p[1]===168||p[0]===172&&p[1]>=16&&p[1]<=31))continue;
    const ip=p.reduce((n,v)=>(n*256+v)>>>0,0),mask=(0xffffffff<<(32-prefix))>>>0,base=(ip&mask)>>>0;
    return {address:item.address,prefix,network:[24,16,8,0].map(s=>(base>>>s)&255).join('.')};
  }
  return null;
}
export function physicalDevices(output){return output.split(/\r?\n/).flatMap(line=>{const m=/^([A-Za-z0-9_-]+)\s+device(?:\s|$)/.exec(line);return m&&!m[1].startsWith('emulator-')?[m[1]]:[];});}
export function mappingTarget(output,port=HTTP_PORT){return output.split(/\r?\n/).flatMap(line=>{const m=new RegExp('^\\S+\\s+tcp:'+port+'\\s+(\\S+)$').exec(line);return m?[m[1]]:[];});}
export async function ensureUsb(adb,owned,run=execute){
  const list=await run(adb,['devices'],{timeout:2500,windowsHide:true});
  for(const serial of physicalDevices(list.stdout)){
    try {
      const current=mappingTarget((await run(adb,['-s',serial,'reverse','--list'],{timeout:2500,windowsHide:true})).stdout);
      if(current.length){if(current.length!==1||current[0]!==`tcp:${HTTP_PORT}`)delete owned[serial];continue;}
      await run(adb,['-s',serial,'reverse','--no-rebind',`tcp:${HTTP_PORT}`,`tcp:${HTTP_PORT}`],{timeout:2500,windowsHide:true});
      owned[serial]={phonePort:`tcp:${HTTP_PORT}`,targetPort:`tcp:${HTTP_PORT}`,owned:true};
    }catch{/* A disconnect or a competing mapping never justifies overwriting it. */}
  }
  return owned;
}
export async function startAccess({root,backendPort,adb,interfaces=()=>os.networkInterfaces(),run=execute,gatewayFactory=createGateway,udpFactory=()=>dgram.createSocket('udp4')}){
  const identity=loadIdentity(root),runtime=path.join(root,'.runtime'),mappingFile=path.join(runtime,'auto-phone-mappings.json');
  const proof=nonce=>signedProof(identity,nonce),owned=readJson(mappingFile,{});
  let wifi=null,wifiServer=null,closed=false,busy=false,lastState='',lastUsb=0,udpReady=false;
  const local=gatewayFactory({address:'127.0.0.1',port:HTTP_PORT,network:'127.0.0.0',prefix:8,backendPort,localOnly:true,identity:proof});
  await new Promise((resolve,reject)=>{local.once('error',reject);local.listen(HTTP_PORT,'127.0.0.1',resolve);});
  const udp=udpFactory();
  udp.on('listening',()=>{udpReady=true;});
  udp.on('message',(packet,remote)=>{
    if(!wifi||!wifiServer?.listening||packet.length>256||!inSubnet(remote.address,wifi.network,wifi.prefix))return;
    try {const query=JSON.parse(packet);if(query.service!=='campus-discover-v1'||!/^[a-f0-9]{32}$/.test(query.nonce||''))return;
      udp.send(Buffer.from(JSON.stringify(proof(query.nonce))),remote.port,remote.address,()=>{});
    }catch{}
  });
  udp.on('error',()=>{udpReady=false;console.error('Local discovery unavailable; USB and saved verified addresses remain available.');});
  udp.bind(DISCOVERY_PORT,'0.0.0.0');
  async function tick(){
    if(busy||closed)return;busy=true;
    try {
      if(!existsSync(path.join(runtime,'local-processes.json'))){await close();return;}
      const settings=readJson(path.join(runtime,'wifi-settings.json'),{enabled:true,interfaceAlias:'WLAN'});
      const next=settings.enabled===false?null:wifiInterface(interfaces(),settings.interfaceAlias||'WLAN');
      if(JSON.stringify(next)!==JSON.stringify(wifi)||next&&!wifiServer?.listening){
        wifiServer?.closeIdleConnections();wifiServer?.close();wifiServer=null;wifi=next;
        if(wifi){
          const server=gatewayFactory({...wifi,port:HTTP_PORT,backendPort,identity:proof});wifiServer=server;
          server.on('error',()=>{console.error('Wi-Fi listener unavailable; retrying without touching other processes.');});
          server.listen(HTTP_PORT,wifi.address);
        }
      }
      if(Date.now()-lastUsb>=2000){lastUsb=Date.now();try {await ensureUsb(adb,owned,run);atomicJson(mappingFile,owned);}catch{/* ADB can be absent until a phone is attached. */}}
      const state={backendPort,port:HTTP_PORT,discoveryPort:DISCOVERY_PORT,discoveryReady:udpReady,localReady:local.listening,wifiAddress:wifiServer?.listening?wifi.address:null};
      atomicJson(path.join(runtime,'phone-access-state.json'),state);
      const message=JSON.stringify(state);if(message!==lastState){lastState=message;console.log(message);}
    }finally{busy=false;}
  }
  async function close(){
    if(closed)return;closed=true;clearInterval(timer);udp.close();wifiServer?.close();local.close();
  }
  const timer=setInterval(()=>tick().catch(()=>console.error('Connection monitor is waiting to retry.')),2000);
  await tick();return {close,tick,identity};
}
if(process.argv[1]&&import.meta.url===pathToFileURL(process.argv[1]).href){
  const [root,mode,adb='E:/Android/SDK/platform-tools/adb.exe']=process.argv.slice(2);
  if(mode==='--init'){loadIdentity(root);console.log('Local connection identity ready (private key is not printed).');}
  else {const backendPort=Number(mode);if(!Number.isInteger(backendPort)||backendPort<1024||backendPort>65535||backendPort===HTTP_PORT)throw Error('Invalid backend port');
    const access=await startAccess({root,backendPort,adb});for(const signal of ['SIGINT','SIGTERM'])process.on(signal,()=>access.close().finally(()=>process.exit(0)));
  }
}
