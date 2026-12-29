# Deploy on the production PC

These steps run Order Up on the production PC, a Windows machine with Docker Desktop, Git and Tailscale. Type the commands in PowerShell, also through SSH. To work on your own computer, follow the main [README](../README.md) instead.

Caddy, the web app, the backend and PostgreSQL run there. Only the web app can be opened from outside: the backend and the database have no open port.  
Garage and Mailpit will be added with the first features that use them.  
The image is built on the PC. Later the PC will download each release by itself ([TDR 0014](../docs/decisions/tdr/0014-pull-based-deployment-blue-green.md)).

## Before using Docker through SSH

Skip this part if you are sitting at the PC.

Through SSH, Docker cannot read the login saved in Windows, and stops with `A specified logon session does not exist`. Our images are public, so we use a second Docker configuration without any login.

Create it once:

```powershell
mkdir $HOME\.docker-orderup
@{ auths = @{ 'none.invalid' = @{} }; cliPluginsExtraDirs = @("$HOME\.docker\cli-plugins", "$env:ProgramFiles\Docker\cli-plugins", "$env:ProgramFiles\Docker\Docker\resources\cli-plugins") } | ConvertTo-Json -Depth 5 | Set-Content -Encoding ascii $HOME\.docker-orderup\config.json
```

Then choose it every time you connect:

```powershell
$env:DOCKER_CONFIG = "$HOME\.docker-orderup"
```

## The first time

1. Download the repository and enter this folder:

   ```powershell
   git clone https://github.com/Verryx-02/Order-Up.git
   cd Order-Up/deploy
   ```

2. Create the secrets: the password of the database, and the three that protect the emails and passwords of the users ([TDR 0020](../docs/decisions/tdr/0020-argon2id-and-encrypted-emails.md)). They are random, and they go in a folder next to the repository, so they can never end up on GitHub. The command only creates the files that are missing, so you can run it again:

   ```powershell
   New-Item -ItemType Directory -Force ../../order-up-secrets
   foreach ($name in 'postgres-password', 'email-lookup-key', 'email-master-key', 'password-pepper') {
       $file = "../../order-up-secrets/$name.txt"
       if (-not (Test-Path $file)) {
           $bytes = New-Object byte[] 32
           [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
           -join ($bytes | ForEach-Object { $_.ToString('x2') }) | Out-File -NoClobber -NoNewline -Encoding ascii $file
       }
   }
   ```

   Only your Windows account and the administrators can read a folder inside your user folder. If the repository is somewhere else, check who can read it.

   **Keep a copy of these files in a safe place, and never change them once there are real users.** Without them nobody can log in, and the emails cannot be read any more.

3. Build and start everything. The command ends when the web app and the backend answer:

   ```powershell
   docker compose -f compose.prod.yaml up -d --build --wait
   ```

4. Check that a page opens on the PC itself:

   ```powershell
   curl.exe http://localhost:8091/menu
   ```

5. Make it available to the other devices of the Tailscale network, on port 8090. This stays active after a restart:

   ```powershell
   tailscale serve --bg --http=8090 8091
   ```

6. On another device connected to Tailscale, open `http://<name of the PC>:8090`.

Nothing is reachable from the internet or from the home network: only Tailscale devices can open the page, and Tailscale encrypts the connection.

## Install a new version

First run the command of step 2 in [The first time](#the-first-time) again. It creates the secret files that a new version may need, and does not change the existing ones.

```powershell
git pull
docker compose -f compose.prod.yaml up -d --build --wait
# Caddy reads its settings only when it starts
docker compose -f compose.prod.yaml restart caddy
```

The site does not answer for a few seconds while the programs restart. The data in the database stays, and the backend creates the new tables by itself.

## When something is wrong

```powershell
# What is running, and whether it is healthy
docker compose -f compose.prod.yaml ps
# The latest messages of the web app
docker compose -f compose.prod.yaml logs --tail 50 web-app
# The latest messages of the backend
docker compose -f compose.prod.yaml logs --tail 50 backend
```

If the start stops with `port is already allocated`, another program uses port 8091. Choose a free one in `compose.prod.yaml`, different from 8090, and use it as the last number of the `tailscale serve` command.

If the page shows error 502, Tailscale works but Caddy does not answer. Check with `ps` that Caddy is running and shows `127.0.0.1:8091->80/tcp`.

If the backend stops with `password authentication failed`, the password file changed after the database was created. PostgreSQL reads the file only the first time: put the old password back.

## After the PC is turned off

Order Up starts again together with Docker Desktop, which starts when someone logs in to Windows. For this, turn on "Start Docker Desktop when you sign in" in its settings.  
This also works when the containers were stopped before turning off the PC. To keep Order Up off, use the commands in [Stop everything](#stop-everything).  
The page can show an error for a few seconds, until the web app is ready. The backend can restart a few times by itself, until the database is ready.

## Stop everything

```powershell
docker compose -f compose.prod.yaml down
# Closes the access from the other devices
tailscale serve --http=8090 off
```

The data stays, and comes back at the next start. `docker compose -f compose.prod.yaml down -v` also **deletes the database**.
