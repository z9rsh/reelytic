import { initializeApp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, signInWithEmailAndPassword, createUserWithEmailAndPassword, signOut, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, collection, query, orderBy, limit, onSnapshot } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";
import { firebaseConfig } from "./firebase-config.js";
const $=id=>document.getElementById(id);
const configured=!firebaseConfig.apiKey.startsWith("PASTE_");
if(!configured){$("message").textContent="Configure v2/firebase-config.js using your Firebase Web app settings.";}
else {
 const app=initializeApp(firebaseConfig),auth=getAuth(app),db=getFirestore(app);
 $("signin").onclick=()=>signInWithEmailAndPassword(auth,$("email").value.trim(),$("password").value).catch(e=>$("message").textContent=e.message);
 $("signup").onclick=()=>createUserWithEmailAndPassword(auth,$("email").value.trim(),$("password").value).catch(e=>$("message").textContent=e.message);
 $("signout").onclick=()=>signOut(auth);
 let stop=null;
 onAuthStateChanged(auth,user=>{
  $("auth").hidden=!!user;$("dashboard").hidden=!user;
  if(stop){stop();stop=null;} if(!user)return;
  const q=query(collection(db,"users",user.uid,"sessions"),orderBy("startedAt","desc"),limit(100));
  stop=onSnapshot(q,snap=>{
   let ig=0,yt=0,rows=[];
   snap.forEach(d=>{const x=d.data(),sec=Number(x.durationSeconds)||0;if(x.app==="instagram")ig+=sec;if(x.app==="youtube")yt+=sec;rows.push(x)});
   $("ig").textContent=Math.round(ig/60)+" min";$("yt").textContent=Math.round(yt/60)+" min";$("count").textContent=rows.length;
   $("sessions").innerHTML=rows.length?rows.slice(0,30).map(x=>'<div class="session"><b>'+(x.app==="instagram"?"Instagram":"YouTube")+'</b> · '+Math.round((x.durationSeconds||0)/6)/10+' min <small>'+new Date(x.startedAt||Date.now()).toLocaleString()+'</small></div>').join(""):"No sessions yet. Sign in to the Android app and enable tracking.";
  },e=>$("message").textContent=e.message);
 });
}
