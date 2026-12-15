scoreboard players operation #owner claim = @s claim
execute as @e[tag=herd,distance=..2.5] if score @s claim = #owner claim run tag @s add chosen
execute unless entity @e[tag=chosen] run return run function farm:feed/miss
tag @e[tag=chosen] add held
scoreboard players remove @s bite 1
execute if score @s bite matches 0 run function farm:feed/swallow
tag @e[tag=chosen] remove chosen
