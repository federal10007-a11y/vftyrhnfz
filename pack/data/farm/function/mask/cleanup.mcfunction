execute as @a[scores={disguise=1..}] run function farm:mask/reset
tag @e[tag=herd] add farm_vanish
tag @e[tag=herd] remove herd
tag @e[tag=farm_vanish] remove suspect
