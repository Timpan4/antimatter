#!/usr/bin/env python3
"""Builds this edition of Antimatter:  python3 build.py   (JDK 21 or newer, at least the Java in edition.json; the first run downloads Minecraft and the tools)

edition.json   which Minecraft, which mod loader, which Java
src/main       Antimatter
src/game       classes of Minecraft that Antimatter brings in its own version (older versions only)
src/shim       small stand-ins for loader types the code is written against
src/real       the few files that use the loader's own types under those names: compiled first (NeoForge only)
src/late       what needs the loader's own types and Antimatter: compiled last (NeoForge only)
src/early      the first window, from before the game's classes: compiled alone, goes around the mod (NeoForge only)
src/installer  the double-click installer (edition without a mod loader only)
names.txt      what this version of Minecraft calls differently from the names in the code
rules.txt      the members of Minecraft that are opened, and what is added to its classes
beside.txt     what stands back next to other mods that patch Minecraft's vertex classes (older versions with a loader)
tools          the build's own tools"""
import sys; sys.dont_write_bytecode = True
import json, os, re, shutil, subprocess as sp, zipfile
from pathlib import Path

R = Path(__file__).resolve().parent
sys.path.insert(0, str(R/'tools'))
from deps import CENTRAL, FABRIC, FORGE, Deps

E = json.loads((R/'edition.json').read_text())
V, LOADER, REL, VERSION = E['minecraft'], E['loader'], str(E['java']), E['version']
OUT = R/'build'
JAVA_HOME = os.environ.get('JAVA_HOME')
JAVA, JAVAC = ((str(Path(JAVA_HOME)/'bin'/n) for n in ('java', 'javac')) if JAVA_HOME else ('java', 'javac'))
BASE, INSTALL = 'ee/vance/antimatter/', 'ee.vance.antimatter.install.'
deps = Deps(OUT/'deps', JAVA)
asm = deps.asm()


def java(cp, *a):
    sp.run([JAVA, '-cp', os.pathsep.join(map(str, cp)), *map(str, a)], check=True)


def javac(to, cp, files, release=REL):
    shutil.rmtree(to, ignore_errors=True)
    to.mkdir(parents=True)
    args = to.with_name(to.name+'.args')
    args.write_text('\n'.join('"'+str(f).replace('\\', '/')+'"' for f in files))
    r = sp.run([JAVAC, '--release', release, '-proc:none', '-nowarn', '-Xlint:-options', '-Xmaxerrs', '200', '-encoding', 'UTF-8', '-d', str(to), '-cp', os.pathsep.join(map(str, cp)), '@'+str(args)], capture_output=True, text=True)
    if r.returncode:
        out = r.stderr.split('\n')
        sys.exit('\n'.join(sum((out[i:i+4] for i, l in enumerate(out) if ': error:' in l), []))[:6000] or r.stderr[-3000:])
    return to


def lines(f):
    return f.read_text().split('\n') if f.exists() else []


def zip_of(to, folder, pattern='*.class'):
    with zipfile.ZipFile(to, 'w') as z:
        for f in sorted(folder.rglob(pattern)):
            z.write(f, f.relative_to(folder).as_posix())
    return to


# ---- Minecraft, in the names the code uses, with the opened members
client, mojang, libs = deps.minecraft(V)
install = R/'src/main/java'/BASE/'install'
tool = javac(OUT/'tool', asm, [next(f for f in (install/f'{n}.java', R/'tools/install'/f'{n}.java') if f.exists()) for n in ('Augment', 'Shape', 'Rename', 'Jars')], '17')
tools = javac(OUT/'tools', deps.remapper(), (R/'tools').glob('*.java'), '21')
names = R/'names.txt'
if not names.exists():
    names = OUT/'none.txt'
    names.write_text('')
