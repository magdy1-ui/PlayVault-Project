const API='http://localhost:9090';   // the API Gateway: the only backend entry point
let tok=localStorage.pv_tok||null, me=JSON.parse(localStorage.pv_me||'null'), CART=0, GM=null, CATS=[], G={}, U={}, D={}, OPTS=[], cur='';
const PAY={}, F={s:'',p:'',a:'',c:'',sort:''}, iv={}, $=s=>document.querySelector(s);
const esc=s=>String(s??'').replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
const M=n=>Number(n).toFixed(2)+' EGP', role=()=>me&&me.role, dt=s=>s?new Date(s).toLocaleString():'';
const ic=n=>`<svg class="ic"><use href="#i-${n}"/></svg>`, gname=id=>(GM&&GM[id])||'Game #'+id;
const compatLabel=c=>c==='PS4'?'PS4':c==='PS5'?'PS5':'PS4 & PS5';
function toast(m,bad){const t=$('#t');t.textContent=m;t.className=bad?'bad':'';t.style.display='block';clearTimeout(t.h);t.h=setTimeout(()=>t.style.display='none',3800);}

/* ---------- Continuous 60fps Ambient Retro-Cyber Background Engine ---------- */
(function initAmbientBg(){
  const cvs=document.getElementById('bg-canvas');
  if(!cvs)return;
  const ctx=cvs.getContext('2d');
  let w=0,h=0,dpr=1;
  const glyphs=['△','○','✕','□'];
  const particles=[];
  const symbols=[];

  function resize(){
    dpr=Math.min(window.devicePixelRatio||1,2);
    w=window.innerWidth;
    h=window.innerHeight;
    cvs.width=w*dpr;
    cvs.height=h*dpr;
    ctx.setTransform(dpr,0,0,dpr,0,0);
  }
  resize();
  window.addEventListener('resize',resize);

  const count=Math.min(54,Math.max(26,Math.floor((window.innerWidth*window.innerHeight)/26000)));
  for(let i=0;i<count;i++){
    particles.push({
      x:Math.random()*window.innerWidth,
      y:Math.random()*window.innerHeight,
      vx:(Math.random()-0.5)*0.32,
      vy:-0.15-Math.random()*0.38,
      r:1.2+Math.random()*1.8,
      isGreen:i%2===0
    });
  }
  for(let i=0;i<14;i++){
    symbols.push({
      ch:glyphs[i%4],
      x:Math.random()*window.innerWidth,
      y:Math.random()*window.innerHeight,
      vy:-0.18-Math.random()*0.28,
      vx:(Math.random()-0.5)*0.16,
      rot:Math.random()*Math.PI*2,
      vrot:(Math.random()-0.5)*0.006,
      size:15+Math.random()*14,
      isGreen:i%2===0
    });
  }

  let t0=0;
  function frame(ts){
    const dtSec=Math.min((ts-t0)/1000||0.016,0.05);
    t0=ts;
    const time=ts*0.001;
    const dark=document.documentElement.dataset.theme!=='light';

    ctx.clearRect(0,0,w,h);

    // 1. Smoothly drifting ambient aurora orbs
    const g1x=w*0.5+Math.sin(time*0.35)*w*0.24;
    const g1y=h*0.86+Math.cos(time*0.28)*h*0.08;
    const grad1=ctx.createRadialGradient(g1x,g1y,10,g1x,g1y,Math.max(w,h)*0.55);
    if(dark){
      grad1.addColorStop(0,'rgba(163,230,53,0.16)');
      grad1.addColorStop(0.5,'rgba(101,163,13,0.06)');
      grad1.addColorStop(1,'rgba(6,9,14,0)');
    }else{
      grad1.addColorStop(0,'rgba(124,58,237,0.12)');
      grad1.addColorStop(0.5,'rgba(124,58,237,0.04)');
      grad1.addColorStop(1,'rgba(247,246,252,0)');
    }
    ctx.fillStyle=grad1;
    ctx.fillRect(0,0,w,h);

    const g2x=w*0.22+Math.cos(time*0.25)*w*0.18;
    const g2y=h*0.24+Math.sin(time*0.32)*h*0.12;
    const grad2=ctx.createRadialGradient(g2x,g2y,10,g2x,g2y,Math.max(w,h)*0.45);
    if(dark){
      grad2.addColorStop(0,'rgba(168,85,247,0.14)');
      grad2.addColorStop(0.6,'rgba(168,85,247,0.03)');
      grad2.addColorStop(1,'rgba(6,9,14,0)');
    }else{
      grad2.addColorStop(0,'rgba(101,163,13,0.10)');
      grad2.addColorStop(1,'rgba(247,246,252,0)');
    }
    ctx.fillStyle=grad2;
    ctx.fillRect(0,0,w,h);

    // 2. Subtle cyber constellation particles + connecting lines
    const greenRGB=dark?'163,230,53':'101,163,13';
    const purpleRGB=dark?'168,85,247':'124,58,237';

    for(let i=0;i<particles.length;i++){
      const p=particles[i];
      p.x+=p.vx*(dtSec*60);
      p.y+=p.vy*(dtSec*60);
      if(p.y<-10){p.y=h+10;p.x=Math.random()*w;}
      if(p.x<-10)p.x=w+10;
      if(p.x>w+10)p.x=-10;

      ctx.beginPath();
      ctx.arc(p.x,p.y,p.r,0,Math.PI*2);
      ctx.fillStyle=`rgba(${p.isGreen?greenRGB:purpleRGB},${dark?0.48:0.36})`;
      ctx.fill();

      for(let j=i+1;j<particles.length;j++){
        const q=particles[j];
        const dx=p.x-q.x,dy=p.y-q.y;
        const dist=Math.hypot(dx,dy);
        if(dist<125){
          ctx.beginPath();
          ctx.moveTo(p.x,p.y);
          ctx.lineTo(q.x,q.y);
          ctx.strokeStyle=`rgba(${p.isGreen?greenRGB:purpleRGB},${(1-dist/125)*(dark?0.14:0.11)})`;
          ctx.lineWidth=1;
          ctx.stroke();
        }
      }
    }

    // 3. Drifting retro PlayStation glyphs
    ctx.textAlign='center';
    ctx.textBaseline='middle';
    for(const s of symbols){
      s.x+=s.vx*(dtSec*60);
      s.y+=s.vy*(dtSec*60);
      s.rot+=s.vrot*(dtSec*60);
      if(s.y<-30){s.y=h+30;s.x=Math.random()*w;}
      if(s.x<-30)s.x=w+30;
      if(s.x>w+30)s.x=-30;

      ctx.save();
      ctx.translate(s.x,s.y);
      ctx.rotate(s.rot);
      ctx.font=`800 ${s.size}px Orbitron, monospace`;
      ctx.fillStyle=`rgba(${s.isGreen?greenRGB:purpleRGB},${dark?0.09:0.08})`;
      ctx.fillText(s.ch,0,0);
      ctx.restore();
    }

    requestAnimationFrame(frame);
  }
  requestAnimationFrame(frame);
})();

/* Global tactile ripple + custom dropdown outside-click handler */
document.addEventListener('click',e=>{
  if(!e.target.closest('[data-dd]'))document.querySelectorAll('[data-dd].open').forEach(x=>x.classList.remove('open'));
  const btn=e.target.closest('.b,button,.ib,.pl');
  if(!btn||btn.disabled||btn.classList.contains('pv-dd-btn'))return;
  const r=btn.getBoundingClientRect(),s=document.createElement('span');
  const sz=Math.max(r.width,r.height);
  s.className='rpl';
  s.style.cssText=`width:${sz}px;height:${sz}px;left:${e.clientX-r.left-sz/2}px;top:${e.clientY-r.top-sz/2}px`;
  btn.appendChild(s);
  setTimeout(()=>s.remove(),520);
});
document.addEventListener('keydown',e=>{
  if(e.key==='Escape')document.querySelectorAll('[data-dd].open').forEach(x=>x.classList.remove('open'));
});

