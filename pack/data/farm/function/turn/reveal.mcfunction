tag @s add revealed
scoreboard players set @s exposed 300
effect give @s glowing 15 0 true
scoreboard players set @s bite 0
scoreboard players set @s morph 0
scoreboard players set @s eat 0
attribute @s minecraft:generic.movement_speed modifier add farm:caught -1 add_multiplied_total
execute if score #online farm matches 7 unless entity @a[tag=bound] run tellraw @a[tag=farmer] {"text":"Монстр оглушён! 15 секунд на захват. Подойди с верёвкой и нажми C.","color":"gold"}
