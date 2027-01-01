(function(){
const CL='https://api.cloudinary.com/v1_1/nhvjwqme/';
const box=document.createElement('div');
box.style.cssText='position:fixed;inset:0;z-index:99;background:#050505;color:#fff;overflow:auto;padding:24px;display:none';
box.innerHTML=`<style>
@import url(https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap);
#adf,#adf input,#adf select,#adf button{font-family:Inter,sans-serif}
#adf .f:has([data-k=obj])>svg{width:36px;height:36px;padding:7px;background:#222;border-radius:8px}
#adf .mid{position:absolute;left:30%;top:3px;width:26px;height:26px;border-radius:50%;background:#fff}
#adf{max-width:460px;margin:auto;font-size:14px}
#adf *{box-sizing:border-box}
#adf svg{width:20px;height:20px;flex:none;fill:none;stroke:currentColor;stroke-width:1.8;stroke-linecap:round;stroke-linejoin:round;vertical-align:middle}
#adf small{color:#999;font-weight:400;font-size:12px}
#adf .l{display:flex;justify-content:space-between;align-items:center;font-weight:700;margin:22px 0 8px}
#adf .f{display:flex;align-items:center;gap:10px;height:52px;padding:0 12px;background:#141416;border:1px solid #2c2c30;border-radius:12px}
#adf .f input,#adf .f select{flex:1;width:100%;min-width:0;margin:0;padding:0;border:0;outline:0;background:transparent;color:#fff;font-size:15px}
#adf option{background:#141416}
#adf .row{display:flex;gap:12px}#adf .row>div{flex:1;min-width:0}
#adf .card{background:#141416;border:1px solid #2c2c30;border-radius:14px;padding:18px;text-align:center}
#adf input[type=file]{max-width:100%;margin:14px 0;color:#888}
#adf input::file-selector-button{background:#fff;color:#000;border:0;border-radius:10px;padding:11px 18px;font-weight:700;margin-right:12px}
#adf .dual{position:relative;height:32px}
#adf .bar,#adf .fill{position:absolute;top:13px;height:6px;border-radius:3px}
#adf .bar{left:0;right:0;background:#333}#adf .fill{background:#fff}
#adf .dual input{position:absolute;left:0;top:0;width:100%;height:32px;margin:0;background:none;pointer-events:none;-webkit-appearance:none}
#adf .dual input::-webkit-slider-thumb{-webkit-appearance:none;width:26px;height:26px;border-radius:50%;background:#fff;pointer-events:auto}
#adf .ticks{height:6px;margin:8px 30px 0;background:repeating-linear-gradient(90deg,#555 0 1px,transparent 1px 16px)}
#adf .mm{display:flex;justify-content:space-between}
#adf button{width:100%;height:56px;margin-top:16px;border-radius:12px;border:1px solid #2c2c30;font-size:16px;font-weight:700;background:#1c1c1f;color:#fff}
#adf .pub{background:#fff;color:#000}
#adf .back{width:44px;height:44px;flex:none;border-radius:50%;margin:0;padding:0}
</style><div id="adf">
<div style="display:flex;gap:14px;align-items:flex-start"><button class="back"><svg viewBox="0 0 24 24"><path d="M15 5l-7 7 7 7"/></svg></button><div style="flex:1"><h2 style="margin:0;font-size:28px">Create Ad</h2><small>Promote your video to reach more people across the Philippines.</small></div>
<svg viewBox="0 0 80 60" style="width:72px;height:54px;stroke:none;fill:#bbb"><ellipse cx="40" cy="24" rx="36" ry="12" transform="rotate(-25 40 24)" fill="none" stroke="#777"/><text x="40" y="36" text-anchor="middle" font-family="serif" font-size="32">ST</text><text x="46" y="54" text-anchor="middle" font-size="8" letter-spacing="2">UR JOBRES</text></svg></div>
<div class="l">Video<small>MP4, max 30 secs, 10MB</small></div>
<div class="card" style="border-style:dashed"><div style="width:64px;height:64px;margin:0 auto 12px;border-radius:50%;background:#222;display:flex;align-items:center;justify-content:center"><svg viewBox="0 0 24 24"><rect x="3" y="9" width="13" height="11" rx="2"/><path d="M16 13l5-3v9l-5-3M9.500 17v-5M7.500 14l2-2 2 2M9.500 6V2M7.500 4l2-2 2 2"/></svg></div><b style="font-size:17px">Upload your video</b><br><small>MP4 up to 10MB, max 30 secs</small><br><input type="file" accept="video/mp4"><video muted controls playsinline style="width:100%;max-height:45vh;display:none"></video><br><small>Your video will appear in Ads feed as a sponsored post.</small></div>
<div class="l">Caption<small class="cnt"></small></div><div class="f"><svg viewBox="0 0 24 24"><rect x="4" y="4" width="16" height="16" rx="2"/><path d="M8 10h8M8 14h5"/></svg><input class="tx" placeholder="Caption" maxlength="120"></div>
<div class="l">Button Text <svg viewBox="0 0 24 24"><rect x="4" y="4" width="16" height="16" rx="2"/><path d="M8 10h8M8 14h5"/></svg></div><div class="f"><svg viewBox="0 0 24 24"><path d="M3 10v4h4l9 5V5l-9 5zM19 9v6M7 14l1 6h3"/></svg><input class="bt" maxlength="24" value="Advertise Now"><svg viewBox="0 0 24 24" style="color:#555"><path d="M7 12h10M12 6v1M12 17v1"/></svg></div>
<div class="l">Destination URL <svg viewBox="0 0 24 24"><path d="M10 14a4 4 0 006 0l3-3a4 4 0 00-6-6l-1 1M14 10a4 4 0 00-6 0l-3 3a4 4 0 006 6l1-1"/></svg></div><div class="f"><svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18"/></svg><input class="ln" value="https://ads.urjobres.com"><span class="cp"><svg viewBox="0 0 24 24"><rect x="8" y="8" width="12" height="12" rx="2"/><path d="M4 16V6a2 2 0 012-2h10"/></svg></span></div>
<div class="row"><div><div class="l">Objective</div><div class="f"><svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="5"/><circle cx="12" cy="12" r="1"/></svg><select data-k="obj"><option>Awareness</option><option>Consideration</option><option>Conversion</option></select></div></div>
<div><div class="l">Budget (PHP)</div><div class="f">₱<input type="number" data-k="bud" min="1" value="499"><select data-k="per" style="flex:none;width:72px;border-left:1px solid #333;padding-left:8px"><option value="day">Daily</option><option value="life">Lifetime</option></select></div></div></div>
<div class="l">Audience Age<small class="ages"></small></div><div class="card"><div class="dual"><div class="bar"></div><div class="fill"></div><i class="mid"></i><input type="range" data-k="amin" min="18" max="65" value="18"><input type="range" data-k="amax" min="18" max="65" value="65"></div><div class="mm"><span class="lo"></span><span class="hi"></span></div><div class="ticks"></div><div class="mm"><small>Min</small><small>Max</small></div></div>
<div class="l">Location <svg viewBox="0 0 24 24"><path d="M12 21s-7-6-7-11a7 7 0 0114 0c0 5-7 11-7 11z"/><circle cx="12" cy="10" r="2.5"/></svg></div><div class="f"><svg viewBox="0 0 24 24"><path d="M12 21s-7-6-7-11a7 7 0 0114 0c0 5-7 11-7 11z"/><circle cx="12" cy="10" r="2.5"/></svg><select data-k="loc"><option>Philippines</option><option>Metro Manila</option><option>Cebu</option><option>Davao</option></select></div>
<div class="row"><div><div class="l">Tag</div><div class="f"><select data-k="tag"><option value="">None</option><option>Urgent</option><option>Featured</option></select></div></div>
<div><div class="l">Duration</div><div class="f"><select data-k="days"><option value="15">15 days</option><option value="30">30 days</option></select></div></div></div>
<div class="l">GoTyme Payment Reference Number<small><svg viewBox="0 0 24 24"><path d="M12 3l8 3v6c0 5-8 9-8 9s-8-4-8-9V6z"/></svg> Required to publish</small></div><div class="f"><svg viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 9h18M15 14h3"/></svg><input data-k="ref" maxlength="30" placeholder="Enter reference number"></div>
<p><small>Find this in your GoTyme transaction history after payment. <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7v1"/></svg></small></p>
<button class="pub"><svg viewBox="0 0 24 24"><path d="M5 15c-1 1-2 5-2 6 1 0 5-1 6-2M9 15l-3-3c3-6 8-9 15-9 0 7-3 12-9 15zM15 8v1"/></svg> Publish</button><button class="no">Cancel</button><p class="c st1"></p>
<p style="text-align:center"><small><svg viewBox="0 0 24 24"><rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 018 0v3"/></svg> By publishing, you agree to the <b style="color:#fff">Ads Terms &amp; Policies</b>.</small></p></div>`;
document.body.appendChild(box);
box.style.background='#050505 url(/ads/adbg4.webp) center/cover no-repeat';
const F=[...box.querySelectorAll('.tx,.bt,.ln,[data-k]')],K=e=>e.dataset.k||e.className,v=k=>box.querySelector('[data-k='+k+']').value.trim();
try{const s=JSON.parse(localStorage.getItem('ad_draft')||'{}');F.forEach(e=>{if(s[K(e)]!=null)e.value=s[K(e)]})}catch(e){}
box.addEventListener('input',()=>{try{localStorage.setItem('ad_draft',JSON.stringify(Object.fromEntries(F.map(e=>[K(e),e.value]))))}catch(e){}});
const q=s=>box.querySelector(s),file=q('input[type=file]'),vid=q('video'),pub=q('.pub'),no=q('.no'),say=t=>q('.st1').textContent=t;
q('.back').onclick=()=>no.click();
q('.cp').onclick=()=>navigator.clipboard.writeText(q('.ln').value);
const upd=()=>{const a=+v('amin'),b=+v('amax'),f=q('.fill'),pc=n=>(n-18)/47*100;f.style.left=pc(Math.min(a,b))+'%';f.style.width=Math.abs(pc(b)-pc(a))+'%';q('.lo').textContent=a;q('.hi').textContent=b;q('.ages').textContent=a+' - '+b+' years';q('.cnt').textContent=q('.tx').value.length+' / 120'};
box.addEventListener('input',upd);upd();
window.addEventListener('click',e=>{
if(!e.target.closest('#app [data-a=new]'))return;
e.stopPropagation();box.style.display='block';say('');
},true);
no.onclick=()=>box.style.display='none';
file.onchange=()=>{const f=file.files[0];if(!f)return;const bad_=m=>{file.value='';vid.removeAttribute('src');vid.style.display='none';alert(m)};if(f.size>10*1024*1024)return bad_('Video must be 10MB or less.');vid.onloadedmetadata=()=>{if(vid.duration>30.5)bad_('Video must be 30 seconds or less.')};vid.src=URL.createObjectURL(f);vid.style.display='block'};
const up=(type,data,pct)=>new Promise((ok,bad)=>{
const x=new XMLHttpRequest(),fd=new FormData();
fd.append('upload_preset','urjobres');fd.append('file',data);
x.open('POST',CL+type+'/upload');
if(pct)x.upload.onprogress=e=>e.lengthComputable&&pct(Math.round(e.loaded/e.total*100));
x.onload=()=>{let r={};try{r=JSON.parse(x.responseText)}catch(e){}r.secure_url?ok(r.secure_url):bad(new Error(r.error?r.error.message:'Upload failed '+x.status))};
x.onerror=()=>bad(new Error('Upload failed. Check your connection or try another video.'));
x.send(fd);
});
pub.onclick=async()=>{
const f=file.files[0],link=q('.ln').value.trim();
if(!f)return say('Please choose a video first.');
if(f.size>10*1024*1024)return say('Video must be 10MB or less.');if(vid.duration>30.5)return say('Video must be 30 seconds or less.');if(!v('ref'))return say('Please enter your GoTyme reference number.');
if(!/^https:\/\//.test(link))return say('Link must start with https://');
if(!(+v('bud')>0))return say('Please enter a budget.');
if(+v('amin')>+v('amax'))return say('Please check the age range.');
pub.disabled=no.disabled=true;
try{
const u=firebase.auth().currentUser,db=firebase.firestore();
const d=(await db.doc('users/'+u.uid).get()).data()||{};
let logo=d.photo||u.photoURL||'';
if(logo&&!/^(data:|http)/.test(logo))logo='data:image/jpeg;base64,'+logo.replace(/\s/g,'');
if(logo.startsWith('data:'))logo=await up('image',logo);
const video=await up('video',f,p=>say('Uploading '+p+'%'));
const ad={ownerUid:u.uid,name:d.nick||u.displayName||'',verified:!!(d.badge||d.badgeType=='gold'),video,text:q('.tx').value.trim(),button:q('.bt').value.trim()||'Learn more',link};
if(logo)ad.logo=logo;
ad.objective=v('obj');ad.budget='₱'+v('bud')+(v('per')==='day'?' / day':' lifetime');ad.age=v('amin')+' - '+v('amax');ad.location=v('loc');ad.days=+v('days');if(v('tag'))ad.tag=v('tag');
if(v('ref'))ad.payment='GoTyme Ref: '+v('ref')+' (unverified)';
ad.createdAt=firebase.firestore.FieldValue.serverTimestamp();ad.status='approved';let live=true;
try{await db.collection('test_ads').add(ad)}catch(e){if(e.code!=='permission-denied')throw e;live=false;ad.status='pending';await db.collection('test_ads').add(ad)}
say(live?'Your ad is live! Close and reopen the app.':'Submitted! Your ad is waiting for review.');
localStorage.removeItem('ad_draft');
}catch(e){say('Failed: '+e.message)}
pub.disabled=no.disabled=false;
};
})();
