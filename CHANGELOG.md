# Antimatter changelog

## 0.6.0 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Video Settings open on a new page, Basic. It has the presets and the settings everybody knows, each explained in one plain sentence. Effects and GUI share one page now, and Advanced is the small button at the right end. The search says on which page a setting is.
- "Defaults for This Device" is gone, because the preset High FPS does the same with one click.
- New: three presets, High FPS, Best Graphics and Custom. High FPS is what you had so far. Best Graphics matches the refresh rate of your monitor and keeps your settings as high as possible while you play. Distant Land is your own choice: no preset switches it on or off or changes its settings. If it is on, Best Graphics counts what it costs. With Antimatter Cinema and Antimatter Vivid it chooses the quality of the pack as well. As soon as you change a setting of a preset yourself, Custom lights up and everything stays as you have it. A click on Custom brings back your own settings from before a preset.
- New loading screen in place of the red one with Mojang's logo: small signs fall like rain and write the Antimatter star square by square, over a thin bar that shows how far loading is. You see it with F3+T, when you change resource packs, and at a start that cannot show the title screen right away. Loading Screen on the page Effects & GUI brings Minecraft's back. If another mod changes the loading screen, that one stays.
- 26.4.1: a shader pack appears up to five seconds sooner when you join a world with shaders on, or switch them on before you have turned around.
- Chunks that arrive together are put in place over the next few frames instead of all in one, on 26.4.1 and 1.21.1.
- 26.4.1: the hitch when you open the creative inventory for the first time is about three times shorter, now also beside Fabric API.
- 26.4.1 on NeoForge: the game could stand still for good when several kinds of animals you had not seen before came into the picture at the same moment. All versions since 0.5.0 had this fault, it is repaired.
- 26.4.1: a little less work for the graphics card in every frame.
- Distant Land: no more holes in the ground after you lower the render distance.
- Distant Land: trees in the snow are white on top and dark at the sides, like the real ones. Before, snow and leaves were one pale green colour.
- Distant Land: steep cliffs far away show stone and earth like the real ones, ice spikes are blue, and snowy slopes have the shadow of their steps.
- 1.21.1: with VSync on, every frame begins at an even pace, right after the picture before it is on the screen. Before, as in Minecraft itself, two frames often began close together and the next one came late.
- 1.21.1 on NeoForge: when Antimatter asks you to remove mods it already replaces, it names all of them at once, also the add-ons that cannot run without Sodium. Before, some came up one after the other at the next starts.
- 1.21.1: water and lava at rest no longer make the game work out where they could flow. That made a lot of garbage in new land with water, and Java has to stop the game to clear it: on a test flight over such land it did so 40 percent less often.
- 1.21.1: leaving the game from a world no longer writes a line into the log that says the server is days behind.
- 1.21.1 on Fabric and without a mod loader: fixed a rare crash while new land with structures was made.
- 1.21.1 on Fabric and without a mod loader: structure files from older versions that the game has to upgrade are kept on disk, so it does not upgrade them again at every start. Until now this only worked on NeoForge.

## Antimatter Shaders 0.4.9 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.11 or newer. Tested with Antimatter 0.6.0.

- Antimatter Cinema and Antimatter Vivid: placed lamps give what they light their own colour. Soul torches shine blue, copper torches and copper lanterns green, redstone torches red, lava orange. Walls keep a colour out. Before, only the lamp in your hand did this.
- Antimatter Cinema and Antimatter Vivid: animals, monsters, villagers, minecarts, dropped items and chests cast real shadows on the usual quality level. Before, only the player did. When a lot is around, what looks largest from where you stand casts first.
- Antimatter Cinema and Antimatter Vivid: copper bulbs shine warm in every stage of rust, and cakes with a candle, glow lichen, ender chests, end portals and a few more have a colour of their own.
- Fast Rendering: snowy slopes and forests in Distant Land no longer flicker with shader packs. Snowy leaves nearby flicker less while you stand still.
- With Antimatter 0.6.0, the preset Best Graphics chooses the quality of Antimatter Cinema and Antimatter Vivid, so that the game keeps the refresh rate of your monitor.
- 1.21.1: a shader pack stays ready when you switch it off or change to another one, so switching back to it no longer stutters.
- 1.21.1: Antimatter Cinema and Antimatter Vivid are made ready while a world loads, so switching them on for the first time stutters less.
- 1.21.1: when you change the options of a pack, the old picture stays until the new one is ready. Before, the game went on without the pack for a while.
- 26.4.1: fixed a rare crash when a shader pack was switched on at the moment land with water was being built. Switching a pack on also no longer ends now and then with shaders turned off by an error.
- 26.4.1: the pack you have chosen is made ready while you are in the menus, also when shaders are off.
- 26.4.1: switching a pack on for the first time stutters less.

## 0.5.20 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- 1.21.1, with Antimatter Shaders 0.4.7 or newer: switching a shader pack on no longer freezes the game. The first time it stood still for more than ten seconds; now the old picture goes on until the pack is ready. A pack that was never used before can stutter for a few seconds.
- Distant Land stays when a shader pack is switched on or off. Before, every switch threw all of it away: it was read or computed again, and the search for the distance and detail this computer can have began anew. On graphics cards with room for it, switching back shows the land at once.
- F11 works from the first picture on while the game starts, also while mods load, and so does the fullscreen switch in the early Video Settings. Your own key for it counts. The game keeps what you chose, and the window comes back in its old size and place.
- 1.21.1 on NeoForge: a click on Quit Game right after the start is no longer lost.

