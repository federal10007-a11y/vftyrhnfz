import fs from 'node:fs';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
const mc = path.join(process.env.APPDATA, '.minecraft');
const profile = JSON.parse(fs.readFileSync(path.join(mc, 'versions/Fabric 1.21.1/Fabric 1.21.1.json')));
const jar = path.join(mc, 'libraries/net/minecraft/client/1.21.1/client-1.21.1-official.jar');
const libs = profile.libraries.map(({name}) => {
    const [group, artifact, version, classifier] = name.split(':');
    if (classifier || group.startsWith('net.fabricmc')) return;
    return path.join(mc, 'libraries', group.replaceAll('.', '/'), artifact, version, artifact+'-'+version+'.jar');
}).filter(file => file && fs.existsSync(file));
fs.mkdirSync('build',{recursive:true});
const cwd=fs.mkdtempSync(path.resolve('build/test-'));
const cp=[cwd,jar,...libs].join(path.delimiter);
function run(cmd,...args){
    const r=spawnSync(cmd,args,{cwd,stdio:'inherit'});
    if(r.status!==0) throw r.error || Error(cmd+' failed');
}
run('jar','xf',path.resolve('Farm-0.2.3.3.zip'));
run('javac','-proc:none','-cp',cp,'-d',cwd,path.resolve('DuoTest.java'));
run('java','-Xmx1500m','-XX:ActiveProcessorCount=4','-cp',cp,'DuoTest','saves');
if(!fs.existsSync(path.join(cwd,'saves/passed'))) throw Error('Tests incomplete');
