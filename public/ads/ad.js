(function(){
const CL='https://api.cloudinary.com/v1_1/nhvjwqme/';
const box=document.createElement('div');
box.style.cssText='position:fixed;inset:0;z-index:99;background:#050505;color:#fff;overflow:auto;padding:24px;display:none';
box.innerHTML=`<div style="max-width:420px;margin:auto"><h2>Create Ad</h2>
<p class="g">Video (MP4, max 100MB)</p><input type="file" accept="video/*">
<video muted controls playsinline style="width:100%;max-height:45vh;margin-top:12px;display:none"></video>
<input type="text" class="tx" placeholder="Caption" maxlength="150">
<input type="text" class="bt" placeholder="Button text" maxlength="24" value="Advertise Now">
<input type="text" class="ln" placeholder="Link (https://...)" value="https://ads.urjobres.com">
<button class="w pub">Publish</button><button class="no">Cancel</button><p class="c st1"></p></div>`;
document.body.appendChild(box);
const q=s=>box.querySelector(s),file=q('input[type=file]'),vid=q('video'),pub=q('.pub'),no=q('.no'),say=t=>q('.st1').textContent=t;
window.addEventListener('click',e=>{
if(!e.target.closest('#app [data-a=new]'))return;
e.stopPropagation();box.style.display='block';say('');
},true);
no.onclick=()=>box.style.display='none';
file.onchange=()=>{const f=file.files[0];if(!f)return;vid.src=URL.createObjectURL(f);vid.style.display='block'};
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
if(f.size>100*1024*1024)return say('Video must be under 100MB.');
if(!/^https:\/\//.test(link))return say('Link must start with https://');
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
ad.createdAt=firebase.firestore.FieldValue.serverTimestamp();ad.status='approved';let live=true;
try{await db.collection('test_ads').add(ad)}catch(e){if(e.code!=='permission-denied')throw e;live=false;ad.status='pending';await db.collection('test_ads').add(ad)}
say(live?'Your ad is live! Close and reopen the app.':'Submitted! Your ad is waiting for review.');
}catch(e){say('Failed: '+e.message)}
pub.disabled=no.disabled=false;
};
})();
