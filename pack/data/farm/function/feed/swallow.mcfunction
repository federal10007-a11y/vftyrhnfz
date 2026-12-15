tag @e[tag=chosen] remove suspect
execute at @e[tag=chosen,limit=1] run summon marker ~ ~ ~ {Tags:["crumb","fresh"]}
scoreboard players set @e[tag=fresh] trail 400
tag @e[tag=fresh] remove fresh
execute at @e[tag=chosen] run particle poof ~ ~0.5 ~ 0.25 0.25 0.25 0.04 14
playsound entity.player.burp master @a[distance=..10] ~ ~ ~ 0.5 0.7
tag @e[tag=chosen] remove herd
tp @e[tag=chosen] 0 -80 0
kill @e[tag=chosen]
scoreboard players add @s food 1
scoreboard players set @s rest 241
scoreboard players set @s notice 0
