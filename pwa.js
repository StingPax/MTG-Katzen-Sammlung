'use strict';
(() => {
 const $ = id => document.getElementById(id);
 let promptEvent;
 function connection(){ $('connection').textContent=navigator.onLine?'Online':'Offline · Sammlung verfügbar, sofern geladen'; }
 window.addEventListener('online',connection);window.addEventListener('offline',connection);connection();
 const standalone=()=>window.matchMedia('(display-mode: standalone)').matches||navigator.standalone===true;
 function installed(){ $('install').hidden=true;$('installHint').textContent='Als App installiert.'; }
 if(standalone())installed();
 window.addEventListener('beforeinstallprompt',e=>{e.preventDefault();promptEvent=e;if(!standalone()){$('install').hidden=false;$('installHint').hidden=true}});
 $('install').onclick=async()=>{if(!promptEvent)return;const e=promptEvent;promptEvent=null;$('install').hidden=true;try{await e.prompt();const choice=await e.userChoice;if(choice.outcome!=='accepted')$('installHint').hidden=false}catch(err){$('installHint').hidden=false}};
 window.addEventListener('appinstalled',()=>{$('installHint').hidden=false;installed()});
 if('serviceWorker' in navigator&&window.isSecureContext){navigator.serviceWorker.register('./sw.js').then(()=>navigator.serviceWorker.ready).then(()=>{$('offlineStatus').textContent='App offline bereit'}).catch(()=>{$('offlineStatus').textContent='Offline-Installation fehlgeschlagen'})}else{$('offlineStatus').textContent='HTTPS für Offline-App erforderlich';$('installHint').textContent='Öffne die App über eine HTTPS-Adresse, um sie zu installieren.'}
 $('persist').onclick=async()=>{try{if(!navigator.storage?.persist)throw Error();const granted=await navigator.storage.persisted()||await navigator.storage.persist();$('status').textContent=granted?'Dauerhafter Browserspeicher gewährt. Backups bleiben empfohlen.':'Browser hat dauerhaften Speicher nicht gewährt. Die lokale Speicherung funktioniert weiterhin, kann aber vom Browser bereinigt werden.'}catch(e){$('status').textContent='Speicherschutz nicht verfügbar. Bitte sichere deinen Bestand als Backup.'}};
})();
