"""What only Fabric needs."""
import json
import zipfile

from deps import FABRIC, TERRAFORMERS


def loader_jars(e, deps):
    return [deps.maven(FABRIC, 'net.fabricmc:fabric-loader:'+e['fabricLoader'])]


def api_jars(e, deps):
    """Modules of Fabric API (and Mod Menu) whose public interfaces our code names. They are never needed to run."""
    return [*(deps.maven(FABRIC, 'net.fabricmc.fabric-api:'+m) for m in e.get('fabricApi', [])), *([deps.maven(TERRAFORMERS, 'com.terraformersmc:modmenu:'+e['modmenu'])] if e.get('modmenu') else [])]


def game_names(e, deps):
    """Fabric's own names for this version, by Mojang's scrambled ones."""
    jar = deps.maven(FABRIC, f"net.fabricmc:intermediary:{e['minecraft']}:v2")
    for l in zipfile.ZipFile(jar).read('mappings/mappings.tiny').decode().split('\n')[1:]:
        p = l.split('\t')
        if p[0] == 'c': yield 'c', p[1], None, p[2]
        elif len(p) > 4 and p[1] in 'mf': yield p[1], p[3], p[2], p[4]


def head(put, e, deps):
    same = e['minecraft'].startswith('26.')   # the game has Mojang's names itself
    # for the workshops of mod developers: Fabric's build tool wants this file, and reads from it which names the jar has and that the patches name their targets themselves
    put('META-INF/MANIFEST.MF', f"Manifest-Version: 1.0\nImplementation-Title: Antimatter\nImplementation-Version: {e['version']}\nFabric-Jar-Type: classes\nFabric-Mapping-Namespace: {'official' if same else 'intermediary'}\nFabric-Minecraft-Version: {e['minecraft']}\n{'' if same else 'Fabric-Loom-Mixin-Remap-Type: static' + chr(10)}\n")
    put('fabric.mod.json', json.dumps({
        'schemaVersion': 1, 'id': 'antimatter', 'version': e['version'], 'name': 'Antimatter', 'description': 'Makes Minecraft faster: more frames, quicker loading, less memory.', 'authors': ['vancevoj'], 'license': 'LicenseRef-PolyForm-Shield-1.0.0',
        'contact': {'homepage': 'https://vancevoj.com', 'issues': 'https://github.com/vancevoj/antimatter/issues'}, 'icon': 'antimatter-icon-128.png', 'environment': 'client',
        'entrypoints': {'preLaunch': ['ee.vance.antimatter.fabric.PreLaunch'], **({'modmenu': ['ee.vance.antimatter.fabric.ModMenuEntry']} if e.get('modmenu') else {})}, 'mixins': ['antimatter-rules.mixins.json', 'antimatter-plain.mixins.json', 'antimatter.mixins.json'],
        'depends': {'fabricloader': '>='+e.get('fabricLoaderFrom', '0.16.10'), 'minecraft': e['minecraft'], 'java': '>='+str(e['java'])}}, indent=1))
