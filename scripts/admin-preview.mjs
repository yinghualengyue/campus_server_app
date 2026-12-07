// Local-only static preview and API reverse proxy. No dependencies, no deployment claims.
import http from 'node:http';
import path from 'node:path';
import fs from 'node:fs';
const root=fs.realpathSync(process.argv[2]);
const port=Number(process.argv[3] || 8081);
const backend=new URL(process.argv[4] || 'http://127.0.0.1:8080');
if(!['127.0.0.1','localhost'].includes(backend.hostname))throw new Error('Preview backend must be local');
const mime={'.html':'text/html; charset=utf-8','.js':'application/javascript','.css':'text/css','.json':'application/json','.png':'image/png','.jpg':'image/jpeg','.svg':'image/svg+xml','.woff':'font/woff','.woff2':'font/woff2','.ico':'image/x-icon'};
http.createServer((req,res)=>{
  let pathname;
  try {pathname=decodeURIComponent(new URL(req.url,'http://localhost').pathname);}catch{res.writeHead(400).end();return;}
  if(pathname==='/prod-api' || pathname.startsWith('/prod-api/') || pathname.startsWith('/profile/')) {
    const target=req.url.startsWith('/prod-api')?req.url.slice(9) || '/':req.url;
    const upstream=http.request({hostname:backend.hostname,port:backend.port || 80,path:target,method:req.method,
      headers:{...req.headers,host:backend.host}},response=>{res.writeHead(response.statusCode,{...response.headers,'cache-control':'no-store'});response.pipe(res);});
    upstream.on('error',()=>{if(!res.headersSent)res.writeHead(502);res.end('Local backend unavailable');});
    req.on('aborted',()=>upstream.destroy());req.pipe(upstream);return;
  }
  if(!['GET','HEAD'].includes(req.method)){res.writeHead(405).end();return;}
  let file=path.resolve(root,'.'+pathname);
  if(file!==root && !file.startsWith(root+path.sep)){res.writeHead(403).end();return;}
  if(!fs.existsSync(file) || fs.statSync(file).isDirectory()) {
    if(path.extname(pathname)){res.writeHead(404).end();return;}
    file=path.join(root,'index.html');
  }
  file=fs.realpathSync(file);
  if(!file.startsWith(root+path.sep)){res.writeHead(403).end();return;}
  res.writeHead(200,{'content-type':mime[path.extname(file)] || 'application/octet-stream','cache-control':'no-cache','x-content-type-options':'nosniff'});
  if(req.method==='HEAD')res.end();else fs.createReadStream(file).on('error',()=>res.destroy()).pipe(res);
}).listen(port,'127.0.0.1',()=>console.log(`Campus admin preview http://127.0.0.1:${port}`));
