scoreboard players set #eventstate farm 0
scoreboard players set #hundred farm 100
scoreboard players operation #due farm = #clock farm
scoreboard players operation #due farm *= #ratio farm
scoreboard players operation #due farm /= #hundred farm
scoreboard players operation #warn farm = #due farm
scoreboard players add #warn farm 100
scoreboard players operation #end farm = #due farm
scoreboard players remove #end farm 300
execute if score #phase farm matches 2 if score #end farm <= #third farm run scoreboard players operation #end farm = #third farm
