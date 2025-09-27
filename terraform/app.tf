resource "helm_release" "ticket_service" {
  name             = var.release_name
  namespace        = "ticketing"
  create_namespace = true
  chart            = "../helm"
  force_update     = true
  wait             = false

  set = [
    {
      name  = "appVersion"
      value = "1.0.0"
    },
    {
      name  = "image.tag"
      value = "local"
    },
    {
      name  = "image.pullPolicy"
      value = "Never"
    }
  ]
}
