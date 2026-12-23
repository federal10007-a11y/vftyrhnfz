import fs from 'node:fs'
import {save,generateLevel,signs} from './region.mjs'
import {items as deco} from './pack.mjs'
import assert from 'node:assert/strict'
const {abs,hypot,round,max,min,sin,cos,floor}=Math
let seed=231226
const rand=()=>((seed=Math.imul(seed,1664525)+1013904223>>>0)/4294967296)
const names=['air'],keys=new Map([['air',0]]),cells=new Uint16Array(384*320*128)
const index=(x,y,z)=>(y-48)*384*320+(z+160)*384+x+192
const get=(x,y,z)=>cells[index(x,y,z)]||0,at=(x,y,z)=>names[get(x,y,z)]
function put(x,y,z,b){assert(b&&x>=-192&&x<192&&z>=-160&&z<160&&y>=48&&y<176)
 if(!keys.has(b)){keys.set(b,names.length);names.push(b)}
 cells[index(x,y,z)]=keys.get(b)}
function box(x,y,z,X,Y,Z,b){for(let i=x;i<=X;i++)for(let k=z;k<=Z;k++)for(let j=y;j<=Y;j++)put(i,j,k,b)}
const air='air',snow='snow_block',log='spruce_log',pine='spruce_planks',trim='dark_oak_planks',roof='deepslate_tiles',birch='stripped_birch_wood',rock='stone_bricks',lamp='lantern',glow='shroomlight',hung='lantern[hanging=true]',glass='glass',leaf='spruce_leaves[persistent=true]',oak='oak_planks',metal='polished_blackstone_bricks',red='red_wool',green='green_wool',gold='gold_block'
const top=new Map()
function tree(x,y,z,h,festive=false){
 box(x,y,z,x,y+h,z,log)
 for(let j=2;j<=h;j++){
  const r=round((h-j)*.29+1)-(j%3===0?1:0)
  for(let i=-r;i<=r;i++)for(let k=-r;k<=r;k++){
   const d=hypot(i,k)
   if(!d||d>r+.22)continue
   let b=leaf
   if(festive&&d>r-.7&&rand()<.35)b=[red,gold,glow,'light_blue_wool',glow][floor(rand()*5)]
   put(x+i,y+j,z+k,b)
   if(!festive&&rand()<.48)put(x+i,y+j+1,z+k,'snow')
  }
 }
 put(x,y+h+1,z,leaf)
 if(festive){
  for(let i=-1;i<=1;i++){put(x+i,y+h+3,z,gold);put(x,y+h+3+i,z,gold)}
  put(x,y+h+3,z,glow)
  for(let [i,k] of [[1,1],[-1,1],[-2,-1],[1,-1],[0,2],[2,0],[-1,-2]])put(x+i,y,z+k,i%2?deco.parcel:deco.mint)
 }
}
function road(x,z,X,Z,r){
 let n=Math.ceil(hypot(x-X,z-Z))
 for(let j=0;j<=n;j++){
  let xx=round(x+(X-x)*j/n),zz=round(z+(Z-z)*j/n)
  for(let a=-r;a<=r;a++)for(let k=-r;k<=r;k++){
   if(hypot(a,k)>r+.4)continue
   let i=xx+a,l=zz+k;box(i,64,l,i,69,l,air)
   put(i,63,l,['packed_mud','gravel','coarse_dirt','cobblestone','packed_mud'][floor(rand()*5)])
  }
 }
}
// The entire playable valley is enclosed by forest, with the pass on the west.
for(let x=-192;x<192;x++)for(let z=-160;z<160;z++){
 const dx=max(0,abs(x)-91), dz=max(0,abs(z)-63)
 const d=hypot(dx,dz)
 const ridge=.94+.28*cos(x*.14+z*.082)+.23*sin(z*.25-x*.063)+.08*sin(x*.65+z*.4)
 const h=63+round(min(68,max(0,d-8))*ridge)
 top.set(x+','+z,h)
 box(x,48,z,x,h-2,z,'stone');put(x,h-1,z,h>66?'andesite':'dirt');put(x,h,z,h>91&&rand()<.19?'stone':snow)
 if(d>4&&d<14&&rand()<.3)put(x,h+1,z,'snow[layers='+floor(rand()*4+1)+']')
}
for(let x=-172;x<=172;x+=4)for(let z=-141;z<=141;z+=4){
 const i=x+floor(rand()*3),k=z+floor(rand()*3)
 let d=hypot(max(0,abs(i)-91),max(0,abs(k)-63))
 if(d<5||d>43||i<0&&abs(k-8)<10||rand()<.14)continue
 tree(i,top.get(i+','+k)+1,k,6+floor(rand()*8))
}
const roads=[
 [[-101,8],[-53,8],[-34,6],[-14,8],[7,8],[23,5],[49,7],[72,6],[94,9]],
 [[-88,-29],[-88,-2],[-90,17],[-89,46],[-73,55],[-49,53],[-29,56],[-5,54],[15,55],[34,50],[61,53],[89,55],[94,37],[94,9],[93,-30],[70,-34],[44,-32],[17,-34],[0,-36],[-25,-28],[-47,-31],[-66,-29],[-88,-29]],
 [[-60,-29],[-58,8],[-61,28],[-54,39],[-49,53]],
 [[-33,-29],[-37,-14],[-39,7],[-34,29],[-29,56]],
 [[-16,-31],[-15,-11],[-10,2],[0,8],[0,29],[-5,54]],
 [[-6,29],[-4,40],[-16,49],[-25,51]],
 [[14,-33],[14,-14],[15,5],[8,16],[8,29],[14,42],[15,55]],
 [[36,-32],[36,-9],[38,8],[40,30],[34,50]],
 [[70,-34],[67,-21],[70,6],[68,23],[64,35],[61,53]],
 [[-87,4],[-74,-4],[-58,-4],[-46,0],[-39,7]],
 [[-89,46],[-72,40],[-54,39],[-34,34],[-16,35],[-3,34],[8,29],[23,27],[40,30],[68,23],[83,28],[94,27]],
 [[-25,-28],[-25,-52],[-5,-55],[0,-36],[17,-34],[17,-57],[38,-56],[44,-32]],
 [[0,-36],[0,-14],[0,8]],[[0,16],[14,15]],[[70,6],[80,2],[86,-4],[93,-7]]
]
for(let [i,path] of roads.entries())for(let j=1;j<path.length;j++)road(...path[j-1],...path[j],i===0?3:2)
// Left snow-free in corrals for grazing. The western and eastern exits stay open.
const pasture=[[-76,-1],[-76,22],[-43,34],[-16,54],[23,-23],[58,16],[78,19],[-43,-19],[40,19],[-76,50]]
for(let [x,z] of pasture){
 for(let dx=-10;dx<=10;dx++)for(let dz=-6;dz<=6;dz++){
  if(hypot(dx/10,dz/6)>.94+rand()*.1||at(x+dx,63,z+dz)!==snow)continue
  put(x+dx,63,z+dz,rand()<.15?'coarse_dirt':'grass_block')
  if(rand()<.065)put(x+dx,64,z+dz,'short_grass')
 }
}

