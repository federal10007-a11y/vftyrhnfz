scoreboard players enable @a[tag=farmer] farm_job
scoreboard players enable @a[tag=farmer] farm_buy
function farm:feed/tick
scoreboard players remove @a[scores={exposed=1..}] exposed 1
execute as @a[tag=beast,tag=revealed,scores={exposed=0}] run function farm:turn/escape
execute if score #mode farm matches 2 if score #solo farm matches 1 run function farm:turn/training
scoreboard players set #ready farm 1
execute as @a[tag=beast] unless score @s food >= #max farm run scoreboard players set #ready farm 0
execute unless score #mode farm matches 3 if score #ready farm matches 0 run tellraw @a[tag=beast,scores={awaken=1..}] {"text":"Для превращения всем монстрам нужна полная сытость","color":"yellow"}
execute if score #clock farm matches ..0 run scoreboard players set #reason farm 1
execute if score #ready farm matches 1 if entity @a[tag=beast,scores={awaken=1..}] run scoreboard players set #reason farm 2
execute if entity @a[tag=beast] unless entity @a[tag=beast,tag=!revealed] run scoreboard players set #reason farm 3
execute if score #mode farm matches 3 if score #solo farm matches 1 if entity @a[tag=beast,scores={awaken=1..}] run scoreboard players set #reason farm 4
scoreboard players set @a awaken 0
scoreboard players enable @a[tag=beast] awaken
execute if score #reason farm matches 1.. run function farm:night
