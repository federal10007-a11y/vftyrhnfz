execute if entity @s[tag=bound] run spectate
execute if entity @s[tag=bound] run gamemode adventure @s
tag @s remove bound
attribute @s minecraft:generic.movement_speed modifier remove farm:caught
attribute @s minecraft:generic.movement_speed modifier remove farm:run
scoreboard players set @s rope 0
scoreboard players set @s medkit 0
scoreboard players set @s healing 0
scoreboard players set @s knots 0
scoreboard players set @s untie 0
scoreboard players set @s shooter 0
scoreboard players set @s escape 0
scoreboard players set @s dazed 0
scoreboard players set @s lockX 0
scoreboard players set @s lockY 0
scoreboard players set @s lockZ 0
scoreboard players set @s loaded 0
scoreboard players set @s refill 0
execute if entity @s[tag=sheltered] run function farm:leave_cover
execute if score @s outside matches 1.. run effect clear @s glowing
scoreboard players set @s outside 0
scoreboard players set @s hidecd 0
scoreboard players set @s coverkey 0
scoreboard players set @s cover 0
scoreboard players set @s hiding 0
scoreboard players set @s spot 0
attribute @s minecraft:generic.movement_speed modifier remove farm:wind
scoreboard players set @s claw 0
scoreboard players set @s note 0
scoreboard players set @s noted 0
attribute @s minecraft:generic.scale modifier remove farm:night
attribute @s minecraft:generic.max_health modifier remove farm:vitality
tag @s remove suspect
tag @s remove revealed
scoreboard players set @s exposed 0
scoreboard players set @s awaken 0
scoreboard players set @s inspect 0
scoreboard players set @s hpmax 0
scoreboard players set @s lives 0
tag @s remove farm_hp
tag @s remove repelled
scoreboard players set @s safe 0
scoreboard players set @s stunned 0
scoreboard players set @s breed 0
scoreboard players set @s skillcd 0
scoreboard players set @s growcd 0
scoreboard players set @s hidden 0
scoreboard players set @s hay 0
scoreboard players set @s meals 0
scoreboard players set @s dye 0
scoreboard players set @s painted 0
scoreboard players set @s feast 0
attribute @s minecraft:generic.scale modifier remove farm:form_1
attribute @s minecraft:generic.scale modifier remove farm:form_2
attribute @s minecraft:generic.scale modifier remove farm:form_3
attribute @s minecraft:generic.scale modifier remove farm:form_4
attribute @s minecraft:generic.scale modifier remove farm:form_5
attribute @s minecraft:generic.scale modifier remove farm:veil
attribute @s minecraft:generic.scale modifier remove farm:hay
attribute @s minecraft:generic.movement_speed modifier remove farm:breed
scoreboard players set @s power 0
tag @s remove veiled
attribute @s minecraft:generic.scale modifier remove farm:farmer
clear @s minecraft:stick[minecraft:custom_model_data=604017]
scoreboard players set @s farm_job 0
