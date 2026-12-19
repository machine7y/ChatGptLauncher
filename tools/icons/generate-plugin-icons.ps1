# Generates the plugin's icons: a simplified ChatGPT knot (five interlocking capsule loops) inside a
# Windows-style desktop window (plain outline, thicker top edge, no window buttons). The window is the
# same as in the sibling plugin Claude Desktop Launcher. Each icon comes in two variants: gray for the
# light IDE theme and white for the dark one (the IDE picks the *_dark.svg file on a dark theme).
#
# Writes:
#   src/main/resources/icons/chatgpt.svg             - 16x16 toolbar button icon, light theme
#   src/main/resources/icons/chatgpt_dark.svg        - 16x16 toolbar button icon, dark theme
#   src/main/resources/META-INF/pluginIcon.svg       - 40x40 plugin logo, light theme
#   src/main/resources/META-INF/pluginIcon_dark.svg  - 40x40 plugin logo, dark theme
#
# Run from anywhere: powershell -ExecutionPolicy Bypass -File tools/icons/generate-plugin-icons.ps1

$ErrorActionPreference = 'Stop'

# Light theme: the gray of the IDE's own New UI icons. Dark theme: white.
$lightColor = '#6C707E'
$darkColor = '#FFFFFF'
$resources = Join-Path $PSScriptRoot '..\..\src\main\resources'

# One loop of the knot, drawn around the origin; the drawing repeats it every 72 degrees.
$loop = '<rect x="1" y="-4" width="2.6" height="4.8" rx="1.3"'
$loops = (0, 72, 144, 216, 288 | ForEach-Object {
    if ($_ -eq 0) { "    $loop/>" } else { "    $loop transform=`"rotate($_)`"/>" }
}) -join "`n"

function Get-Drawing([string] $color) {
    @"
  <g fill="none" stroke="$color" stroke-width="0.5">
    <rect x="1.25" y="1.25" width="13.5" height="13.5"/>
    <path d="M1 1.5H15" stroke-width="1"/>
  </g>
  <g fill="none" stroke="$color" stroke-width="0.8" transform="translate(8 8.25)">
$loops
  </g>
"@
}

function Get-ToolbarIcon([string] $color) {
    @"
<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16">
$(Get-Drawing $color)
</svg>
"@
}

function Get-PluginLogo([string] $color) {
    @"
<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
<g transform="scale(2.5)">
$(Get-Drawing $color)
</g>
</svg>
"@
}

# UTF-8 without BOM and with LF line ends, like the rest of the resources.
function Write-Svg([string] $relativePath, [string] $content) {
    $path = Join-Path $resources $relativePath
    New-Item -ItemType Directory -Force -Path (Split-Path $path) | Out-Null
    [System.IO.File]::WriteAllText($path, ($content -replace "`r`n", "`n"), (New-Object System.Text.UTF8Encoding $false))
    Write-Output "Wrote $([System.IO.Path]::GetFullPath($path))"
}

Write-Svg 'icons\chatgpt.svg' (Get-ToolbarIcon $lightColor)
Write-Svg 'icons\chatgpt_dark.svg' (Get-ToolbarIcon $darkColor)
Write-Svg 'META-INF\pluginIcon.svg' (Get-PluginLogo $lightColor)
Write-Svg 'META-INF\pluginIcon_dark.svg' (Get-PluginLogo $darkColor)
