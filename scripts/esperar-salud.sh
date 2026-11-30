#!/usr/bin/env bash
# Espera hasta que la aplicación del ambiente de prueba responda "UP" en su endpoint de salud.
# Si no responde en ~60 segundos, muestra los logs del contenedor y termina con error.
URL="${1:-http://localhost:8080}"

for intento in $(seq 1 30); do
  if curl -fs "$URL/actuator/health" | grep -q '"UP"'; then
    echo "Aplicación disponible en $URL (intento $intento)"
    exit 0
  fi
  sleep 2
done

echo "La aplicación no respondió en $URL"
docker logs staging 2>&1 | tail -50
exit 1
