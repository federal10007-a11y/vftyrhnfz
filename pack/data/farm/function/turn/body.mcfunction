function farm:mask/reset
tag @s remove suspect
attribute @s minecraft:generic.scale modifier add farm:night 0.55 add_value
scoreboard players set @s hpmax 8
execute if score @s breed matches 4 run scoreboard players set @s hpmax 10
scoreboard players operation @s hpmax *= @s food
scoreboard players operation @s hpmax /= #max farm
scoreboard players add @s hpmax 12
execute if score @s breed matches 3 run scoreboard players remove @s hpmax 2
execute if score @s breed matches 4 run scoreboard players add @s hpmax 6
execute if score @s breed matches 1 run attribute @s minecraft:generic.scale modifier add farm:form_1 0 add_value
execute if score @s breed matches 2 run attribute @s minecraft:generic.scale modifier add farm:form_2 0 add_value
execute if score @s breed matches 3 run attribute @s minecraft:generic.scale modifier add farm:form_3 0 add_value
execute if score @s breed matches 4 run attribute @s minecraft:generic.scale modifier add farm:form_4 0 add_value
execute if score @s breed matches 5 run attribute @s minecraft:generic.scale modifier add farm:form_5 0 add_value
execute if score @s breed matches 2 run attribute @s minecraft:generic.movement_speed modifier add farm:breed -0.10 add_multiplied_total
execute if score @s breed matches 3 run attribute @s minecraft:generic.movement_speed modifier add farm:breed 0.15 add_multiplied_total
execute if score @s breed matches 4 run attribute @s minecraft:generic.movement_speed modifier add farm:breed -0.20 add_multiplied_total
scoreboard players operation @s lives = @s hpmax
scoreboard players set @s bite 0
scoreboard players set @s eat 0
scoreboard players set @s morph 0
playsound entity.ravager.roar master @a ~ ~ ~ 0.6 0.7
tellraw @s [{"text":"Сытость ","color":"gold"},{"score":{"name":"@s","objective":"food"}}," • здоровье ",{"score":{"name":"@s","objective":"hpmax"}}]
