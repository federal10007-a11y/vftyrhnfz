import {at} from './village.mjs'
import assert from 'node:assert/strict'
let seen=new Set,queue=[[0,24]]
let clear=b=>['air','red_carpet','green_carpet','white_carpet','snow'].includes(b)||b.startsWith('snow[')||b.includes('_wall_sign[')
for(let i=0;i<queue.length;i++){
 let [x,z]=queue[i],k=x+','+z
 if(Math.abs(x)>56||Math.abs(z)>52||seen.has(k)||![64,65,66].every(y=>clear(at(x,y,z)))||at(x,63,z)==='air')continue
 seen.add(k)
 queue.push([x+1,z],[x-1,z],[x,z+1],[x,z-1])
}
for(let p of [[0,-16],[0,-32],[-4,-26],[6,-19],[-26,-4],[-26,-16],[25,0],[25,-12],[-37,8],[22,22],[-25,13],[-12,2],[12,2],[-16,15],[0,28]])assert(seen.has(p.join(',')),'no access '+p)
console.log('PASS routes: 15 destinations, '+seen.size+' cells')
for(let z=-40;z<=36;z+=2){
 let row=''
 for(let x=-46;x<42;x++)row+=seen.has(x+','+z)?(at(x,63,z)==='snow_block'?' ':'.'):at(x,64,z)==='barrier'?'|':at(x,64,z)==='air'?' ':'#'
 console.log(row)
}

