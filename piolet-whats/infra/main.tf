
# ==========================================
# PROVIDER GOOGLE CLOUD
# ==========================================

terraform {
  required_version = ">= 1.5.0"

  required_providers {
    google = {
      source  = "hashicorp/google"
      version = ">= 6.0.0"
    }
  }
}

provider "google" {
  project = var.project_id
  region  = var.region
}


# ==========================================
# VARIABLES
# ==========================================

variable "project_id" {
  description = "ID du projet Google Cloud"
  type        = string
}

variable "region" {
  description = "Region Google Cloud"
  type        = string
  default     = "europe-west1"
}

variable "image" {
  description = "URI de l'image Docker dans Artifact Registry"
  type        = string
}


# ==========================================
# COMPTE DE SERVICE CLOUD RUN
# ==========================================

resource "google_service_account" "cloud_run_sa" {
  account_id   = "piolet-cloud-run"
  display_name = "PIOLET Cloud Run execution account"
  description  = "Compte de service utilise par l'application PIOLET"
}


# ==========================================
# CLOUD RUN V2
# ==========================================

resource "google_cloud_run_v2_service" "piolet" {
  name     = "piolet-whats"
  location = var.region
  project  = var.project_id

  deletion_protection = false

  template {
    service_account = google_service_account.cloud_run_sa.email

    containers {
      image = var.image

      ports {
        container_port = 8080
      }

      resources {
        limits = {
          cpu    = "1"
          memory = "1Gi"
        }
      }
    }
  }

  # Le compte de service doit exister avant le service Cloud Run.
  depends_on = [
    google_service_account.cloud_run_sa
  ]
}


# ==========================================
# ARCHITECTURE GOOGLE CLOUD - PROPOSITION
# ==========================================

# 1. ARTIFACT REGISTRY
# Role :
#   Stocker les images Docker de PIOLET.
#
# Dependance :
#   Docker build -> Docker push -> Artifact Registry
#   Cloud Run utilise ensuite l'URI de l'image.
#
# A creer :
#   Un repository Docker dans Artifact Registry.
#   Exemple d'image :
#   europe-west1-docker.pkg.dev/PROJECT_ID/piolet-repo/piolet:latest
#
# IAM :
#   Le compte de service de deploiement doit pouvoir
#   publier les images.
#   Le compte de service Cloud Run doit pouvoir lire
#   l'image si les permissions du projet l'exigent.


# 2. CLOUD SQL - POSTGRESQL
# Role :
#   Heberger la base PostgreSQL de PIOLET en production.
#
# Dependance :
#   Cloud SQL doit etre cree avant de configurer
#   la connexion de Cloud Run.
#
# A changer dans l'application :
#   Remplacer la base PostgreSQL locale par Cloud SQL.
#   Configurer la connexion reseau/Cloud SQL Connector.
#
# IAM :
#   Attribuer roles/cloudsql.client au compte
#   de service Cloud Run.


# 3. SECRET MANAGER
# Role :
#   Stocker les secrets :
#   - identifiant et mot de passe PostgreSQL ;
#   - token WhatsApp ;
#   - secret de verification webhook ;
#   - cle API Gemini si utilisee.
#
# Dependance :
#   Creer les secrets et leurs versions avant
#   de les injecter dans les variables Cloud Run.
#
# IAM :
#   Attribuer roles/secretmanager.secretAccessor
#   au compte de service Cloud Run.
#
# Securite :
#   Ne jamais mettre les secrets dans Dockerfile,
#   Git ou Terraform en clair.


# 4. CLOUD STORAGE
# Role :
#   Stocker les PDF entrants et les ordonnances.
#
# Dependance :
#   Creer un bucket avant de modifier le service
#   de stockage de fichiers de l'application.
#
# A changer dans l'application :
#   Remplacer le stockage local par Google Cloud Storage.
#   Stocker uniquement les chemins/identifiants des objets
#   dans PostgreSQL, pas les fichiers eux-memes.
#
# IAM :
#   Attribuer au compte Cloud Run uniquement les droits
#   necessaires sur le bucket, par exemple
#   roles/storage.objectAdmin si lecture/ecriture/suppression
#   sont toutes necessaires. Preferer des droits plus limites
#   si possible.


# 5. IAM
# Role :
#   Donner a chaque service uniquement les permissions
#   necessaires.
#
# Dependances :
#   Le compte de service doit exister avant les attributions
#   IAM et avant son association a Cloud Run.
#
# A prevoir :
#   - Cloud Run : compte de service d'execution.
#   - Artifact Registry : lecture de l'image.
#   - Cloud SQL : roles/cloudsql.client.
#   - Secret Manager : roles/secretmanager.secretAccessor.
#   - Cloud Storage : acces limite au bucket des PDF.
#
# Les roles IAM ci-dessus sont des recommandations :
# ils ne sont pas encore attribues par ce fichier.


# ==========================================
# OUTPUT
# ==========================================

output "cloud_run_service_name" {
  description = "Nom du service Cloud Run"
  value       = google_cloud_run_v2_service.piolet.name
}

output "cloud_run_service_account" {
  description = "Compte de service utilise par Cloud Run"
  value       = google_service_account.cloud_run_sa.email
}
