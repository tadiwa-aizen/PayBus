from pathlib import Path
import re, html
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from guide_content import PAGES

ROOT=Path(__file__).resolve().parents[1]
SCREEN_ROOT=ROOT/'walkthrough_screenshots'
doc=Document()
sec=doc.sections[0]
sec.page_width=Inches(11.69);sec.page_height=Inches(8.27)
sec.top_margin=sec.bottom_margin=Inches(.55)
sec.left_margin=sec.right_margin=Inches(.65)
sec.header_distance=sec.footer_distance=Inches(.25)
for name in ['Normal','Title','Subtitle','Heading 1','Heading 2']:
    st=doc.styles[name];st.font.name='Calibri';st.font.color.rgb=RGBColor(0,0,0)
doc.styles['Normal'].font.size=Pt(11)
doc.styles['Normal'].paragraph_format.space_after=Pt(7)
doc.styles['Normal'].paragraph_format.line_spacing=1.05
doc.styles['Title'].font.size=Pt(38)
doc.styles['Heading 1'].font.size=Pt(24)
doc.styles['Heading 1'].paragraph_format.space_after=Pt(14)
doc.styles['Heading 2'].font.size=Pt(13)
doc.styles['Heading 2'].paragraph_format.space_before=Pt(8)
doc.styles['Heading 2'].paragraph_format.space_after=Pt(5)
sec.header.paragraphs[0].text='PAYBUS  /  USER GUIDE  /  VERSION 0.1.0'
sec.header.paragraphs[0].runs[0].font.size=Pt(8)
f=sec.footer.paragraphs[0];f.alignment=2
f.add_run('Paybus demonstration app  •  ')
field=OxmlElement('w:fldSimple');field.set(qn('w:instr'),'PAGE');f._p.append(field)
for r in f.runs:r.font.size=Pt(8)
tocstyle=doc.styles.add_style('TOC 1',1) if 'TOC 1' not in doc.styles else doc.styles['TOC 1']
tocstyle.font.size=Pt(9);tocstyle.paragraph_format.space_after=Pt(0);tocstyle.paragraph_format.line_spacing=1
def rich(p,s):
    for i,t in enumerate(re.split(r'\*\*(.*?)\*\*',s)):
        r=p.add_run(t);r.bold=bool(i%2)
def picture(path):
    p=doc.add_paragraph();p.paragraph_format.space_after=Pt(0);p.paragraph_format.line_spacing=Pt(1)
    inline=p.add_run().add_picture(str(path),width=Inches(2.72))._inline
    anchor=OxmlElement('wp:anchor')
    for k,v in dict(distT='0',distB='0',distL='220000',distR='0',simplePos='0',relativeHeight='0',behindDoc='0',locked='0',layoutInCell='1',allowOverlap='1').items():anchor.set(k,v)
    simple=OxmlElement('wp:simplePos');simple.set('x','0');simple.set('y','0');anchor.append(simple)
    for axis,rel in [('H','column'),('V','paragraph')]:
        pos=OxmlElement('wp:position'+axis);pos.set('relativeFrom',rel)
        child=OxmlElement('wp:align' if axis=='H' else 'wp:posOffset');child.text='right' if axis=='H' else '0';pos.append(child);anchor.append(pos)
    anchor.append(inline.find(qn('wp:extent')))
    wrap=OxmlElement('wp:wrapSquare');wrap.set('wrapText','left');anchor.append(wrap)
    for tag in ['wp:docPr','wp:cNvGraphicFramePr','a:graphic']:
        el=inline.find(qn(tag))
        if el is not None:anchor.append(el)
    inline.getparent().replace(inline,anchor)
