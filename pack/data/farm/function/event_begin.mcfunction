scoreboard players set #eventstate farm 2
execute as @a at @s run playsound block.note_block.chime master @s ~ ~ ~ 1 1.4
execute if score #event farm matches 1 as @a[gamemode=!spectator] run attribute @s minecraft:generic.movement_speed modifier add farm:wind 0.15 add_multiplied_total
execute if score #event farm matches 2 run scoreboard players add @a[tag=farmer] coins 2
execute if score #event farm matches 2 if score #phase farm matches 1 as @a[tag=beast] if score @s food < #max farm run scoreboard players add @s food 1
execute if score #event farm matches 2 if score #phase farm matches 2 run scoreboard players set @a[tag=beast] skillcd 0

title @a times 4 40 8
execute if score #event farm matches 1 run title @a subtitle {"text":"Все бегут быстрее на 15%","color":"white"}
execute if score #event farm matches 1 run title @a title {"text":"Попутный ветер","color":"aqua"}
execute if score #event farm matches 2 run title @a[tag=farmer] subtitle {"text":"+2 монеты на покупки","color":"yellow"}
execute if score #event farm matches 2 if score #phase farm matches 1 run title @a[tag=beast] subtitle {"text":"+1 к сытости до предела","color":"yellow"}
execute if score #event farm matches 2 if score #phase farm matches 2 run title @a[tag=beast] subtitle {"text":"Талант снова готов","color":"yellow"}
execute if score #event farm matches 2 run title @a title {"text":"Ярмарка","color":"gold"}
execute if score #event farm matches 3 run title @a[tag=farmer] subtitle {"text":"Можно стрелять вдвое чаще","color":"white"}
execute if score #event farm matches 3 run title @a[tag=beast] subtitle {"text":"Талант восстанавливается вдвое быстрее","color":"white"}
execute if score #event farm matches 3 run title @a title {"text":"Быстрый ритм","color":"green"}
