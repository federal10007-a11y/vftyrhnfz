import {bake} from './models/bake.mjs';
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';

const mc = path.join(process.env.APPDATA, 'net.millida.launcher/minecraft');
const version = '1.21.1';
const forge = version+'-forge-52.1.20';
const read = file => fs.readFileSync(file, 'utf8');
const profile = JSON.parse(read(path.join(mc,'versions',forge,forge+'.json')));
const vanilla = JSON.parse(read(path.join(mc,'versions',version,version+'-meta.json')));
const libraries = new Set();
for (const item of [...profile.libraries,...vanilla.libraries]) {
    const relative = item.downloads?.artifact?.path;
    if (!relative || relative.includes('natives-')) continue;
    const file = path.join(mc,'libraries',relative);
    if (fs.existsSync(file)) libraries.add(file);
}
const cp = [...libraries].join(path.delimiter);
fs.mkdirSync('build',{recursive:true});
const work = fs.mkdtempSync(path.resolve('build','forge-'));
console.log(work);
function run(command, args) {
    const result = spawnSync(command,args,{cwd:work,stdio:'inherit',timeout:155000});
    if (result.status !== 0) throw result.error || new Error(command+' failed');
}
function sources(dir) {
    return fs.readdirSync(dir).filter(name=>name.endsWith('.java')).map(name=>path.resolve(dir,name));
}
function compile(target,files) {
    run('javac',['-proc:none','-encoding','UTF-8','-cp',cp+path.delimiter+'classes','-d',target,...files]);
}
function bundle(target, module, config, file) {
    const manifest = module+'.mf';
    fs.writeFileSync(path.join(work,manifest),
        'Manifest-Version: 1.0\nAutomatic-Module-Name: '+module+'\nMixinConfigs: '+config+'\n\n');
    run('jar',['--create','--file',file,'--manifest',manifest,'-C',target,'.']);
}


const base=path.resolve('Farm-0.2.3.zip');
run('jar',['xf',base,'mods/farm-masks-forge-1.21.1-0.2.3.jar']);
const old='mods/farm-masks-forge-1.21.1-0.2.3.jar';
const mod='farm-masks-forge-1.21.1-0.4.0.jar';
run('jar',['xf',old,'META-INF/mods.toml','pack.mcmeta','farm_masks.mixins.json']);
const toml='META-INF/mods.toml';
fs.writeFileSync(path.join(work,toml),read(path.join(work,toml)).replace('version="0.2.3"','version="0.4.0"'));
const config=path.join(work,'farm_masks.mixins.json');
const mixins=JSON.parse(read(config));
mixins.client.push('FieldOverlay');
fs.writeFileSync(config,JSON.stringify(mixins));
compile('classes',sources('mod'));
bake(path.join(work,'classes/assets/farm_masks'));
fs.renameSync(path.join(work,old),path.join(work,'mods',mod));
run('jar',['uf','mods/'+mod,toml,'farm_masks.mixins.json','-C','classes','.']);
fs.copyFileSync(path.join(work,'mods',mod),path.resolve('build',mod));
const built=spawnSync(process.execPath,['build.mjs'],{stdio:'inherit'});
if(built.status!==0) throw Error('Map build failed');
const checks=sources('probe');
for (const name of ['DuoTest.java']) {
    const file=path.join(work,name);
    fs.writeFileSync(file,'package farmcheck;\n'+read(name));
    checks.push(file);
}
compile('probe',checks);
fs.mkdirSync(path.join(work,'probe/META-INF'));
fs.copyFileSync(path.join(work,'pack.mcmeta'),path.join(work,'probe/pack.mcmeta'));
fs.writeFileSync(path.join(work,'probe/META-INF/mods.toml'),
    'modLoader="javafml"\nloaderVersion="[52,)"\nlicense="Private"\n[[mods]]\nmodId="farmcheck"\nversion="1"\n');
fs.writeFileSync(path.join(work,'probe/check.mixins.json'),JSON.stringify({
    required:true,minVersion:'0.8.5',package:'farmcheck.mixin',compatibilityLevel:'JAVA_21',client:['ProbeMain','TestRoster'],
    injectors:{defaultRequire:1}
}));
bundle('probe','farmcheck','check.mixins.json','mods/probe.jar');
fs.mkdirSync(path.join(work,'config'));
fs.writeFileSync(path.join(work,'config/fml.toml'),'earlyWindowControl=false\nversionCheck=false\n');
run('jar',['xf',path.resolve('Farm-0.4.0.zip'),'saves']);
fs.renameSync(path.join(work,'saves'),path.join(work,'verify'));
run('java',['-Djava.awt.headless=true','-XX:ActiveProcessorCount=4','-Xmx2400m',
    '-cp',cp,profile.mainClass,...profile.arguments.game,'--gameDir',work,'--version',version]);
if (!fs.existsSync(path.join(work,'verify/passed'))) throw new Error('Forge tests did not finish');

console.log('Verified',mod);