/* ---------- Refined Custom Dropdown Component ---------- */
function dropdown({name='',value='',opts=[],placeholder='Select…',req=false,onChange=''}){
  const strVal=String(value??'');
  const found=opts.find(([k])=>String(k)===strVal);
  const label=found?found[1]:placeholder;
  return `<div class="pv-dd" data-dd ${onChange?`data-cb="${esc(onChange)}"`:''}>
    ${name?`<input type="hidden" name="${esc(name)}" value="${esc(strVal)}" ${req?'data-req="1"':''}>`:''}
    <button type="button" class="pv-dd-btn" onclick="toggleDD(this,event)">
      <span class="pv-dd-val ${found?'':'ph-txt'}">${esc(label)}</span>
      <svg class="pv-dd-arr" viewBox="0 0 24 24"><path d="M6 9l6 6 6-6"/></svg>
    </button>
    <div class="pv-dd-menu" role="listbox">
      ${opts.map(([k,t])=>{
        const on=String(k)===strVal;
        return `<div class="pv-dd-opt ${on?'on':''}" role="option" data-val="${esc(String(k))}" onclick="pickDD(this,event)">
          <span>${esc(t)}</span>
          <svg class="pv-dd-chk" viewBox="0 0 24 24"><path d="M20 6L9 17l-5-5"/></svg>
        </div>`;
      }).join('')}
    </div>
  </div>`;
}
function toggleDD(btn,e){
  e.stopPropagation();
  const dd=btn.closest('[data-dd]');
  const wasOpen=dd.classList.contains('open');
  document.querySelectorAll('[data-dd].open').forEach(x=>x.classList.remove('open'));
  if(!wasOpen)dd.classList.add('open');
}
function pickDD(opt,e){
  e.stopPropagation();
  const dd=opt.closest('[data-dd]');
  const val=opt.dataset.val;
  const txt=opt.querySelector('span').textContent;
  const inp=dd.querySelector('input[type=hidden]');
  if(inp)inp.value=val;
  const vEl=dd.querySelector('.pv-dd-val');
  vEl.textContent=txt;
  vEl.classList.remove('ph-txt');
  dd.querySelectorAll('.pv-dd-opt').forEach(x=>x.classList.toggle('on',x===opt));
  dd.classList.remove('open');
  const cb=dd.dataset.cb;
  if(cb&&typeof window[cb]==='function')window[cb](val);
}

/* ---------- Credentials Parsing & Structured Read-Only Form Renderer ---------- */
function parseCred(c){
  if(c&&typeof c==='object'&&(c.email||c.password||c.twoFactorCodes)){
    return {email:c.email||'',password:c.password||'',twoFactorCodes:c.twoFactorCodes||''};
  }
  const raw=(c&&c.accountCredentials)?String(c.accountCredentials).trim():String(c||'').trim();
  if(raw.startsWith('{')){
    try{
      const j=JSON.parse(raw);
      return {email:j.email||'',password:j.password||'',twoFactorCodes:j.twoFactorCodes||''};
    }catch{}
  }
  if(raw.includes('|')){
    const [e='',p='',t='']=raw.split('|').map(x=>x.trim());
    return {email:e,password:p,twoFactorCodes:t};
  }
  if(raw.includes(':')){
    const [e='',p='',t='']=raw.split(':').map(x=>x.trim());
    return {email:e,password:p,twoFactorCodes:t};
  }
  return {email:raw,password:'',twoFactorCodes:''};
}
function copyText(txt,label='Copied'){
  navigator.clipboard?.writeText(txt).then(()=>toast(label+' to clipboard')).catch(()=>toast('Copy failed',1));
}
function togglePwdBox(btn,encodedPwd){
  const box=btn.closest('.cred-row').querySelector('.cred-val');
  const shown=btn.dataset.shown==='1';
  btn.dataset.shown=shown?'0':'1';
  box.textContent=shown?'••••••••••••':decodeURIComponent(encodedPwd);
}
function renderCredForms(list,optMap={}){
  if(!list||!list.length)return `<p class="mut">No website-visible credentials for this order.</p>`;
  return list.map((item,idx)=>{
    const p=parseCred(item);
    const optTitle=optMap[item.productOptionId]||`Account #${idx+1}`;
    const fullBundle=`Email: ${p.email}\nPassword: ${p.password}${p.twoFactorCodes?'\n2FA Codes: '+p.twoFactorCodes:''}`;
    return `<div class="cred-card">
      <div class="cred-hd">
        <span>${esc(optTitle)}</span>
        <button type="button" class="b sm s" onclick="copyText(decodeURIComponent('${encodeURIComponent(fullBundle)}'),'All details copied')">${ic('copy')} Copy All</button>
      </div>
      <div class="cred-field">
        <span class="cred-lbl">Account Email</span>
        <div class="cred-row">
          <div class="cred-val">${esc(p.email||'-')}</div>
          ${p.email?`<button type="button" class="ib" title="Copy email" onclick="copyText(decodeURIComponent('${encodeURIComponent(p.email)}'),'Email copied')">${ic('copy')}</button>`:''}
        </div>
      </div>
      <div class="cred-field">
        <span class="cred-lbl">Account Password</span>
        <div class="cred-row">
          <div class="cred-val">${esc(p.password||'-')}</div>
          ${p.password?`<button type="button" class="ib" data-shown="1" title="Show / Hide password" onclick="togglePwdBox(this,'${encodeURIComponent(p.password)}')">${ic('eye')}</button>
          <button type="button" class="ib" title="Copy password" onclick="copyText(decodeURIComponent('${encodeURIComponent(p.password)}'),'Password copied')">${ic('copy')}</button>`:''}
        </div>
      </div>
      <div class="cred-field">
        <span class="cred-lbl">2-Step Verification Codes</span>
        <div class="cred-row">
          <div class="cred-codes ${p.twoFactorCodes?'':'empty-2fa'}">${esc(p.twoFactorCodes||'No 2FA backup codes provided')}</div>
          ${p.twoFactorCodes?`<button type="button" class="ib" title="Copy 2FA codes" onclick="copyText(decodeURIComponent('${encodeURIComponent(p.twoFactorCodes)}'),'2FA codes copied')">${ic('copy')}</button>`:''}
        </div>
      </div>
    </div>`;
  }).join('');
}

async function api(p,m='GET',b){
  const fd=b instanceof FormData;
  const r=await fetch(API+p,{method:m,headers:{...(b&&!fd?{'Content-Type':'application/json'}:{}),...(tok?{Authorization:'Bearer '+tok}:{})},body:b?(fd?b:JSON.stringify(b)):undefined});
  let d=null;try{d=await r.json();}catch{}
  if(!r.ok)throw new Error((d&&(d.errors?Object.entries(d.errors).map(([k,v])=>k+': '+v).join(', '):d.message))||'Something went wrong ('+r.status+')');
  return d;
}
async function A(fn){try{await fn();}catch(e){toast(e.message,1);}}
function theme(t){document.documentElement.dataset.theme=t;localStorage.pv_theme=t;}
theme(localStorage.pv_theme||'dark');
function flip(){theme(document.documentElement.dataset.theme=='dark'?'light':'dark');head();}

/* ---------- Dual-Neon Half-and-Half Logo SVG ---------- */
function brandLogo(big=false){
  const sz=big?48:34;
  return `<svg class="logo-mark" style="width:${sz}px;height:${sz}px" viewBox="0 0 48 48" fill="none">
    <defs>
      <linearGradient id="pvSplit" x1="0" y1="0" x2="48" y2="48" gradientUnits="userSpaceOnUse">
        <stop offset="0%" stop-color="#a3e635"/>
        <stop offset="49%" stop-color="#a3e635"/>
        <stop offset="51%" stop-color="#a855f7"/>
        <stop offset="100%" stop-color="#a855f7"/>
      </linearGradient>
    </defs>
    <rect x="3" y="9" width="42" height="30" rx="11" fill="rgba(8,12,18,0.9)" stroke="url(#pvSplit)" stroke-width="3"/>
    <path d="M24 10V38" stroke="url(#pvSplit)" stroke-width="1.4" stroke-dasharray="2 2" opacity="0.65"/>
    <path d="M12 24H18M15 21V27" stroke="#a3e635" stroke-width="2.6" stroke-linecap="round"/>
    <circle cx="31.5" cy="21.5" r="2" fill="#a855f7"/>
    <circle cx="35.5" cy="25.5" r="2" fill="#a855f7"/>
    <circle cx="28.5" cy="25.5" r="1.6" fill="#a3e635"/>
  </svg>`;
}

