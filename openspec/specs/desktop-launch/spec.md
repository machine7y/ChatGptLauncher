# desktop-launch Specification

## Purpose

Opens the ChatGPT desktop app on a new local chat for the current project straight from the IDE,
and tells the user when ChatGPT cannot be opened.

## Requirements

### Requirement: Dropdown items
The plugin's toolbar button SHALL be the first button of the Project view toolbar and SHALL open a dropdown with, in this order: "Run ChatGPT Desktop", a separator, "Create .codex", a separator, "Run in Parent Folder".

#### Scenario: Opening the dropdown
- **WHEN** the user clicks the plugin's button in the Project view toolbar
- **THEN** the dropdown shows "Run ChatGPT Desktop", a separator, "Create .codex", a separator and "Run in Parent Folder", and no other item

### Requirement: Run ChatGPT Desktop
"Run ChatGPT Desktop" SHALL open the link `codex://threads/new?path=<launch directory>&mode=codex` with no other parameter, so that the ChatGPT app opens a new local chat in its Codex mode with the launch directory as its workspace, whichever mode the app was in before.

#### Scenario: Plain run
- **WHEN** the project folder is `D:\work\app`, "Run in Parent Folder" is off and the user clicks "Run ChatGPT Desktop"
- **THEN** the plugin opens `codex://threads/new?path=D%3A%5Cwork%5Capp&mode=codex`

#### Scenario: App was showing a ChatGPT chat
- **WHEN** the ChatGPT app is open in its Chat mode and the user clicks "Run ChatGPT Desktop"
- **THEN** the app switches to its Codex mode and shows the new local chat for the launch directory

#### Scenario: No prompt is passed
- **WHEN** the user clicks "Run ChatGPT Desktop"
- **THEN** the opened link has no `prompt` or `originUrl` parameter

### Requirement: Link encoding
The plugin SHALL URL-encode the folder with UTF-8 percent-encoding, encoding a space as `%20` (never `+`) and every character that has a meaning in a URL, such as `&`, `#`, `%`, `+`, `=`, `\`, `:` and `/`. The folder SHALL be the absolute, normalized launch directory with the operating system's own separators.

#### Scenario: Windows path
- **WHEN** the launch directory is `D:\My Projects\app`
- **THEN** the link is `codex://threads/new?path=D%3A%5CMy%20Projects%5Capp&mode=codex`

#### Scenario: Path with Cyrillic letters
- **WHEN** the launch directory is `/home/user/проект`
- **THEN** the path parameter is `%2Fhome%2Fuser%2F%D0%BF%D1%80%D0%BE%D0%B5%D0%BA%D1%82`

#### Scenario: Path with URL characters
- **WHEN** the launch directory is `/work/a&b #1+c`
- **THEN** the path parameter is `%2Fwork%2Fa%26b%20%231%2Bc`

### Requirement: ChatGPT missing on Windows
On Windows, before opening the link, the plugin SHALL check whether any application is registered for `codex://` links. If none is, it MUST NOT open the link and SHALL show an error saying that the ChatGPT desktop app is not installed and asking to install it. If the check itself fails, the plugin SHALL open the link anyway.

#### Scenario: ChatGPT not installed
- **WHEN** no application handles `codex://` links and the user clicks "Run ChatGPT Desktop"
- **THEN** an error dialog asks the user to install the ChatGPT desktop app and no link is opened

#### Scenario: Check unavailable
- **WHEN** the system query for the `codex://` handler fails for a reason other than "no association"
- **THEN** the plugin opens the link as usual

### Requirement: Opening the link fails on macOS or Linux
On macOS and Linux the plugin SHALL watch the system command that opens the link without blocking the IDE. If that command exits with a non-zero code, the plugin SHALL show an error that includes the command's output and asks the user to install the ChatGPT desktop app.

#### Scenario: No handler on Linux
- **WHEN** `xdg-open` exits with a non-zero code because no application handles `codex://` links
- **THEN** an error dialog shows the output of `xdg-open` and asks the user to install the ChatGPT desktop app

#### Scenario: Link opened
- **WHEN** `open` exits with code 0
- **THEN** no error is shown

### Requirement: Launch errors are shown
Any other failure while opening ChatGPT, such as the system command not starting, SHALL be shown to the user in an error dialog that names the cause, and MUST NOT be silently ignored.

#### Scenario: Command cannot be started
- **WHEN** the system command that opens links cannot be started
- **THEN** an error dialog says that ChatGPT Desktop could not be opened and includes the reason
