gecko horse model.bbmodel, gecko camel model.bbmodel, gecko pig model.bbmodel:
    A Blockbench projects for mount clothes. Open them in the GeckoLib Animated Model format (from the GeckoLib Animation Utils plugin). Mules use the horse project, the skeleton is the same.
    Model your clothes in these groups, they follow the mount's parts and decide which clothes slot shows them:
        head_parts (horse, mule) / head (camel, pig) - head slot
        body - chest slot
        body/saddle - chest slot, shown only while the mount has a saddle on
        left_front_leg, right_front_leg, left_hind_leg, right_hind_leg - legs slot
    The pig's body is rotated 90 degrees like for vanilla match
    Keep the group names and don't add new top level groups, they won't be rendered.
    vanilla_horse / vanilla_camel / vanilla_pig is the real mount to model around (locked), the clothes are never rendered from it. mount_coat.png is its texture and has the vanilla mount layout, use it as a base for a new coat.

horse_clothes_example.jar:
    A data pack + resource pack with one working clothes set per mount (horse, mule, camel, pig), packed together as a single .jar mod. You can unpack it like a .zip archive and use it as a template.
    - data/<namespace>/ripples_clothes: the clothes sets and their charracters. "name_jp" in the character file is an optional japanese name.
    - data/ripples_balls/tags/ripples_clothes/clothes/<mount>.json (horse.json, mule.json, camel.json, pig.json): add your clothes set here, this makes them mount clothes (head, chest and legs pieces).
    - assets/<namespace>: with "asset_id": "<namespace>:<mount>/<name>" in the clothes set the files are
        geo_rotp/misc/<mount>/<name>.geo.json - model exported from the Blockbench project (NOT geo_rotp/clothes, that folder is for human models)
        textures/clothes/<mount>/<name>.png - clothes texture
        textures/clothes/<mount>/<character>_coat.png - coat, a mount named after the character gets it (english name in any case or the exact "name_jp"). Optional: without this file the set is just clothes and mount keeps its vanilla coat and the menu shows no character
        items, models/item, textures/item, lang - item icons and names
    If you keep it packed as the .jar file, DO NOT FORGET to edit the neoforge.mods.toml file in the META-INF directory and change the modId there. Rename the "horse_clothes_template" directories and ids to your modId as well.
    Also, "jojo_ripples" is the main mod's namespace and "ripples_balls" is SBRAddon's namespace, so you might want to rename the directories with this name to something else of your choice, preferrably your modId.