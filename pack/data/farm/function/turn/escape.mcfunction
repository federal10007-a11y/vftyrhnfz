tag @s remove revealed
effect clear @s glowing
attribute @s minecraft:generic.movement_speed modifier remove farm:caught
attribute @s minecraft:generic.movement_speed modifier add farm:run 0.45 add_multiplied_total
scoreboard players set @s escape 60
scoreboard players operation #who farm = @s shooter
execute as @a[tag=farmer] if score @s seat = #who farm run function farm:turn/daze
tellraw @s {"text":"Ты вырвался! Ускорение и защита на 3 секунды.","color":"aqua"}
