# Dimonix Java activation prototype

The Java client now asks for a one-time code and checks it against the Dimonix activation API before opening the menu.

## Run the prototype server locally
Requires JDK 21.

```powershell
$env:DIMONIX_ADMIN_TOKEN = "replace-with-a-long-random-secret"
$env:PORT = "8080"
.gradlew.bat run --args="" 
```

The app reads the API base URL from either:
- JVM property: `-Ddimonix.activation.url=http://localhost:8080`
- Environment variable: `DIMONIX_ACTIVATION_URL=http://localhost:8080`

## Generate a code
Send an authenticated POST request to `/admin/generate`:

```powershell
Invoke-WebRequest -Method Post -Uri http://localhost:8080/admin/generate -Headers @{ Authorization = "Bearer YOUR_ADMIN_SECRET" }
```

Enter the returned code in the Java app. Codes are one-time and held in memory; restarting the server clears them.

## Before public use
This is a development prototype, not a production licensing system. It needs HTTPS, persistent storage, rate limiting, protected admin access, backups, and a proper account/device policy before public deployment. Do not put the admin token in the game client or website.
