# plugin-icons Specification

## Purpose

Defines how the plugin presents itself visually in the IDE and on JetBrains Marketplace: the icon
of its toolbar button and the plugin logo.

## Requirements

### Requirement: Toolbar button icon
The plugin's toolbar button SHALL show a simplified ChatGPT knot inside a Windows-style desktop window: the window of the sibling plugin Claude Desktop Launcher (a plain rectangle outline with a thicker top edge and no window buttons), with five interlocking capsule loops around a pentagonal hole centered in the window body in place of the Claude star. The window and the knot MUST use one color.

#### Scenario: Button in the Project view toolbar
- **WHEN** the user opens a project and looks at the Project view toolbar
- **THEN** the plugin's button shows the ChatGPT knot inside the window

### Requirement: Plugin logo
The plugin logo SHALL show the same drawing as the toolbar button icon.

#### Scenario: Plugin list in the IDE
- **WHEN** the user opens Settings | Plugins and finds the plugin
- **THEN** its logo shows the ChatGPT knot inside the window, matching the toolbar button

### Requirement: Readable in light and dark themes
The toolbar button icon and the plugin logo SHALL each come in a light-theme variant drawn in gray `#6C707E` and a dark-theme variant drawn in white, and the IDE SHALL show the variant matching the current theme.

#### Scenario: Dark theme
- **WHEN** the IDE uses a dark theme
- **THEN** the toolbar button and the plugin logo are drawn in white and the window outline, thicker top edge and knot are clearly visible against the background

#### Scenario: Light theme
- **WHEN** the IDE uses a light theme
- **THEN** the toolbar button and the plugin logo are drawn in gray and the window outline, thicker top edge and knot are clearly visible against the background
