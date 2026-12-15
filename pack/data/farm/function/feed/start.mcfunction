execute if score @s food >= #max farm run return run function farm:feed/full
tag @e[tag=herd,distance=..2.5,sort=nearest,limit=1] add chosen
execute unless entity @e[tag=chosen] run return run function farm:feed/miss
execute if entity @e[tag=chosen,tag=held] run return run function farm:feed/miss
scoreboard players add #next claim 1
scoreboard players operation @s claim = #next claim
scoreboard players operation @e[tag=chosen] claim = #next claim
tag @e[tag=chosen] add held
tag @e[tag=chosen] remove chosen
scoreboard players set @s bite 10
scoreboard players set @s notice 10
title @s actionbar {"text":"Поглощение… Оставайся рядом","color":"gold"}
playsound entity.generic.eat master @a[distance=..10] ~ ~ ~ 0.55 0.8
