# ══════════════════════════════════════════════════════
# MSK — Amazon Managed Streaming for Apache Kafka
# ══════════════════════════════════════════════════════

resource "aws_msk_configuration" "main" {
  name              = "${var.project}-${var.environment}-kafka-config"
  kafka_versions    = [var.msk_kafka_version]
  description       = "Configuration Kafka TransportPro"

  server_properties = <<-PROPERTIES
    auto.create.topics.enable=false
    default.replication.factor=3
    min.insync.replicas=2
    num.partitions=3
    log.retention.hours=168
    log.retention.bytes=1073741824
    compression.type=lz4
    PROPERTIES
}

resource "aws_msk_cluster" "main" {
  cluster_name           = "${var.project}-${var.environment}-kafka"
  kafka_version          = var.msk_kafka_version
  number_of_broker_nodes = var.msk_broker_count

  broker_node_group_info {
    instance_type   = var.msk_instance_type
    client_subnets  = aws_subnet.private[*].id
    security_groups = [aws_security_group.msk.id]

    storage_info {
      ebs_storage_info {
        volume_size = var.msk_ebs_volume_size
        # Autoscaling du stockage
        provisioned_throughput {
          enabled           = true
          volume_throughput = 250
        }
      }
    }
  }

  # Chiffrement en transit
  encryption_info {
    encryption_in_transit {
      client_broker = "TLS_PLAINTEXT"   # TLS ou PLAINTEXT (PLAINTEXT interne uniquement)
      in_cluster    = true
    }
  }

  # Configuration personnalisée
  configuration_info {
    arn      = aws_msk_configuration.main.arn
    revision = aws_msk_configuration.main.latest_revision
  }

  # Monitoring
  open_monitoring {
    prometheus {
      jmx_exporter  { enabled_in_broker = true }
      node_exporter  { enabled_in_broker = true }
    }
  }

  broker_logs {
    cloudwatch_logs {
      enabled   = true
      log_group = "/aws/msk/${var.project}-${var.environment}"
    }
    s3 {
      enabled = var.environment == "prod" ? true : false
      bucket  = var.environment == "prod" ? aws_s3_bucket.msk_logs[0].id : null
      prefix  = "kafka-logs/"
    }
  }

  tags = { Name = "${var.project}-${var.environment}-kafka" }
}

# ── S3 Bucket pour logs MSK (prod uniquement) ─────────

resource "aws_s3_bucket" "msk_logs" {
  count  = var.environment == "prod" ? 1 : 0
  bucket = "${var.project}-${var.environment}-msk-logs"
}

resource "aws_s3_bucket_lifecycle_configuration" "msk_logs" {
  count  = var.environment == "prod" ? 1 : 0
  bucket = aws_s3_bucket.msk_logs[0].id

  rule {
    id     = "delete-old-logs"
    status = "Enabled"
    expiration { days = 30 }
  }
}

# ── Topics Kafka pour auth-service ───────────────────
# Note : création via Terraform uniquement en dev/staging
# En prod : pipeline de migration dédié

resource "aws_msk_scram_secret_association" "main" {
  cluster_arn     = aws_msk_cluster.main.arn
  secret_arn_list = [aws_secretsmanager_secret.msk_credentials.arn]
  depends_on      = [aws_secretsmanager_secret_version.msk_credentials]
}

resource "random_password" "msk_password" {
  length  = 32
  special = false
}

resource "aws_secretsmanager_secret" "msk_credentials" {
  name                    = "AmazonMSK_${var.project}_${var.environment}_credentials"
  description             = "Credentials MSK Kafka TransportPro"
  recovery_window_in_days = 7
  kms_key_id              = aws_kms_key.main.id
}

resource "aws_secretsmanager_secret_version" "msk_credentials" {
  secret_id = aws_secretsmanager_secret.msk_credentials.id
  secret_string = jsonencode({
    username = "transportpro"
    password = random_password.msk_password.result
  })
}

# ── KMS Key pour MSK ──────────────────────────────────

resource "aws_kms_key" "main" {
  description             = "Clé KMS TransportPro ${var.environment}"
  deletion_window_in_days = 7
  enable_key_rotation     = true
}

resource "aws_kms_alias" "main" {
  name          = "alias/${var.project}-${var.environment}"
  target_key_id = aws_kms_key.main.key_id
}

# ── Outputs ───────────────────────────────────────────

output "msk_bootstrap_brokers"     { value = aws_msk_cluster.main.bootstrap_brokers }
output "msk_bootstrap_brokers_tls" { value = aws_msk_cluster.main.bootstrap_brokers_tls }
output "msk_zookeeper_connect"     { value = aws_msk_cluster.main.zookeeper_connect_string }