named, scrambled = OUT/'minecraft-named.jar', OUT/'names-used.txt'
if mojang: java([tool, *asm], INSTALL+'Rename', mojang, client, '--table', names, named, scrambled)
else: named = client   # since 26.1 Minecraft comes with its real names
mixin = deps.maven(FABRIC, 'net.fabricmc:'+E['mixin']) if E['mixin'].startswith('sponge-mixin') else deps.maven(FORGE, E['mixin'])
extras = [deps.maven(CENTRAL, 'io.github.llamalad7:mixinextras-common:'+E['mixinextras'])]
compile_with = [mixin, *extras, *asm, deps.maven(CENTRAL, 'com.google.code.findbugs:jsr305:3.0.2'), deps.maven(CENTRAL, 'org.jspecify:jspecify:1.0.0'), deps.maven(CENTRAL, 'org.jetbrains:annotations:24.1.0')]


def table(rows, fields=None):
    """(c|f|m, scrambled name, scrambled descriptor, name in the loader's game) -> a names file from our names to the loader's"""
    cls, members, now, out = {}, {}, None, ['tiny\t2\t0\tnamed\tintermediary']
    for l in lines(scrambled):
        p = l.split(' ')
        if p[0] == 'c':
            cls[p[1]] = p[2]
            now = members[p[1]] = ({}, {})
        elif p[0] == 'f': now[0][p[1]] = p[2]
        elif p[0] == 'm': now[1][p[1]+p[2]] = p[3]
    readable = lambda d: re.sub(r'L([^;]+);', lambda m: 'L'+cls.get(m[1], m[1])+';', d)
    for kind, a, desc, b in rows:
        if kind == 'c':
            now = a
            out.append(f'c\t{cls.get(a, a)}\t{b}')
            continue
        real = members.get(now, ({}, {}))[kind == 'm'].get(a+desc if kind == 'm' else a)
        desc = desc or fields.get(now+' '+a)
        if real and desc: out.append(f'\t{kind}\t{readable(desc)}\t{real}\t{b}')
    return out


rules = R/'rules.txt'
loader_cp = []
if LOADER == 'fabric':
    import fabric
    from fabric import game_names, head
    loader_jars = lambda e, deps: [*fabric.loader_jars(e, deps), *fabric.api_jars(e, deps)]
elif LOADER == 'forge':
    from forge import game_names, loader_jars, head, changed_game
elif LOADER == 'neoforge':
    from neoforge import loader_jars, head, changed_game
SAME = not mojang   # the loader's game has the names the code uses
if LOADER != 'none':
    loader_cp = loader_jars(E, deps)
    tiny = OUT/'names.tiny'
if LOADER != 'none' and SAME:
    tiny.write_text('tiny\t2\t0\tnamed\tintermediary\n')
    if LOADER == 'neoforge': named = changed_game(E, deps, OUT/'minecraft-neoforge.jar')   # NeoForge changes Minecraft itself: the code is compiled against that
elif LOADER != 'none':
    fields = {}
    if LOADER == 'forge':
        fields = dict(l.rsplit(' ', 1) for l in sp.run([JAVA, '-cp', os.pathsep.join(map(str, [tools, *asm])), 'Fields', str(client)], capture_output=True, text=True, check=True).stdout.splitlines())
    tiny.write_text('\n'.join(table(game_names(E, deps), fields))+'\n')
    if LOADER == 'forge':   # Forge changes Minecraft itself: the code is compiled against that
        running = changed_game(E, deps, OUT/'minecraft-forge.jar')
        named.unlink()
        java([tools, *deps.remapper()], 'Remap', '--back', tiny, running, named, *loader_cp, *libs)
prepared = OUT/'minecraft-prepared.jar'
java([tool, *asm], INSTALL+'Augment', rules, named, prepared)

