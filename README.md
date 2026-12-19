# ChatGPT Desktop Launcher

A plugin for IntelliJ IDEA and Android Studio that adds a ChatGPT button to the
Project view toolbar. It opens a new local chat in the
[ChatGPT desktop app](https://chatgpt.com/download) for the current project.

This is an unofficial plugin. It is not affiliated with or endorsed by OpenAI.

## Features

Clicking the button opens a dropdown:

- **Run ChatGPT Desktop** opens a new local chat in the ChatGPT app with the
  project folder as its workspace. If the folder is not yet one of your ChatGPT
  projects, ChatGPT adds it as a new project.
- **Create .codex** creates a `.codex` folder in the project root, where Codex
  keeps project-level settings.
- **Run in Parent Folder** is a check box, off by default. When it is on,
  **Run ChatGPT Desktop** opens ChatGPT in the folder one level above the
  project folder. That folder becomes the workspace: ChatGPT can see sibling
  folders of the project, and the project's own `AGENTS.md` and `.codex`
  settings may not be picked up. **Create .codex** still uses the project
  folder. If the project folder is a drive root, the plugin shows an error. The
  choice is saved per project.

The settings are stored per project in `.idea/chatGptDesktopLauncher.xml`.

## Requirements

- IntelliJ IDEA or Android Studio based on platform 2023.3 (build 233) or newer.
- The ChatGPT desktop app with Codex built in, installed and signed in. This is
  the app that handles `codex://` links. The older "ChatGPT Classic" app is not
  supported: it has no way to open a folder.
- How the app is started: the plugin opens the link
  `codex://threads/new?path=<folder>&mode=codex`. The `mode=codex` parameter
  switches the app to Codex even if it was showing a ChatGPT chat. OpenAI does
  not document this parameter (it was found in the app's own link handling), so
  a future version of the app may change it.
  - Windows: if no app handles `codex://` links, the plugin shows
    "The ChatGPT desktop app is not installed".
  - macOS and Linux: the plugin uses `open` or `xdg-open` and shows an error if
    the command fails.
- The plugin is tested on Windows. macOS and Linux are supported but not tested.

## Installation

The same zip works in both IntelliJ IDEA and Android Studio. The plugin is
built against IntelliJ IDEA Community, which is the platform Android Studio
runs on.

### Option 1: Install the prebuilt zip

1. Open the [Releases](https://github.com/machine7y/ChatGptLauncher/releases)
   page and download `chatgpt-desktop-launcher-<version>.zip` from the latest release.
   Don't unpack it.
2. In the IDE, open **Settings → Plugins** (on macOS, **Settings** is under the
   **IntelliJ IDEA** or **Android Studio** menu).
3. Click the gear icon at the top and choose **Install Plugin from Disk...**.
4. Select the downloaded zip and click **OK**.
5. Restart the IDE if it asks you to.

### Option 2: Build from source

You need JDK 17 or newer, with `JAVA_HOME` pointing to it, and Git.
You don't need to install Gradle: the wrapper in the repository downloads the
right version.

1. Clone the repository:

   ```sh
   git clone https://github.com/machine7y/ChatGptLauncher.git
   cd ChatGptLauncher
   ```

2. Build the plugin:

   ```sh
   ./gradlew buildPlugin        # macOS / Linux
   gradlew.bat buildPlugin      # Windows
   ```

   The first build downloads Gradle and the IntelliJ Platform SDK, which is
   several hundred MB, so it can take a few minutes. Later builds are fast.

3. The build writes the zip to
   `build/distributions/chatgpt-desktop-launcher-<version>.zip`.
4. Install that zip as in steps 2–5 of [Option 1](#option-1-install-the-prebuilt-zip).

### Updating

To update, install a newer zip the same way. The IDE replaces the old
version.

To remove the plugin, open **Settings → Plugins → Installed**, select
**ChatGPT Desktop Launcher** and choose **Uninstall**.

## Icons

The toolbar icon and the plugin logo are generated. To change them, edit and
run:

```sh
powershell -ExecutionPolicy Bypass -File tools/icons/generate-plugin-icons.ps1
```

## Releasing

1. Bump `version` in `build.gradle.kts`, for example to `1.0.1`, and add the
   new version to `<change-notes>` in `src/main/resources/META-INF/plugin.xml`.
2. Commit and push to `master`.
3. On GitHub, open **Actions → Release → Run workflow** and run it on `master`.
   To also publish the version to JetBrains Marketplace, turn on
   **Publish to JetBrains Marketplace** before you run it.

The workflow runs the tests, builds the plugin and publishes a release tagged
and titled `v<version>` with the zip attached. It fails without publishing
anything if the tests fail or if that tag already exists.

With **Publish to JetBrains Marketplace** on, the workflow then uploads the zip
from that release to Marketplace. This needs a repository secret named
`PUBLISH_TOKEN` with a token from **My Tokens** in your Marketplace profile. A
successful run means the update was uploaded; users see it after JetBrains
approves it.

If only the upload fails, the GitHub release stays published. Check the
plugin's versions page on Marketplace first, in case the update did arrive.
If it didn't, fix the cause and choose **Re-run failed jobs** on that run.

### First Marketplace upload

The plugin is not on Marketplace yet, and Marketplace accepts the first
version of a plugin only by hand. Until then the upload step in
`.github/workflows/release.yml` uses the placeholder `MARKETPLACE_PLUGIN_ID_TODO`,
which Marketplace rejects, so nothing is published there.

1. Upload `chatgpt-desktop-launcher-<version>.zip` on
   [plugins.jetbrains.com](https://plugins.jetbrains.com) with
   **Upload plugin**.
2. Take the number from the plugin's Marketplace URL
   (`https://plugins.jetbrains.com/plugin/<ID>-...`).
3. Replace `MARKETPLACE_PLUGIN_ID_TODO` in `.github/workflows/release.yml`
   with that number, and add the link to `CLAUDE.md`.

## License

Licensed under the [MIT License](LICENSE).
