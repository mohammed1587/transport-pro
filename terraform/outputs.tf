# ══════════════════════════════════════════════════════
# OUTPUTS — Récapitulatif de toute l'infrastructure
# ══════════════════════════════════════════════════════

output "infrastructure_summary" {
  description = "Récapitulatif de l'infrastructure déployée"
  value = {
    environment = var.environment
    region      = var.aws_region

    eks = {
      cluster_name     = aws_eks_cluster.main.name
      cluster_endpoint = aws_eks_cluster.main.endpoint
      k8s_version      = var.eks_cluster_version
    }

    rds = {
      endpoint   = aws_db_instance.auth_db.address
      port       = aws_db_instance.auth_db.port
      db_name    = var.rds_db_name
      multi_az   = aws_db_instance.auth_db.multi_az
    }

    redis = {
      endpoint = aws_elasticache_cluster.main.cache_nodes[0].address
      port     = aws_elasticache_cluster.main.cache_nodes[0].port
    }

    kafka = {
      bootstrap_brokers     = aws_msk_cluster.main.bootstrap_brokers
      bootstrap_brokers_tls = aws_msk_cluster.main.bootstrap_brokers_tls
    }

    networking = {
      vpc_id              = aws_vpc.main.id
      private_subnet_ids  = aws_subnet.private[*].id
      public_subnet_ids   = aws_subnet.public[*].id
    }
  }
}

output "kubeconfig_command" {
  description = "Commande pour configurer kubectl"
  value       = "aws eks update-kubeconfig --name ${aws_eks_cluster.main.name} --region ${var.aws_region}"
}
