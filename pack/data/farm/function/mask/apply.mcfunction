function farm:mask/clear
execute if score @s disguise matches 1 run attribute @s minecraft:generic.scale modifier add farm:sheep 0.001 add_value
execute if score @s disguise matches 2 run attribute @s minecraft:generic.scale modifier add farm:cow 0.002 add_value
execute if score @s disguise matches 3 run attribute @s minecraft:generic.scale modifier add farm:pig 0.003 add_value
execute if score @s disguise matches 4 run attribute @s minecraft:generic.scale modifier add farm:chicken 0.004 add_value
execute if score @s disguise matches 1 run tellraw @s {"text":"Твой облик — овца","color":"gold"}
execute if score @s disguise matches 2 run tellraw @s {"text":"Твой облик — корова","color":"gold"}
execute if score @s disguise matches 3 run tellraw @s {"text":"Твой облик — свинья","color":"gold"}
execute if score @s disguise matches 4 run tellraw @s {"text":"Твой облик — курица","color":"gold"}
