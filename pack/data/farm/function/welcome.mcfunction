function farm:turn/reset
function farm:feed/reset
scoreboard players operation @s round_id = #id farm
scoreboard players set @s exited 0
tag @s remove farmer
tag @s remove beast
tag @s remove waiting
function farm:mask/reset
team join valley @s
effect clear @s
spectate
gamemode adventure @s
effect give @s saturation infinite 1 true
effect give @s resistance infinite 5 true
tp @s 0.5 68 97.5 180 0
title @s times 5 45 10
execute if score #phase farm matches 0 run title @s subtitle {"text":"Встань на цветную площадку для старта","color":"yellow"}
execute if score #phase farm matches 0 run title @s title {"text":"Чужой на ферме","color":"gold","bold":true}
execute unless score #phase farm matches 0 run function farm:observe
effect give @s instant_health 1 5 true
