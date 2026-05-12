from fastapi.testclient import TestClient


def test_register_returns_user_and_tokens(client: TestClient) -> None:
    response = client.post(
        "/auth/register",
        json={"name": "Ada", "email": "ada@example.com", "password": "secret123"},
    )

    assert response.status_code == 201
    body = response.json()
    assert body["user"]["email"] == "ada@example.com"
    assert body["user"]["name"] == "Ada"
    assert body["access_token"]
    assert body["refresh_token"]


def test_register_rejects_duplicate_email(client: TestClient, registered_user: dict) -> None:
    response = client.post("/auth/register", json=registered_user["credentials"])

    assert response.status_code == 409
    assert response.json()["detail"] == "Email already registered"


def test_register_validates_short_password(client: TestClient) -> None:
    response = client.post(
        "/auth/register",
        json={"name": "Short", "email": "s@example.com", "password": "12"},
    )

    assert response.status_code == 422


def test_login_with_valid_credentials(client: TestClient, registered_user: dict) -> None:
    response = client.post(
        "/auth/login",
        json={
            "email": registered_user["credentials"]["email"],
            "password": registered_user["credentials"]["password"],
        },
    )

    assert response.status_code == 200
    assert response.json()["user"]["email"] == registered_user["credentials"]["email"]


def test_login_with_invalid_password(client: TestClient, registered_user: dict) -> None:
    response = client.post(
        "/auth/login",
        json={"email": registered_user["credentials"]["email"], "password": "wrong"},
    )

    assert response.status_code == 401


def test_login_with_unknown_email(client: TestClient) -> None:
    response = client.post(
        "/auth/login",
        json={"email": "nobody@example.com", "password": "whatever"},
    )

    assert response.status_code == 401


def test_me_returns_current_user(client: TestClient, auth_headers: dict, registered_user: dict) -> None:
    response = client.get("/auth/me", headers=auth_headers)

    assert response.status_code == 200
    assert response.json()["email"] == registered_user["credentials"]["email"]


def test_me_rejects_missing_token(client: TestClient) -> None:
    response = client.get("/auth/me")

    assert response.status_code == 401


def test_me_rejects_invalid_token(client: TestClient) -> None:
    response = client.get("/auth/me", headers={"Authorization": "Bearer not-a-jwt"})

    assert response.status_code == 401


def test_refresh_returns_new_access_token(client: TestClient, registered_user: dict) -> None:
    response = client.post(
        "/auth/refresh",
        json={"refresh_token": registered_user["refresh_token"]},
    )

    assert response.status_code == 200
    assert response.json()["access_token"]


def test_refresh_rejects_invalid_token(client: TestClient) -> None:
    response = client.post("/auth/refresh", json={"refresh_token": "bogus"})

    assert response.status_code == 401


def test_refresh_rejects_access_token_as_refresh(client: TestClient, registered_user: dict) -> None:
    response = client.post(
        "/auth/refresh",
        json={"refresh_token": registered_user["access_token"]},
    )

    assert response.status_code == 401
