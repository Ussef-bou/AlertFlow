# simulateur

## Rôle
Génère des `AlertSubmission` réalistes pour tester le pipeline de bout en bout, sans capteurs physiques.

## Responsabilités (version basique — Semaine 1)
- Génère une alerte JSON aléatoire, la poste vers ingestion-gateway
- Simule plusieurs départements (IT, Finance, RH, Sécurité...)

## Responsabilités (version enrichie — Semaine 5-6)
- Templates d'alertes réalistes par type (panne, seuil, sécurité)
- Génération d'un dataset synthétique labellisé pour l'entraînement du modèle ML
- Mode "rafale" pour tester la charge (100 alertes/min)

## Important
N'envoie JAMAIS de champ de sévérité/priorité/tier — uniquement des faits bruts, comme une vraie source le ferait.

## Stack prévue
Python ou Java, au choix

## Statut
À développer — Semaine 1 (basique), Semaine 5-6 (enrichi)