for(let [x,z,X,Z,w] of [[0,28,0,6,2],[0,6,0,-17,3],[-47,8,6,8,3],[6,8,25,5,2],[-11,-5,10,-5,2],[9,0,23,5,2],[-26,9,-26,-3,2],[24,6,24,1,2],[-20,-3,-12,-10,1],[12,-9,20,-6,1],[-26,8,-16,19,1],[-16,19,0,24,1]])road(x,z,X,Z,w)
for(let x=-7;x<=7;x++)for(let z=-7;z<=9;z++){
 const r=rand();if(hypot(x,z)<6)put(x,63,z,r<.2?'gravel':r<.6?'coarse_dirt':'packed_mud')
}



tree(-10,64,-7,14,true)
function post(x,z){
 put(x,63,z,rock);box(x,64,z,x,64,z,metal);box(x,65,z,x,67,z,'dark_oak_fence')
 put(x,68,z,trim);put(x,69,z,lamp)
 for(let i of [-1,1]){put(x+i,68,z,trim);put(x+i,67,z,hung);put(x+i,69,z,'snow')}
}
for(let p of [[-5,21],[5,21],[-6,11],[6,11],[8,-9],[-17,5],[-31,11],[-39,5],[14,10],[30,4],[-12,17],[13,-12],[-15,-13]])post(...p)
// Postal road into a snowed-in mountain pass
for(let x=-120;x<=-101;x++)for(let z=1;z<=15;z++){
 let h=72+round((-101-x)*.5+sin(x+z))+floor(rand()*3)
 box(x,61,z,x,h,z,'stone');put(x,h+1,z,snow)
}
for(let x=-116;x<=-101;x++){
 box(x,63,4,x,70,12,rock);box(x,64,5,x,68,11,air);box(x,69,6,x,69,10,air)
 for(let z=5;z<=11;z++)put(x,63,z,'gravel')
 if(x%4===0){box(x,64,5,x,68,5,log);box(x,64,11,x,68,11,log);box(x,68,5,x,68,11,log);put(x,67,8,hung)}
}
for(let z=4;z<=12;z++)for(let x=-116;x<=-103;x++){
 const h=min(71,round(64+(-103-x)*.72+rand()*1.9+cos(z*1.7)))
 box(x,64,z,x,h,z,snow)
}
for(let z of [4,12]){box(-100,63,z,-100,70,z,rock);put(-100,71,z,lamp)}
box(-100,70,4,-100,71,12,metal);box(-100,72,4,-100,72,12,snow)
for(let z=5;z<=11;z++){put(-97,65,z,z%2?'red_wool':'white_wool');if(z===5||z===11){put(-97,64,z,log);put(-97,66,z,lamp)}}
// A frozen pond, a boardwalk and a bell arch above the street entrance
for(let x=9;x<38;x++)for(let z=11;z<=33;z++)if(hypot((x-22)/13,(z-22)/10)<1+.06*sin(z))
 put(x,63,z,rand()<.1?'blue_ice':'packed_ice')