# ---- Antimatter
src = [f for d in ('main/java', 'game/java', 'shim/java') for f in sorted((R/'src'/d).rglob('*.java'))]
real = [javac(OUT/'real', [prepared, *loader_cp, *compile_with, *libs], sorted((R/'src/real/java').rglob('*.java')))] if (R/'src/real').exists() else []
classes = javac(OUT/'classes', [*real, prepared, *loader_cp, *compile_with, *libs], src)
(OUT/'addon.json').write_text(json.dumps(dict(loader=LOADER, minecraft=V, java=REL, compile=[str(c) for c in (classes, *real, prepared, *loader_cp, *compile_with, *libs)], move=[str(c) for c in (tools, *asm)], classes=str(classes))))   # what the build of an add-on (Antimatter Shaders) asks for
moved = OUT/'moved'
shutil.rmtree(moved, ignore_errors=True)
shutil.copy(rules, OUT/'rules.txt')
java([tools, *asm], 'Move', classes, classes, moved, OUT/'rules.txt')   # the stand-ins get a package of ours
for d in real: shutil.copytree(d, moved, dirs_exist_ok=True)
if (R/'src/late').exists():
    shutil.copytree(javac(OUT/'late', [moved, prepared, *loader_cp, *compile_with, *libs], sorted((R/'src/late/java').rglob('*.java'))), moved, dirs_exist_ok=True)

resources = R/'src/main/resources'
config = json.loads((resources/'antimatter.mixins.json').read_text())
config['compatibilityLevel'] = 'JAVA_'+REL
plain = {**({'plugin': 'ee.vance.antimatter.platform.PlainPlugin'} if LOADER != 'none' else {}), 'required': True, 'minVersion': '0.8.5', 'package': 'ee.vance.antimatter.plain.mixin', 'compatibilityLevel': 'JAVA_'+REL, 'injectors': {'defaultRequire': 1},
         'client': sorted(f.stem for f in (moved/BASE/'plain/mixin').glob('*.class') if f.stem.endswith(('Mixin', 'Access')))}


def pack(jar, first, folders, extra):
    seen = set()
    with zipfile.ZipFile(jar, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        def put(name, data):
            if name not in seen:
                seen.add(name)
                z.writestr(zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0)), data, zipfile.ZIP_DEFLATED)
        first(put)
        for folder in folders:
            if folder.suffix == '.jar':
                with zipfile.ZipFile(folder) as s:
                    for n in sorted(s.namelist()):
                        if not n.endswith('/'): put(n, s.read(n))
            else:
                for f in sorted(folder.rglob('*')):
                    if f.is_file() and f.name != 'antimatter.mixins.json': put(f.relative_to(folder).as_posix(), f.read_bytes())
        put('antimatter.mixins.json', json.dumps(config, indent=1))
        put('antimatter-plain.mixins.json', json.dumps(plain, indent=1))
        extra(put)
    print(jar.name, round(jar.stat().st_size/1e6, 2), 'MB')


if LOADER == 'none':
    # ---- the installer: it patches the player's own copy of Minecraft, so it carries Mixin with it
    installer = javac(OUT/'installer', [], sorted((R/'src/installer/java').rglob('*.java')), '8')
    carried = [*asm, mixin, *extras]

    def first(put):
        put('META-INF/MANIFEST.MF', f'Manifest-Version: 1.0\nMain-Class: {INSTALL}Installer\nMulti-Release: false\n\nName: org/objectweb/asm/\nImplementation-Version: 9.10.1\n\n')   # Mixin reads ASM's version from here

    def extra(put):
        put('antimatter-rules.txt', (OUT/'rules.txt').read_text())
        if (R/'names.txt').exists(): put('antimatter-names.txt', (R/'names.txt').read_text())
        put('antimatter-install.properties', f'minecraft={V}\nversion={VERSION}\n')
        for t in carried:
            with zipfile.ZipFile(t) as l:
                for n in l.namelist():
                    low = n.lower()
                    if n.endswith(('/', 'MANIFEST.MF')) or n.startswith('META-INF/services') or low.endswith('module-info.class'): continue
                    if n.startswith('org/spongepowered/tools/') or n.startswith(('org/spongepowered/asm/service/m', 'org/spongepowered/asm/launch/Mixin')) and 'odlauncher' in n: continue
                    if 'license' in low or 'notice' in low: put('META-INF/licenses/'+Path(t).stem+'-'+Path(n).name, l.read(n))
                    elif n.endswith(('.class', '.json')): put(n, l.read(n))
    pack(OUT/f'antimatter-{V}-{VERSION}-standalone.jar', first, [moved, installer, resources], extra)
    sys.exit()