/* ---------- layout ---------- */
function head(){
  const r=role(),L=[['','pad','Store']];
  if(r=='CUSTOMER')L.push(['orders','clip','My orders']);
  if(r=='EMPLOYEE')L.push(['pool','box','Order pool'],['mine','truck','My deliveries'],['history','check','History']);
  if(r=='ADMIN')L.push(['admin/games','pad','Games'],['admin/inventory','box','Inventory'],['admin/orders','chart','Sales'],['admin/users','users','Users'],['admin/discounts','tag','Discounts']);
  const dark=document.documentElement.dataset.theme=='dark';
  $('#hd').innerHTML=`<a class="logo" href="#/">${brandLogo(false)}<span class="logo-txt"><span class="logo-g">PLAY</span><span class="logo-p">VAULT</span></span></a><nav>${L.map(([h,i,t])=>`<a href="#/${h}" class="${cur==h?'on':''}">${ic(i)}<span>${t}</span></a>`).join('')}</nav>
  <div class="hr"><button class="ib" title="Switch light / dark" onclick="flip()">${ic(dark?'sun':'moon')}</button>
  ${r=='CUSTOMER'?`<a class="ib" href="#/cart" title="Cart">${ic('cart')}${CART?`<i class="bd">${CART}</i>`:''}</a>`:''}
  ${me?`<button type="button" class="u" title="My Profile" onclick="A(profileModal)">${ic('user')}<span>${esc(me.fullName)}</span></button><a class="ib" href="#/logout" title="Log out">${ic('logout')}</a>`:`<a class="b s" href="#/login">${ic('login')}<span>Log in</span></a><a class="b" href="#/register">Sign up</a>`}</div>`;
}
async function profileModal(){
  const u=await api('/api/users/me');
  me=u;localStorage.pv_me=JSON.stringify(me);head();
  modal('My Profile',
    `<div class="op" style="border-top:0;padding-top:0;margin-bottom:10px"><span class="mut">${esc(u.email)}</span>${chip(u.role)}</div>`+
    fld('Full name','fullName',{value:u.fullName,req:1})+
    fld('Phone (11 digits)','phone',{type:'tel',value:u.phone,pattern:'[0-9]{11}',minlength:11,maxlength:11,ph:'01XXXXXXXXX',req:1}),
    async f=>{
      const fullName=String(f.get('fullName')||'').trim();
      const phone=String(f.get('phone')||'').trim();
      if(!fullName)throw new Error('Full name is required');
      if(!/^\d{11}$/.test(phone))throw new Error('Phone number must be exactly 11 digits');
      const updated=await api('/api/users/me','PUT',{fullName,phone});
      me=updated;localStorage.pv_me=JSON.stringify(me);
      return 'Profile updated';
    }
  );
}
function modal(title,body,submit,label='Save'){
  const d=document.createElement('div');d.className='ov';
  d.innerHTML=`<form class="md"><div class="mh"><b>${title}</b><button type="button" class="ib" data-x>${ic('x')}</button></div>${body}<div class="ma"><button type="button" class="b s" data-x>${submit?'Cancel':'Close'}</button>${submit?`<button class="b">${label}</button>`:''}</div></form>`;
  document.body.append(d);const f=d.querySelector('form');
  d.querySelectorAll('[data-x]').forEach(x=>x.onclick=()=>d.remove());
  f.onsubmit=async e=>{
    e.preventDefault();
    const missing=Array.from(f.querySelectorAll('input[data-req="1"]')).find(inp=>!inp.value);
    if(missing){
      toast('Please select an option',1);
      missing.closest('[data-dd]')?.classList.add('open');
      return;
    }
    const b=f.querySelector('.ma .b:last-child');b.disabled=true;
    try{const m=await submit(new FormData(f));d.remove();toast(m||'Saved');route();}catch(err){toast(err.message,1);b.disabled=false;}
  };
}
const sure=(msg,fn)=>modal('Please confirm',`<p>${msg}</p>`,async()=>{await fn();return 'Done';},'Confirm');
function fld(l,n,o={}){
  const v=esc(o.value??'');
  const extra=[
    o.req?'required':'',
    o.pattern?`pattern="${esc(o.pattern)}"`:'',
    o.minlength!=null?`minlength="${o.minlength}"`:'',
    o.maxlength!=null?`maxlength="${o.maxlength}"`:'',
    o.step?`step="${o.step}" min="${o.min??0}"`:'',
    o.type==='tel'?`inputmode="numeric" oninput="this.value=this.value.replace(/\D/g,'').slice(0,11)"`:''
  ].filter(Boolean).join(' ');
  const i=o.opts?dropdown({name:n,value:o.value??'',opts:o.opts,placeholder:'Select…',req:!!o.req})
   :o.area?`<textarea name="${n}" rows="3" placeholder="${esc(o.ph||'')}">${v}</textarea>`
   :`<input name="${n}" type="${o.type||'text'}" value="${v}" placeholder="${esc(o.ph||'')}" ${extra}>`;
  return `<div class="f"><span>${l}</span>${i}</div>`;
}
const chip=s=>`<span class="chip ${['DELIVERED','COMPLETED','AVAILABLE'].includes(s)?'ok':['CANCELLED','EXPIRED','PAYMENT_FAILED','SOLD'].includes(s)?'bad':''}">${s.replaceAll('_',' ')}</span>`;
const empty=(t,cta='')=>`<div class="card empty">${ic('pad')}<p>${t}</p>${cta}</div>`;
const img=g=>g.hasImage?`<img src="${API}/api/games/${g.id}/image?v=${iv[g.id]||0}" alt="" loading="lazy">`:`<div class="ph">${ic('pad')}</div>`;
async function names(){if(!GM){GM={};try{(await api(role()=='ADMIN'?'/api/games/manage':'/api/games')).forEach(g=>GM[g.id]=g.name);}catch{}}}
async function cartCount(){if(role()=='CUSTOMER'){try{CART=(await api('/api/carts/me')).items.reduce((a,i)=>a+i.quantity,0);}catch{}}else CART=0;}

/* ---------- store & interactive showcase deck ---------- */
let HERO_LIST=[], HERO_IDX=0, HERO_TIMER=null;
function onCatFilter(v){setF('c',v);}
function onSortFilter(v){setF('sort',v);}
function scrollToVault(){document.getElementById('vault-shop')?.scrollIntoView({behavior:'smooth'});}
function renderHeroDeck(){
  const box=document.getElementById('vs-deck-slot');
  if(!box)return;
  if(!HERO_LIST.length){
    box.innerHTML=`<div class="vs-cartridge" onclick="scrollToVault()">
      <div class="vs-cart-top"><span>PLAYVAULT PASS</span><span>PS4 // PS5</span></div>
      <div class="vs-cart-img"><div class="ph">${brandLogo(true)}</div><span class="tg">Digital Vault</span></div>
      <div class="vs-cart-body">
        <div class="vs-cart-title">Primary · Secondary · Full</div>
      </div>
    </div>`;
    return;
  }
  const g=HERO_LIST[HERO_IDX%HERO_LIST.length];
  const plats=[...new Set((g.options||[]).map(o=>o.platform))].join(' · ')||compatLabel(g.compatibility);
  box.innerHTML=`<div class="vs-cartridge" onclick="location.hash='#/game/${g.id}'">
    <div class="vs-cart-top"><span>FEATURED #0${(HERO_IDX%HERO_LIST.length)+1}</span><span>${esc(plats)}</span></div>
    <div class="vs-cart-img">${img(g)}<span class="tg">${esc(g.categoryName)}</span></div>
    <div class="vs-cart-body">
      <div class="vs-cart-title">${esc(g.name)}</div>
    </div>
  </div>
  ${HERO_LIST.length>1?`<div class="vs-dots">${HERO_LIST.map((_,i)=>`<button type="button" class="vs-dot ${i===(HERO_IDX%HERO_LIST.length)?'on':''}" onclick="setHeroIdx(${i},event)" aria-label="Slide ${i+1}"></button>`).join('')}</div>`:''}`;
}
function setHeroIdx(i,e){if(e)e.stopPropagation();HERO_IDX=i;renderHeroDeck();}
async function home(){
  const p=new URLSearchParams();if(F.s)p.set('search',F.s);if(F.p)p.set('platform',F.p);if(F.a)p.set('accountType',F.a);if(F.c)p.set('categoryId',F.c);
  const [rawGames,c]=await Promise.all([api('/api/games?'+p),api('/api/categories')]);
  const g=[...rawGames];
  const minP=x=>x.options.length?Math.min(...x.options.map(o=>Number(o.price))):Infinity;
  if(F.sort==='price_asc')g.sort((a,b)=>minP(a)-minP(b));
  else if(F.sort==='price_desc')g.sort((a,b)=>minP(b)-minP(a));
  else if(F.sort==='name_asc')g.sort((a,b)=>a.name.localeCompare(b.name));
  const pl=(k,v,l)=>`<button class="pl ${F[k]==v?'on':''}" onclick="setF('${k}','${v}')">${l}</button>`;
  const catOpts=[['','All categories'],...c.map(x=>[String(x.id),x.name])];
  const sortOpts=[['','Featured'],['price_asc','Price: Low → High'],['price_desc','Price: High → Low'],['name_asc','Name: A → Z']];
  $('#app').innerHTML=`<section class="vault-stage">
    <div class="vs-copy">
      <div class="hero-badge"><i class="hero-dot"></i> PS4 &amp; PS5 Digital Storefront</div>
      <h1>Unlock Your Next <em>PlayStation</em> World</h1>
      <div class="vs-actions">
        <button type="button" class="b" onclick="scrollToVault()">${ic('pad')} Explore Vault</button>
        <button type="button" class="b s" onclick="setF('p',F.p==='PS5'?'':'PS5')">${F.p==='PS5'?'Showing PS5 ✓':'PS5 Exclusives'}</button>
        <button type="button" class="b s" onclick="setF('a',F.a==='FULL'?'':'FULL')">${F.a==='FULL'?'Showing Full ✓':'Full Accounts'}</button>
      </div>
    </div>
    <div class="vs-deck">
      <div class="vs-orbit"></div>
      <span class="vs-glyph g1">△</span>
      <span class="vs-glyph g2">○</span>
      <span class="vs-glyph g3">✕</span>
      <span class="vs-glyph g4">□</span>
      <div id="vs-deck-slot" style="width:100%;display:flex;flex-direction:column;align-items:center"></div>
    </div>
  </section>
  <div class="shop" id="vault-shop"><aside class="card side-flt"><h4>Search</h4><input placeholder="Game name…" value="${esc(F.s)}" onchange="setF('s',this.value)">
  <h4>Platform</h4>${pl('p','','All')}${pl('p','PS4','PS4')}${pl('p','PS5','PS5')}
  <h4>Account type</h4>${pl('a','','All')}${['PRIMARY','SECONDARY','FULL'].map(x=>pl('a',x,x[0]+x.slice(1).toLowerCase())).join('')}
  <h4>Category</h4>${dropdown({value:F.c,opts:catOpts,placeholder:'All categories',onChange:'onCatFilter'})}
  <h4>Sort by</h4>${dropdown({value:F.sort,opts:sortOpts,placeholder:'Featured',onChange:'onSortFilter'})}</aside>
  <div class="grid">${g.map((x,idx)=>card(x,idx)).join('')||empty('No games match your filters yet.')}</div></div>`;

  HERO_LIST=g.slice(0,5);
  HERO_IDX=0;
  renderHeroDeck();
  clearInterval(HERO_TIMER);
  if(HERO_LIST.length>1){
    HERO_TIMER=setInterval(()=>{
      if(!document.getElementById('vs-deck-slot')){clearInterval(HERO_TIMER);return;}
      HERO_IDX=(HERO_IDX+1)%HERO_LIST.length;
      renderHeroDeck();
    },4200);
  }
}
function setF(k,v){F[k]=v;home();}
const fmtP=n=>Number(n).toLocaleString('en-US',{maximumFractionDigits:2});
function card(g,idx=0){
  const activeOpts=(g.options||[]).filter(o=>o.active!==false);
  const prices=activeOpts.map(o=>Number(o.price));
  const lo=prices.length?Math.min(...prices):null;
  const hi=prices.length?Math.max(...prices):null;
  const priceTxt=lo==null?'Coming soon':(lo===hi?`${fmtP(lo)} EGP`:`${fmtP(lo)} EGP – ${fmtP(hi)} EGP`);
  const cLbl=compatLabel(g.compatibility);
  return `<article class="gc" style="animation-delay:${Math.min(idx*0.04,0.32)}s" onclick="location.hash='#/game/${g.id}'">
    <div class="im">
      ${img(g)}
      <div class="gc-badges"><span class="tg">${esc(g.categoryName)}</span><span class="tg-plat">${esc(cLbl)}</span></div>
    </div>
    <div class="gb">
      <h3>${esc(g.name)}</h3>
      <div class="gc-price ${lo==null?'soon':''}">${priceTxt}</div>
      <button type="button" class="b gc-buy">Buy Now</button>
    </div>
  </article>`;
}

