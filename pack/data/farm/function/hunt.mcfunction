scoreboard players enable @a[tag=farmer] farm_buy
scoreboard players remove @a[scores={safe=1..}] safe 1
scoreboard players remove @e[tag=repelled,scores={stunned=1..}] stunned 1
tag @e[tag=repelled,scores={stunned=0}] remove repelled
scoreboard players remove @a[scores={cooldown=1..}] cooldown 1
execute as @a[tag=farmer,scores={flash=1..,cooldown=0}] at @s if predicate farm:crouch if entity @e[tag=beast,distance=..5] run function farm:burst
execute as @a[tag=farmer,scores={safe=0}] at @s if entity @e[tag=beast,distance=..1.7,tag=!repelled] run function farm:caught
execute if score #clock farm matches 400 run effect give @a[tag=farmer] glowing 20 0 true
execute if score #clock farm matches 400 run tellraw @a {"text":"Последние 20 секунд! Фермеры светятся.","color":"gold"}
