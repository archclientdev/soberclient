#!/usr/bin/env python3
"""Merge every accessWidener declared by the Fabric API nested module jars into one file."""
import json
import os
import sys

if len(sys.argv) != 3:
    print("usage: merge_aw.py <nested-jars-dir> <out.aw>")
    sys.exit(1)

jars_dir, out_path = sys.argv[1], sys.argv[2]
import zipfile

entries = []
for f in sorted(os.listdir(jars_dir)):
    if not f.endswith('.jar'):
        continue
    try:
        z = zipfile.ZipFile(os.path.join(jars_dir, f))
        fm = json.loads(z.read('fabric.mod.json'))
        aw = fm.get('accessWidener')
        if aw:
            entries += z.read(aw).decode().strip().split('\n')[1:]
    except Exception:
        pass

open(out_path, 'w').write('accessWidener v1 named\n' + '\n'.join(entries))
print(f'merged {len(entries)} AW entries -> {out_path}')
