"""PDF backend with the same API as lib.Report, built on reportlab (pure Python)."""
import os, re, types
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import cm
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_LEFT, TA_CENTER, TA_RIGHT, TA_JUSTIFY
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.fonts import addMapping
from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame, NextPageTemplate, Paragraph, Spacer, PageBreak, Image,
                                Table, TableStyle, KeepTogether, Preformatted, Flowable, CondPageBreak)
from reportlab.platypus.tableofcontents import TableOfContents
from PIL import Image as PILImage

FONT = "Times New Roman"
GREEN = RGBColor(0x1E, 0x9E, 0x4A)
DARK = RGBColor(0x28, 0x5A, 0x48)

SUP = "/System/Library/Fonts/Supplemental/"
pdfmetrics.registerFont(TTFont("TNR", SUP + "Times New Roman.ttf"))
pdfmetrics.registerFont(TTFont("TNR-B", SUP + "Times New Roman Bold.ttf"))
pdfmetrics.registerFont(TTFont("TNR-I", SUP + "Times New Roman Italic.ttf"))
pdfmetrics.registerFont(TTFont("TNR-BI", SUP + "Times New Roman Bold Italic.ttf"))
addMapping("TNR", 0, 0, "TNR"); addMapping("TNR", 1, 0, "TNR-B"); addMapping("TNR", 0, 1, "TNR-I"); addMapping("TNR", 1, 1, "TNR-BI")
pdfmetrics.registerFont(TTFont("CNR", SUP + "Courier New.ttf"))

ALIGN = {WD_ALIGN_PARAGRAPH.LEFT: TA_LEFT, WD_ALIGN_PARAGRAPH.CENTER: TA_CENTER,
         WD_ALIGN_PARAGRAPH.RIGHT: TA_RIGHT, WD_ALIGN_PARAGRAPH.JUSTIFY: TA_JUSTIFY, None: TA_LEFT}
HALIGN = {TA_LEFT: "LEFT", TA_CENTER: "CENTER", TA_RIGHT: "RIGHT", TA_JUSTIFY: "LEFT"}
TEAL = colors.HexColor("#4A8B8B")


def hexc(c):
    return colors.HexColor("#" + str(c)) if c is not None else colors.black


def esc(text):
    text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    parts = text.split("**")
    return "".join(f"<b>{p}</b>" if i % 2 else p for i, p in enumerate(parts))


def roman(n):
    out = ""
    for v, s in [(1000, "m"), (900, "cm"), (500, "d"), (400, "cd"), (100, "c"), (90, "xc"), (50, "l"), (40, "xl"),
                 (10, "x"), (9, "ix"), (5, "v"), (4, "iv"), (1, "i")]:
        while n >= v: out += s; n -= v
    return out


def style(name, size=12, bold=False, italic=False, color=None, align=TA_JUSTIFY, leading=None, before=0, after=6,
          first=0, left=0, kwn=0):
    font = "TNR-BI" if bold and italic else "TNR-B" if bold else "TNR-I" if italic else "TNR"
    return ParagraphStyle(name, fontName=font, fontSize=size, leading=leading or size * 1.45, textColor=hexc(color),
                          alignment=align, spaceBefore=before, spaceAfter=after, firstLineIndent=first,
                          leftIndent=left, keepWithNext=kwn)


# --------------------------------------------------------------------------- deferred docx-like objects

class _HeadTable(KeepTogether):
    """Heading/caption + table: moves to the next page only when less than MIN remains,
    otherwise lets the table split across pages (avoids large blank areas)."""
    MIN = 6 * cm
    def split(self, aW, aH):
        if getattr(self, "_wrapInfo", None) != (aW, aH): self.wrap(aW, aH)
        if self._H <= aH or aH >= self.MIN:
            return self._content[:]
        return [self.FrameBreak()] + self._content[:]