let GD_PLAT='';
function setGdPlat(id,p){GD_PLAT=p;gameDetail(id,true);}
async function gameDetail(id,keepFilter=false){
  if(!keepFilter)GD_PLAT='';
  const g=await api('/api/games/'+id);
  const cLbl=compatLabel(g.compatibility);
  const allOpts=(g.options||[]).filter(o=>o.active!==false);
  const hasPS4=allOpts.some(o=>o.platform==='PS4');
  const hasPS5=allOpts.some(o=>o.platform==='PS5');
  const multiPlat=hasPS4&&hasPS5;
  const shownOpts=GD_PLAT?allOpts.filter(o=>o.platform===GD_PLAT):allOpts;

  const typeInfo={
    PRIMARY:{title:'Primary Account',desc:'Activate as primary on your console and play directly from your own personal PSN account.'},
    SECONDARY:{title:'Secondary Account',desc:'Play directly using the provided PlayStation account while connected to the internet.'},
    FULL:{title:'Full Account',desc:'Complete account ownership with full email, password, and 2-step verification codes.'}
  };

  const order={PRIMARY:1,SECONDARY:2,FULL:3};
  shownOpts.sort((a,b)=>(a.platform===b.platform?0:a.platform==='PS5'?-1:1)||((order[a.accountType]||9)-(order[b.accountType]||9)));

  const bgUrl=g.hasImage?`${API}/api/games/${g.id}/image?v=${iv[g.id]||0}`:'';
  const mediaHtml=g.hasImage
    ?`<div class="gd-media"><img src="${bgUrl}" alt="${esc(g.name)}"></div>`
    :`<div class="gd-media"><div class="ph">${ic('pad')}</div></div>`;

  const platTabs=multiPlat?`<div class="gd-ptabs">
    <button type="button" class="pl ${GD_PLAT===''?'on':''}" onclick="setGdPlat(${g.id},'')">All (${allOpts.length})</button>
    <button type="button" class="pl ${GD_PLAT==='PS5'?'on':''}" onclick="setGdPlat(${g.id},'PS5')">PS5</button>
    <button type="button" class="pl ${GD_PLAT==='PS4'?'on':''}" onclick="setGdPlat(${g.id},'PS4')">PS4</button>
  </div>`:'';

  const optsHtml=shownOpts.length?shownOpts.map(o=>{
    const meta=typeInfo[o.accountType]||{title:o.accountType,desc:''};
    const soldOut=o.available===false;
    return `<div class="gd-opt">
      <div class="gd-opt-l">
        <div class="gd-opt-top">
          <span class="chip">${esc(o.platform)}</span>
          <span class="gd-opt-name">${esc(meta.title)}</span>
          ${soldOut?'<span class="chip bad">Sold Out</span>':'<span class="chip ok">In Stock</span>'}
        </div>
        <div class="gd-opt-sub">${esc(meta.desc)}</div>
      </div>
      <div class="gd-opt-r">
        <span class="gd-opt-price">${M(o.price)}</span>
        <button type="button" class="b sm" ${soldOut?'disabled':''} onclick="A(()=>addCart(${o.id}))">${soldOut?'Sold out':ic('cart')+' Add to Cart'}</button>
      </div>
    </div>`;
  }).join(''):empty('No buying options added for this console yet.');

  $('#app').innerHTML=`<div class="gd-back"><a class="b s sm" href="#/">← Back to Store</a></div>
  <div class="gd-wrap">
    ${mediaHtml}
    <div class="gd-info">
      <div class="gd-tags">
        <span class="chip">${esc(g.categoryName)}</span>
        <span class="chip ok">${esc(cLbl)}</span>
      </div>
      <h1 class="gd-title">${esc(g.name)}</h1>
      <p class="gd-desc">${esc(g.description||'No description provided for this game.')}</p>
      <div class="gd-opt-hd">
        <h3>Choose Account Edition</h3>
        ${platTabs}
      </div>
      <div class="gd-list">${optsHtml}</div>
    </div>
  </div>`;
}
async function addCart(id){
  if(role()!='CUSTOMER')throw new Error('Please log in with a customer account to buy');
  await api('/api/carts/me/items','POST',{productOptionId:id,quantity:1});toast('Added to your cart');await cartCount();head();
}
async function cart(){
  const c=await api('/api/carts/me');
  if(!c.items.length){$('#app').innerHTML=`<h2>${ic('cart')} Your cart</h2>`+empty('Your cart is empty.','<a class="b" href="#/">Browse games</a>');return;}
  $('#app').innerHTML=`<h2>${ic('cart')} Your cart</h2><div class="two"><div>${c.items.map(i=>`<div class="card ci"><div><b>${esc(i.gameName)}</b><div class="mut">${i.platform} · ${i.accountType.toLowerCase()} · ${M(i.unitPrice)}</div></div>
  <div class="qt"><button class="ib" onclick="A(()=>qty(${i.itemId},${i.quantity-1}))">−</button><b>${i.quantity}</b><button class="ib" onclick="A(()=>qty(${i.itemId},${i.quantity+1}))">+</button></div>
  <b>${M(i.lineTotal)}</b><button class="ib d" title="Remove" onclick="A(()=>qty(${i.itemId},0))">${ic('trash')}</button></div>`).join('')}</div>
  <aside class="card sum"><h3>Order summary</h3><div class="rw"><span>Subtotal</span><b>${M(c.subtotal)}</b></div><input id="dc" placeholder="Discount code"><button class="b s" onclick="A(chk)">${ic('tag')} Apply code</button>
  <p class="mut">The discount is applied when you check out.</p><button class="b lg" onclick="A(checkout)">${ic('card')} Checkout</button></aside></div>`;
}
async function qty(id,q){if(q<1)await api('/api/carts/me/items/'+id,'DELETE');else await api('/api/carts/me/items/'+id,'PUT',{quantity:q});route();}
async function chk(){const d=await api('/api/discounts/validate/'+encodeURIComponent($('#dc').value));toast('Valid code: '+d.percentage+'% off');}
async function checkout(){const c=$('#dc').value.trim();await api('/api/orders/checkout','POST',c?{discountCode:c}:{});toast('Order placed. Pay within 15 minutes.');location.hash='#/orders';}