box(7,63,19,16,63,22,pine)
for(let x of [9,15])for(let z of [19,22]){put(x,64,z,log);put(x,65,z,lamp)}
for(let x of [-4,4]){box(x,63,28,x,69,28,log);put(x,70,28,glow)}
box(-5,69,28,5,69,28,deco.swag);box(-5,70,28,5,70,28,snow)
for(let x of [-2,0,2])put(x,68,28,hung)
function rug(x,z,X,Z,y=64){for(let i=x;i<=X;i++)for(let k=z;k<=Z;k++)put(i,y,k,(i===x||i===X||k===z||k===Z)?'red_carpet':(i+k)%4?'white_carpet':'green_carpet')}
function chalet(x,z,w,d,high,color,wall){
 const y=64,front=z+d,rear=z-d,eave=y+high
 box(x-w-1,64,rear-1,x+w+1,eave+w+4,front+1,air)
 box(x-w,63,rear,x+w,63,front,pine)
 for(let zz of [rear,front]){
  box(x-w,64,zz,x+w,eave,zz,wall)
  for(let i=-w;i<=w;i++)box(x+i,eave,zz,x+i,eave+floor((w+1-abs(i))*.65),zz,wall)
  for(let i=-w;i<=w;i++)if(abs(i)===w||i===-2||i===2)box(x+i,64,zz,x+i,eave,zz,log)
  for(let i of [-w+2,w-2])for(let yy of high>7?[65,71]:[65]){
   box(x+i-1,yy,zz,x+i+1,yy+1,zz,glass)
   box(x+i-1,yy-1,zz,x+i+1,yy-1,zz,trim)
   if(zz===front){box(x+i-1,yy-1,zz+1,x+i+1,yy-1,zz+1,leaf);put(x+i,yy,zz+1,lamp)}
  }
  box(x-w,68,zz,x+w,68,zz,zz===front?deco.swag:trim)
  box(x-1,64,zz,x+1,67,zz,air)
 }
 for(let i of [x-w,x+w]){
  box(i,64,rear+1,i,eave,front-1,wall)
  for(let zz of [rear+2,front-2]){box(i,65,zz-1,i,66,zz+1,glass);if(high>7)box(i,71,zz-1,i,72,zz+1,glass)}
  box(i,64,z,i,eave,z,log);box(i,68,rear,i,68,front,trim)
 }
 for(let i=-w-2;i<=w+2;i++){
  let yy=eave+1+floor((w+1-abs(i))*.65)
  box(x+i,yy,rear-2,x+i,yy,front+2,color)
  box(x+i,yy+1,rear-2,x+i,yy+1,front+2,snow)
  if(i%3===0)put(x+i,yy-1,front+2,hung)
 }
 box(x-w,eave,front,x+w,eave,front,deco.swag)
 put(x,eave+1,front,deco.clock)
 for(let i of [-w+1,w-1]){box(x+i,64,front+2,x+i,eave-1,front+2,log);put(x+i,64,front+3,rock)}
 box(x-w,63,front+1,x+w,63,front+2,pine)
 box(x-w+1,eave,front+2,x+w-1,eave,front+2,deco.swag)
 for(const i of [-w+1,w-1])box(x+i,eave,front,x+i,eave,front+1,log)
 for(let k of [-1,1]){put(x+2*k,65,front+1,'spruce_fence');put(x+2*k,64,front+1,log);put(x+2*k,66,front+1,lamp)}
}
chalet(0,-24,10,8,10,'red_terracotta',birch)


// Lodging over the sorting office. Leave the centre aisle open on both floors.
box(-9,69,-31,9,69,-17,pine)
box(5,69,-29,8,69,-22,air)
for(let j=0;j<6;j++){
 box(6,64+j,-21-j,8,64+j,-21-j,'spruce_stairs[facing=north]')
 if(j>0)box(6,64,-21-j,8,63+j,-21-j,pine)
 put(5,64+j,-21-j,log);put(5,65+j,-21-j,'spruce_fence')
}
box(5,69,-29,8,69,-27,pine)
box(5,69,-26,5,69,-22,log)
box(5,70,-26,5,70,-21,'spruce_fence')
box(6,70,-21,8,70,-21,'spruce_fence')
for(let x of [-8,-4,0,3,8])for(let z of [-29,-19]){
 put(x,68,z,hung);put(x,73,z,hung);put(x,74,z,trim)
}
box(-9,74,-29,9,74,-29,trim);box(-9,74,-19,9,74,-19,trim)
for(let i of [-9,9])box(i,74,-31,i,74,-17,trim)
box(-9,64,-31,-3,65,-31,'bookshelf')
box(-9,66,-31,-3,66,-31,pine)
box(-9,67,-31,-3,67,-31,trim)
box(-8,64,-27,-5,64,-27,oak)
put(-8,64,-27,deco.tea);put(-5,64,-27,deco.post)
put(-6,65,-27,lamp);put(-9,64,-27,'hay_block')
put(-9,65,-27,deco.parcel)



