(() => {
const nav=document.querySelector('header nav');if(!nav)return;
const links=[...nav.querySelectorAll('a')].filter(a=>/\/daily-lessons\/week-\d+\/day-\d+/.test(a.getAttribute('href')));
const label=document.createElement('label');label.className='lesson-picker';
const text=document.createElement('span');text.textContent='Lessons';
const select=document.createElement('select');select.setAttribute('aria-label','Choose week and day');
const groups=new Map();
links.forEach(a=>{const match=a.getAttribute('href').match(/week-(\d+)\/day-(\d+)/);if(!match)return;const week=Number(match[1]),day=Number(match[2]);if(!groups.has(week)){const group=document.createElement('optgroup');group.label='Week '+week;groups.set(week,group);select.append(group)}const option=document.createElement('option');option.value=a.href;option.textContent='Week '+week+' · Day '+day;if(location.pathname===new URL(a.href).pathname)option.selected=true;groups.get(week).append(option);a.remove()});
if(links.length){select.onchange=()=>location.assign(select.value);label.append(text,select);nav.insertBefore(label,nav.lastElementChild)}
})();
