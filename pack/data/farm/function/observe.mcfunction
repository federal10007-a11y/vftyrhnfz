function farm:turn/reset
tag @s remove farmer
tag @s remove beast
tag @s add waiting
gamemode spectator @s
tellraw @s {"text":"Режим наблюдения • В следующем раунде ты снова в игре.","color":"gray"}
