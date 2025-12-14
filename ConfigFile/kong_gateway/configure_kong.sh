#!/bin/bash

# ===============================================
# SCRIPT DE CONFIGURATION KONG GATEWAY
# Ce script configure les Services, les Routes et la sécurité JWT pour les microservices
# ===============================================

KONG_ADMIN_URL="http://localhost:8001"
KEYCLOAK_PUBLIC_KEY="./keycloak_public.pem"
echo "Attente du démarrage complet de Kong (peut prendre quelques secondes)..."
# Simple vérification que l'API Admin de Kong est accessible
while ! curl -s $KONG_ADMIN_URL/status > /dev/null; do
    echo -n "."
    sleep 5
done
echo -e "\nKong est prêt. Début de la configuration."

# --- Microservices (Ports Internes) ---
# auth-service: 8081
# product-service: 8082
# traceability-service: 8083
# sync-service: 8084
# order-service: 8085
# notification-service: 8086

# ===============================================
# 1. CONFIGURATION DU CONSOMMATEUR KEYCLOAK (JWT)
# Ce consommateur représente le Realm Keycloak pour la validation des signatures JWT.
# ===============================================
echo "1. Création du Consommateur Keycloak..."
curl -i -X POST $KONG_ADMIN_URL/consumers/ \
    --data username=keycloak-agri-realm

echo "   Configuration du Plugin JWT avec la clé publique Keycloak..."
curl -i -X POST $KONG_ADMIN_URL/consumers/keycloak-agri-realm/jwt \
    --data key=agri-realm-id \
    --data rsa_public_key="$KEYCLOAK_PUBLIC_KEY" \
    --data algorithm=RS256

# ===============================================
# 2. CONFIGURATION DES SERVICES NON-SÉCURISÉS (Accès Public)
# Ces services ne nécessitent pas de JWT pour le routage
# ===============================================

# --- AUTH-SERVICE (Point d'entrée pour l'obtention du token) ---
echo "2. Configuration du service AUTH-SERVICE (Non sécurisé)..."
curl -i -X POST $KONG_ADMIN_URL/services \
    --data name=auth-service \
    --data url=http://auth-service:8081

curl -i -X POST $KONG_ADMIN_URL/services/auth-service/routes \
    --data name=auth-route \
    --data paths[]=/api/v2/auth

# --- AUTRES SERVICES PUBLICS (Exemple: Product, Notification) ---
# PRODUCT-SERVICE (Port 8082)
echo "   Configuration du service PRODUCT-SERVICE..."
curl -i -X POST $KONG_ADMIN_URL/services \
    --data name=product-service \
    --data url=http://product-service:8082

curl -i -X POST $KONG_ADMIN_URL/services/product-service/routes \
    --data name=product-route \
    --data paths[]=/api/v2/products

# NOTIFICATION-SERVICE (Port 8086)
echo "   Configuration du service NOTIFICATION-SERVICE..."
curl -i -X POST $KONG_ADMIN_URL/services \
    --data name=notification-service \
    --data url=http://notification-service:8086

curl -i -X POST $KONG_ADMIN_URL/services/notification-service/routes \
    --data name=notification-route \
    --data paths[]=/api/v2/notifications

# ===============================================
# 3. CONFIGURATION DES SERVICES SÉCURISÉS PAR JWT
# Ces services nécessitent un JWT valide
# ===============================================

# --- TRACEABILITY-SERVICE (Port 8083) ---
echo "3. Configuration et sécurisation du service TRACEABILITY-SERVICE..."
curl -i -X POST $KONG_ADMIN_URL/services \
    --data name=traceability-service \
    --data url=http://traceability-service:8083

# Création de la Route
curl -i -X POST $KONG_ADMIN_URL/services/traceability-service/routes \
    --data name=traceability-route \
    --data paths[]=/api/v2/traceability

# Application du plugin JWT sur la route
curl -i -X POST $KONG_ADMIN_URL/routes/traceability-route/plugins \
    --data name=jwt \
    --data config.key_claim_name=sub

# --- ORDER-SERVICE (Port 8085) ---
echo "   Configuration et sécurisation du service ORDER-SERVICE..."
curl -i -X POST $KONG_ADMIN_URL/services \
    --data name=order-service \
    --data url=http://order-service:8085

# Création de la Route
curl -i -X POST $KONG_ADMIN_URL/services/order-service/routes \
    --data name=order-route \
    --data paths[]=/api/v2/orders

# Application du plugin JWT sur la route
curl -i -X POST $KONG_ADMIN_URL/routes/order-route/plugins \
    --data name=jwt \
    --data config.key_claim_name=sub

# --- SYNC-SERVICE (Port 8084) ---
echo "   Configuration et sécurisation du service SYNC-SERVICE..."
curl -i -X POST $KONG_ADMIN_URL/services \
    --data name=sync-service \
    --data url=http://sync-service:8084

# Création de la Route
curl -i -X POST $KONG_ADMIN_URL/services/sync-service/routes \
    --data name=sync-route \
    --data paths[]=/api/v2/sync

# Application du plugin JWT sur la route
curl -i -X POST $KONG_ADMIN_URL/routes/sync-route/plugins \
    --data name=jwt \
    --data config.key_claim_name=sub

echo -e "\nConfiguration de Kong terminée ! Vous pouvez accéder à la passerelle via http://localhost:8000."