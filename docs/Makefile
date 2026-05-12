TEX = pdflatex
TEXFLAGS = -interaction=nonstopmode -halt-on-error

MAIN = manual

.PHONY: all clean watch

all: $(MAIN).pdf

$(MAIN).pdf: $(MAIN).tex
	$(TEX) $(TEXFLAGS) $(MAIN).tex
	$(TEX) $(TEXFLAGS) $(MAIN).tex

watch:
	@command -v latexmk >/dev/null 2>&1 || { echo "Instala latexmk para usar 'make watch'"; exit 1; }
	latexmk -pdf -pvc $(MAIN).tex

clean:
	rm -f $(MAIN).aux $(MAIN).log $(MAIN).out $(MAIN).toc $(MAIN).fls $(MAIN).fdb_latexmk
	rm -f $(MAIN).synctex.gz
