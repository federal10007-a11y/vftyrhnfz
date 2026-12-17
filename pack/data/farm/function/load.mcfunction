scoreboard objectives add rope dummy
scoreboard objectives add medkit dummy
scoreboard objectives add healing dummy
scoreboard objectives add knots dummy
scoreboard objectives add untie dummy
scoreboard objectives add shooter dummy
scoreboard objectives add escape dummy
scoreboard objectives add dazed dummy
scoreboard objectives add lockX dummy
scoreboard objectives add lockY dummy
scoreboard objectives add lockZ dummy
scoreboard objectives add loaded dummy
scoreboard objectives add refill dummy
scoreboard objectives add cover dummy
scoreboard objectives add hiding dummy
scoreboard objectives add hidecd dummy
scoreboard objectives add outside dummy
scoreboard objectives add spot dummy
scoreboard objectives add coverkey trigger
scoreboard objectives add farm_job trigger
scoreboard objectives add claw dummy
scoreboard objectives add note dummy
scoreboard objectives add noted dummy
scoreboard objectives add breed dummy
scoreboard objectives add skillcd dummy
scoreboard objectives add growcd dummy
scoreboard objectives add hidden dummy
scoreboard objectives add hay dummy
scoreboard objectives add meals dummy
scoreboard objectives add dye dummy
scoreboard objectives add painted dummy
scoreboard objectives add feast dummy
scoreboard objectives add pick trigger
scoreboard objectives add wish dummy
scoreboard objectives add power trigger
scoreboard objectives add lifetime dummy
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
