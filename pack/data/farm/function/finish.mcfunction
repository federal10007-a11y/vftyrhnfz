kill @e[tag=farm_knot]
kill @e[tag=illusion]
kill @e[tag=scarecrow]
execute as @a run function farm:turn/reset
function farm:feed/stop
scoreboard players set #phase farm 3
scoreboard players set #pause farm 120
time set 0
kill @e[tag=practice]
function farm:mask/cleanup
title @a times 5 85 10
title @a subtitle {"text":"Через 6 секунд — снова в лобби","color":"yellow"}
execute if score #result farm matches 1 run title @a title {"text":"Фермеры победили","color":"green"}
execute if score #result farm matches 2 run title @a title {"text":"Монстры победили","color":"red"}
execute if score #result farm matches 3 run title @a title {"text":"Ничья","color":"gold"}
execute as @a at @s run playsound ui.toast.challenge_complete master @s ~ ~ ~ 0.5 1

execute if score #mode farm matches 3 if score #result farm matches 2 run title @a title {"text":"Чучело поймано! Победа","color":"gold"}
