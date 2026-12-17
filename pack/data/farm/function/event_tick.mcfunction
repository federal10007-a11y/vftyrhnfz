execute if score #eventstate farm matches 3 run return 0
execute if score #eventstate farm matches ..1 if score #clock farm <= #end farm run return 0
execute if score #eventstate farm matches 0 if score #clock farm <= #warn farm run scoreboard players set #eventstate farm 1
execute if score #eventstate farm matches 1 if score #clock farm <= #due farm run function farm:event_begin
execute unless score #eventstate farm matches 2 run return 0
execute if score #clock farm <= #end farm run return run function farm:event_end
execute if score #event farm matches 3 run scoreboard players remove @a[tag=beast,scores={skillcd=2..}] skillcd 1
execute if score #event farm matches 3 run scoreboard players remove @a[tag=farmer,scores={cooldown=2..}] cooldown 1
