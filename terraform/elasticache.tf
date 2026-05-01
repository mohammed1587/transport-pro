# ══════════════════════════════════════════════════════
# ELASTICACHE — Redis
# Utilisé pour : blacklist tokens, historique passwords,
#                rate limiting, cache sessions
# ══════════════════════════════════════════════════════

resource "aws_elasticache_subnet_group" "main" {
  name        = "${var.project}-${var.environment}-redis-subnet"
  description = "Subnet group ElastiCache Redis"
  subnet_ids  = aws_subnet.private[*].id
}

resource "aws_elasticache_parameter_group" "redis7" {
  name        = "${var.project}-${var.environment}-redis7"
  family      = "redis7"
  description = "Paramètres Redis 7 TransportPro"

  parameter {
    name  = "maxmemory-policy"
    value = "allkeys-lru"   # Éviction LRU si mémoire pleine
  }

  parameter {
    name  = "notify-keyspace-events"
    value = "Ex"            # Notifications expiration clés
  }
}

resource "random_password" "redis_auth_token" {
  length  = 32
  special = false   # Redis AUTH token — pas de caractères spéciaux
}

resource "aws_secretsmanager_secret" "redis_auth_token" {
  name                    = "${var.project}/${var.environment}/redis/auth-token"
  description             = "Token d'authentification Redis ElastiCache"
  recovery_window_in_days = 7
}

resource "aws_secretsmanager_secret_version" "redis_auth_token" {
  secret_id     = aws_secretsmanager_secret.redis_auth_token.id
  secret_string = jsonencode({ auth_token = random_password.redis_auth_token.result })
}

resource "aws_elasticache_cluster" "main" {
  cluster_id           = "${var.project}-${var.environment}-redis"
  engine               = "redis"
  engine_version       = var.redis_engine_version
  node_type            = var.redis_node_type
  num_cache_nodes      = var.redis_num_cache_nodes
  parameter_group_name = aws_elasticache_parameter_group.redis7.name
  subnet_group_name    = aws_elasticache_subnet_group.main.name
  security_group_ids   = [aws_security_group.redis.id]
  port                 = 6379

  # Chiffrement en transit et au repos
  transit_encryption_enabled = true
  auth_token                 = random_password.redis_auth_token.result
  at_rest_encryption_enabled = true

  # Backups (uniquement sur prod)
  snapshot_retention_limit = var.environment == "prod" ? 5 : 0
  snapshot_window          = "03:00-04:00"

  maintenance_window = "mon:04:00-mon:05:00"

  tags = { Name = "${var.project}-${var.environment}-redis" }
}

# ── Alarme CloudWatch Redis ───────────────────────────

resource "aws_cloudwatch_metric_alarm" "redis_memory" {
  alarm_name          = "${var.project}-${var.environment}-redis-memory-high"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "DatabaseMemoryUsagePercentage"
  namespace           = "AWS/ElastiCache"
  period              = 120
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Mémoire Redis > 80%"

  dimensions = {
    CacheClusterId = aws_elasticache_cluster.main.cluster_id
  }
}

# ── Outputs ───────────────────────────────────────────

output "redis_endpoint"             { value = aws_elasticache_cluster.main.cache_nodes[0].address }
output "redis_port"                 { value = aws_elasticache_cluster.main.cache_nodes[0].port }
output "redis_auth_token_secret_arn" {
  value     = aws_secretsmanager_secret.redis_auth_token.arn
  sensitive = true
}
