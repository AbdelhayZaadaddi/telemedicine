"""Same report as a PDF (reportlab): python make_pdf.py figs ../Rapport_Telemedecine.pdf"""
import os, sys
here = os.path.dirname(os.path.abspath(__file__))
src = open(os.path.join(here, "build.py")).read().replace("from lib import *", "from pdflib import *")
sys.path.insert(0, here)
exec(compile(src, "build_pdf", "exec"), {"__name__": "__main__", "__file__": os.path.join(here, "build.py")})
