"""What only NeoForge needs. Its own installer makes the game as NeoForge changes it. From 26.x on the game has Mojang's names."""
import io
import json
import zipfile

SKIP = ('asm', 'asm-tree', 'asm-commons', 'asm-util', 'asm-analysis')   # the build has its own


def loader_jars(e, deps):
    """NeoForge's libraries, Mixin among them, and the patch helpers NeoForge carries inside."""
    home, v = deps.neoforge(e['neoforge']), e['neoforge']
    libs = [home/'libraries'/l['downloads']['artifact']['path'] for l in json.loads((home/'version.json').read_text())['libraries']]
    universal, extras = home/f'libraries/net/neoforged/neoforge/{v}/neoforge-{v}-universal.jar', home/'mixinextras.jar'
    if not extras.exists():
        with zipfile.ZipFile(universal) as z:
            extras.write_bytes(z.read(next(n for n in z.namelist() if '/mixinextras-' in n)))
    return [*(l for l in libs if l.parent.parent.name not in SKIP), extras]


def changed_game(e, deps, to):
    """The game with NeoForge's changes, and NeoForge itself, in one jar."""
    home, v = deps.neoforge(e['neoforge']), e['neoforge']
    seen = set()
    with zipfile.ZipFile(to, 'w') as z:
        for p in (home/f'libraries/net/neoforged/minecraft-client-patched/{v}/minecraft-client-patched-{v}.jar', home/f'libraries/net/neoforged/neoforge/{v}/neoforge-{v}-universal.jar'):
            with zipfile.ZipFile(p) as s:
                for n in s.namelist():
                    if n.endswith('.class') and n not in seen:
                        seen.add(n)
                        z.writestr(zipfile.ZipInfo(n), s.read(n))   # without the time: the same bytes every time
    return to


def head(put, e, deps):
    put('META-INF/MANIFEST.MF', f"Manifest-Version: 1.0\nImplementation-Title: Antimatter\nImplementation-Version: {e['version']}\n\n")
    put('META-INF/neoforge.mods.toml', f'''modLoader = "javafml"
loaderVersion = "[1,)"
license = "LicenseRef-PolyForm-Shield-1.0.0"
issueTrackerURL = "https://github.com/vancevoj/antimatter/issues"

[[mods]]
modId = "antimatter"
version = "{e['version']}"
displayName = "Antimatter"
displayURL = "https://vancevoj.com"
iconFile = "antimatter-icon-128.png"
authors = "vancevoj"
description = \'\'\'
The fastest your game will ever be. Make Minecraft buttery smooth with higher FPS and faster loading times.

Antimatter finds out faster what is in view, leaves out land behind land, reads and draws mobs on several cores, builds chunks quicker and speeds up lighting, chunk loading and game ticks. When it is the only mod, it is faster still.

On the first start it picks render distance, graphics and other settings for your PC. All of it can be changed in the video settings.
\'\'\'

[[mixins]]
config = "antimatter-rules.mixins.json"
[[mixins]]
config = "antimatter-plain.mixins.json"
[[mixins]]
config = "antimatter.mixins.json"

[[dependencies.antimatter]]
modId = "neoforge"
type = "required"
versionRange = "[{e['neoforgeFrom']},)"
ordering = "NONE"
side = "CLIENT"

[[dependencies.antimatter]]
modId = "minecraft"
type = "required"
versionRange = "[{e['minecraft']}]"
ordering = "NONE"
side = "CLIENT"
''')


SERVICES = {'net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper': 'EarlyChoice', 'net.neoforged.neoforgespi.earlywindow.ImmediateWindowProvider': 'EarlyWindow'}


def wrap(put, mod, early, start, resources, version):
    """NeoForge opens its first window before it knows any mod, and only asks jars that are not mods themselves. So the finished jar is
    the part that makes the window, and carries the mod (its bytes) inside. put(name, content) takes what goes in. early: the folder with
    its classes. start: the folder with the classes of the mod, of which the packages start and early are needed here too."""
    put('META-INF/MANIFEST.MF', f'Manifest-Version: 1.0\nImplementation-Title: Antimatter\nImplementation-Version: {version}\nFMLModType: LIBRARY\nAutomatic-Module-Name: antimatter.start\n\n')
    for k, v in SERVICES.items():
        put('META-INF/services/'+k, f'ee.vance.antimatter.neo.early.{v}\n')
    put('META-INF/jarjar/metadata.json', json.dumps({'jars': [{'identifier': {'group': 'ee.vance', 'artifact': 'antimatter'}, 'version': {'range': f'[{version},)', 'artifactVersion': version}, 'path': 'META-INF/jarjar/antimatter-mod.jar'}]}, indent=1))
    for f in sorted(early.rglob('*.class')):
        put(f.relative_to(early).as_posix(), f.read_bytes())
    for f in sorted(x for p in ('start', 'early') for x in (start/'ee/vance/antimatter'/p).glob('*.class')):   # early: the menus behind the title's buttons
        if not f.name.startswith('StartHand'):
            put(f.relative_to(start).as_posix(), f.read_bytes())
    for f in sorted((resources/'antimatter-start').glob('*')):
        put('antimatter-start/'+f.name, f.read_bytes())
    with zipfile.ZipFile(io.BytesIO(mod)) as m:
        if 'antimatter-video.tsv' in m.namelist():
            put('antimatter-video.tsv', m.read('antimatter-video.tsv'))
    put('META-INF/jarjar/antimatter-mod.jar', mod)
