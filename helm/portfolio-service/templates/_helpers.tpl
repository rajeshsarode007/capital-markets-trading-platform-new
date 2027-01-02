{{- define "portfolio-service.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "portfolio-service.fullname" -}}
{{- printf "%s" (include "portfolio-service.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end -}}
