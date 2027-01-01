try{sessionStorage.setItem('test_mode','1')}catch(e){}
try{sessionStorage.setItem('test_mode','1')}catch(e){}
(()=>{
const KEY='test_balance';
const get=()=>{try{return +(localStorage.getItem(KEY)||10000)}catch(e){return 10000}};
const fmt=n=>'₱'+n.toLocaleString('en-PH',{minimumFractionDigits:2,maximumFractionDigits:2});
function paint(){
  document.querySelectorAll('.card p.g').forEach(p=>{
    const h=p.nextElementSibling;
    if(p.textContent==='Balance'&&h&&h.textContent!==fmt(get()))h.textContent=fmt(get());
  });
}
new MutationObserver(paint).observe(document.body,{childList:true,subtree:true});
paint();
function open(){
  const m=document.createElement('div');
  m.style.cssText='position:fixed;inset:0;z-index:9999;background:#000c;display:flex;align-items:center;justify-content:center';
  const b='padding:12px;margin:4px;border-radius:10px;border:1px solid #444;background:#1c1c1c;color:#fff';
  m.innerHTML=`<div style="background:#111;color:#fff;padding:20px;border-radius:16px;width:85%;max-width:360px">
  <h2>Add Funds (Test)</h2><p>No real payment will be made.</p>
  ${[500,1000,5000,10000,50000,100000].map(n=>`<button style="${b}" data-v="${n}">₱${n.toLocaleString()}</button>`).join('')}
  <input type="number" placeholder="Custom amount (min ₱200)" style="${b};width:100%;box-sizing:border-box;margin:4px 0">
  <button style="${b}" data-x="add">Add</button><button style="${b}" data-x="reset">Reset</button><button style="${b}" data-x="close">Close</button></div>`;
  const i=m.querySelector('input');
  m.onclick=e=>{
    const {v,x}=e.target.dataset;
    if(v)i.value=v;
    if(x==='add'){
      const n=+i.value;
      if(!(n>=200))return alert('Minimum is ₱200.');
      try{localStorage.setItem(KEY,get()+n)}catch(e){}
    }
    if(x==='reset'){try{localStorage.removeItem(KEY)}catch(e){}}
    if(x){m.remove();paint()}
  };
  document.body.appendChild(m);
}
window.addEventListener('click',e=>{
  if(e.target.closest('[data-a="fund"]')){e.stopPropagation();open()}
},true);
})();
;(()=>{
try{if(location.search.includes('test=1'))sessionStorage.setItem('test_mode','1')}catch(e){}
const on=()=>{try{return sessionStorage.getItem('test_mode')==='1'}catch(e){return false}};
window.addEventListener('click',e=>{
  if(!on()||!e.target.closest('.pub'))return;
  e.stopPropagation();
  const v=k=>document.querySelector('[data-k='+k+']').value;
  const total=(+v('bud')||0)*(v('per')==='day'?+v('days'):1);
  if(!(total>0))return alert('Please enter a budget.');
  if((document.getElementById('adtype')||{}).value==='Top Spot'&&!window.slotDate)return alert('Please pick a Top Spot date.');
  let bal=10000;try{bal=+(localStorage.getItem('test_balance')||10000)}catch(e){}
  const m=document.createElement('div');
  m.style.cssText='position:fixed;inset:0;z-index:9999;background:#000c;display:flex;align-items:center;justify-content:center';
  const b='display:block;width:100%;padding:14px;margin-top:8px;border-radius:12px;border:1px solid #444;background:#1c1c1c;color:#fff';
  m.innerHTML=`<div style="background:#111;color:#fff;padding:20px;border-radius:16px;width:85%;max-width:360px">
  <h2>Checkout (Test)</h2><p>Total: ₱${total.toLocaleString()}</p><p>No real payment. Your ad will not be published.</p>
  <button style="${b}" data-x="one">Pay for this ad only</button>
  <button style="${b}" data-x="bal">Use account balance (₱${bal.toLocaleString()})</button>
  <button style="${b}" data-x="no">Cancel</button></div>`;
  m.onclick=ev=>{
    const x=ev.target.dataset.x;
    if(!x)return;
    if(x==='bal'){
      if(total>bal)return alert('Not enough balance. Please add funds.');
      try{localStorage.setItem('test_balance',bal-total)}catch(e){}
    }
    m.remove();
    if(x!=='no')testPending(total,+v('days'),x==='bal');
  };
  document.body.appendChild(m);
},true);
})();
;(()=>{
try{if(sessionStorage.getItem('test_mode')!=='1')return}catch(e){return}
const t=document.createElement('div');
t.textContent='TEST MODE';
t.style.cssText='position:fixed;left:12px;bottom:12px;z-index:10000;background:#f5b301;color:#000;padding:6px 12px;border-radius:20px;font-weight:700;font-size:12px;pointer-events:none;display:none';
document.body.appendChild(t);
})();
;window.testPending=paid=>{
  const m=document.createElement('div');
  m.style.cssText='position:fixed;inset:0;z-index:9999;background:#000c;display:flex;align-items:center;justify-content:center';
  const b='display:block;width:100%;padding:14px;margin-top:8px;border-radius:12px;border:1px solid #444;background:#1c1c1c;color:#fff';
  m.innerHTML=`<div style="background:#111;color:#fff;padding:20px;border-radius:16px;width:85%;max-width:360px;text-align:center">
  <h2>Waiting for admin approval</h2><p>Your ad was submitted for review. (Test only)</p>
  <button style="${b}" data-x="ok">Approve (Test)</button>
  <button style="${b}" data-x="no">Reject (Test)</button></div>`;
  m.onclick=e=>{
    const x=e.target.dataset.x;
    if(!x)return;
    if(x==='no'&&paid){try{localStorage.setItem('test_balance',+localStorage.getItem('test_balance')+paid)}catch(er){}}
    m.remove();
    alert(x==='ok'?'Ad approved! (Test)':paid?'Ad rejected. Your balance was refunded. (Test)':'Ad rejected. Your payment will be refunded. (Test)');
  };
  document.body.appendChild(m);
};
;(()=>{
const bal=()=>+(localStorage.getItem('test_balance')||10000);
const add=n=>localStorage.setItem('test_balance',Math.round((bal()+n)*100)/100);
const load=()=>JSON.parse(localStorage.getItem('test_camp')||'null');
const save=c=>c?localStorage.setItem('test_camp',JSON.stringify(c)):localStorage.removeItem('test_camp');
const P=n=>'₱'+n.toLocaleString('en-PH',{maximumFractionDigits:2});
let m;
function show(){
  if(m)m.remove();
  const c=load();if(!c)return;
  m=document.createElement('div');
  m.style.cssText='position:fixed;inset:0;z-index:9999;background:#000c;display:flex;align-items:center;justify-content:center';
  const b=(x,t)=>`<button data-x="${x}" style="display:block;width:100%;padding:14px;margin-top:8px;border-radius:12px;border:1px solid #444;background:#1c1c1c;color:#fff">${t}</button>`;
  m.innerHTML=`<div style="background:#111;color:#fff;padding:20px;border-radius:16px;width:85%;max-width:360px;text-align:center">
  <h2>${c.live?'Ad running':'Waiting for admin approval'}</h2>
  <p>Type: ${c.type||'In-Feed'}${c.date?'<br>Date: '+c.date:''}<br>Budget: ${P(c.total)}<br>Spent: ${P(c.spent)} (day ${c.day} of ${c.days})<br>Balance: ${P(bal())}</p>
  ${c.live?b('day','Run 1 day (Test)')+b('stop','Stop ad'):b('ok','Approve (Test)')+b('no','Reject (Test)')}${b('hide','Close')}</div>`;
  m.onclick=e=>{
    const x=e.target.dataset.x;if(!x)return;
    if(x==='hide')return m.remove();
    if(x==='no'&&c.date)window.freeSlot(c.date);
    if(x==='ok')c.live=true;
    if(x==='day'){c.day++;c.spent=Math.round(c.total*c.day/c.days*100)/100}
    if(x==='no'||x==='stop'||c.day>=c.days){
      const back=c.total-c.spent;
      if(c.fromBal||x==='stop')add(back);
      save(null);m.remove();
      return alert(x==='no'?(c.fromBal?'Rejected. Balance refunded.':'Rejected. Your payment will be refunded.'):'Ad finished. '+(back>0?P(back)+' returned to your balance.':'Budget fully used.'));
    }
    save(c);show();
  };
  document.body.appendChild(m);
}
window.testPending=(total,days,fromBal)=>{save({date:window.slotDate,type:(document.getElementById('adtype')||{}).value||'In-Feed',total,days,fromBal,spent:0,day:0,live:false});show()};
if(sessionStorage.getItem('test_mode')==='1'){
  const t=document.createElement('button');
  t.textContent='My test ad';
  t.style.cssText='position:fixed;left:12px;bottom:52px;z-index:9998;background:#fff;color:#000;border:0;border-radius:20px;padding:8px 14px;font-weight:700';
  t.onclick=()=>load()?show():alert('No test ad yet.');
  document.body.appendChild(t);
}
})();
;(()=>{
if(sessionStorage.getItem('test_mode')!=='1')return;
const ref=document.querySelector('[data-k=ref]');
if(!ref)return;
const d=document.createElement('div');
d.innerHTML='<div class="l">Ad Type</div><div class="f"><select id="adtype"><option value="In-Feed">In-Feed (shows between posts)</option><option value="Boost Post">Boost Post</option><option value="Top Spot">Top Spot (first ad shown)</option></select></div>';
ref.closest('.f').previousElementSibling.before(d);
})();
;(()=>{
if(sessionStorage.getItem('test_mode')!=='1')return;
const ref=document.querySelector('[data-k=ref]');
if(!ref)return;
const d=document.createElement('div');
d.innerHTML='<div class="l">Ad Type</div><div class="f"><select id="adtype"><option value="In-Feed">In-Feed (shows between posts)</option><option value="Boost Post">Boost Post</option><option value="Top Spot">Top Spot (first ad shown)</option></select></div>';
ref.closest('.f').previousElementSibling.before(d);
})();
;window.addEventListener('click',e=>{
  if(!e.target.closest('.pub')||sessionStorage.getItem('test_mode')==='1')return;
  if(!confirm('This will publish a REAL ad. Continue?'))e.stopPropagation();
},true);

