# launch-directory Specification

## Purpose

Defines the folder ChatGPT is opened with as its workspace, the user setting that switches between
the project folder and its parent folder, and the creation of the project's `.codex` folder.

## Requirements

### Requirement: Run in Parent Folder setting
The dropdown SHALL show a check box named "Run in Parent Folder" as its last item, directly below the separator that follows "Create .codex". The check box MUST be off until the user turns it on.

#### Scenario: Default state
- **WHEN** the user opens the dropdown in a project where the setting was never changed
- **THEN** "Run in Parent Folder" is shown unchecked as the last item of the dropdown

#### Scenario: Toggling the setting
- **WHEN** the user clicks "Run in Parent Folder"
- **THEN** its checked state is inverted and ChatGPT is not opened

### Requirement: Setting is stored per project
The plugin SHALL remember the state of "Run in Parent Folder" separately for each project and MUST preserve it across IDE restarts.

#### Scenario: Restart
- **WHEN** the user turns the setting on, restarts the IDE and reopens the same project
- **THEN** the setting is still on

#### Scenario: Another project
- **WHEN** the setting is on in project A and the user opens project B where it was never changed
- **THEN** the setting is off in project B

### Requirement: Working directory
"Run ChatGPT Desktop" SHALL open ChatGPT with the project folder as its workspace while "Run in Parent Folder" is off, and with the folder one level above the project folder while it is on.

#### Scenario: Setting off
- **WHEN** the project folder is `/work/app`, the setting is off and the user clicks "Run ChatGPT Desktop"
- **THEN** ChatGPT opens with workspace `/work/app`

#### Scenario: Setting on
- **WHEN** the project folder is `/work/app`, the setting is on and the user clicks "Run ChatGPT Desktop"
- **THEN** ChatGPT opens with workspace `/work`

### Requirement: Project folder without a parent
When "Run in Parent Folder" is on and the project folder has no parent directory, the plugin MUST NOT open ChatGPT and SHALL show an error that explains why.

#### Scenario: Project at a filesystem root
- **WHEN** the project folder is `D:\` or `/`, the setting is on and the user clicks "Run ChatGPT Desktop"
- **THEN** ChatGPT is not opened and an error says that the project folder has no parent folder

### Requirement: Create .codex
"Create .codex" SHALL create an empty `.codex` folder in the project folder and make it visible in the Project view. If the folder already exists, the plugin SHALL tell the user so and change nothing. If it cannot be created, the plugin SHALL show an error with the reason.

#### Scenario: Folder is missing
- **WHEN** the project folder is `/work/app` without `.codex` and the user clicks "Create .codex"
- **THEN** the folder `/work/app/.codex` is created and shown in the Project view

#### Scenario: Folder already exists
- **WHEN** `/work/app/.codex` already exists and the user clicks "Create .codex"
- **THEN** a message says that the `.codex` folder already exists and nothing is changed

#### Scenario: Folder cannot be created
- **WHEN** creating `/work/app/.codex` fails, for example because the project folder is read-only
- **THEN** an error dialog says that the `.codex` folder could not be created and includes the reason

### Requirement: Create .codex is unaffected by the setting
"Create .codex" SHALL create the folder in the project folder regardless of the "Run in Parent Folder" setting.

#### Scenario: Create .codex with the setting on
- **WHEN** the project folder is `/work/app`, the setting is on and the user clicks "Create .codex"
- **THEN** the folder `/work/app/.codex` is created
