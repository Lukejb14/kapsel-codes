/* Immer zuerst die neue Version aus dem Netz, ohne Internet die zuletzt geladene */
const C="cocktail-pods";
self.addEventListener("install",e=>{e.waitUntil(caches.open(C).then(c=>c.addAll(__FILES__)));self.skipWaiting()});
self.addEventListener("activate",e=>e.waitUntil(self.clients.claim()));
self.addEventListener("fetch",e=>{
  const r=e.request;
  if(r.method!=="GET"||new URL(r.url).origin!==location.origin) return;
  e.respondWith(fetch(r).then(x=>{if(x.ok){const y=x.clone();e.waitUntil(caches.open(C).then(c=>c.put(r,y)))}return x}).catch(()=>caches.match(r,{ignoreSearch:true}).then(x=>x||Response.error())));
});
