import fs from 'node:fs'
import {gunzipSync,gzipSync} from 'node:zlib'
import assert from 'node:assert/strict'
import {createHash} from 'node:crypto'
import {dist} from './verify.mjs'
import {world,jobs,hides,roads} from './village.mjs'
const data=world+'/level.dat',old=gunzipSync(fs.readFileSync(data)),prev='Чужой на ферме • 0.8.2 • Медовый склон'
const start=old.indexOf(Buffer.from(prev)),next=Buffer.from('Чужой на ферме • 0.9.0 • Снежная долина')
assert(start>0&&old.readUInt16BE(start-2)===Buffer.byteLength(prev))
let len=Buffer.alloc(2);len.writeUInt16BE(next.length)
fs.writeFileSync(data,gzipSync(Buffer.concat([old.subarray(0,start-2),len,next,old.subarray(start+Buffer.byteLength(prev))])))
const fn=world+'/datapacks/farm/data/farm/function/'
function edit(name,match,value){
 const p=fn+name+'.mcfunction',s=fs.readFileSync(p,'utf8')
 assert(s.includes(match),match)
 fs.writeFileSync(p,s.replace(match,value))
}
edit('load','weather clear','weather rain 1000000s\ngamerule randomTickSpeed 0')
edit('welcome','Днём ищи чужого. Ночью держись своих.','Снежная долина  •  2–7 игроков')
const jar='build/game/mods/'+fs.readdirSync('build/game/mods')[0]
assert.equal(createHash('sha256').update(fs.readFileSync(jar)).digest('hex'),'d75c46e7b3ab45ed502f4424704436244c431599531556754ef001447c683c7a')
console.log('Alpine Grip preserved')

