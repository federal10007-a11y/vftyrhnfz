scoreboard players add #id farm 1
scoreboard players operation @a round_id = #id farm
scoreboard players set #phase farm 1
scoreboard players set #clock farm 8400
execute if score #mode farm matches 2 run scoreboard players set #clock farm 2400
scoreboard players set #delay farm 400
scoreboard players set #solo farm 0
execute if score #online farm matches 1 run scoreboard players set #solo farm 1
execute if score #online farm matches 2..6 run tag @r add beast
execute if score #online farm matches 7 run tag @a[sort=random,limit=2] add beast
execute if score #mode farm matches 3 run tag @a add beast
tag @a[tag=!beast] add farmer
scoreboard players set #seat farm 0
scoreboard players set @a coins 0
scoreboard players set @a farm_buy 0
scoreboard players set @a vest 0
scoreboard players set @a boots 0
execute as @a[tag=farmer] run function farm:seat
execute unless entity @e[tag=farm_vendor] run summon villager 0.5 64 -1.5 {Tags:["farm_vendor"],VillagerData:{profession:"minecraft:nitwit",type:"minecraft:plains",level:3},CustomName:'{"text":"Марта","color":"gold"}',CustomNameVisible:1b,NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b}
execute as @a run function farm:feed/reset
scoreboard players set #max farm 10
execute if score #online farm matches 5 run scoreboard players set #max farm 11
execute if score #online farm matches 6 run scoreboard players set #max farm 12
execute if score #online farm matches 7 run scoreboard players set #max farm 9
scoreboard players set @a cooldown 0
scoreboard players set @a flash 3
scoreboard players set #reason farm 0
execute as @a run function farm:turn/reset
tp @a[tag=farmer] 0.5 64 16.5 180 0
execute as @a run function farm:mask/reset
function farm:herd
scoreboard players set @a dye 5
execute as @a[tag=beast] store result score @s breed run random value 1..5
execute as @a[tag=beast,scores={wish=1..5}] run scoreboard players operation @s breed = @s wish
tag @e[tag=herd] add suspect
tag @a[tag=beast] add suspect
title @a[tag=farmer] subtitle {"text":"Хутор • слот 1    Работа • пустая рука","color":"yellow"}
title @a[tag=farmer] title {"text":"ФЕРМЕР","color":"green"}
title @a[tag=beast] subtitle {"text":"R • еда    Q • талант","color":"gold"}
title @a[tag=beast] title {"text":"МОНСТР","color":"red"}
tellraw @a[tag=beast] {"text":"Q • талант. R • еда. Смена облика и начало ночи — клавиши на экране. F5 • вид со стороны.","color":"gold"}
tellraw @a[tag=farmer] {"text":"Следуй по стрелкам. Выбери пустую ячейку и нажми ПКМ у фонаря. ПКМ по Марте в центре — лавка днём и ночью. ПКМ по цели. ЛКМ • краска. Ночью новый запас.","color":"aqua"}
execute if score #mode farm matches 3 run tellraw @a {"text":"Тренировка • для досрочной ночи без полной сытости нажми клавишу ночи (по умолчанию V).","color":"yellow"}
execute if score #mode farm matches 2 if score #solo farm matches 1 run tellraw @a {"text":"Тренировка фермера • клавиша ночи показана справа.","color":"yellow"}
execute as @a at @s run playsound block.bell.use master @s ~ ~ ~ 1 1
execute as @a[tag=farmer] run attribute @s minecraft:generic.scale modifier add farm:farmer 0 add_value
execute as @a[tag=farmer] run function farm:gear

scoreboard players set #zone farm 0
scoreboard players set #eventstate farm 0
execute store result score #event farm run random value 1..3
execute store result score #ratio farm run random value 35..75
function farm:event_plan
execute if score #event farm matches 1 run tellraw @a {"text":"Ветер крепчает…","color":"aqua"}
execute if score #event farm matches 2 run tellraw @a {"text":"Вдалеке звенят монеты…","color":"gold"}
execute if score #event farm matches 3 run tellraw @a {"text":"Мельница крутится всё быстрее…","color":"green"}

scoreboard players set @a[tag=farmer] loaded 3

execute if score #online farm matches 7 run tellraw @a {"text":"Два монстра • C вблизи для захвата верёвкой или спасения напарника.","color":"yellow"}
