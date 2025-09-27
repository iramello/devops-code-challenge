# variable "example_variable" {
#   description = "An example variable"
#   type        = string

#   validation {
#     condition     = length(var.example_variable) > 0
#     error_message = "The example_variable must not be empty."
#   }

#   default = "default_value"
# }

# variable "env_example_variable" {
#   description = "An example variable with environment-specific defaults"
#   type        = map(string)

#   default = {
#     dev  = "dev_value"
#     prod = "prod_value"
#     test = "test_value"
#   }
# }

variable "release_name" {
  description = "The name of the Helm release"
  type        = string

  default = "ticket-service"
}