;(()=>{
const sel=document.getElementById('adtype');
if(!sel)return;
const get=()=>JSON.parse(localStorage.getItem('test_booked')||'[]');
const set=a=>localStorage.setItem('test_booked',JSON.stringify(a));
const box=document.createElement('div');
sel.closest('.f').after(box);
const jan=[8,14,19,23,29].map(d=>'January '+d+', 2027');
const feb=Array.from({length:28},(_,i)=>'February '+(i+1)+', 2027');
function draw(){
  window.slotDate='';
  box.innerHTML='';
  if(sel.value!=='Top Spot')return;
  let list=jan.filter(d=>!get().includes(d)),msg=list.length+' slots left this month';
  if(!list.length){list=feb.filter(d=>!get().includes(d));msg='January is fully booked. Next available: '+list[0]}
  box.innerHTML='<p>'+msg+'</p><select style="width:100%;padding:12px;background:#1c1c1c;color:#fff;border-radius:10px"><option value="">Pick a date (24 hours)</option>'+list.map(d=>'<option>'+d+'</option>').join('')+'</select><button type="button" style="margin-top:8px">Reset slots (Test)</button>';
  box.querySelector('select').onchange=e=>window.slotDate=e.target.value;
  box.querySelector('button').onclick=()=>{set([]);draw()};
}
sel.addEventListener('change',draw);
window.freeSlot=d=>{set(get().filter(x=>x!==d));draw()};
const next=window.testPending;
window.testPending=(...a)=>{next(...a);if(window.slotDate){set([...get(),window.slotDate]);draw()}};
draw();
})();
;document.querySelectorAll('#adtype').forEach((s,i)=>{if(i)s.closest('.f').parentElement.remove()});
document.querySelectorAll('button').forEach(b=>{if(b.textContent==='My test ad')b.remove()});
;(()=>{
const s=document.getElementById('adtype');
if(!s||document.getElementById('adprev'))return;
const p=document.createElement('div');
p.id='adprev';
p.innerHTML='<div class="l">Preview</div><div style="position:relative;height:480px;background:#000;border-radius:16px;overflow:hidden;color:#fff"><video muted autoplay loop playsinline style="width:100%;height:100%;object-fit:contain"></video><b data-p="top" style="position:absolute;top:12px;right:14px"></b><div style="position:absolute;left:12px;right:12px;bottom:12px"><b>Your Business</b><div data-p="text"></div><small data-p="tag"></small><button type="button" data-p="cta" style="display:block;width:100%;margin-top:8px;padding:12px;border:0;border-radius:8px;color:#fff"></button></div></div>';
s.closest('.f').parentElement.appendChild(p);
const g=k=>p.querySelector('[data-p='+k+']'),val=c=>(document.querySelector(c)||{}).value||'';
function draw(){
  const t=s.value,src=(document.querySelector('video[src]:not(#adprev video)')||{}).src,v=p.querySelector('video');
  if(src&&v.src!==src)v.src=src;
  g('top').textContent=t==='Top Spot'?'Skip ad':'';
  g('text').textContent=val('.tx')||'Your caption';
  g('tag').textContent=t==='Boost Post'?'Boosted post':'Sponsored';
  g('cta').textContent=val('.bt')||'Learn more';
  g('cta').style.background=t==='Boost Post'?'#2b2b2b':'#fe2c55';
}
g('cta').onclick=()=>alert('Test: this would open '+(val('.ln')||'your link'));
['input','change','loadedmetadata'].forEach(n=>document.addEventListener(n,()=>setTimeout(draw),true));
draw();
})();
;(()=>{
const ref=document.querySelector('[data-k=ref]'),type=document.getElementById('adtype');
if(!ref||!type||document.getElementById('twocol')||innerWidth<900)return;
const C=ref.closest('.f').parentElement,d=type.closest('.f').parentElement;
const L=document.createElement('div'),R=document.createElement('div');
L.id='twocol';
const kids=[...C.children],at=kids.indexOf(d);
if(at<1)return;
L.append(...kids.slice(1,at));
R.append(...kids.slice(at));
C.append(L,R);
Object.entries({display:'grid','grid-template-columns':'minmax(0,1.6fr) minmax(0,1fr)',gap:'0 24px','max-width':'1200px',width:'95%',margin:'0 auto','align-items':'start'}).forEach(([k,v])=>C.style.setProperty(k,v,'important'));
kids[0].style.gridColumn='1/-1';
const prev=document.getElementById('adprev');
if(prev){
  R.prepend(prev);
  Object.assign(prev.lastElementChild.style,{maxWidth:'270px',margin:'0 auto',border:'8px solid #222',borderRadius:'32px'});
}
const sum=document.createElement('div');
sum.style.cssText='border:1px solid #333;border-radius:16px;padding:14px;margin:14px 0';
d.after(sum);
const v=k=>document.querySelector('[data-k='+k+']').value;
const draw=()=>sum.innerHTML='<b>Summary</b>'+[['Ad Type',type.value],['Budget','₱'+(+v('bud')||0)+(v('per')==='day'?' / day':' lifetime')],['Duration',v('days')+' days']].map(([a,b])=>'<p style="display:flex;justify-content:space-between"><span style="opacity:.6">'+a+'</span><span>'+b+'</span></p>').join('');
['input','change'].forEach(n=>document.addEventListener(n,draw,true));
draw();
})();
;(()=>{
const p=document.getElementById('adprev'),s=document.getElementById('adtype');
if(!p||!s||p.querySelector('[data-p=ov]'))return;
const F=p.lastElementChild,abs='position:absolute;';
F.style.fontSize='12px';
F.innerHTML=`<video muted autoplay loop playsinline style="width:100%;height:100%;object-fit:contain"></video>
<b data-p="top" style="${abs}top:10px;right:10px;background:#0009;padding:6px 12px;border-radius:14px;cursor:pointer"></b>
<div style="${abs}right:8px;bottom:135px;text-align:center;line-height:1.3"><div style="width:34px;height:34px;border-radius:50%;background:#333;border:2px solid #fff;margin-bottom:8px"></div>♥<br><small>Like</small><br>💬<br><small>Comment</small><br>➦<br><small>Share</small><br>🔖<br><small>Favorite</small></div>
<div style="${abs}left:10px;right:52px;bottom:52px;text-shadow:0 0 4px #000"><b>Your Business ✔</b><div data-p="text"></div><small data-p="tag"></small><button type="button" data-p="cta" style="display:block;width:100%;margin-top:6px;padding:10px;border:0;border-radius:8px;color:#fff;font-weight:700"></button><div data-p="swipe" style="text-align:center;margin-top:6px;cursor:pointer">︿ Swipe up to skip</div></div>
<div style="${abs}left:8px;right:8px;bottom:6px;display:flex;justify-content:space-between;background:#02081c;border-radius:14px;padding:9px 8px;font-size:8px"><span style="color:#3b8bff">Home</span><span>Chat AI</span><span>Search</span><span>Templates</span><span>Inbox</span><span>Profile</span></div>
<div data-p="ov" style="${abs}inset:0;background:#050b1f;display:none;align-items:center;justify-content:center;text-align:center;font-weight:700;padding:16px"></div>`;
const g=k=>F.querySelector('[data-p='+k+']'),ov=g('ov');
F.querySelector('video').muted=true;
let timers=[];
const screen=t=>{ov.textContent=t;ov.style.display=t?'flex':'none'};
const stop=()=>{timers.forEach(clearTimeout);timers=[]};
const skip=()=>{stop();screen('Job feed (tap to see your ad again)')};
ov.onclick=()=>{stop();screen('')};
g('top').onclick=skip;
g('swipe').onclick=skip;
g('cta').onclick=()=>alert('Test: this would open '+(document.querySelector('.ln').value||'your link'));
const btn=document.createElement('button');
btn.type='button';
btn.textContent='▶ Play app preview';
btn.style.cssText='display:block;margin:10px auto;width:auto;padding:10px 18px;border-radius:20px;border:1px solid #444;background:#1c1c1c;color:#fff';
p.appendChild(btn);
const v=F.querySelector('video');
const ui=on=>[...F.children].forEach(e=>{if(e!==v&&e!==ov)e.style.visibility=on?'':'hidden'});
const play=()=>{v.currentTime=0;v.muted=false;v.play().catch(()=>{v.muted=true;v.play().catch(()=>{})})};
const run=()=>{
  stop();v.pause();ui(true);
  const top=s.value==='Top Spot',n=top?0:s.value==='Boost Post'?3:5;
  const steps=['Opening UR JobRes...'];
  for(let i=1;i<=n;i++)steps.push('Job post '+i+' ⬆');
  ov.style.bottom='0';
  steps.forEach((t,i)=>timers.push(setTimeout(()=>{
    if(!i){screen(t);return}
    screen(' ');ov.style.bottom='52px';
    ov.innerHTML='<div style="position:absolute;inset:0;background:hsl('+i*70+',25%,18%)"><div style="position:absolute;left:10px;bottom:16px;width:55%;height:10px;border-radius:5px;background:#fff5"></div></div>';
    ov.firstChild.animate([{transform:'translateY(100%)'},{transform:'none'}],{duration:350,easing:'ease-out'});
  },i*800)));
  timers.push(setTimeout(()=>{screen('');ov.style.bottom='0';if(!top)v.animate([{transform:'translateY(100%)'},{transform:'none'}],350);play();if(top){ui(false);timers.push(setTimeout(()=>ui(true),3000))}},steps.length*800));
};
const quit=()=>{skip();v.pause();ui(true)};
btn.onclick=run;
ov.onclick=run;
g('top').onclick=quit;
g('swipe').onclick=quit;
const mode=()=>{const top=s.value==='Top Spot';g('top').style.display=top?'':'none';g('swipe').style.visibility=top?'':'hidden';stop();screen('')};
s.addEventListener('change',()=>{mode();run()});
mode();
run();
document.addEventListener('pointerdown',()=>{v.muted=false},{once:true});
document.dispatchEvent(new Event('input'));
})();
;(()=>{
const p=document.getElementById('adprev');
const F=p&&[...p.children].find(e=>e.querySelector('[data-p=ov]'));
if(!F)return;
const find=t=>[...F.children].find(e=>e.textContent.includes(t));
const side=find('Favorite'),nav=find('Chat AI');
const svg=(d,c,n,fill)=>`<svg width="${n}" height="${n}" viewBox="0 0 24 24" fill="${fill?c:'none'}" stroke="${c}" stroke-width="2" stroke-linejoin="round" stroke-linecap="round">${d}</svg>`;
side.style.cssText='position:absolute;right:6px;bottom:110px;width:46px;display:flex;flex-direction:column;align-items:center;gap:10px;font-size:9px;font-weight:700;text-shadow:0 0 4px #000';
side.innerHTML='<div data-a-logo style="width:38px;height:38px;border-radius:50%;border:2px solid #fff;background:#222 center/cover"></div>'+[
['Like','<path d="M12 21C5 15 2 12 2 8.500A5 5 0 0112 6a5 5 0 0110 2.500c0 3.500-3 6.500-10 12.500z"/>'],
['Comment','<path d="M12 3C6 3 2 7 2 11.500c0 2.500 1 4.500 3 6L4 22l5-2.500c1 .3 2 .5 3 .5 6 0 10-4 10-8.500S18 3 12 3z"/>'],
['Share','<path d="M14 4l8 7-8 7v-4c-6 0-9 2-12 6 1-7 4-11 12-12z"/>'],
['Favorite','<path d="M6 3h12v18l-6-4-6 4z"/>']
].map(([t,d])=>'<div style="text-align:center">'+svg(d,'#fff',28,1)+'<br>'+t+'</div>').join('');
nav.style.cssText='position:absolute;left:8px;right:8px;bottom:6px;display:flex;justify-content:space-around;background:#02081c;border-radius:16px;padding:7px 2px;font-size:8px';
nav.innerHTML=[
['Home','<path d="M3 11l9-8 9 8v10h-6v-6H9v6H3z"/>'],
['Chat AI','<path d="M21 11.500a8.500 8.500 0 01-12.500 7.500L3 21l2-5.500A8.500 8.500 0 1121 11.500z"/>'],
['Search','<circle cx="11" cy="11" r="7"/><path d="M16 16l5 5"/>'],
['Templates','<path d="M12 3l9 5-9 5-9-5zM3 12l9 5 9-5M3 16l9 5 9-5"/>'],
['Inbox','<path d="M6 16V10a6 6 0 0112 0v6l2 2H4zM10 21h4"/>'],
['Profile','<circle cx="12" cy="12" r="10"/><circle cx="12" cy="9" r="3"/><path d="M6 19c2-5 10-5 12 0"/>']
].map(([t,d],i)=>{const c=i?'#b8c4e0':'#3b8bff';return '<div style="text-align:center;color:'+c+'">'+svg(d,c,18,!i)+'<br>'+t+'</div>'}).join('');
F.style.height='560px';
p.querySelector('[data-p=text]').parentElement.style.bottom='62px';
firebase.auth().onAuthStateChanged(async u=>{
  if(!u)return;
  let d={};try{d=(await firebase.firestore().doc('users/'+u.uid).get()).data()||{}}catch(e){}
  F.querySelector('b:not([data-p])').textContent=(d.nick||u.displayName||'Your Business')+(d.badge||d.badgeType==='gold'?' ✔':'');
  let logo=d.photo||u.photoURL||'';
  if(logo&&!/^(data:|http)/.test(logo))logo='data:image/jpeg;base64,'+logo.replace(/\s/g,'');
  if(logo)side.querySelector('[data-a-logo]').style.backgroundImage='url("'+logo+'")';
});
})();
