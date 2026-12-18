# Build the JAR online with GitHub Actions

This source project includes `.github/workflows/build.yml`.

1. Create a new GitHub repository.
2. Upload the *contents* of this folder to the repository (including the hidden `.github` folder).
3. Open the repository's **Actions** tab.
4. Select **Build Fabric mod** and click **Run workflow** (or push to `main`).
5. When the run finishes successfully, open the run and download the `tnt-marker-1.21.11` artifact.
6. The artifact contains the built JAR from `build/libs`.

A successful build has not been confirmed here. If the workflow fails, open the failed run and share the build log so the compile errors can be fixed. This project is still a prototype and should be tested in a separate Minecraft instance before use.
