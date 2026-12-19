# Proposal

## Why

The current icon (a green chat bubble inside a window) does not look like the sibling plugin Claude
Desktop Launcher and is hard to connect with ChatGPT at a glance. The user wants the same window as
in the Claude plugin, with a simplified ChatGPT symbol in place of the Claude star, and icons that
follow the IDE theme.

## What Changes

- The toolbar button icon and the plugin logo show the window of Claude Desktop Launcher (plain
  outline, thicker top edge) with a simplified ChatGPT knot inside: five interlocking capsule loops
  around a pentagonal hole. This reverses the earlier rule that the icon must not reproduce the
  OpenAI / ChatGPT logo; the decision is the user's.
- Each icon gets two variants: gray `#6C707E` for the light theme (`chatgpt.svg`, `pluginIcon.svg`)
  and white for the dark theme (`chatgpt_dark.svg`, `pluginIcon_dark.svg`), picked by the IDE.
- `tools/icons/generate-plugin-icons.ps1` generates all four files; README shows the command with
  `-ExecutionPolicy Bypass`, which this machine needs to run the script.

## Capabilities

### Modified Capabilities

- `plugin-icons`: new drawing, theme variants.

## Impact

- `tools/icons/generate-plugin-icons.ps1`, `src/main/resources/icons/chatgpt*.svg`,
  `src/main/resources/META-INF/pluginIcon*.svg`, README.
- No code changes: `plugin.xml` already points at `/icons/chatgpt.svg`, and the IDE finds the
  `_dark` files by name.
- Risk: a recognizable ChatGPT symbol in an unofficial plugin may draw a trademark objection from
  OpenAI or from Marketplace moderation.
