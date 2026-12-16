scoreboard players set #eventstate farm 2
execute as @a at @s run playsound block.note_block.chime master @s ~ ~ ~ 1 1.4
execute if score #event farm matches 1 as @a[gamemode=!spectator] run attribute @s minecraft:generic.movement_speed modifier add farm:wind 0.15 add_multiplied_total
execute if score #event farm matches 2 run scoreboard players add @a[tag=farmer] coins 2
execute if score #event farm matches 2 if score #phase farm matches 1 as @a[tag=beast] if score @s food < #max farm run scoreboard players add @s food 1
execute if score #event farm matches 2 if score #phase farm matches 2 run scoreboard players set @a[tag=beast] skillcd 0
