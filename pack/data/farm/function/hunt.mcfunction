scoreboard players remove @a[scores={cooldown=1..}] cooldown 1
execute as @a[tag=farmer,scores={flash=1..,cooldown=0}] at @s if predicate farm:crouch if entity @e[tag=beast,distance=..5] run function farm:burst
execute as @a[tag=farmer] at @s if entity @e[tag=beast,distance=..1.7,tag=!repelled] run function farm:caught
tag @e[tag=repelled] remove repelled
execute as @a[tag=beast] run title @s actionbar [{"text":"☾ До рассвета  ","color":"light_purple"},{"score":{"name":"#sec","objective":"farm"}},{"text":" с    •    ♥  ","color":"red"},{"score":{"name":"@s","objective":"lives"}},"/",{"score":{"name":"@s","objective":"hpmax"}}]
execute as @a[tag=farmer] run title @s actionbar [{"text":"☾ До рассвета  ","color":"light_purple"},{"score":{"name":"#sec","objective":"farm"}},{"text":" с    •    Shift вблизи  ✦ ","color":"aqua"},{"score":{"name":"@s","objective":"flash"}}]
title @a[tag=farmer,scores={cooldown=1..,flash=1..}] actionbar {"text":"Вспышка перезаряжается…","color":"yellow"}
execute if score #clock farm matches 400 run effect give @a[tag=farmer] glowing 20 0 true
execute if score #clock farm matches 400 run tellraw @a {"text":"Последние 20 секунд! Фермеры светятся.","color":"gold"}
execute if score #mode farm matches 3 run title @a actionbar [{"text":"Коснись чучела на юге • ♥ ","color":"gold"},{"score":{"name":"@s","objective":"lives"}},"/",{"score":{"name":"@s","objective":"hpmax"}}," • ",{"score":{"name":"#sec","objective":"farm"}}," с"]