## Antimatter Shaders 0.4.8 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.11 or newer. Native packs are tested with Antimatter 0.5.20.

- New: two shader packs come with Antimatter Shaders, Antimatter Cinema and Antimatter Vivid. They are in the list as soon as the mod is installed, there is nothing to download.
- New: native Antimatter packs. A pack that brings `shaders/antimatter.json` is read in Antimatter's own format, made for speed, on both Minecraft versions from the same files. Put it into the shaderpacks folder and choose it like any other pack. Packs for OptiFine and Iris work as before, and one can switch between the two kinds in the game.

## 0.5.19 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Distant Land is off until you turn it on, on every computer. Before, the first start turned it on by itself on most computers with a graphics card. Turned on, its distance, detail and speed start on Auto. If you have it on already it stays on; Defaults for This Device turns it off.

## 0.5.18 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Distant Land: hills keep their green. Before, a grassy hill turned brown where the real chunks end, because its sides were drawn as bare earth. Steep sides show more earth now, gentle ones less, as in the real land.
- Distant Land: snow shows what it lies on, earth in the plains and stone on mountains. Before, snowy mountains had brown sides.
- 1.21.1 on Fabric with Fabric API: Distant Land in the End shows islands nobody has been to again.

## 0.5.17 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- 1.21.1 on Fabric with Fabric API: with a shader pack, grass and leaves around you were drawn nearly black. That is repaired. The same mistake could switch Antimatter's chunk builder off with a pack, which cost speed; it stays on now.
- 1.21.1: after a teleport no piece of the ground is missing any more until you move. Minecraft itself has this fault.

## 0.5.16 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- 26.4.1 on Fabric: 0.5.15 crashed the game when a creative player opened the inventory next to Fabric API or other mods ("Creative mode tab has no page"). That is repaired. The tabs are only prepared ahead now where neither Fabric API nor another mod works on them.
- 26.4.1 on NeoForge: quitting while a shader pack is built, or in its first frames, no longer counts as a crash at the next start.

## 0.5.15 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- 26.4.1: the first inventory, the creative tabs and the first menus in a world open without a hitch. What they need is prepared beside the game once the land around you stands; a mistake had switched that off since 0.5.0. On a laptop with Intel graphics the longest frame at the first inventory is more than three times shorter, and the 1% low there is 90 percent higher.
- Screenshots and the picture of a new world in the world list are read from the graphics card beside the frames. On Intel graphics that was one long frame a moment after joining a new world.
- Leaving a world gives its memory back at once. Before, the last world stayed in memory in the menu.
- Distant Land: woods have their trees from the first moment, also where you have never been. Before, a biome you had not seen yet was drawn bare and stayed bare in that world. Worlds you already have are painted again in the background; what you have seen yourself stays as it is. Biomes of mods get their trees as soon as you have seen the biome once.
- Distant Land: woods in the snow have their trees. Before, the snow on a tree was taken for the ground, and those woods had hardly any.
- Distant Land: no more small holes to the sky under trees where the real chunks end.
- Distant Land: on slow computers the coarse land makes room for finished chunks after about two seconds at the latest, before it could take over ten.

## 0.5.14 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- 26.4.1, defaults for more frames: Texture Filtering and Improved Fog are off at the first start and after Defaults for This Device. On an RTX 4060 at 2560x1440 that gives 21 and 6 percent more frames, each measured by itself; they look the same in play. What you have set yourself stays.
- Benchmark: the report also says how often the graphics card was the limit, how long the game's own thread worked, what the long frames waited for, and which defaults you have changed. As before it is only sent when you click Send Result.
- Distant Land in superflat worlds: there is land beyond the render distance now, at the height of the world's layers and with its water. Before, these worlds had none.
- 1.21.1, Distant Land: no more band of sky between the last chunks and the far land. It came and went while you stood still, mostly where no water was in view.
- Your settings are safe when the disk is full, when the game is ended while it saves them, and when two games run in one folder. Before, each of these could empty the settings file.

## 0.5.13 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Fast Rendering, with Antimatter Shaders 0.4.4 or newer: three smaller sizes, 40, 33 and 25 percent.
- Defaults for more frames: the first start and Defaults for This Device never choose more than render distance 12 and simulation distance 10, and shorter distances than before on every class of computer. Distant Land keeps its own reach. What you have set yourself stays.
- 1.21.1: Fancy clouds leave out two thirds of their faces, the ones that other cloud faces always hide.

## 0.5.12 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Distant Land with shader packs that have clear water: no more light strip and brown band where the real sea floor ends. The far sea floor has the depth and the color of the real one.
- Distant Land: no more small holes of a few blocks beside single trees at the edge of a piece of land.
- Cape Physics: capes hang and move like cloth now. They follow every turn from the shoulders down, open in a jump and settle softly, and they stay clear of the body, the arms, the legs and armor.

## 0.5.11 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Menus: a button keeps its dark ground and its white words under the mouse. The corners outside are there at once, and inside a soft light opens from the middle and dissolves into small squares towards the edges.
- 26.4.1 with NeoForge on Linux: the menus answer to a click at once while the game loads. Before, a click could wait for two seconds.
- The picture that Copy Screenshot makes after a benchmark shows the new logo in its full brightness.

## Antimatter Shaders 0.4.7 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.11 or newer.

