scoreboard players operation #owner claim = @s claim
execute as @e[tag=herd,distance=..2.5] if score @s claim = #owner claim run tag @s add chosen
execute unless entity @e[tag=chosen] run return run function farm:feed/miss
tag @e[tag=chosen] add held
execute at @e[tag=chosen] run particle minecraft:reverse_portal ~ ~0.55 ~ 0.25 0.25 0.25 0.025 12
scoreboard players remove @s bite 1
execute if score @s bite matches 0 run function farm:feed/swallow
tag @e[tag=chosen] remove chosen
