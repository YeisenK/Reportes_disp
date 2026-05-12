from pathlib import Path

from fastapi.testclient import TestClient


def _create_report(
    client: TestClient,
    auth_headers: dict,
    sample_image_bytes: bytes,
    *,
    title: str = "Bache en la avenida",
    description: str = "Hueco peligroso para motos",
    latitude: float = 19.4326,
    longitude: float = -99.1332,
    content_type: str = "image/png",
):
    return client.post(
        "/reports",
        headers=auth_headers,
        data={
            "title": title,
            "description": description,
            "latitude": str(latitude),
            "longitude": str(longitude),
        },
        files={"photo": ("evidence.png", sample_image_bytes, content_type)},
    )


def test_create_report_returns_full_payload(
    client: TestClient,
    auth_headers: dict,
    sample_image_bytes: bytes,
    uploads_dir: Path,
) -> None:
    response = _create_report(client, auth_headers, sample_image_bytes)

    assert response.status_code == 201, response.text
    body = response.json()
    assert body["title"] == "Bache en la avenida"
    assert body["description"] == "Hueco peligroso para motos"
    assert body["latitude"] == 19.4326
    assert body["longitude"] == -99.1332
    assert body["photo_url"].endswith(".png")
    assert body["user_id"] >= 1

    stored = list(uploads_dir.iterdir())
    assert len(stored) == 1
    assert stored[0].read_bytes() == sample_image_bytes


def test_create_report_rejects_unsupported_image(
    client: TestClient,
    auth_headers: dict,
    sample_image_bytes: bytes,
) -> None:
    response = _create_report(
        client, auth_headers, sample_image_bytes, content_type="application/pdf"
    )

    assert response.status_code == 415


def test_create_report_requires_auth(client: TestClient, sample_image_bytes: bytes) -> None:
    response = client.post(
        "/reports",
        data={"title": "x", "description": "y", "latitude": "0", "longitude": "0"},
        files={"photo": ("x.png", sample_image_bytes, "image/png")},
    )

    assert response.status_code == 401


def test_list_reports_returns_newest_first(
    client: TestClient,
    auth_headers: dict,
    sample_image_bytes: bytes,
) -> None:
    _create_report(client, auth_headers, sample_image_bytes, title="primero")
    _create_report(client, auth_headers, sample_image_bytes, title="segundo")

    response = client.get("/reports", headers=auth_headers)

    assert response.status_code == 200
    titles = [r["title"] for r in response.json()]
    assert titles == ["segundo", "primero"]


def test_list_reports_requires_auth(client: TestClient) -> None:
    response = client.get("/reports")

    assert response.status_code == 401


def test_get_report_returns_detail(
    client: TestClient,
    auth_headers: dict,
    sample_image_bytes: bytes,
) -> None:
    created = _create_report(client, auth_headers, sample_image_bytes).json()

    response = client.get(f"/reports/{created['id']}", headers=auth_headers)

    assert response.status_code == 200
    assert response.json()["id"] == created["id"]


def test_get_report_returns_404_for_unknown_id(
    client: TestClient,
    auth_headers: dict,
) -> None:
    response = client.get("/reports/9999", headers=auth_headers)

    assert response.status_code == 404


def test_health_endpoint_does_not_require_auth(client: TestClient) -> None:
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json() == {"status": "ok"}
