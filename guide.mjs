import fs from 'node:fs';
const hides=JSON.parse(fs.readFileSync('mod/Hunt.java','utf8').match(/DOORS=(.*);/)[1].replaceAll('{','[').replaceAll('}',']'));
const points=[
 [-46,-39,'Амбар','Сложи сено • 3 монеты'],
 [-78,-13,'Коровник','Отнеси молоко Марте • 6 монет'],
 [-48,23,'Овчарня','Отнеси шерсть Марте • 5 монет'],
 [-78,30,'Свинарник','Покорми свиней • 4 монеты'],
 [-19,43,'Курятник','Отнеси яйца Марте • 5 монет'],
 [81,-14,'Мельница','Почини мельницу • 5 монет'],
 [43,-11,'Пшеница','Собери снопы • 2 монеты'],
 [20,36,'Огород','Собери овощи • 3 монеты'],
 [26,-46,'Дом','Принеси дрова • 3 монеты'],
 [-78,-40,'Западный сарай','Переложи ящики • 3 монеты'],
 [82,40,'Мастерская','Настрой инструменты • 4 монеты'],
 [0,0,'Лавка Марты','ПКМ по Марте открывает лавку днём и ночью. Готовые заказы сдаются при разговоре с Мартой.']
];
fs.writeFileSync('Farm-map.html',`<!doctype html><html lang="ru"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Большая ферма • Карта</title>
<style>
*{box-sizing:border-box}body{margin:0 auto;padding:16px;max-width:1180px;background:#10292a;color:#fff4d8;font:16px system-ui}
header{margin:8px 0 16px}small{color:#ffd37c;font-weight:650;letter-spacing:2px}
h1{font-size:clamp(23px,3vw,34px);margin:5px 0}main{display:grid;grid-template-columns: minmax(0, 3fr) minmax(270px,1fr);gap:20px}
figure{margin:0;position:relative;align-self:start}img{width:100%;display:block;border-radius:12px}
button{color:inherit;cursor:pointer;background:#214242;border:none;border-radius:6px;padding:8px;font:inherit;text-align:left}
button[aria-pressed=true]{background:#ffd37c;color:#10292a}button:hover,button:focus-visible{outline:2px solid white}
figure button{position:absolute;transform:translate(-50%,-50%);border-radius:50%;width:clamp(20px,3vw,32px);aspect-ratio:1;text-align:center;padding:0;font-size:clamp(11px,1.4vw,16px);font-weight:bold;box-shadow:0 1px 5px #000a;border:2px solid #fff3cc}
figure .cover{background:#96f4eb;color:#113e43;border:2px solid #163337;width:clamp(14px,2.1vw,22px);font-size:12px} figure .cover[aria-pressed=true]{background:#ffd37c} #toggle{margin-top:8px} aside{display:grid;gap:4px;align-content:start}aside button{display:flex;gap:12px}b{color:#a7e7b6}p{margin:8px 0;color:#dde7df;line-height:1.55}output{padding:12px;background:#1f3b39;border-left:3px solid #ffd37c;min-height:84px;display:block;margin:10px 0}
@media(max-width:780px){main{grid-template-columns:1fr}aside{grid-template-columns:1fr 1fr}aside button{font-size:14px}}
</style>
<header><small>ЧУЖОЙ НА ФЕРМЕ • 0.8.1</small><h1>Карта Большой фермы</h1>Выбери метку на карте или название места. Север вверху.</header>
<main><div><figure><img alt="Вид долины с юга" src="data:image/png;base64,${fs.readFileSync('build/survey.png').toString('base64')}"></figure><button id="toggle" aria-pressed="false">Показать 12 укрытий</button><output aria-live="polite"></output></div><aside></aside></main>
<p><b>Как работать</b> • Каждый раунд тебе достаются три задания из девяти. Подойди к фонарю, выбери пустую ячейку и нажми ПКМ. Выполни задание мышью. Если нужна доставка, нажми ПКМ по Марте.</p>
<script>
const places=${JSON.stringify(points)};
const show=i=>{document.querySelectorAll('[data-id]').forEach(b=>b.setAttribute('aria-pressed',+b.dataset.id===i));document.querySelector('output').textContent=places[i][2]+'   —   '+places[i][3]};
places.forEach(([x,z,name],i)=>{for(const panel of ['figure','aside']){let b=document.createElement('button');b.dataset.id=i;b.title=name;b.setAttribute('aria-label',name);b.textContent=(i===9?'★':i+1)+(panel==='aside'?'  '+name:'');b.onclick=()=>show(i);b.style.left=(405+x*3)/8.1+'%';b.style.top=(288+z*3)/5.78+'%';document.querySelector(panel).append(b)}});
const toggle=document.querySelector('#toggle');
const doors=${JSON.stringify(hides)}.map(([x,z],i)=>{
 const title=(i%2?'Шкаф':'Сено')+' • '+x+', '+z;
 const id=places.push([x,z,title,'Подойди к голубому фонарю с любой стороны. Ночью X — спрятаться, выйти или проверить.'])-1;
 const b=document.createElement('button');
 b.className='cover';b.title=title;b.setAttribute('aria-label',title);b.textContent=i%2?'Ш':'С';
 b.style.left=(405+x*3)/8.1+'%';b.style.top=(288+z*3)/5.78+'%';b.hidden=true;
 b.dataset.id=id;b.onclick=()=>show(id);document.querySelector('figure').append(b);return b;
});
toggle.onclick=()=>{
 const on=doors[0].hidden;
 doors.forEach(b=>b.hidden=!on);
 document.querySelectorAll('figure button:not(.cover)').forEach(b=>b.hidden=on);
 toggle.setAttribute('aria-pressed',on);toggle.textContent=on?'Вернуться к заданиям':'Показать 12 укрытий';
 show(on?10:9);
};
show(9)
</script></html>`);
