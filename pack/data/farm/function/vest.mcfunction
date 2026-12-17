clear @s minecraft:leather_chestplate[minecraft:custom_data~{farm_kit:1}] 1
scoreboard players set @s vest 0
scoreboard players set @s safe 40
effect give @s speed 2 1 true
playsound item.shield.block master @s ~ ~ ~ 1 1
title @s actionbar {"text":"Жилет поглотил удар","color":"gold"}
