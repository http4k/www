{{ range .Params }}{{ with site.GetPage (printf "/_sites/%s" .) }}
- **[{{ strings.TrimPrefix "http4k " .Title }}](https://{{ .Params.subdomain }}.http4k.org)**{{ if .Params.coming_soon }} (coming soon){{ end }}: {{ .Params.tagline }} {{ .Description }}{{ end }}{{ end }}
