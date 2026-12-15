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
fill -7 67 36 -5 67 38 orange_concrete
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
gamerule mobGriefing false
gamerule doFireTick false
gamerule doImmediateRespawn true
gamerule fallDamage false
gamerule spawnRadius 0
gamerule sendCommandFeedback false
gamerule showDeathMessages false
gamerule announceAdvancements false
difficulty normal
setworldspawn 0 68 37 180
forceload add -34 -23 34 41
weather clear
scoreboard players set #second farm 20
scoreboard players add #id farm 1
scoreboard objectives add safe dummy
scoreboard objectives add stunned dummy
gamerule naturalRegeneration false
function farm:lobby
