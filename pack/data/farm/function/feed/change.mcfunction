execute if score @s growcd matches 1.. run return 0
execute unless score @s breed matches 1 unless score @s food matches 4.. run return run function farm:feed/poor
execute unless score @s breed matches 1 run scoreboard players remove @s food 4
execute if score @s breed matches 1 run scoreboard players set @s growcd 600
execute if score @s painted matches 1.. unless entity @s[tag=revealed] run effect clear @s glowing
scoreboard players set @s painted 0
scoreboard players add @s disguise 1
execute if score @s disguise matches 5.. run scoreboard players set @s disguise 1
function farm:mask/apply
playsound block.amethyst_block.chime master @s ~ ~ ~ 0.8 1.4
scoreboard players set @s notice 0
