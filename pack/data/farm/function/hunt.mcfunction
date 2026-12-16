scoreboard players enable @a[tag=farmer] farm_buy
scoreboard players remove @a[scores={safe=1..}] safe 1
scoreboard players remove @e[tag=repelled,scores={stunned=1..}] stunned 1
tag @e[tag=repelled,scores={stunned=0}] remove repelled
execute as @a[tag=farmer,tag=!sheltered,scores={safe=0}] at @s if entity @e[tag=practice,tag=beast,distance=..1.7,tag=!repelled] run function farm:caught
scoreboard players enable @a coverkey
scoreboard players remove @a[scores={hidecd=1..}] hidecd 1
execute if score #clock farm <= #third farm run function farm:ring
