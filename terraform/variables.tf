variable "aws_region" {
  description = "Région AWS de déploiement"
  type        = string
  default     = "eu-west-1"
}

variable "environment" {
  description = "Environnement de déploiement (dev, staging, prod)"
  type        = string
  validation {
    condition     = contains(["dev", "staging", "prod"], var.environment)
    error_message = "L'environnement doit être dev, staging ou prod."
  }
}

variable "project" {
  description = "Nom du projet"
  type        = string
  default     = "transportpro"
}

# ── VPC ──────────────────────────────────────────────
variable "vpc_cidr" {
  description = "CIDR du VPC principal"
  type        = string
  default     = "10.0.0.0/16"
}

variable "availability_zones" {
  description = "Zones de disponibilité"
  type        = list(string)
  default     = ["eu-west-1a", "eu-west-1b", "eu-west-1c"]
}

variable "private_subnet_cidrs" {
  description = "CIDRs des sous-réseaux privés (EKS, RDS)"
  type        = list(string)
  default     = ["10.0.1.0/24", "10.0.2.0/24", "10.0.3.0/24"]
}

variable "public_subnet_cidrs" {
  description = "CIDRs des sous-réseaux publics (ALB)"
  type        = list(string)
  default     = ["10.0.101.0/24", "10.0.102.0/24", "10.0.103.0/24"]
}

# ── EKS ──────────────────────────────────────────────
variable "eks_cluster_version" {
  description = "Version de Kubernetes"
  type        = string
  default     = "1.29"
}

variable "eks_node_instance_type" {
  description = "Type d'instance des nœuds EKS"
  type        = string
  default     = "t3.medium"
}

variable "eks_node_min_size" {
  description = "Nombre minimum de nœuds"
  type        = number
  default     = 2
}

variable "eks_node_max_size" {
  description = "Nombre maximum de nœuds"
  type        = number
  default     = 10
}

variable "eks_node_desired_size" {
  description = "Nombre souhaité de nœuds"
  type        = number
  default     = 3
}

# ── RDS ──────────────────────────────────────────────
variable "rds_instance_class" {
  description = "Classe d'instance RDS"
  type        = string
  default     = "db.t3.medium"
}

variable "rds_engine_version" {
  description = "Version PostgreSQL"
  type        = string
  default     = "16.2"
}

variable "rds_allocated_storage" {
  description = "Stockage initial en GB"
  type        = number
  default     = 20
}

variable "rds_max_allocated_storage" {
  description = "Stockage maximum (autoscaling) en GB"
  type        = number
  default     = 100
}

variable "rds_backup_retention_days" {
  description = "Rétention des backups en jours"
  type        = number
  default     = 7
}

variable "rds_db_name" {
  description = "Nom de la base de données"
  type        = string
  default     = "auth_db"
}

variable "rds_username" {
  description = "Nom d'utilisateur PostgreSQL"
  type        = string
  default     = "transportpro"
  sensitive   = true
}

# ── ElastiCache Redis ─────────────────────────────────
variable "redis_node_type" {
  description = "Type de nœud ElastiCache"
  type        = string
  default     = "cache.t3.micro"
}

variable "redis_num_cache_nodes" {
  description = "Nombre de nœuds Redis"
  type        = number
  default     = 1
}

variable "redis_engine_version" {
  description = "Version Redis"
  type        = string
  default     = "7.0"
}

# ── MSK (Kafka) ───────────────────────────────────────
variable "msk_instance_type" {
  description = "Type d'instance des brokers MSK"
  type        = string
  default     = "kafka.t3.small"
}

variable "msk_kafka_version" {
  description = "Version Apache Kafka"
  type        = string
  default     = "3.6.0"
}

variable "msk_broker_count" {
  description = "Nombre de brokers (multiple de AZ)"
  type        = number
  default     = 3
}

variable "msk_ebs_volume_size" {
  description = "Taille du volume EBS par broker (GB)"
  type        = number
  default     = 20
}

# ── ECR ──────────────────────────────────────────────
variable "ecr_image_retention_count" {
  description = "Nombre d'images à conserver par ECR repo"
  type        = number
  default     = 10
}
