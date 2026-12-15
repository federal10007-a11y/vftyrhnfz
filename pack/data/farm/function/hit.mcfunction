scoreboard players remove @s lives 8
tag @s add repelled
execute if score @s lives matches 1.. if entity @s[z=-22,dz=21,x=-34,dx=68,y=63,dy=12] run return run tp @s 0.5 64 16.5 180 0
execute if score @s lives matches 1.. run tp @s 0.5 64 -9.5 0 0
execute if score @s lives matches ..0 if entity @s[type=player] run function farm:observe
execute if score @s lives matches ..0 if entity @s[tag=practice] run tag @s remove beast
execute if score @s lives matches ..0 if entity @s[tag=practice] run kill @s
