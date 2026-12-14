# The Branch — Web + app studio

The Branch is a native Android app project for creating a simple responsive website, previewing it, exporting site files or an Android Studio starter project, and publishing a website to GitHub Pages.

## Open in Android Studio

Open this repository as a Gradle project in Android Studio, allow Gradle sync, then run the `app` configuration on an Android device or emulator. The app needs Android 6.0 (API 23) or newer. A working Android SDK and internet connection are required to build.

## Create and export

- Edit the website title and copy, then tap **Preview website**.
- Export a website ZIP containing `index.html` and a README. The HTML is static and can be hosted on any static-site provider.
- Export an Android Studio ZIP containing a starter Gradle app project with the title and copy in its launch screen. Open the unzipped folder in Android Studio to continue building it.

## Publish with GitHub Pages

Create a repository on GitHub and provide its owner and repository name in the app. Use a fine-grained personal access token with **Contents: read and write** and **Pages: read and write** permissions for that repository. The app updates or creates `index.html` on the repository's default branch and enables GitHub Pages. A public repository is recommended; GitHub plan requirements apply to private repositories. GitHub Pages may take a few minutes to publish.

The token is used only for the current publish request; it is not saved by the app. Keep it private and revoke it from GitHub if it is exposed.
