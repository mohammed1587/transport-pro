# ══════════════════════════════════════════════════════
# IAM — Rôles et politiques AWS
# Principe du moindre privilège sur tous les rôles
# ══════════════════════════════════════════════════════

# ── IRSA (IAM Roles for Service Accounts) ────────────
# Permet aux pods EKS d'assumer des rôles IAM
# sans clés statiques — best practice AWS

data "aws_caller_identity" "current" {}
data "aws_region" "current" {}

locals {
  account_id  = data.aws_caller_identity.current.account_id
  aws_region  = data.aws_region.current.name
  oidc_issuer = replace(aws_eks_cluster.main.identity[0].oidc[0].issuer, "https://", "")
}

# ── OIDC Provider EKS (requis pour IRSA) ─────────────

data "tls_certificate" "eks" {
  url = aws_eks_cluster.main.identity[0].oidc[0].issuer
}

resource "aws_iam_openid_connect_provider" "eks" {
  client_id_list  = ["sts.amazonaws.com"]
  thumbprint_list = [data.tls_certificate.eks.certificates[0].sha1_fingerprint]
  url             = aws_eks_cluster.main.identity[0].oidc[0].issuer
}

# ══════════════════════════════════════════════════════
# RÔLE — auth-service Pod
# Accès : Secrets Manager (RDS, Redis, Keycloak)
#          CloudWatch (logs)
#          ECR (pull images)
# ══════════════════════════════════════════════════════

resource "aws_iam_role" "auth_service" {
  name = "${var.project}-${var.environment}-auth-service-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect = "Allow"
      Principal = {
        Federated = aws_iam_openid_connect_provider.eks.arn
      }
      Action = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "${local.oidc_issuer}:sub" = "system:serviceaccount:transportpro:auth-service-sa"
          "${local.oidc_issuer}:aud" = "sts.amazonaws.com"
        }
      }
    }]
  })
}

resource "aws_iam_policy" "auth_service" {
  name        = "${var.project}-${var.environment}-auth-service-policy"
  description = "Politique IAM pour le pod auth-service"

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      # Secrets Manager — lecture des secrets du service
      {
        Sid    = "ReadSecrets"
        Effect = "Allow"
        Action = [
          "secretsmanager:GetSecretValue",
          "secretsmanager:DescribeSecret"
        ]
        Resource = [
          aws_secretsmanager_secret.rds_password.arn,
          aws_secretsmanager_secret.redis_auth_token.arn,
          aws_secretsmanager_secret.msk_credentials.arn,
          "arn:aws:secretsmanager:${local.aws_region}:${local.account_id}:secret:${var.project}/${var.environment}/keycloak/*"
        ]
      },
      # KMS — déchiffrement des secrets
      {
        Sid    = "KMSDecrypt"
        Effect = "Allow"
        Action = ["kms:Decrypt", "kms:GenerateDataKey"]
        Resource = [aws_kms_key.main.arn]
      },
      # CloudWatch — écriture des logs
      {
        Sid    = "CloudWatchLogs"
        Effect = "Allow"
        Action = [
          "logs:CreateLogGroup",
          "logs:CreateLogStream",
          "logs:PutLogEvents",
          "logs:DescribeLogStreams"
        ]
        Resource = "arn:aws:logs:${local.aws_region}:${local.account_id}:log-group:/transportpro/*"
      },
      # SES — envoi d'emails (notifications)
      {
        Sid    = "SES"
        Effect = "Allow"
        Action = ["ses:SendEmail", "ses:SendRawEmail"]
        Resource = "*"
        Condition = {
          StringEquals = {
            "ses:FromAddress" = "noreply@transportpro.com"
          }
        }
      }
    ]
  })
}

resource "aws_iam_role_policy_attachment" "auth_service" {
  role       = aws_iam_role.auth_service.name
  policy_arn = aws_iam_policy.auth_service.arn
}

# ── Service Account Kubernetes (IRSA) ─────────────────

resource "kubernetes_service_account" "auth_service" {
  metadata {
    name      = "auth-service-sa"
    namespace = kubernetes_namespace.transportpro.metadata[0].name
    annotations = {
      "eks.amazonaws.com/role-arn" = aws_iam_role.auth_service.arn
    }
  }
}

# ══════════════════════════════════════════════════════
# RÔLE — CI/CD GitHub Actions (déploiement)
# Accès : ECR push, EKS update, Secrets Manager read
# ══════════════════════════════════════════════════════

resource "aws_iam_role" "cicd" {
  name = "${var.project}-${var.environment}-cicd-role"

  # Trust GitHub Actions via OIDC
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect = "Allow"
      Principal = {
        Federated = "arn:aws:iam::${local.account_id}:oidc-provider/token.actions.githubusercontent.com"
      }
      Action = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "token.actions.githubusercontent.com:aud" = "sts.amazonaws.com"
        }
        StringLike = {
          # Remplacer par votre repo GitHub
          "token.actions.githubusercontent.com:sub" = "repo:votre-org/transport-pro:*"
        }
      }
    }]
  })
}

resource "aws_iam_policy" "cicd" {
  name        = "${var.project}-${var.environment}-cicd-policy"
  description = "Politique CI/CD GitHub Actions"

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      # ECR — push images
      {
        Sid    = "ECRPush"
        Effect = "Allow"
        Action = [
          "ecr:GetAuthorizationToken",
          "ecr:BatchCheckLayerAvailability",
          "ecr:GetDownloadUrlForLayer",
          "ecr:BatchGetImage",
          "ecr:InitiateLayerUpload",
          "ecr:UploadLayerPart",
          "ecr:CompleteLayerUpload",
          "ecr:PutImage"
        ]
        Resource = "*"
      },
      # EKS — déploiement
      {
        Sid    = "EKSDeploy"
        Effect = "Allow"
        Action = [
          "eks:DescribeCluster",
          "eks:ListClusters"
        ]
        Resource = aws_eks_cluster.main.arn
      }
    ]
  })
}

resource "aws_iam_role_policy_attachment" "cicd" {
  role       = aws_iam_role.cicd.name
  policy_arn = aws_iam_policy.cicd.arn
}

# ── Outputs ───────────────────────────────────────────

output "auth_service_role_arn" { value = aws_iam_role.auth_service.arn }
output "cicd_role_arn"         { value = aws_iam_role.cicd.arn }
output "kms_key_arn"           { value = aws_kms_key.main.arn }
