execute if score #mode farm matches 3 run title @a actionbar {"text":"Монстр • тренировка 7 минут","color":"gold"}
scoreboard players add #hold farm 1
execute if score #mode farm matches 1 run title @a actionbar {"text":"Обычная партия • постой на площадке 2 секунды","color":"green"}
execute if score #mode farm matches 2 run title @a actionbar {"text":"Быстрая партия • постой на площадке 2 секунды","color":"aqua"}
execute if score #hold farm matches 40.. run function farm:start
