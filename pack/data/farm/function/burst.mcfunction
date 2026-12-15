scoreboard players remove @s flash 1
scoreboard players set @s cooldown 60
particle flash ~ ~1 ~ 0 0 0 0 1
playsound entity.firework_rocket.blast master @a ~ ~ ~ 1 1
execute as @e[tag=beast,distance=..5,sort=nearest,limit=1] run function farm:hit
