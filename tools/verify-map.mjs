import fs from 'node:fs'
import z from 'node:zlib'
import assert from 'node:assert/strict'
const dir=process.argv[2]+'/region'
function read(b){
 let i=0
 const u=()=>b[i++],s=()=>b.readUInt16BE((i+=2)-2),n=()=>b.readInt32BE((i+=4)-4),str=()=>{let len=s();return b.toString('utf8',i,i+=len)}
 function val(t){switch(t){
 case 1:return b.readInt8(i++);case 2:return s();case 3:return n();case 4:i+=8;return;case 5:i+=4;return;case 6:i+=8;return;case 7:i=n()+i;return;case 8:return str()
 case 9:{const t=u();return Array.from({length:n()},()=>val(t))}
 case 10:{const o={};let a;while(a=u()){const k=str();o[k]=val(a)}return o}
 case 11:i=4*n()+i;return;case 12:{let len=n()*8;return b.subarray(i,i+=len)}
 default:throw Error(t)}}
 u();str();return val(10)
}
let cells=new Map, ids=new Map,names=[]
for(const file of fs.readdirSync(dir).filter(f=>f.endsWith('.mca'))){
 let b=fs.readFileSync(dir+'/'+file)
 for(let p=0;p<4096;p+=4){
 let i=b.readUIntBE(p,3)*4096;if(!i)continue
 const c=read(z.inflateSync(b.subarray(i+5,i+4+b.readUInt32BE(i))))
 for(let {Y,block_states:q} of c.sections){
 if(!q)continue
 let map=q.palette.map(a=>{let id=a.Name.slice(10);if(!ids.has(id)){ids.set(id,names.length);names.push(id)}return ids.get(id)})
 let arr=new Uint16Array(4096),bits=Math.max(4,Math.ceil(Math.log2(map.length))),per=Math.floor(64/bits)
 if(!q.data)arr.fill(map[0])
 else for(let j=0;j<4096;j++){
 let off=j%per*bits,idx=(j/per|0)*8+7-(off>>3),v=(q.data[idx]|(q.data[idx-1]<<8))>>(off%8)&((1<<bits)-1);arr[j]=map[v]}
 cells.set((c.xPos*256+c.zPos)*32+Y,arr)
 }}}
function at(x,y,z){let a=cells.get(((x>>4)*256+(z>>4))*32+(y>>4));return a?names[a[(x&15)+16*(z&15)+256*(y&15)]]:'air'}
console.log(cells.size,names.length,at(0,67,1121),at(-104,65,0))
const shelters=[[-11,6],[23,-44],[-34,-31],[-82,-43],[-54,12],[-74,-11],[-25,37],[-52,24],[71,-20],[85,44],[31,29],[-23,44]]
const herd=fs.readFileSync(process.argv[2]+'/datapacks/farm/data/farm/function/herd.mcfunction','utf8')
const spawn=[...herd.matchAll(/summon (?:cow|sheep|pig|chicken) (-?\d+\.5) 64 (-?\d+\.5)/g)].map(m=>[Math.floor(+m[1]),Math.floor(+m[2])])
assert.equal(spawn.length,64)
const tasks=[],pads=[],walls=[]
let free=b=>['air','short_grass','poppy','dandelion','cornflower','azure_bluet'].includes(b)
const open=(x,y,z)=>free(at(x,y,z))&&free(at(x,y+1,z))&&!['air','water','barrier'].includes(at(x,y-1,z))
for(let [xmin,zmin,xmax,zmax,h] of [[-104,-76,104,76,64],[-13,1105,13,1128,68]]){
 for(let x=xmin;x<=xmax;x++)for(let z=zmin;z<=zmax;z++){
 let b=at(x,h-1,z)
 if(b==='honeycomb_block')tasks.push([x,z])
 if(b.endsWith('concrete'))pads.push([x,z,b])
 if((x===xmin||x===xmax||z===zmin||z===zmax)&&at(x,h,z)!=='barrier')walls.push([x,z])

 }
 let queue=[[0,h===64?16:1121]],seen=new Set
 for(let i=0;i<queue.length;i++){
 let [x,z]=queue[i];if(seen.has(x+','+z)||!open(x,h,z)||x<=xmin||x>=xmax||z<=zmin||z>=zmax)continue
 seen.add(x+','+z);queue.push([x+1,z],[x-1,z],[x,z+1],[x,z-1])
 }
 const points=h===64?[...tasks,...shelters,...spawn]:pads
 for(const [x,z] of points)assert(seen.has(x+','+z),'No path to '+[x,z])
 console.log('Reachable floor tiles',seen.size,'target positions',points.length)
}
assert.equal(walls.length,0)
assert.equal(tasks.length,11)
assert.equal(pads.length,36)
for(const [x,y,z,wood] of [[-76,64,-43,'spruce'],[-42,64,-41,'spruce'],[-17,64,42,'oak'],[24,68,-40,'spruce'],[28,68,-40,'spruce']]){
 assert.equal(at(x,y,z),wood+'_planks')
 assert.equal(at(x,y===68?67:65,z),'lantern')
}
for(let x=-104;x<=104;x++)for(let z=-76;z<=76;z++){
 const b=at(x,64,z),ground=at(x,63,z)
 if(b==='brown_mushroom') assert.equal(ground,'podzol')
 if(b==='fern')assert(['grass_block','dirt','coarse_dirt','podzol','rooted_dirt'].includes(ground),'Fern '+[x,z,ground])
}
assert.equal(at(-21,65,-45),'potted_brown_mushroom')
console.log('PASS: Alpine Fix 1 routes, borders, lanterns, mushrooms and ferns')
