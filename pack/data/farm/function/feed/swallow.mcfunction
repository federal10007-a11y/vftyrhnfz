tag @e[tag=chosen] remove suspect
execute at @e[tag=chosen,limit=1] run summon marker ~ ~ ~ {Tags:["crumb","fresh"]}
scoreboard players set @e[tag=fresh] trail 400
tag @e[tag=fresh] remove fresh
tag @e[tag=chosen] remove herd
tag @e[tag=chosen] add farm_vanish
scoreboard players add @s food 1
scoreboard players set @s rest 241
scoreboard players set @s notice 0
