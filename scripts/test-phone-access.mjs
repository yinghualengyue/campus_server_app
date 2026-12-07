import test from 'node:test';
import assert from 'node:assert/strict';
import {generateKeyPairSync,createHash} from 'node:crypto';
import {EventEmitter} from 'node:events';
import {mkdtempSync,mkdirSync,writeFileSync,rmSync} from 'node:fs';
import path from 'node:path';
import {signedProof,verifyProof,wifiInterface,physicalDevices,ensureUsb,startAccess} from './phone-access.mjs';
import {createGateway} from './app-wifi-gateway.mjs';
function identity(){const keys=generateKeyPairSync('ec',{namedCurve:'prime256v1'});const publicKey=keys.publicKey.export({type:'spki',format:'der'}).toString('base64');return {publicKey,privateKey:keys.privateKey,id:createHash('sha256').update(Buffer.from(publicKey,'base64')).digest('hex')};}
const nonce='a'.repeat(32);
test('proof rejects another computer, changed bytes and replayed nonce',()=>{
  const id=identity(),proof=signedProof(id,nonce);
  assert.ok(verifyProof(proof,id.publicKey,nonce));
  assert.ok(!verifyProof(proof,identity().publicKey,nonce));
  assert.ok(!verifyProof(proof,id.publicKey,'b'.repeat(32)));
  assert.ok(!verifyProof({...proof,payload:Buffer.from('changed').toString('base64')},id.publicKey,nonce));
  assert.throws(()=>signedProof(id,'not-a-nonce'));
});
test('Wi-Fi selection follows IP and excludes virtual/public/unavailable adapters',()=>{
  const item=(address,cidr)=>({address,cidr,family:'IPv4',internal:false});
  const result=wifiInterface({WLAN:[item('192.168.52.163','192.168.52.163/24')],Virtual:[item('10.1.1.1','10.1.1.1/8')]});
  assert.deepEqual(result,{address:'192.168.52.163',prefix:24,network:'192.168.52.0'});
  assert.equal(wifiInterface({WLAN:[item('8.8.8.8','8.8.8.8/24')]}),null);
  assert.equal(wifiInterface({Virtual:[item('10.1.1.1','10.1.1.1/8')]}),null);
});
test('only authorized physical device serials are selected',()=>{
  assert.deepEqual(physicalDevices('List of devices attached\nphone_1 device product:x\nemulator-5556 device\n192.168.1.2:5555 device\nadb-xx._adb-tls-connect._tcp device\nphone2 unauthorized\nphone3 offline\n'),['phone_1']);
});
test('USB hotplug creates a missing mapping, reconnect restores it, conflict and unrelated mappings stay intact',async()=>{
  const calls=[];let mapping='';let devices='phone1 device\n';
  const run=async(_file,args)=>{calls.push(args);if(args[0]==='devices')return {stdout:devices};if(args.includes('--list'))return {stdout:mapping};if(args.includes('--no-rebind')){mapping='phone1 tcp:8082 tcp:8082\n';return {stdout:''};}throw Error('Unexpected command');};
  const owned={};await ensureUsb('fake-adb',owned,run);assert.equal(owned.phone1.owned,true);
  assert.equal(calls.filter(a=>a.includes('--no-rebind')).length,1);
  await ensureUsb('fake-adb',owned,run);assert.equal(calls.filter(a=>a.includes('--no-rebind')).length,1);
  mapping='';await ensureUsb('fake-adb',owned,run);assert.equal(calls.filter(a=>a.includes('--no-rebind')).length,2);
  mapping='phone1 tcp:8082 tcp:9999\nphone1 tcp:1234 tcp:1234\n';await ensureUsb('fake-adb',owned,run);
  assert.equal(calls.filter(a=>a.includes('--no-rebind')).length,2);assert.ok(!owned.phone1);
  devices='phone1 unauthorized\n';mapping='';await ensureUsb('fake-adb',owned,run);assert.equal(calls.filter(a=>a.includes('--no-rebind')).length,2);
});
test('pre-existing identical mapping is reused without taking ownership',async()=>{
  const owned={};await ensureUsb('fake',owned,async(_file,args)=>({stdout:args[0]==='devices'?'phone1 device\n':'phone1 tcp:8082 tcp:8082\n'}));
  assert.deepEqual(owned,{});
});
test('loopback student gateway provides signed discovery but does not expose administration',async()=>{
  const id=identity();const server=createGateway({address:'127.0.0.1',port:0,network:'127.0.0.0',prefix:8,backendPort:65432,localOnly:true,identity:n=>signedProof(id,n)});
  await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
  try {
    const base=`http://127.0.0.1:${server.address().port}`;
    const response=await fetch(`${base}/app/v1/connection?nonce=${nonce}`);assert.equal(response.status,200);assert.ok(verifyProof((await response.json()).data,id.publicKey,nonce));
    assert.equal((await fetch(`${base}/app/v1/connection?nonce=invalid`)).status,400);
    assert.equal((await fetch(`${base}/campus/admin/students`)).status,404);
    assert.equal((await fetch(`${base}/login`)).status,404);
    assert.equal((await fetch(`${base}/app/v1/status`)).status,502);
  }finally{server.closeAllConnections();await new Promise(resolve=>server.close(resolve));}
});
test('monitor rebinds after network change and removal without stopping USB or the backend',async()=>{
  const workspace=path.resolve('.runtime');mkdirSync(workspace,{recursive:true});const root=mkdtempSync(path.join(workspace,'auto-connection-test-'));
  mkdirSync(path.join(root,'.runtime'));writeFileSync(path.join(root,'.runtime/local-processes.json'),'[]');
  let current='192.168.52.163';const servers=[];
  class Server extends EventEmitter {listening=false;close(){this.listening=false;}closeIdleConnections(){}listen(port,address,callback){this.port=port;this.address=address;this.listening=true;callback?.();return this;}}
  class Udp extends EventEmitter {bind(){this.emit('listening');}close(){}send(){}}
  let access;
  try {
    access=await startAccess({root,backendPort:8083,adb:'fake',interfaces:()=>current?{WLAN:[{address:current,cidr:current+'/24',family:'IPv4',internal:false}]}:{},run:async()=>({stdout:''}),gatewayFactory:()=>{const s=new Server();servers.push(s);return s;},udpFactory:()=>new Udp()});
    assert.equal(servers[0].address,'127.0.0.1');assert.equal(servers[1].address,current);
    current='10.17.37.163';await access.tick();assert.equal(servers[1].listening,false);assert.equal(servers[2].address,current);assert.equal(servers[0].listening,true);
    current=null;await access.tick();assert.equal(servers[2].listening,false);assert.equal(servers[0].listening,true);
    current='192.168.52.163';await access.tick();assert.equal(servers[3].address,current);
  }finally{
    await access?.close();const target=path.resolve(root);assert.ok(target.startsWith(workspace+path.sep)&&path.basename(target).startsWith('auto-connection-test-'));rmSync(target,{recursive:true,force:true});
  }
});