def blocks(items):
    for kind,val in items:
        if kind=='h':doc.add_heading(val,2)
        elif kind in ('p','code'):
            p=doc.add_paragraph();rich(p,val)
            if kind=='code':
                for r in p.runs:r.font.name='Consolas';r.font.size=Pt(9.5)
        elif kind in ('steps','bullets'):
            for n,s in enumerate(val,1):
                p=doc.add_paragraph();p.paragraph_format.left_indent=Inches(.17);p.paragraph_format.first_line_indent=Inches(-.17)
                rich(p,(str(n)+'. ' if kind=='steps' else '• ')+s)
        elif kind=='table':
            headers,rows=val;t=doc.add_table(rows=1, cols=len(headers));t.style='Table Grid'
            for c,s in zip(t.rows[0].cells,headers):c.text=s
            for r in t.rows[0].cells:
                for run in r.paragraphs[0].runs:run.bold=True
            for row in rows:
                for c,s in zip(t.add_row().cells,row):c.text=s
            for row in t.rows:
                for c in row.cells:
                    for p in c.paragraphs:
                        p.paragraph_format.space_after=Pt(2);p.paragraph_format.space_before=Pt(1)
                        for r in p.runs:r.font.size=Pt(9.5)
            borders=OxmlElement('w:tblBorders')
            for side in ['top','left','bottom','right','insideH','insideV']:
                x=OxmlElement('w:'+side);x.set(qn('w:val'),'single');x.set(qn('w:sz'),'4');x.set(qn('w:color'),'D8DEDB');borders.append(x)
            t._tbl.tblPr.append(borders)
            doc.add_paragraph().paragraph_format.space_after=Pt(0)

doc.add_paragraph('Paybus user guide','Title')
doc.add_paragraph('How to operate the Android shop app','Subtitle')
doc.add_paragraph('Version 0.1.0  •  November 2026')
doc.add_paragraph('For shop owners, cashiers and the administrator of the local sync receiver.')
doc.add_paragraph('Learn how to open a shift, sell products, record payments, manage stock, handle change credit, review accounts and close the till. Each illustrated procedure uses a screenshot from the actual installed Android app.')
doc.add_heading('Use this build for training',2)
doc.add_paragraph('This is a non-transacting demonstration build with sample shop data. Card payments are simulated, EcoCash payments are recorded manually, and the local receiver does not provide bank settlement or device restoration. The guide distinguishes the working features from the broader Paybus roadmap.')
doc.add_heading('Choose your route',2)
doc.add_paragraph('New user: start with Before you start and Roles and navigation.\nCashier: focus on opening, checkout, receipts and blind cash-up.\nOwner: continue through stock, expenses, refunds, Books and exports.\nAdministrator: read offline operation, synchronization and the final receiver setup section.')
doc.add_paragraph('The screenshots use synthetic training activity. Amounts, dates and record numbers are examples. Tap or zoom an image in the HTML guide to inspect the original full-resolution capture.')
doc.add_page_break()
doc.add_paragraph('Contents','Title')
toc=OxmlElement('w:fldSimple');toc.set(qn('w:instr'),'TOC \\o "1-1" \\h \\z \\u');doc.add_paragraph()._p.append(toc)
for page in PAGES:
    chapter_heading=doc.add_heading(page['title'],1)
    chapter_heading.paragraph_format.page_break_before=True
    if page['image']:picture(SCREEN_ROOT/page['image'])
    blocks(page['blocks'])
doc.core_properties.title='Paybus user guide'
doc.core_properties.subject='Operating the Paybus Android demonstration app version 0.1.0'
for el in list(doc.styles.element.iter(qn('w:pBdr'))) + list(doc.element.iter(qn('w:pBdr'))): el.getparent().remove(el)
doc.save(ROOT/'Paybus_User_Guide.docx')

def esc(s):return re.sub(r'\*\*(.*?)\*\*',r'<strong>\1</strong>',html.escape(s))
sections=[]
for n,page in enumerate(PAGES,1):
    parts=[]
    for k,v in page['blocks']:
        if k in ('p','h','code'):
            tag={'p':'p','h':'h3','code':'pre'}[k];parts.append(f'<{tag}>{esc(v)}</{tag}>')
        elif k in ('steps','bullets'):
            tag='ol' if k=='steps' else 'ul';parts.append('<'+tag+'>'+''.join('<li>'+esc(s)+'</li>' for s in v)+'</'+tag+'>')
        else:
            headers,rows=v;parts.append('<table><thead><tr>'+''.join('<th>'+esc(s)+'</th>' for s in headers)+'</tr></thead><tbody>'+''.join('<tr>'+''.join('<td>'+esc(s)+'</td>' for s in row)+'</tr>' for row in rows)+'</tbody></table>')
    img=page['image'];pic=f'<a class="screen" href="walkthrough_screenshots/{img}" target="_blank"><img loading="lazy" src="walkthrough_screenshots/{img}" alt="Actual Paybus screen for {html.escape(page["title"])}"><span>Open full-resolution screenshot</span></a>' if img else ''
    sections.append(f'<section id="chapter-{n}"><h2>{n}. {page["title"]}</h2><div class="layout"><div>'+''.join(parts)+f'</div>{pic}</div></section>')
