scoreboard players remove @a[scores={escape=1..}] escape 1
execute as @a[scores={escape=1}] run attribute @s minecraft:generic.movement_speed modifier remove farm:run
scoreboard players remove @a[scores={dazed=1..}] dazed 1
execute as @a[scores={dazed=1}] run attribute @s minecraft:generic.movement_speed modifier remove farm:caught
execute unless entity @a[tag=bound] if entity @e[tag=farm_knot] run kill @e[tag=farm_knot]
scoreboard players remove @a[scores={claw=1..}] claw 1
scoreboard players remove @a[scores={noted=1..}] noted 1
scoreboard players remove @a[scores={cooldown=1..}] cooldown 1
scoreboard players remove @a[scores={skillcd=1..}] skillcd 1
scoreboard players remove @a[scores={growcd=1..}] growcd 1
execute as @e[scores={painted=1..}] at @s run particle minecraft:dust{color:[1.0f,0.65f,0.04f],scale:0.9f} ~ ~0.6 ~ 0.22 0.15 0.22 0 1 normal @a[distance=..25]
scoreboard players remove @e[scores={painted=1..}] painted 1
scoreboard players remove @e[tag=illusion] lifetime 1
execute as @e[tag=landing] at @s run particle falling_dust{block_state:{Name:"minecraft:hay_block"}} ~ ~2 ~ 1.3 .4 1.3 0 16
execute as @e[tag=landing,scores={lifetime=1}] at @s run effect give @a[tag=farmer,tag=!sheltered,distance=..4] slowness 3 2 true
execute as @e[tag=landing,scores={lifetime=1}] at @s run playsound block.grass.break master @a ~ ~ ~ 2 .6
kill @e[tag=illusion,scores={lifetime=..0}]
execute as @e[tag=runner] at @s rotated ~ 0 if block ^ ^ ^0.3 air if block ^ ^1 ^0.3 air if block ^ ^2 ^0.3 air unless block ^ ^-1 ^0.3 air run tp @s ^ ^ ^0.26
scoreboard players remove #clock farm 1
scoreboard players operation #sec farm = #clock farm
scoreboard players add #sec farm 19
scoreboard players operation #sec farm /= #second farm
function farm:event_tick
execute if score #phase farm matches 1 run function farm:day
execute if score #phase farm matches 2 run function farm:hunt
execute if score #mode farm matches 3 run return run function farm:turn/goal
scoreboard players set #result farm 0
execute unless entity @a[tag=farmer] run scoreboard players set #result farm 2
execute unless entity @e[tag=beast] if score #solo farm matches 0 run scoreboard players add #result farm 1
execute if score #solo farm matches 1 if score #phase farm matches 2 unless entity @e[tag=practice] run scoreboard players add #result farm 1
execute if score #result farm matches 0 if score #clock farm matches ..0 run scoreboard players set #result farm 1
execute if score #result farm matches 1.. run function farm:finish
