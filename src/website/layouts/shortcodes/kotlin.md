{{ $file := .Get "file" }}
{{ $region := .Get "region" -}}
{{ $filePath := printf "%s/%s" .Page.Path $file }}

{{ with readFile $filePath }}
{{ $code := partial "utilities/code-region.html" (dict "code" . "region" $region "file" $filePath) -}}
```kotlin
{{ $code }}
```
{{ else }}
{{ errorf "File not found: %s" $filePath }}
{{ end }}
