# ══════════════════════════════════════════════════════
# EKS — Cluster Kubernetes géré
# ══════════════════════════════════════════════════════

# ── IAM Role EKS Control Plane ────────────────────────

resource "aws_iam_role" "eks_cluster" {
  name = "${var.project}-${var.environment}-eks-cluster-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "eks.amazonaws.com" }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "eks_cluster_policy" {
  role       = aws_iam_role.eks_cluster.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonEKSClusterPolicy"
}

# ── IAM Role EKS Node Group ───────────────────────────

resource "aws_iam_role" "eks_nodes" {
  name = "${var.project}-${var.environment}-eks-nodes-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "ec2.amazonaws.com" }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "eks_worker_node_policy" {
  role       = aws_iam_role.eks_nodes.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonEKSWorkerNodePolicy"
}

resource "aws_iam_role_policy_attachment" "eks_cni_policy" {
  role       = aws_iam_role.eks_nodes.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonEKS_CNI_Policy"
}

resource "aws_iam_role_policy_attachment" "eks_ecr_readonly" {
  role       = aws_iam_role.eks_nodes.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonEC2ContainerRegistryReadOnly"
}

# ── EKS Cluster ───────────────────────────────────────

resource "aws_eks_cluster" "main" {
  name     = "${var.project}-${var.environment}"
  role_arn = aws_iam_role.eks_cluster.arn
  version  = var.eks_cluster_version

  vpc_config {
    subnet_ids              = aws_subnet.private[*].id
    security_group_ids      = [aws_security_group.eks_nodes.id]
    endpoint_private_access = true
    endpoint_public_access  = true    # Mettre false en prod, accès via VPN
  }

  # Logs Control Plane → CloudWatch
  enabled_cluster_log_types = ["api", "audit", "authenticator", "controllerManager", "scheduler"]

  depends_on = [
    aws_iam_role_policy_attachment.eks_cluster_policy
  ]
}

# ── EKS Node Group ────────────────────────────────────

resource "aws_eks_node_group" "main" {
  cluster_name    = aws_eks_cluster.main.name
  node_group_name = "${var.project}-${var.environment}-nodes"
  node_role_arn   = aws_iam_role.eks_nodes.arn
  subnet_ids      = aws_subnet.private[*].id
  instance_types  = [var.eks_node_instance_type]

  scaling_config {
    desired_size = var.eks_node_desired_size
    min_size     = var.eks_node_min_size
    max_size     = var.eks_node_max_size
  }

  update_config {
    max_unavailable = 1
  }

  # Mise à jour automatique des AMIs
  launch_template {
    name    = aws_launch_template.eks_nodes.name
    version = aws_launch_template.eks_nodes.latest_version
  }

  depends_on = [
    aws_iam_role_policy_attachment.eks_worker_node_policy,
    aws_iam_role_policy_attachment.eks_cni_policy,
    aws_iam_role_policy_attachment.eks_ecr_readonly,
  ]

  lifecycle {
    ignore_changes = [scaling_config[0].desired_size]
  }
}

resource "aws_launch_template" "eks_nodes" {
  name_prefix   = "${var.project}-${var.environment}-eks-lt-"
  instance_type = var.eks_node_instance_type

  block_device_mappings {
    device_name = "/dev/xvda"
    ebs {
      volume_size           = 50
      volume_type           = "gp3"
      delete_on_termination = true
      encrypted             = true
    }
  }

  metadata_options {
    http_endpoint               = "enabled"
    http_tokens                 = "required"   # IMDSv2 obligatoire (sécurité)
    http_put_response_hop_limit = 1
  }

  tag_specifications {
    resource_type = "instance"
    tags = {
      Name        = "${var.project}-${var.environment}-eks-node"
      Environment = var.environment
    }
  }
}

# ── Namespace Kubernetes ──────────────────────────────

resource "kubernetes_namespace" "transportpro" {
  metadata {
    name = "transportpro"
    labels = {
      environment = var.environment
      project     = var.project
    }
  }
  depends_on = [aws_eks_cluster.main]
}

# ── Outputs ───────────────────────────────────────────

output "eks_cluster_name"                      { value = aws_eks_cluster.main.name }
output "eks_cluster_endpoint"                  { value = aws_eks_cluster.main.endpoint }
output "eks_cluster_certificate_authority_data" { value = aws_eks_cluster.main.certificate_authority[0].data }

# Alias utilisés par les providers kubernetes et helm
locals {
  eks_cluster_name                      = aws_eks_cluster.main.name
  eks_cluster_endpoint                  = aws_eks_cluster.main.endpoint
  eks_cluster_certificate_authority_data = aws_eks_cluster.main.certificate_authority[0].data
}

module "eks" {
  source = "./modules/eks_alias"
  cluster_name                      = aws_eks_cluster.main.name
  cluster_endpoint                  = aws_eks_cluster.main.endpoint
  cluster_certificate_authority_data = aws_eks_cluster.main.certificate_authority[0].data
}
