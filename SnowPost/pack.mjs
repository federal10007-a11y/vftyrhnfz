import fs from 'node:fs'
import assert from 'node:assert/strict'
const root='build/pack/'
function json(file,data){fs.mkdirSync(root+file.slice(0,file.lastIndexOf('/')),{recursive:true});fs.writeFileSync(root+file,JSON.stringify(data))}
json('pack.mcmeta',{pack:{pack_format:34,description:'Полуночная почта  •  Снежная долина'}})
const manifest=[]
export const items={}
function model(name,id,draw){
 const elements=[],textures={particle:'minecraft:block/spruce_planks'}
 const block=id+'_concrete'
 items[name]=block
 function cub(x,y,z,w,h,d,tex){
  const from=[x,y,z],to=[x+w,y+h,z+d]
  assert(from.every(v=>v>=-16)&&to.every(v=>v<=32)&&Math.min(w,h,d)>0)
  textures[tex]='minecraft:block/'+tex
  const faces={}
  for(const dir of ['up','down','east','west','north','south']){
   const [a,b]=['up','down'].includes(dir)?[w,d]:['east','west'].includes(dir)?[d,h]:[w,h]
   faces[dir]={uv:[0,0,Math.min(16,a),Math.min(16,b)],texture:'#'+tex}
  }
  elements.push({from,to,faces})
 }
 draw(cub)
 json('assets/minecraft/models/block/'+block+'.json',{textures,elements})
 manifest.push({name,block,cuboids:elements.length,source:'SnowPost/pack.mjs',material:'Minecraft Java 1.21.1 vanilla references only',collision:'solid unit block, decorations above are visual',bounds_checked:true})
}
const wood='spruce_planks',edge='dark_oak_planks',red='red_wool',white='white_wool',gold='gold_block',green='green_wool',pine='dark_prismarine',ink='black_wool',paper='birch_planks'
function desk(c){
 c(0,0,0,16,16,16,wood)
 c(0,0,-.25,16,2,16.5,edge)
 c(-.3,14,-.4,16.6,2,16.8,edge)
 for(let y of [3,9]){c(1,y,16,14,4,.25,'stripped_spruce_log');c(6,y+1,16.25,4,1.5,.75,gold)}
}
model('post','blue',c=>{
 desk(c)
 for(const [x,z,y] of [[1,6,16],[2,7,16.6],[1,8,17.2],[2,9,17.8]]){c(x,y,z,8,.6,5,white);c(x+3,y+.6,z+2,2,.2,1.5,red)}
 c(11,16,3,4,3,4,ink);c(12,19,4,2,1,2,gold)
 for(let i=0;i<5;i++)c(12-i,20+i*1.7,4,1+i*.4,2,1,i===0?edge:white)
 c(12,16,11,3,1,3,gold);c(13,17,12,1,3,1,edge);c(12,20,11,3,2,3,red)
})
model('tea','brown',c=>{
 desk(c)
 c(0,16,7,16,.2,8,red)
 for(let x of [1,13])c(x,16.2,7,.6,.15,8,gold)
 for(let [x,z,col] of [[2,9,white],[10,4,green]]){
  c(x,16.25,z,4,4,4,col);c(x+.3,20.26,z+.3,3.4,.1,3.4,'brown_concrete')
  c(x+4,17,z+1,1.7,.6,1,col);c(x+4,19,z+1,1.7,.6,1,col);c(x+5.2,17,z+1,.5,2,1,col)
 }
 c(8,16.25,10,6,.4,5,paper)
 for(let [x,z] of [[8,10],[11,10],[10,12.5]]){c(x,16.65,z,2.4,2.3,2.4,'orange_wool');c(x+.7,19,z+.5,1,.45,1,green)}
})
function box(c,x,y,z,w,h,d,col,ribbon){
 c(x,y,z,w,h,d,col);c(x-.25,y+h-1.5,z-.25,w+.5,1.5,d+.5,col)
 c(x+w/2-1,y,z-.32,2,h+.1,d+.64,ribbon);c(x-.32,y,z+d/2-1,w+.64,h+.16,2,ribbon)
 for(let i of [-1,1])c(x+w/2+i*1.5-1.3,y+h+.1,z+d/2-1,2.6,1.5,2,ribbon)
}
model('parcel','pink',c=>box(c,0,0,0,16,16,16,red,gold))
model('mint','cyan',c=>box(c,0,0,0,16,16,16,pine,white))
model('shelf','black',c=>{
 c(0,0,0,16,16,16,edge)
 for(let j=0;j<3;j++)for(let i=0;i<3;i++){
  c(1+5*i,1+5*j,16,4,4,.15,wood)
  if((i+j)%3===0)continue
  c(1.2+5*i,1.5+5*j,16.16,3.6,2.7,.1,paper);c(2.3+5*i,2.2+5*j,16.3,1.4,1,.15,red)
 }
})
model('swag','purple',c=>{
 c(0,0,0,16,16,16,edge)
 for(let j=0;j<8;j++){
  let y=11-Math.round(5*Math.sin((j+.5)*Math.PI/8))
  for(let z of [-2,16]){
   c(2*j,y,z,2,3,2,j%2?pine:green)
   if(j%2===0)c(2*j+.2,y-2,z-.1,1.6,2.4,2.2,[gold,red,'sea_lantern',gold][j>>1])
  }
 }
})
model('clock','yellow',c=>{
 c(0,0,0,16,16,16,wood);c(1,1,16,14,14,1,gold);c(2,2,17,12,12,.5,paper)
 for(let [x,y] of [[8,13],[3,8],[13,8],[8,3]])c(x-.5,y-.5,17.5,1,1,.5,edge)
 c(7.5,8,17.6,1,4,1,ink);c(6.5,10,17.6,1,1,1,ink);c(5.5,11,17.6,1,1,1,ink);c(7,7,18.6,2,2,.6,red)
})
model('mitten','light_blue',c=>{
 c(0,0,0,16,16,16,wood)
 c(2,12,16,12,1,1,edge)
 for(const [x,t] of [[3,red],[9,red]]){
  c(x,4,16.1,4,6,1.9,t);c(x-.4,9,16.1,4.8,2,2.2,white);c(x===3?7:8,6,16.2,1,2,1.7,t)
  c(x+1.5,5,18,1,3,.25,white);c(x+.5,6,18.02,3,1,.25,white)
 }
})
model('chair','gray',c=>{
 for(let x of [1,13])for(let z of [1,13])c(x,0,z,2,7,2,edge)
 c(0,6,0,16,3,16,wood);c(.5,9,.5,15,2,15,red)
 c(0,8,0,16,8,2,wood);c(2,10,2,12,5,1,red);c(6,10.5,3,4,4,.25,gold)
})
model('rail','lime',c=>{
 c(0,0,0,16,16,16,'spruce_log')
 for(let x of [1,6,11]){c(x,11,16,3,2,3,edge);c(x+.5,9,16.2,2,2,2,gold);c(x,7,16,3,2,3,gold)}
})
fs.writeFileSync('build/models.json',JSON.stringify(manifest,null,2))
