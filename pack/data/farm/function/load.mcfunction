scoreboard objectives add farm_ui dummy
scoreboard objectives add coins dummy
scoreboard objectives add seat dummy
scoreboard objectives add boots dummy
scoreboard objectives add vest dummy
scoreboard objectives add farm_buy trigger
scoreboard objectives add awaken trigger
scoreboard objectives add inspect trigger
scoreboard objectives add exposed dummy
scoreboard objectives add hpmax dummy
scoreboard objectives add food dummy
scoreboard objectives add rest dummy
scoreboard objectives add bite dummy
scoreboard objectives add claim dummy
scoreboard objectives add trail dummy
scoreboard objectives add notice dummy
scoreboard objectives add waitsec dummy
scoreboard objectives add eat trigger
scoreboard objectives add morph trigger
fill -7 67 96 -5 67 98 orange_concrete
kill @e[tag=board]
scoreboard objectives add farm dummy
scoreboard objectives add round_id dummy
scoreboard objectives add cooldown dummy
scoreboard objectives add flash dummy
scoreboard objectives add lives dummy
scoreboard objectives add disguise dummy
scoreboard objectives add exited minecraft.custom:minecraft.leave_game
team add valley
team modify valley friendlyFire false
team modify valley nametagVisibility never
team modify valley collisionRule never
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule doMobSpawning false
gamerule doMobLoot false
gamerule doTileDrops false
gamerule mobGriefing false
gamerule doFireTick false
gamerule doImmediateRespawn true
gamerule fallDamage false
gamerule spawnRadius 0
gamerule sendCommandFeedback false
gamerule showDeathMessages false
gamerule announceAdvancements false
difficulty normal
setworldspawn 0 68 97 180
forceload add -104 -76 104 76
forceload add -13 84 13 104
weather clear
scoreboard players set #second farm 20
scoreboard players add #id farm 1
scoreboard objectives add safe dummy
scoreboard objectives add stunned dummy
gamerule naturalRegeneration false
scoreboard players set #warmup farm 80
function farm:lobby
