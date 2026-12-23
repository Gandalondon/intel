# Renders the listing images from real app captures (capture/out, copied to cap/), flattened to 24-bit PNG.
import pathlib, sys
from playwright.sync_api import sync_playwright
from PIL import Image
here = pathlib.Path(__file__).parent.resolve(); out = here / 'real'; out.mkdir(exist_ok=True)
names = {'s1': 'intel-play-screenshot-1-objective', 's2': 'intel-play-screenshot-2-one-at-a-time',
         's3': 'intel-play-screenshot-3-final-boss', 's4': 'intel-play-screenshot-4-new-intel', 'fg': 'intel-play-feature-graphic'}
with sync_playwright() as p:
    b = p.chromium.launch(); pg = b.new_page(viewport={'width': 1080, 'height': 1920})
    pg.goto((here / 'shot-real.html').as_uri()); pg.wait_for_timeout(600)
    for k, n in names.items():
        raw = out / f'raw-{k}.png'; pg.locator('#' + k).screenshot(path=str(raw))
        Image.open(raw).convert('RGB').save(out / f'{n}.png'); raw.unlink()
    b.close()
