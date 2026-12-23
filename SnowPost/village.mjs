import fs from 'node:fs'
import {save,generateLevel,signs} from './region.mjs'
import {items as deco} from './pack.mjs'
import assert from 'node:assert/strict'
const {abs,hypot,round,max,min,sin,cos,floor}=Math
let seed=231226
const rand=()=>((seed=Math.imul(seed,1664525)+1013904223>>>0)/4294967296)
const names=['air'],keys=new Map([['air',0]]),cells=new Uint16Array(192*192*128)
const index=(x,y,z)=>(y-48)*192*192+(z+96)*192+x+96
const get=(x,y,z)=>cells[index(x,y,z)]||0,at=(x,y,z)=>names[get(x,y,z)]
function put(x,y,z,b){assert(b&&x>=-96&&x<96&&z>=-96&&z<96&&y>=48&&y<176)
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
for(let x=-96;x<96;x++)for(let z=-96;z<96;z++){
 const d=hypot(x,z*.95),f=d+sin(x*.19+z*.08)*2.5+sin(z*.13)*3
 const h=63+round(max(0,f-41)*.24+max(0,min(34,f-51))*(.86+.32*cos(x*.21-z*.075)+.17*sin(z*.33+x*.13)))
 top.set(x+','+z,h)
 box(x,48,z,x,h-2,z,'stone');put(x,h-1,z,h>69?'andesite':'dirt');put(x,h,z,h>75&&rand()<.18?'stone':snow)
 if(d<41&&d>37&&rand()<.38)put(x,64,z,'snow[layers='+floor(rand()*4+1)+']')
}
for(let x=-87;x<88;x+=4)for(let z=-87;z<88;z+=4){
 let i=x+floor(rand()*3),k=z+floor(rand()*3),d=hypot(i,k)
 if(d<40||d>78||i<0&&abs(k-8)<7||rand()<.17)continue
 tree(i,top.get(i+','+k)+1,k,5+floor(rand()*8))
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
for(let [x,z,X,Z,w] of [[0,28,0,6,2],[0,6,0,-17,3],[-47,8,6,8,3],[6,8,25,5,2],[-11,-5,10,-5,2],[9,0,23,5,2],[-26,9,-26,-3,2],[24,6,24,1,2],[-20,-3,-12,-10,1],[12,-9,20,-6,1],[-26,8,-16,19,1],[-16,19,0,24,1]])road(x,z,X,Z,w)
for(let x=-11;x<=11;x++)for(let z=-12;z<=9;z++){
 const d=hypot(x,z)
 if(d<10.6)put(x,63,z,d<4?'polished_andesite':d>8.8||x%5===0||z%5===0?'andesite':rand()<.5?'stone_bricks':'cobblestone')
}
tree(0,64,0,14,true)
function post(x,z){
 put(x,63,z,rock);box(x,64,z,x,64,z,metal);box(x,65,z,x,67,z,'dark_oak_fence')
 put(x,68,z,trim);put(x,69,z,lamp)
 for(let i of [-1,1]){put(x+i,68,z,trim);put(x+i,67,z,hung);put(x+i,69,z,'snow')}
}
for(let p of [[-5,21],[5,21],[-6,11],[6,11],[-8,-9],[8,-9],[-17,5],[-31,11],[-39,5],[14,10],[30,4],[-12,17],[13,-12],[-15,-13]])post(...p)
// Postal road into a snowed-in mountain pass
for(let x=-61;x<=-42;x++)for(let z=1;z<=15;z++){
 let h=72+round((-42-x)*.5+sin(x+z))+floor(rand()*3)
 box(x,61,z,x,h,z,'stone');put(x,h+1,z,snow)
}
for(let x=-57;x<=-42;x++){
 box(x,63,4,x,70,12,rock);box(x,64,5,x,68,11,air);box(x,69,6,x,69,10,air)
 for(let z=5;z<=11;z++)put(x,63,z,'gravel')
 if(x%4===0){box(x,64,5,x,68,5,log);box(x,64,11,x,68,11,log);box(x,68,5,x,68,11,log);put(x,67,8,hung)}
}
for(let z=4;z<=12;z++)for(let x=-57;x<=-44;x++){
 const h=min(71,round(64+(-44-x)*.72+rand()*1.9+cos(z*1.7)))
 box(x,64,z,x,h,z,snow)
}
for(let z of [4,12]){box(-41,63,z,-41,70,z,rock);put(-41,71,z,lamp)}
box(-41,70,4,-41,71,12,metal);box(-41,72,4,-41,72,12,snow)
for(let z=5;z<=11;z++){put(-38,65,z,z%2?'red_wool':'white_wool');if(z===5||z===11){put(-38,64,z,log);put(-38,66,z,lamp)}}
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
chalet(-26,-10,7,6,5,'dark_prismarine','stripped_spruce_wood')
chalet(25,-6,7,6,5,'bricks','white_terracotta')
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
box(-9,64,-31,-3,67,-31,deco.shelf)
box(-9,64,-27,-3,64,-27,pine)
for(let x of [-8,-5,-3])put(x,64,-27,deco.post)
put(-6,65,-27,lamp);put(-9,65,-27,deco.parcel)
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
// Bakery & carriage workshop
for(let [x,z] of [[-26,-10],[25,-6]]){
 box(x-6,68,z,x+6,68,z,log)
 for(let i of [-4,0,4])put(x+i,67,z,hung)
 rug(x-1,z-3,x+1,z+3)
 for(let i of [-1,1]){
  box(x+5*i,64,z-5,x+5*i,65,z-4,'bookshelf')
  put(x+5*i,66,z-5,lamp)
  put(x+5*i,64,z+4,deco.mint)
  put(x+4*i,64,z+4,deco.parcel)
 }
}
box(19,64,-8,22,64,-8,oak);put(20,64,-8,deco.tea);put(22,64,-8,deco.tea)
box(20,64,-10,22,65,-10,'bricks')
put(21,65,-10,glow);box(20,66,-10,22,66,-10,rock);box(21,67,-10,21,73,-10,'bricks')
for(let i of [28,30]){put(i,64,-5,deco.chair);put(i,64,-4,deco.tea);put(i,64,-3,deco.chair)}
for(let i of [-31,-30,-29]){put(i,64,-11,pine);put(i,65,-11,i%2?'crafting_table':'smithing_table');put(i,66,-11,lamp)}
box(-23,64,-12,-20,64,-12,trim)
for(let x of [-23,-21,-20])put(x,65,-12,x%2?deco.parcel:deco.mint)
put(-21,64,-8,deco.post);put(-22,64,-9,deco.chair);put(-30,64,-8,deco.tea)
// Winter stalls on either side of the square
for(let [x,z,t] of [[-12,0,green],[12,0,red],[-16,13,red]]){
 box(x-3,63,z-2,x+3,63,z+2,pine)
 for(let dx of [-3,3])for(let dz of [-2,2])box(x+dx,64,z+dz,x+dx,67,z+dz,log)
 for(let i=-3;i<=3;i++){
  let r=i%2?t:'white_wool'
  box(x+i,68,z-3,x+i,68,z+3,r);put(x+i,67,z+3,r);put(x+i,69,z,'snow')
 }
 for(let dx of [-2,2])put(x+dx,67,z+1,hung)
 for(let i=-2;i<=2;i++)put(x+i,64,z+1,i%2?deco.tea:pine)
 put(x,65,z+1,lamp)
 put(x+2,64,z-1,deco.mint);put(x-2,64,z-1,deco.parcel)
}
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
for(let [x,z,h] of [[-34,18,12],[-28,23,9],[-22,20,9],[-16,27,9],[9,16,7],[35,9,9],[-12,-25,7],[13,-19,10],[19,-20,9],[27,-18,12],[29,-24,10],[-20,-25,9],[-13,20,7],[6,29,10],[-8,31,9],[9,34,9],[23,36,9],[-22,28,10],[-32,-28,10],[-36,-7,9],[-36,0,9]])tree(x,64,z,h)
for(let x of [-11,10,17,31,-21,-35]){let z=x===10?25:x===17?9:x===31?8:x===-21?14:x===-35?3:9;box(x,64,z,x,65,z,snow);put(x,66,z,'carved_pumpkin[facing=south]');put(x,67,z,metal)}
// Keep lanterns anchored to timber. Remove snow which was overtaken by a tree or roof.
for(let x=-95;x<=95;x++)for(let z=-95;z<=95;z++)for(let y=64;y<160;y++){
 const b=at(x,y,z)
 if(b.startsWith('snow[')||b==='snow'){
  let below=at(x,y-1,z)
  if([air,lamp,hung,'snow','spruce_fence','packed_ice','blue_ice'].includes(below)||below.startsWith('snow['))put(x,y,z,air)
 }
 if(b===lamp&&at(x,y-1,z)===leaf)put(x,y-1,z,trim)
}
// Walkable, irregular valley perimeter set inside a continuous tree belt.
for(let x=-57;x<=57;x++)for(let z=-57;z<=57;z++){
 const r=hypot(x,z*.97)+sin(x*.21)*1.4+cos(z*.17)*1.8
 if(r>43&&r<45.4&&!(x<0&&z>=3&&z<=13)){
  const h=top.get(x+','+z)
  for(let y=h+1;y<=100;y++)if(at(x,y,z)===air)put(x,y,z,'barrier')
 }
}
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
for(let x of [-1,1]){put(x,64,3,deco.parcel);put(x,64,-3,deco.mint)}
// A timber clock turret, bakery canopy and parcel depot bell.
box(-2,77,-19,2,83,-15,trim)
for(let x of [-2,2])for(let z of [-19,-15])box(x,77,z,x,84,z,log)
for(let x of [-1,1])box(x,80,-15,x,82,-15,glow)
put(0,81,-15,deco.clock)
box(-2,79,-15,2,79,-15,deco.swag)
for(let r=3;r>=0;r--){
 box(-r,87-r,-17-r,r,87-r,-17+r,'dark_prismarine')
 box(-r,88-r,-17-r,r,88-r,-17+r,snow)
}
put(0,89,-17,gold);put(0,90,-17,'lightning_rod[facing=up]')
for(let x=21;x<=29;x++){
 let t=x%2?red:'white_wool'
 box(x,68,1,x,68,3,t);put(x,67,3,t)
}
for(let x of [21,29])box(x,64,3,x,66,3,log)
box(-29,68,-2,-23,68,-2,deco.rail)
for(let x of [-29,-23])box(x,64,-2,x,67,-2,log)
function sign(x,y,z,facing,lines){
 put(x,y,z,'dark_oak_wall_sign[facing='+facing+']')
 signs.push([x,y,z,lines])
}
sign(-4,65,-13,'south',['ПИСЬМА','Деду Морозу','Великий Устюг','до 23:55'])
sign(-3,66,-30,'south',['Письмо № 31','«Дедушка,','верни нам','сани!»'])
sign(0,68,-15,'south',['❄  31.XII  ❄','Полуночная','почта','до полуночи'])
sign(25,68,4,'south',['ПЕКАРНЯ','Булочки','с корицей','и какао'])
sign(-26,68,-1,'south',['МАСТЕРСКАЯ','Починка саней','и игрушек','★'])
sign(-37,65,8,'east',['ПЕРЕВАЛ','закрыт','Сошла лавина','31 декабря'])
const world='build/saves/SnowPost'
fs.mkdirSync(world,{recursive:true})
const cfg=JSON.parse(fs.readFileSync('base.json','utf8'))
for(let [k,v] of Object.entries({SpawnX:0,SpawnZ:24,SpawnY:64,DayTime:'12750',LevelName:'Снежная долина  •  Полуночная почта',Difficulty:0,allowCommands:1,WasModded:0,raining:1,rainTime:1500000,clearWeatherTime:0}))cfg[k][1]=v
cfg.DataPacks[1].Enabled[1]=[8,'vanilla']
for(let [k,v] of Object.entries({spawnRadius:'0',randomTickSpeed:'0',doMobSpawning:'false',doWeatherCycle:'false',doDaylightCycle:'false',doFireTick:'false',fallDamage:'false'}))cfg.GameRules[1][k]=[8,v]
cfg.WorldGenSettings[1].dimensions[1]['minecraft:overworld'][1].generator[1].settings[1].biome[1]='minecraft:snowy_plains'
fs.writeFileSync('world-settings.json',JSON.stringify(cfg))
generateLevel(world+'/level.dat')
save(world+'/region',get,names)
console.log(names.length,'block states')
export {at,names,get}


