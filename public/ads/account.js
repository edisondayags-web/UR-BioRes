(function(){
const go=document.getElementById('go');
go.innerHTML='<b style="color:#4285F4;font-size:20px">G</b>Continue with JobRes account';
const el=document.getElementById('app');
let me=null;
function paint(){
const w=el.querySelector('.who');
if(!me||!w||w.dataset.jr)return;
w.dataset.jr=1;
const nm=w.querySelector('.nm'),av=w.querySelector('.av');
nm.textContent=me.name;
if(me.color)nm.insertAdjacentHTML('beforeend',' <svg width="1em" height="1em" viewBox="0 0 24 24" style="vertical-align:-.12em"><circle cx="12" cy="12" r="11" fill="'+me.color+'"/><path d="M7 12.5l3.5 3.5L17 9" fill="none" stroke="#fff" stroke-width="2.5"/></svg>');
if(me.photo){av.style.backgroundImage='url("'+me.photo+'")';av.querySelector('span').textContent=''}
}
new MutationObserver(paint).observe(el,{childList:true,subtree:true});
const s=document.createElement('script');
s.src='/__/firebase/10.12.2/firebase-firestore-compat.js';
s.onload=()=>firebase.auth().onAuthStateChanged(async u=>{
me=null;
if(!u)return;
let d={};
try{d=(await firebase.firestore().doc('users/'+u.uid).get()).data()||{}}catch(e){console.warn(e)}
if(firebase.auth().currentUser!==u)return;
let p=d.photo||u.photoURL||'';
if(p&&!/^(data:|http)/.test(p))p='data:image/jpeg;base64,'+p.replace(/\s/g,'');
me={name:d.nick||u.displayName||u.email,photo:p,color:d.badgeType=='gold'?'#ef4444':d.badge?'#3b82f6':''};
const w=el.querySelector('.who');if(w)delete w.dataset.jr;
paint();
});
document.body.appendChild(s);
})();
