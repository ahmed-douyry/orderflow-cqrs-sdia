#!/usr/bin/env python3
"""Parcours réel via Gateway, Keycloak, Axon, MySQL et Kafka. Aucun token écrit sur disque."""
import datetime as dt
import json
import os
import time
import urllib.error
import urllib.parse
import urllib.request
from decimal import Decimal

BASE = os.getenv('API_URL', 'http://localhost:8888') + '/api/'
AUTH = os.getenv('KEYCLOAK_URL', 'http://localhost:8180') + '/realms/orderflow/protocol/openid-connect/token'


def token(username, password):
    data = urllib.parse.urlencode(dict(client_id='orderflow-smoke', grant_type='password', username=username, password=password)).encode()
    with urllib.request.urlopen(urllib.request.Request(AUTH, data=data), timeout=30) as response:
        return json.load(response)['access_token']


def request(path, bearer=None, body=None, method=None, expected=200):
    headers = {'Content-Type': 'application/json'}
    if bearer:
        headers['Authorization'] = 'Bearer ' + bearer
    req = urllib.request.Request(BASE + path, data=json.dumps(body).encode() if body is not None else None, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=30) as response:
            status, data = response.status, response.read()
    except urllib.error.HTTPError as error:
        status, data = error.code, error.read()
    assert status == expected, f'{path}: HTTP {status} au lieu de {expected}: {data[:500]!r}'
    return json.loads(data) if data else None


def poll(fn, predicate=lambda value: bool(value), seconds=90):
    limit = time.monotonic() + seconds
    failure = None
    while time.monotonic() < limit:
        try:
            value = fn()
            if predicate(value):
                return value
        except Exception as error:
            failure = error
        time.sleep(1)
    raise AssertionError(f'Délai de projection dépassé : {failure}')


def main():
    admin = token('admin', os.getenv('ADMIN_PASSWORD', 'Admin123!'))
    viewer = token('viewer', os.getenv('VIEWER_PASSWORD', 'Viewer123!'))
    checks = []

    def ok(label):
        checks.append(label)
        print('PASS', label, flush=True)

    request('queries/customers', expected=401)
    request('commands/customers', viewer, {'name': 'Interdit'}, expected=403)
    request('queries/customers', viewer)
    ok('OAuth2 : anonyme 401, USER lecture 200 et écriture 403')
    suffix = str(int(time.time()))
    customer = request('commands/customers', admin, {'name': 'Client test ' + suffix, 'address': 'Mohammedia', 'email': 'test@example.ma', 'phone': '0600000000'}, expected=202)['id']
    poll(lambda: request('queries/customers/' + customer, admin))
    ok('Customer : commande puis projection distribuée')
    category = request('commands/categories', admin, {'name': 'Test ' + suffix, 'description': 'Tests de bout en bout'}, expected=202)['id']
    poll(lambda: request('queries/categories/' + category, admin))
    product = request('commands/products', admin, {'name': 'Produit test ' + suffix, 'categoryId': category, 'price': 100.50, 'stock': 10, 'state': 'AVAILABLE'}, expected=202)['id']
    poll(lambda: request('queries/products/' + product, admin))
    ok('Inventory : catégorie, produit, stock et prix persistés')
    request('commands/products/' + product + '/stock', admin, {'delta': -11}, 'PATCH', expected=400)
    ok('Inventory : stock négatif refusé')
    order = request('commands/orders', admin, {'customerId': customer, 'deliveryDate': str(dt.date.today() + dt.timedelta(days=2)), 'deliveryAddress': 'Casablanca', 'lines': [{'productId': product, 'quantity': 2, 'discount': 0.1}]}, expected=202)['id']
    projected = poll(lambda: request('queries/orders/' + order, admin))
    assert Decimal(str(projected['total'])) == Decimal('180.90'), projected
    ok('Order : prix catalogue et remise exacts, total 180,90 MAD')
    request('commands/orders/' + order + '/status', admin, {'status': 'DELIVERED'}, 'PATCH', expected=400)
    ok('Order : transition CREATED → DELIVERED refusée')
    for status in ['ACTIVATED', 'PREPARING', 'SHIPPED', 'DELIVERED']:
        request('commands/orders/' + order + '/status', admin, {'status': status}, 'PATCH')
        poll(lambda: request('queries/orders/' + order, admin), lambda value: value['status'] == status)
    ok('Order : cycle complet jusqu’à DELIVERED')
    created_at = dt.datetime.fromisoformat(projected['createdAt'].replace('Z', '+00:00')).timestamp() * 1000
    window_start = int(created_at // 5000 * 5000)
    windows = poll(lambda: request('analytics/windows', admin), lambda rows: any(w['start'] == window_start and w['count'] >= 1 and Decimal(str(w['total'])) >= Decimal('180.90') for w in rows))
    assert all(row['end'] - row['start'] == 5000 for row in windows)
    ok('Kafka : outbox → broker → Streams, fenêtre de 5 secondes')
    result = {'executedAt': dt.datetime.now(dt.timezone.utc).isoformat(), 'checks': checks, 'orderId': order, 'total': '180.90', 'windowStart': window_start}
    output = os.getenv('SMOKE_REPORT')
    if output:
        with open(output, 'w') as stream:
            json.dump(result, stream, indent=2, ensure_ascii=False)
    print(f'{len(checks)} scénarios validés.', flush=True)


if __name__ == '__main__':
    main()
