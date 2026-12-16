execute as @a[tag=beast,tag=veiled,distance=..1.7] run function farm:unveil
execute if score @s vest matches 1.. run return run function farm:vest
scoreboard players remove @s lives 7
scoreboard players set @s safe 40
playsound entity.player.hurt master @s ~ ~ ~ 0.8 1
execute if score @s lives matches 1.. run effect give @s speed 2 1 true
execute if score @s lives matches 1.. run return 1
title @s title {"text":"Пойман!","color":"red"}
function farm:observe