# ---- the loader's names, and its description of a mod
known = {n[:-6]: n[:-6] for n in zipfile.ZipFile(prepared).namelist() if n.endswith('.class')} if SAME else {l.split('\t')[1]: l.split('\t')[2] for l in lines(tiny) if l.startswith('c\t')}
game = [f.relative_to(moved).with_suffix('').as_posix() for top in ('com/mojang', 'net/minecraft') for f in (moved/top).rglob('*.class')]
replaced, new = [g for g in game if g in known], [g for g in game if g not in known]
ours = lambda g: BASE+'plain/game/'+g.rsplit('/', 1)[1]
all_names = OUT/'names-all.tiny'
all_names.write_text(tiny.read_text()+''.join(f'c\t{g}\t{ours(g)}\n' for g in new))
if SAME: (OUT/'table.txt').write_text('')
else: java([tools, *asm], 'Strings', all_names, moved, OUT/'table.txt')
shapes = sp.run([JAVA, '-cp', os.pathsep.join(map(str, [tools, classes, *asm])), 'ShapeList'], capture_output=True, text=True, check=True).stdout.split()
java([tools, *asm], 'Rules', all_names, OUT/'rules.txt', prepared, moved, OUT/'rules-running.txt', OUT/'rules.list', *([','.join([*shapes, *replaced]), named] if shapes or replaced else []))
raw, done = zip_of(OUT/'antimatter-named.jar', moved), OUT/'antimatter-running.jar'
done.unlink(missing_ok=True)
if SAME and not new: shutil.copy(raw, done)
else: java([tools, *deps.remapper()], 'Remap', all_names, raw, done, prepared, *loader_cp, *compile_with, *libs)
if game:
    java([tools, *asm], 'Game', done, OUT/'antimatter-game.jar', ','.join(known[g] for g in replaced) or '-', ','.join(map(ours, new)) or '-')
    done = OUT/'antimatter-game.jar'
if shapes:
    pairs = []
    for a, n in ((named, 'a'), (prepared, 'b')):
        x, y = OUT/f'shape-{n}.jar', OUT/f'shape-{n}-running.jar'
        java([tools, *asm], 'Pairs', 'pick', x, a, *shapes)
        y.unlink(missing_ok=True)
        java([tools, *deps.remapper()], 'Remap', all_names, x, y, a, *libs)
        pairs += [x, y]
    java([tools, *asm], 'Pairs', all_names, *pairs, OUT/'shape.txt')
opened = {'required': True, 'minVersion': '0.8.5', 'package': 'ee.vance.antimatter.mixin.rules', 'plugin': 'ee.vance.antimatter.platform.RulesPlugin', 'compatibilityLevel': 'JAVA_'+REL, 'client': (OUT/'rules.list').read_text().split()}


def extra(put):
    put('antimatter-rules.mixins.json', json.dumps(opened, indent=1))
    put('antimatter-rules.txt', (OUT/'rules-running.txt').read_text())
    put('antimatter-names.txt', (OUT/'table.txt').read_text())
    if shapes: put('antimatter-shape.txt', (OUT/'shape.txt').read_text())
    if (R/'beside.txt').exists():
        put('antimatter-beside.txt', '\n'.join([l for l in lines(R/'beside.txt') if l and l[0] != '#']+['class '+known.get(c, c) for c in replaced]+['outline '+known.get(c, c) for c in shapes])+'\n')


pack(OUT/f'antimatter-{LOADER}-{V}-{VERSION}.jar', lambda put: head(put, E, deps), [done, resources], extra)
if (R/'src/early').exists():
    # ---- NeoForge asks for its first window before it knows any mod: the mod goes into a jar that answers
    from neoforge import wrap
    jar = OUT/f'antimatter-{LOADER}-{V}-{VERSION}.jar'
    mod = jar.read_bytes()
    early = javac(OUT/'early', [*loader_cp, *compile_with, *libs], sorted((R/'src/early/java').rglob('*.java')))
    with zipfile.ZipFile(jar, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        wrap(lambda name, data: z.writestr(zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0)), data, zipfile.ZIP_DEFLATED), mod, early, moved, resources, VERSION)
    print('with its first window:', jar.name, round(jar.stat().st_size/1e6, 2), 'MB')
