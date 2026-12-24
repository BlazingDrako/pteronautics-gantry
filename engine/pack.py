#!/usr/bin/env python3
"""Packs the engine, OpenRocket and the libraries it uses into one jar for the browser."""
import sys, zipfile, os, re
out, classes, core, res, motors, plugins, examples, *jars = sys.argv[1:]
NAMES = re.search(r'FILES=\{(.*?)\};', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'src/pteronautics/gantry/Engine.java')).read()).group(1).strip('"').split('","')
seen, services, notices = set(), {}, []
skip = re.compile(r'^(META-INF/(.*\.(SF|RSA|DSA)|MANIFEST\.MF|maven/|versions/|proguard/)|module-info\.class|datafiles/(examples|components|rocksim_src|thrustcurves)|l10n/messages_|ReleaseNotes)')
with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    def put(name, data):
        if name.startswith('META-INF/services/'): services.setdefault(name, []).append(data.decode().strip()); return
        if name in seen: return
        seen.add(name); z.writestr(zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0)), data, zipfile.ZIP_DEFLATED)
    for root in (classes, core, res):
        for d, _, fs in sorted(os.walk(root)):
            for f in sorted(fs):
                p = os.path.join(d, f); n = os.path.relpath(p, root)
                if f != '.DS_Store' and not skip.match(n) and 'gantry/Export' not in n: put(n, open(p, 'rb').read())
    put('motors.ser', open(motors, 'rb').read()); put('plugins.txt', open(plugins, 'rb').read())
    for i, n in enumerate(NAMES): put(f'examples/{i}.ork', open(f'{examples}/{n}.ork', 'rb').read())
    for j in jars:
        with zipfile.ZipFile(j) as y:
            for i in y.infolist():
                if i.is_dir() or skip.match(i.filename): continue
                n = i.filename
                if re.match(r'META-INF/(LICENSE|NOTICE)', n): n = 'META-INF/licenses/' + os.path.basename(j) + '-' + os.path.basename(n)
                put(n, y.read(i))
    for n, v in services.items(): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), '\n'.join(dict.fromkeys(v)) + '\n', zipfile.ZIP_DEFLATED)
print(out, round(os.path.getsize(out) / 1e6, 1), 'MB')
