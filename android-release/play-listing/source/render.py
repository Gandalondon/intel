# Renders the app screens, then the five listing images, flattened to 24-bit PNG (Play wants no alpha).
import os, pathlib
from playwright.sync_api import sync_playwright
from PIL import Image
here = pathlib.Path(__file__).parent.resolve()
out = here.parent
with sync_playwright() as p:
    b = p.chromium.launch()
    pg = b.new_page(viewport={'width': 390, 'height': 844}, device_scale_factor=3)
    pg.goto((here / 'screens.html').as_uri()); pg.wait_for_timeout(400)
    for i in ['obj1', 'obj3', 'scouts', 'count']:
        pg.locator('#' + i).screenshot(path=str(here / f'scr-{i}.png'))
    pg = b.new_page(viewport={'width': 1080, 'height': 1920})
    pg.goto((here / 'shot.html').as_uri()); pg.wait_for_timeout(400)
    names = {'s1': 'intel-play-screenshot-1-objective', 's2': 'intel-play-screenshot-2-one-at-a-time',
             's3': 'intel-play-screenshot-3-scouts', 's4': 'intel-play-screenshot-4-countdown', 'fg': 'intel-play-feature-graphic'}
    for k, n in names.items():
        raw = here / f'raw-{k}.png'
        pg.locator('#' + k).screenshot(path=str(raw))
        Image.open(raw).convert('RGB').save(out / f'{n}.png'); raw.unlink()
    b.close()
