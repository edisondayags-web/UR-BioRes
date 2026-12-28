(function(){
const $=i=>document.getElementById(i);
const ic=(d,s)=>`<svg width="${s||22}" height="${s||22}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="${d}"/></svg>`;
const bg=d=>`url("data:image/svg+xml,${encodeURIComponent(`<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='#888' stroke-width='1.8'><path d='${d}'/></svg>`)}")`;
document.head.insertAdjacentHTML('beforeend',`<style>
body{background:radial-gradient(ellipse 70% 420px at 50% 0,#2a2522,transparent),#050505}
#bg{display:none}
#login{display:block;position:relative}
main{max-width:420px}
#login h2{font-size:22px;margin-top:56px}
#login h1{font-size:34px}
.line{width:90px;height:1px;margin:24px auto;background:linear-gradient(90deg,transparent,#fff,transparent)}
.t{border:1px solid #2a2a2a;border-radius:12px;overflow:hidden}
#em,#pw{padding-left:46px;background:#111 ${bg('M3 6h18v12H3zM3 7l9 7 9-7')} no-repeat 15px center/19px}
#pw{background-image:${bg('M6 11h12v9H6zM8 11V8a4 4 0 0 1 8 0v3')};padding-right:48px}
.pwb{position:relative}
.pwb span{position:absolute;right:15px;bottom:13px;color:#888;cursor:pointer}
#f input[type=checkbox]{accent-color:#fff;width:17px;height:17px;vertical-align:middle}
.or{display:flex;align-items:center;gap:14px}
.or:before,.or:after{content:'';flex:1;height:1px;background:#2a2a2a}
#go{display:flex;align-items:center;justify-content:center;gap:12px;background:#161616!important;color:#fff!important;border-color:#2a2a2a!important}
#su{display:block;margin-top:6px}
.ft{display:flex;gap:14px;align-items:center;text-align:left;border:1px solid #2a2624;border-radius:14px;padding:12px;margin-top:10px;background:#100e0d}
.ft i{flex:none;width:52px;height:52px;border-radius:14px;border:1px solid #333;background:#1a1817;display:grid;place-items:center}
.ft b{display:block;font-size:16px}.ft small{color:#999;font-size:13px}
.arc{height:60px;margin:26px -40px 0;border-top:1px solid #6b5648;border-radius:50% 50% 0 0;box-shadow:0 -12px 30px -14px #8a6a52}
</style>`);
const s=$('login').querySelector('section:last-child'),first=$('login').querySelector('section');
first.insertAdjacentHTML('beforeend','<div class="line"></div>');
const h=document.querySelector('header span');
h.innerHTML='&#9776;&nbsp;&nbsp;&nbsp;'+ic('M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18zM3 12h18M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18',17)+' <span class="g">EN</span>';
const pw=$('pw'),w=document.createElement('div');w.className='pwb';pw.before(w);w.appendChild(pw);
w.insertAdjacentHTML('beforeend','<span>'+ic('M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12zM12 9a3 3 0 1 0 0 6a3 3 0 1 0 0-6z',20)+'</span>');
w.querySelector('span').onclick=()=>{$('eye').checked=pw.type=='password';pw.type=$('eye').checked?'text':'password'};
const go=$('go');go.previousElementSibling.classList.add('or');
if(!go.querySelector('svg'))go.innerHTML='<b style="color:#4285F4;font-size:20px">G</b>Continue with Google';
const legal=s.querySelector('p:last-child');
[['M9 8a3 3 0 1 0 6 0a3 3 0 1 0-6 0M6 19c0-4 3-5 6-5s6 1 6 5M4 9h1M19 9h1','Reach Job Seekers','Target the right candidates for your openings.'],
['M5 20v-6M12 20V10M19 20V5M4 9l6-5 3 2 6-4','Manage Campaigns','Create, track and optimize your ads in one place.'],
['M3 17l6-6 4 4 8-8M15 7h6v6','Grow Your Business','Get real insights and scale what works.']]
.forEach(c=>legal.insertAdjacentHTML('beforebegin',`<div class="ft"><i>${ic(c[0],26)}</i><div><b>${c[1]}</b><small>${c[2]}</small></div></div>`));
legal.insertAdjacentHTML('beforebegin','<div class="arc"></div>');
})();
;(function(){
if(innerWidth<900)return;
const box=document.getElementById('login'),L=box.querySelector('section'),R=box.querySelector('section:last-child');
R.querySelectorAll('.ft').forEach(c=>L.appendChild(c));
document.head.insertAdjacentHTML('beforeend',`<style>
body main{max-width:980px;padding:10px 30px 40px}
body main #login{display:grid;grid-template-columns:1fr 1fr;gap:60px;align-items:start}
#login h1{font-size:46px;white-space:nowrap}
#login section:last-child h2{margin-top:0}
#login .ft{margin-top:14px}
.arc{display:none}
</style>`);
})();
document.head.insertAdjacentHTML('beforeend',`<style>
@media(min-width:1200px){
html body>header{padding:28px 48px;font-size:17px}
html body main{max-width:1360px;min-height:calc(100vh - 90px);display:flex;align-items:center;padding:20px 48px}
html body main #login{width:100%;grid-template-columns:1.2fr 480px;gap:120px;align-items:center}
html body main #login h1{font-size:64px}
html body main #home{margin:auto}
}
@media(min-width:1800px){html body main,html body>header{zoom:1.2}
html body main{min-height:calc((100vh - 110px)/1.2)}}
</style>`);
document.head.insertAdjacentHTML('beforeend',`<style>
@media(min-width:1200px){
html body>header{padding:28px 48px;font-size:17px}
html body main{max-width:1360px;min-height:calc(100vh - 90px);display:flex;align-items:center;padding:20px 48px}
html body main #login{width:100%;grid-template-columns:1.2fr 480px;gap:120px;align-items:center}
html body main #login h1{font-size:64px}
html body main #home{margin:auto}
}
@media(min-width:1800px){html body main,html body>header{zoom:1.2}
html body main{min-height:calc((100vh - 110px)/1.2)}}
</style>`);
document.head.insertAdjacentHTML('beforeend',`<style>
@media(min-width:1200px){
html body>header{zoom:1}
html body main{zoom:1;max-width:1664px;padding:20px 32px;min-height:calc(100vh - 90px)}
html body main #login{grid-template-columns:52fr 48fr;gap:0}
html body main #login section{width:100%;margin:0 auto}
html body main #login section:last-child{max-width:560px}
html body main #login .ft{max-width:640px;margin-left:auto;margin-right:auto}
html body main #login h1{font-size:56px}
}
</style>`);
