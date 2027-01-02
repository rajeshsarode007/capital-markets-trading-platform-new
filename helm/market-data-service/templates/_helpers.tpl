{{- define "market-data-service.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "market-data-service.fullname" -}}
{{- printf "%s" (include "market-data-service.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end -}}
