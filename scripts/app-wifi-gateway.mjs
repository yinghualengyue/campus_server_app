// Local Wi-Fi access for student APIs and public media. Management stays on loopback.
import http from 'node:http';
import {pathToFileURL} from 'node:url';

const ipv4 = value => { const parts=value.split('.');if(parts.length!==4 || parts.some(n=>!/^\d{1,3}$/.test(n)||Number(n)>255))return null;return parts.reduce((n,p)=>(n*256+Number(p))>>>0,0); };
export function inSubnet(address,network,prefix){
  const ip=ipv4(address.replace(/^::ffff:/,'')),base=ipv4(network);if(ip===null || base===null || !Number.isInteger(prefix)||prefix<8||prefix>30)return false;
  const mask=(0xffffffff << (32-prefix))>>>0;return ((ip&mask)>>>0)===((base&mask)>>>0);
}
export function allowedPath(raw,method){
  if(!raw?.startsWith('/') || raw.startsWith('//') || raw.includes('\\'))return false;
  let path;try {path=decodeURIComponent(new URL(raw,'http://localhost').pathname);}catch{return false;}
  if(path.includes('%') || path.includes('\\') || path.split('/').some(p=>p==='.'||p==='..') || /[\x00-\x1f\x7f]/.test(path))return false;
  if(/^\/app\/v1\/[A-Za-z0-9/_-]+$/.test(path))return true;
  return ['GET','HEAD'].includes(method) && /^\/profile\/(upload|avatars)\/.+/.test(path);
}
export function createGateway({address,port,network,prefix,backendPort=8080,localOnly=false,identity=null}){
  const number=ipv4(address);
  if(number===null || !(localOnly ? address==='127.0.0.1' && network==='127.0.0.0' && prefix===8 : (number>>>24)===10 || (number>>>16)===(192*256+168) || (number>>>20)===(172*16+1)) || !inSubnet(address,network,prefix))throw new Error('Use the selected private IPv4 Wi-Fi subnet');
  const server=http.createServer((req,res)=>{
    if(!inSubnet(req.socket.remoteAddress||'',network,prefix)){res.writeHead(403).end('Local Wi-Fi clients only');return;}
    if(!allowedPath(req.url,req.method)){res.writeHead(404).end('Student API or public media required');return;}
    if(identity && new URL(req.url,'http://localhost').pathname==='/app/v1/connection'){
      const nonce=new URL(req.url,'http://localhost').searchParams.get('nonce');
      if(req.method!=='GET' || !/^[a-f0-9]{32}$/.test(nonce||'')){res.writeHead(400).end();return;}
      res.writeHead(200,{'content-type':'application/json','cache-control':'no-store'}).end(JSON.stringify({code:0,data:identity(nonce)}));return;
    }
    if(Number(req.headers['content-length']||0)>11*1024*1024){res.writeHead(413).end();return;}
    const headers={...req.headers};
    for(const key of ['host','connection','proxy-connection','forwarded','x-forwarded-for','x-forwarded-host','x-forwarded-proto','x-real-ip','proxy-authorization','proxy-authenticate','upgrade'])delete headers[key];
    headers.host=`${address}:${port}`;headers['x-forwarded-for']=req.socket.remoteAddress;headers['x-real-ip']=req.socket.remoteAddress;
    const upstream=http.request({hostname:'127.0.0.1',port:backendPort,method:req.method,path:req.url,headers},response=>{
      const outgoing={...response.headers};delete outgoing.connection;res.writeHead(response.statusCode,outgoing);response.pipe(res);
    });
    upstream.setTimeout(60000,()=>upstream.destroy());
    upstream.on('error',()=>{if(!res.headersSent)res.writeHead(502,{'content-type':'application/json'});res.end('{"code":50301,"message":"Computer backend unavailable"}');});
    let received=0;req.on('data',chunk=>{received+=chunk.length;if(received>11*1024*1024){upstream.destroy();if(!res.headersSent)res.writeHead(413);res.end();req.destroy();}});
    req.on('aborted',()=>upstream.destroy());res.on('close',()=>upstream.destroy());req.pipe(upstream);
  });
  server.headersTimeout=15000;server.requestTimeout=65000;return server;
}
if(process.argv[1] && import.meta.url===pathToFileURL(process.argv[1]).href){
  const [address,portText,network,prefixText,backendPortText='8080']=process.argv.slice(2),port=Number(portText),prefix=Number(prefixText),backendPort=Number(backendPortText);
  if(!Number.isInteger(port)||port<1024||port>65535)throw new Error('Invalid Wi-Fi port');
  if(!Number.isInteger(backendPort)||backendPort<1024||backendPort>65535||backendPort===port)throw new Error('Invalid backend port');
  createGateway({address,port,network,prefix,backendPort}).listen(port,address,()=>console.log(`Campus Wi-Fi student API http://${address}:${port} (subnet /${prefix}); management stays local`));
}
