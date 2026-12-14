'use strict';
const PREFIX='mtg-katzen-pwa-',CACHE=PREFIX+'v3.1.0';
const FILES=['./','./index.html','./manifest.webmanifest','./pwa.js','./icon-192.png','./icon-512.png'];
self.addEventListener('install',event=>event.waitUntil(caches.open(CACHE).then(cache=>cache.addAll(FILES)).then(()=>self.skipWaiting())));
self.addEventListener('activate',event=>event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k.startsWith(PREFIX)&&k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',event=>{
 const req=event.request,u=new URL(req.url);if(req.method!=='GET'||u.origin!==self.location.origin||!u.href.startsWith(self.registration.scope))return;
 if(req.mode==='navigate'){event.respondWith(fetch(req).then(r=>{if(!r.ok)throw Error('Navigation fehlgeschlagen');return r}).catch(()=>caches.open(CACHE).then(c=>c.match('./index.html'))));return;}
 const known=FILES.some(f=>new URL(f,self.registration.scope).href===u.href);if(known)event.respondWith(caches.open(CACHE).then(c=>c.match(req).then(r=>r||fetch(req))));
});
