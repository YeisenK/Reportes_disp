# Reportes API

Backend REST para la app Android de reportes geolocalizados.
Stack: FastAPI + SQLAlchemy + SQLite + JWT.

## Levantar en local

```bash
cd backend
python -m venv .venv
source .venv/bin/activate           # Windows: .venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env                # editar SECRET_KEY
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

- Docs interactivas: http://localhost:8000/docs
- Health check:      http://localhost:8000/health

Desde el emulador Android se accede vía `http://10.0.2.2:8000/`.
Desde un dispositivo físico en la misma red Wi-Fi, usar la IP LAN del PC.

## Endpoints

| Método | Ruta                  | Auth   | Descripción                          |
|--------|-----------------------|--------|--------------------------------------|
| POST   | `/auth/register`      | —      | Registrar usuario                    |
| POST   | `/auth/login`         | —      | Login con email+password             |
| POST   | `/auth/refresh`       | —      | Renovar access token                 |
| GET    | `/auth/me`            | Bearer | Datos del usuario actual             |
| GET    | `/reports`            | Bearer | Listar todos los reportes            |
| POST   | `/reports`            | Bearer | Crear reporte (multipart con foto)   |
| GET    | `/reports/{id}`       | Bearer | Detalle de un reporte                |
| GET    | `/uploads/{filename}` | —      | Imagen estática                      |

### Crear reporte (multipart)

```
POST /reports
Authorization: Bearer <access_token>
Content-Type: multipart/form-data

title=Bache en la esquina
description=Hueco grande en el cruce
latitude=19.4326
longitude=-99.1332
photo=@foto.jpg
```

## Notas

- SQLite (`reports.db`) y `uploads/` se crean automáticamente al primer arranque.
- `CORS` está abierto a `*` para desarrollo; cerrarlo en producción.
- `SECRET_KEY` debe rotarse para producción.