- 1.21.1: switching a shader pack on no longer freezes the game. The first switch could stand still for more than ten seconds. Now the game goes on with the picture it had until the pack is ready, and then changes over.
- 1.21.1: the pack you have chosen is made ready while you are in the menus, also when shaders are off. When you switch it on in the world for the first time, most of the work is done already. This needs Antimatter 0.5.20 or newer.
- 1.21.1: slimes, held blocks, enchanted items, rain and other things a pack has programs of their own for no longer stop the game in the picture that first shows them. This needs Antimatter 0.5.20 or newer.
- 26.4.1: the game no longer stands still for some seconds in the first picture of a large pack that is switched on for the first time.
- Fast Rendering: the packs of the Chocapic family, Super Duper Vanilla, Noble, Sildur's, Glimmer and others that calculate positions in their own way now take the movement of the smaller picture into account.
- Fast Rendering on Auto leaves MCVHSV2 at its full size, because its smear of colours was twice as wide.
- Known: on NVIDIA graphics cards the picture can still stutter for a few seconds when a pack is chosen in the middle of play and used for the first time.
- Known: 春 is up to 9 percent brighter by day with Fast Rendering on Auto.
- Known: on 1.21.1 Shrimple can show light stripes across the ground when it is chosen directly after Alpha Piscium. Choosing another pack and then Shrimple again, or starting the game again, helps.

## Antimatter Shaders 0.4.6 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.11 or newer.

- 1.21.1: geometry programs of a pack (.gsh) are used in every pack. 春 draws its land, and SoftVoxelsLite has its coloured lights.
- Fast Rendering: VanilleTix and Aurora Fantasy have their right colours, at every size. VanilleTix draws the smaller picture on Auto again.
- Fast Rendering: the brightness of Arc is closer to that of its full size.
- Fast Rendering: the reflection of a far shore no longer jumps from frame to frame in Photon.
- Fast Rendering: RenderPearl no longer has a false shadow on far grass.
- Fast Rendering on Auto leaves Ink Wash, VECTOR, Epoch, Back To Basics, exposa 5 and Alpha Piscium at their full size. Lines, film blur and blocks drawn in pixels were twice as coarse, the reflections of exposa 5 jumped, and Alpha Piscium was blurred and too dark in the shade.
- 1.21.1: Distant Land keeps its colours when a shader pack is switched off and on again. It could turn white until you changed the dimension.
- A full disk, a killed game or a second game in the same folder no longer leaves the settings empty.
- Known: 春 is up to 9 percent brighter by day with Fast Rendering on Auto.
- Known: on 1.21.1 Shrimple can show light stripes across the ground when it is chosen directly after Alpha Piscium. Choosing another pack and then Shrimple again, or starting the game again, helps.

## Antimatter Shaders 0.4.5 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.11 or newer.

- Fast Rendering: Super Duper Vanilla had a pink tint with it. Its colours are the same as at full size again.
- A pack may write the format of a buffer in a comment of one line. Until now such a format was not read.
- Translated programs no longer cause warnings about values without a start in the log of Mesa drivers.
- VanilleTix keeps its full size on Auto, its colours are wrong in a smaller picture.
- Known: VanilleTix still has wrong colours with a size chosen by hand.

## Antimatter Shaders 0.4.4 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.11 or newer.

- New: Fast Rendering in Video Settings, Advanced, for computers with a graphics card of their own. The pack draws a smaller picture and Antimatter puts the full size together from the last frames. It is on Auto from the start and then draws half of the width and height in Full HD and 1440p, 40 percent in 4K and a little more in small windows. Off, 67, 58 and 50 percent can be chosen, with Antimatter 0.5.13 also 40, 33 and 25. On graphics built into the processor there is nothing to set, because it would be slower there. If a pack's picture turns black again and again with it, the pack gets its full size back by itself.
- 1.21.1: packs that need compute programs now work: FastPBR, Noble, Reverie, Glimmer, RenderPearl, Shrimple, Just Colored Lighting, Allium, Arc, Alpha Piscium and OPAL. Solas and Rethinking Voxels have their coloured light. This needs OpenGL 4.3. Where it is missing (macOS, very old graphics cards) the Shader Packs screen says that the pack cannot run on this computer.
- 1.21.1: water looks the way the pack wants it in Nostalgia, which had no water surface at all, and in Super Duper Vanilla, I Like Vanilla, SoftVoxelsLite, VanillaPlus, UShader, Hysteria and Kappa.
- 1.21.1: packs without programs for Distant Land now draw it with their programs for near land, so it has the pack's light, water and sunset. Until now it showed an edge where the last real chunk ends.
- 26.4.1: Distant Land also shows in packs that leave the blocks to the game (Simple Saturation), is no longer almost black in Mello, and has no light line in the water where near and far meet.
- Distant Land with Sildur's Vibrant no longer lies in full fog.
- 1.21.1: the first load of a pack takes less time.
- The Shader Packs screen has tighter rows, and its pages change at once.
- Known: on 1.21.1 春 draws no land. RenderPearl's torches are white instead of yellowish.

## 0.5.10 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- 26.4.1: clicking about in the menus while the game still loads no longer brings up the Mojang loading screen. A click that came just as a menu opened stopped the early menus.
- 26.4.1: buttons make their click sound from the start, also before the game has loaded its own sounds, with the volume you have set.
- 26.4.1: what you have typed into a search box and how far a list is scrolled stay as they are while the game takes over.
- New logo: the same star, white and glowing on black.

