import fs from 'node:fs'
import {deflateSync,crc32} from 'node:zlib'
import {jobs,at,hides} from './village.mjs'
import {dist} from './verify.mjs'
import assert from 'node:assert/strict'
const w=220,h=164
const raw=Buffer.alloc(h*(1+w*3))
for(let x=-110;x<110;x++)for(let z=-82;z<82;z++){
 let y=103,b
 do {b=at(x,y--,z)}while(y>61&&['air','barrier','snow','short_grass'].includes(b))
 y++
 let c=0xc3d7e0
 if(/leaves|spruce_log/.test(b))c=0x265255
 else if(b.includes('ice'))c=0x6dadce
 else if(y>67&&b==='snow_block')c=0x56778a
 else if(/wool|terracotta|bricks|prismarine|glass|tiles/.test(b))c=0x91665b
 else if(b==='grass_block')c=0x93b197
 else if(b!=='snow_block')c=y>63?0x896952:0xd1ae83
 let off=(z+82)*(1+w*3)+1+(x+110)*3
 let shade=(.955+.04*Math.sin(x*7+z*13))*(at(x-1,y+1,z)==='air'?1:.84)
 for(let j=0;j<3;j++)raw[off+j]=((c>>(16-j*8))&255)*shade
}
const u=n=>{let b=Buffer.alloc(4);b.writeUInt32BE(n);return b}
function chunk(name,body){const b=Buffer.concat([Buffer.from(name),body]);return Buffer.concat([u(body.length),b,u(crc32(b))])}
const map=Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([u(w),u(h),Buffer.from([8,2,0,0,0])])),chunk('IDAT',deflateSync(raw)),chunk('IEND',Buffer.alloc(0))])
const details=['Золотые тюки у погрузочных саней','Два молочных бидона','Ножницы и белая шерсть','Корыто с морковью','Гнездо с яйцами','Шестерни у привода мельницы','Связки колосьев под стеклом','Ящики овощей у грядок','Топор на пне у крыльца','Перевязанные ящики возле северных полей','Инструменты рядом с горном']
const directions=[[1,0],[0,1],[-1,0],[0,-1]]
const points=jobs.map(([x,z,name,room],i)=>{
 let a=x,b=z+2,path=[]
 while(true){
  path.push([a+110.5,b+82.5].join(','))
  const d=dist.get(a+','+b)
  if(!d)break
  let [dx,dz]=directions.find(([k,l])=>dist.get((a+k)+','+(b+l))===d-1)
  a+=dx;b+=dz
 }
 assert(a===0&&b===16)
 return {x,z,name,room,text:details[i],path:path.join(' '),distance:path.length-1}
})
const page=fs.readFileSync('guide.html','utf8').replace('IMAGE64',map.toString('base64')).replace('JOBDATA',JSON.stringify(points)).replace('HIDEDATA',JSON.stringify(hides))
fs.mkdirSync('docs',{recursive:true})
fs.writeFileSync('docs/Карта.html',page)
new Function(page.match(/<script>([\s\S]+)<\/script>/)[1])
console.log('PASS: 11 offline routes')

