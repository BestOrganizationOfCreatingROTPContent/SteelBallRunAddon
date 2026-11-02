gecko horse model.bbmodel:
    A Blockbench project for horse clothes. Open it in the GeckoLib Animated Model format (from the GeckoLib Animation Utils plugin).
    Model your clothes in these groups, they follow the horse's parts and decide which clothes slot shows them:
        head_parts - head slot
        body - chest slot
        body/saddle - chest slot, shown only while the horse has a saddle on
        left_front_leg, right_front_leg, left_hind_leg, right_hind_leg - legs slot
    Keep the group names and don't add new top level groups, they won't be rendered.
    vanilla_horse is the real horse to model around (locked), the clothes are never rendered from it. horse_coat.png is its texture and has the vanilla horse layout, use it as a base for a new coat.

horse_clothes_example.jar:
    A data pack + resource pack with one working horse clothes set, packed together as a single .jar mod. You can unpack it like a .zip archive and use it as a template.
    - data/<namespace>/ripples_clothes: the clothes set and its character. "name_jp" in the character file is an optional japanese name.
    - data/ripples_balls/tags/ripples_clothes/clothes/horse.json: add your clothes set here, this makes them horse clothes (head, chest and legs pieces).
    - assets/<namespace>: with "asset_id": "<namespace>:horse/<name>" in the clothes set the files are
        geo_rotp/misc/horse/<name>.geo.json - model exported from the Blockbench project (NOT geo_rotp/clothes, that folder is for human models)
        textures/clothes/horse/<name>.png - clothes texture
        textures/clothes/horse/<character>_coat.png - coat, a horse named after the character gets it (english name in any case, or the exact "name_jp"). A character with an "asset_id" in the chest piece must have this file
        items, models/item, textures/item, lang - item icons and names
    If you keep it packed as the .jar file, DO NOT FORGET to edit the neoforge.mods.toml file in the META-INF directory and change the modId there. Rename the "horse_clothes_template" directories and ids to your modId as well.
    Also, "jojo_ripples" is the main mod's namespace and "ripples_balls" is SBRAddon's namespace, so you might want to rename the directories with this name to something else of your choice, preferrably your modId.