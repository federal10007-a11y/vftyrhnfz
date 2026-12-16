execute if score #warmup farm matches 1.. run return run title @a actionbar {"text":"Готовим ферму…","color":"gold"}
execute if entity @a unless block -6 67 97 orange_concrete run fill -7 67 96 -5 67 98 orange_concrete
execute store result score #online farm if entity @a
execute unless entity @e[tag=farm_gallery] run function farm:gallery
execute unless entity @e[tag=board] run function farm:signs
scoreboard players set #pad farm 0
execute as @a at @s if block ~ ~-1 ~ lime_concrete run scoreboard players set #pad farm 1
execute as @a at @s if block ~ ~-1 ~ light_blue_concrete run scoreboard players set #pad farm 2
execute if score #online farm matches 1 as @a at @s if block ~ ~-1 ~ orange_concrete run scoreboard players set #pad farm 3
execute unless score #pad farm = #mode farm run scoreboard players set #hold farm 0
scoreboard players operation #mode farm = #pad farm
execute if score #mode farm matches 0 run title @a actionbar [{"text":"Оранжевый слева • монстр соло  |  Зелёный • 2–7","color":"green"},{"text":"     Голубой • быстрый тест, 1–7","color":"aqua"}]
execute if score #mode farm matches 1 if score #online farm matches ..1 run title @a actionbar {"text":"Нужно 2–7 игроков. Для пробы встань на голубую площадку.","color":"yellow"}
execute if score #mode farm matches 1 unless score #online farm matches 2..7 run scoreboard players set #hold farm 0
execute if score #online farm matches 8.. run scoreboard players set #hold farm 0
execute if score #online farm matches 8.. run title @a actionbar {"text":"Максимум 7 игроков","color":"red"}
execute if score #online farm matches 2..7 if score #mode farm matches 1 run function farm:hold
execute if score #online farm matches 1..7 if score #mode farm matches 2 run function farm:hold
execute if score #mode farm matches 3 run function farm:hold
execute as @a at @s unless block ~ ~-1 ~ purple_concrete run tag @s remove trying
execute as @a[tag=!trying] at @s if block ~ ~-1 ~ purple_concrete run function farm:mask/preview
execute if score #mode farm matches 0 run title @a[tag=trying] actionbar {"text":"F5 — вид со стороны  •  Сойди и вернись для смены облика","color":"light_purple"}
