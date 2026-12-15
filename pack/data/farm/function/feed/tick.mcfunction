tag @e[tag=chosen] remove chosen
scoreboard players remove @e[type=marker,tag=crumb] trail 1
kill @e[type=marker,tag=crumb,scores={trail=..0}]
execute as @e[type=marker,tag=crumb] at @s if score @s trail matches 1.. run particle minecraft:dust{color:[0.52f,0.07f,0.16f],scale:0.85f} ~ ~0.12 ~ 0.32 0.04 0.32 0 2 normal
tag @e[tag=herd] remove held
execute as @a[tag=beast,scores={bite=1..}] at @s run function farm:feed/progress
execute as @a[tag=beast] at @s run function farm:feed/input
