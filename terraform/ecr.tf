# ══════════════════════════════════════════════════════
# ECR — Registre Docker privé
# Un repo par microservice
# ══════════════════════════════════════════════════════

locals {
  services = [
    "api-gateway",
    "auth-service",
    "employee-service",
    "vehicle-service",
    "driver-service",
    "planning-service",
    "booking-service",
    "tracking-service",
    "notification-service",
    "reporting-service"
  ]
}

resource "aws_ecr_repository" "services" {
  for_each = toset(local.services)

  name                 = "${var.project}/${each.key}"
  image_tag_mutability = "IMMUTABLE"   # Jamais écraser un tag existant

  image_scanning_configuration {
    scan_on_push = true    # Scan de sécurité automatique
  }

  encryption_configuration {
    encryption_type = "KMS"
    kms_key         = aws_kms_key.main.arn
  }

  tags = { Service = each.key }
}

# ── Politique de rétention (garder les N dernières images) ──

resource "aws_ecr_lifecycle_policy" "services" {
  for_each   = aws_ecr_repository.services
  repository = each.value.name

  policy = jsonencode({
    rules = [
      {
        rulePriority = 1
        description  = "Supprimer images non taguées > 7 jours"
        selection = {
          tagStatus   = "untagged"
          countType   = "sinceImagePushed"
          countUnit   = "days"
          countNumber = 7
        }
        action = { type = "expire" }
      },
      {
        rulePriority = 2
        description  = "Garder les ${var.ecr_image_retention_count} dernières images"
        selection = {
          tagStatus   = "tagged"
          tagPrefixList = ["v", "sha-"]
          countType   = "imageCountMoreThan"
          countNumber = var.ecr_image_retention_count
        }
        action = { type = "expire" }
      }
    ]
  })
}

# ── Outputs ───────────────────────────────────────────

output "ecr_repositories" {
  value = { for k, v in aws_ecr_repository.services : k => v.repository_url }
}

output "ecr_auth_service_url" {
  value = aws_ecr_repository.services["auth-service"].repository_url
}
