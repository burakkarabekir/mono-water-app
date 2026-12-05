import sys

def rgba(r, g, b, a):
    return f'stop-color="rgb({r},{g},{b})" stop-opacity="{a}"'

def white(a):
    return rgba(255, 255, 255, a)

WAVE = "M0 0 q27.5 -7 55 0 t55 0 t55 0 t55 0 V178 H0 Z"

def defs():
    wave = WAVE
    return f'''<defs>
<linearGradient id="wall" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#EDF6F8"/><stop offset="1" stop-color="#D3E8EE"/></linearGradient>
<linearGradient id="floor" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#BBD9E3"/><stop offset="1" stop-color="#DCEDF1"/></linearGradient>
<linearGradient id="beam" x1="0" y1="0" x2="0" y2="1"><stop offset="0" {white(0.85)}/><stop offset="1" {white(0.2)}/></linearGradient>
<radialGradient id="shadow"><stop offset="0" {rgba(11, 60, 82, 0.42)}/><stop offset="1" {rgba(11, 60, 82, 0)}/></radialGradient>
<linearGradient id="cap" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#0B5C7E"/><stop offset="0.2" stop-color="#1586B0"/><stop offset="0.5" stop-color="#5CBFE0"/><stop offset="0.8" stop-color="#1586B0"/><stop offset="1" stop-color="#084863"/></linearGradient>
<linearGradient id="neck" x1="0" y1="0" x2="1" y2="0"><stop offset="0" {white(0.9)}/><stop offset="0.18" {rgba(214, 240, 246, 0.6)}/><stop offset="0.6" {rgba(214, 240, 246, 0.45)}/><stop offset="1" {rgba(120, 185, 206, 0.7)}/></linearGradient>
<linearGradient id="collar" x1="0" y1="0" x2="1" y2="0"><stop offset="0" {white(0.95)}/><stop offset="0.3" {rgba(190, 225, 235, 0.85)}/><stop offset="0.48" {white(0.9)}/><stop offset="1" {rgba(150, 205, 222, 0.85)}/></linearGradient>
<linearGradient id="body" x1="0" y1="0" x2="1" y2="0"><stop offset="0" {white(0.8)}/><stop offset="0.12" {rgba(232, 246, 249, 0.6)}/><stop offset="0.6" {rgba(222, 241, 246, 0.5)}/><stop offset="1" {rgba(150, 200, 218, 0.6)}/></linearGradient>
<linearGradient id="water" x1="0" y1="0" x2="0" y2="1"><stop offset="0" {rgba(110, 200, 226, 0.75)}/><stop offset="0.5" {rgba(70, 172, 208, 0.8)}/><stop offset="1" {rgba(30, 132, 176, 0.88)}/></linearGradient>
<linearGradient id="shade" x1="0" y1="0" x2="1" y2="0"><stop offset="0" {white(0.4)}/><stop offset="0.2" {white(0)}/><stop offset="0.68" {rgba(8, 74, 102, 0)}/><stop offset="1" {rgba(8, 74, 102, 0.3)}/></linearGradient>
<clipPath id="inside"><path d="M0 120 A110 120 0 0 1 220 120 V350 A46 46 0 0 1 174 396 H46 A46 46 0 0 1 0 350 Z"/></clipPath>
</defs>'''

def bottle(left, top, unit):
    wave = WAVE
    return f'''<g transform="translate({left} {top}) scale({unit})">
<ellipse cx="110" cy="490" rx="150" ry="20" fill="url(#shadow)"/>
<rect x="76" y="40" width="68" height="70" fill="url(#neck)"/>
<rect x="66" y="46" width="88" height="11" rx="5.5" fill="url(#collar)"/>
<g transform="translate(0 92)">
<path d="M0 120 A110 120 0 0 1 220 120 V350 A46 46 0 0 1 174 396 H46 A46 46 0 0 1 0 350 Z" fill="url(#body)"/>
<g clip-path="url(#inside)">
<g transform="translate(0 218)"><path d="{wave}" fill="url(#water)"/><path d="M0 0 q27.5 -7 55 0 t55 0 t55 0 t55 0" fill="none" stroke="white" stroke-opacity="0.95" stroke-width="2.5"/><rect width="220" height="178" fill="url(#shade)"/></g>
<rect x="20" y="96" width="13" height="210" rx="6.5" fill="white" fill-opacity="0.8"/>
<rect x="40" y="116" width="4" height="150" rx="2" fill="white" fill-opacity="0.6"/>
<rect x="198" y="110" width="7" height="190" rx="3.5" fill="white" fill-opacity="0.4"/>
<circle cx="150" cy="330" r="6" fill="white" fill-opacity="0.7"/><circle cx="176" cy="300" r="4" fill="white" fill-opacity="0.7"/><circle cx="60" cy="340" r="4.5" fill="white" fill-opacity="0.7"/>
</g>
<path d="M0 120 A110 120 0 0 1 220 120 V350 A46 46 0 0 1 174 396 H46 A46 46 0 0 1 0 350 Z" fill="none" stroke="white" stroke-opacity="0.95" stroke-width="2.5"/>
</g>
<rect x="71" y="0" width="78" height="46" rx="9" fill="url(#cap)"/>
<g stroke="rgb(4,40,58)" stroke-opacity="0.3" stroke-width="2.5">{''.join(f'<line x1="{x}" y1="6" x2="{x}" y2="40"/>' for x in range(81, 146, 9))}</g>
<rect x="71" y="0" width="78" height="6" rx="3" fill="white" fill-opacity="0.35"/>
</g>'''

def icon(size, bottle_height, floor_at):
    unit = bottle_height / 500.0
    left = size / 2 - 110 * unit
    top = (size - bottle_height) / 2 - 6 * unit
    floor = size * floor_at
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="0 0 {size} {size}">
{defs()}
<rect width="{size}" height="{size}" fill="url(#wall)"/>
<path d="M{size * 0.56} 0 H{size * 0.92} L{size * 0.74} {floor} H{size * 0.38} Z" fill="url(#beam)"/>
<rect y="{floor}" width="{size}" height="{size - floor}" fill="url(#floor)"/>
<rect y="{floor}" width="{size}" height="{max(1.0, size / 512)}" fill="white" fill-opacity="0.9"/>
{bottle(left, top, unit)}
</svg>'''

if __name__ == "__main__":
    open(sys.argv[1], "w").write(icon(int(sys.argv[2]), float(sys.argv[3]), float(sys.argv[4])))
