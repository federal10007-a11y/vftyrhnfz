import fs from 'node:fs';
import {spawnSync} from 'node:child_process';
import path from 'node:path';
import {gunzipSync,gzipSync} from 'node:zlib';
const base='Farm-0.2.3', world='Farm-0.2.3.3';
fs.mkdirSync('build',{recursive:true});
const dir=fs.mkdtempSync(path.resolve('build/stage-'));
function jar(...args){
    const res=spawnSync('jar',args,{cwd:dir,stdio:'inherit'});
    if(res.status!==0) throw res.error || Error('JDK 21 jar failed');
}
jar('xf',path.resolve(base+'.zip'));
const original=path.join(dir,'mods','farm-masks-forge-1.21.1-0.2.3.jar');
fs.renameSync(original,path.join(dir,'original.jar'));
const mod='farm-masks-forge-1.21.1-0.2.3.3.jar';
fs.copyFileSync(path.join('build',mod),path.join(dir,'mods',mod));
const dest=path.join(dir,'saves',world);
fs.renameSync(path.join(dir,'saves',base),dest);
const data=path.join(dest,'level.dat');
const buf=gunzipSync(fs.readFileSync(data));
// LevelName is stored as a length-prefixed UTF-8 string.
const prefix=Buffer.from([8,0,9,...Buffer.from('LevelName')]);
const offset=buf.indexOf(prefix)+prefix.length;
const len=buf.readUInt16BE(offset);
const old=buf.toString('utf8',offset+2,offset+2+len);
if(offset<prefix.length || !old.endsWith('0.2.3')) throw Error('Unexpected level name '+old);
const name=Buffer.from(old+'.3');
const size=Buffer.alloc(2);
size.writeUInt16BE(name.length);
fs.writeFileSync(data,gzipSync(Buffer.concat([buf.subarray(0,offset),size,name,buf.subarray(offset+2+len)])));
fs.renameSync(path.join(dest,'datapacks','farm'),path.join(dir,'original-pack'));
fs.cpSync('pack',path.join(dest,'datapacks','farm'),{recursive:true});
fs.copyFileSync('ИНСТРУКЦИЯ.txt',path.join(dir,'ИНСТРУКЦИЯ.txt'));
jar('cfM',path.resolve(world+'.zip'),'mods','saves','ИНСТРУКЦИЯ.txt');
console.log(world+'.zip');
