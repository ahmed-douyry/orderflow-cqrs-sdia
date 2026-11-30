#!/usr/bin/env python3
"""Attend des services utilisables, pas seulement des conteneurs démarrés."""
import time
import urllib.request
from smoke import token, request

limit = time.monotonic() + 900
last = ''
while time.monotonic() < limit:
    stage = 'Gateway en démarrage'
    try:
        with urllib.request.urlopen('http://localhost:8888/actuator/health', timeout=5) as response:
            assert response.status == 200
        stage = 'Authentification Keycloak'
        bearer = token('admin', 'Admin123!')
        for path in ['queries/customers', 'queries/categories', 'queries/products', 'queries/orders', 'analytics/windows']:
            stage = path
            request(path, bearer)
        print('READY : Gateway, Keycloak, quatre lectures métier et Kafka Streams.', flush=True)
        break
    except Exception:
        if stage != last:
            print('En attente :', stage, flush=True)
            last = stage
    time.sleep(5)
else:
    raise SystemExit('Délai dépassé. Consulter docker compose logs et les ressources Docker.')
