tag @s add revealed
scoreboard players set @s exposed 300
effect give @s glowing 15 0 true
tellraw @a {"text":"Монстр обнаружен! Если есть второй, найди его за 15 секунд.","color":"gold"}