for(let x of [3,4,5,6,7,8,9]){
 box(x,64,-31,x,65,-31,'bookshelf')
 put(x,66,-31,x%2?deco.parcel:deco.mint)
}
rug(-1,-29,1,-18)
rug(-8,-20,-4,-18)
box(-9,64,-24,-9,67,-21,rock)
box(-8,64,-24,-8,66,-21,'bricks')
box(-8,64,-23,-8,65,-22,trim)
box(-8,64,-23,-8,64,-22,glow)
box(-8,67,-24,-8,67,-21,trim)
put(-8,66,-21,deco.mitten)
box(-8,68,-23,-8,78,-22,'bricks')
box(-8,79,-23,-8,79,-22,rock)
put(-8,80,-23,'snow');put(-8,80,-22,'snow')
for(let x of [-6,-5,-4])put(x,64,-22,deco.chair)
put(-5,64,-21,deco.tea)
put(-7,64,-17,deco.mint);put(-6,64,-17,deco.parcel)
put(4,64,-18,deco.tea);put(4,64,-19,deco.chair)
box(-9,70,-31,-6,72,-31,'bookshelf')
box(-9,70,-30,-7,70,-27,red);box(-9,71,-30,-7,71,-30,'white_carpet')
box(-9,71,-29,-7,71,-27,'red_carpet')
put(-6,70,-30,pine);put(-6,71,-30,lamp)
box(-9,70,-20,-9,72,-17,'bookshelf');put(-5,70,-19,deco.chair);put(-5,70,-18,deco.tea)
rug(-3,-27,2,-20,70)
for(let x of [3,4,5]){put(x,70,-31,'bookshelf');put(x,71,-31,deco.shelf)}
put(6,70,-18,deco.post);put(7,70,-18,deco.parcel);put(8,70,-18,deco.mint)
// First view from spawn: a pair of working yards instead of shopfronts.
function paddock(x,z,w,d){
 for(let i=-w;i<=w;i++)for(let k=-d;k<=d;k++){
  let u=x+i,v=z+k
  if(at(u,64,v)!==air)continue
  put(u,63,v,rand()<.18?'coarse_dirt':'grass_block')
 }
 corral(x,z,w,d)
 for(let i of [-w+2,w-3]){
  stack(x+i,z-d+1);put(x+i,66,z-d+1,lamp)
 }
 for(let dx=-2;dx<=2;dx++)put(x+dx,64,z+d-2,'water_cauldron[level=3]')
}
paddock(-26,-10,8,6)
paddock(25,-6,8,6)
paddock(-19,21,7,5)
// Open feeding racks with low snowy roofs along the back of the pens.
for(const [x,z] of [[-26,-10],[25,-6]]){
 for(let i of [-5,5])for(let j of [-6,-2])box(x+i,64,z+j,x+i,68,z+j,log)
 for(let i=-6;i<=6;i++)for(let j=-6;j<=-2;j++){
   let y=j<-4?69:68;put(x+i,y,z+j,trim);put(x+i,y+1,z+j,snow)
 }
 box(x-4,64,z-4,x-2,64,z-4,'hay_block');box(x+2,64,z-4,x+4,64,z-4,'hay_block')
 for(let i of [-3,3])put(x+i,67,z-3,hung)
}
for(let i of [-17,12]){stack(i,0);stack(i+2,1);put(i+1,65,1,lamp)}

































// A runner sled interrupted on the bend. Parcel tracks lead to the post.
for(let z of [12,14]){
 box(-33,64,z,-26,64,z,'dark_oak_slab')
 box(-33,65,z,-32,65,z,gold);box(-30,65,z,-26,65,z,red)
}
box(-31,64,12,-26,64,14,trim)
box(-27,65,12,-26,66,14,red)
put(-30,65,13,deco.mint);put(-29,65,13,deco.parcel);put(-28,65,13,deco.mint)
put(-26,66,14,deco.rail);put(-25,64,15,deco.parcel)
for(let x of [-33,-28,-23,-19])post(x,-21)
for(let [x,z,h] of [[-34,18,12],[-28,23,9],[-22,20,9],[-16,27,9],[9,16,7],[35,9,9],[-12,-25,7],[13,-19,10],[19,-20,9],[27,-18,12],[-20,-25,9],[-13,20,7],[6,29,10],[-8,31,9],[9,34,9],[-32,-26,8],[-36,-7,9],[-36,0,9]])tree(x,64,z,h)
for(let x of [-11,17,31,-21,-35]){let z=x===10?25:x===17?9:x===31?8:x===-21?14:x===-35?3:9;box(x,64,z,x,65,z,snow);put(x,66,z,'carved_pumpkin[facing=south]');put(x,67,z,metal)}
// Stone lantern bases, mantelpieces and a tiny letter drop by the porch.
for(let i of [-1,1]){
 box(3*i,64,-13,3*i,64,-13,rock);put(3*i,65,-13,glow);put(3*i,66,-13,'dark_oak_slab')
 put(5*i,64,-12,deco.parcel)
}
put(-4,64,-14,trim);put(-4,65,-14,deco.shelf);put(-4,66,-14,'snow')
for(let [x,z] of [[-32,14],[-27,14],[-32,12],[-27,12]])put(x,64,z,trim)
for(let z of [-30,-18])for(let x of [-3,3])put(x,68,z,hung)
for(let x of [-4,4]){put(x,67,-15,hung);put(x,68,-15,trim)}
for(let x of [-5,5]){put(x,66,-15,'air');put(x,67,-15,'air')}


















