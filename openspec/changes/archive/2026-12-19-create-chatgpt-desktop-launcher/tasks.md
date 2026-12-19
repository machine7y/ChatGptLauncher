# Tasks

## 1. Project scaffolding

- [x] 1.1 Copy the Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`) from Claude Desktop Launcher; add `settings.gradle.kts` (`rootProject.name = "chatgpt-desktop-launcher"`), `build.gradle.kts` (same plugins, platform, test dependencies and task settings as the Claude plugin) and `.gitignore`; verify `gradlew.bat help` succeeds
- [x] 1.2 Add `src/main/resources/META-INF/plugin.xml` (id `com.yuraw.chatgptdesktop`, name "ChatGPT Desktop Launcher", unofficial note, change notes 1.0.0), `messages/ChatGptDesktopBundle.properties` and `ChatGptDesktopBundle`; verify `gradlew.bat compileJava` succeeds

## 2. Link and launch directory

- [x] 2.1 Implement `ChatGptDesktopUri` (`codex://threads/new?path=` + UTF-8 encoding, `%20` for spaces) with `ChatGptDesktopUriTest` covering the Windows path, Cyrillic, URL characters and relative paths from the desktop-launch spec; verify the tests pass
- [x] 2.2 Implement `LaunchDirectoryResolver` with `LaunchDirectoryResolverTest` (flag off, flag on, non-normalized path, filesystem root); verify the tests pass

- [x] 2.3 Add `mode=codex` to the link built by `ChatGptDesktopUri` and update `ChatGptDesktopUriTest` (full link for the Windows path, path parameter still decodes to the folder, only `path` and `mode=codex` present); verify the tests pass and describe the undocumented parameter in README

## 3. Opening the link

- [x] 3.1 Implement `UriOpener`, `ProcessStarter`, `ProtocolHandlerCheck`, `ShellProtocolHandlerCheck` and `WindowsUriOpener` (check of the `codex` scheme, `ChatGptDesktopNotInstalledException`) with `ShellProtocolHandlerCheckTest` and `WindowsUriOpenerTest`; verify the tests pass, including the real check of a made-up scheme on Windows
- [x] 3.2 Implement `ExitCodeCheckingUriOpener` (macOS `open`, Linux `xdg-open`) and `ChatGptDesktopErrorDialog` with `ExitCodeCheckingUriOpenerTest` and `FakeProcess`; verify the tests pass
- [x] 3.3 Add `ChatGptDesktopBundleTest` for the user-facing error texts (no parent folder, not installed, open command failed); verify the tests pass

## 4. Settings, actions and dropdown

- [x] 4.1 Implement `ChatGptDesktopSettingsState` (project service, `.idea/chatGptDesktopLauncher.xml`) and `ChatGptDesktopLauncher` (resolves the folder, opens the link, shows errors); verify `gradlew.bat test` passes
- [x] 4.2 Implement `RunChatGptDesktopAction`, `CreateCodexFolderAction` and `RunInParentFolderAction`, and register the popup group first in `ProjectViewToolbar` with the items and separators in spec order; verify `gradlew.bat buildPlugin` produces `build/distributions/chatgpt-desktop-launcher-1.0.0.zip`

## 5. Icons

- [x] 5.1 Write `tools/icons/generate-plugin-icons.ps1` (comment at the top saying what it generates and where) that writes `src/main/resources/icons/chatgpt.svg` and `META-INF/pluginIcon.svg`; run it with `powershell -File tools/icons/generate-plugin-icons.ps1`, reference the icon from `plugin.xml`, and verify both files are produced and are valid XML

## 6. CI/CD

- [x] 6.1 Add `.github/workflows/ci.yml` and `.github/workflows/release.yml` adapted from the Claude plugin (asset `chatgpt-desktop-launcher-<version>.zip`, `pluginId=MARKETPLACE_PLUGIN_ID_TODO` with a comment on how to replace it); verify no `37500` or `36306` remains and the YAML parses

## 7. Documentation

- [x] 7.1 Write `README.md` (features, requirements, installation, releasing including the first manual Marketplace upload, license), `CLAUDE.md` and `LICENSE` (MIT); verify every file name, menu item and command named in README matches the code and build output

## 8. Integration check

- [x] 8.1 Run `gradlew.bat clean test buildPlugin`; verify all tests pass and the zip contains the plugin jar with `plugin.xml`, both icons and the bundle
- [x] 8.2 Record in README and the plugin description that ChatGPT adds a folder that is not yet one of its projects as a new project (confirmed by the user); verify the wording is present in both
- [x] 8.3 Ask the user to try the plugin in the IDE (`gradlew.bat runIde` or installing the zip): the button is first in the Project view toolbar, the dropdown order matches the spec, Create .codex and Run in Parent Folder work, and the icon reads in light and dark themes

## Workflow follow-up

- Archive the change after review; per the user's rules, archiving and committing are one action. The git repository (branch `master`) was created at the user's request before apply.
