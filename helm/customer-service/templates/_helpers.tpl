{{- define "customer-service.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "customer-service.fullname" -}}
{{- printf "%s" (include "customer-service.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end -}}
