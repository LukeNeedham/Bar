import cairosvg
from PIL import Image, ImageDraw, ImageFont
# each: (name, bg, foreground svg body in 108x108 viewport; safe zone is 21..87)
opts = [
("1-dock", "#3F51B5", '''
<rect x="22" y="42" width="64" height="24" rx="12" fill="#fff"/>
<circle cx="34" cy="54" r="7" fill="#3F51B5"/>
<circle cx="52" cy="54" r="4" fill="#3F51B5" opacity=".55"/>
<circle cx="64" cy="54" r="4" fill="#3F51B5" opacity=".55"/>
<circle cx="76" cy="54" r="4" fill="#3F51B5" opacity=".55"/>'''),
("2-waveform-bar", "#111827", '''
<g fill="#FF7A59">
<rect x="24" y="48" width="8" height="12" rx="4"/><rect x="36" y="38" width="8" height="32" rx="4"/>
<rect x="50" y="28" width="8" height="52" rx="4"/><rect x="64" y="40" width="8" height="28" rx="4"/>
<rect x="76" y="49" width="8" height="10" rx="4"/></g>'''),
("3-shelf", "#0F766E", '''
<circle cx="35" cy="46" r="9" fill="#fff"/><circle cx="54" cy="46" r="9" fill="#fff" opacity=".75"/>
<circle cx="73" cy="46" r="9" fill="#fff" opacity=".5"/>
<rect x="22" y="62" width="64" height="8" rx="4" fill="#fff"/>'''),
("4-b-notch", "#7C3AED", '''
<path fill="#fff" fill-rule="evenodd" d="M36 24h20a14 14 0 0 1 9 25 15 15 0 0 1-9 31H36z M48 36v10h8a5 5 0 0 0 0-10z M48 58v10h9a5 5 0 0 0 0-10z"/>'''),
("5-edge", "#0B1220", '''
<rect x="30" y="22" width="48" height="64" rx="10" fill="none" stroke="#fff" stroke-width="5" opacity=".9"/>
<rect x="30" y="68" width="48" height="18" rx="9" fill="#38BDF8"/>
<circle cx="54" cy="77" r="4" fill="#0B1220"/>'''),
("6-slider", "#E11D48", '''
<rect x="22" y="50" width="64" height="8" rx="4" fill="#fff" opacity=".45"/>
<rect x="22" y="50" width="38" height="8" rx="4" fill="#fff"/>
<circle cx="60" cy="54" r="13" fill="#fff"/><circle cx="60" cy="54" r="5" fill="#E11D48"/>'''),
]
def svg(bg, body, shape):
    clip = {'circle':'<clipPath id="c"><circle cx="54" cy="54" r="54"/></clipPath>',
            'sq':'<clipPath id="c"><rect width="108" height="108" rx="26"/></clipPath>'}[shape]
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="256" height="256"><defs>{clip}</defs><g clip-path="url(#c)"><rect width="108" height="108" fill="{bg}"/>{body}</g></svg>'
W=Image.new("RGB",(3*280,2*310),"#f4f4f6"); d=ImageDraw.Draw(W)
for i,(n,bg,b) in enumerate(opts):
    open(f"{n}.svg","w").write(svg(bg,b,'circle'))
    cairosvg.svg2png(bytestring=svg(bg,b,'circle').encode(),write_to=f"{n}.png",output_width=512,output_height=512)
    im=Image.open(f"{n}.png").convert("RGBA").resize((256,256))
    x,y=(i%3)*280+12,(i//3)*310+10
    W.paste(im,(x,y),im); d.text((x+4,y+266),n,fill="#222")
W.save("overview.png")
