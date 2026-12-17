tag @e[tag=chosen] remove chosen
scoreboard players remove @e[type=marker,tag=crumb] trail 1
kill @e[type=marker,tag=crumb,scores={trail=..0}]
execute as @e[type=marker,tag=crumb] at @s if score @s trail matches 1.. run function farm:feed/trace
tag @e[tag=herd] remove held
execute as @a[tag=beast,tag=!revealed,scores={untie=0,bite=1..}] at @s run function farm:feed/progress
execute as @a[tag=beast,tag=!revealed,scores={untie=0}] at @s run function farm:feed/input
execute as @a[tag=beast,scores={untie=1..}] run scoreboard players set @s eat 0
execute as @a[tag=beast,scores={untie=1..}] run scoreboard players set @s morph 0
