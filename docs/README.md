# Documentación

`manual.tex` — Manual de servicios del backend Reportes API. Cubre cada endpoint, esquemas de
petición/respuesta, autenticación JWT, errores, configuración y despliegue.

## Compilar

Requiere una distribución de TeX con `pdflatex` (TeX Live, MiKTeX o equivalente):

```bash
cd docs
make           # genera manual.pdf
make watch     # recompila automáticamente al guardar (necesita latexmk)
make clean     # borra archivos auxiliares
```

El PDF resultante (`manual.pdf`) queda en este mismo directorio. Está ignorado por git.
