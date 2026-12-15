tag @s add pressed
execute if entity @s[nbt={SelectedItemSlot:1}] run scoreboard players set @s morph 1
execute if entity @s[nbt={SelectedItemSlot:0}] run scoreboard players set @s eat 1
