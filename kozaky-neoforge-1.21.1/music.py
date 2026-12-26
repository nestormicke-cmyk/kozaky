import glob, json, os, subprocess

A = 'src/main/resources/assets/kozaky'
sounds, lengths = {}, {}
for name, fallback in (('bandura', 'minecraft:block.note_block.guitar'), ('litavry', 'minecraft:block.note_block.basedrum')):
    files = sorted(f for f in glob.glob(f'../music/{name}/*') if f.lower().endswith(('.mp3', '.ogg', '.wav', '.m4a')))
    os.makedirs(f'{A}/sounds/{name}', exist_ok=True)
    lengths[name], tracks = [], []
    for i, f in enumerate(files):
        out = f'{A}/sounds/{name}/{i}.ogg'
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', f, '-vn', '-ac', '1', '-c:a', 'libvorbis', out], check=True)
        probe = subprocess.run(['ffprobe', '-v', 'error', '-show_entries', 'format=duration', '-of', 'csv=p=0', out],
                               check=True, capture_output=True, text=True)
        lengths[name].append(int(float(probe.stdout)) + 1)
        tracks.append({'name': f'kozaky:{name}/{i}', 'stream': True})
    print(name, len(files), 'files')
    if not tracks:
        lengths[name], tracks = [1], [{'name': fallback, 'type': 'event'}]
    sounds[name] = {'sounds': tracks}
    for i, track in enumerate(tracks):
        sounds[f'{name}_{i}'] = {'sounds': [track]}
json.dump(sounds, open(f'{A}/sounds.json', 'w'))
json.dump(lengths, open(f'{A}/tracks.json', 'w'))