function sign(x,y,z,facing,lines){
 put(x,y,z,'dark_oak_wall_sign[facing='+facing+']')
 signs.push([x,y,z,lines])
}
sign(-4,65,-13,'south',['ПИСЬМА','Деду Морозу','Великий Устюг','до 23:55'])
sign(-3,66,-30,'south',['Письмо № 31','«Дедушка,','верни нам','сани!»'])
sign(0,68,-15,'south',['31 декабря','Дом фермера','Семья Марты','❄'])


sign(-96,65,8,'east',['ПЕРЕВАЛ','закрыт','Сошла лавина','31 декабря'])

// A continuous road through the market stays clear for the endgame ring.
for(let x of [-4,4])for(let z of [-5,-1])box(x,64,z,x,68,z,log)
for(let x=-5;x<=5;x++){
 let h=69+floor((5-abs(x))*.33)
 box(x,h,-6,x,h,0,x%2?'white_wool':green)
 box(x,h+1,-6,x,h+1,0,snow)
}
box(-4,68,0,4,68,0,deco.swag)
box(-4,68,-5,4,68,-5,trim)
for(let x of [-3,-1,1,3])put(x,67,0,hung)
for(let x of [-3,3]){box(x,64,-4,x,64,-1,oak);put(x,65,-3,deco.parcel);put(x,65,-2,lamp)}
sign(0,68,1,'south',['❄ ЛАВКА ❄','Марта','День и ночь','ПКМ'])
// Different silhouettes define the working districts. Equipment faces the aisle.
const jobs=[
 [-41,-40,'Сено','Амбар'],[-80,-12,'Молоко','Коровник'],[-49,22,'Шерсть','Овчарня'],
 [-74,31,'Корм','Свинарник'],[-16,43,'Яйца','Курятник'],[83,-15,'Механизм','Мельница'],
 [43,-11,'Пшеница','Оранжерея'],[20,36,'Овощи','Теплица'],[21,-47,'Дрова','Дровяной двор'],
 [-75,-42,'Ящики','Склад'],[86,39,'Инструменты','Кузница']]
