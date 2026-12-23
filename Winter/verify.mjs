import {at,jobs,hides,caches,world} from './village.mjs'
import {signs} from './region.mjs'
import fs from 'node:fs'
import assert from 'node:assert/strict'
const floor=new Set(['grass_block','snow_block','packed_mud','coarse_dirt','gravel','cobblestone','spruce_planks','polished_andesite','andesite','stone_bricks','oak_planks','packed_ice','blue_ice','dirt'])
const pass=b=>b==='air'||b==='short_grass'||b.endsWith('_carpet')||b.includes('wall_sign')
const clear=(x,z)=>floor.has(at(x,63,z))&&[64,65,66].every(y=>pass(at(x,y,z)))
let miss=[],targets=[]
function walk(x,z,closed){
 let dist=new Map(),q=[[x,z,0]]
 for(let j=0;j<q.length;j++){
  let [x,z,d]=q[j],k=x+','+z
  if(Math.abs(x)>=104||Math.abs(z)>=76||dist.has(k)||closed===k||!clear(x,z))continue
  dist.set(k,d);q.push([x+1,z,d+1],[x-1,z,d+1],[x,z+1,d+1],[x,z-1,d+1])
 }
 return dist
}
const dist=walk(0,16)
function check(x,z,kind){let k=x+','+z;if(!dist.has(k))miss.push([kind,k,at(x,63,z),at(x,64,z),at(x,65,z),at(x,66,z)]);else targets.push([x,z])}
for(let [x,z,n] of jobs){
 for(let i=-1;i<=1;i++)for(let j=1;j<=3;j++)check(x+i,z+j,n)
 assert(at(x,64,z).endsWith('terracotta'),n)
 assert(at(x,66,z).includes('wall_sign'),n)
}
for(let [x,z] of [...hides,...caches])check(x,z+1,'shelter/cache')
for(let [x,z] of [[0,0],[0,-10],[-11,8],[-96,8],[0,-16],[0,-32],[7,-20],[25,-12],[-26,-16],[63,-43],[28,-48],[22,22],[-46,-53]])check(x,z,'landmark')
for(let s of [-1,1])for(let i=-104;i<=104;i++)for(let y=48;y<=175;y++){
 assert.equal(at(i,y,76*s),'barrier')
 if(Math.abs(i)<=76)assert.equal(at(104*s,y,i),'barrier')
}
const floats=[]
for(let x=-102;x<=102;x++)for(let z=-74;z<=74;z++)for(let y=64;y<95;y++){
 let b=at(x,y,z);if(b==='air'||b==='barrier')continue
 if([[1,0,0],[-1,0,0],[0,1,0],[0,-1,0],[0,0,1],[0,0,-1]].every(([a,c,d])=>at(x+a,y+c,z+d)==='air'))floats.push([b,x,y,z])
}
console.log('Reachable',dist.size,'targets',targets.length,'missing',miss.length,JSON.stringify(miss.slice(0,9)),'floating',floats.length,JSON.stringify(floats.slice(0,9)))
console.log('distances',jobs.map(([x,z,n])=>[n,dist.get([x,z+2].join())]))
for(let [x,y,z] of signs)assert(at(x,y,z).includes('wall_sign'),'sign '+[x,y,z])
assert(!miss.length)
let rng=47126
const random=()=>((rng=Math.imul(rng,1664525)+1013904223>>>0)/4294967296)
const groups=[[-26,-10],[25,-6],[-78,-1],[-76,22],[-43,35],[-16,55],[23,-23],[58,16],[78,19],[-43,-19],[40,19],[-76,50]]
const spawns=[]
for(let i=0;i<64;i++){
 let [cx,cz]=groups[i%groups.length],x,z,tries=0
 do{
  if(++tries>1600)throw Error('spawn '+i)
  x=cx+Math.floor(random()*(i%12<2?11:21))-(i%12<2?5:10);z=cz+Math.floor(random()*(i%12<2?7:13))-(i%12<2?3:6)
 }while(!dist.has(x+','+z)||at(x,64,z)!=='air'||!['grass_block','snow_block','coarse_dirt'].includes(at(x,63,z))||spawns.some(([a,b])=>Math.hypot(a-x,b-z)<2.9)||![[1,0],[0,1],[-1,0],[0,-1]].every(([a,b])=>clear(x+a,z+b))||[...jobs,...hides].some(([a,b])=>Math.hypot(a-x,b-z)<4))
 spawns.push([x,z])
}
const fn=world+'/datapacks/farm/data/farm/function/'
if(fs.existsSync(fn+'herd.mcfunction')){
 let i=0
 const herd=fs.readFileSync(fn+'herd.mcfunction','utf8').replace(/(summon (?:cow|sheep|pig|chicken)) -?\d+\.5 64 -?\d+\.5/g,(_,t)=>{let [x,z]=spawns[i++];return t+' '+(x+.5)+' 64 '+(z+.5)})
 assert.equal(i,64)
 fs.writeFileSync(fn+'herd.mcfunction',herd)
}
fs.writeFileSync('build/layout.json',JSON.stringify({jobs,hides,caches,spawns}))
console.log('PASS 64 spawns, 11 service counters, 12 shelters, 3 caches, boundaries')
export {dist,spawns}

