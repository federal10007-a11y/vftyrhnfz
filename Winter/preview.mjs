import {names,get,at} from './village.mjs'
import fs from 'node:fs'
import {deflateSync,crc32} from 'node:zlib'
const {min,max,floor,round,abs}=Math
const W=1440,H=920,buf=Buffer.alloc(H*(1+W*3)),Z=new Float32Array(W*H).fill(-1000)
const colors={snow_block:0xe3f1ff,snow:0xf6faff,spruce_log:0x543326,spruce_planks:0x966441,dark_oak_planks:0x563325,stone_bricks:0x707689,spruce_leaves:0x21504c,shroomlight:0xffb735,glass:0xffcc77,red_wool:0xc53736,red_terracotta:0x98412d,green_wool:0x2b714b,white_wool:0xfff8db,oak_planks:0xc59b61,gold_block:0xffc335,gravel:0x887f89,polished_andesite:0x9299a2,packed_mud:0xab8665,coarse_dirt:0x916c53,cobblestone:0x797582,andesite:0x93909a,stone:0x666b79,bricks:0xb7684c,dark_prismarine:0x22545b,stripped_birch_wood:0xffdc9d,white_terracotta:0xe7cbb5,black_wool:0x222235,sea_lantern:0xf1ffdd,blue_ice:0x498bd8,packed_ice:0x8ebff4,carved_pumpkin:0xe18137,lantern:0xffc742}
const models={}
for(let m of JSON.parse(fs.readFileSync('build/models.json')))models[m.block]=JSON.parse(fs.readFileSync('build/pack/assets/minecraft/models/block/'+m.block+'.json'))
function face(o,U,V,c,b){
 let [x,y,z]=o,[a,d,g]=U,[f,e,h]=V,D=a*e-d*f
 if(!D)return
 const r=(c>>16)*b,G=((c>>8)&255)*b,B=(c&255)*b
 for(let j=max(0,floor(y+min(0,d)+min(0,e)));j<min(H,y+max(0,d)+max(0,e));j++){
 for(let i=max(0,floor(x+min(0,a)+min(0,f)));i<min(W,x+max(0,a)+max(0,f));i++){
  let u=((i-x)*e-(j-y)*f)/D,v=((j-y)*a-(i-x)*d)/D
  if(u<0||v<0||u>1||v>1)continue
  let depth=z+u*g+v*h
  if(Z[j*W+i]>depth+.0001)continue
  Z[j*W+i]=depth
  let p=(1+W*3)*j+i*3+1,k=(u<.045||v<.04)?.94:1
  buf[p]=min(255,r*k);buf[p+1]=min(255,G*k);buf[p+2]=min(255,B*k)
 }}
}
function render(file,scale,cx,cy,cz,s,tilt,R,cut){
 let t=Math.sqrt(1-s*s),v=Math.sqrt(1-tilt*tilt)
 Z.fill(-1000);buf.fill(0)
 for(let j=0;j<H;j++)for(let i=0;i<W;i++){let p=(1+W*3)*j+i*3+1;buf[p]=41+j*.1;buf[p+1]=64+j*.12;buf[p+2]=103+j*.12}
 function cube(x,y,z,w,h,d,b,k=1){
  let c=colors[b]||(b.includes('wheat')||b.includes('hay')?0xf0be54:b==='grass_block'?0x659e57:b==='glass'?0xc5ecff:b.includes('log')||b.includes('wood')?0x90653a:0x805444)
  let l=(x-cx)*s+(z-cz)*t
  let o=[W/2+((x-cx)*t-(z-cz)*s)*scale,H/2+(l*tilt-(y-cy)*v)*scale,l*v+(y-cy)*tilt]
  let X=[t*w*scale,s*w*scale*tilt,s*w*v],Y=[0,-h*scale*v,h*tilt],D=[-s*d*scale,t*d*scale*tilt,t*d*v]
  let offset=T=>[o[0]+T[0],o[1]+T[1],o[2]+T[2]]
  let lit=['shroomlight','lantern','glass','gold_block'].includes(b)
  face(offset(X),D,Y,c,k*(lit?1:.66));face(offset(D),X,Y,c,k*(lit?1:.88));face(offset(Y),X,D,c,k*1.03)
 }
 for(let z=cz-R;z<=cz+R;z++)for(let x=cx-R;x<=cx+R;x++)for(let y=63;y<=110;y++){
  if(Math.abs(z)>120||cut(x,y,z))continue
  const b=at(x,y,z).split('[')[0]
  if(b==='air'||b==='barrier')continue; if(b.includes('wall_sign')){cube(x,y+.25,z,.9,.5,.15,'dark_oak_planks');continue}
  if(get(x,y+1,z)&&get(x+1,y,z)&&get(x,y,z+1)&&!cut(x,y+1,z)&&!cut(x+1,y,z)&&!cut(x,y,z+1)&&!models[b]&&at(x,y+1,z)!=='barrier')continue
  if(models[b]){
   let m=models[b]
   for(let e of m.elements){
    let [a,l,f]=e.from,[u,r,i]=e.to
    cube(x+a/16,y+l/16,z+f/16,(u-a)/16,(r-l)/16,(i-f)/16,m.textures[e.faces.up.texture.slice(1)].slice(16))
   }
  }else if(b==='lantern'){let off=at(x,y,z).includes('hanging')?.42:0;cube(x+.28,y+off,z+.28,.44,.45,.44,b);cube(x+.35,y+off+.45,z+.35,.3,.13,.3,'black_wool')}
  else if(b.endsWith('_fence'))cube(x+.33,y,z+.33,.34,1,.34,'spruce_log')
  else cube(x,y,z,1,b==='snow'?.13:b.endsWith('_carpet')?.065:b.endsWith('_slab')?.5:1,1,b.replace('_carpet','_wool'),.94+.05*Math.sin(17*x+y+31*z))
 }
 const u=n=>{let b=Buffer.alloc(4);b.writeUInt32BE(n);return b}
 function chunk(name,body){let b=Buffer.concat([Buffer.from(name),body]);return Buffer.concat([u(body.length),b,u(crc32(b))])}
 fs.writeFileSync(file,Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([u(W),u(H),Buffer.from([8,2,0,0,0])])),chunk('IDAT',deflateSync(buf)),chunk('IEND',Buffer.alloc(0))]))
}
render('village.png',5.85,0,64,0,.14,.75,138,(x,y,z)=>z>73&&y>71)
render('interior.png',89,-5,66,-25,.22,.49,12,(x,y,z)=>y>=68||z>=-16||x>3)



