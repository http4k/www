# {{ .Title }}

{{ .RenderShortcodes }}
{{ range .Pages }}
- [{{ .Title }}]({{ .RelPermalink }})
{{ end }}