const hides=[[-11,6],[23,-44],[-34,-31],[-82,-43],[-54,12],[-74,-11],[-25,37],[-52,24],[71,-20],[85,44],[31,29],[-23,44]]
const caches=[[-21,-37],[-60,-38],[74,47]]
function stack(x,z,b='hay_block'){
 box(x,64,z,x+1,64,z+1,b);put(x,65,z,b);put(x,65,z+1,b)
}
function shed(x,z,w,d,color,style,attic=0){
 // z is the back wall. Three openings and a roof lantern keep the stations easy to find.
 let f=z+d,H=68+attic,glasshouse=style==='glass',barn=style==='barn'
 box(x-w,63,z,x+w,63,f,pine)
 box(x-w,64,z,x+w,H,f,air)
 for(let k of [z,f]){
  box(x-w,64,k,x+w,H,k,color)
  for(let i=-w;i<=w;i++){
   if(abs(i)===w||i%5===0)box(x+i,64,k,x+i,H,k,log)
   if(k===f&&abs(i)>2&&abs(i)<w-1&&i%5)box(x+i,65,k,x+i,66,k,glass)
   box(x+i,H,k,x+i,H+floor((w+1-abs(i))*.53),k,color)
  }
  box(x-w,H,k,x+w,H,k,k===f?deco.swag:trim)
 }
 box(x-2,64,f,x+2,H-1,f,air)
 box(x-2,64,z,x+2,67,z,air)
 for(let i of [-w,w]){
  box(x+i,64,z,x+i,H,f,color)
  let mid=z+floor(d/2)
  box(x+i,65,z+1,x+i,66,f-1,glass)
  for(let k of [z,mid-2,mid+2,f])box(x+i,64,k,x+i,H,k,log)
  box(x+i,64,mid-1,x+i,67,mid+1,air)
 }
 for(let i=-w-1;i<=w+1;i++){
  let h=H+1+floor((w+1-abs(i))*.53)
  for(let k=z-1;k<=f+1;k++){
   let light=glasshouse&&k>z&&k<f&&k%4&&i%5
   put(x+i,h,k,light?glass:barn?roof:'dark_prismarine')
   if(!light)put(x+i,h+1,k,snow)
  }
 }
 for(let k of [z+2,f-2]){
  box(x-w,68,k,x+w,68,k,log)
  for(let i of [-w+2,0,w-2])put(x+i,67,k,hung)
 }
 for(let i of [-3,3]){
  box(x+i,64,f+1,x+i,65,f+1,rock);put(x+i,66,f+1,lamp)
 }
 for(let i of [-w+2,w-2]){
  put(x+i,64,f-2,log);put(x+i,65,f-2,i<0?deco.mint:deco.parcel)
 }
}
function corral(x,z,w,d){
 for(let dx=-w;dx<=w;dx++)for(let dz=-d;dz<=d;dz++){
  if(abs(dx)!==w&&abs(dz)!==d)continue
  if(abs(dx)<=2||abs(dz)<=2)continue
  let i=x+dx,k=z+dz
  if(at(i,64,k)!==air&&at(i,64,k)!=='short_grass')continue
  let pillar=abs(dx)===w&&abs(dz)===d
  let horizontal=abs(dz)===d
  put(i,64,k,pillar?log:'spruce_fence['+(horizontal?'east=true,west=true':'north=true,south=true')+']')
  if(pillar)put(i,65,k,lamp)
 }
}
// Hay loft, loading sled and storage depot
shed(-46,-42,10,10,'red_terracotta','barn',2)
for(let x of [-54,-51,-45])stack(x,-41)
box(-55,67,-41,-49,67,-39,pine)
for(let x of [-55,-49])box(x,64,-39,x,67,-39,log)
stack(-54,-35);stack(-40,-35)
for(let x of [-52,-50])box(x,64,-30,x,64,-27,'spruce_slab')
box(-52,65,-30,-50,65,-28,pine);put(-51,66,-29,'hay_block')
shed(-71,-44,8,10,'stripped_oak_wood','depot')
for(let x of [-67,-65])stack(x,-43,'stripped_spruce_wood')
for(let z of [-36,-35]){put(-76,64,z,deco.parcel);put(-75,64,z,deco.mint)}
box(-67,64,-37,-64,64,-37,pine);put(-66,64,-37,deco.post)
road(-71,-33,-70,-29,2)
// Three winter stalls and a henhouse. Side gates lead directly to grazing areas.
shed(-84,-14,7,9,'stripped_birch_wood','barn')
shed(-45,20,7,9,'stripped_spruce_wood','barn')
shed(-70,29,7,9,'mud_bricks','stable')
shed(-12,41,7,8,'stripped_oak_wood','stable')
for(let [x,z,b] of [[-89,-13,'hay_block'],[-41,21,'white_wool'],[-66,30,'pumpkin'],[-8,42,'hay_block']]){
 stack(x,z,b);put(x,66,z,lamp)
}
for(let [x,z] of [[-76,-1],[-76,22],[-43,36],[-16,56]])corral(x,z,10,5)
for(let x of [-89,-88,-87])put(x,64,-7,'water_cauldron[level=3]')
for(let x of [-40,-41,-42])put(x,64,27,x===-41?'white_wool':'light_gray_wool')
for(let x=-67;x<=-65;x++)put(x,64,36,x%2?'melon':'pumpkin')
for(let x=-10;x<=-7;x++){put(x,64,47,'hay_block');put(x,65,47,'oak_slab')}
// Grain and winter vegetables behind glass with their packing counters along the north wall.
for(let [x,z,w,d] of [[48,-13,9,12],[25,34,9,11]]){
 shed(x,z,w,d,glass,'glass')
 for(let dx of [-7,-6,-5,-4,3,4,5,6,7])for(let dz=4;dz<=d-3;dz++){
  if(abs(dz-floor(d/2))<=1||dx<0&&dz===4)continue
  put(x+dx,63,z+dz,'farmland[moisture=7]')
  put(x+dx,64,z+dz,(z<0?'wheat':dx<0?'potatoes':'carrots')+'[age=7]')
 }
 for(let dz of [2,3])for(let dx of [4,5,6])put(x+dx,64,z+dz,z<0?'hay_block':dx%2?'melon':'pumpkin')
}
road(48,0,49,7,2);road(25,46,24,52,2)
// Mill: the real drive bench is on the north wall, under the axle.
shed(79,-17,8,9,'white_terracotta','barn',3)
box(75,71,-16,83,80,-9,rock)
box(76,72,-15,82,79,-10,air)
for(let x of [76,79,82])box(x,74,-9,x,76,-9,glass)
for(let i=0;i<5;i++){
 box(74+i,81+i,-17+i,84-i,81+i,-8-i,'dark_prismarine')
 box(74+i,82+i,-17+i,84-i,82+i,-8-i,snow)
}
box(79,78,-10,79,78,-5,log)
for(let [a,b] of [[1,0],[0,1],[-1,0],[0,-1]])for(let i=1;i<=8;i++){
 const x=79+a*i,y=78+b*i
 put(x,y,-5,trim)
 if(i>2){put(x-b,y+a,-5,'white_wool');put(x-2*b,y+2*a,-5,i===8?red:'white_wool')}
}
put(79,78,-4,gold);stack(73,-16,'hay_block')
road(79,-7,79,6,2)
// Firewood yard beside the uphill inn and an open-sided smithy.
chalet(28,-54,8,6,5,'deepslate_tiles','stripped_oak_wood')
box(21,68,-54,35,68,-54,trim)
for(let x of [23,28,33])put(x,67,-54,hung)
for(let x of [23,25,32,34]){put(x,64,-56,deco.chair);put(x,64,-55,deco.tea)}
rug(27,-58,29,-50)
box(33,64,-50,35,66,-49,'bricks');put(34,65,-50,glow)
for(let x of [17,18,19])for(let y=64;y<=(x===18?66:65);y++)box(x,y,-49,x,y,-46,'spruce_log[axis=z]')
road(28,-46,24,-34,2)
shed(82,37,8,10,'stone_bricks','forge')
box(76,64,38,79,67,39,'bricks');box(77,65,39,78,65,39,glow);box(77,68,38,78,77,38,'bricks')
put(77,78,38,'snow');put(78,78,38,'snow')
box(76,64,44,78,64,44,'smithing_table');put(77,65,44,lamp)
road(82,48,83,54,2)