/* ---------- orders ---------- */
const ST=['PENDING_PAYMENT','AWAITING_DELIVERY','IN_DELIVERY','DELIVERED'],LB=['Placed','Paid','In delivery','Delivered'];
function line(s){
  if(['CANCELLED','EXPIRED','PAYMENT_FAILED'].includes(s))return chip(s);
  const k=({PAYMENT_PROCESSING:0,PAID:1,COMPLETED:3})[s]??ST.indexOf(s);
  return `<div class="steps">${LB.map((l,i)=>`<div class="st ${i<=k?'on':''}"><i></i>${l}</div>`).join('')}</div>`;
}
function oc(o,act=''){
  const contact=(o.customerEmail||o.customerPhone)?`<div class="op" style="background:color-mix(in srgb,var(--bg2) 80%,transparent);padding:8px 10px;border-radius:10px;margin:6px 0"><span><b>Customer:</b> ${esc(o.customerName||'#'+o.customerId)}</span><span class="mut"><b>Email:</b> ${esc(o.customerEmail||'-')} &nbsp;|&nbsp; <b>Phone:</b> ${esc(o.customerPhone||'-')}</span></div>`:'';
  return `<div class="card"><div class="tl" style="margin:0"><b>${esc(o.orderNumber)}</b><span class="mut">${dt(o.createdAt)}${o.employeeId?' · handled by employee #'+o.employeeId:''}</span></div>${line(o.status)}${contact}
  ${o.items.map(i=>`<div class="op"><span>${esc(gname(i.gameId))} <span class="mut">${i.platform} · ${i.accountType.toLowerCase()} × ${i.quantity}</span></span><b>${M(i.lineTotal)}</b></div>`).join('')}
  <div class="op"><b>Total ${M(o.totalAmount)}</b><span class="mut">${+o.discountAmount?'Discount −'+M(o.discountAmount):''}</span></div>${act?`<div class="ma" style="justify-content:flex-start">${act}</div>`:''}</div>`;
}
function custAct(o){
  if(['PENDING_PAYMENT','PAYMENT_PROCESSING'].includes(o.status)){
    const p=PAY[o.id];
    return (p?`<span class="mut">Sandbox payment:</span><button class="b sm" onclick="A(()=>sim(${o.id},true))">${ic('check')} Simulate success</button><button class="b sm s" onclick="A(()=>sim(${o.id},false))">${ic('x')} Simulate failure</button>`
      :`<button class="b" onclick="A(()=>pay(${o.id}))">${ic('card')} Pay now</button>`)+`<button class="b s" onclick="sure('Cancel this order?',()=>api('/api/orders/${o.id}/cancel','POST'))">Cancel</button>`;
  }
  if(['DELIVERED','COMPLETED'].includes(o.status)){
    const hasFull=o.items.some(i=>i.accountType=='FULL');
    if(hasFull)return `<button class="b" onclick="A(()=>info(${o.id}))">${ic('eye')} View Full account</button>`;
    return `<span class="mut">Delivered — our employee will contact you directly with access (credentials are hidden on website for Primary/Secondary accounts).</span>`;
  }
  return '';
}
async function orders(){
  await names();const o=await api('/api/orders/my');
  $('#app').innerHTML=`<div class="tl"><h2>${ic('clip')} My orders</h2><button class="b s" onclick="route()">Refresh</button></div>`+(o.map(x=>oc(x,custAct(x))).join('')||empty('No orders yet.','<a class="b" href="#/">Start shopping</a>'));
}
async function pay(id){const p=await api('/api/payments','POST',{orderId:id});if(p.paymentUrl.startsWith('mock://')){PAY[id]=p;toast('Sandbox payment created');}else window.open(p.paymentUrl,'_blank');route();}
async function sim(id,ok){await api(`/api/payments/${PAY[id].id}/simulate?success=${ok}`,'POST');delete PAY[id];toast(ok?'Payment confirmed':'Payment failed');route();}
async function info(id){
  const d=await api(`/api/orders/${id}/delivery-info`);
  const note=d.message?`<p class="mut" style="margin:0 0 12px">${esc(d.message)}</p>`:'';
  modal('Your Full Account Details',note+renderCredForms(d.accounts));
}

/* ---------- employee ---------- */
async function showList(title,url,act){
  await names();const o=await api(url);
  $('#app').innerHTML=`<div class="tl"><h2>${title}</h2><button class="b s" onclick="route()">Refresh</button></div>`+(o.map(x=>oc(x,act(x))).join('')||empty('Nothing here right now.'));
}
const pool=()=>showList(ic('box')+' Order pool','/api/employee/orders/pool',o=>`<button class="b" onclick="A(()=>claim(${o.id}))">${ic('check')} Pick this order</button>`);
const mine=()=>showList(ic('truck')+' My deliveries','/api/employee/orders/mine',o=>`<button class="b s" onclick="A(()=>creds(${o.id}))">${ic('eye')} Show account</button><button class="b" onclick="sure('Mark this order as delivered?',()=>api('/api/employee/orders/${o.id}/deliver','POST'))">${ic('check')} Mark delivered</button>`);
const hist=()=>showList(ic('check')+' Delivered by me','/api/employee/orders/history',()=>'');
async function claim(id){await api(`/api/employee/orders/${id}/claim`,'POST');toast('Order picked. Find it in My deliveries.');route();}
async function creds(id){
  const c=await api(`/api/employee/orders/${id}/credentials`);
  modal('Account Credentials to Deliver',renderCredForms(c));
}

/* ---------- Retro Arcade Auth Stage Wrapper & Subtle 3D Tilt ---------- */
function authStage(hudTag,title,sub,innerHtml,onsubmit,mode=''){
  const tabs=mode?`<div class="auth-tabs"><a href="#/login" class="${mode==='login'?'on':''}">Log In</a><a href="#/register" class="${mode==='register'?'on':''}">Sign Up</a></div>`:'';
  $('#app').innerHTML=`<div class="auth-stage" onmousemove="tiltAuth(event)" onmouseleave="resetAuth()">
    <div class="arcade-ring"></div>
    <div class="orbit-icons" aria-hidden="true"><span>△</span><span>○</span><span>✕</span><span>□</span></div>
    <form class="card auth" id="auth-card" onsubmit="${onsubmit}">
      <div class="vault-beam"></div>
      <span class="v-brk tl"></span><span class="v-brk tr"></span><span class="v-brk bl"></span><span class="v-brk br"></span>
      <div class="auth-hud"><span class="live"><i class="hero-dot"></i> ${hudTag}</span><span>PLAYVAULT</span></div>
      ${tabs}
      <div class="auth-pad">${brandLogo(true)}</div>
      <h2>${title}</h2>
      <p class="auth-sub">${sub}</p>
      <div class="auth-body">${innerHtml}</div>
    </form>
  </div>`;
}
function tiltAuth(e){
  const c=$('#auth-card');if(!c)return;
  const r=c.getBoundingClientRect();
  const dx=(e.clientX-(r.left+r.width/2))/r.width;
  const dy=(e.clientY-(r.top+r.height/2))/r.height;
  c.style.transform=`rotateY(${(dx*4.5).toFixed(2)}deg) rotateX(${(-dy*4.5).toFixed(2)}deg)`;
}
function resetAuth(){const c=$('#auth-card');if(c)c.style.transform='rotateY(0deg) rotateX(0deg)';}

/* ---------- login / register / forgot password ---------- */
function login(){
  authStage(
    'MEMBER SIGN IN',
    'Welcome back',
    'Sign in to access your PlayStation vault & digital orders.',
    `${fld('Email or phone','identifier',{req:1})}${fld('Password','password',{type:'password',req:1})}<button class="b lg">Log In</button><p class="auth-foot mut"><a href="#/forgot-password">Forgot password?</a> &nbsp;·&nbsp; New here? <a href="#/register">Create account</a></p>`,
    'doLogin(event)',
    'login'
  );
}
let FP={step:1,email:'',otp:''};
function forgot(){
  if(FP.step===1){
    authStage(
      'RESET PASSWORD · STEP 1',
      'Forgot password',
      'Enter your account email (Customer, Employee, or Admin). We will email a 6-digit OTP code.',
      `${fld('Email','email',{type:'email',value:FP.email,req:1})}<button class="b lg">Send OTP to Email</button><p class="auth-foot mut"><a href="#/login">← Back to login</a></p>`,
      'doForgotSend(event)'
    );
  }else if(FP.step===2){
    authStage(
      'VERIFY EMAIL · STEP 2',
      'Verify OTP',
      `Enter the 6-digit OTP sent to <b>${esc(FP.email)}</b>.`,
      `${fld('6-digit OTP','otp',{req:1})}<button class="b lg">Verify OTP</button><p class="auth-foot mut"><a href="#/forgot-password" onclick="FP.step=1;forgot();return false;">Resend / use another email</a></p>`,
      'doForgotVerify(event)'
    );
  }else{
    authStage(
      'NEW PASSWORD · STEP 3',
      'Set new password',
      `OTP verified for <b>${esc(FP.email)}</b>. Choose your new password.`,
      `${fld('New password (min 6)','newPassword',{type:'password',req:1})}${fld('Confirm new password','confirmPassword',{type:'password',req:1})}<button class="b lg">Save New Password</button>`,
      'doForgotReset(event)'
    );
  }
}
function doForgotSend(e){e.preventDefault();const f=new FormData(e.target);A(async()=>{
  const email=f.get('email').trim();
  const r=await api('/api/auth/forgot-password','POST',{email});
  FP={step:2,email,otp:''};
  toast(r.message);forgot();
});}
function doForgotVerify(e){e.preventDefault();const f=new FormData(e.target);A(async()=>{
  const otp=f.get('otp').trim();
  const r=await api('/api/auth/verify-otp','POST',{email:FP.email,otp});
  FP.otp=otp;FP.step=3;toast(r.message);forgot();
});}
function doForgotReset(e){e.preventDefault();const f=new FormData(e.target);A(async()=>{
  const p1=f.get('newPassword'),p2=f.get('confirmPassword');
  if(p1!==p2)throw new Error('Passwords do not match');
  const r=await api('/api/auth/reset-password','POST',{email:FP.email,otp:FP.otp,newPassword:p1});
  FP={step:1,email:'',otp:''};
  toast(r.message);location.hash='#/login';
});}
function doLogin(e){e.preventDefault();const f=new FormData(e.target);A(async()=>{
  const d=await api('/api/auth/login','POST',{identifier:f.get('identifier'),password:f.get('password')});
  tok=d.token;me=d.user;localStorage.pv_tok=tok;localStorage.pv_me=JSON.stringify(me);toast('Welcome, '+me.fullName);
  location.hash=me.role=='EMPLOYEE'?'#/pool':me.role=='ADMIN'?'#/admin/orders':'#/';});}