## 0.5.9 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Calmer menus in the same style. What the mouse is over turns white at once, with a few small dots along its edge. The glow is about half as strong, and nothing moves by itself any more.
- New hardware is recognized. The recommended settings follow a new graphics card, processor or memory, but nothing you have set changes: they are applied on the very first start, and when you click Defaults for This Device.
- The free cape is worn once an email address is connected to it. The game says so before it opens the page.
- 26.4.1, on a server with Antimatter Server: other players stay visible as far as the server shows them, also where the land between is drawn by Distant Land.
- Prepared for the next Antimatter Shaders: on computers with a graphics card of their own, the setting Fast Rendering appears in Video Settings, Advanced.

## 0.5.8 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Benchmark: once your account has its free cape, the button says Send Result. What a report contains is shown before the first one only, then a result is sent with one click. If something goes wrong, it now says whether the site could not be reached or did not take the result.

## 0.5.7 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- New: Cape Physics. Capes swing and bend a little with your movement, with the weight of a thick cape, instead of turning as one stiff board. On by default (off on the weakest computers), with a switch in Options, Skin Customization, Antimatter Capes.
- 26.4.1, on a server with Antimatter Server: the land comes back by itself when the plugin is started again, and a slow computer asks for fewer real chunks by itself while the land fills the view.

## 0.5.6 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Capes can have an inside of their own, made in the cape designer.
- 26.4.1: prepared for Antimatter Server, the coming plugin for Calcite servers. On a server with it, Distant Land comes from the server, also where you have never been.

## 0.5.5 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- New: a benchmark inside the game. Options, Video Settings, Advanced, Run Benchmark: it flies through a world of its own, with or without shaders, shows the frame rate of every test with a graph, and makes a picture of the result to share. The world is deleted afterwards and your settings stay as they are. Who sends the result to vancevoj.com gets a free Antimatter cape. This replaces the separate Antimatter Benchmark.

## 0.5.4 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- New: Distant Land. The world goes on far beyond the render distance, computed from the seed and from what you have already seen. It is finest right behind the real chunks and gets coarser towards the horizon, and it adjusts itself to your computer. With shader packs it shows from Antimatter Shaders 0.4.2 on. On servers it shows what you have seen there. You find it under Render Distance, with its own distance, detail and building speed. It is on by default where the computer is fast enough.
- Most settings work at once now, without a restart. Where one does not, its description says when it takes effect.
- The Overlay tab is called GUI. New there: Antimatter's look for all of Minecraft's menus (off by default), and a switch that gives the settings pages Minecraft's own look.
- The F3 screen has the look of Antimatter's settings.
- 26.4.1: the menus work while the game still loads. Options with all their pages, the world list and the server list open right away from the early title screen. What you change is kept, and a world or server you choose opens as soon as the game is ready.

## Antimatter Shaders 0.4.3 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.4 or newer.

- Render Scale in Video Settings now works with shader packs on 26.4.1 too, also on Auto. Until now packs were always drawn at full size there, which was too much for weaker graphics.
- 26.4.1: brightness and clouds that a pack keeps from earlier frames survive a change of the window size.
- With Render Scale some packs showed a thin line in the middle of the sky. It is gone.

## Antimatter Shaders 0.4.2 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.4 or newer.

