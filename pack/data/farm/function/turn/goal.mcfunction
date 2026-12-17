execute unless entity @a[tag=beast] run scoreboard players set #result farm 1
execute unless entity @a[tag=beast] run return run function farm:finish
execute unless score #phase farm matches 2 run return 0
execute as @a[tag=beast] at @s if entity @e[tag=scarecrow,distance=..1.7] run scoreboard players set #result farm 2
execute if score #clock farm matches ..0 if score #result farm matches 0 run scoreboard players set #result farm 1
execute if score #result farm matches 1.. run function farm:finish
