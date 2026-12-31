"""Fetches what a build needs, once, into build/deps: Minecraft from Mojang, the mod loader and the build tools from their public servers."""
import hashlib, json, subprocess, sys, urllib.request, zipfile
from pathlib import Path

CENTRAL, FABRIC, FORGE, NEOFORGE, MOJANG, TERRAFORMERS = 'https://repo1.maven.org/maven2', 'https://maven.fabricmc.net', 'https://maven.minecraftforge.net', 'https://maven.neoforged.net/releases', 'https://libraries.minecraft.net', 'https://maven.terraformersmc.com/releases'
MANIFEST = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'
ASM = '9.10.1'


class Deps:
    def __init__(self, root, java):
        self.root, self.java = Path(root), java
        self.root.mkdir(parents=True, exist_ok=True)

    def get(self, url, path=None, sha1=None):
        f = self.root/(path or url.split('//', 1)[1].split('/', 1)[1])
        if not f.exists():
            f.parent.mkdir(parents=True, exist_ok=True)
            print('fetching', url.rsplit('/', 1)[1])
            with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'antimatter-build'}), timeout=120) as r:
                data = r.read()
            if sha1 and hashlib.sha1(data).hexdigest() != sha1:
                sys.exit(f'{url} is damaged')
            part = f.with_name(f.name+'.part')
            part.write_bytes(data)
            part.replace(f)
        return f

    def maven(self, server, coordinates):
        """group:name:version[:classifier]"""
        g, n, v, *c = coordinates.split(':')
        return self.get(f"{server}/{g.replace('.', '/')}/{n}/{v}/{n}-{v}{'-'+c[0] if c else ''}.jar")

    def minecraft(self, version):
        """The client jar, Mojang's list of names (None where the names are real) and the libraries."""
        all_ = json.loads(self.get(MANIFEST, 'manifest.json').read_text())['versions']
        v = next((v for v in all_ if v['id'] == version), None)
        if v is None:   # newer than the list we have
            (self.root/'manifest.json').unlink()
            v = next(v for v in json.loads(self.get(MANIFEST, 'manifest.json').read_text())['versions'] if v['id'] == version)
        meta = json.loads(self.get(v['url'], f'minecraft/{version}.json', v['sha1']).read_text())
        d = meta['downloads']
        client = self.get(d['client']['url'], f'minecraft/{version}.jar', d['client']['sha1'])
        names = self.get(d['client_mappings']['url'], f'minecraft/{version}-names.txt', d['client_mappings']['sha1']) if 'client_mappings' in d else None
        libs = []
        for l in meta['libraries']:
            a = l.get('downloads', {}).get('artifact')
            if a and 'natives-' not in a['path']:
                libs.append(self.get(a['url'], 'libraries/'+a['path'], a['sha1']))
        return client, names, libs

    def asm(self):
        return [self.maven(CENTRAL, f'org.ow2.asm:{n}:{ASM}') for n in ('asm', 'asm-tree', 'asm-commons', 'asm-util', 'asm-analysis')]

    def remapper(self):
        return [self.maven(FABRIC, 'net.fabricmc:tiny-remapper:0.15.0'), self.maven(FABRIC, 'net.fabricmc:mapping-io:0.9.2'), *self.asm()]

    def forge(self, version, name='forge', server=FORGE, group='net.minecraftforge'):
        """Runs Forge's own installer into a folder of ours: it makes the game as Forge changes it. NeoForge's does the same."""
        home = self.root/f'{name}-{version}'
        if not (home/'done').exists():
            home.mkdir(exist_ok=True)
            (home/'launcher_profiles.json').write_text('{"profiles":{}}')
            installer = self.maven(server, f'{group}:{name}:{version}:installer')
            print('running the installer of', name, version)
            r = subprocess.run([self.java, '-jar', str(installer), '--installClient', str(home)], cwd=home, capture_output=True, text=True)
            if r.returncode:
                sys.exit(r.stdout[-3000:]+r.stderr[-1000:])
            with zipfile.ZipFile(installer) as z:
                (home/'version.json').write_bytes(z.read('version.json'))
            (home/'done').touch()
        return home

    def neoforge(self, version):
        return self.forge(version, 'neoforge', NEOFORGE, 'net.neoforged')
