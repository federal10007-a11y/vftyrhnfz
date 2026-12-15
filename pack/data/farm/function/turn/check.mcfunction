scoreboard players set @s inspect 0
execute unless score @s flash matches 1.. run return run title @s actionbar {"text":"Нет зарядов • пополни запас у Марты","color":"gold"}
execute unless entity @e[tag=suspect,distance=..2.5] run return run tellraw @s {"text":"Подойди ближе","color":"yellow"}
tag @e[tag=suspect,distance=..2.5,sort=nearest,limit=1] add checked
scoreboard players remove @s flash 1
execute if entity @e[tag=checked,tag=herd] run tellraw @s {"text":"Обычное животное • −1 заряд","color":"gray"}
execute as @a[tag=checked,tag=beast,tag=!revealed] run function farm:turn/reveal
tag @e[tag=checked] remove checked
