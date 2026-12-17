import fs from 'node:fs';
import {save} from './region.mjs';
import {deflateSync,crc32} from 'node:zlib';
const {sin,cos,hypot,abs,min,max,round,floor}=Math;
const names=['air'], ids=new Map([['air',0]]), cells=new Uint16Array(384*320*128);
const index=(x,y,z)=>((y-48)*320+z+160)*384+x+192;
function get(x,y,z){return x>=-192&&x<192&&z>=-160&&z<160&&y>=48&&y<176?cells[index(x,y,z)]:0}
function block(x,y,z){return names[get(x,y,z)]}
function id(b){if(!ids.has(b)){ids.set(b,names.length);names.push(b)}return ids.get(b)}
function put(x,y,z,b){if(x>=-192&&x<192&&z>=-160&&z<160&&y>=48&&y<176)cells[index(x,y,z)]=id(b)}
function box(x,y,z,X,Y,Z,b){
 const v=id(b);
 for(let h=max(48,y);h<=min(Y,175);h++)for(let j=max(-160,z);j<=min(159,Z);j++)
    cells.fill(v,index(max(-192,x),h,j),index(min(191,X)+1,h,j));
}
let seed=733001;
const rnd=()=>((seed=Math.imul(seed,1664525)+1013904223>>>0)/4294967296);
const pick=a=>a[floor(rnd()*a.length)];
const log='spruce_log',pl='spruce_planks',trim='stripped_dark_oak_log',lamp='lantern',grass='grass_block',stone='stone_bricks',hay='hay_block',fence='spruce_fence',dark='dark_oak_planks';
const river=z=>60+round(3*sin(z/12)+2*cos(z/6));
function tree(x,y,z,conifer){
 const trunk=conifer?'spruce':'oak',h=conifer?8+floor(rnd()*7):5+floor(rnd()*3);
 for(let dy=conifer?2:h-3;dy<=h+1;dy++){
   let r=conifer?max(0,floor((h+1-dy)*.21)+(dy%2)):dy>=h?1:2;
   for(let dx=-r;dx<=r;dx++)for(let dz=-r;dz<=r;dz++)
    if(hypot(dx,dz)<=r+.35 && !get(x+dx,y+dy,z+dz))put(x+dx,y+dy,z+dz,trunk+'_leaves[persistent=true]');
 }
 box(x,y,z,x,y+h-1,z,trunk+'_log');
}
const forest=[];
for(let z=-160;z<160;z++)for(let x=-192;x<192;x++){
 const d=max(abs(x)-104,abs(z)-76), a=Math.atan2(z,x);
 const band=48+9*sin(7*a)+5*cos(12*a);
 const ridge=max(0,1-abs(d-band)/34);
 const noise=sin(x*.14+z*.08)*3+sin(z*.33-x*.19)*1.5+cos(x*.5+z*.2);
 const h=63+max(0,round(ridge*(50+14*sin(a*13)+12*cos(a*5)+noise*1.6)+max(0,min(1,d/17))*(4+noise*.65)));
 box(x,48,z,x,h-3,z,'stone');
 box(x,h-2,z,x,h-1,z,h>84?'andesite':'dirt');
 put(x,h,z,h>106+noise?'snow_block':h>85?pick(['stone','andesite','stone','tuff']):grass);
 if(d>=-5&&d<30&&h<82&&rnd()<.072 && !(abs(x)<17&&z>72&&z<110))forest.push([x,h+1,z,rnd()<.78]);
 if(d<0 && abs(x-river(z))<=4){
   const bank=abs(x-river(z));
   if(bank<4){put(x,62,z,pick(['gravel','clay','sand']));put(x,63,z,'water')}
   else put(x,63,z,pick(['sand','gravel',grass]));
 }
}
for(const t of forest)tree(...t);
for(const s of [-1,1]){
 box(-104,48,s*76,104,175,s*76,'barrier');
 box(104*s,48,-76,104*s,175,76,'barrier');
}
function road(x,z,X,Z,r=2,material=null){
 const n=max(abs(x-X),abs(z-Z));
 for(let i=0;i<=n;i++){
  const u=round(x+(X-x)*i/n),v=round(z+(Z-z)*i/n);
  for(let dx=-r;dx<=r;dx++)for(let dz=-r;dz<=r;dz++){
   if(hypot(dx,dz)>r+.35)continue;
   put(u+dx,63,v+dz,material||pick(['packed_mud','packed_mud','coarse_dirt','dirt','rooted_dirt','gravel']));
  }
 }
}
for(const [x,z,X,Z,r] of [
 [-93,8,94,8,3],[-89,-24,47,-24],[-86,58,87,58],[-90,-25,-90,57],[-46,-32,-46,58],
 [1,-61,1,60,3],[-80,-25,-80,-10],[-78,7,-78,58],[-19,7,-19,41],[-45,-59,28,-59],
 [28,-55,28,-26],[51,-51,51,58],[80,-32,80,56],[8,43,51,43],[-43,9,-15,37,1],
 [-6,-19,-6,9],[8,-21,8,9],[-46,-25,-14,7,1],[-45,49,-22,58,1],[9,9,24,17,1]
])road(x,z,X,Z,r);
for(const z of [-34,8,58]){
 road(46,z,83,z,2);
 const x=river(z);
 box(x-8,63,z-3,x+8,63,z+3,pl);
 for(const side of [-3,3]){
  box(x-8,64,z+side,x+8,64,z+side,fence);
  for(const a of [-8,-3,3,8]){box(x+a,62,z+side,x+a,65,z+side,log);put(x+a,66,z+side,lamp)}
 }
}
function pile(x,z){
 box(x,64,z,x+2,65,z+1,hay);put(x+1,66,z,hay);put(x-1,64,z+1,hay);put(x+3,64,z,'composter');
}
function street(x,z){
 if(block(x,63,z)==='water')put(x,63,z,'mossy_cobblestone');
 box(x,64,z,x,67,z,log);put(x,68,z,'dark_oak_slab');put(x+1,67,z,dark);put(x+1,66,z,'lantern[hanging=true]');
}
function gable(x,z,w,d,height,wall,roof,kind){
 const top=63+height;
 box(x-w,64,z-d,x+w,top,z+d,wall);
 box(x-w+1,64,z-d+1,x+w-1,top,z+d-1,'air');
 box(x-w,63,z-d,x+w,63,z+d,pl);
 for(const s of [-1,1]){
  const X=x+s*w,Z=z+s*d;
  for(let i=-d;i<=d;i++){
   if(i%4===0||abs(i)===d)box(X,64,z+i,X,top+1,z+i,trim);
   else if(abs(i)<d-1&&abs(i%4)===2)box(X,65,z+i,X,66,z+i,'light_blue_stained_glass');
  }
  for(const dx of [-w,-3,3,w])box(x+dx,64,Z,x+dx,top,Z,trim);
  for(const dx of [-w+2,w-2]){box(x+dx-1,65,Z,x+dx+1,66,Z,'light_blue_stained_glass');put(x+dx,67,Z,'stripped_oak_log')}
  box(x-1,64,Z,x+1,67,Z,'air');
  box(x-2,68,Z,x+2,68,Z,kind==='barn'?'white_concrete':log);
  for(const dx of [-2,2]){box(x+dx,64,Z,x+dx,67,Z,kind==='barn'?'white_concrete':trim);put(x+dx,67,Z+s,'lantern[hanging=true]');put(x+dx,68,Z+s,pl)}
  if(kind==='barn'){
   box(x-w+1,top,Z,x+w-1,top,Z,'white_concrete');
   box(x-1,top+1,Z,x+1,top+3,Z,'dark_oak_fence');
  }
 }
 for(let i=0;i<=w+1;i++){
   const Y=top+1+floor((w+1-i)*.69);
   for(const s of [-1,1]){
     for(const side of [-d,d])if(i<=w)for(let y=top+1;y<Y;y++)if(!get(x+s*i,y,z+side))put(x+s*i,y,z+side,wall);
     box(x+s*i,Y,z-d-1,x+s*i,Y,z+d+1,i===0?dark:roof);
     for(const a of [-d-1,d+1])put(x+s*i,Y,z+a,kind==='barn'?'quartz_block':dark);
   }
 }

 // Furnish by purpose, leaving both entrances and the middle aisle clear.
 function bench(dx,dz,length,material){
  box(x+dx,64,z+dz,x+dx+length-1,64,z+dz,material);
  put(x+dx,65,z+dz,lamp);
 }
 if(kind==='home'){
  bench(-w+2,-d+2,4,'stripped_oak_wood');
  box(x+w-1,64,z-1,x+w-1,65,z+3,'bookshelf');
  put(x+w-2,64,z+3,'flower_pot');
 }else if(kind==='barn'){
  box(x-w+1,64,z-4,x-w+2,66,z+3,hay);
  put(x-w+2,67,z,lamp);
 }else{
  bench(-w+1,-d+2,3,wall==='mud_bricks'?'mud_bricks':'spruce_planks');
  if(wall==='white_terracotta')box(x+w-2,64,z+1,x+w-1,64,z+2,'white_wool');
  if(wall==='yellow_terracotta')box(x+w-2,64,z+1,x+w-1,64,z+2,hay);
  if(wall==='mud_bricks')put(x+w-2,64,z+1,'composter');
  if(wall==='stripped_oak_log')put(x+w-2,64,z-2,'water_cauldron[level=3]');
 }
 box(x-w,top,z,x+w,top,z,'spruce_log[axis=x]');
 put(x,top-1,z,'lantern[hanging=true]');
 if(kind==='home'){
  // Two wide entrances, an open aisle and a three-wide flight with a proper landing.
  box(x-w+1,63,z+d+1,x+w-1,63,z+d+3,'spruce_planks');
  for(const dx of [-8,8])box(x+dx,64,z+d+3,x+dx,67,z+d+3,trim);
  box(x-8,68,z+d+1,x+8,68,z+d+3,'spruce_slab[type=top]');
  box(x-8,67,z+d+3,x+8,67,z+d+3,'spruce_log[axis=x]');
  put(x-5,66,z+d+3,'lantern[hanging=true]');put(x+5,66,z+d+3,'lantern[hanging=true]');
  box(x-w+1,69,z-d+1,x+w-1,69,z+d-1,pl);
  const sx=x+3, first=z+3;
  box(sx,64,first-5,sx+2,72,first+1,'air');
  for(let n=0;n<6;n++){
   if(n>0)box(sx,64,first-n,sx+2,63+n,first-n,pl);
   box(sx,64+n,first-n,sx+2,64+n,first-n,'oak_stairs[facing=north]');
  }
  box(sx,69,first-7,sx+2,69,first-6,pl);
  box(sx-1,70,first-5,sx-1,70,first+1,'spruce_fence');
  box(sx+3,70,first-5,sx+3,70,first+1,'spruce_fence');
  box(sx,70,first+1,sx+2,70,first+1,'spruce_fence');
  box(x-2,70,z+d,x+2,72,z+d,'light_blue_stained_glass');
  box(x-w+2,64,z-3,x-w+2,75,z-2,'bricks');put(x-w+2,76,z-2,'brick_slab');
 }
 if(kind==='barn'){
   for(const dx of [-w+4,w-4]){box(x+dx,64,z,x+dx,69,z,log);box(x+dx-2,70,z-d+1,x+dx+2,70,z+d-1,pl);pile(x+dx-1,z+4)}
   box(x-2,top+9,z-2,x+2,top+11,z+2,'white_terracotta');
   box(x-3,top+12,z-3,x+3,top+12,z+3,roof);
   put(x,top+13,z,lamp);
 }
}
gable(-46,-43,12,9,8,'red_concrete','deepslate_tiles','barn');
gable(-79,-43,8,7,6,'stripped_spruce_log','weathered_cut_copper','shed');
gable(26,-49,11,8,9,'white_terracotta','bricks','home');
gable(83,42,7,6,6,'oak_planks','dark_prismarine','shed');
function pen(x,z,w,d,color,roof){
 gable(x,z,7,4,5,color,roof,'shed');
 for(const s of [-1,1]){
  box(x+s*w,64,z-5,x+s*w,64,z+d,fence);
  box(x-w,64,z+(s<0?-5:d),x+w,64,z+(s<0?-5:d),fence);
  box(x-1,64,z+(s<0?-5:d),x+1,64,z+(s<0?-5:d),'air');
  box(x+s*w,64,z+8,x+s*w,64,z+10,'air');
  for(const j of [6,d]){put(x+s*w,64,z+j,log);put(x+s*w,65,z+j,lamp)}
 }
 pile(x-w+3,z+6);
 box(x+w-4,64,z+6,x+w-3,64,z+8,'water_cauldron[level=3]');
}
pen(-78,-12,13,16,'stripped_oak_log','dark_prismarine');
pen(-48,24,12,18,'white_terracotta','red_terracotta');
pen(-78,31,12,19,'mud_bricks','spruce_planks');
pen(-19,44,11,12,'yellow_terracotta','bricks');