// Strip fields, headlands and a loading track on the north edge.
for(let x=-86;x<=-33;x++)for(let z=-63;z<=-55;z++){
 if(x%13===0||x%13===-1||z===-59)continue
 put(x,63,z,'farmland[moisture=7]')
 put(x,64,z,x<-61?'wheat[age=7]':x<-48?'potatoes[age=6]':'carrots[age=7]')
}
for(let x of [-85,-73,-60,-47,-36]){box(x,64,-54,x,65,-54,log);put(x,66,-54,lamp);stack(x+1,-54)}
road(-87,-52,-32,-52,1)























road(-62,-53,-61,-30,2)
road(-36,-52,-31,-30,2)
road(-85,-52,-85,-28,2)
// Twin grain silos and covered hay storage.
for(let x of [57,69]){
 for(let i=-5;i<=5;i++)for(let k=-5;k<=5;k++){
  let r=hypot(i,k)
  if(r>5)continue
  box(x+i,64,-50+k,x+i,77,-50+k,r>4?'stripped_spruce_wood':pine)
  for(let y of [65,71,77])put(x+i,y,-50+k,metal)
  let h=83-floor(r)
  box(x+i,78,-50+k,x+i,h,-50+k,roof)
  put(x+i,h+1,-50+k,snow)
 }
 box(x-1,64,-46,x+1,67,-45,trim)
 box(x-1,68,-45,x+1,68,-45,log)
 put(x,67,-44,glow);put(x,66,-44,'hay_block')
 box(x,64,-44,x,65,-44,'hay_block')
}
box(57,76,-50,69,76,-50,'iron_block')

stack(56,-42);stack(68,-42)