def _group_tables(fl):
    out = []
    for f in fl:
        if isinstance(f, Table):
            run = []
            while out and getattr(out[-1], "style", None) is not None and getattr(out[-1].style, "keepWithNext", 0) and isinstance(out[-1], Paragraph):
                run.insert(0, out.pop())
            if run:
                for p in run: p.keepWithNext = 0
                out.append(_HeadTable(run + [f])); continue
        out.append(f)
    return out

class _Run:
    def __init__(self, text=""):
        self.text, self.size, self.bold, self.italic, self.color, self.picture = text, None, False, False, None, None

    def add_picture(self, path, width=None):
        self.picture = (path, width)

    def add_break(self, *_):
        self.picture = "BREAK"


class _Para:
    def __init__(self, level=None):
        self.level, self.runs, self.alignment, self.consumed = level, [], None, False
        self.paragraph_format = types.SimpleNamespace()

    def add_run(self, text=""):
        r = _Run(text); self.runs.append(r); return r


def _font(run, size=None, bold=None, italic=None, color=None):
    if not isinstance(run, _Run): return
    if size: run.size = size
    if bold is not None: run.bold = bold
    if italic is not None: run.italic = italic
    if color is not None: run.color = color


class _Doc:
    def __init__(self, rep):
        self.rep = rep
        self.core_properties = types.SimpleNamespace()

    def add_paragraph(self, *a, **k):
        p = _Para(); self.rep.story.append(p); return p

    def add_heading(self, level=1):
        p = _Para(level); self.rep.story.append(p); return p

    def save(self, path):
        self.rep.build(path, getattr(self.core_properties, "title", ""), getattr(self.core_properties, "author", ""))


# --------------------------------------------------------------------------- flowable markers
class _Marker(Flowable):
    """Zero-size flowable carrying an action for afterFlowable."""
    def __init__(self, **kw):
        super().__init__(); self.__dict__.update(kw)

    def wrap(self, *a): return (0, 0)

    def draw(self): pass


class _HRule(Flowable):
    def __init__(self, width, thick, color):
        super().__init__(); self.w, self.t, self.c = width, thick, color

    def wrap(self, aw, ah): return (aw, self.t + 4)

    def draw(self):
        self.canv.setStrokeColor(self.c); self.canv.setLineWidth(self.t)
        self.canv.line(0, 2, self._width if hasattr(self, "_width") else self.w, 2)


class _TOC(TableOfContents):
    def __init__(self, kind, **kw):
        super().__init__(**kw); self.kind = kind

    def notify(self, kind, stuff):
        if kind == self.kind: self.addEntry(*stuff)


class _Doc_T(BaseDocTemplate):
    def __init__(self, path, rep, **kw):
        super().__init__(path, **kw); self.rep = rep
        frame = Frame(2.5 * cm, 2.5 * cm, 16 * cm, 24.7 * cm, id="f", leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0)
        main = PageTemplate("main", [frame], onPageEnd=self._decorate)
        if rep.cover:
            def _cover(canv, doc, path=rep.cover):
                canv.drawImage(path, 0, 0, A4[0], A4[1])
            self.addPageTemplates([PageTemplate("cover", [Frame(2.5 * cm, 2.5 * cm, 16 * cm, 24.7 * cm, id="c")], onPage=_cover), main])
        else:
            self.addPageTemplates([main])
        self.n = 0

    def beforeDocument(self):
        self.sec = None; self.n = 0; self.marks = 0

    def _decorate(self, canv, doc):
        if not self.sec: return
        fmt, start = self.sec
        num = canv.getPageNumber() - start + 1
        canv.saveState()
        canv.setFont("TNR-I", 9); canv.setFillColor(colors.HexColor("#555555"))
        canv.drawRightString(18.5 * cm, A4[1] - 1.6 * cm, self.rep.header_text)
        canv.setStrokeColor(colors.HexColor("#1E9E4A")); canv.setLineWidth(0.75)
        canv.line(2.5 * cm, A4[1] - 1.72 * cm, 18.5 * cm, A4[1] - 1.72 * cm)
        canv.setFont("TNR", 11); canv.setFillColor(colors.black)
        canv.drawCentredString(A4[0] / 2, 1.4 * cm, roman(num) if fmt == "lowerRoman" else str(num))
        canv.restoreState()

    def afterFlowable(self, f):
        if isinstance(f, _Marker) and getattr(f, "section", None):
            self.sec = (f.section, self.page)
            return
        toc = getattr(f, "_toc", None)
        if toc:
            kind, level, text = toc
            self.marks += 1
            key = f"k{self.marks}"
            self.canv.bookmarkPage(key)
            if kind == "TOCEntry":
                self.canv.addOutlineEntry(text, key, level=level, closed=level > 0)
            shown = self.page - self.sec[1] + 1 if self.sec else self.page
            self.notify(kind, (level, text, roman(shown) if self.sec and self.sec[0] == "lowerRoman" else shown, key))


