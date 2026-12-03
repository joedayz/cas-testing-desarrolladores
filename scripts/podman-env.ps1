# Prepara el entorno para que Testcontainers use Podman en Windows (PowerShell).
# Uso:  . .\scripts\podman-env.ps1      (con punto inicial, para que las variables queden en tu sesion)
#
# NO PROBADO en el entorno de desarrollo del curso (solo macOS). Verificar en la VM de Windows.
# Requisitos: Podman instalado y 'podman machine init' ejecutado una vez.

if (-not (Get-Command podman -ErrorAction SilentlyContinue)) {
    Write-Error "podman no esta instalado o no esta en el PATH"
    return
}

$maquinas = podman machine list --format '{{.Running}}' 2>$null
if (-not ($maquinas -match 'true')) {
    Write-Host "Arrancando la maquina de Podman..."
    podman machine start
}

# En Windows el socket de la API es una tuberia con nombre
$env:DOCKER_HOST = "npipe:////./pipe/podman-machine-default"
$env:TESTCONTAINERS_RYUK_DISABLED = "true"
Write-Host "DOCKER_HOST=$env:DOCKER_HOST"
podman info *> $null
if ($LASTEXITCODE -eq 0) { Write-Host "OK: Podman responde" } else { Write-Error "Podman no responde" }