function register(){
  authStage(
    'NEW ACCOUNT',
    'Create account',
    'Join PlayVault to unlock PS4 & PS5 digital game accounts.',
    `${fld('Full name','fullName',{req:1})}${fld('Email','email',{type:'email',req:1})}${fld('Phone (11 digits)','phone',{type:'tel',pattern:'[0-9]{11}',minlength:11,maxlength:11,ph:'01XXXXXXXXX',req:1})}${fld('Password (min 6)','password',{type:'password',req:1})}<button class="b lg">Sign Up</button><p class="auth-foot mut">Already have an account? <a href="#/login">Log in</a></p>`,
    'doReg(event)',
    'register'
  );
}
function doReg(e){e.preventDefault();const f=new FormData(e.target);A(async()=>{
  const data=Object.fromEntries(f);
  data.phone=String(data.phone||'').trim();
  if(!/^\d{11}$/.test(data.phone))throw new Error('Phone number must be exactly 11 digits');
  await api('/api/auth/register','POST',data);
  toast('Account created. Please log in.');location.hash='#/login';
});}

/* ---------- admin ---------- */
async function aGames(){
  const [g,c]=await Promise.all([api('/api/games/manage'),api('/api/categories')]);CATS=c;G=Object.fromEntries(g.map(x=>[x.id,x]));
  $('#app').innerHTML=`<div class="tl"><h2>${ic('pad')} Games</h2><span><button class="b s" onclick="catModal()">${ic('plus')} Category</button> <button class="b" onclick="gameModal()">${ic('plus')} New game</button></span></div>
  <div class="card" style="overflow:auto">${g.length?`<table class="tb"><tr><th></th><th>Game</th><th>Compatibility</th><th>Options</th><th></th></tr>${g.map(x=>`<tr><td class="th">${img(x)}</td>
  <td><b>${esc(x.name)}</b><div class="mut">${esc(x.categoryName)} ${x.active?'':'<span class="chip bad">hidden</span>'}</div></td>
  <td><span class="chip ok">${esc(compatLabel(x.compatibility))}</span></td>
  <td>${x.options.map(o=>`<div class="op2"><span><b>${o.platform}</b> ${o.accountType.toLowerCase()} · <b>${M(o.price)}</b></span> ${o.active?'':'<span class="chip bad">hidden</span>'} <button class="ib" title="Change price" onclick="priceModal(${o.id},${o.price})">${ic('edit')}</button> <button class="ib" title="${o.active?'Hide option':'Show option'}" onclick="toggleOption(${o.id},${!!o.active})">${ic(o.active?'off':'eye')}</button></div>`).join('')||'<span class="mut">No options yet</span>'}</td>
  <td class="ac"><button class="ib" title="Add option" onclick="optModal(${x.id})">${ic('plus')}</button> <button class="ib" title="Edit game" onclick="gameModal(${x.id})">${ic('edit')}</button>
  <button class="ib" title="${x.active?'Hide':'Show'}" onclick="toggleGame(${x.id})">${ic(x.active?'off':'eye')}</button></td></tr>`).join('')}</table>`:empty('No games yet. Create a category, then add your first game.')}</div>`;
}
function catModal(){modal('New category',fld('Name','name',{req:1})+fld('Description','description'),async f=>{await api('/api/categories','POST',{name:f.get('name'),description:f.get('description')});return 'Category created';});}
function gameModal(id){
  if(!CATS.length)return toast('Create a category first',1);
  const g=id?G[id]:{name:'',description:'',categoryId:'',compatibility:'BOTH',hasImage:false};
  const compatOpts=[['PS4','PS4 Only'],['PS5','PS5 Only'],['BOTH','PS4 & PS5 (Compatible with both)']];
  modal(id?'Edit game':'New game',
    fld('Name','name',{value:g.name,req:1})+
    fld('Description','description',{value:g.description,area:1})+
    fld('Category','categoryId',{value:g.categoryId,opts:CATS.map(c=>[c.id,c.name]),req:1})+
    fld('Console Compatibility','compatibility',{value:g.compatibility||'BOTH',opts:compatOpts,req:1})+
    `<label class="f"><span>Cover image</span><div class="up"><img id="pv" ${g.hasImage?`src="${API}/api/games/${id}/image?v=${iv[id]||0}"`:'hidden'}><input type="file" name="file" accept="image/png,image/jpeg,image/webp,image/gif" onchange="prev(this)"></div><small class="mut">Recommended: 800 × 880 px or 1000 × 1000 px (box art). PNG, JPG, WEBP or GIF, up to 3 MB.</small></label>`,
    async f=>{const r=await api(id?'/api/games/'+id:'/api/games',id?'PUT':'POST',{name:f.get('name'),description:f.get('description'),categoryId:+f.get('categoryId'),compatibility:f.get('compatibility')});
      const file=f.get('file');if(file&&file.size){const x=new FormData();x.append('file',file);await api(`/api/games/${r.id}/image`,'POST',x);iv[r.id]=Date.now();}
      return id?'Game updated':'Game created';});
}
function prev(i){const f=i.files[0];if(f){const p=$('#pv');p.src=URL.createObjectURL(f);p.hidden=false;}}
function optModal(id){
  const g=G[id];
  const platOpts=g.compatibility==='PS4'?[['PS4','PS4']]:g.compatibility==='PS5'?[['PS5','PS5']]:[['PS4','PS4'],['PS5','PS5']];
  const defPlat=platOpts.length===1?platOpts[0][0]:'';
  modal('Add option for '+esc(g.name),
    fld('Platform','platform',{value:defPlat,opts:platOpts,req:1})+
    fld('Account type','accountType',{opts:[['PRIMARY','Primary'],['SECONDARY','Secondary'],['FULL','Full account']],req:1})+
    fld('Price (EGP)','price',{type:'number',step:'0.01',min:'0.01',req:1}),
    async f=>{await api(`/api/games/${id}/options`,'POST',{platform:f.get('platform'),accountType:f.get('accountType'),price:+f.get('price')});return 'Option added';});
}
function priceModal(id,cur){modal('Change price',fld('New price (EGP)','price',{type:'number',step:'0.01',min:'0.01',value:cur,req:1}),async f=>{await api(`/api/product-options/${id}/price`,'PUT',{price:+f.get('price')});return 'Price updated';});}
function toggleOption(id,active){sure(active?'Hide this option from the store?':'Show this option in the store again?',()=>api(`/api/product-options/${id}/${active?'deactivate':'activate'}`,'PATCH'));}
function toggleGame(id){const g=G[id];sure(g.active?`Hide <b>${esc(g.name)}</b> from the store? Past orders are kept.`:`Show <b>${esc(g.name)}</b> in the store again?`,()=>api(`/api/games/${id}/${g.active?'deactivate':'activate'}`,'PATCH'));}

