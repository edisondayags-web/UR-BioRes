(function(){
const el=(t,text,css)=>{const e=document.createElement(t);if(text)e.textContent=text;if(css)e.style.cssText=css;return e};
const btn='padding:10px 16px;margin:8px 8px 0 0;border:0;border-radius:8px;font-weight:700;';
const open=el('button','Review ads',btn+'position:fixed;right:16px;bottom:72px;z-index:98;background:#fe2c55;color:#fff;display:none');
const box=el('div','','position:fixed;inset:0;z-index:100;background:#050505;color:#fff;overflow:auto;padding:24px;display:none');
document.body.append(open,box);
async function load(){
  const db=firebase.firestore();
  const close=el('button','Close',btn);close.onclick=()=>box.style.display='none';
  box.replaceChildren(el('h2','Pending ads'),close);
  try{
    const r=await db.collection('test_ads').where('status','==','pending').get();
    if(r.empty)box.append(el('p','No pending ads.'));
    r.forEach(d=>{
      const a=d.data(),card=el('div','','max-width:420px;margin:20px 0;border-bottom:1px solid #333;padding-bottom:16px');
      const v=el('video','','width:100%;max-height:45vh');v.controls=true;v.playsInline=true;v.src=a.video;
      card.append(v,el('p',(a.name||'No name')+(a.verified?' (verified badge)':'')),el('p',a.text),el('p','Button: '+a.button),el('p','Payment: '+(a.payment||'Not paid')),el('p',a.link,'word-break:break-all;color:#8ab4ff'));
      const act=(label,color,data)=>{const b=el('button',label,btn+'color:#fff;background:'+color);
        b.onclick=async()=>{if(!confirm(label+' this ad?'))return;try{await d.ref.update(data());load()}catch(e){alert(e.message)}};card.append(b)};
      act('Approve','#16a34a',()=>{const t=firebase.firestore.FieldValue.serverTimestamp();return a.approvedAt?{status:'approved'}:{status:'approved',createdAt:t,approvedAt:t}});
      act('Reject','#dc2626',()=>({status:'rejected'}));
      box.append(card);
    });
  }catch(e){box.append(el('p','Failed: '+e.message))}
}
open.onclick=()=>{box.style.display='block';load()};
const wait=setInterval(()=>{
  if(!window.firebase||!firebase.apps.length||!firebase.auth||!firebase.firestore)return;
  clearInterval(wait);
  firebase.auth().onAuthStateChanged(async u=>{
    open.style.display=box.style.display='none';
    if(!u)return;
    const s=await firebase.firestore().doc('test_ads/ad1').get();
    if(s.exists&&s.data().ownerUid===u.uid)open.style.display='block';
  });
},300);
})();
