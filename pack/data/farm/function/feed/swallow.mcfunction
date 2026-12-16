tag @e[tag=chosen] remove suspect
execute at @e[tag=chosen,limit=1] run summon marker ~ ~ ~ {Tags:["crumb","fresh"]}
scoreboard players set @e[tag=fresh] trail 400
tag @e[tag=fresh] remove fresh
tag @e[tag=chosen] remove herd
tag @e[tag=chosen] add farm_vanish
scoreboard players add @s food 1
scoreboard players set @s rest 241
scoreboard players set @s notice 0

scoreboard players add @s meals 1
execute if score @s meals matches 3.. if score @s breed matches 2 if score @s food < #max farm run scoreboard players add @s food 1
execute if score @s meals matches 3.. run scoreboard players set @s meals 0
