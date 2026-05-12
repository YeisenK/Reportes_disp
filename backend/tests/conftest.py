from __future__ import annotations

import os
import shutil
import tempfile
from pathlib import Path
from typing import Iterator

import pytest
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool


@pytest.fixture
def uploads_dir() -> Iterator[Path]:
    tmp = Path(tempfile.mkdtemp(prefix="reportes-uploads-"))
    try:
        yield tmp
    finally:
        shutil.rmtree(tmp, ignore_errors=True)


@pytest.fixture
def client(uploads_dir: Path) -> Iterator[TestClient]:
    os.environ["SECRET_KEY"] = "test-secret"
    os.environ["UPLOADS_DIR"] = str(uploads_dir)
    os.environ["DATABASE_URL"] = "sqlite:///:memory:"

    # Reset cached settings & module state.
    from app import config as config_module
    config_module.get_settings.cache_clear()

    # Re-create database with the shared in-memory pool so every connection sees the same data.
    from app import database

    test_engine = create_engine(
        "sqlite:///:memory:",
        connect_args={"check_same_thread": False},
        poolclass=StaticPool,
    )
    TestingSessionLocal = sessionmaker(bind=test_engine, autoflush=False, autocommit=False)
    database.engine = test_engine
    database.SessionLocal = TestingSessionLocal

    # Import models so Base.metadata knows about them, then create tables.
    from app import models  # noqa: F401
    database.Base.metadata.create_all(bind=test_engine)

    # Re-import main with the patched engine.
    import importlib

    if "app.main" in list(importlib.sys.modules):
        del importlib.sys.modules["app.main"]
    from app.main import app  # noqa: WPS433

    # Override get_db so every endpoint uses the test session.
    def override_get_db():
        session = TestingSessionLocal()
        try:
            yield session
        finally:
            session.close()

    app.dependency_overrides[database.get_db] = override_get_db

    with TestClient(app) as test_client:
        yield test_client

    app.dependency_overrides.clear()


@pytest.fixture
def registered_user(client: TestClient) -> dict:
    payload = {"name": "Tester", "email": "tester@example.com", "password": "secret123"}
    response = client.post("/auth/register", json=payload)
    assert response.status_code == 201, response.text
    data = response.json()
    return {
        "user": data["user"],
        "access_token": data["access_token"],
        "refresh_token": data["refresh_token"],
        "credentials": payload,
    }


@pytest.fixture
def auth_headers(registered_user: dict) -> dict:
    return {"Authorization": f"Bearer {registered_user['access_token']}"}


@pytest.fixture
def sample_image_bytes() -> bytes:
    # Minimal 1x1 PNG.
    return (
        b"\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR\x00\x00\x00\x01\x00\x00\x00\x01\x08\x06"
        b"\x00\x00\x00\x1f\x15\xc4\x89\x00\x00\x00\nIDATx\x9cc\x00\x01\x00\x00\x05"
        b"\x00\x01\r\n-\xb4\x00\x00\x00\x00IEND\xaeB`\x82"
    )
