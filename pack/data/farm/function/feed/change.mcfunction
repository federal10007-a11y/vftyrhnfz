execute unless score @s food matches 4.. run return run function farm:feed/poor
scoreboard players remove @s food 4
scoreboard players add @s disguise 1
execute if score @s disguise matches 5.. run scoreboard players set @s disguise 1
function farm:mask/apply
playsound block.amethyst_block.chime master @s ~ ~ ~ 0.8 1.4
scoreboard players set @s notice 0
