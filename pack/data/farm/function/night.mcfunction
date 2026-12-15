kill @e[tag=crumb]
execute if score #reason farm matches 1 run tellraw @a {"text":"Время дня истекло","color":"gold"}
execute if score #reason farm matches 2 run tellraw @a {"text":"Монстры насытились и вызвали ночь","color":"red"}
execute if score #reason farm matches 3 run tellraw @a {"text":"Все монстры раскрыты","color":"red"}
scoreboard players set #phase farm 2
scoreboard players set #clock farm 4800
execute if score #mode farm matches 2 run scoreboard players set #clock farm 600
scoreboard players operation #sec farm = #clock farm
scoreboard players operation #sec farm /= #second farm
time set 16000
effect give @a[tag=farmer,scores={boots=1..}] speed infinite 0 true
tag @a[tag=farmer] add farm_hp
scoreboard players set @a[tag=farmer] lives 20
scoreboard players set @a[tag=farmer] hpmax 20
scoreboard players set @a[tag=farmer] safe 40
execute unless score #reason farm matches 3 run tp @a[tag=farmer] 0.5 64 16.5 180 0
execute unless score #reason farm matches 3 run tp @a[tag=beast] 0.5 64 -9.5 0 0
execute as @a[tag=beast] at @s run function farm:turn/body
execute if score #mode farm matches 2 if score #solo farm matches 1 run summon husk 0.5 64 -9.5 {Tags:["practice","beast"],PersistenceRequired:1b,IsBaby:0b,Silent:0b}
scoreboard players set @e[tag=practice] lives 16
effect give @e[tag=beast] glowing infinite 0 true
effect give @a[tag=beast] speed infinite 0 true
effect give @e[tag=practice] speed infinite 3 true
effect give @e[tag=practice] resistance infinite 5 true
title @a[tag=beast] subtitle {"text":"Догони фермера • три касания","color":"yellow"}
title @a[tag=farmer] subtitle {"text":"2 секунды форы • Shift рядом для вспышки","color":"aqua"}
title @a title {"text":"НОЧЬ","color":"dark_purple","bold":true}
execute as @a at @s run playsound entity.wolf.howl master @s ~ ~ ~ 0.8 1
execute if score #mode farm matches 3 run function farm:turn/solo
