locals {
  # Our AWS regions, in this special case we use minikube as special value to point to it.
  # Do note that if you forget to switch to the proper environment (default workspace),
  # it will fail on purpose to avoid deploying to the wrong environment.
  aws_regions = [
    "minikube",  # "local-minikube" will be used for this demo
    "us-east-1", # "dev-us-east-1" for example in real world
    "us-west-2"
  ]

  # Find the region by checking if the workspace ends with a known AWS region
  region = [for region in local.aws_regions : region if endswith(terraform.workspace, region)][0]

  # Length of the region part including the preceding dash
  region_length_with_dash = length(local.region) + 1

  # Extract the env part from the workspace name
  env = substr(terraform.workspace, 0, length(terraform.workspace) - local.region_length_with_dash)
}

