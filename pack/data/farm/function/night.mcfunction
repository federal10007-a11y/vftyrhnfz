execute as @a[tag=revealed] run attribute @s minecraft:generic.movement_speed modifier remove farm:caught
execute as @a[scores={dazed=1..}] run attribute @s minecraft:generic.movement_speed modifier remove farm:caught
execute as @a[scores={escape=1..}] run attribute @s minecraft:generic.movement_speed modifier remove farm:run
tag @a remove revealed
scoreboard players set @a exposed 0
scoreboard players set @a dazed 0
scoreboard players set @a escape 0
scoreboard players set @a untie 0
scoreboard players set @a[tag=farmer] loaded 3
scoreboard players set @a refill 0
scoreboard players set @a claw 0
scoreboard players set @a note 0
scoreboard players set @a noted 0
kill @e[tag=crumb]
kill @e[tag=illusion]
scoreboard players set @a cooldown 0
scoreboard players set @a skillcd 0
scoreboard players set @a power 0
scoreboard players set @a inspect 0
scoreboard players set @a[tag=farmer] flash 5
execute if score #online farm matches 3.. run scoreboard players set @a[tag=farmer] flash 4
scoreboard players set @a painted 0
effect clear @a[tag=beast] glowing
execute as @a[tag=beast] run function farm:unveil
execute if score #reason farm matches 1 run tellraw @a {"text":"Время дня истекло","color":"gold"}
execute if score #reason farm matches 2 run tellraw @a {"text":"Монстры насытились и вызвали ночь","color":"red"}
execute if score #reason farm matches 3 run tellraw @a {"text":"Все монстры раскрыты","color":"red"}
scoreboard players set #phase farm 2
scoreboard players set #clock farm 4800
execute if score #mode farm matches 2 run scoreboard players set #clock farm 600
execute if score #mode farm matches 2 if score #solo farm matches 1 run scoreboard players set #clock farm 1800
scoreboard players operation #sec farm = #clock farm
scoreboard players operation #sec farm /= #second farm
time set 16000
effect give @a[tag=farmer,scores={boots=1..}] speed infinite 0 true
tag @a[tag=farmer] add farm_hp
scoreboard players set @a[tag=farmer] lives 20
scoreboard players set @a[tag=farmer] hpmax 20
execute if score #online farm matches 2 run scoreboard players set @a[tag=farmer] hpmax 24
execute if score #online farm matches 2 run scoreboard players set @a[tag=farmer] lives 24
scoreboard players set @a[tag=farmer] safe 40
execute unless score #reason farm matches 3 run tp @a[tag=farmer] 0.5 64 16.5 180 0
execute unless score #reason farm matches 3 run tp @a[tag=beast] 0.5 64 -9.5 0 0
execute if score #mode farm matches 2 if score #solo farm matches 1 run tp @a[tag=farmer] -10.5 64 8.5 180 0
execute if score #mode farm matches 2 if score #solo farm matches 1 run scoreboard players set @a[tag=farmer] safe 200
execute as @a[tag=beast] at @s run function farm:turn/body
execute if score #mode farm matches 2 if score #solo farm matches 1 run summon husk 0.5 64 -9.5 {Tags:["practice","beast"],PersistenceRequired:1b,IsBaby:0b,Silent:0b}
scoreboard players set @e[tag=practice] lives 16
effect give @e[tag=practice] glowing infinite 0 true
effect give @a[tag=beast] speed infinite 0 true
effect give @e[tag=practice] speed infinite 3 true
effect give @e[tag=practice] resistance infinite 5 true
title @a[tag=beast] subtitle {"text":"Догони фермера • Q • талант","color":"yellow"}
title @a[tag=farmer] subtitle {"text":"X у голубого фонаря • R перезарядка","color":"aqua"}
execute if score #mode farm matches 2 if score #solo farm matches 1 run title @a[tag=farmer] subtitle {"text":"Ты у стога. Нажми X, чтобы спрятаться","color":"aqua"}
scoreboard players enable @a coverkey
title @a title {"text":"НОЧЬ","color":"dark_purple","bold":true}
execute as @a at @s run playsound entity.wolf.howl master @s ~ ~ ~ 0.8 1
execute if score #mode farm matches 3 run function farm:turn/solo

scoreboard players set #three farm 3
scoreboard players operation #third farm = #clock farm
scoreboard players operation #third farm /= #three farm
scoreboard players operation #closing farm = #third farm
scoreboard players remove #closing farm 100
execute if score #eventstate farm matches 2 run function farm:event_end
execute if score #eventstate farm matches ..1 store result score #ratio farm run random value 55..80
execute if score #eventstate farm matches ..1 run function farm:event_plan
