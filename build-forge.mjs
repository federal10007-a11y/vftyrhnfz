import {createHash} from 'node:crypto';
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
const voiceApi=path.resolve(process.env.FARM_VOICE_DEPS||'build/voice','api.jar'),voiceMod=path.resolve(process.env.FARM_VOICE_DEPS||'build/voice','voicechat.jar');
for(const [file,hash] of [[voiceApi,'4e7f7a9c8e318a7ce6aea12bac030975d14db7a298fdd1511d61d66c6e634c43'],[voiceMod,'a96fb65f053293e49ecd24a8679ee6e9be5b01dfee207c871997acf2bfdfd368']]){
 if(!fs.existsSync(file)||createHash('sha256').update(fs.readFileSync(file)).digest('hex')!==hash)throw Error('Check voice test dependency '+file);
}
fs.mkdirSync('build',{recursive:true});
const work = fs.mkdtempSync(path.resolve('build','forge-'));
console.log(work);
function run(command, args, cwd=work) {
    const result = spawnSync(command,args,{cwd,stdio:'inherit',timeout:155000});
    if (result.status !== 0) throw result.error || new Error(command+' failed');
}
function sources(dir) {
    return fs.readdirSync(dir).filter(name=>name.endsWith('.java')).map(name=>path.resolve(dir,name));
}
function compile(target,files) {
    run('javac',['-proc:none','-encoding','UTF-8','-cp',[cp,'classes',voiceApi,...(target==='probe'?[voiceMod]:[])].join(path.delimiter),'-d',target,...files]);
}
function bundle(target, module, config, file) {
    const manifest = module+'.mf';
    fs.writeFileSync(path.join(work,manifest),
        'Manifest-Version: 1.0\nAutomatic-Module-Name: '+module+'\nMixinConfigs: '+config+'\n\n');
    run('jar',['--create','--file',file,'--date=2026-12-16T00:00:00Z','--manifest',manifest,'-C',target,'.']);
}


const mod='farm-masks-forge-1.21.1-0.8.2.jar';
const release='Farm-0.8.2.zip';
const classes=path.join(work,'classes');
const resources=['META-INF/mods.toml','pack.mcmeta','farm_masks.mixins.json','assets/farm_masks/lang/en_us.json','assets/farm_masks/lang/ru_ru.json'];
for(const name of resources){
 const dest=path.join(classes,name);
 fs.mkdirSync(path.dirname(dest),{recursive:true});
 fs.copyFileSync(path.join('resources',name),dest);
}
compile('classes',sources('mod'));
bake(path.join(classes,'assets/farm_masks'));
fs.mkdirSync(path.join(work,'mods'));
bundle('classes','farm_masks','farm_masks.mixins.json','mods/'+mod);
const built=spawnSync(process.execPath,['build.mjs',work],{stdio:'inherit'});
if(built.status!==0) throw Error('Map build failed');
function check(){
 run('pwsh',['-NoProfile','-NonInteractive','-File',path.resolve('verify-release.ps1')]);
}
check();
const checks=sources('probe');
for (const name of ['DuoTest.java']) {
    const file=path.join(work,name);
    fs.writeFileSync(file,'package farmcheck;\n'+read(name));
    checks.push(file);
}
compile('probe',checks);
run('java',['-cp',['mods/'+mod,'probe',voiceMod,cp].join(path.delimiter),'farmcheck.VoiceTest']);
fs.mkdirSync(path.join(work,'probe/META-INF'));
fs.copyFileSync(path.join(classes,'pack.mcmeta'),path.join(work,'probe/pack.mcmeta'));
fs.writeFileSync(path.join(work,'probe/META-INF/mods.toml'),
    'modLoader="javafml"\nloaderVersion="[52,)"\nlicense="Private"\n[[mods]]\nmodId="farmcheck"\nversion="1"\n');
fs.writeFileSync(path.join(work,'probe/check.mixins.json'),JSON.stringify({
    required:true,minVersion:'0.8.5',package:'farmcheck.mixin',compatibilityLevel:'JAVA_21',client:['ProbeMain','TestRoster'],
    injectors:{defaultRequire:1}
}));
bundle('probe','farmcheck','check.mixins.json','mods/probe.jar');
fs.mkdirSync(path.join(work,'config'));
fs.writeFileSync(path.join(work,'config/fml.toml'),'earlyWindowControl=false\nversionCheck=false\n');
// Only the temporary headless probe includes the optional third-party mod.
const voiceDir=path.join(work,'voice-probe');
fs.mkdirSync(voiceDir);
fs.cpSync(path.join(work,'mods'),path.join(voiceDir,'mods'),{recursive:true});
fs.cpSync(path.join(work,'config'),path.join(voiceDir,'config'),{recursive:true});
fs.copyFileSync(voiceMod,path.join(voiceDir,'mods','voicechat.jar'));
run('java',['-Djava.awt.headless=true','-Dfarm.voiceProbe=true','-Dorg.lwjgl.librarypath='+path.join(mc,'versions',version,'natives'),'-XX:ActiveProcessorCount=4','-Xmx1500m',
    '-cp',cp,profile.mainClass,...profile.arguments.game,'--gameDir',voiceDir,'--version',version],voiceDir);
if(!fs.existsSync(path.join(voiceDir,'voice-ok'))) throw Error('Voice plugin discovery failed');
run('jar',['xf',release,'saves']);
fs.renameSync(path.join(work,'saves'),path.join(work,'verify'));
run('java',['-Djava.awt.headless=true','-Dorg.lwjgl.librarypath='+path.join(mc,'versions',version,'natives'),'-XX:ActiveProcessorCount=4','-Xmx2400m',
    '-cp',cp,profile.mainClass,...profile.arguments.game,'--gameDir',work,'--version',version]);
if (!fs.existsSync(path.join(work,'verify/passed'))) throw new Error('Forge tests did not finish');

check();
fs.copyFileSync(path.join(work,release),path.resolve(release));
console.log('Verified',mod,release);