let INV_GAMES={};
async function aInv(){
  const [s,i,g]=await Promise.all([api('/api/inventory/summary'),api('/api/inventory'),api('/api/games/manage')]);
  INV_GAMES=Object.fromEntries(g.map(x=>[x.id,x]));
  const O={},GMap={};
  g.forEach(x=>{
    x.options.forEach(o=>{
      O[o.id]=x.name+' — '+o.platform+' '+o.accountType.toLowerCase();
      GMap[o.id]={optionId:o.id,gameId:x.id,gameName:x.name,compatibility:x.compatibility,platform:o.platform,accountType:o.accountType,price:o.price,AVAILABLE:0,RESERVED:0,SOLD:0};
    });
  });
  OPTS=Object.entries(O);
  i.forEach(x=>{
    if(!GMap[x.productOptionId])GMap[x.productOptionId]={optionId:x.productOptionId,gameId:null,gameName:'Option #'+x.productOptionId,compatibility:'BOTH',platform:'-',accountType:'-',price:null,AVAILABLE:0,RESERVED:0,SOLD:0};
    GMap[x.productOptionId][x.status]=(GMap[x.productOptionId][x.status]||0)+1;
  });
  const rows=Object.values(GMap).sort((a,b)=>a.gameName.localeCompare(b.gameName)||a.platform.localeCompare(b.platform)||a.accountType.localeCompare(b.accountType));
  const noOptGames=g.filter(x=>!x.options||!x.options.length);
  $('#app').innerHTML=`<div class="tl"><h2>${ic('box')} Inventory by Game &amp; Account Type</h2><button class="b" onclick="stockModal()">${ic('plus')} Add stock / price</button></div>
  <div class="stats">${Object.entries(s).map(([k,v])=>`<div class="card stat"><span class="mut">${k}</span><b>${v}</b></div>`).join('')}</div>
  <div class="card" style="overflow:auto">${rows.length?`<table class="tb"><tr><th>Game</th><th>Platform</th><th>Account Type</th><th>Price</th><th>Available</th><th>Reserved</th><th>Sold</th><th></th></tr>${rows.map(r=>{
    return `<tr><td><b>${esc(r.gameName)}</b></td><td>${esc(r.platform)}</td><td>${chip(r.accountType)}</td><td><b>${r.price!=null?M(r.price):'-'}</b></td><td><b style="color:var(--ok)">${r.AVAILABLE}</b></td><td>${r.RESERVED}</td><td>${r.SOLD}</td><td class="ac"><button class="b sm s" onclick="stockModal(${r.optionId},${r.gameId||''})">${ic('plus')} Stock</button></td></tr>`;
  }).join('')}</table>`:empty('No priced options or stock yet. Click "Add stock / price" to set a price and add an account.')}</div>
  ${noOptGames.length?`<div class="card"><h3>Games Ready for Pricing &amp; Stock</h3><div class="gd-list">${noOptGames.map(x=>`<div class="gd-opt"><div class="gd-opt-l"><div class="gd-opt-top"><span class="gd-opt-name">${esc(x.name)}</span><span class="chip ok">${esc(compatLabel(x.compatibility))}</span></div><div class="gd-opt-sub">${esc(x.categoryName)} · No price options added yet</div></div><button type="button" class="b sm" onclick="stockModal('',${x.id})">${ic('plus')} Set Price &amp; Add Stock</button></div>`).join('')}</div></div>`:''}`;
}

function onStockGameChange(gid){
  const g=INV_GAMES[gid];
  const platSlot=document.getElementById('st-plat-slot');
  if(!platSlot)return;
  if(!g){
    platSlot.innerHTML=dropdown({name:'platform',value:'',opts:[['PS4','PS4'],['PS5','PS5']],placeholder:'Select platform…',req:true,onChange:'syncStockPrice'});
    syncStockPrice();
    return;
  }
  const platOpts=g.compatibility==='PS4'?[['PS4','PS4']]:g.compatibility==='PS5'?[['PS5','PS5']]:[['PS4','PS4'],['PS5','PS5']];
  const defP=platOpts.length===1?platOpts[0][0]:'PS5';
  platSlot.innerHTML=dropdown({name:'platform',value:defP,opts:platOpts,placeholder:'Select platform…',req:true,onChange:'syncStockPrice'});
  syncStockPrice();
}

function syncStockPrice(){
  const form=document.querySelector('.md');
  if(!form)return;
  const gid=form.querySelector('input[name="gameId"]')?.value;
  const plat=form.querySelector('input[name="platform"]')?.value;
  const accType=form.querySelector('input[name="accountType"]')?.value;
  const priceInp=form.querySelector('input[name="price"]');
  const hint=document.getElementById('st-price-hint');
  if(!priceInp||!hint)return;
  const g=INV_GAMES[gid];
  const existing=(g&&plat&&accType)?(g.options||[]).find(o=>o.platform===plat&&o.accountType===accType):null;
  if(existing){
    priceInp.value=existing.price;
    priceInp.required=false;
    hint.textContent=`Existing option #${existing.id} (${plat} ${accType.toLowerCase()}) — current price ${M(existing.price)}. Leave as-is or edit to update.`;
  }else{
    if(priceInp.dataset.auto==='1')priceInp.value='';
    priceInp.required=true;
    hint.textContent=(g&&plat&&accType)
      ?`New option for ${g.name} (${plat} ${accType.toLowerCase()}) — enter price in EGP to create it.`
      :'Select game, platform, and account type to set or view price.';
  }
  priceInp.dataset.auto='1';
}

function stockModal(preOptionId='',preGameId=''){
  const gamesList=Object.values(INV_GAMES);
  if(!gamesList.length)return toast('Create a game first',1);
  let initGid=preGameId?String(preGameId):'';
  let initPlat='';
  let initType='PRIMARY';
  if(preOptionId){
    for(const g of gamesList){
      const found=(g.options||[]).find(o=>String(o.id)===String(preOptionId));
      if(found){initGid=String(g.id);initPlat=found.platform;initType=found.accountType;break;}
    }
  }
  if(!initGid&&gamesList.length)initGid=String(gamesList[0].id);
  const g0=INV_GAMES[initGid];
  const platOpts0=g0?(g0.compatibility==='PS4'?[['PS4','PS4']]:g0.compatibility==='PS5'?[['PS5','PS5']]:[['PS4','PS4'],['PS5','PS5']]):[['PS4','PS4'],['PS5','PS5']];
  if(!initPlat)initPlat=platOpts0.length===1?platOpts0[0][0]:'PS5';

  const gameOpts=gamesList.map(g=>[String(g.id),`${g.name} (${compatLabel(g.compatibility)})`]);
  const typeOpts=[['PRIMARY','Primary'],['SECONDARY','Secondary'],['FULL','Full account']];

  modal(
    'Add Account & Price to Inventory',
    `<div class="f"><span>Game</span>${dropdown({name:'gameId',value:initGid,opts:gameOpts,placeholder:'Select game…',req:true,onChange:'onStockGameChange'})}</div>`+
    `<div class="f"><span>Console Platform</span><div id="st-plat-slot">${dropdown({name:'platform',value:initPlat,opts:platOpts0,placeholder:'Select platform…',req:true,onChange:'syncStockPrice'})}</div></div>`+
    `<div class="f"><span>Account Type</span>${dropdown({name:'accountType',value:initType,opts:typeOpts,placeholder:'Select account type…',req:true,onChange:'syncStockPrice'})}</div>`+
    `<div class="f"><span>Price (EGP)</span><input name="price" type="number" step="0.01" min="0.01" placeholder="e.g. 450.00" oninput="this.dataset.auto='0'"><small id="st-price-hint" class="mut" style="display:block;margin-top:4px"></small></div>`+
    fld('Account Email','accEmail',{type:'email',ph:'psn.account@example.com',req:1})+
    fld('Account Password','accPassword',{type:'text',ph:'Account password',req:1})+
    fld('2-Step Verification Codes','acc2fa',{area:1,ph:'Enter 2FA backup codes (e.g. 4829-1034, 9912-4401)'}),
    async f=>{
      const gid=+f.get('gameId');
      const plat=f.get('platform');
      const accType=f.get('accountType');
      const priceVal=Number(f.get('price'));
      const g=INV_GAMES[gid];
      let opt=(g&&g.options)?g.options.find(o=>o.platform===plat&&o.accountType===accType):null;
      if(!opt){
        if(!priceVal||priceVal<=0)throw new Error('Enter a valid price (greater than 0)');
        opt=await api(`/api/games/${gid}/options`,'POST',{platform:plat,accountType:accType,price:priceVal});
      }else if(priceVal>0 && Number(opt.price)!==priceVal){
        opt=await api(`/api/product-options/${opt.id}/price`,'PUT',{price:priceVal});
      }
      const payload=JSON.stringify({
        email:String(f.get('accEmail')||'').trim(),
        password:String(f.get('accPassword')||'').trim(),
        twoFactorCodes:String(f.get('acc2fa')||'').trim()
      });
      await api('/api/inventory','POST',{productOptionId:opt.id,accountCredentials:payload});
      return 'Account added to inventory';
    }
  );
  setTimeout(syncStockPrice,0);
}