# --------------------------------------------------------------------------- report
class Report:
    def __init__(self, figdir):
        global _CURRENT
        _CURRENT = self
        self.figdir = figdir
        self.story = []
        self.d = _Doc(self)
        self.chap = self.fig = self.tab = 0
        self.header_text = ""
        self.cover = None
        self.body = style("body", first=0.8 * cm)
        self.h_styles = {1: style("h1", 18, True, color=DARK, align=TA_LEFT, before=0, after=18, kwn=1, leading=22),
                         2: style("h2", 16, True, color=GREEN, align=TA_LEFT, before=18, after=8, kwn=1, leading=20),
                         3: style("h3", 14, True, color=GREEN, align=TA_LEFT, before=12, after=6, kwn=1, leading=18),
                         4: style("h4", 12, True, color=DARK, align=TA_LEFT, before=10, after=4, kwn=1, leading=15)}
        self.cap = style("cap", 11, True, align=TA_CENTER, after=10, leading=13)
        self.tcap = style("tcap", 11, True, align=TA_CENTER, before=8, after=4, leading=13, kwn=1)

    # basics
    def p(self, text="", align=WD_ALIGN_PARAGRAPH.JUSTIFY, size=None, bold=False, italic=False, color=None,
          style=None, indent_first=True, space_after=None):
        a = ALIGN[align]
        st = globals()["style"]("p", size or 12, bold, italic, color, a,
                                first=0.8 * cm if (indent_first and a == TA_JUSTIFY and style is None) else 0,
                                after=6 if space_after is None else space_after)
        self.story.append(Paragraph(esc(text) if text else "&nbsp;", st))

    def bullets(self, items, level=0):
        st = style("bul", left=(0.9 + level * 0.6) * cm, after=3)
        for it in items:
            self.story.append(Paragraph(esc(it), st, bulletText="•"))

    def numbered(self, items):
        st = style("num", left=1.2 * cm, first=-0.6 * cm, after=3)
        for i, it in enumerate(items, 1):
            self.story.append(Paragraph(esc(f"{i}. {it}"), st))

    def br(self):
        self.story.append(PageBreak())

    def h(self, level, text):
        para = Paragraph(esc(text), self.h_styles[level])
        para._toc = ("TOCEntry", level - 1, text)
        self.story.append(para)

    def front_title(self, text):
        self.story.append(Paragraph(esc(text), style("ft", 24, True, color=DARK, align=TA_CENTER, before=12, after=24, leading=28)))

    def green_bar(self, width_pt=6):
        self.story.append(_HRule(16 * cm, width_pt, colors.HexColor("#1E9E4A")))
        self.story.append(Spacer(1, 6))

    # figures / tables
    def _img(self, path, width_cm, max_h=None):
        w, h = PILImage.open(path).size
        W = width_cm * cm; H = W * h / w
        if max_h and H > max_h: H = max_h; W = H * w / h
        return Image(path, W, H)

    def figure(self, name, caption, width_cm=15.0):
        self.fig += 1
        img = self._img(os.path.join(self.figdir, name), width_cm, 21 * cm)
        cap = Paragraph(esc(f"Figure {self.chap}.{self.fig} - {caption}"), self.cap)
        cap._toc = ("FigEntry", 0, f"Figure {self.chap}.{self.fig} - {caption}")
        self.story.append(KeepTogether([Spacer(1, 4), img, Spacer(1, 4), cap]))

    def screenshots(self, pairs):
        imgs, caps = [], []
        for cap, img in pairs:
            self.fig += 1
            imgs.append(self._img(img, 4.8) if img else Paragraph("[ capture ]", self.cap))
            c = Paragraph(esc(f"Figure {self.chap}.{self.fig} - {cap}"), style("sc", 10.5, True, align=TA_CENTER, after=0, leading=12.5))
            c._toc = ("FigEntry", 0, f"Figure {self.chap}.{self.fig} - {cap}")
            caps.append(c)
        n = len(pairs)
        t = Table([imgs, caps], colWidths=[7.6 * cm] * n)
        t.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER"), ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                               ("TOPPADDING", (0, 1), (-1, 1), 6)]))
        # captions are inside a table, so register them via markers after it
        self.story.append(KeepTogether([t]))
        for c in caps:
            m = _Marker(); m._toc = c._toc; self.story.append(m)
        self.story.append(Spacer(1, 8))

    def table(self, caption, header, rows, widths=None, size=10.5):
        out = []
        if caption:
            self.tab += 1
            c = Paragraph(esc(f"Tableau {self.chap}.{self.tab} - {caption}"), self.tcap)
            c._toc = ("TabEntry", 0, f"Tableau {self.chap}.{self.tab} - {caption}")
            out.append(c)
        widths = widths or [16.0 / len(header)] * len(header)
        hs = style("th", size, True, color=RGBColor(0x1F, 0x38, 0x64), align=TA_LEFT, after=0, leading=size * 1.2)
        cs = style("td", size, align=TA_LEFT, after=0, leading=size * 1.2)
        data = [[Paragraph(esc(h), hs) for h in header]]
        for row in rows:
            data.append([[Paragraph(esc(ln) if ln else "&nbsp;", cs) for ln in v.split("\n")] for v in row])
        t = Table(data, colWidths=[w * cm for w in widths], repeatRows=1, splitInRow=1)
        ts = [("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#BFBFBF")),
              ("LINEBELOW", (0, 0), (-1, 0), 1.5, colors.HexColor("#1F3864")),
              ("VALIGN", (0, 0), (-1, -1), "TOP"), ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
              ("LEFTPADDING", (0, 0), (-1, -1), 5), ("RIGHTPADDING", (0, 0), (-1, -1), 5)]
        for i in range(1, len(data), 2):
            ts.append(("BACKGROUND", (0, i), (-1, i), colors.HexColor("#F2F2F2")))
        t.setStyle(TableStyle(ts))
        out.append(t)
        self.story.extend(out); self.story.append(Spacer(1, 10))
        return t

    def usecase_table(self, caption, rows):
        self.tab += 1
        c = Paragraph(esc(f"Tableau {self.chap}.{self.tab} - {caption}"), self.tcap)
        c._toc = ("TabEntry", 0, f"Tableau {self.chap}.{self.tab} - {caption}")
        ks = style("uk", 10.5, True, color=RGBColor(0x1F, 0x38, 0x64), align=TA_LEFT, after=0, leading=12.6)
        vs = style("uv", 10.5, align=TA_LEFT, after=2, leading=12.6)
        data = []
        for k, v in rows:
            items = v if isinstance(v, list) else [v]
            cell = [Paragraph(esc((f"{j+1}. " if isinstance(v, list) and len(items) > 1 else "") + it), vs) for j, it in enumerate(items)]
            data.append([Paragraph(esc(k), ks), cell])
        t = Table(data, colWidths=[4.2 * cm, 11.8 * cm], splitInRow=1)
        uts = [("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#BFBFBF")), ("VALIGN", (0, 0), (-1, -1), "TOP"),
               ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4), ("LEFTPADDING", (0, 0), (-1, -1), 5)]
        for i in range(0, len(data), 2):
            uts.append(("BACKGROUND", (0, i), (-1, i), colors.HexColor("#F2F2F2")))
        t.setStyle(TableStyle(uts))
        self.story.extend([c, t, Spacer(1, 10)])

    def code(self, text):
        pre = Preformatted(text.strip("\n"), ParagraphStyle("code", fontName="CNR", fontSize=9, leading=11))
        t = Table([[pre]], colWidths=[16 * cm])
        t.setStyle(TableStyle([("BACKGROUND", (0, 0), (-1, -1), colors.HexColor("#F4F6F6")),
                               ("BOX", (0, 0), (-1, -1), 0.5, colors.HexColor("#B0BEC5")),
                               ("TOPPADDING", (0, 0), (-1, -1), 6), ("BOTTOMPADDING", (0, 0), (-1, -1), 6)]))
        self.story.extend([t, Spacer(1, 10)])

    def kv_table(self, rows):
        ks = style("kk", 12, True, color=DARK, align=TA_LEFT, after=0)
        vs = style("kv", 13, align=TA_LEFT, after=0)
        data = [[Paragraph(esc(k), ks), [Paragraph(esc(ln), vs) for ln in v.split("\n")]] for k, v in rows]
        t = Table(data, colWidths=[5 * cm, 11 * cm])
        t.setStyle(TableStyle([("VALIGN", (0, 0), (-1, -1), "TOP"), ("BOTTOMPADDING", (0, 0), (-1, -1), 6)]))
        self.story.append(t)

    # fields / sections
    def field(self, par, instr, placeholder=""):
        if isinstance(par, _Para): par.consumed = True
        lvl = [style(f"toc{i}", 12, i == 0, align=TA_LEFT, left=i * 0.6 * cm, after=2, leading=16) for i in range(3)]
        if "FigureCaption" in instr:
            toc = _TOC("FigEntry", levelStyles=[style("lf", 11, align=TA_LEFT, after=1, leading=14)])
        elif "TableCaption" in instr:
            toc = _TOC("TabEntry", levelStyles=[style("lt", 11, align=TA_LEFT, after=1, leading=14)])
        else:
            toc = _TOC("TOCEntry", levelStyles=lvl)
        toc.dotsMinLevel = 0
        self.story.append(toc)

    def cover_page(self, path):
        self.cover = path
        self.story += [NextPageTemplate("main"), Spacer(1, 1)]

    def new_section(self, fmt, start=1):
        self.story.append(PageBreak())
        self.story.append(_Marker(section=fmt))
        return fmt

    def header_footer(self, sec, header_text):
        self.header_text = header_text

    def update_fields_on_open(self):
        pass

    # build
    def _finalize(self):
        out = []
        for f in self.story:
            if not isinstance(f, _Para):
                out.append(f); continue
            if f.consumed: continue
            a = ALIGN[f.alignment]
            pics = [r.picture for r in f.runs if r.picture and r.picture != "BREAK"]
            if pics:
                for path, width in pics:
                    img = self._img(path, (width or Cm(5)) / 360000.0)
                    img.hAlign = HALIGN[a]; out.append(img)
            elif any(r.text for r in f.runs):
                r0 = f.runs[0]
                if f.level:
                    st = style("hx", r0.size or 18, True, color=r0.color or DARK, align=a, after=12, leading=(r0.size or 18) * 1.25)
                else:
                    st = style("px", r0.size or 12, r0.bold, r0.italic, r0.color, a)
                text = "".join(esc(r.text) for r in f.runs)
                para = Paragraph(text, st)
                if f.level:
                    para._toc = ("TOCEntry", f.level - 1, "".join(r.text for r in f.runs))
                out.append(para)
            else:
                out.append(Spacer(1, 18))
        return out

    def build(self, path, title="", author=""):
        doc = _Doc_T(path, self, pagesize=A4, leftMargin=2.5 * cm, rightMargin=2.5 * cm, topMargin=2.5 * cm,
                     bottomMargin=2.5 * cm, title=title, author=author)
        doc.multiBuild(_group_tables(self._finalize()))


_CURRENT = None


def green_bar(width_pt=6):
    _CURRENT.green_bar(width_pt)
