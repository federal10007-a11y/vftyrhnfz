scoreboard players remove @s lives 8
playsound block.amethyst_block.hit master @a ~ ~ ~ 1 .65
tag @s add repelled
scoreboard players set @s stunned 16
execute if score @s lives matches 1.. run effect give @s slowness 1 3 true
execute if score @s lives matches ..0 if entity @s[type=player] run function farm:observe
execute if score @s lives matches ..0 if entity @s[tag=practice] run tag @s remove beast
execute if score @s lives matches ..0 if entity @s[tag=practice] run kill @s
