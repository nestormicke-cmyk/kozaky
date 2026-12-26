import glob, json, os, subprocess

A = 'src/main/resources/assets/kozaky'
result = {}
for name, fallback in (('bandura', 'minecraft:block.note_block.guitar'), ('litavry', 'minecraft:block.note_block.basedrum')):
    files = sorted(f for f in glob.glob(f'../music/{name}/*') if f.lower().endswith(('.mp3', '.ogg', '.wav', '.m4a')))
    os.makedirs(f'{A}/sounds/{name}', exist_ok=True)
    for i, f in enumerate(files):
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', f, '-vn', '-ac', '1', '-c:a', 'libvorbis',
                        f'{A}/sounds/{name}/{i}.ogg'], check=True)
    print(name, len(files), 'files')
    result[name] = {'sounds': [{'name': f'kozaky:{name}/{i}', 'stream': True} for i in range(len(files))]
                    or [{'name': fallback, 'type': 'event'}]}
json.dump(result, open(f'{A}/sounds.json', 'w'))
