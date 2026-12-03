#!/usr/bin/env bash
# Prepara el entorno para que Testcontainers use Podman (macOS y Linux).
# Uso:  source scripts/podman-env.sh        (con source, para que las variables queden en tu terminal)
#
# Si usas Docker, no necesitas este script.

if ! command -v podman >/dev/null 2>&1; then
  echo "podman no esta instalado o no esta en el PATH" >&2
  return 1 2>/dev/null || exit 1
fi

case "$(uname -s)" in
  Darwin)
    # En macOS Podman corre dentro de una maquina virtual; el socket esta en el host
    if ! podman machine list --format '{{.Running}}' 2>/dev/null | grep -q true; then
      echo "Arrancando la maquina de Podman..."
      podman machine start || { echo "No se pudo arrancar podman machine" >&2; return 1 2>/dev/null || exit 1; }
    fi
    SOCKET="$(podman machine inspect --format '{{.ConnectionInfo.PodmanSocket.Path}}')"
    ;;
  Linux)
    # En Linux Podman es nativo y sin privilegios; hay que activar el socket de usuario
    systemctl --user enable --now podman.socket >/dev/null 2>&1
    SOCKET="${XDG_RUNTIME_DIR:-/run/user/$(id -u)}/podman/podman.sock"
    ;;
  *)
    echo "Sistema no soportado por este script. En Windows usa scripts/podman-env.ps1" >&2
    return 1 2>/dev/null || exit 1
    ;;
esac

export DOCKER_HOST="unix://${SOCKET}"
export TESTCONTAINERS_RYUK_DISABLED=true
echo "DOCKER_HOST=${DOCKER_HOST}"
echo "Comprobando conexion..."
podman info >/dev/null 2>&1 && echo "OK: Podman responde" || echo "ERROR: Podman no responde" >&2
