# MythicBotany CraftTweaker 1.12 example.
# Copy this file to the CraftTweaker scripts directory after installing CT.

# World Tree branch: one input, one output, mana.
mods.mythicbotany.addYggdrasilBranchRecipe(
    <minecraft:stick>,
    <minecraft:diamond>,
    6000
);

# Remove branch recipes by output, input, exact input/output, or all:
# mods.mythicbotany.removeYggdrasilBranchRecipesByOutput(<minecraft:diamond>);
# mods.mythicbotany.removeYggdrasilBranchRecipesByInput(<minecraft:stick>);
# mods.mythicbotany.removeYggdrasilBranchRecipeByInputAndOutput(
#     <minecraft:stick>, <minecraft:diamond>);
# mods.mythicbotany.removeAllYggdrasilBranchRecipes();

# Mana infuser: one to sixteen item inputs, one output, mana.
mods.mythicbotany.addManaInfuserRecipe(
    [<minecraft:iron_ingot>, <minecraft:gold_ingot>,
     <minecraft:redstone>, <minecraft:lapis_block>],
    <minecraft:diamond>,
    10000
);

# Remove infuser recipes by output, any matching ingredient, exact ingredient
# list (order-independent), or exact ingredient list plus output:
# mods.mythicbotany.removeManaInfuserRecipesByOutput(<minecraft:diamond>);
# mods.mythicbotany.removeManaInfuserRecipesByInput(<minecraft:redstone>);
# mods.mythicbotany.removeManaInfuserRecipesByInputs(
#     [<minecraft:iron_ingot>, <minecraft:gold_ingot>,
#      <minecraft:redstone>, <minecraft:lapis_block>]);
# mods.mythicbotany.removeManaInfuserRecipesByInputsAndOutput(
#     [<minecraft:iron_ingot>, <minecraft:gold_ingot>,
#      <minecraft:redstone>, <minecraft:lapis_block>], <minecraft:diamond>);
# mods.mythicbotany.removeAllManaInfuserRecipes();

# Rune ritual: center, extra item/entity inputs, output, positioned runes.
# Item inputs use CT brackets; entity inputs are written by registry name.
# CT 1.12 cannot pass tuple literals or nested any[] values to Java. Write
# each rune position as a flat x, z, item triple instead.
mods.mythicbotany.addRuneRitual(
    <minecraft:stone>,
    [<minecraft:stone:1>, mods.mythicbotany.entity("minecraft:zombie")],
    <minecraft:stone:1>,
    [1, 1, <botania:rune>,
     1, 0, <mythicbotany:helheim_rune>],
    5000,
    200
);

# Remove rituals by any matching output, any item/entity input, center plus
# output, the complete center/extra-input/output selection, or all:
# mods.mythicbotany.removeRuneRitualsByOutput(<minecraft:stone:1>);
# mods.mythicbotany.removeRuneRitualsByInput(<minecraft:stone>);
# mods.mythicbotany.removeRuneRitualsByEntityInput("minecraft:zombie");
# mods.mythicbotany.removeRuneRitualsByInputAndOutput(
#     <minecraft:stone>, <minecraft:stone:1>);
# mods.mythicbotany.removeRuneRitualsByInputsAndOutput(
#     <minecraft:stone>,
#     [<minecraft:stone:1>, mods.mythicbotany.entity("minecraft:zombie")],
#     <minecraft:stone:1>);
# mods.mythicbotany.removeAllRuneRituals();

# The four-argument form uses 0 mana and 200 ticks:
# mods.mythicbotany.addRuneRitual(<minecraft:stone>, [], <minecraft:diamond>, []);
