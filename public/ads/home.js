(function(){
const css=`#app{position:fixed;inset:0;overflow:auto;background:#050505;color:#fff;z-index:5;font-size:14px}
#app button,#app input{width:auto;margin:0;padding:10px 18px;font-size:14px}
#app button.on,#app button.w{background:#f4f4f4;color:#000}
#top,.row{display:flex;gap:12px;align-items:center;flex-wrap:wrap}#top{padding:12px 18px;border-bottom:1px solid #222}
#side{display:flex;gap:6px;padding:10px;overflow:auto}#side button{border:0;border-radius:8px;text-align:left}
#main{padding:20px 20px 90px}.card{background:#101010;border:1px solid #262626;border-radius:14px;padding:16px;margin-top:14px}
.ph{width:110px;height:100px;border-radius:10px;background:#1d1d1d;display:grid;place-items:center;font-weight:700}
.st{text-align:center;min-width:80px}.st b{display:block;font-size:22px}.gr{flex:1;min-width:180px}
@media(min-width:900px){#body{display:grid;grid-template-columns:220px 1fr}#side{flex-direction:column;border-right:1px solid #222;min-height:90vh}.two{display:grid;grid-template-columns:1fr 380px;gap:30px}}`;
document.head.insertAdjacentHTML('beforeend','<style>'+css+'</style>');
const S=[['Saltech Software Launch','Website Traffic','Active',12483,1286,48.2,10],
['Creative Tools for Students','Engagement','Paused',5921,642,21.75,5],
['Productivity App - Free Trial','Sign Ups','Pending',0,0,0,7]];
let user,ads=[],view='over',filter='All',q='';
const el=document.createElement('div');el.id='app';el.hidden=true;document.body.appendChild(el);
const key=()=>'ads_'+user.uid;
const save=()=>{try{localStorage.setItem(key(),JSON.stringify(ads))}catch(e){}};
const esc=t=>String(t).replace(/[&<>"]/g,c=>'&#'+c.charCodeAt(0)+';');
const btn=(a,t,c)=>`<button data-a="${a}" class="${c||''}">${t}</button>`;
function over(){return `<div class="two"><div class="c"><h1>Welcome to SALTECH Ads Manager</h1><h2 class="g">${ads.length?'Manage your ads or create a new one.':'Create your first ad'}</h2>
<p class="g">${ads.length?'You have '+ads.length+' ads.':'You have no campaigns yet. Get started in just a few minutes.'}</p>${btn('new','+ Create Ad','w')}
<div class="row" style="justify-content:center;margin-top:30px">${[['Choose your goal','Select what you want to achieve.'],['Set budget and audience','Decide how much to spend and who to reach.'],['Publish your ad','Review and launch your ad.']].map((s,i)=>`<div style="width:180px"><h2>${i+1}</h2><b>${s[0]}</b><p class="g">${s[1]}</p></div>`).join('')}</div></div>
<div class="card"><b>What your ad will look like</b><p class="g">This is a preview of how your ad will appear to your audience.</p><div class="card c"><div class="g" style="padding:90px 0;background:#1a1a1a;border-radius:10px">Your ad image or video will appear here.</div><p class="card">Your button &rarr;</p></div><p class="g">Preview updates as you create your ad.</p></div></div>`}
const ST={approved:'Active',pending:'Pending',paused:'Paused',changes:'Changes',rejected:'Rejected',off:'Paused'};
const stat=a=>ST[a.status]||'Active';
function list(){const r=ads.map((a,i)=>[a,i]).filter(([a])=>(filter=='All'||stat(a)==filter)&&(a.text||'').toLowerCase().includes(q.toLowerCase()));
return r.map(([a,i])=>{const v=a.views||0,c=a.clicks||0,s=stat(a);return `<div class="card ad"><div class="ph">AD</div>
<div class="info"><b>${esc(a.text||'Untitled ad')}</b><span class="badge ${s}">${s=='Pending'?'Pending review':s=='Changes'?'Changes requested':s}</span><div class="g">${esc(a.objective||'')}</div>${s=='Changes'&&a.note?`<div style="color:#ffb300">${esc(a.note)}</div>`:''}</div>
<div class="stats">${[['Views',v],['Clicks',c],['CTR',v?(c*100/v).toFixed(1)+'%':'—']].map(x=>`<div class="st"><b>${x[1]}</b><span class="g">${x[0]}</span></div>`).join('')}</div>
<div class="act"><span class="gr">Budget ${esc(a.budget||'—')}</span>${btn('v'+i,'View')}${btn('e'+i,'Edit')}${['approved','off'].includes(a.status||'approved')?btn('o'+i,a.status=='off'?'Turn on':'Turn off'):''}${btn('c'+i,'Duplicate')}${btn('d'+i,'Delete')}</div></div>`}).join('')||'<p class="g">No ads here.</p>'}
async function edit(a){const text=prompt('Caption',a.text||'');if(text===null)return;const button=prompt('Button text',a.button||'');if(button===null)return;const link=prompt('Link (https://...)',a.link||'');if(link===null)return;
if(!/^https:\/\//.test(link))return alert('Link must start with https://');
const d={text:text.trim(),button:button.trim()||'Learn more',link:link.trim()};
try{try{await a.ref.update(d)}catch(e){if(e.code!=='permission-denied')throw e;await a.ref.update({...d,status:'pending'});alert('Saved. Your ad is waiting for review again.')}}catch(e){alert(e.message)}}
function camp(){return `<div class="row"><div class="gr"><h1>Your Ads</h1><p class="g">${ads.length} ads</p></div>${btn('new','+ Create Ad','w')}</div>
<div class="row"><input id="q" type="text" placeholder="Search your ads..." value="${esc(q)}">${['All','Active','Paused','Pending'].map(f=>btn('f'+f,f,f==filter?'on':'')).join('')}</div><div id="list">${list()}</div>
`}
function vid(){return `<h1>Videos</h1><p class="g">${ads.length} uploaded</p>`+(ads.map(a=>`<div class="card"><video controls playsinline preload="metadata" src="${esc(a.video||'')}" style="width:100%;max-height:45vh"></video><b>${esc(a.text||'Untitled ad')}</b><p class="g">${stat(a)}</p></div>`).join('')||'<p class="g">No videos yet.</p>')}
function rep(){const sum=k=>ads.reduce((t,a)=>t+(a[k]||0),0),v=sum('views'),c=sum('clicks');return `<h1>Reports</h1><div><button disabled style="opacity:.4;width:auto;margin-right:8px">Today · Soon</button><button disabled style="opacity:.4;width:auto;margin-right:8px">7 days · Soon</button><button disabled style="opacity:.4;width:auto;margin-right:8px">30 days · Soon</button>${btn('csv','Download report')}</div><div class="card"><b>Total</b><p>Views: ${v} · Clicks: ${c} · CTR: ${v?(c*100/v).toFixed(1)+'%':'—'}</p></div>`+ads.map(a=>`<div class="card"><b>${esc(a.text||'Untitled ad')}</b><p class="g">Views: ${a.views||0} · Clicks: ${a.clicks||0}</p></div>`).join('')}
function help(){return `<h1>Help</h1><div class="card"><b>How to create an ad</b><p class="g">Tap Create Ad, upload an MP4 (max 30 secs, 10MB), fill in the details, then Publish.</p></div><div class="card"><b>Review</b><p class="g">Ads are checked before they run. See the status in Campaigns.</p></div>`}
function bill(){return `<h1>Billing</h1>`+(ads.map(a=>`<div class="card"><b>${esc(a.text||'Untitled ad')}</b><p class="g">Budget: ${esc(a.budget||'—')}</p><p class="g">${esc(a.payment||'No payment reference')}</p></div>`).join('')||'<p class="g">No billing records yet.</p>')}
function sett(){return `<h1>Settings</h1><div class="card"><b>${esc(user.displayName||'No name')}</b><p class="g">${esc(user.email||'')}</p>${btn('pwreset','Change password')}${btn('out','Log out')}</div>`}
const none='<p class="g">No ads yet.</p>';
const nm=a=>esc(a.text||'Untitled ad');
function aud(){return '<h1>Audiences</h1>'+(ads.map(a=>`<div class="card"><b>${nm(a)}</b><p class="g">Age: ${esc(a.age||'—')}<br>Location: ${esc(a.location||'—')}<br>Tag: ${esc(a.tag||'—')}</p></div>`).join('')||none)}
function abt(){const c=a=>a.views?(a.clicks||0)*100/a.views:0;return '<h1>A/B Test</h1><p class="g">Compare your ads by CTR.</p>'+([...ads].sort((x,y)=>c(y)-c(x)).map((a,i)=>`<div class="card"><b>${nm(a)}</b>${i==0&&ads.length>1&&c(a)>0?' <span class="badge Active">Highest CTR</span>':''}<p class="g">Views: ${a.views||0} · Clicks: ${a.clicks||0} · CTR: ${c(a).toFixed(1)}%</p></div>`).join('')||none)}
function pay(){return '<h1>Payment</h1><p class="g">A submitted reference number is not yet a verified payment.</p>'+(ads.map(a=>`<div class="card"><b>${nm(a)}</b><p class="g">Budget: ${esc(a.budget||'—')}<br>Reference: ${esc(a.payment||'None')}</p></div>`).join('')||none)}
function notif(){const m={approved:'Your ad was approved.',pending:'Waiting for review.',rejected:'Your ad was rejected.',changes:'Changes requested.',paused:'Your ad was paused by admin.',off:'You turned this ad off.'};return `<h1>Notifications</h1>`+(ads.map(a=>`<div class="card"><b>${esc(a.text||'Untitled ad')}</b><p class="g">${m[a.status]||m.approved}${a.status=='changes'&&a.note?' '+esc(a.note):''}</p></div>`).join('')||'<p class="g">No notifications yet.</p>')}
function draw(){const n=user.displayName||user.email,i=n.slice(0,2).toUpperCase();
el.innerHTML=`<div id="top"><span>&#9776;</span><b style="letter-spacing:4px">ST SALTECH</b><span class="gr"></span><span class="g" data-a="help">Help</span><span>${esc(i)} ${esc(n)}<br><span class="g">Advertiser</span></span>${btn('out','Log out')}</div>
<div id="body"><div id="side">${btn('over','Overview',view=='over'?'on':'')}${btn('camp','Campaigns',view=='camp'?'on':'')}${btn('vid','Videos',view=='vid'?'on':'')}${btn('rep','Reports',view=='rep'?'on':'')}${btn('bill','Billing',view=='bill'?'on':'')}${btn('sett','Settings',view=='sett'?'on':'')}${btn('help','Help',view=='help'?'on':'')}${btn('aud','<svg width="1.2em" height="1.2em" viewBox="0 0 24 24" fill="currentColor"><path d="M12 4a4 4 0 110 8 4 4 0 010-8zM4 20c0-8 16-8 16 0z"/></svg>Audiences',view=='aud'?'on':'')}<span style="display:block;padding:14px 20px;opacity:.4">Events · Soon</span><span style="display:block;padding:14px 20px;opacity:.4">Comments · Soon</span><span style="display:block;padding:14px 20px;opacity:.4">Automated rules · Soon</span>${btn('abt','<svg width="1.2em" height="1.2em" viewBox="0 0 24 24" fill="currentColor"><path d="M4 4h7v16H4zM13 9h7v11h-7z"/></svg>A/B Test',view=='abt'?'on':'')}${btn('notif','<svg width="1.2em" height="1.2em" viewBox="0 0 24 24" fill="currentColor"><path d="M12 22a2 2 0 002-2h-4a2 2 0 002 2zm7-6v-5a7 7 0 00-5-6.700V3h-4v1.300A7 7 0 005 11v5l-2 2v1h18v-1z"/></svg>Notifications',view=='notif'?'on':'')}${btn('pay','<svg width="1.2em" height="1.2em" viewBox="0 0 24 24" fill="currentColor"><path d="M2 5h20v14H2zM4 9v2h16V9z"/></svg>Payment',view=='pay'?'on':'')}</div><div id="main">${({over,camp,vid,rep,help,bill,sett,notif,aud,abt,pay}[view]||over)()}</div></div>`}
el.onclick=e=>{const b=e.target.closest('[data-a]');if(!b)return;const a=b.dataset.a;
if(a=='x')return;if(a=='csv'){const rows=[['Ad','Status','Views','Clicks']].concat(ads.map(x=>[x.text||'Untitled',stat(x),x.views||0,x.clicks||0]));const t=rows.map(r=>r.map(c=>'"'+String(c).replace(/^[=+@-]/,"'$&").replace(/"/g,'""')+'"').join(',')).join('\n');const l=document.createElement('a');l.href=URL.createObjectURL(new Blob([t],{type:'text/csv'}));l.download='ads-report.csv';l.click();return}if(a=='pwreset')return firebase.auth().sendPasswordResetEmail(user.email).then(()=>alert('Check your email.')).catch(e=>alert(e.message));if(a=='out')return firebase.auth().signOut();
if(/^v\d+$/.test(a))return window.open(ads[a.slice(1)].video,'_blank');
if(/^e\d+$/.test(a))return edit(ads[a.slice(1)]);
if(/^c\d+$/.test(a)){const x=ads[a.slice(1)],d={};['ownerUid','name','verified','video','text','button','link','logo','objective','budget','age','location','tag','days'].forEach(k=>{if(x[k]!==undefined)d[k]=x[k]});d.status='pending';d.createdAt=firebase.firestore.FieldValue.serverTimestamp();return firebase.firestore().collection('test_ads').add(d).then(()=>alert('Copied. Waiting for review.')).catch(z=>alert(z.message))}
if(/^o\d+$/.test(a)){const x=ads[a.slice(1)];return x.ref.update({status:x.status=='off'?'approved':'off'}).catch(z=>alert(z.message))}
if(/^d\d+$/.test(a)){if(confirm('Delete this ad? This cannot be undone.'))ads[a.slice(1)].ref.delete().catch(z=>alert(z.message));return}
if(a[0]=='f')filter=a.slice(1);else view=a;
draw()};
el.oninput=e=>{if(e.target.id=='q'){q=e.target.value;document.getElementById('list').innerHTML=list()}};
let stop;
firebase.auth().onAuthStateChanged(u=>{user=u;el.hidden=!u;if(stop){stop();stop=null}ads=[];if(!u)return;view='over';draw();
const go=()=>{if(user!==u)return;if(!firebase.firestore)return setTimeout(go,300);
stop=firebase.firestore().collection('test_ads').where('ownerUid','==',u.uid).onSnapshot(r=>{ads=r.docs.map(d=>({...d.data(),ref:d.ref}));draw()},e=>alert(e.message))};go()});
})();
document.head.insertAdjacentHTML('beforeend',`<style>
#app[hidden]{display:none}
#app #body{display:block;position:relative}
#app #side{display:none}
#app.menu #side{display:flex;flex-direction:column;position:absolute;top:0;left:0;bottom:0;width:55%;background:#0d0d0d;border-right:1px solid #333;z-index:20}
#app #top>span:first-child{font-size:1.8em;padding:4px 10px;cursor:pointer}
#app h1{margin:8px 0}
#app .two{display:grid;grid-template-columns:1fr;gap:20px}
#app .two .row>div{flex:1;min-width:180px;width:auto!important;background:#101010;border:1px solid #262626;border-radius:14px;padding:16px}
#app .ad{display:grid;grid-template-columns:28% 1fr;grid-template-areas:"ph info" "st st" "act act";gap:16px;align-items:center}
.ad .ph{grid-area:ph;width:100%;height:auto;aspect-ratio:1}
.ad .info{grid-area:info;min-width:0}.ad .info b{font-size:1.3em;display:block}
.ad .stats{grid-area:st;display:grid;grid-template-columns:repeat(3,1fr)}
.ad .act{grid-area:act;display:flex;gap:8px;flex-wrap:wrap;align-items:center}
.badge{display:inline-block;margin:6px 0;padding:3px 12px;border-radius:20px;background:#2a2410;color:#eab308}
.badge.Active{background:#0f2a18;color:#22c55e}
@media(orientation:portrait) and (min-width:900px){
#app{font-size:24px}#app button,#app input{font-size:22px;padding:14px 26px}
#app h1{font-size:52px}}
@media(orientation:landscape) and (min-width:900px){
#app #body{display:grid;grid-template-columns:220px 1fr}
#app #side,#app.menu #side{display:flex;position:static;width:auto}
#app .ad{grid-template-columns:120px 1fr 1fr;grid-template-areas:"ph info st" "act act act"}}
</style>`);
document.getElementById('app').addEventListener('click',e=>{
const a=document.getElementById('app');
if(e.target.closest('#top>span:first-child'))a.classList.toggle('menu');else a.classList.remove('menu');
});
;(function(){
const el=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app .nav{display:flex;gap:4px}
#app .nav button{background:none;border:0;border-bottom:3px solid transparent;border-radius:0;color:#aaa;padding:10px}
#app .nav button.sel{color:#fff;border-bottom-color:#fff}
.chev{display:inline-block;width:.45em;height:.45em;margin-left:8px;border:solid #ccc;border-width:0 2px 2px 0;transform:translateY(-.15em) rotate(45deg)}
#app #top small{display:block;font-size:.55em;letter-spacing:1px;color:#999}
#app #main button[data-a^="f"]{border-radius:12px;border:1px solid #333}
#app #q{flex:1;min-width:200px;border-radius:12px;padding-left:2.6em;background:#0d0d0d url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23999' stroke-width='2'%3E%3Ccircle cx='10' cy='10' r='7'/%3E%3Cpath d='m15 15 6 6'/%3E%3C/svg%3E") no-repeat .8em center/1.2em}
#app #main button[data-a^="t"]{font-size:0;width:56px;height:30px;padding:0;border:0;border-radius:30px;background:#333;position:relative}
#app button[data-a^="t"]::after{content:'';position:absolute;top:3px;left:3px;width:24px;height:24px;border-radius:50%;background:#fff}
#app #main button[data-a^="t"].on{background:#f4f4f4}
#app button[data-a^="t"].on::after{left:29px;background:#222}
#app .am{position:fixed;left:12px;bottom:12px;display:flex;gap:10px;align-items:center;border-radius:12px;z-index:15}
</style>`);
function deco(){
const top=el.querySelector('#top');
if(top&&!top.querySelector('.nav')){
const camp=el.querySelector('#side [data-a=camp].on');
const b=top.querySelector('b');
b.innerHTML='ST SALTECH<small>SOFTWARE PUBLISHING</small>';
b.insertAdjacentHTML('afterend',`<span class="nav"><button data-a="over" class="${camp?'':'sel'}">Dashboard</button><button data-a="camp" class="${camp?'sel':''}">Campaigns</button><button data-a="vid">Tools<i class="chev"></i></button></span>`);
top.querySelector('[data-a=out]').previousElementSibling.insertAdjacentHTML('beforeend','<i class="chev"></i>');
}
if(!el.querySelector('.am'))el.insertAdjacentHTML('beforeend','<button class="am" data-a="over"><svg width="18" height="18" viewBox="0 0 18 18" fill="#fff"><path d="M1 9h4v8H1zM7 1h4v16H7zM13 6h4v11h-4z"/></svg>Ads Manager</button>');
}
new MutationObserver(deco).observe(el,{childList:true,subtree:true});
deco();
})();
;(function(){
const el=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app.wide{font-size:19px}
#app.wide button,#app.wide input{font-size:19px;padding:13px 24px}
#app.wide #top{flex-wrap:nowrap;padding:14px 26px}
#app.wide #body{display:grid;grid-template-columns:250px 1fr}
#app.wide #side{display:flex;flex-direction:column;position:static;width:auto;background:none;border-right:1px solid #222;padding:20px 12px}
#app.wide #main{padding:40px 50px 120px}
#app.wide h1{font-size:48px}
#app.wide #q{flex:0 0 420px}
#app.wide .ad{grid-template-columns:170px minmax(0,1fr) 390px 390px;grid-template-areas:"ph info st act";gap:24px;padding:22px;margin-top:22px}
#app.wide .ad .ph{width:170px;height:150px;aspect-ratio:auto}
#app.wide .ad .info b{font-size:23px}
#app.wide .st{min-width:0;border-right:1px solid #2a2a2a}
#app.wide .st b{font-size:28px}
#app.wide .act{display:grid;grid-template-columns:repeat(3,auto);justify-content:end;gap:14px 10px}
#app.wide .act .gr{grid-column:1/3;grid-row:1;min-width:0}
#app.wide .act [data-a^="t"]{grid-column:3;grid-row:1;justify-self:end}
#app.wide .act [data-a="x"]{grid-row:2}
</style>`);
function fit(){
const w=window.innerWidth,on=w>=900;
el.classList.toggle('wide',on);
el.style.zoom=on?Math.min(1,w/1500):1;
}
window.addEventListener('resize',fit);
el.addEventListener('click',fit);
fit();
})();
;(function(){
const el=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app .dock{position:fixed;left:12px;bottom:12px;width:226px;display:flex;flex-direction:column;gap:12px;padding-top:10px;background:#050505;z-index:15}
#app .dock .am{position:static}
#app .dock [data-a=out]{background:#dc2626;border-color:#dc2626;color:#fff}
#app #main{padding-bottom:260px}
</style>`);
function dock(){
const out=el.querySelector('#top [data-a=out]'),am=el.querySelector('.am');
if(!out||!am||el.querySelector('.dock'))return;
const d=document.createElement('div');d.className='dock';
d.append(am,out.previousElementSibling,out);
el.appendChild(d);
}
new MutationObserver(dock).observe(el,{childList:true,subtree:true});
dock();
})();
;(function(){
const el=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app.wide,#app.wide button,#app.wide input{font-size:22px}
#app.wide #body{grid-template-columns:290px 1fr;min-height:calc(100% - 100px)}
#app.wide #side button{display:flex;gap:18px;align-items:center;text-align:left;padding:20px;background:none}
#app.wide #side button.on{background:#f4f4f4}
#app.wide #main{padding:50px 56px 160px}
#app.wide h1{font-size:60px}
#app.wide [data-a=new]{font-size:28px;padding:24px 50px}
#app.wide #q{flex:0 0 500px}
#app.wide .ad{grid-template-columns:230px minmax(0,1fr) 480px 430px;gap:32px;padding:28px;margin-top:30px}
#app.wide .ad .ph{width:230px;height:200px}
#app.wide .ad .info b{display:inline;font-size:30px;margin-right:14px}
#app.wide .ad .info div{margin-top:12px}
#app.wide .st b{font-size:40px}
#app.wide .act .gr b{display:block;color:#fff;font-size:26px}
#app.wide .act [data-a="x"]:not(:last-child){min-width:120px}
#app.wide .ad:first-child [data-a="x"]:nth-last-child(3){background:#f4f4f4;color:#000}
#app.wide .dock{width:266px}
#app .dock .who{display:flex;gap:14px;align-items:center}
#app .av{flex:none;width:2.8em;height:2.8em;border-radius:50%;background:#222 center/cover;border:1px solid #444;display:grid;place-items:center;font-weight:700;cursor:pointer}
</style>`);
const P=['M3 3h8v8H3zM13 3h8v8h-8zM3 13h8v8H3zM13 13h8v8h-8z','M3 10v4h4l10 5V5L7 10zM8 15l1 6h3l-1-5z','M2 5h20v14H2zM4 9v2h16V9z','M10 2h4l1 3 3-1 3 4-2 2v4l2 2-3 4-3-1-1 3h-4l-1-3-3 1-3-4 2-2v-4L2 8l3-4 3 1zM12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8z'];
const M={'Saltech Software Launch':['Software Promotion','May 12, 2025'],'Creative Tools for Students':['Awareness','May 8, 2025'],'Productivity App - Free Trial':['Leads','May 14, 2025']};
const key=()=>'av_'+firebase.auth().currentUser.uid;
function deco(){
el.querySelectorAll('#side button').forEach((b,i)=>{if(!b.querySelector('svg'))b.insertAdjacentHTML('afterbegin',`<svg width="1.2em" height="1.2em" viewBox="0 0 24 24" fill="currentColor" fill-rule="evenodd"><path d="${[P[0],P[1],'M3 5h12v14H3zM17 10l5-3v10l-5-3z','M4 12h4v8H4zM10 4h4v16h-4zM16 9h4v11h-4z',P[2],P[3],'M12 2a10 10 0 100 20 10 10 0 000-20zm-1 15h2v2h-2zM8 9a4 4 0 118 0c0 2-3 2-3 5h-2c0-4 3-3 3-5a2 2 0 00-4 0z'][i]}"/></svg>`)});
el.querySelectorAll('.ad .info').forEach(n=>{const m=M[n.querySelector('b').textContent],d=n.querySelector('div');if(m&&!n.dataset.d){n.dataset.d=1;d.textContent=m[0]+' • '+d.textContent;n.insertAdjacentHTML('beforeend',`<div class="g">Created ${m[1]}</div>`)}});
el.querySelectorAll('.act .gr').forEach(n=>{if(!n.querySelector('b'))n.innerHTML='Budget<b>'+n.textContent.replace('Budget ','')+'</b>'});
const d=el.querySelector('.dock'),u=firebase.auth().currentUser;
if(d&&u&&!d.querySelector('.who')){
const s=d.children[1],n=u.displayName||u.email;let img='';try{img=localStorage.getItem(key())||''}catch(e){}
s.className='who';
s.innerHTML='<label class="av"><span></span><input type="file" accept="image/*" hidden></label><div style="min-width:0;overflow:hidden"><div class="nm"></div><div class="g">Advertiser</div></div>';
s.querySelector('.nm').textContent=n;
if(img)s.querySelector('.av').style.backgroundImage=`url(${img})`;else s.querySelector('.av span').textContent=n.slice(0,2).toUpperCase();
}
}
el.addEventListener('change',e=>{
const f=e.target.type=='file'&&e.target.files[0];if(!f)return;
const im=new Image();
im.onload=()=>{const c=document.createElement('canvas'),m=Math.min(im.width,im.height);c.width=c.height=160;c.getContext('2d').drawImage(im,(im.width-m)/2,(im.height-m)/2,m,m,0,0,160,160);const v=c.toDataURL('image/jpeg',.85),a=el.querySelector('.av');a.style.backgroundImage=`url(${v})`;a.querySelector('span').textContent='';try{localStorage.setItem(key(),v)}catch(x){}URL.revokeObjectURL(im.src)};
im.src=URL.createObjectURL(f);
});
function fit(){if(innerWidth>=900)el.style.zoom=innerWidth/2048}
addEventListener('resize',fit);el.addEventListener('click',fit);
new MutationObserver(deco).observe(el,{childList:true,subtree:true});
deco();fit();
})();
document.head.insertAdjacentHTML('beforeend',`<style>
#app.wide .ad{grid-template-columns:200px minmax(max-content,1fr) 420px 400px;gap:28px}
#app.wide .ad .ph{width:200px;height:190px}
#app.wide .ad .info b{display:block;margin:0;white-space:nowrap;font-size:30px}
#app.wide .ad .info div{white-space:nowrap}
#app.wide .ad .info .badge{margin:10px 0 0}
</style>`);
;(function(){
const el=document.getElementById('app');
const cut=(v,d,u)=>(Math.floor(v/d*(v<d*10?10:1))/(v<d*10?10:1))+u;
function short(){
el.querySelectorAll('.st b:not([data-full])').forEach(b=>{
const full=b.textContent,v=parseFloat(full.replace(/[$,]/g,''));
b.dataset.full=full;
if(!(v>=1000))return;
b.dataset.short=(full[0]=='$'?'$':'')+(v>=1e6?cut(v,1e6,'M'):cut(v,1e3,'k'));
b.textContent=b.dataset.short;
b.parentNode.style.cursor='pointer';
});
}
el.addEventListener('click',e=>{
const s=e.target.closest('.st'),b=s&&s.querySelector('b');
if(b&&b.dataset.short)b.textContent=b.textContent==b.dataset.short?b.dataset.full:b.dataset.short;
});
new MutationObserver(short).observe(el,{childList:true,subtree:true});
short();
})();

;(()=>{const a=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app #body{display:block!important}
#app #side,#app .dock,#app .am{display:none!important}
#app.nav-open #side{display:flex!important;flex-direction:column;position:fixed!important;top:0;left:0;bottom:0;width:250px!important;padding-top:60px!important;overflow:auto;z-index:14}
#app.nav-open .dock,#app.nav-open .am{display:flex!important}
#app #top{position:relative;z-index:30}
#app.nav-open{padding-left:250px!important;box-sizing:border-box}
</style>`);
a.addEventListener('click',e=>{const t=e.target;
if(t.closest('#top>span:first-child'))a.classList.toggle('nav-open');
else if(t.closest('button')||!t.closest('#side,.dock'))a.classList.remove('nav-open')},true);
})();

;(function(){
const el=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app .kpi{display:grid;grid-template-columns:repeat(4,1fr);gap:14px;margin-top:18px}
#app .kpi .card{margin:0;min-width:0}
#app .kpi b{display:block;font-size:2em;margin:8px 0}
#app .up{color:#22c55e}
#app .tb{overflow-x:auto}
#app .tb table{width:100%;border-collapse:collapse;font-size:.8em;white-space:nowrap}
#app .tb th,#app .tb td{padding:14px 10px;border-bottom:1px solid #262626;text-align:left}
@media(max-width:600px){#app .kpi{grid-template-columns:1fr 1fr}}
#app #side [data-a=aud]{margin-top:auto}
#app.wide #side{padding-bottom:280px}
</style>`);
const P=n=>'₱'+n.toLocaleString('en-PH',{minimumFractionDigits:2,maximumFractionDigits:2});
const S=[["Maya's Bakeshop",'Traffic • Website','Active',24318,18742,1126,4.20,4729.20,'312 link clicks'],
['Sunrise Digital','Engagement • Facebook Page','Pending review',8954,6210,287,5.60,1607.20,'—'],
['UR JobRes Hiring','Leads • Website','Paused',12607,9341,643,3.85,2475.55,'98 leads']];
const sum=i=>S.reduce((t,a)=>t+a[i],0),total=sum(7),imp=sum(3),clk=sum(5);
const stats=`<div id="sstat"><p class="g">Sample data • Last 30 days</p><div class="kpi">${[['Total Spend',P(total),'12.4%'],['Impressions',imp.toLocaleString(),'8.1%'],['Clicks',clk.toLocaleString(),'6.7%'],['CTR',(clk*100/imp).toFixed(2)+'%','0.32%']].map(k=>`<div class="card"><span>${k[0]}</span><b>${k[1]}</b><span class="up">▲ ${k[2]}</span><div class="g">vs previous period</div></div>`).join('')}</div></div>`;
const table=`<h1 class="sec">Sample Campaigns</h1><div class="card tb"><table><tr>${['Campaign','Status','Impressions','Reach','Clicks','CTR','CPC','Amount Spent','Results'].map(t=>`<th>${t}</th>`).join('')}</tr>
${S.map(a=>`<tr><td><b>${a[0]}</b><div class="g">${a[1]}</div></td><td><span class="badge ${a[2]=='Active'?'Active':''}">${a[2]}</span></td><td>${a[3].toLocaleString()}</td><td>${a[4].toLocaleString()}</td><td>${a[5].toLocaleString()}</td><td>${(a[5]*100/a[3]).toFixed(2)}%</td><td>${P(a[6])}</td><td>${P(a[7])}</td><td>${a[8]}</td></tr>`).join('')}</table>
<p>Showing 3 of 3 campaigns • Total Spent: <b>${P(total)}</b></p></div>`;
const V=[250,305,385,355,395,338,340,282,365,330,335,440,485,468,385,355,415,445];
const tv=V.reduce((a,b)=>a+b,0),D=V.map(v=>v/tv*total);
const X=i=>55+i*530/(D.length-1),Y=v=>190-v/800*170;
const line=D.map((v,i)=>X(i).toFixed(1)+','+Y(v).toFixed(1)).join(' ');
const chart=`<h1 class="sec">Spend per Day</h1><div class="card"><p class="g">Sample data • Last 30 days</p>
<svg viewBox="0 0 600 220" style="display:block;width:100%;height:auto;font-size:12px">
${[0,200,400,600,800].map(v=>`<line x1="55" x2="585" y1="${Y(v)}" y2="${Y(v)}" stroke="#333" stroke-dasharray="3 4"/><text x="45" y="${Y(v)+4}" text-anchor="end" fill="#888">₱${v}</text>`).join('')}
<polygon points="55,190 ${line} 585,190" fill="#ffffff10"/><polyline points="${line}" fill="none" stroke="#fff" stroke-width="2"/>
${D.map((v,i)=>`<circle cx="${X(i)}" cy="${Y(v)}" r="3" fill="#fff"/>`).join('')}
${['May 1','May 10','May 20','May 30'].map((t,i)=>`<text x="${55+i*530/3}" y="212" text-anchor="${i==0?'start':i==3?'end':'middle'}" fill="#888">${t}</text>`).join('')}</svg></div>`;
function add(){
const list=el.querySelector('#list');
if(list&&!el.querySelector('#sbox')){list.insertAdjacentHTML('beforebegin',stats);list.insertAdjacentHTML('afterend',`<div id="sbox">${table}${chart}</div>`)}
}
new MutationObserver(add).observe(el,{childList:true,subtree:true});
add();
})();

;(function(){
const el=document.getElementById('app');
document.head.insertAdjacentHTML('beforeend',`<style>
#app .dg{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin-top:20px}
#app .dg .card{margin:0;min-width:0}
#app .dg button{width:100%;margin-top:10px}
#app .th{height:110px;border-radius:10px;background:#1d1d1d;display:grid;place-items:center;font-size:48px;margin-bottom:10px}
#app .nums{display:grid;grid-template-columns:repeat(3,1fr);text-align:center;margin-top:12px}
</style>`);
const ad=(i,n,s,c,v,k,m)=>`<div class="card"><div class="th">${i}</div><b>${n}</b><br><span class="badge ${s=='Active'?'Active':''}">${s}</span> <span class="badge">Sample</span><div class="g">${c}</div>
<div class="nums">${[[v,'Views'],[k,'Clicks'],[m,'Spent']].map(x=>`<div><b>${x[0]}</b><div class="g">${x[1]}</div></div>`).join('')}</div><button data-a="camp">View</button></div>`;
const html=`<div id="dbox"><div class="row sec"><h1 class="gr">Your Ads</h1><span data-a="camp">View all &rarr;</span></div><div class="dg">
${ad('🧁',"Maya's Bakeshop",'Active','Bakery • Food & Drinks','12.4K','1,238','₱4,729.20')}
${ad('💼','UR JobRes Hiring','Pending review','Jobs • Recruitment','3.1K','286','₱1,607.20')}
</div><h1 class="sec">Account Balance</h1><div class="card"> <span class="badge">Sample</span><p class="g">Balance</p><h1>₱10,000.00</h1><p class="g">Spent this month: ₱8,811.95</p>
<button data-a="fund">Add Funds (Test)</button><button data-a="bill">View Billing</button></div>
<h1 class="sec">Tips</h1><div class="card"><b>Tips to improve your ad</b>${[['Add a clear photo','Ads with quality images get more clicks.'],['Set location targeting','Reach people near your business.'],['Use a short headline','Keep it clear and to the point.']].map(t=>`<p><b>${t[0]}</b><br><span class="g">${t[1]}</span></p>`).join('')}</div>
</div>`;
function add(){
const two=el.querySelector('#main .two');
if(two&&!el.querySelector('#dbox'))two.insertAdjacentHTML('afterend',html);
}
new MutationObserver(add).observe(el,{childList:true,subtree:true});
add();
})();

document.head.insertAdjacentHTML('beforeend','<style>#app .sec{margin:48px 0 12px;padding-top:24px;border-top:2px solid #333}#app .row.sec h1{margin:0}</style>');
