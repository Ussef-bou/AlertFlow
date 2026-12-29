FROM postgres:15

# init.sql est automatiquement exécuté au premier démarrage par l'image officielle
# via /docker-entrypoint-initdb.d/ — copié ici si besoin d'une image custom.
COPY init.sql /docker-entrypoint-initdb.d/01-init.sql
