{{- define "settlement-service.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "settlement-service.fullname" -}}
{{- printf "%s" (include "settlement-service.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end -}}
