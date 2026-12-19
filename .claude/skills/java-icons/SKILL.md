---
name: java-icons
description: Project icons live as generation scripts in tools/icons/, not as one-off inline code. Load before creating, redrawing, or updating any project icon (tray, window, favicon).
---

# Project icons

## Before generating

Check `tools/icons/*.ps1` for an existing script:

- **Fits** — rerun it (`powershell -File tools/icons/<script>.ps1`), tweaking
  parameters (color, text, size) in the file itself if needed.
- **Doesn't fit** — a new file in `tools/icons/`, name describing the result
  (`generate-tray-icon-dark.ps1`); don't overwrite an existing script if it
  might still be needed separately.

## After generating

The script stays in `tools/icons/` once the task is done — don't leave the
generation code only as a one-off terminal command. Script requirements:

- runs with no manual steps: `powershell -File tools/icons/<script>.ps1`;
- a comment at the top — what it generates and where it saves it (see
  `generate-icon.ps1`).
