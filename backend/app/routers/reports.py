import uuid
from pathlib import Path

from fastapi import APIRouter, Depends, File, Form, HTTPException, Request, UploadFile, status
from sqlalchemy.orm import Session

from ..config import get_settings
from ..database import get_db
from ..deps import get_current_user
from ..models import Report, User
from ..schemas import ReportOut

router = APIRouter(prefix="/reports", tags=["reports"])

_ALLOWED_CONTENT_TYPES = {"image/jpeg", "image/jpg", "image/png", "image/webp"}
_EXTENSIONS = {
    "image/jpeg": ".jpg",
    "image/jpg": ".jpg",
    "image/png": ".png",
    "image/webp": ".webp",
}


def _photo_url(request: Request, filename: str) -> str:
    return str(request.url_for("uploads", path=filename))


def _to_out(report: Report, request: Request) -> ReportOut:
    return ReportOut(
        id=report.id,
        title=report.title,
        description=report.description,
        latitude=report.latitude,
        longitude=report.longitude,
        photo_url=_photo_url(request, report.photo_filename),
        created_at=report.created_at,
        user_id=report.user_id,
    )


@router.get("", response_model=list[ReportOut])
def list_reports(
    request: Request,
    db: Session = Depends(get_db),
    current: User = Depends(get_current_user),
) -> list[ReportOut]:
    reports = db.query(Report).order_by(Report.created_at.desc(), Report.id.desc()).all()
    return [_to_out(r, request) for r in reports]


@router.post("", response_model=ReportOut, status_code=status.HTTP_201_CREATED)
async def create_report(
    request: Request,
    title: str = Form(..., min_length=1, max_length=160),
    description: str = Form(..., min_length=1, max_length=2000),
    latitude: float = Form(...),
    longitude: float = Form(...),
    photo: UploadFile = File(...),
    db: Session = Depends(get_db),
    current: User = Depends(get_current_user),
) -> ReportOut:
    content_type = (photo.content_type or "").lower()
    if content_type not in _ALLOWED_CONTENT_TYPES:
        raise HTTPException(status_code=status.HTTP_415_UNSUPPORTED_MEDIA_TYPE, detail="Unsupported image type")

    extension = _EXTENSIONS[content_type]
    filename = f"{uuid.uuid4().hex}{extension}"
    uploads_path = Path(get_settings().uploads_dir)
    uploads_path.mkdir(parents=True, exist_ok=True)
    destination = uploads_path / filename
    contents = await photo.read()
    if not contents:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Empty photo")
    destination.write_bytes(contents)

    report = Report(
        user_id=current.id,
        title=title.strip(),
        description=description.strip(),
        latitude=latitude,
        longitude=longitude,
        photo_filename=filename,
    )
    db.add(report)
    db.commit()
    db.refresh(report)
    return _to_out(report, request)


@router.get("/{report_id}", response_model=ReportOut)
def get_report(
    report_id: int,
    request: Request,
    db: Session = Depends(get_db),
    current: User = Depends(get_current_user),
) -> ReportOut:
    report = db.get(Report, report_id)
    if report is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Report not found")
    return _to_out(report, request)
