scoreboard players add #id farm 1
scoreboard players operation @a round_id = #id farm
scoreboard players set #phase farm 1
scoreboard players set #clock farm 8400
execute if score #mode farm matches 2 run scoreboard players set #clock farm 900
scoreboard players set #lit farm 0
scoreboard players set #delay farm 400
scoreboard players set #solo farm 0
execute if score #online farm matches 1 run scoreboard players set #solo farm 1
execute if score #online farm matches 2..6 run tag @r add beast
execute if score #online farm matches 7 run tag @a[sort=random,limit=2] add beast
execute if score #mode farm matches 3 run tag @a add beast
tag @a[tag=!beast] add farmer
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
tag @e[tag=herd] add suspect
tag @a[tag=beast] add suspect
title @a[tag=farmer] subtitle {"text":"R • проверить ближайшее животное","color":"yellow"}
title @a[tag=farmer] title {"text":"ФЕРМЕР","color":"green"}
title @a[tag=beast] subtitle {"text":"R • еда    G • смена    V • ночь","color":"gold"}
title @a[tag=beast] title {"text":"МОНСТР","color":"red"}
tellraw @a[tag=beast] {"text":"R рядом с животным • еда. G • смена за 4. Когда все монстры сыты, нажми V. F5 • вид со стороны.","color":"gold"}
tellraw @a[tag=farmer] {"text":"R проверяет ближайшее животное в радиусе 2,5 блока. Три заряда на весь раунд. Ночью Shift рядом с монстром расходует заряд на вспышку.","color":"aqua"}
execute if score #mode farm matches 3 run tellraw @a {"text":"Тренировка • для досрочной ночи без полной сытости встань на красную площадку на юге.","color":"yellow"}
execute if score #mode farm matches 2 if score #solo farm matches 1 run tellraw @a {"text":"Тренировка фермера • зажги 3 золотые площадки для вызова ночи.","color":"yellow"}
execute as @a at @s run playsound block.bell.use master @s ~ ~ ~ 1 1
