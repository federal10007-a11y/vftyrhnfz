scoreboard players set @s inspect 0
execute unless score @s flash matches 1.. run return 0
execute if score @s checkWait matches 1.. run return run scoreboard players set @s checkWait 20
scoreboard players set @s checkWait 5
execute unless entity @e[tag=suspect,distance=..2.5] run return run tellraw @s {"text":"Подойди ближе","color":"yellow"}
tag @e[tag=suspect,distance=..2.5,sort=nearest,limit=1] add checked
execute if entity @e[tag=checked,tag=farm_verified] run tellraw @s {"text":"Уже проверено • заряд сохранён","color":"green"}
execute if entity @e[tag=checked,tag=farm_verified] run return run tag @e[tag=checked] remove checked
tag @e[tag=checked,tag=herd] add farm_verified
scoreboard players set @s checkWait 20
scoreboard players remove @s flash 1
execute if entity @e[tag=checked,tag=herd] run tellraw @s {"text":"Обычное животное • −1 заряд","color":"gray"}
execute as @a[tag=checked,tag=beast,tag=!revealed] run function farm:turn/reveal
tag @e[tag=checked] remove checked
