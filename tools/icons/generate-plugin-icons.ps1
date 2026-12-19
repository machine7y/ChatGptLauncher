# Generates the plugin's icons: a green speech bubble inside a Windows-style desktop window
# (plain outline, thicker top edge, no window buttons). The OpenAI logo is deliberately not used.
#
# Writes:
#   src/main/resources/icons/chatgpt.svg        - 16x16 toolbar button icon
#   src/main/resources/META-INF/pluginIcon.svg  - 40x40 plugin logo, the same drawing scaled 2.5x
#
# Run from anywhere: powershell -File tools/icons/generate-plugin-icons.ps1

$ErrorActionPreference = 'Stop'

# ChatGPT green: mid-tone, so it reads on both light and dark IDE toolbars.
$color = '#10A37F'
$resources = Join-Path $PSScriptRoot '..\..\src\main\resources'

$drawing = @"
  <g fill="none" stroke="$color" stroke-width="0.5">
    <rect x="1.25" y="1.25" width="13.5" height="13.5"/>
    <path d="M1 1.5H15" stroke-width="1"/>
  </g>
  <g fill="$color">
    <rect x="3.5" y="4.25" width="9" height="6" rx="1.5"/>
    <path d="M5.25 10 L4.75 12.75 L8 10 Z"/>
  </g>
"@

$toolbarIcon = @"
<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16">
$drawing
</svg>
"@

$pluginLogo = @"
<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
<g transform="scale(2.5)">
$drawing
</g>
</svg>
"@

# UTF-8 without BOM and with LF line ends, like the rest of the resources.
function Write-Svg([string] $relativePath, [string] $content) {
    $path = Join-Path $resources $relativePath
    New-Item -ItemType Directory -Force -Path (Split-Path $path) | Out-Null
    [System.IO.File]::WriteAllText($path, ($content -replace "`r`n", "`n"), (New-Object System.Text.UTF8Encoding $false))
    Write-Output "Wrote $([System.IO.Path]::GetFullPath($path))"
}

Write-Svg 'icons\chatgpt.svg' $toolbarIcon
Write-Svg 'META-INF\pluginIcon.svg' $pluginLogo
