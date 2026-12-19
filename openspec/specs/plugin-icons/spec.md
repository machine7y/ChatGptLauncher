# plugin-icons Specification

## Purpose

Defines how the plugin presents itself visually in the IDE and on JetBrains Marketplace: the icon
of its toolbar button and the plugin logo.

## Requirements

### Requirement: Toolbar button icon
The plugin's toolbar button SHALL show a chat bubble inside a Windows-style desktop window: a plain green rectangle with a thicker top edge, no window buttons, and a filled green speech bubble centered in the window body. The icon MUST NOT reproduce the OpenAI or ChatGPT logo.

#### Scenario: Button in the Project view toolbar
- **WHEN** the user opens a project and looks at the Project view toolbar
- **THEN** the plugin's button shows the chat bubble inside the green window

### Requirement: Plugin logo
The plugin logo SHALL show the same drawing as the toolbar button icon.

#### Scenario: Plugin list in the IDE
- **WHEN** the user opens Settings | Plugins and finds the plugin
- **THEN** its logo shows the chat bubble inside the green window, matching the toolbar button

### Requirement: Readable in light and dark themes
The toolbar button icon and the plugin logo SHALL stay recognizable on both the light and the dark IDE theme.

#### Scenario: Dark theme
- **WHEN** the IDE uses a dark theme
- **THEN** the window outline, thicker top edge and chat bubble are clearly visible against the toolbar background

#### Scenario: Light theme
- **WHEN** the IDE uses a light theme
- **THEN** the window outline, thicker top edge and chat bubble are clearly visible against the toolbar background
