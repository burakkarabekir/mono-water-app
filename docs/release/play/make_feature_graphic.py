import base64
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "docs" / "app-icon"))

from make_icon import bottle, defs

WIDTH = 1024
HEIGHT = 500
FLOOR = HEIGHT * 0.8
BOTTLE_HEIGHT = 400
BOTTLE_CENTER = 770
TITLE = "MonoWater"
TAGLINES = {
    "en-GB": "One tap to log a glass of water.",
    "tr-TR": "Tek dokunuşla bir bardak su kaydet.",
}
FONT = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "font" / "outfit.ttf"


def font_face():
    data = base64.b64encode(FONT.read_bytes()).decode()
    return f'<style>@font-face {{ font-family: "Outfit"; src: url(data:font/ttf;base64,{data}) format("truetype"); font-weight: 100 900; }}</style>'


def graphic(tagline):
    unit = BOTTLE_HEIGHT / 500.0
    left = BOTTLE_CENTER - 110 * unit
    top = FLOOR + 22 - 488 * unit
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{WIDTH}" viewBox="0 0 {WIDTH} {WIDTH}">
{font_face()}
{defs()}
<g transform="translate(0 {(WIDTH - HEIGHT) / 2})">
<rect width="{WIDTH}" height="{HEIGHT}" fill="url(#wall)"/>
<path d="M{BOTTLE_CENTER - 120} 0 H{BOTTLE_CENTER + 150} L{BOTTLE_CENTER + 60} {FLOOR} H{BOTTLE_CENTER - 170} Z" fill="url(#beam)"/>
<rect y="{FLOOR}" width="{WIDTH}" height="{HEIGHT - FLOOR}" fill="url(#floor)"/>
<rect y="{FLOOR}" width="{WIDTH}" height="2" fill="white" fill-opacity="0.9"/>
{bottle(left, top, unit)}
<text x="72" y="228" font-family="Outfit" font-weight="600" font-size="88" fill="#083F56">{TITLE}</text>
<text x="76" y="290" font-family="Outfit" font-weight="400" font-size="30" fill="#23434F">{tagline}</text>
</g>
</svg>'''


if __name__ == "__main__":
    out = pathlib.Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    for language, tagline in TAGLINES.items():
        (out / f"feature-graphic-{language}.svg").write_text(graphic(tagline))
