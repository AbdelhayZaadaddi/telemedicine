"""Small helper layer over python-docx following the EMSI template rules."""
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.section import WD_SECTION
from docx.enum.style import WD_STYLE_TYPE
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import os

FONT = "Times New Roman"
GREEN = RGBColor(0x1E, 0x9E, 0x4A)
DARK = RGBColor(0x28, 0x5A, 0x48)
TEAL_HEX = "4A8B8B"


def _font(run_or_style, size=None, bold=None, italic=None, color=None):
    f = run_or_style.font
    f.name = FONT
    rpr = run_or_style.element.get_or_add_rPr() if hasattr(run_or_style.element, "get_or_add_rPr") else None
    if rpr is not None:
        rfonts = rpr.find(qn("w:rFonts"))
        if rfonts is None:
            rfonts = OxmlElement("w:rFonts"); rpr.append(rfonts)
        for a in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
            rfonts.set(qn(a), FONT)
    if size: f.size = Pt(size)
    if bold is not None: f.bold = bold
    if italic is not None: f.italic = italic
    if color is not None: f.color.rgb = color


class Report:
    def __init__(self, figdir):
        self.d = Document()
        self.figdir = figdir
        self._styles()
        s = self.d.sections[0]
        s.page_width, s.page_height = Cm(21), Cm(29.7)
        s.left_margin = s.right_margin = Cm(2.5)
        s.top_margin = s.bottom_margin = Cm(2.5)
        self.chap = 0
        self.fig = 0
        self.tab = 0

    # ------------------------------------------------------------------ styles
    def _styles(self):
        st = self.d.styles
        n = st["Normal"]; _font(n, 12)
        n.paragraph_format.line_spacing = 1.5
        n.paragraph_format.space_after = Pt(6)
        n.element.rPr.rFonts.set(qn("w:eastAsia"), FONT)
        specs = {"Heading 1": (18, True, DARK, 0, 18), "Heading 2": (16, True, GREEN, 18, 8),
                 "Heading 3": (14, True, GREEN, 12, 6), "Heading 4": (12, True, DARK, 10, 4)}
        for name, (sz, b, col, before, after) in specs.items():
            h = st[name]; _font(h, sz, b, False, col)
            pf = h.paragraph_format
            pf.space_before = Pt(before); pf.space_after = Pt(after); pf.keep_with_next = True
            pf.line_spacing = 1.15
        for name, sty in [("FigureCaption", None), ("TableCaption", None)]:
            s = st.add_style(name, WD_STYLE_TYPE.PARAGRAPH); s.base_style = st["Normal"]
            _font(s, 11, True, False, None)
            s.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
            s.paragraph_format.space_after = Pt(10); s.paragraph_format.line_spacing = 1.0
        st["TableCaption"].paragraph_format.keep_with_next = True
        st["TableCaption"].paragraph_format.space_before = Pt(8)
        s = st.add_style("FrontTitle", WD_STYLE_TYPE.PARAGRAPH); s.base_style = st["Normal"]
        _font(s, 24, True, False, DARK)
        s.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
        s.paragraph_format.space_after = Pt(24); s.paragraph_format.space_before = Pt(12)
        lb = st["List Bullet"]; _font(lb, 12)
        lb.paragraph_format.line_spacing = 1.5; lb.paragraph_format.space_after = Pt(3)
        for nm in ("TOC 1", "TOC 2", "TOC 3"):
            try:
                t = st[nm]
            except KeyError:
                t = st.add_style(nm, WD_STYLE_TYPE.PARAGRAPH)
            _font(t, 12, nm == "TOC 1")
            t.paragraph_format.line_spacing = 1.15
            t.paragraph_format.left_indent = Cm({"TOC 1": 0, "TOC 2": 0.6, "TOC 3": 1.2}[nm])

    # ------------------------------------------------------------------ basics
    def p(self, text="", align=WD_ALIGN_PARAGRAPH.JUSTIFY, size=None, bold=False, italic=False, color=None,
          style=None, indent_first=True, space_after=None):
        par = self.d.add_paragraph(style=style)
        par.alignment = align
        if indent_first and align == WD_ALIGN_PARAGRAPH.JUSTIFY and style is None:
            par.paragraph_format.first_line_indent = Cm(0.8)
        if space_after is not None: par.paragraph_format.space_after = Pt(space_after)
        self._runs(par, text, size, bold, italic, color)
        return par

    def _runs(self, par, text, size=None, bold=False, italic=False, color=None):
        # **bold** inline markup
        parts = text.split("**")
        for i, part in enumerate(parts):
            if not part: continue
            r = par.add_run(part)
            _font(r, size, bold or (i % 2 == 1), italic, color)

    def bullets(self, items, level=0):
        for it in items:
            par = self.d.add_paragraph(style="List Bullet")
            par.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            if level: par.paragraph_format.left_indent = Cm(1.6 + level * 0.6)
            self._runs(par, it)

    def numbered(self, items):
        for i, it in enumerate(items, 1):
            par = self.d.add_paragraph()
            par.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            par.paragraph_format.left_indent = Cm(1.2)
            par.paragraph_format.first_line_indent = Cm(-0.6)
            par.paragraph_format.space_after = Pt(3)
            self._runs(par, f"{i}. {it}")

    def br(self):
        self.d.add_paragraph().add_run().add_break(WD_BREAK.PAGE)

    def h(self, level, text):
        par = self.d.add_heading(level=level)
        r = par.add_run(text)
        sz = {1: 18, 2: 16, 3: 14, 4: 12}[level]
        _font(r, sz, True, False, DARK if level in (1, 4) else GREEN)
        return par

    def front_title(self, text):
        self.p(text, align=WD_ALIGN_PARAGRAPH.CENTER, style="FrontTitle")

    # ------------------------------------------------------------------ figures/tables
    def figure(self, name, caption, width_cm=15.0):
        self.fig += 1
        par = self.d.add_paragraph(); par.alignment = WD_ALIGN_PARAGRAPH.CENTER
        par.paragraph_format.keep_with_next = True
        par.paragraph_format.line_spacing = 1.0
        par.add_run().add_picture(os.path.join(self.figdir, name), width=Cm(width_cm))
        c = self.d.add_paragraph(style="FigureCaption")
        r = c.add_run(f"Figure {self.chap}.{self.fig} - {caption}"); _font(r, 11, True)
        return f"{self.chap}.{self.fig}"

    def screenshots(self, pairs):
        """pairs: list of 1 or 2 (caption, image path or None). None renders a placeholder frame."""
        t = self.d.add_table(rows=2, cols=len(pairs))
        t.alignment = WD_TABLE_ALIGNMENT.CENTER
        w = Cm(7.6)
        for j, (cap, img) in enumerate(pairs):
            cell = t.cell(0, j); cell.width = w
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            cp = cell.paragraphs[0]; cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
            cp.paragraph_format.line_spacing = 1.0; cp.paragraph_format.keep_with_next = True
            if img:
                cp.add_run().add_picture(img, width=Cm(4.8))
            else:
                self._cell_border(cell, "dashed", "4A8B8B", 12)
                trPr = t.rows[0]._tr.get_or_add_trPr()
                if not trPr.findall(qn("w:trHeight")):
                    hh = OxmlElement("w:trHeight"); hh.set(qn("w:val"), "6520"); hh.set(qn("w:hRule"), "exact"); trPr.append(hh)
                r = cp.add_run("[ Insérer ici la capture d'écran ]"); _font(r, 10, False, True, RGBColor(0x88, 0x88, 0x88))
            self.fig += 1
            c2 = t.cell(1, j); c2.width = w
            q = c2.paragraphs[0]; q.style = self.d.styles["FigureCaption"]
            r = q.add_run(f"Figure {self.chap}.{self.fig} - {cap}"); _font(r, 10.5, True)
        # keep the image row and caption row on the same page
        for row in t.rows:
            trPr = row._tr.get_or_add_trPr(); cs = OxmlElement("w:cantSplit"); cs.set(qn("w:val"), "true"); trPr.insert(0, cs)
        self.d.add_paragraph().paragraph_format.space_after = Pt(2)

    def _cell_border(self, cell, val="single", color="000000", sz=6):
        tcPr = cell._tc.get_or_add_tcPr()
        b = OxmlElement("w:tcBorders")
        for side in ("top", "left", "bottom", "right"):
            e = OxmlElement(f"w:{side}"); e.set(qn("w:val"), val); e.set(qn("w:sz"), str(sz)); e.set(qn("w:color"), color)
            b.append(e)
        tcPr.insert_element_before(b, "w:shd","w:noWrap","w:tcMar","w:textDirection","w:tcFitText","w:vAlign","w:hideMark","w:headers","w:cellIns","w:cellDel","w:cellMerge","w:tcPrChange")

    def _shade(self, cell, hexcol):
        tcPr = cell._tc.get_or_add_tcPr()
        sh = OxmlElement("w:shd"); sh.set(qn("w:val"), "clear"); sh.set(qn("w:color"), "auto"); sh.set(qn("w:fill"), hexcol)
        tcPr.insert_element_before(sh, "w:noWrap","w:tcMar","w:textDirection","w:tcFitText","w:vAlign","w:hideMark","w:headers","w:cellIns","w:cellDel","w:cellMerge","w:tcPrChange")

    def _word_borders(self, t, color="BFBFBF"):
        tblPr = t._tbl.tblPr
        for old in tblPr.findall(qn("w:tblBorders")): tblPr.remove(old)
        b = OxmlElement("w:tblBorders")
        for side in ("top", "left", "bottom", "right", "insideH", "insideV"):
            e = OxmlElement(f"w:{side}"); e.set(qn("w:val"), "single"); e.set(qn("w:sz"), "4"); e.set(qn("w:space"), "0"); e.set(qn("w:color"), color)
            b.append(e)
        tblPr.insert_element_before(b, "w:shd", "w:tblLayout", "w:tblCellMar", "w:tblLook", "w:tblCaption", "w:tblDescription", "w:tblPrChange")
        mar = OxmlElement("w:tblCellMar")
        for side, v in (("top", 70), ("left", 100), ("bottom", 70), ("right", 100)):
            e = OxmlElement(f"w:{side}"); e.set(qn("w:w"), str(v)); e.set(qn("w:type"), "dxa"); mar.append(e)
        tblPr.insert_element_before(mar, "w:tblLook", "w:tblCaption", "w:tblDescription", "w:tblPrChange")

    def _hdr_bottom(self, cell, color="1F3864"):
        tcPr = cell._tc.get_or_add_tcPr()
        b = OxmlElement("w:tcBorders")
        e = OxmlElement("w:bottom"); e.set(qn("w:val"), "single"); e.set(qn("w:sz"), "12"); e.set(qn("w:color"), color); b.append(e)
        tcPr.insert_element_before(b, "w:shd","w:noWrap","w:tcMar","w:textDirection","w:tcFitText","w:vAlign","w:hideMark","w:headers","w:cellIns","w:cellDel","w:cellMerge","w:tcPrChange")

    def table(self, caption, header, rows, widths=None, size=10.5):
        if caption:
            self.tab += 1
            c = self.d.add_paragraph(style="TableCaption")
            r = c.add_run(f"Tableau {self.chap}.{self.tab} - {caption}"); _font(r, 11, True)
        t = self.d.add_table(rows=1 + len(rows), cols=len(header))
        t.style = self.d.styles["Table Grid"]; t.alignment = WD_TABLE_ALIGNMENT.CENTER
        self._word_borders(t)
        total = 16.0
        widths = widths or [total / len(header)] * len(header)
        for i, htxt in enumerate(header):
            cell = t.cell(0, i); cell.width = Cm(widths[i]); self._hdr_bottom(cell)
            par = cell.paragraphs[0]; par.paragraph_format.line_spacing = 1.0; par.paragraph_format.space_after = Pt(2)
            rr = par.add_run(htxt); _font(rr, size, True, False, RGBColor(0x1F, 0x38, 0x64))
        # repeat header
        trPr = t.rows[0]._tr.get_or_add_trPr(); th = OxmlElement("w:tblHeader"); th.set(qn("w:val"), "true"); trPr.append(th)
        for ri, row in enumerate(rows, 1):
            for ci, val in enumerate(row):
                cell = t.cell(ri, ci); cell.width = Cm(widths[ci])
                if ri % 2 == 1: self._shade(cell, "F2F2F2")
                lines = val.split("\n")
                par = cell.paragraphs[0]
                for k, ln in enumerate(lines):
                    if k: par = cell.add_paragraph()
                    par.paragraph_format.line_spacing = 1.0; par.paragraph_format.space_after = Pt(2)
                    self._runs(par, ln, size)
        self.d.add_paragraph().paragraph_format.space_after = Pt(0)
        return t

    def usecase_table(self, caption, rows):
        self.tab += 1
        c = self.d.add_paragraph(style="TableCaption")
        r = c.add_run(f"Tableau {self.chap}.{self.tab} - {caption}"); _font(r, 11, True)
        t = self.d.add_table(rows=len(rows), cols=2); t.style = self.d.styles["Table Grid"]
        t.alignment = WD_TABLE_ALIGNMENT.CENTER
        self._word_borders(t)
        for i, (k, v) in enumerate(rows):
            a, b = t.cell(i, 0), t.cell(i, 1)
            a.width, b.width = Cm(4.2), Cm(11.8)
            if i % 2 == 0: self._shade(a, "F2F2F2"); self._shade(b, "F2F2F2")
            pa = a.paragraphs[0]; pa.paragraph_format.line_spacing = 1.0
            ra = pa.add_run(k); _font(ra, 10.5, True, False, RGBColor(0x1F, 0x38, 0x64))
            items = v if isinstance(v, list) else [v]
            par = b.paragraphs[0]
            for j, it in enumerate(items):
                if j: par = b.add_paragraph()
                par.paragraph_format.line_spacing = 1.0; par.paragraph_format.space_after = Pt(2)
                self._runs(par, (f"{j+1}. " if isinstance(v, list) and len(items) > 1 else "") + it, 10.5)
        self.d.add_paragraph().paragraph_format.space_after = Pt(0)

    def code(self, text):
        t = self.d.add_table(rows=1, cols=1); t.alignment = WD_TABLE_ALIGNMENT.CENTER
        cell = t.cell(0, 0); cell.width = Cm(16); self._shade(cell, "F4F6F6"); self._cell_border(cell, "single", "B0BEC5", 6)
        lines = text.strip("\n").split("\n")
        par = cell.paragraphs[0]
        for k, ln in enumerate(lines):
            if k: par = cell.add_paragraph()
            par.paragraph_format.line_spacing = 1.0; par.paragraph_format.space_after = Pt(0)
            r = par.add_run(ln if ln else " "); r.font.name = "Consolas"; r.font.size = Pt(9)
            r._element.rPr.rFonts.set(qn("w:hAnsi"), "Consolas")
        self.d.add_paragraph().paragraph_format.space_after = Pt(0)

    # ------------------------------------------------------------------ fields / sections
    def field(self, par, instr, placeholder=""):
        r = par.add_run(); f1 = OxmlElement("w:fldChar"); f1.set(qn("w:fldCharType"), "begin"); r._r.append(f1)
        r2 = par.add_run(); it = OxmlElement("w:instrText"); it.set(qn("xml:space"), "preserve"); it.text = instr; r2._r.append(it)
        r3 = par.add_run(); f2 = OxmlElement("w:fldChar"); f2.set(qn("w:fldCharType"), "separate"); r3._r.append(f2)
        r4 = par.add_run(placeholder); _font(r4, 12, False, True)
        r5 = par.add_run(); f3 = OxmlElement("w:fldChar"); f3.set(qn("w:fldCharType"), "end"); r5._r.append(f3)

    def cover_page(self, path):
        """Image pleine page (page de garde), dans une section sans marges."""
        s = self.d.sections[0]
        self._margins = (s.left_margin, s.right_margin, s.top_margin, s.bottom_margin, s.header_distance, s.footer_distance)
        s.left_margin = s.right_margin = s.top_margin = s.bottom_margin = Cm(0)
        s.header_distance = s.footer_distance = Cm(0)
        par = self.d.add_paragraph()
        pf = par.paragraph_format; pf.space_before = pf.space_after = Pt(0); pf.line_spacing = 1.0
        par.add_run().add_picture(path, width=Cm(20.9))
        self._cover_par = par

    def new_section(self, fmt, start=1):
        sec = self.d.add_section(WD_SECTION.NEW_PAGE)
        cover = getattr(self, "_cover_par", None)
        if cover is not None:
            # le paragraphe vide qui porte la fin de section passerait sur une 2e page : on la déplace dans celui de l'image
            body = self.d.element.body
            brk = [p for p in body.findall(qn("w:p")) if p.find(qn("w:pPr") + "/" + qn("w:sectPr")) is not None][-1]
            cover._p.get_or_add_pPr().append(brk.find(qn("w:pPr")).find(qn("w:sectPr")))
            body.remove(brk)
            sec.left_margin, sec.right_margin, sec.top_margin, sec.bottom_margin, sec.header_distance, sec.footer_distance = self._margins
            self._cover_par = None
        sectPr = sec._sectPr
        for old in sectPr.findall(qn("w:pgNumType")): sectPr.remove(old)
        pg = OxmlElement("w:pgNumType"); pg.set(qn("w:fmt"), fmt); pg.set(qn("w:start"), str(start)); sectPr.insert_element_before(pg, "w:cols","w:formProt","w:vAlign","w:noEndnote","w:titlePg","w:textDirection","w:bidi","w:rtlGutter","w:docGrid","w:printerSettings","w:sectPrChange")
        return sec

    def header_footer(self, sec, header_text):
        sec.header.is_linked_to_previous = False
        sec.footer.is_linked_to_previous = False
        hp = sec.header.paragraphs[0]; hp.text = ""
        hp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        r = hp.add_run(header_text); _font(r, 9, False, True, RGBColor(0x55, 0x55, 0x55))
        pPr = hp._p.get_or_add_pPr(); bdr = OxmlElement("w:pBdr"); b = OxmlElement("w:bottom")
        b.set(qn("w:val"), "single"); b.set(qn("w:sz"), "6"); b.set(qn("w:color"), "1E9E4A"); b.set(qn("w:space"), "1")
        bdr.append(b); pPr.insert_element_before(bdr, "w:shd","w:tabs","w:suppressAutoHyphens","w:kinsoku","w:wordWrap","w:overflowPunct","w:topLinePunct","w:autoSpaceDE","w:autoSpaceDN","w:bidi","w:adjustRightInd","w:snapToGrid","w:spacing","w:ind","w:contextualSpacing","w:mirrorIndents","w:suppressOverlap","w:jc","w:textDirection","w:textAlignment","w:textboxTightWrap","w:outlineLvl","w:divId","w:cnfStyle","w:rPr","w:sectPr","w:pPrChange")
        fp = sec.footer.paragraphs[0]; fp.text = ""; fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
        self.field(fp, "PAGE", "1")

    def update_fields_on_open(self):
        settings = self.d.settings.element
        u = OxmlElement("w:updateFields"); u.set(qn("w:val"), "true")
        settings.insert_element_before(u, "w:hdrShapeDefaults","w:footnotePr","w:endnotePr","w:compat","w:docVars","w:rsids","m:mathPr","w:attachedSchema","w:themeFontLang","w:clrSchemeMapping","w:doNotIncludeSubdocsInStats","w:doNotAutoCompressPictures","w:forceUpgrade","w:captions","w:readModeInkLockDown","w:smartTagType","sl:schemaLibrary","w:shapeDefaults","w:doNotEmbedSmartTags","w:decimalSymbol","w:listSeparator")
        z = settings.find(qn("w:zoom"))
        if z is not None and z.get(qn("w:percent")) is None: z.set(qn("w:percent"), "100")
