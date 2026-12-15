function farm:feed/tick
scoreboard players remove @a[scores={exposed=1..}] exposed 1
tag @a[scores={exposed=0}] remove revealed
scoreboard players remove @a[tag=farmer,scores={checkWait=1..}] checkWait 1
execute as @a[tag=farmer,scores={inspect=1..}] at @s run function farm:turn/check
scoreboard players enable @a[tag=farmer] inspect
execute as @a[tag=farmer,scores={flash=1..,checkWait=0}] run title @s actionbar ["☀ ",{"score":{"name":"#sec","objective":"farm"}}," с   R • проверить   Заряды ",{"score":{"name":"@s","objective":"flash"}},"/3"]
execute as @a[tag=farmer,scores={flash=1..,checkWait=1..}] run title @s actionbar ["☀ ",{"score":{"name":"#sec","objective":"farm"}}," с   Отпусти R   Заряды ",{"score":{"name":"@s","objective":"flash"}},"/3"]
title @a[tag=farmer,scores={flash=0}] actionbar ["☀ ",{"score":{"name":"#sec","objective":"farm"}},{"text":" с   Заряды 0/3 • до следующего раунда","color":"yellow"}]
execute if score #mode farm matches 2 if score #solo farm matches 1 run function farm:turn/training
scoreboard players set #ready farm 1
execute as @a[tag=beast] unless score @s food >= #max farm run scoreboard players set #ready farm 0
execute if score #ready farm matches 1 run title @a[tag=beast] actionbar {"text":"Сытость полная • V — превратиться и начать ночь","color":"gold"}
execute if score #ready farm matches 0 as @a[tag=beast] if score @s food >= #max farm run title @s actionbar {"text":"Ты сыт • дождись напарника","color":"yellow"}
execute if score #ready farm matches 0 run tellraw @a[tag=beast,scores={awaken=1..}] {"text":"Для превращения всем монстрам нужна полная сытость","color":"yellow"}
execute if score #clock farm matches ..0 run scoreboard players set #reason farm 1
execute if score #ready farm matches 1 if entity @a[tag=beast,scores={awaken=1..}] run scoreboard players set #reason farm 2
execute if entity @a[tag=beast] unless entity @a[tag=beast,tag=!revealed] run scoreboard players set #reason farm 3
scoreboard players set @a awaken 0
scoreboard players enable @a[tag=beast] awaken
execute if score #mode farm matches 3 as @a[tag=beast] at @s if block ~ ~-1 ~ red_concrete run scoreboard players set #reason farm 4
execute if score #reason farm matches 1.. run function farm:night
