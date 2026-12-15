scoreboard players enable @a[tag=farmer] farm_buy
function farm:feed/tick
scoreboard players remove @a[scores={exposed=1..}] exposed 1
tag @a[scores={exposed=0}] remove revealed
execute as @a[tag=farmer,scores={inspect=1..}] at @s run function farm:turn/check
scoreboard players enable @a[tag=farmer] inspect
execute if score #mode farm matches 2 if score #solo farm matches 1 run function farm:turn/training
scoreboard players set #ready farm 1
execute as @a[tag=beast] unless score @s food >= #max farm run scoreboard players set #ready farm 0
execute if score #ready farm matches 0 run tellraw @a[tag=beast,scores={awaken=1..}] {"text":"Для превращения всем монстрам нужна полная сытость","color":"yellow"}
execute if score #clock farm matches ..0 run scoreboard players set #reason farm 1
execute if score #ready farm matches 1 if entity @a[tag=beast,scores={awaken=1..}] run scoreboard players set #reason farm 2
execute if entity @a[tag=beast] unless entity @a[tag=beast,tag=!revealed] run scoreboard players set #reason farm 3
scoreboard players set @a awaken 0
scoreboard players enable @a[tag=beast] awaken
execute if score #mode farm matches 3 as @a[tag=beast] at @s if block ~ ~-1 ~ red_concrete run scoreboard players set #reason farm 4
execute if score #reason farm matches 1.. run function farm:night