let SF={preset:'30d',from:new Date(Date.now()-30*864e5).toISOString().slice(0,10),to:new Date().toISOString().slice(0,10),status:''};
function onOrderStatusFilter(v){SF.status=v;aOrders();}
function setSalesPreset(p){
  const now=new Date(),to=now.toISOString().slice(0,10);
  let from=to;
  if(p==='7d')from=new Date(Date.now()-7*864e5).toISOString().slice(0,10);
  else if(p==='30d')from=new Date(Date.now()-30*864e5).toISOString().slice(0,10);
  else if(p==='year')from=now.getFullYear()+'-01-01';
  else if(p==='all')from='2020-01-01';
  SF={...SF,preset:p,from,to};aOrders();
}
async function aOrders(){
  await names();
  const [st,sa,o]=await Promise.all([api('/api/admin/orders/stats'),api(`/api/admin/reports/sales?from=${SF.from}&to=${SF.to}`),api('/api/admin/orders'+(SF.status?'?status='+SF.status:''))]);
  const bs=sa.bestSeller?`${esc(gname(sa.bestSeller.gameId))} <div class="mut" style="font-size:12px;font-weight:400">${sa.bestSeller.unitsSold} sold · ${M(sa.bestSeller.revenue)}</div>`:'No sales yet';
  const topTbl=sa.topGames&&sa.topGames.length?`<div class="card" style="overflow:auto"><h3>Top Selling Games</h3><table class="tb"><tr><th>#</th><th>Game</th><th>Units Sold</th><th>Revenue</th></tr>${sa.topGames.map((t,idx)=>`<tr><td>${idx+1}</td><td><b>${esc(gname(t.gameId))}</b></td><td>${t.unitsSold}</td><td><b>${M(t.revenue)}</b></td></tr>`).join('')}</table></div>`:'';
  const accCards=sa.salesByAccountType?Object.entries(sa.salesByAccountType).map(([k,v])=>`<div class="card stat"><span class="mut">${k} sold</span><b>${v}</b></div>`).join(''):'';
  const platCards=sa.salesByPlatform?Object.entries(sa.salesByPlatform).map(([k,v])=>`<div class="card stat"><span class="mut">${k} sold</span><b>${v}</b></div>`).join(''):'';
  const presets=[['today','Today'],['7d','7 Days'],['30d','30 Days'],['year','This Year'],['all','All Time']];
  const stOpts=[['','All Order Statuses'],['PENDING_PAYMENT','Pending Payment'],['AWAITING_DELIVERY','Awaiting Delivery'],['IN_DELIVERY','In Delivery'],['DELIVERED','Delivered'],['CANCELLED','Cancelled'],['EXPIRED','Expired']];
  $('#app').innerHTML=`<h2>${ic('chart')} Orders &amp; Sales Analytics</h2>
    <div class="flt">
      <div class="flt-p">${presets.map(([k,l])=>`<button class="${SF.preset===k?'on':''}" onclick="setSalesPreset('${k}')">${l}</button>`).join('')}</div>
      <div class="flt-d">
        <label class="flt-f"><span>From</span><input type="date" id="sf-from" value="${SF.from}"></label>
        <label class="flt-f"><span>To</span><input type="date" id="sf-to" value="${SF.to}"></label>
        <button class="b sm" onclick="SF={...SF,preset:'custom',from:$('#sf-from').value,to:$('#sf-to').value};aOrders()">Apply Filter</button>
      </div>
    </div>
  <div class="stats">
    <div class="card stat"><span class="mut">Revenue</span><b>${M(sa.revenue)}</b></div>
    <div class="card stat"><span class="mut">Paid orders</span><b>${sa.paidOrders}</b></div>
    <div class="card stat"><span class="mut">Avg order value</span><b>${M(sa.averageOrderValue||0)}</b></div>
    <div class="card stat"><span class="mut">Units sold</span><b>${sa.totalUnitsSold||0}</b></div>
    <div class="card stat"><span class="mut">Discounts given</span><b>${M(sa.totalDiscounts||0)}</b></div>
    <div class="card stat"><span class="mut">Best-seller game</span><b style="font-size:15px">${bs}</b></div>
  </div>
  ${topTbl}
  <div class="stats">${accCards}${platCards}</div>
  <div class="tl" style="margin-top:16px"><h3>Orders (${o.length})</h3><div style="min-width:220px">${dropdown({value:SF.status,opts:stOpts,placeholder:'All Order Statuses',onChange:'onOrderStatusFilter'})}</div></div>
  <div class="stats">${Object.entries(st).filter(([,v])=>v).map(([k,v])=>`<div class="card stat"><span class="mut">${k.replaceAll('_',' ')}</span><b>${v}</b></div>`).join('')}</div>`+(o.map(x=>oc(x)).join('')||empty('No orders match this filter.'));
}
async function aUsers(){
  const u=await api('/api/users');U=Object.fromEntries(u.map(x=>[x.id,x]));
  $('#app').innerHTML=`<div class="tl"><h2>${ic('users')} Users</h2><button class="b" onclick="empModal()">${ic('plus')} New employee</button></div><div class="card" style="overflow:auto"><table class="tb"><tr><th>Name</th><th>Contact</th><th>Role</th><th>Status</th><th></th></tr>
  ${u.map(x=>`<tr><td><b>${esc(x.fullName)}</b></td><td class="mut">${esc(x.email)}<br>${esc(x.phone)}</td><td>${chip(x.role)}</td><td>${x.active?chip('AVAILABLE').replace('AVAILABLE','ACTIVE'):'<span class="chip bad">DEACTIVATED</span>'}</td>
  <td class="ac"><button class="ib" title="Edit user" onclick="editUserModal(${x.id})">${ic('edit')}</button> <button class="ib" title="${x.active?'Deactivate':'Activate'}" onclick="toggleUser(${x.id})">${ic(x.active?'off':'eye')}</button></td></tr>`).join('')}</table></div>`;
}
function empModal(){modal('New employee',fld('Full name','fullName',{req:1})+fld('Email','email',{type:'email',req:1})+fld('Phone (11 digits)','phone',{type:'tel',pattern:'[0-9]{11}',minlength:11,maxlength:11,ph:'01XXXXXXXXX',req:1})+fld('Password (min 6)','password',{type:'password',req:1}),async f=>{
  const data=Object.fromEntries(f);
  data.phone=String(data.phone||'').trim();
  if(!/^\d{11}$/.test(data.phone))throw new Error('Phone number must be exactly 11 digits');
  await api('/api/users/employees','POST',data);return 'Employee created';
});}
function editUserModal(id){const u=U[id];modal('Edit user',fld('Full name','fullName',{value:u.fullName,req:1})+fld('Email','email',{type:'email',value:u.email,req:1})+fld('Phone (11 digits)','phone',{type:'tel',value:u.phone,pattern:'[0-9]{11}',minlength:11,maxlength:11,ph:'01XXXXXXXXX',req:1}),async f=>{
  const phone=String(f.get('phone')||'').trim();
  if(!/^\d{11}$/.test(phone))throw new Error('Phone number must be exactly 11 digits');
  const updated=await api(`/api/users/${id}`,'PUT',{fullName:f.get('fullName'),email:f.get('email'),phone});if(me&&me.id===id){me=updated;localStorage.pv_me=JSON.stringify(me);}return 'User updated';
});}
function toggleUser(id){const u=U[id];sure(`${u.active?'Deactivate':'Activate'} <b>${esc(u.fullName)}</b>?`,()=>api(`/api/users/${id}/${u.active?'deactivate':'activate'}`,'PATCH'));}
async function aDisc(){
  const d=await api('/api/discounts');D=Object.fromEntries(d.map(x=>[x.id,x]));
  $('#app').innerHTML=`<div class="tl"><h2>${ic('tag')} Discounts</h2><button class="b" onclick="discModal()">${ic('plus')} New discount</button></div><div class="card" style="overflow:auto">${d.length?`<table class="tb"><tr><th>Code</th><th>Off</th><th>Valid</th><th>Status</th><th></th></tr>
  ${d.map(x=>`<tr><td><b>${esc(x.code)}</b></td><td>${x.percentage}%</td><td class="mut">${x.startDate} → ${x.endDate}</td><td>${x.active?chip('AVAILABLE').replace('AVAILABLE','ACTIVE'):'<span class="chip bad">OFF</span>'}</td>
  <td class="ac"><button class="ib" title="${x.active?'Deactivate':'Activate'}" onclick="toggleDisc(${x.id})">${ic(x.active?'off':'eye')}</button></td></tr>`).join('')}</table>`:empty('No discounts yet.')}</div>`;
}
function discModal(){const t=new Date().toISOString().slice(0,10);modal('New discount',fld('Code','code',{req:1})+fld('Percentage (1-100)','percentage',{type:'number',step:'0.01',min:'0.01',req:1})+fld('Start date','startDate',{type:'date',value:t,req:1})+fld('End date','endDate',{type:'date',value:'2027-12-31',req:1}),
  async f=>{await api('/api/discounts','POST',{code:f.get('code'),percentage:+f.get('percentage'),startDate:f.get('startDate'),endDate:f.get('endDate')});return 'Discount created';});}
function toggleDisc(id){const d=D[id];sure(`${d.active?'Deactivate':'Activate'} code <b>${esc(d.code)}</b>?`,()=>api(`/api/discounts/${id}/${d.active?'deactivate':'activate'}`,'PATCH'));}

/* ---------- router (kept last so every function above exists) ---------- */
const routes={'':home,cart,orders,login,register,'forgot-password':forgot,pool,mine,history:hist,'admin/games':aGames,'admin/inventory':aInv,'admin/orders':aOrders,'admin/users':aUsers,'admin/discounts':aDisc};
async function route(){
  cur=location.hash.slice(2);
  if(cur=='logout'){tok=me=null;localStorage.removeItem('pv_tok');localStorage.removeItem('pv_me');location.hash='#/';return;}
  GM=null;await cartCount();head();
  try{
    if(cur.startsWith('game/')){await gameDetail(cur.slice(5));}
    else{await (routes[cur]||home)();}
  }catch(e){$('#app').innerHTML=`<div class="card empty"><p style="color:var(--bad)">${esc(e.message)}</p><button class="b" onclick="route()">Try again</button></div>`;}
}
addEventListener('hashchange',route);route();