road(63,-42,61,-33,2)
road(44,-55,63,-58,1);road(63,-58,87,-44,2);road(87,-44,92,-30,2)
for(let [x,z] of [[-25,-42],[-85,-25],[9,-44],[77,-34],[46,48],[59,26],[-70,12],[-31,43]]){
 for(let i of [-3,3])for(let k of [-2,2])box(x+i,64,z+k,x+i,67,z+k,log)
 box(x-4,68,z-3,x+4,68,z+3,pine);box(x-4,69,z-3,x+4,69,z+3,snow)
 for(let i of [-2,2])put(x+i,67,z,hung)
 stack(x-2,z-2);put(x+2,64,z-2,deco.parcel)
}
// Thin woodland fingers break sightlines, leaving the road edges clear.
for(let [x,z] of [[-94,-19],[-91,25],[-92,-47],[-81,15],[-67,-20],[-61,-15],[-54,-22],[-53,-9],[-49,16],[-33,48],[-59,57],[-4,61],[16,62],[61,61],[87,60],[95,-30],[78,-54],[91,-49],[53,-43],[44,-40],[44,-26],[27,-39],[35,-15],[9,-52],[-9,-46],[-16,-39],[-40,-48],[72,32],[54,38],[54,27],[58,-17],[89,17],[-31,-20],[-7,32],[6,40],[46,56],[-45,54],[-64,48],[-34,20]]){
 if(at(x,63,z)===snow&&at(x,64,z)===air)tree(x,64,z,8+floor(rand()*5))
}
for(let [x,z] of [[-91,5],[-77,12],[-63,5],[-42,11],[-61,-28],[-53,-27],[-35,-30],[-18,-26],[11,-37],[32,-31],[48,-30],[71,-32],[87,-26],[65,3],[54,10],[37,5],[44,26],[66,31],[83,32],[70,52],[36,52],[20,54],[-11,52],[-27,58],[-47,49],[-63,43],[-87,41],[-57,21],[-35,11],[5,33]]){
 if(at(x,64,z)===air&&at(x,68,z)===air)post(x,z)
}
for(let [x,z] of [[-72,14],[-68,-20],[-53,-29],[-40,25],[-25,43],[12,49],[38,-27],[67,36],[79,33],[41,19],[91,-34],[-63,52]]){
 if([air,'short_grass'].includes(at(x,64,z)))stack(x,z)
}
for(let [x,z] of [[-70,55],[46,43],[83,-45],[-9,-50]]){
 if(at(x,64,z)===air)tree(x,64,z,9,true)
}
// Anchor each job to real equipment, with a visible instruction and a clear 3 by 3 apron.
for(let [k,[x,z,title,place]] of jobs.entries()){
 box(x-1,64,z+1,x+1,67,z+3,air)
 box(x-1,63,z+1,x+1,63,z+3,pine)
 for(let i of [-1,1]){
  box(x+i,64,z-1,x+i,67,z-1,log)
  put(x+i,64,z,k===8?log:pine)
  put(x+i,65,z,lamp)
 }
 box(x,64,z-1,x,67,z-1,pine)
 box(x-1,67,z-1,x+1,67,z-1,deco.swag)
 put(x,63,z,pine);put(x,64,z,deco['job'+k]);put(x,65,z,air)
 sign(x,66,z,'south',[place,title,'ПКМ','пустой рукой'])
}
// All doors open south. Low counters by shelters never obstruct their exit.
for(let [i,[x,z]] of hides.entries()){
 const b=i%2?trim:'hay_block'
 box(x-1,64,z-1,x+1,66,z,b)
 box(x-1,64,z+1,x+1,66,z+2,air)
 box(x,64,z,x,65,z,air)
 put(x,67,z,'soul_lantern')
 if(i%2===0){put(x-1,67,z-1,b);put(x+1,67,z-1,snow)}
 else for(let dx of [-1,1]){box(x+dx,64,z,x+dx,65,z,pine);put(x+dx,66,z,log)}
 box(x-1,63,z-1,x+1,63,z+1,pine)
}
// Narrow the western side panel of the porch wardrobe, not the lane to the woodpile.
box(22,64,-45,22,66,-44,air)
put(23,67,-45,trim)
for(let [x,z] of caches){
 box(x,64,z+1,x,66,z+2,air);put(x,64,z,'barrel[facing=south]');put(x,65,z,lamp)
}
// Amber crest above the public entrance. The sign faces the street.
const shopfronts=[[-46,-32,70],[-84,-5,68],[-45,29,68],[-70,38,68],[-12,49,68],[79,-8,71],[48,-1,68],[25,45,68],[28,-48,68],[-71,-34,68],[82,47,68]]
for(let [k,[x,z,h]] of shopfronts.entries()){
 put(x,h,z,'honeycomb_block')
 for(let dx of [-1,1]){
  put(x+dx,h,z,glow)
  put(x+dx,h-1,z,hung)
 }
 sign(x,h,z+1,'south',['✦',jobs[k][3],k===8?'Дрова слева':jobs[k][2],'✦'])
}
// A pair of unlit gift carts by the rink, with an open crossing back to the road.
for(let [x,z] of [[17,12],[33,10],[-41,-7],[-19,-21],[58,-27]]){
 if(at(x,64,z)!==air)continue
 box(x-1,64,z,x+1,64,z,trim)
 put(x-1,65,z,deco.mint);put(x,65,z,lamp);put(x+1,65,z,deco.parcel)
}
// No exits through hidden collision holes. Deep snow and rocks give a visible warning first.
for(let s of [-1,1]){
 box(-104,48,s*76,104,175,s*76,'barrier')
 box(s*104,48,-76,s*104,175,76,'barrier')
}
for(let x=-106;x<=106;x++)for(let z=-78;z<=78;z++)for(let y=64;y<112;y++){
 let b=at(x,y,z),below=at(x,y-1,z)
 if((b==='snow'||b.startsWith('snow['))&&([air,lamp,hung,'snow','spruce_fence','packed_ice','blue_ice','short_grass'].includes(below)||below.startsWith('snow[')))put(x,y,z,air)
 if(b==='short_grass'&&!['grass_block','coarse_dirt'].includes(below))put(x,y,z,air)
 if(b===hung&&at(x,y+1,z)===leaf)put(x,y+1,z,trim)
 if(b===lamp&&below===leaf)put(x,y-1,z,trim)
}
const world='build/game/saves/Farm-Winter-0.9.0'
save(world+'/region',get,names)
export {at,names,get,jobs,hides,caches,world,roads}






