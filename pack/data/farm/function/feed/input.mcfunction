execute if score @s rest matches 1.. run scoreboard players remove @s rest 1
execute if score @s notice matches 1.. run scoreboard players remove @s notice 1
execute unless predicate farm:crouch run tag @s remove pressed
execute if predicate farm:crouch unless entity @s[tag=pressed] run function farm:feed/key
execute if score @s bite matches 0 if score @s morph matches 1.. run function farm:feed/change
execute if score @s bite matches 0 unless score @s morph matches 1.. if score @s eat matches 1.. if score @s rest matches 0 run function farm:feed/start
scoreboard players set @s eat 0
scoreboard players set @s morph 0
scoreboard players enable @s eat
scoreboard players enable @s morph
scoreboard players operation @s waitsec = @s rest
scoreboard players add @s waitsec 19
scoreboard players operation @s waitsec /= #second farm
execute if score @s notice matches 0 run function farm:feed/hud
