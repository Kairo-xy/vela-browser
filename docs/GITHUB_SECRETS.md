# GitHub Actions Release Signing Secrets

Vela Browser's CI workflow (`.github/workflows/android.yml`) supports signing release APKs using GitHub Actions Secrets. When these secrets are not set, CI automatically falls back to debug signing so builds still succeed.

## Required Repository Secrets

Add these 4 secrets in your GitHub repository under:
**Settings → Secrets and variables → Actions → New repository secret**

| Secret Name | Value |
| --- | --- |
| `VELA_KEYSTORE_BASE64` | Base64-encoded `.jks` keystore file (single line, no line breaks) |
| `VELA_KEYSTORE_PASSWORD` | Password for your keystore |
| `VELA_KEY_ALIAS` | Key alias inside the keystore (e.g. `vela`) |
| `VELA_KEY_PASSWORD` | Password for the key alias |

## Generate a Keystore & Base64 String

Run this locally (or in Termux/Android shell with `openjdk-17`/`openjdk-21`):

```bash
keytool -genkeypair -v \
  -keystore vela-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias vela

base64 -w 0 vela-release.jks
```

Copy the single-line `base64` output into `VELA_KEYSTORE_BASE64`, and never commit `vela-release.jks` or your passwords to Git.
