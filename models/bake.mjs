import fs from 'node:fs';
export function bake(dir){
 fs.mkdirSync(dir+'/textures',{recursive:true});
 // Keep the normal stick for every vanilla model value outside this exact ID.
 const vanilla=dir+'/../minecraft/models/item';
 fs.mkdirSync(vanilla,{recursive:true});
 fs.mkdirSync(dir+'/models/item',{recursive:true});
 const plain={parent:'minecraft:item/handheld',textures:{layer0:'minecraft:item/stick'}};
 fs.writeFileSync(vanilla+'/stick.json',JSON.stringify({...plain,overrides:[
   {predicate:{custom_model_data:604017},model:'farm_masks:item/khutor'},
   {predicate:{custom_model_data:604018},model:'farm_masks:item/plain'}]}));
 fs.writeFileSync(dir+'/models/item/plain.json',JSON.stringify(plain));
 fs.writeFileSync(dir+'/models/item/khutor.json',JSON.stringify({
   textures:{icon:'farm_masks:khutor_card',particle:'farm_masks:khutor_card'},
   elements:[{from:[0,0,7.99],to:[16,16,8],faces:{south:{uv:[0,0,16,16],texture:'#icon'}}}],
   display:{gui:{rotation:[0,0,30],scale:[1.18,1.18,1.18]},thirdperson_righthand:{scale:[0,0,0]},thirdperson_lefthand:{scale:[0,0,0]}}}));
 for(let name of ['mimic','glutton','sprinter','heavy','mirage','khutor']){
  fs.copyFileSync('models/portraits/'+name+'.png',dir+'/textures/'+name+'_card.png');
  const m=JSON.parse(fs.readFileSync('models/'+name+'.bbmodel','utf8'));
  const elements=new Map(m.elements.map(e=>[e.uuid,e]));
  const groups=m.outliner.map(b=>({name:b.name,origin:b.origin,cubes:b.children.map(id=>{
    const e=elements.get(id);
    if(!e||!e.from||e.to.some((v,i)=>v<=e.from[i]))throw Error(name+' invalid cube '+id);
    return [...e.from,...e.to,...(e.rotation??[0,0,0]),...e.origin,...e.faces.south.uv];
  })}));
  if(groups.flatMap(g=>g.cubes).length!==elements.size)throw Error('Missing bones '+name);
  fs.writeFileSync(dir+'/'+name+'.json',JSON.stringify(groups));
  fs.writeFileSync(dir+'/textures/'+name+'.png',Buffer.from(m.textures[0].source.split(',')[1],'base64'));
 }
}
