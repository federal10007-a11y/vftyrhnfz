function farm:mask/reset
tag @s remove suspect
attribute @s minecraft:generic.scale modifier add farm:night 0.55 add_value
scoreboard players set @s hpmax 8
scoreboard players operation @s hpmax *= @s food
scoreboard players operation @s hpmax /= #max farm
scoreboard players add @s hpmax 12
scoreboard players operation @s lives = @s hpmax
scoreboard players set @s bite 0
scoreboard players set @s eat 0
scoreboard players set @s morph 0
particle reverse_portal ~ ~1 ~ 0.6 1 0.6 0.1 90
playsound entity.ravager.roar master @a ~ ~ ~ 0.6 0.7
tellraw @s [{"text":"Сытость ","color":"gold"},{"score":{"name":"@s","objective":"food"}}," • здоровье ",{"score":{"name":"@s","objective":"hpmax"}}]
