scoreboard players remove @a[scores={safe=1..}] safe 1
scoreboard players remove @e[tag=repelled,scores={stunned=1..}] stunned 1
tag @e[tag=repelled,scores={stunned=0}] remove repelled
scoreboard players remove @a[scores={cooldown=1..}] cooldown 1
execute as @a[tag=farmer,scores={flash=1..,cooldown=0}] at @s if predicate farm:crouch if entity @e[tag=beast,distance=..5] run function farm:burst
execute as @a[tag=farmer,scores={safe=0}] at @s if entity @e[tag=beast,distance=..1.7,tag=!repelled] run function farm:caught
execute as @a[tag=beast] run title @s actionbar [{"text":"☾ До рассвета  ","color":"light_purple"},{"score":{"name":"#sec","objective":"farm"}},{"text":" с    •    ♥  ","color":"red"},{"score":{"name":"@s","objective":"lives"}},"/",{"score":{"name":"@s","objective":"hpmax"}}]
execute as @a[tag=farmer,scores={flash=1..}] run title @s actionbar ["☾ ",{"score":{"name":"#sec","objective":"farm"}}," с   ",{"text":"♥ ","color":"red"},{"score":{"name":"@s","objective":"lives"}},"/20   Shift • вспышка  ",{"score":{"name":"@s","objective":"flash"}},"/3"]
execute as @a[tag=farmer,scores={cooldown=1..,flash=1..}] run title @s actionbar ["☾ ",{"score":{"name":"#sec","objective":"farm"}}," с   ♥ ",{"score":{"name":"@s","objective":"lives"}},"/20   Вспышка заряжается • ",{"score":{"name":"@s","objective":"flash"}},"/3"]
execute as @a[tag=farmer,scores={flash=0}] run title @s actionbar ["☾ ",{"score":{"name":"#sec","objective":"farm"}}," с   ♥ ",{"score":{"name":"@s","objective":"lives"}},"/20   Вспышек нет • беги!"]
execute if score #clock farm matches 400 run effect give @a[tag=farmer] glowing 20 0 true
execute if score #clock farm matches 400 run tellraw @a {"text":"Последние 20 секунд! Фермеры светятся.","color":"gold"}
execute if score #mode farm matches 3 run title @a actionbar [{"text":"Коснись чучела на юге • ♥ ","color":"gold"},{"score":{"name":"@s","objective":"lives"}},"/",{"score":{"name":"@s","objective":"hpmax"}}," • ",{"score":{"name":"#sec","objective":"farm"}}," с"]
