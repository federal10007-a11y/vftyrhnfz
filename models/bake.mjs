import fs from 'node:fs';
export function bake(dir){
 fs.mkdirSync(dir+'/textures',{recursive:true});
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
