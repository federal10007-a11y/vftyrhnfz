execute if score #zone farm matches 0 run title @a times 4 27 7
execute if score #zone farm matches 0 run title @a subtitle {"text":"За кольцом теряешь здоровье. Держись внутри!","color":"yellow"}
execute if score #zone farm matches 0 run title @a title {"text":"На площадь!","color":"gold"}
execute if score #zone farm matches 0 as @a at @s run playsound block.bell.use master @s ~ ~ ~ 1 0.8
scoreboard players set #width farm 114
scoreboard players operation #zone farm = #clock farm
scoreboard players remove #zone farm 100
execute if score #zone farm matches ..0 run scoreboard players set #zone farm 0
scoreboard players operation #zone farm *= #width farm
scoreboard players operation #zone farm /= #closing farm
scoreboard players add #zone farm 18
