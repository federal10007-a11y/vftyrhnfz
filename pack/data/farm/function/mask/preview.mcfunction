tag @s add trying
scoreboard players add @s disguise 1
execute if score @s disguise matches 5.. run scoreboard players set @s disguise 0
function farm:mask/apply
execute if score @s disguise matches 0 run tellraw @s {"text":"Обычный облик","color":"aqua"}
playsound block.amethyst_block.chime master @s ~ ~ ~ 1 1.4
