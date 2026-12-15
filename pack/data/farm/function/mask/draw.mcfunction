tag @e[tag=herd,sort=random,limit=1] add selected_animal
execute if entity @e[tag=selected_animal,type=sheep] run scoreboard players set @s disguise 1
execute if entity @e[tag=selected_animal,type=cow] run scoreboard players set @s disguise 2
execute if entity @e[tag=selected_animal,type=pig] run scoreboard players set @s disguise 3
execute if entity @e[tag=selected_animal,type=chicken] run scoreboard players set @s disguise 4
tp @s @e[tag=selected_animal,limit=1]
tag @e[tag=selected_animal] remove herd
tag @e[tag=selected_animal] add farm_vanish
tag @e[tag=selected_animal] remove selected_animal
function farm:mask/apply
