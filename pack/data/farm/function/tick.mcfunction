execute if score #warmup farm matches 1.. run scoreboard players remove #warmup farm 1
execute as @a unless score @s round_id = #id farm run function farm:welcome
execute as @a[scores={exited=1..}] run function farm:welcome
execute if score #phase farm matches 0 if entity @a run function farm:pads
execute if score #phase farm matches 1..2 run function farm:play
execute if score #phase farm matches 3 run scoreboard players remove #pause farm 1
execute if score #phase farm matches 3 if score #pause farm matches ..0 run function farm:lobby

execute if score #phase farm matches 0 as @a[scores={pick=1..6}] run scoreboard players operation @s wish = @s pick
scoreboard players set @a pick 0
execute if score #phase farm matches 0 run scoreboard players enable @a pick
execute if score #phase farm matches 1..2 run scoreboard players enable @a power
execute if score #phase farm matches 1..2 run scoreboard players enable @a[tag=farmer] inspect
