# ══════════════════════════════════════════════════════
# RDS — PostgreSQL Multi-AZ
# Une instance RDS par service (isolation complète)
# ══════════════════════════════════════════════════════

# ── Subnet Group (toujours sur sous-réseaux privés) ──

resource "aws_db_subnet_group" "main" {
  name        = "${var.project}-${var.environment}-rds-subnet-group"
  description = "Subnet group RDS TransportPro"
  subnet_ids  = aws_subnet.private[*].id

  tags = { Name = "${var.project}-${var.environment}-rds-subnet-group" }
}

# ── Parameter Group PostgreSQL 16 ────────────────────

resource "aws_db_parameter_group" "postgres16" {
  name        = "${var.project}-${var.environment}-pg16"
  family      = "postgres16"
  description = "Paramètres PostgreSQL optimisés pour TransportPro"

  parameter {
    name  = "log_connections"
    value = "1"
  }

  parameter {
    name  = "log_disconnections"
    value = "1"
  }

  parameter {
    name  = "log_min_duration_statement"
    value = "1000"    # Log requêtes > 1 seconde
  }

  parameter {
    name  = "shared_preload_libraries"
    value = "pg_stat_statements"
  }

  parameter {
    name  = "max_connections"
    value = "200"
  }
}

# ── Mot de passe RDS généré aléatoirement ────────────

resource "random_password" "rds_password" {
  length           = 32
  special          = true
  override_special = "!#$%&*()-_=+[]{}<>:?"
}

resource "aws_secretsmanager_secret" "rds_password" {
  name                    = "${var.project}/${var.environment}/rds/password"
  description             = "Mot de passe RDS PostgreSQL auth-service"
  recovery_window_in_days = 7
}

resource "aws_secretsmanager_secret_version" "rds_password" {
  secret_id = aws_secretsmanager_secret.rds_password.id
  secret_string = jsonencode({
    username = var.rds_username
    password = random_password.rds_password.result
    host     = aws_db_instance.auth_db.address
    port     = 5432
    dbname   = var.rds_db_name
    url      = "jdbc:postgresql://${aws_db_instance.auth_db.address}:5432/${var.rds_db_name}"
  })
}

# ── RDS Instance — auth_db ────────────────────────────

resource "aws_db_instance" "auth_db" {
  identifier = "${var.project}-${var.environment}-auth-db"

  # Moteur
  engine         = "postgres"
  engine_version = var.rds_engine_version
  instance_class = var.rds_instance_class

  # Stockage
  allocated_storage     = var.rds_allocated_storage
  max_allocated_storage = var.rds_max_allocated_storage   # Autoscaling
  storage_type          = "gp3"
  storage_encrypted     = true

  # Base de données
  db_name  = var.rds_db_name
  username = var.rds_username
  password = random_password.rds_password.result

  # Réseau
  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.rds.id]
  publicly_accessible    = false

  # Haute disponibilité
  multi_az = var.environment == "prod" ? true : false

  # Backups
  backup_retention_period   = var.rds_backup_retention_days
  backup_window             = "02:00-03:00"
  maintenance_window        = "Mon:03:00-Mon:04:00"
  copy_tags_to_snapshot     = true
  delete_automated_backups  = false

  # Paramètres
  parameter_group_name = aws_db_parameter_group.postgres16.name

  # Monitoring Enhanced
  monitoring_interval             = 60
  monitoring_role_arn             = aws_iam_role.rds_monitoring.arn
  enabled_cloudwatch_logs_exports = ["postgresql", "upgrade"]
  performance_insights_enabled    = true
  performance_insights_retention_period = 7

  # Protection
  deletion_protection       = var.environment == "prod" ? true : false
  skip_final_snapshot       = var.environment == "prod" ? false : true
  final_snapshot_identifier = "${var.project}-${var.environment}-auth-db-final"

  tags = { Name = "${var.project}-${var.environment}-auth-db" }
}

# ── IAM Role pour Enhanced Monitoring ────────────────

resource "aws_iam_role" "rds_monitoring" {
  name = "${var.project}-${var.environment}-rds-monitoring-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "monitoring.rds.amazonaws.com" }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "rds_monitoring" {
  role       = aws_iam_role.rds_monitoring.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AmazonRDSEnhancedMonitoringRole"
}

# ── Alarmes CloudWatch RDS ────────────────────────────

resource "aws_cloudwatch_metric_alarm" "rds_cpu" {
  alarm_name          = "${var.project}-${var.environment}-rds-cpu-high"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/RDS"
  period              = 120
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "CPU RDS > 80%"

  dimensions = {
    DBInstanceIdentifier = aws_db_instance.auth_db.id
  }
}

resource "aws_cloudwatch_metric_alarm" "rds_storage" {
  alarm_name          = "${var.project}-${var.environment}-rds-storage-low"
  comparison_operator = "LessThanThreshold"
  evaluation_periods  = 1
  metric_name         = "FreeStorageSpace"
  namespace           = "AWS/RDS"
  period              = 300
  statistic           = "Average"
  threshold           = 5368709120   # 5 GB en bytes
  alarm_description   = "Stockage RDS < 5 GB"

  dimensions = {
    DBInstanceIdentifier = aws_db_instance.auth_db.id
  }
}

# ── Outputs ───────────────────────────────────────────

output "rds_auth_db_endpoint"    { value = aws_db_instance.auth_db.address }
output "rds_auth_db_port"        { value = aws_db_instance.auth_db.port }
output "rds_password_secret_arn" {
  value     = aws_secretsmanager_secret.rds_password.arn
  sensitive = true
}
