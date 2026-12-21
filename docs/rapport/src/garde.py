"""Page de garde selon template.doc (modèle EMSI fourni), redessinée en 300 dpi.
Positions en points (A4 595 x 842), relevées sur template.doc : formes lues dans le
fichier, textes mesurés sur son aperçu."""
import sys
from PIL import Image, ImageDraw, ImageFont

OUT = sys.argv[1] if len(sys.argv) > 1 else "figs/garde.png"
HERE = __file__.rsplit("/", 1)[0]
SUP = "/System/Library/Fonts/Supplemental/"
TB, TR = SUP + "Trebuchet MS Bold.ttf", SUP + "Trebuchet MS.ttf"
NB, NR = SUP + "Times New Roman Bold.ttf", SUP + "Times New Roman.ttf"

K = 300 / 72
W, H = round(595.28 * K), round(841.89 * K)
INK = "#111111"
img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)
P = lambda v: round(v * K)


def F(path, size):
    return ImageFont.truetype(path, P(size))


def fit(path, s, width):
    return 100 * width / (F(path, 100).getlength(s) / K)


def text(x, y, s, f, anchor="ls", c=INK):
    d.text((P(x), P(y)), s, font=f, fill=c, anchor=anchor)


def wrap(s, f, width):
    lines, cur = [], ""
    for w_ in s.split():
        t = (cur + " " + w_).strip()
        if f.getlength(t) / K > width:
            lines.append(cur); cur = w_
        else:
            cur = t
    return lines + [cur]


# Logo EMSI
emsi = Image.open(f"{HERE}/figs/emsi_hd.png").convert("RGB")
emsi = emsi.crop(emsi.convert("L").point(lambda v: 255 if v < 235 else 0).getbbox())
ew = P(230)
emsi = emsi.resize((ew, round(emsi.height * ew / emsi.width)), Image.LANCZOS)
img.paste(emsi, ((W - ew) // 2, P(40)))

# Titre et année
text(297.5, 160, "RAPPORT DE PROJET", F(TB, 32), "ms")
text(297.5, 192, "Année 2026-2027", F(TB, 18), "ms")

# Thème
text(64, 245, "Thème :", F(NB, 28))
th = F(NB, 20)
for i, s in enumerate(wrap("Conception et réalisation d'une application web de télémédecine : rendez-vous, "
                           "salle d'attente virtuelle, dossier patient et ordonnance numérique", th, 360)):
    text(64, 278 + i * 26, s, th)

# Filière
ff = F(TB, fit(TB, "Informatique et", 221.7))
for i, s in enumerate(["Ingénierie", "Informatique et", "Réseaux"]):
    text(72.7, 452 + i * 34.5, s, ff)

# Double filet
lw = max(2, P(1))
d.rectangle([P(71.7), P(638.6), P(563.3), P(644.6)], outline=INK, width=lw)

# Réalisé par / Encadré par
lab, val = F(TR, 16), F(NR, 17)
text(71.7, 700, "Réalisé par :", lab)
text(71.7, 722, "Abdelhay ZAADADDI", val)
text(71.7, 744, "Oussama CHECKROUN", val)
text(71.7, 782, "Encadré par :", lab)
text(71.7, 806, "................................................", val)

img.save(OUT, dpi=(300, 300))
print(OUT, img.size)
