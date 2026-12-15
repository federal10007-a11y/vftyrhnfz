scoreboard players remove #clock farm 1
scoreboard players operation #sec farm = #clock farm
scoreboard players add #sec farm 19
scoreboard players operation #sec farm /= #second farm
execute if score #phase farm matches 1 run function farm:day
execute if score #phase farm matches 2 run function farm:hunt
execute if score #mode farm matches 3 run return run function farm:turn/goal
scoreboard players set #result farm 0
execute unless entity @a[tag=farmer] run scoreboard players set #result farm 2
execute unless entity @e[tag=beast] if score #solo farm matches 0 run scoreboard players add #result farm 1
execute if score #solo farm matches 1 if score #phase farm matches 2 unless entity @e[tag=practice] run scoreboard players add #result farm 1
execute if score #result farm matches 0 if score #clock farm matches ..0 run scoreboard players set #result farm 1
execute if score #result farm matches 1.. run function farm:finish
