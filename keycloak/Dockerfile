# Används av Railway. Lokalt startar compose.yaml Keycloak direkt från imagen.
FROM quay.io/keycloak/keycloak:26.8.2
COPY meal-planner-realm.json /opt/keycloak/data/import/
ENTRYPOINT ["/opt/keycloak/bin/kc.sh"]
CMD ["start-dev", "--import-realm"]
