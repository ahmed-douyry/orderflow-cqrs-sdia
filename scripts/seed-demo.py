#!/usr/bin/env python3
"""Jeu de démonstration explicite, créé par les vraies API et conservé dans les volumes."""
import datetime as dt
import os
from smoke import request, token, poll

bearer = token('admin', os.getenv('ADMIN_PASSWORD', 'Admin123!'))
customers = request('queries/customers', bearer)
categories = request('queries/categories', bearer)
products = request('queries/products', bearer)


def create(kind, payload, existing, key='name'):
    found = next((item for item in existing if item[key] == payload[key]), None)
    if found:
        return found['id']
    entity_id = request('commands/' + kind, bearer, payload, expected=202)['id']
    poll(lambda: request('queries/' + kind + '/' + entity_id, bearer))
    return entity_id


people = [
    ('Atelier Atlas', 'contact@atelier-atlas.ma', '0612345678', '12, rue des Fleurs, Casablanca'),
    ('Studio Nomade', 'bonjour@nomade.ma', '0661234567', '8, avenue Hassan II, Rabat'),
    ('Maison Zellige', 'contact@zellige.ma', '0623456789', '42, boulevard Mohammed V, Marrakech'),
    ('Collectif Anfa', 'hello@anfa.ma', '0678901234', '15, rue de la Liberté, Mohammedia'),
]
customer_ids = [create('customers', dict(name=n, email=e, phone=p, address=a), customers) for n, e, p, a in people]
category_ids = [create('categories', dict(name=n, description=d), categories) for n, d in [('Informatique', 'Matériel de bureau et périphériques'), ('Mobilier', 'Équipements pour les espaces de travail'), ('Accessoires', 'Les essentiels du quotidien')]]
catalog = [('Clavier mécanique K2', 890, 36, 0), ('Écran 27 pouces', 2490, 18, 0), ('Support ordinateur', 350, 48, 2), ('Chaise de bureau', 1850, 12, 1), ('Lampe de travail', 420, 24, 2), ('Bureau chêne', 3200, 8, 1)]
product_ids = [create('products', dict(name=n, price=p, stock=s, categoryId=category_ids[c], state='AVAILABLE'), products) for n, p, s, c in catalog]
orders = request('queries/orders', bearer)
for index, customer_id in enumerate(customer_ids):
    if any(order['customerId'] == customer_id for order in orders):
        continue
    entity_id = request('commands/orders', bearer, dict(customerId=customer_id, deliveryDate=str(dt.date.today() + dt.timedelta(days=3 + index)), deliveryAddress=people[index][3], lines=[dict(productId=product_ids[index], quantity=index + 1, discount=0.05 if index == 2 else 0), dict(productId=product_ids[4], quantity=2, discount=0)]), expected=202)['id']
    poll(lambda: request('queries/orders/' + entity_id, bearer))
    steps = [[], ['ACTIVATED'], ['ACTIVATED', 'PREPARING'], ['ACTIVATED', 'PREPARING', 'SHIPPED', 'DELIVERED']][index]
    for state in steps:
        request('commands/orders/' + entity_id + '/status', bearer, dict(status=state), 'PATCH')
        poll(lambda: request('queries/orders/' + entity_id, bearer), lambda o: o['status'] == state)
print('Données de démonstration disponibles : 4 clients, 3 catégories, 6 produits et 4 commandes.')
