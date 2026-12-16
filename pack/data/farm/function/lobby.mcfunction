kill @e[tag=illusion]
kill @e[tag=scarecrow]
execute as @a run function farm:turn/reset
scoreboard players set #phase farm 0
scoreboard players set #hold farm 0
scoreboard players set #mode farm 0
scoreboard players set #result farm 0
time set 1000
kill @e[tag=practice]
function farm:mask/cleanup
function farm:lamps_off
execute as @a run function farm:welcome

function farm:feed/stop
fill -7 67 96 -5 67 98 orange_concrete