// Mill with a tapered stone base, balcony and four stepped canvas sails.
for(let y=64;y<=83;y++)for(let dx=-7;dx<=7;dx++)for(let dz=-7;dz<=7;dz++){
 let r=y<68?6:y<76?5:4;
 if(hypot(dx,dz)>r+.4||hypot(dx,dz)<r-.85)continue;
 put(81+dx,y,-17+dz,y%5===3?dark:y<=68?stone:'calcite');
}
box(80,64,-24,82,67,-10,'air');
for(let h=0;h<=6;h++)box(75+h,84+h,-23+h,87-h,84+h,-11-h,'dark_prismarine');
box(80,77,-14,82,79,-9,log);
for(let s=0;s<4;s++)for(let j=1;j<=10;j++)for(let i=0;i<=(j>2?2:0);i++){
 const angle=s*Math.PI/2,offset=floor(j*.4)+i;
 put(81+round(j*cos(angle)-offset*sin(angle)),78+round(j*sin(angle)+offset*cos(angle)),-9,i===0||j===10?dark:'white_wool');
}
// The windmill braces follow each blade, bridging the diagonal cloth back to the axle.
for(let s=0;s<4;s++){
 const a=s*Math.PI/2;
 let px=81,py=78;
 for(let j=1;j<=10;j++){
  const dx=floor(j*.4),x=81+round(j*cos(a)-dx*sin(a)),y=78+round(j*sin(a)+dx*cos(a));
  box(min(px,x),min(py,y),-10,max(px,x),max(py,y),-10,'stripped_spruce_wood');
  px=x;py=y;
 }
}
put(81,78,-8,'gold_block');
for(const s of [-1,1]){box(81+s*5,70,-17,81+s*5,72,-17,'cyan_stained_glass');put(81+s*2,64,-16,lamp)}
function crops(x,z,X,Z,crop){
 for(let i=x;i<=X;i++)for(let j=z;j<=Z;j++){
  const ditch=(i-x)%9===4;
  put(i,63,j,ditch?'water':'farmland[moisture=7]');
  if(ditch){if(j===z||j===Z)put(i,64,j,'lily_pad');continue}
  put(i,64,j,crop+'[age='+pick([5,6,7,7,7])+']');
 }
 for(const i of [x,X])for(const j of [z,Z]){put(i,63,j,'cobblestone');put(i,64,j,log);put(i,65,j,lamp)}
}
crops(15,-19,44,-4,'wheat');crops(14,22,29,38,'carrots');crops(34,22,47,38,'potatoes');
crops(14,47,44,54,'wheat');
for(const [x,z,Z] of [[43,-20,-10],[20,36,39]]){
 box(x,63,z,x,63,Z,'coarse_dirt');
 box(x,64,z,x,64,Z,'air');
}
for(const [x,z,pine] of [[-29,-53,1],[-23,-49,0],[-17,-55,1],[-9,-51,0],[-27,-43,0],
 [-20,-40,1],[-12,-44,0],[-9,-37,1],[-30,-35,0],[-23,-32,1],[-15,-34,0],[-9,-29,0]]){
 tree(x,64,z,!!pine);
 for(const [dx,dz] of [[-2,0],[1,2],[2,-1]])if(!get(x+dx,64,z+dz))put(x+dx,64,z+dz,pick(['fern','brown_mushroom','short_grass']));
}
box(-24,64,-45,-21,64,-45,'spruce_log[axis=x]');
put(-21,65,-45,'brown_mushroom');
for(const [x,z] of [[-60,-18],[-28,-13],[-12,-7],[17,11],[-64,25],[-34,40],[70,21],[84,29],[38,-32],[-8,51],[-16,22],[6,33],[-91,16]])pile(x,z);
for(const [x,z] of [[-12,16],[11,-30],[20,-31],[44,-42],[-24,14],[-29,30],[-60,-58],[71,-54],[87,-51],[89,17],[72,40],[40,14],[7,52],[8,60],[-57,53],[48,63],[-8,-58],[18,62]])tree(x,64,z,false);
for(const x of [-92,-64,-36,-14,10,37,48,74,92])for(const z of [4,12])street(x,z);
for(const z of [-55,-33,-18,20,37,56])for(const x of [-50,4,47])street(x,z);
// Striped market, looking south across the plaza.
box(-5,63,-7,5,63,0,'spruce_planks');
for(const x of [-5,5])for(const z of [-7,0]){
 box(x,64,z,x,68,z,trim);put(x,64,z,stone);
}
box(-5,64,-7,5,68,-7,'stripped_spruce_log');
box(-3,65,-7,3,67,-7,'cyan_stained_glass');
for(const x of [-4,4]){
 box(x,64,-6,x,65,-4,'barrel');
 box(x,66,-6,x,66,-4,'oak_slab');
 for(const z of [-5,-3,-1,1]){put(x,68,z,log);put(x,67,z,'lantern[hanging=true]')}
}
box(-4,64,-1,4,64,-1,'stripped_oak_log');
box(-5,68,-1,5,68,-1,dark);
// A continuous timber frame supports all awning rows and hanging lanterns.
for(const dx of [-5,5])box(dx,68,-7,dx,68,1,'spruce_log[axis=z]');
for(const z of [-7,-5,-3,-1,0,1])box(-5,68,z,5,68,z,'spruce_log[axis=x]');
for(let x=-6;x<=6;x++){
 const cloth=floor((x+6)/2)%2===0?'orange_wool':'white_wool';
 for(let z=-8;z<=1;z++)put(x,z>=-6&&z<=-1?70:69,z,cloth);
 put(x,70,-7,cloth);put(x,70,0,cloth);
 put(x,68,1,cloth);
}
for(const s of [-1,1]){
 put(4*s,65,-1,'carved_pumpkin[facing=south]');
 put(3*s,65,-1,'melon');put(2*s,65,-1,lamp);
 box(6*s,64,-3,6*s,64,0,'barrel');
 put(6*s,65,-1,'pumpkin');put(6*s,65,-2,hay);
}
for(let x=-5;x<=5;x++)for(let z=0;z<=3;z++)if(abs(x)<5||z>0){
 put(x,63,z,(x+z)%2===0?'bricks':'mud_bricks');
 if(!get(x,65,z))put(x,64,z,'air');
}
// Open hay sheds with two offset exits, wide enough for a night monster.
for(const [x,z] of [[-65,-47],[-23,26],[80,-48],[8,34]]){
 box(x-4,64,z-3,x+4,70,z+3,'air');
 box(x-4,63,z-3,x+4,63,z+3,pl);
 for(const i of [-4,4])for(const j of [-3,3])box(x+i,64,z+j,x+i,67,z+j,trim);
 box(x-5,68,z-4,x+5,68,z+4,'dark_oak_slab');
 box(x-4,64,z-3,x,66,z-3,hay);
 box(x,64,z+3,x+4,66,z+3,hay);
 box(x-4,64,z-2,x-4,66,z+2,log);
 box(x+4,64,z-2,x+4,66,z+2,log);
 box(x-1,64,z,x+1,65,z,hay);
 put(x,66,z,lamp);
}
for(const [x,z] of [[-4,-23],[30,11],[35,43],[-31,54],[74,-32]]){
 put(x,64,z,'mossy_cobblestone');put(x,65,z,lamp);
 put(x+1,64,z,'fern');
}
// The farmhouse is a two-storey shortcut with a reading loft.
for(const x of [18,35]){
 box(x,70,-54,x,71,-50,'bookshelf');
 box(x,70,-46,x+1,70,-45,'red_wool');
 put(x,71,-46,'white_carpet');
 put(x,70,-48,lamp);
}
box(23,70,-54,27,70,-52,'green_carpet');
box(18,64,-49,20,64,-49,'dark_oak_planks');
put(18,65,-49,'flower_pot');
road(26,-59,26,-58,1,'packed_mud');
road(26,-37,26,-24,2,'packed_mud');
road(13,-38,39,-38,1,'coarse_dirt');
for(let i=0;i<3700;i++){
 let x=floor(rnd()*192)-96,z=floor(rnd()*136)-68;
 if(block(x,63,z)===grass&&!get(x,64,z)&&!get(x,65,z))put(x,64,z,pick(['short_grass','short_grass','short_grass','poppy','dandelion','azure_bluet','cornflower']));
}

