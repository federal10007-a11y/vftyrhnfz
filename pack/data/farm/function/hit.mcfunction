scoreboard players remove @s lives 8
tag @s add repelled
scoreboard players set @s stunned 40
execute if score @s lives matches 1.. run effect give @s slowness 2 4 true
execute if score @s lives matches ..0 if entity @s[type=player] run function farm:observe
execute if score @s lives matches ..0 if entity @s[tag=practice] run tag @s remove beast
execute if score @s lives matches ..0 if entity @s[tag=practice] run kill @s