nav=''.join(f'<a href="#chapter-{n}">{n}. {p["title"]}</a>' for n,p in enumerate(PAGES,1))
css='''*{box-sizing:border-box}html{scroll-behavior:smooth}body{margin:0;font:16px/1.6 system-ui,sans-serif;color:#172c25;background:#f6f7f3}nav{position:fixed;width:280px;height:100vh;overflow:auto;padding:24px;background:#e6ede7}nav a{display:block;font-size:13px;padding:5px;color:#183f31}main{margin-left:280px;max-width:1300px;padding:36px}header,section{background:white;padding:32px;margin-bottom:28px;border-radius:12px}h1{font-size:44px;line-height:1.1}h2{font-size:28px;line-height:1.2}h3{font-size:19px;margin-bottom:6px}.layout{display:grid;grid-template-columns:minmax(0,1fr) 280px;gap:32px}.layout:not(:has(.screen)){display:block}.screen{align-self:start;position:sticky;top:20px}.screen img{width:100%;box-shadow:0 3px 16px #0002}.screen span{font-size:12px;color:#385649}li{margin-bottom:10px}table{border-collapse:collapse;width:100%;font-size:14px}td,th{border:1px solid #d8dedb;text-align:left;padding:10px}th{background:#edf2ed}pre{overflow:auto;background:#f1f3f0;padding:16px;font-size:13px}@media(max-width:900px){nav{position:static;width:auto;height:230px}main{margin:0;padding:14px}.layout{grid-template-columns:1fr}.screen{position:static;max-width:320px}header,section{padding:22px}}@media print{nav{display:none}main{margin:0}section{break-before:page}.screen{position:static}}'''
(ROOT/'index.html').write_text('<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Paybus user guide</title><style>'+css+'</style><nav><strong>Paybus user guide</strong>'+nav+'</nav><main><header><h1>Paybus user guide</h1><p>Version 0.1.0 · November 2026</p><p>Complete operating instructions for owners, cashiers and the local receiver administrator, illustrated with actual Android app screenshots.</p><p>This is a training prototype. Card payments are simulated; EcoCash is manually recorded. Start with the scope and roles below.</p><a href="Paybus_User_Guide.pdf">Printable PDF</a> · <a href="Paybus_User_Guide.docx">Editable Word guide</a> · <a href="screenshots.html">Full walkthrough screenshot gallery</a></header>'+''.join(sections)+'</main></html>',encoding='utf-8')
screens=sorted(p for p in SCREEN_ROOT.glob('*.png') if p.name not in {'01-closed-till.png','99-final.png'})
cards=''.join(f'<figure><a href="walkthrough_screenshots/{p.name}" target="_blank"><img loading="lazy" src="walkthrough_screenshots/{p.name}" alt="Actual Paybus screen: {html.escape(p.stem.replace("-"," "))}"></a><figcaption>{html.escape(p.stem.replace("-"," ").title())} · <a href="walkthrough_screenshots/{p.name}" target="_blank">Open full resolution</a></figcaption></figure>' for p in screens)
gallery_css='''*{box-sizing:border-box}body{margin:0;padding:24px;font:16px/1.5 system-ui,sans-serif;color:#172c25;background:#f6f7f3}header{max-width:1100px;margin:0 auto 24px}h1{font-size:36px;margin-bottom:4px}header p{color:#53665c}.grid{max-width:1600px;margin:auto;display:grid;grid-template-columns:repeat(auto-fit,minmax(250px,1fr));gap:18px}figure{margin:0;padding:12px;background:#fff;border-radius:10px;box-shadow:0 2px 10px #0001}img{display:block;width:100%;height:auto;background:#eef1ed}figcaption{font-size:13px;padding-top:8px;text-transform:capitalize}a{color:#185c43}'''
(ROOT/'screenshots.html').write_text('<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Paybus walkthrough screenshots</title><style>'+gallery_css+'</style><header><h1>Paybus walkthrough screenshots</h1><p>'+str(len(screens))+' full-resolution captures from the installed Android demo on a Pixel 3a Android 14 emulator. Every screenshot is a real app screen from the tested user walkthrough.</p><a href="index.html">Return to the illustrated user guide</a></header><main class="grid">'+cards+'</main></html>',encoding='utf-8')
print(f'Created guide with {len(PAGES)} chapters and {sum(bool(p["image"]) for p in PAGES)} illustrated chapters')
print(f'Created full-resolution gallery with {len(screens)} screenshots')


