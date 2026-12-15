execute as @a[tag=farmer] at @s if block ~ ~-1 ~ gold_block run function farm:light
execute if score #lit farm matches 3 run scoreboard players set #reason farm 4
