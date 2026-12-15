(() => {
const main=document.querySelector('main');
if(!main||!main.querySelector('[data-study="quiz"]'))return;
const nodes=[...main.childNodes],sections=[];let current;
const start=title=>{const section=document.createElement('section');section.className='study-section';section.tabIndex=-1;current={title,node:section};sections.push(current)};
start('Start here');
for(const node of nodes){
if(node.nodeType===1&&node.tagName==='FOOTER')continue;
const text=node.textContent?.trim()||'';
const boundary=node.nodeType===1&&((node.tagName==='H2'&&/^(Chapter \d|Exercise \d|Problem \d|Production scenario|Memory and execution)/.test(text))||(node.tagName==='H1'&&/Knowledge assessment|Official reading|Daily completion/.test(text)));
if(boundary)start(text.replace(/^Chapter (\d+)\. /,'$1. ').replace(/^Day 1 — /,''));
current.node.append(node);
}
main.replaceChildren();
const bar=document.createElement('div');bar.className='lesson-toolbar';
const eyebrow=document.createElement('p');eyebrow.className='lesson-eyebrow';eyebrow.textContent='JAVA FOUNDATIONS';
const status=document.createElement('p');status.setAttribute('aria-live','polite');
const progress=document.createElement('progress');progress.max=sections.length;progress.setAttribute('aria-label','Current lesson section');
const mode=document.createElement('button');mode.textContent='Show full lesson';mode.setAttribute('aria-pressed','false');
bar.append(eyebrow,status,progress);main.append(bar);
sections.forEach(s=>main.append(s.node));
const controls=document.createElement('div');controls.className='section-controls';
const prev=document.createElement('button');prev.textContent='Previous section';
const next=document.createElement('button');next.className='primary';
controls.append(prev,next);main.append(controls);
const buttons=[];
const viewOptions=document.createElement('div');viewOptions.className='lesson-view-options';viewOptions.append(mode);bar.append(viewOptions);
const types=sections.map((s,i)=>{const title=s.title;const type=/Exercise/.test(title)?'code':/Problem/.test(title)?'dsa':/assessment|checklist|scenario/i.test(title)?'assessment':/references|diagrams/i.test(title)?'reference':'concept';const labels={concept:['Read & understand','Core concepts','JVM'],code:['Build & experiment','Hands-on lab','</>'],dsa:['Reason & solve','Algorithm practice','{ }'],assessment:['Recall & reflect','Knowledge check','?'],reference:['Explore & revisit','Study resources','API']};const [label,subtitle,icon]=labels[type];const banner=document.createElement('div');banner.className='section-banner';const badge=document.createElement('span');badge.className='section-icon';badge.textContent=icon;const text=document.createElement('div');const small=document.createElement('p');small.textContent=label;const strong=document.createElement('strong');strong.textContent=subtitle;text.append(small,strong);banner.append(badge,text);s.node.prepend(banner);return type});
const key='java-study:day1:current-section';let active=0,full=false;
try{active=Number(sessionStorage.getItem(key)||0)}catch{}
const hashIndex=()=>{const match=location.hash.match(/^#lesson-section-(\d+)$/);return match?Number(match[1])-1:null};
if(hashIndex()!==null)active=hashIndex();
function show(index,move=false){active=Math.max(0,Math.min(sections.length-1,index||0));sections.forEach((s,i)=>s.node.hidden=!full&&i!==active);buttons.forEach((b,i)=>{b.setAttribute('aria-current',i===active?'step':'false');b.classList.toggle('active',i===active)});main.dataset.sectionType=types[active];status.textContent='Section '+(active+1)+' of '+sections.length+' · '+sections[active].title;progress.value=active+1;prev.disabled=active===0;next.disabled=active===sections.length-1;next.textContent=active===sections.length-1?'End of Day 1':'Next: '+sections[active+1].title;controls.hidden=full;try{sessionStorage.setItem(key,String(active))}catch{}if(move){history.replaceState(null,'','#lesson-section-'+(active+1));main.scrollIntoView({block:'start'});sections[active].node.focus({preventScroll:true})}}
prev.onclick=()=>show(active-1,true);next.onclick=()=>show(active+1,true);
mode.onclick=()=>{full=!full;mode.textContent=full?'Return to section view':'Show full lesson';mode.setAttribute('aria-pressed',String(full));show(active)};
window.addEventListener('hashchange',()=>{const n=hashIndex();if(n!==null)show(n,true)});
show(active);
})();
