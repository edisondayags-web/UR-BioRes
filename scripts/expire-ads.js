const admin=require('firebase-admin'),crypto=require('crypto');
admin.initializeApp({credential:admin.credential.cert(JSON.parse(process.env.FIREBASE_SA))});
const {CLOUDINARY_API_KEY:key,CLOUDINARY_API_SECRET:sec,DRY}=process.env;
(async()=>{
  const all=(await admin.firestore().collection('test_ads').get()).docs;
  const cut=Date.now()-30*864e5;
  const old=d=>{const t=d.get('createdAt');return t&&t.toMillis()<cut};
  const keep=new Set(all.filter(d=>!old(d)).map(d=>d.get('video')));
  for(const d of all.filter(old)){
    console.log('EXPIRED',d.id,d.get('name')||'');
    if(DRY==='1')continue;
    const url=d.get('video')||'';
    const m=url.match(/\/nhvjwqme\/video\/upload\/(?:v\d+\/)?(.+)\.\w+$/);
    if(m&&!keep.has(url)){
      const p={invalidate:'true',public_id:decodeURIComponent(m[1]),timestamp:String(Math.floor(Date.now()/1000))};
      const signature=crypto.createHash('sha1').update(Object.entries(p).map(e=>e.join('=')).join('&')+sec).digest('hex');
      const r=await(await fetch('https://api.cloudinary.com/v1_1/nhvjwqme/video/destroy',{method:'POST',body:new URLSearchParams({...p,api_key:key,signature})})).json();
      if(!['ok','not found'].includes(r.result))throw new Error('Cloudinary: '+JSON.stringify(r));
    }
    await d.ref.delete();
  }
  console.log('TOTAL expired:',all.filter(old).length,'of',all.length);
})().catch(e=>{console.error(e.message);process.exit(1)});
