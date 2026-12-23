// Target the original Alpine Grip save only. Patch edited section palettes without rebuilding the world.
import fs from 'node:fs'
import {inflateSync,deflateSync,gunzipSync,gzipSync} from 'node:zlib'
import path from 'node:path'
import assert from 'node:assert/strict'
const world=process.argv[2]
const plans=new Map()
function change(x,y,z,from,to){
 const k=[x>>4,z>>4].join()
 if(!plans.has(k))plans.set(k,[])
 plans.get(k).push({x,y,z,from,to})
}
for(const [x,z] of [[-32,-35],[-29,-43],[-29,-33],[-27,-54],[-25,-49],[-21,-50],[-18,-41],[-14,-44],[-13,-35],[-11,-29]])
 change(x,63,z,'grass_block','podzol')
change(-21,65,-45,'brown_mushroom','potted_brown_mushroom')
for(const [x,z,dz] of [[31,11,1],[36,43,-3],[-30,54,-1]]){
 change(x,64,z,'fern','air')
 change(x,64,z+dz,'air','fern')
}
for(const [x,y,z,wood] of [[-76,64,-43,'spruce'],[-42,64,-41,'spruce'],[-17,64,42,'oak'],[24,68,-40,'spruce'],[28,68,-40,'spruce']])
 change(x,y,z,wood+'_slab',wood+'_planks')

function parse(b){
 let i=0
 const u=()=>b[i++],s=()=>b.readUInt16BE((i+=2)-2),n=()=>b.readInt32BE((i+=4)-4),str=()=>{let len=s();return b.toString('utf8',i,i+=len)}
 function val(t){
  switch(t){
   case 1:return b.readInt8(i++)
   case 2:return s()
   case 3:return n()
   case 4:case 6:i+=8;return
   case 5:i+=4;return
   case 7:i=n()+i;return
   case 8:return str()
   case 9:{const type=u(),start=i,a=Array.from({length:n()},()=>val(type));a.start=start;a.end=i;return a}
   case 10:{const o=Object.create(null);let a;while(a=u()){const k=str();o[k]=val(a)}return o}
   case 11:i=4*n()+i;return
   case 12:{const start=i,len=n()*8;return {start,bytes:b.subarray(i,i+=len),end:i}}
   default:throw Error('Unsupported NBT tag '+t)
  }
 }
 assert.equal(u(),10);str();const result=val(10);assert.equal(i,b.length);return result
}
const cat=Buffer.concat
function int(n){let a=Buffer.alloc(4);a.writeInt32BE(n);return a}
function str(s){let b=Buffer.from(s),a=Buffer.alloc(2);a.writeUInt16BE(b.length);return cat([a,b])}
function layout(n){const bits=Math.max(4,Math.ceil(Math.log2(n)));return [bits,Math.floor(64/bits)]}
function update(b,edits){
 const c=parse(b),patches=[]
 for(let sy of new Set(edits.map(e=>e.y>>4))){
  let {palette:p,data}=c.sections.find(s=>s.Y===sy).block_states
  let names=p.map(e=>e.Name),added=[]
  const [bits,per]=layout(p.length)
  const values=Array.from({length:4096},(_,j)=>{
   let off=j%per*bits,idx=(j/per|0)*8+7-(off>>3)
   return ((data.bytes[idx]|data.bytes[idx-1]<<8)>>(off%8))&((1<<bits)-1)
  })
  for(let {x,y,z,from,to} of edits.filter(e=>e.y>>4===sy)){
   assert.equal(c.xPos,x>>4);assert.equal(c.zPos,z>>4)
   const j=(x&15)+16*(z&15)+256*(y&15)
   assert.equal(names[values[j]],'minecraft:'+from)
   const name='minecraft:'+to
   if(!names.includes(name)){
    names.push(name)
    added.push(cat([Buffer.from([8]),str('Name'),str(name),Buffer.from([0])]))
   }
   values[j]=names.indexOf(name)
  }
  const [width,count]=layout(names.length)
  assert(width<=8)
  let out=Buffer.alloc(Math.ceil(4096/count)*8)
  values.forEach((v,j)=>{
   let off=j%count*width,idx=(j/count|0)*8+7-(off>>3),w=v<<(off%8)
   out[idx]|=w
   if(w>255)out[idx-1]|=w>>8
  })
  patches.push([p.start,p.end,cat([int(names.length),b.subarray(p.start+4,p.end),...added])],
               [data.start,data.end,cat([int(out.length/8),out])])
 }
 for(const [start,end,buf] of patches.sort((a,b)=>b[0]-a[0]))b=cat([b.subarray(0,start),buf,b.subarray(end)])
 parse(b)
 return deflateSync(b,{level:9})
}
let total=0
const files=new Map()
for(const [key,edits] of plans){
 const [x,z]=key.split(',').map(Number)
 const file=path.join(world,'region','r.'+(x>>5)+'.'+(z>>5)+'.mca')
 if(!files.has(file))files.set(file,fs.readFileSync(file))
 let buf=files.get(file),index=4*((x&31)+32*(z&31)),p=buf.readUIntBE(index,3)*4096
 assert.equal(buf[p+4],2)
 let out=update(inflateSync(buf.subarray(p+5,p+4+buf.readUInt32BE(p))),edits)
 const limit=p+4096*buf[index+3];assert(p+5+out.length<=limit)
 buf.writeUInt32BE(out.length+1,p);out.copy(buf,p+5);buf.fill(0,p+5+out.length,limit)
 total+=edits.length
}
assert.equal(total,22)
const level=path.join(world,'level.dat'),nbt=gunzipSync(fs.readFileSync(level))
const title='Чужой на ферме • 0.8.2 • Медовый склон',label=str(title),start=nbt.indexOf(label)
assert(start>0)
const renamed=cat([nbt.subarray(0,start),str(title+' · Правка 1'),nbt.subarray(start+label.length)])
parse(renamed)
for(const [file,buf] of files)fs.writeFileSync(file,buf)
fs.writeFileSync(level,gzipSync(renamed))
console.log('Patched',total,'block positions in',plans.size,'chunks')
