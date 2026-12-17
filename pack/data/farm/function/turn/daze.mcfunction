scoreboard players set @s dazed 40
scoreboard players set @s refill 0
attribute @s minecraft:generic.movement_speed modifier add farm:caught -1 add_multiplied_total
tellraw @s {"text":"Монстр вырвался. Оглушение на 2 секунды.","color":"red"}
