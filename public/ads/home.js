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
function over(){return `<div class="two"><div class="c"><h1>Welcome to SALTECH Ads Manager</h1><h2 class="g">Create your first ad</h2>
<p class="g">${ads.length?'You have '+ads.length+' test ads.':'You have no campaigns yet. Get started in just a few minutes.'}</p>${btn('new','+ Create Ad','w')}
<div class="row" style="justify-content:center;margin-top:30px">${[['Choose your goal','Select what you want to achieve.'],['Set budget and audience','Decide how much to spend and who to reach.'],['Publish your ad','Review and launch your ad.']].map((s,i)=>`<div style="width:180px"><h2>${i+1}</h2><b>${s[0]}</b><p class="g">${s[1]}</p></div>`).join('')}</div></div>
<div class="card"><b>What your ad will look like</b><p class="g">This is a preview of how your ad will appear to your audience.</p><div class="card c"><div class="g" style="padding:90px 0;background:#1a1a1a;border-radius:10px">Your ad image or video will appear here.</div><p class="card">Your button &rarr;</p></div><p class="g">Preview updates as you create your ad.</p></div></div>`}
function list(){const r=ads.map((a,i)=>[a,i]).filter(([a])=>(filter=='All'||a[2]==filter)&&a[0].toLowerCase().includes(q.toLowerCase()));
return r.map(([a,i])=>`<div class="card row"><div class="ph">TEST</div><div class="gr"><b>${esc(a[0])}</b> &middot; ${a[2]=='Pending'?'Pending review':a[2]}<p class="g">${esc(a[1])}</p></div>
${[['Views',a[3]||'—'],['Clicks',a[4]||'—'],['Spend','$'+a[5].toFixed(2)]].map(s=>`<div class="st"><b>${s[1].toLocaleString()}</b><span class="g">${s[0]}</span></div>`).join('')}
<div>Budget<br>$${a[6].toFixed(2)} / day</div>${a[2]=='Pending'?'':btn('t'+i,a[2]=='Active'?'ON':'OFF',a[2]=='Active'?'on':'')}${btn('x','View')}${btn('x','Edit')}${btn('x','···')}</div>`).join('')||'<p class="g">Walang ad dito.</p>'}
function camp(){return `<div class="row"><div class="gr"><h1>Your Ads</h1><p class="g">${ads.length} ads (TEST)</p></div>${btn('new','+ Create Ad','w')}</div>
<div class="row"><input id="q" type="text" placeholder="Search your ads..." value="${esc(q)}">${['All','Active','Paused','Pending'].map(f=>btn('f'+f,f,f==filter?'on':'')).join('')}</div><div id="list">${list()}</div>
<p>${btn('clear','Burahin ang test ads')}</p>`}
function draw(){const n=user.displayName||user.email,i=n.slice(0,2).toUpperCase();
el.innerHTML=`<div id="top"><span>&#9776;</span><b style="letter-spacing:4px">ST SALTECH</b><span class="gr"></span><span class="g">Help</span><span>${esc(i)} ${esc(n)}<br><span class="g">Advertiser</span></span>${btn('out','Log out')}</div>
<div id="body"><div id="side">${btn('over','Overview',view=='over'?'on':'')}${btn('camp','Campaigns',view=='camp'?'on':'')}${btn('x','Billing')}${btn('x','Settings')}</div><div id="main">${view=='over'?over():camp()}</div></div>`}
el.onclick=e=>{const b=e.target.closest('[data-a]');if(!b)return;const a=b.dataset.a;
if(a=='x')return;if(a=='out')return firebase.auth().signOut();
if(a=='new'){ads.push([...S[ads.length%3]]);view='camp';filter='All';q=''}
else if(a=='clear'){ads=[];view='over'}
else if(a[0]=='t'){const x=ads[a.slice(1)];x[2]=x[2]=='Active'?'Paused':'Active'}
else if(a[0]=='f')filter=a.slice(1);else view=a;
save();draw()};
el.oninput=e=>{if(e.target.id=='q'){q=e.target.value;document.getElementById('list').innerHTML=list()}};
firebase.auth().onAuthStateChanged(u=>{user=u;el.hidden=!u;if(!u)return;try{ads=JSON.parse(localStorage.getItem(key())||'[]')}catch(e){ads=[]}view=ads.length?'camp':'over';draw()});
})();
document.head.insertAdjacentHTML('beforeend',`<style>
#app{display:flex;flex-direction:column}#app[hidden]{display:none}#body{flex:1}
@media(orientation:portrait) and (min-width:900px){
#app{font-size:21px}#app button,#app input{font-size:20px;padding:14px 26px}
#app h1{font-size:46px;line-height:1.2;margin:20px 0 8px}#app h2{font-size:32px;margin:10px 0}
#app .two{grid-template-columns:1fr}}
</style>`);
document.head.insertAdjacentHTML('beforeend',`<style>
#app .two{display:grid;grid-template-columns:1fr;gap:80px}
#app .two>.c{min-height:80vh}
#app .two .row>div{width:100%!important;background:#101010;border:1px solid #262626;border-radius:14px;padding:24px;margin-bottom:20px}
#app .card{margin-top:30px;padding:28px}
#main{padding-bottom:160px}
</style>`);
document.head.insertAdjacentHTML('beforeend',`<style>
#app #body{display:block;position:relative}
#app #side{display:none}
#app.menu #side{display:flex;flex-direction:column;position:absolute;top:0;left:0;bottom:0;width:55%;background:#0d0d0d;border-right:1px solid #333;z-index:20}
#app #top>span:first-child{font-size:30px;padding:4px 10px;cursor:pointer}
</style>`);
document.getElementById('app').addEventListener('click',e=>{
const a=document.getElementById('app');
if(e.target.closest('#top>span:first-child'))a.classList.toggle('menu');else a.classList.remove('menu');
});
document.head.insertAdjacentHTML('beforeend',`<style>
#app #body{display:block;position:relative}
#app #side{display:none}
#app.menu #side{display:flex;flex-direction:column;position:absolute;top:0;left:0;bottom:0;width:55%;background:#0d0d0d;border-right:1px solid #333;z-index:20}
#app #top>span:first-child{font-size:30px;padding:4px 10px;cursor:pointer}
</style>`);
document.getElementById('app').addEventListener('click',e=>{
const a=document.getElementById('app');
if(e.target.closest('#top>span:first-child'))a.classList.toggle('menu');else a.classList.remove('menu');
});
