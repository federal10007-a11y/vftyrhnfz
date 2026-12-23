import fs from 'node:fs';
import {deflateSync,gzipSync} from 'node:zlib';
const byte=n=>Buffer.from([n&255]);
const u16=n=>Buffer.from([n>>8,n&255]);
const i32=n=>{const x=Buffer.alloc(4);x.writeInt32BE(n);return x};
const cat=Buffer.concat;
const str=s=>cat([u16(Buffer.byteLength(s)),Buffer.from(s)]);
const tag=(t,k,b)=>cat([byte(t),str(k),b]);
const num=(k,n)=>tag(3,k,i32(n));
const compound=(k,...b)=>tag(10,k,cat([...b,byte(0)]));
const list=(k,type,items)=>tag(9,k,cat([byte(type),i32(items.length),...items]));
const blocks=new Map();
function state(name){
 if(!blocks.has(name)){
  const [id,suffix]=name.split('[');
  const fields=[tag(8,'Name',str('minecraft:'+id))];
  if(suffix) fields.push(compound('Properties',...suffix.slice(0,-1).split(',').map(p=>{const [key,v]=p.split('=');return tag(8,key,str(v))})));
  blocks.set(name,cat([...fields,byte(0)]));
 }
 return blocks.get(name);
}
function packed(vals,paletteSize){
 const bits=Math.max(4,Math.ceil(Math.log2(paletteSize))), per=Math.floor(64/bits);
 const n=Math.ceil(vals.length/per), bytes=Buffer.alloc(n*8);
 for(let i=0;i<vals.length;i++){
  const bit=i%per*bits, off=(i/per|0)*8+7-(bit>>3), v=vals[i]<<(bit&7);
  bytes[off]|=v; if(v>255)bytes[off-1]|=v>>8;if(v>65535)bytes[off-2]|=v>>16;
 }
 return tag(12,'data',cat([i32(n),bytes]));
}
const biome=compound('biomes',list('palette',8,[str('minecraft:snowy_plains')]));
function section(y,pal,values){
 const entries=[list('palette',10,pal.map(state))];
 if(pal.length>1)entries.push(packed(values,pal.length));
 return cat([tag(1,'Y',byte(y)),compound('block_states',...entries),biome,byte(0)]);
}
const stone=Array.from({length:7},(_,i)=>section(i-4,['stone']));
export const signs=[]
function board([x,y,z,lines]){
 const text=compound('front_text',list('messages',8,lines.map(t=>str(JSON.stringify({text:t})))),
    tag(8,'color',str('white')),tag(1,'has_glowing_text',byte(1)))
 return cat([tag(8,'id',str('minecraft:sign')),num('x',x),num('y',y),num('z',z),text,tag(1,'is_waxed',byte(1)),byte(0)])
}
function chunk(cx,cz,grid,names){
 const sections=stone.slice(), ids=new Uint16Array(4096);
 for(let sy=3;sy<=10;sy++){
  const local=new Map(),pal=[];
  let i=0;
  for(let y=sy*16;y<sy*16+16;y++)for(let z=cz*16;z<cz*16+16;z++)for(let x=cx*16;x<cx*16+16;x++){
   const id=grid(x,y,z);
   if(!local.has(id)){local.set(id,pal.length);pal.push(names[id])}
   ids[i++]=local.get(id);
  }
  if(pal.length===1 && pal[0]==='air')continue;
  sections.push(section(sy,pal,ids));
 }
 const nbt=compound('',num('DataVersion',3955),num('xPos',cx),num('zPos',cz),num('yPos',-4),
    tag(8,'Status',str('minecraft:full')),list('sections',10,sections),list('block_entities',10,signs.filter(([x,y,z])=>(x>>4)===cx&&(z>>4)===cz).map(board)),
    list('block_ticks',10,[]),list('fluid_ticks',10,[]),compound('structures',compound('starts'),compound('References')));
 const data=deflateSync(nbt,{level:4});
 const file=Buffer.alloc(Math.ceil((data.length+5)/4096)*4096);
 file.writeUInt32BE(data.length+1);file[4]=2;data.copy(file,5);return file;
}
export function save(dir,get,names){
 fs.mkdirSync(dir,{recursive:true});
 for(const rx of [-1,0])for(const rz of [-1,0]){
  const hdr=Buffer.alloc(8192),out=[hdr];
  let cursor=2;
  for(let x=rx*12;x<rx*12+12;x++)for(let z=rz*10;z<rz*10+10;z++){
   const c=chunk(x,z,get,names),size=c.length/4096;
   hdr.writeUInt32BE(cursor*256+size,((x&31)+(z&31)*32)*4);cursor+=size;out.push(c);
  }
  fs.writeFileSync(dir+'/r.'+rx+'.'+rz+'.mca',cat(out));
 }
}

// World settings use the Minecraft NBT type numbers. No saved players or old world files.
export function generateLevel(file){
 const settings=JSON.parse(fs.readFileSync('world-settings.json','utf8'));
 function payload(t,v){
  switch(t){
   case 1:return byte(v);
   case 2:return u16(v);
   case 3:return i32(v);
   case 4:{const b=Buffer.alloc(8);b.writeBigInt64BE(BigInt(v));return b}
   case 5:{const b=Buffer.alloc(4);b.writeFloatBE(v);return b}
   case 6:{const b=Buffer.alloc(8);b.writeDoubleBE(v);return b}
   case 8:return str(v);
   case 9:return cat([byte(v[0]),i32(v.length-1),...v.slice(1).map(item=>payload(v[0],item))]);
   case 10:return cat([...Object.entries(v).map(([name,[type,value]])=>tag(type,name,payload(type,value))),byte(0)]);
   case 11:return cat([i32(v.length),...v.map(i32)]);
   default:throw Error('Unexpected NBT type '+t);
  }
 }
 if(settings.ScheduledEvents[1].length!==1||settings.Player)throw Error('World must be empty');
 fs.writeFileSync(file,gzipSync(compound('',tag(10,'Data',payload(10,settings)))));
}



