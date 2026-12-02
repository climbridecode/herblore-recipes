# Herblore Recipes
Display tooltips on Herblore ingredients and potions.  
I was collecting herbs on my low level ironman and had no idea what I could do with them as I was collecting them.  
So I wrote this plugin to help me plan what potions I want to make as well as which herbs I want to pick up to save precious inventory space.

It works in your inventory, bank (including placeholders), seed vault, and group storage. Standard potions, barbarian mixes, swamp tars, Sailing potions, and Mastering Mixology pastes are all covered.

## Tooltip too large? Enable it with a keybind
If tooltips get in your way, turn on `Use Tooltip Keybind` and set `Show Tooltip Keybind` in the plugin settings. Once that's on, the tooltip only shows while you hover over an item and hold your chosen key. You can also trim what appears in each line under [Config](#config).

## Plugin in action
Hover over a finished potion to see its recipe. If it's also a base for other potions (divine potions, super combat, barbarian mixes), those show up under `Base for:` no matter the dosage.  
![Potion Recipe and Complex Bases](images/potion-and-complex-bases.png "Potion Recipe and Complex Bases")  

Primary ingredients list every potion they make, along with their Mastering Mixology paste.  
![Primary Ingredient and Mixology Paste](images/primary-and-paste.png "Primary Ingredient and Mixology Paste")  

Tooltip on an unfinished potion.  
![Unfinished Potion](https://i.imgur.com/9wAE2gw.png "Unfinished Potion")  

Secondary ingredients show every potion they pair with.  
![Secondary Ingredient](images/secondary-ingredient.png "Secondary Ingredient")  

When a potion doesn't use a regular vial of water, its base shows up in brackets (vial of blood, coconut milk, or another potion).  
![Potion Base](images/potion-base.png "Potion Base")  

If an ingredient is both a primary and a secondary for different potions, it will reflect that.  
![Primary And Secondary](images/primary-and-secondary.png "Primary and Secondary")  

Also shows up on Grimy herbs!  
![Grimy](images/grimy-herb.png "Grimy")  

And seeds!  
![Seeds](https://i.imgur.com/uz6xISY.png "Seeds")  
Feature added thanks to this [raised issue](https://github.com/skiclimbcode/herblore-recipes/issues/3).

Mastering Mixology pastes work both ways. Clean herbs, grimy herbs, and seeds show which paste they grind into, and hovering over a paste lists the herbs that make it.

## Config
You can turn individual item types, interfaces, and tooltip lines on or off in the plugin settings. That includes hiding primary or secondary ingredients, Herblore levels, potion bases, or Mixology pastes on herbs, as well as expanding Imp Repellent to list every flower instead of `Various flowers...`.

![Config](images/config.png "Config")  
Keybind feature added thanks to this [raised issue](https://github.com/skiclimbcode/herblore-recipes/issues/11).

## Things to know
- Turning off `Show Tooltip on Potions (Recipes)` still leaves `Base for:` tooltips on potions that go into other potions. Turn off `Show Tooltip on Complex Bases` too if you want those gone.
- Keybind changes take effect once you click back into the game window.

## Issues
If you have issues with this plugin, please let me know [here](https://github.com/climbridecode/herblore-recipes/issues/new).

## Support
If you find this plugin useful and want to buy me a coffee, you can do that [here](https://buymeacoffee.com/climbridecode).  
Thanks!