// Lookout above the southern ridge, isolated from the round.
box(-15,64,84,15,175,105,'air');
box(-12,63,85,12,66,103,stone);box(-12,67,85,12,67,103,'oak_planks');
for(const i of [-12,12])box(i,68,85,i,68,103,fence);
for(const j of [85,103])box(-12,68,j,12,68,j,fence);
for(const i of [-13,13])box(i,63,84,i,91,104,'barrier');
for(const j of [84,104])box(-13,63,j,13,91,j,'barrier');
for(const x of [-12,12])for(const z of [85,91,97,103]){box(x,67,z,x,70,z,log);put(x,71,z,lamp)}
for(const [x,z,c] of [[-5,91,'lime'],[0,91,'purple'],[5,91,'light_blue'],[-6,97,'orange']]){
 box(x-1,67,z-1,x+1,67,z+1,c+'_concrete');put(x,66,z,'sea_lantern');
}
for(let x=-11;x<=11;x+=2)put(x,67,87,'sea_lantern');
// Individual stations. Paths lead directly to the painted work mats.
const tasks=Array.from(fs.readFileSync('mod/FarmRound.java','utf8').matchAll(/new Job\("[^"]+",(-?\d+),(-?\d+),/g),m=>[+m[1],+m[2]]);
if(tasks.length!==11)throw Error('Task coordinates missing');
for(const [index,[x,z]] of tasks.entries()){
 box(x-1,63,z-1,x+1,63,z+1,index===6||index===7?'coarse_dirt':pl);put(x,63,z,'honeycomb_block');
 box(x-1,64,z-1,x+1,65,z+1,'air');
 const props=['hay_block','cauldron','white_wool','composter','hay_block','smithing_table','hay_block','composter','spruce_log','barrel','smithing_table'];
 const side=['spruce_slab','white_concrete','light_gray_wool','carved_pumpkin','oak_slab','stone_bricks','yellow_wool','pumpkin','stripped_spruce_log','spruce_slab','crafting_table'];
 put(x,64,z-1,props[index]);put(x-1,64,z-1,side[index]);put(x+1,64,z-1,side[index]);
 put(x-1,65,z-1,lamp);
}
for(let x=-110;x<=110;x++)for(let z=-80;z<=106;z++)for(let y=64;y<=68;y++){
 if(block(x,y,z)!==fence)continue;
 const fields=[];
 for(const [k,a,b] of [['west',-1,0],['east',1,0],['north',0,-1],['south',0,1]]){
   const other=block(x+a,y,z+b);
   if(other.startsWith(fence)||other.endsWith('_log'))fields.push(k+'=true');
 }
 if(fields.length)put(x,y,z,fence+'['+fields.join(',')+']');
}
function open(x,z){
 return ['air','short_grass','poppy','dandelion','cornflower','azure_bluet'].includes(block(x,64,z))&&!get(x,65,z)&&!get(x,66,z)&&block(x,63,z)!=='water';
}
// Same entrances as the server. Odd numbers mark hay, even numbers mark wardrobes.
const hides=JSON.parse(fs.readFileSync('mod/Hunt.java','utf8').match(/DOORS=(.*);/)[1].replaceAll('{','[').replaceAll('}',']'));
hides.forEach(([x,z],i)=>{
 for(let dx=-1;dx<=1;dx++)for(let dz=-1;dz<=1;dz++)
  if(!open(x+dx,z+dz))throw Error('Blocked shelter '+i+' at '+[x+dx,z+dz,block(x+dx,63,z+dz),block(x+dx,64,z+dz),block(x+dx,65,z+dz),block(x+dx,66,z+dz)]);
 const bale=i%2===0;
 box(x-1,64,z-1,x+1,65,z,bale?hay:trim);
 box(x,64,z,x,65,z,'air');
 if(bale){put(x,63,z,'coarse_dirt');put(x,63,z+1,'coarse_dirt');}
 if(bale){
  box(x-1,66,z-1,x+1,66,z,hay);
  put(x-1,67,z-1,hay);
  put(x,67,z,'soul_lantern');
  put(x+1,64,z-1,'spruce_trapdoor[facing=east,open=true]');
 }else{
  const wood=i===1||i===9?'oak':'spruce';
  box(x-1,63,z-1,x+1,63,z+1,wood+'_planks');
  box(x-1,64,z-1,x+1,65,z-1,'stripped_'+wood+'_wood');
  for(const side of [-1,1]){
   box(x+side,64,z,x+side,65,z,wood+'_planks');
   for(const h of [64,65])put(x+side,h,z+1,wood+'_trapdoor[facing='+(side<0?'east':'west')+',half=bottom,open=true]');
  }
  box(x-1,66,z-1,x+1,66,z,wood+'_slab[type=top]');
  put(x,67,z,'soul_lantern');
 }
});
const caches=JSON.parse(fs.readFileSync('mod/FarmRound.java','utf8').match(/CACHES=(.*);/)[1].replaceAll('{','[').replaceAll('}',']'));
for(const [x,z] of caches){
 if(!open(x,z)||!open(x,z+1))throw Error('Blocked cache '+[x,z]);
 put(x,64,z,'barrel');put(x,65,z,lamp);
}
const reach=new Set(), queue=[[0,16]];
for(let i=0;i<queue.length;i++){
 const [x,z]=queue[i];
 if(abs(x)>=104||abs(z)>=76||!open(x,z)||reach.has(x+','+z))continue;
 reach.add(x+','+z);
 queue.push([x+1,z],[x-1,z],[x,z+1],[x,z-1]);
}
for(const [x,z] of hides)if(get(x,64,z)||get(x,65,z))throw Error("Blocked seat");
const must=[...hides.map(([x,z])=>[x,z+1]),[-12,0],[12,0],[0,-12],[0,12],...tasks,...caches.map(([x,z])=>[x,z+1]),[0,1],[0,-10],[-24,0],[24,0],[0,-16],[-46,-43],[26,-49],[81,-17],[83,42],[-79,-43],[-65,-46],[-23,27],[80,-47],[8,35]];
for(const at of must)if(!reach.has(at.join(',')))throw Error('Blocked path '+at);
// Reject detached building props and gaps in both continuous boundaries.
const supports=b=>!['air','short_grass','poppy','dandelion','cornflower','azure_bluet','fern','brown_mushroom'].includes(b);
const faces=[[0,1,0],[0,-1,0],[1,0,0],[-1,0,0],[0,0,1],[0,0,-1]];
for(let x=-96;x<=96;x++)for(let z=-62;z<=62;z++)for(let y=65;y<=90;y++){
 const name=block(x,y,z);
 if(/lantern|log|wool|brick|plank|barrel|glass|slab|terracotta|copper/.test(name)
    &&!faces.some(([dx,dy,dz])=>supports(block(x+dx,y+dy,z+dz))))throw Error('Detached prop '+[x,y,z,name]);
}
function enclosure(x,z,X,Z,bottom,top){
 for(let y=bottom;y<=top;y++){
   for(let u=x;u<=X;u++)if(block(u,y,z)!=='barrier'||block(u,y,Z)!=='barrier')throw Error('Boundary gap '+[u,y]);
   for(let v=z;v<=Z;v++)if(block(x,y,v)!=='barrier'||block(X,y,v)!=='barrier')throw Error('Boundary gap '+[y,v]);
 }
}
enclosure(-104,-76,104,76,48,175);
enclosure(-13,84,13,104,63,91);
const stairs=Array.from({length:6},(_,n)=>[29,64+n,-46-n]);
for(const [x,y,z] of stairs)for(let dx=0;dx<3;dx++)
 if(!block(x+dx,y,z).startsWith('oak_stairs[facing=north')||get(x+dx,y+1,z)||get(x+dx,y+2,z))
  throw Error('Blocked house stair '+[x+dx,y,z]);
for(let x=29;x<=31;x++)if(block(x,69,-52)!==pl||get(x,70,-52)||get(x,71,-52))throw Error('Blocked upstairs landing');
// A group of blocks can float even when none of its members is isolated.
const grounded=new Set(), blocksToCheck=[];
function supportAt(x,y,z){
 if(abs(x)>102||abs(z)>74||y<60||y>105)return;
 const b=block(x,y,z),n=index(x,y,z);
 if(grounded.has(n)||!supports(b)||/leaves|wheat|carrots|potatoes|water|lily|snow/.test(b))return;
 grounded.add(n);blocksToCheck.push([x,y,z]);
}
for(let x=-102;x<=102;x++)for(let z=-74;z<=74;z++)supportAt(x,60,z);
for(let i=0;i<blocksToCheck.length;i++){
 const [x,y,z]=blocksToCheck[i];
 for(const [dx,dy,dz] of faces)supportAt(x+dx,y+dy,z+dz);
}
for(let x=-96;x<=96;x++)for(let z=-62;z<=62;z++)for(let y=64;y<=96;y++){
 const b=block(x,y,z);
 if(/lantern|log|wool|brick|plank|barrel|glass|slab|terracotta|copper/.test(b)&&!grounded.has(index(x,y,z)))throw Error('Floating structure '+[x,y,z,b]);
}
const spawns=[];
const hubs=[[-50,35],[-78,-1],[-80,43],[-19,52],[-31,-8],[13,13],[25,-29],[78,18]];
for(let i=0;i<64;i++){
 let [cx,cz]=hubs[i%8],x,z,tries=0;
 do{
   if(++tries>500)throw Error('spawn '+i);
   x=cx+floor(rnd()*20)-10;z=cz+floor(rnd()*14)-7;
 }while(!reach.has(x+','+z)||!['grass_block','packed_mud','coarse_dirt','dirt','rooted_dirt'].includes(block(x,63,z))||spawns.some(([u,v])=>hypot(u-x,v-z)<2.8));
 spawns.push([x,z]);
}
const herd=spawns.map(([x,z],i)=>{
 const species=['sheep','cow','pig','chicken'][(i%8+floor(i/8))%4];
 return 'execute if score #online farm matches '+(i<32?1:floor(i/8))+'.. run summon '+species+' '+(x+.5)+' 64 '+(z+.5)+' {Tags:["herd"],Invulnerable:1b,PersistenceRequired:1b,Rotation:['+floor(rnd()*360)+'f,0f]}';
});
herd.push('execute as @a[tag=beast] run function farm:mask/draw');
fs.writeFileSync('pack/data/farm/function/herd.mcfunction',herd.join('\n')+'\n');
console.log(reach.size+' reachable tiles, '+must.length+' landmarks, '+spawns.length+' animal spawns');
save(process.argv[2]||'build/valley',get,names);


// Oblique survey from the same blocks as the exported world.
if(process.argv.includes('--preview')){
 const W=810,H=578,pixels=Buffer.alloc(H*(1+W*3));
 function paint(x,y,c,shade){
  if(x<0||y<0||x>=W||y>=H)return;
  const off=(1+W*3)*y+1+3*x;
  for(let i=0;i<3;i++)pixels[off+i]=min(255,max(0,round(((c>>(16-i*8))&255)*shade)));
 }
 function material(b){
  if(b.includes('leaves'))return b.startsWith('spruce')?0x285846:0x508443;
  if(b.includes('water'))return 0x429ca8;
  if(b.includes('grass'))return b===grass?0x8db857:0x709a45;
  if(b.includes('snow'))return 0xf6f5f2;
  if(b.includes('wheat')||b.includes('hay')||b.includes('honeycomb'))return 0xe6b33e;
  if(b.includes('carrots')||b.includes('potatoes'))return 0x65943d;
  if(b.includes('red_'))return 0xa53c29;
  if(b.includes('bricks')&&b==='bricks')return 0xb65036;
  if(b.includes('white')||b.includes('calcite')||b.includes('quartz'))return 0xf8e5c4;
  if(b.includes('slate'))return 0x39404a;
  if(b.includes('glass')||b.includes('prismarine')||b.includes('copper'))return 0x277674;
  if(b.includes('dirt')||b.includes('mud')||b.includes('sand'))return 0xc49962;
  if(b.includes('lantern')||b.includes('gold'))return 0xffde6a;
  if(b.includes('terracotta'))return 0xda8b3c;
  if(b.includes('log')||b.includes('planks')||b.includes('fence')||b.includes('barrel')||b.includes('slab'))return 0x845431;
  if(b.includes('stone')||b.includes('gravel')||b.includes('andesite')||b==='tuff')return 0x827d77;
  return 0x948454;
 }
 const col=names.map(material);
 for(let z=-152;z<=133;z++)for(let x=-180;x<180;x++){
  for(let y=62;y<168;y++){
   const k=get(x,y,z);
   if(!k||names[k]==='barrier'||z>110||abs(x)>136)continue;
   const shade=(1+.03*sin(x*67+z*13))*(get(x-1,y+1,z)?.84:1)*(get(x,y+1,z-1)?.91:1);
   const v=288+z*3-(y-63)*3;
   for(let dx=0;dx<3;dx++)for(let dy=0;dy<6;dy++)paint(405+x*3+dx,v+dy,col[k],shade*(dy<3?1:.73));
  }
 }
 const u=n=>{let b=Buffer.alloc(4);b.writeUInt32BE(n);return b};
 function chunk(name,body){let b=Buffer.concat([Buffer.from(name),body]);return Buffer.concat([u(body.length),b,u(crc32(b))])}
 fs.writeFileSync('build/survey.png',Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
    chunk('IHDR',Buffer.concat([u(W),u(H),Buffer.from([8,2,0,0,0])])),chunk('IDAT',deflateSync(pixels)),chunk('IEND',Buffer.alloc(0))]));
}