- Distant Land of Antimatter 0.5.4 shows with shader packs too, in the look of the pack.
- New look for the Shader Packs screen and the settings of a pack, the same as Antimatter's Video Settings.
- While a pack compiles, a small panel in the game says how far it is. Switching shaders on and off says so too.
- 26.4.1: fixed a crash that could happen when shaders were switched on or off with Distant Land on.
- 26.4.1: the sides of grass blocks could be completely green with BSL, Solas, MakeUp and other packs. Their earth is back.
- 26.4.1: the key I opens the list of shader packs.
- 1.21.1: packs that read the picture under its old name were black and now show (PSX Shader, Lethal Shaders, Sildur's Enhanced Default, Tea, I Like Vanilla, Pegasus, aretrovision).
- 1.21.1: more packs compile that drivers with strict rules refused (Mello, Ebin Resurrected, Pastel).
- Known on 1.21.1: packs that need compute programs are not complete yet. Just Colored Lighting has no light from torches at night, and Glimmer, Allium, Arc, Alpha Piscium, OPAL, Shrimple and Reverie do not look right.

## 0.5.3 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- The Performance overlay has the look of Antimatter's settings. The frame graph is always part of it, and slow frames light up.

## 0.5.2 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Windows, 26.4.1: the title screen is there within a few seconds of starting the game, as on Linux. Until now this was switched off on Windows.
- 1.21.1: fixed mods that ask for textures while the game still loads in the background (Cobblemon could not open a world, Better Block Entities lost its models).
- 1.21.1: more parts step aside next to VulkanMod.

## 0.5.1 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- Leaves are always see-through now, on every device and with Fast graphics too. Leaf Culling does that, and it is on by default on 26.4.1 as well. If you switch it off, Minecraft's own setting decides again.
- Leaf Culling stays off next to Sodium and other mods that draw the world: they have their own setting for leaves.
- The Chunk Fade slider shows its whole name and a short value.
- Fixed a crash on 1.21.1 with VMP on Fabric when joining a world.

## 0.5.0 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

- New: Minecraft 26.4.1.
- New: Antimatter for Fabric, and a version that needs no mod loader. Double-click it and choose Antimatter in the Minecraft Launcher.
- When Antimatter is the only mod it uses more CPU cores for mobs and new chunks. Next to other mods these parts stay off to be safe.
- Mobs, chests, signs and other block entities cost far less when there are many of them, with shader packs too.
- New land appears sooner, and flying through it stutters less.
- A new look for Video Settings. Hovering over a setting says when it is one of Minecraft's own.
- World generation: two buildings placed at the same moment no longer share a stone, and fortresses and strongholds are planned one at a time.

## Antimatter Shaders 0.4.1 | Minecraft 1.21.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.0 or newer.

- Fixed on Fabric: with Sodium installed, joining a world never finished. Shader packs now stay off next to Sodium and
  other mods that draw the world themselves, and the Shader Packs screen says why.

## Antimatter Shaders 0.4.0 | Minecraft 1.21.1 and 26.4.1, for NeoForge, Fabric and without a mod loader

Requires Antimatter 0.5.0 or newer.

- New: Minecraft 26.4.1, Fabric, and a version that needs no mod loader.
- Fixed packs that were tinted red (Photon, Mellow, Super Duper Vanilla and others): the clear colour of a buffer was read wrong.
- Fixed waterfalls: falling water is now lit and mirrored as it stands, not as if it lay flat.
- Packs can bring raw and three dimensional textures, set the size of their buffers and scale single passes.
- Many mobs with shaders cost much less.
- Entering a world with a shader pack is about a quarter faster on 1.21.1.
- Known: on 1.21.1 a few packs do not work yet, among them Shrimple and Noble. They work on 26.4.1.

## 0.4.1

- New description in the mods list that says what Antimatter does, with links to the website and the issue page.
- The messages shown next to Iris and Oculus now point to Antimatter Shaders.

## Antimatter Shaders 0.3.1

- Removed the two built-in packs, Antimatter Lite and the Antimatter Vibrance Pack, and the engine that only they used. The jar is 16 percent smaller. If one of them was selected, the game starts with shaders off until you choose a pack.
- New logo and description in the mods list.

## Antimatter Benchmark 0.4.1

- Contains Antimatter 0.4.1 and Antimatter Shaders 0.3.1. The benchmark itself is unchanged.

## 0.4.0 | Minecraft 1.21.1 on NeoForge

Includes all performance work from the 0.3.2 line. Install it together with
Antimatter Shaders 0.3.0 if you use shader packs.

### Stability

- Fix a graphics driver crash on NVIDIA when switching shader packs in a
  world. The shadow pass now waits until the new terrain buffers are ready.
- Fix a crash, or a game that never closed, after quitting while a world
  loads.
- Fix a permanent freeze in very narrow or very short windows.
- Fix OpenGL errors on the early loading menu after the window changed size,
  and in menus when the window is only a few pixels wide.
- **Defaults for This Device** now applies a Graphics change in a world at
  once, the same way the Graphics button does.
- Save the boot timeline and the load report once per start instead of up to
  three times.

### Modpack compatibility

Tested in the most downloaded NeoForge 1.21.1 modpacks on Modrinth, with
their other renderers and performance mods removed. Every pack that starts
without Antimatter now reaches the world with it, with and without shaders.

- Fix a startup crash next to Accelerated Rendering.
- Keep the fast multi-draw terrain shaders when Polytone is installed.
- Keep the upgraded structure cache on in modpacks where another mod patches
  the data fixer.
- Mods that patch only constructors no longer switch off unrelated Antimatter
  features.

### Automatic settings for more graphics adapters

- Ryzen 7000 and 9000 desktop graphics, older Ryzen APUs and Radeon R-series
  APUs are now treated as low-end integrated graphics instead of mid-range or
  discrete cards.
- Add an entry class for discrete cards such as the GT 1030, the MX series,
  the RX 550 and 560 and cards with about 2 GB of memory. They start with
  Fast graphics, render distance 10 and the integrated graphics settings for
  shadows and distant terrain.
- Add a high integrated class for Strix Halo graphics, which now receive the
  discrete graphics defaults.
- AMD cards on Windows report their full video memory, so 8 GB Radeon cards
  can reach the high class.
- Integrated AMD graphics on Linux no longer limit the terrain memory budget
  to the small reserved video memory.
- Machines with less than 12 GB of RAM or 5 to 6 CPU threads start with lower
  render and simulation distances. Simulation distance never starts above
  render distance.
- Virtual graphics adapters (virgl) and the nouveau driver keep the game's own
  settings.

## Antimatter Shaders 0.3.0 | Add-on for Antimatter 0.4.0

- Requires Antimatter 0.4.0. Includes every change from Shaders 0.2.1.
- Keep the Distant Horizons link on Distant Horizons releases whose API has
  no renderer queries, such as the 2.4.3 build used in popular modpacks.
  Distant terrain is shaded by the pack again, so there is no visible seam at
  the edge of the detailed terrain.
- Together with Antimatter 0.4.0, switching shader packs in a world no longer
  crashes the graphics driver on NVIDIA.

## Antimatter Benchmark 0.4.0 | Optional testing edition

- Includes Antimatter 0.4.0 and Antimatter Shaders 0.3.0.

## Antimatter Benchmark 0.3.2 | Optional testing edition

- See both cape sizes, detailed 32 x 32 and classic 16 x 16, with the same
  renderer as the regular edition.
- After a complete flight, optionally submit the report to vancevoj.com. When
  the service returns a free cape claim, choose **Redeem free cape** and
  confirm in Minecraft to open the designer.
- The single connected jar includes Antimatter Shaders 0.2.1. Benchmark
  downloads and verifies Sildur's Vibrant Shaders v2.03 Medium on demand. Core
  phases use the regular terrain renderer.

### Update 2026-12-23

- Includes the updated Antimatter 0.3.2 with Render Scale and Shadow Quality.
- Run every flight with VSync off and the framerate unlimited. Your own values
  are restored when the flight ends, is cancelled or fails.
- Fly one unmeasured warmup pass before the shader passes, so shader
  compilation stays out of the results. With more than one shader pass, repeat
  the default shader settings at the end as a control lap.
- Measure Render Scale on your device and store the result, so Auto uses the
  best scale for this machine.

## Antimatter Benchmark 0.3.1 | Optional testing edition

- Run an opt-in flight in a temporary world or record a gameplay session.
  Save a local JSON report.
- Measure core and Sildur's Medium rendering in one flight. The build includes
  Antimatter Shaders. Reports list loaded mod IDs and keep shader
  measurements separate.
- Run the full benchmark with one jar. Run benchmark downloads Sildur's
  Vibrant Shaders v2.03 Medium from Modrinth when it is missing, verifies
  it and keeps it for later runs. If that fails, retry or run the core
  laps only.
- Give each core setting two seconds to settle before measuring. Check
  inconsistent automatic results with one extra lap and keep every
  measurement.
- Offer one-click private submission after a completed flight. The result
  screen says what a report contains and where it goes, and the Submit
  button shows progress and receipt. Reports stay local unless you click
  Submit report.
- Queue a flight during startup. Reopen Benchmark under Options and Quit Game.
- Switching windows pauses the flight. Choose Continue to resume.
  Confirm cancellation with F8 or Esc. Start with music off when
  there is no saved music volume.
- Redeem a free Antimatter cape after submitting a report. The claim stays in
  memory, works once and verifies your Minecraft account separately. Reports
  are never linked to accounts.
- Include Antimatter Capes and the hardware-aware terrain changes from the
  regular release.
- Run the unshaded laps with the normal terrain renderer. Shader laps restore
  the bundled shader add-on, which is also restored on exit.
- Questions or issues: @vancevoj on Discord.

## Antimatter Shaders 0.2.1 | Add-on for Antimatter 0.3.2 | 2026-12-23

- Render shader packs at the core's Render Scale and upscale with its Upscale
  Sharpening. The viewport stays correct after buffer rebinds and resizes.
- Apply the core's Shadow Quality to shader packs. Spread shadow map redraws at
  low frame rates and redraw only the tiles with moving entities.
- Read compact terrain vertices from the core, with only the attributes each
  pack program declares.
- Fix a crash at world join when the graphics driver fails during a pack build.
  The next start names the pack and starts with shaders off.
- Fix white or black regions after resizing and a driver crash during pack
  setup that some Windows drivers showed.
- Render down to 40% when the core's Render Scale Auto lowers the scale for a
  slow shader pack on integrated graphics.
- With the updated Antimatter 0.3.2 and Sildur's Vibrant Shaders Medium on a
  Meteor Lake laptop: about 105% higher average frame rate and about 150%
  higher 1% low than the first 0.3.2 build with Shaders 0.2.0.

## 0.3.2 | Minecraft 1.21.1 on NeoForge | 2026-12-22

### Update 2026-12-23

- **Render Scale** in **Video Settings > Graphics** renders the world at a
  lower resolution and scales it up. The hand, HUD and menus stay sharp. Auto
  uses 75% on integrated graphics, 50% there with a shader pack, and full
  resolution on discrete graphics.
- **Render Scale** Auto now lowers the scale for plain rendering only while
  the graphics device limits the frame rate and returns to full resolution
  when frames are cheap, and the scaled path no longer queries the driver
  every frame.
- **Render Scale** Auto for shader packs on integrated graphics starts at 50%
  and drops to 40% only while the graphics device keeps a pack below a smooth
  frame rate, then returns to 50%.
- **Upscale Sharpening** restores edge detail below 100% render scale.
- **Shadow Quality** lowers shader pack shadow resolution and distance on
  integrated graphics. Discrete graphics keep the pack's own settings.
- Faster shader pack terrain and shadows: compact vertices, fixed memory pages
  and a reused shadow section list. Install Antimatter Shaders 0.2.1.
- On first start, set render distance, simulation distance, graphics, clouds,
  particles, entity distance, mipmaps and biome blend for your device, with an
  unlimited framerate and VSync off. View bobbing, field of view, menu blur,
  overlays and fullscreen resolution keep their values.
- **Defaults for This Device** at the bottom of Video Settings resets every
  performance setting for this device.
- **Distant Terrain** Auto uses Simplified on integrated graphics, which
  leaves out small plants and unlit cave surfaces beyond two thirds of the
  render distance, and Full on discrete graphics. Full and Simplified are
  always available in Video Settings.
- The render thread spends less time waiting on the graphics driver.
- About a quarter fewer section rebuilds while new terrain loads.
- With Sildur's Vibrant Shaders Medium on a Meteor Lake laptop: about 105%
  higher average frame rate and about 150% higher 1% low than the first 0.3.2
  build with Shaders 0.2.0. Without shaders about 12% higher average frame
  rate.
- Frame Generation moved to **Advanced** and is marked experimental. Video
  Settings > Graphics has a cleaner layout.
- Every setting above can be changed in Video Settings.

### First build

- View detailed 32 x 32 Antimatter capes alongside classic 16 x 16 designs.
- Open **Options > Skin Customization > Antimatter Capes** to manage capes.
  Viewing starts off. Turning it off clears loaded Antimatter capes and stops
  new lookups.
- Adjust terrain reuse to the graphics adapter, memory budget and display
  resolution. Manual settings are preserved.

## 0.3.1 | Minecraft 1.21.1 on NeoForge | 2026-12-21

### Update 2026-12-22

- Add Antimatter Capes: a full-width button in Skin Customization, including
  the instant menu. Cape viewing is optional and off by default. The online
  designer at vancevoj.com opens only after your Minecraft profile is verified.
- Reuse distant groups of cows, sheep and pigs with water during tiny camera
  movements. Skip the extra capture automatically when frame times or
  movement leave too little room to benefit.
- Scale the distant terrain reuse limit to the current view depth and
  resolution. Keep the near-view limit and the five millisecond expiry during
  movement.
- Wait until water is ready before reusing the combined terrain image, which
  avoids a redundant copy when an entity needs drawing.
- Reuse distant terrain at rest within the same game tick. Refresh on changes
  to the camera, fog, terrain or visibility.
- Use the travel renderer during smooth glides when small movements leave
  enough time to reuse distant scenery.
- Fit extra terrain, water and animal buffers to the active graphics adapter
  and the current resolution. Manual settings are kept when switching devices.

### First release

- Select four Antimatter performance defaults on startup using the active
  graphics adapter, graphics capabilities, CPU threads, RAM and heap limit.
  Manual choices persist across launches and hardware changes.
- Use Video Settings > Advanced > Restore Recommended Settings to clear
  these overrides. Restart to apply. Minecraft settings and other
  Antimatter preferences are preserved.
- Scale the in-world background pool with processor count. Restore the
  previous limit on logout. On compatible hybrid Linux CPUs, keep
  workers and compiler threads on suitable cores.
- Give G1 more headroom when RAM allows, within the existing heap
  limit. This can increase committed memory. Keep explicit JVM ratios.
- On supported integrated graphics, use brief full-resolution terrain
  reuse across more frame intervals. Combine fast transfers and send
  checked solid terrain directly when CPU capacity permits.
- The full desktop flight gained 0.8% in average FPS and 17.6% in
  1% lows over 0.3.0. The two laptop flights averaged gains of
  32.6% and 58.0% against the saved 0.3.0 flight. These short tests
  describe two machines. Results on other hardware can differ.

## 0.3.0 | Development build, not published separately

In the selected vanilla desktop flight, average FPS improved 58.36%
and 1% lows improved 67.69% over the packaged v0.2.0 reference.
No frame exceeded 16.7 ms. The first run of the same build improved
57.38% and 64.29%. These are results for one desktop on a fixed
route. The release uses the same compiled code as those two runs.

- Store water and other compatible translucent terrain in 20
  bytes per vertex instead of 24. Keep the full texture coordinates
  and original draw order. Use the wider format for variable tint
  opacity.

- On Linux with multiple L3 cache groups and enough CPU cores,
  leave two physical cores free of the main background pool during
  play. Keep existing thread limits and fall back to normal priority
  handling on other CPU layouts.

- During fast travel, leave hidden solid sections out of submitted
  command batches. Keep their meshes and original commands ready
  for the next view.

- Skip the sun or moon draw when its entire quad is outside the
  camera view. Keep the sky, lighting and any visible part of either
  disc. Recheck the default shader after resource reloads.

- Append small draws into unused space in the persistent vertex
  buffer across frames. Check GPU completion before recycling the
  space. Each frame still draws and presents independently.

- Use idle terrain builders after the camera settles to prepare for a
  sudden turn. Stop on movement, queued work or the terrain memory
  limit. This trades some extra mesh storage for fewer missing chunks.

- Stop keeping every block animation active when leaf textures
  measure atlas space. Follow animated textures through both terrain
  compilers and upload deferred frames before they become visible.

- Keep an untouched, empty outline target ready for the next frame
  instead of clearing it again. Any bind invalidates the saved state.

- Skip blending an empty entity outline over the screen after a
  transparent clear. Keep the original blend on any new use of the
  outline target or when a custom renderer might have drawn to it.

- Write the complete pixel when copying the final image to an
  opaque game window. Preserve the alpha mask on transparent windows.

- Avoid binding the two foliage programs on frames that already
  restored their pixels. Keep the usual render events and cleanup.

- Check original world callbacks before reusing translucent terrain.
  A new registration or a renderer that could bypass tracked draws
  returns to ordinary translucent drawing.

- Avoid an unused window depth clear when only the standard
  full-screen copy touches the window. The two flights improved
  average FPS by 1.32% and 2.29% over the previous candidate.

- Defer a distant terrain depth copy until it is read. Drop it if a
  full depth clear comes first. Keep it for rain and other late draws.

- Reuse distant water and solid terrain together on uninterrupted
  views. Restore opaque depth before drawing a new entity. Both
  standard desktop flights gained over 5% average FPS over the
  previous candidate. Long frames remain variable.

- Store terrain positions relative to a nearby whole block and send
  the camera fraction once per stock program. Moving the camera within
  that block usually needs no new section offset table.

- Use elapsed time and cumulative camera movement to decide when to
  redraw distant terrain at high frame rates. The five millisecond
  lifetime and subpixel limit stay in place.

- Copy cached terrain color and depth directly between matching
  textures on OpenGL 4.3 or newer. Keep the framebuffer copy on
  other devices and formats. The first desktop flight gained
  3.38% average FPS and 9.01% on 1% lows over v0.2.0.

## 0.2.0 | Development build, not published separately

In the desktop flight without the shader add-on, average FPS rose
66.83% and 1% lows rose 54.46% against v0.1.0. The packaged repeat
gave 66.95% and 46.82%. The largest gains apply to high frame rates
with a distant view. Registering a shader host disables the surface
cache and fixed terrain layout.

- Skip a distant terrain redraw when the only fog change is below
  one eighth of a color step per channel. Compare with the original
  draw to prevent drift. Fog shape and distances must still match.

- Allow up to 0.72 pixels of projected movement on the short-lived
  distant terrain surface. This raised average FPS by 1.81% and 1% lows
  by 4.04% in one flight compared to the previous development build.

- Estimate the closest visible surface inside a section more precisely
  so distant views can reuse terrain within the same motion limit.

- Briefly reuse full-resolution opaque terrain during very small camera
  movements when all visible terrain is distant. Redraw on camera turns,
  shader changes, new geometry and slower frames. Entities and water
  stay live. On the standard high-refresh desktop flight, average FPS
  improved 16.08% and 1% lows improved 11.47% vs the prior development build.

- Allocate fixed-size blocks for packed opaque terrain when size
  history is unavailable or small. Buffer growth copied 84% less data
  on the desktop flight.

- Pack compatible opaque meshes into 16 bytes per vertex when every
  texture coordinate fits exactly. Other meshes retain their existing
  precision. Terrain upload volume fell a further 27% in the desktop flight.

- Use 24-byte terrain vertices with compatible standard shaders. Section
  positions use steps of 1/1,024 of a block. Texture coordinates, tint
  and light keep their previous precision. Shader hosts retain their
  existing layout.

- Spread queued terrain uploads over shorter batches at high frame rates.
  Urgent edits and the existing catch-up deadline stay in place.

- On Fast graphics with leaf culling enabled and no shader host, skip
  shared faces of eligible opaque leaf cubes before uploading the mesh.
  Terrain upload volume fell 39% in the desktop flight vs the previous
  development build.

- **Leaf culling with simulated depth** hides shared faces between connected
  leaves, even across tree species and chunk boundaries. On Fancy and
  Fabulous, shaded textures make dense canopies look fuller without adding
  interior faces. Isolated leaves keep their original texture. Waterlogged leaves
  and non-cube models keep their previous appearance.

## 0.1.1 | Minecraft 1.21.1 on NeoForge | 2026-12-20

- Fixed a world generation crash in modpacks that make
  `SurfaceRules.Context.updateY` public. Antimatter now accepts both
  the original and widened method. Biome selection remains unchanged.

## 0.1.0 | Minecraft 1.21.1 on NeoForge | 2026-12-19

Progress through December 19, 2026. This covers the core mod from
`perf-stable-20261218` (`90d8915f`) through `9e71e2e3` on `perf/stable`.
Antimatter Shaders is a separate project.

### Rendering and frame pacing

- Skip more offscreen terrain and hidden plant faces during fast movement.
  Keep complete nearby terrain and filter enclosed solid faces beyond a
  24-block buffer. Skip solid faces that point away from the camera even
  when part of their section remains visible.
- Send terrain uploads in short batches, share completion signals and
  skip redundant graphics state changes when uploading sections.
- Keep the render thread running after a frame during focused, uncapped
  gameplay. Preserve normal scheduling in menus, with VSync or at a frame cap.
- Skip a duplicate input check before presenting a frame when the last
  check finished less than 1 ms ago and the render queue is empty. Keep
  the check after every swap. Fall back to normal polling when another
  mod changes the relevant rendering hooks.

### Loading

- Reuse block support checks for identical, compatible shapes. Keep mod
  callbacks and recalculate when custom rules or shapes require it.
- Skip repeated font scans for providers that already have their results.
  Defer allocation of terrain buffers until needed.

### Desktop flight

The final three changes started from `5bd9f6e9`, which already included
the loading and upload work. Each row is one 60-second flight after a
30-second warmup on the same route, compared with that starting build.

| Build | Average FPS | 1% low FPS | Frames over 8 ms |
| --- | ---: | ---: | ---: |
| Frame scheduling (`608cc05a`) | +0.5% | +9.5% | 17% fewer |
| Solid face visibility (`6f970ebc`) | +1.3% | +10.5% | 10% fewer |
| Input polling (`9e71e2e3`) | +1.9% | +14.1% | 17% fewer |

Against a saved Sodium 0.8.15 run on the same route, average FPS was
7.3% higher and the 1% low was 1.4% lower. Sodium had 46% fewer frames
over 8 ms.

Test setup: RTX 4060, 1600 x 900, 14 logical CPUs, a 4 GiB heap, 12
chunks of render distance and 8 of simulation distance, no shader pack
or modpack. Small differences can vary between runs.

### Before release

- Check mouse response during quick turns in uncapped play. An input
  event can wait for the buffer swap. Compare with `6f970ebc` if needed.
- Check terrain edges in motion. The new face test matched color and
  depth in 110 controlled comparisons. An earlier test of the separate
  interior filter found small edge differences in 29 of 104 views.
- Verify this exact build on a laptop, with a modpack and with shaders
  before making performance claims for those setups.
