# Publishing on GitHub

The archive is a source project, not a remotely published library. Verify
the name and namespace availability and review your employer's intellectual
property policy before sharing. The example is generic; do not include
employer-owned code, secrets, or private schema data.

## Create a repository

After extracting the zip, open the project in VS Code. Review LICENSE,
README, version and group. Run the full test suite with Docker. Then:

```bash
git init -b main
git add .
git diff --cached --stat
git commit -m "Initial modular Java diagnostics library"
```

Create an empty GitHub repository named `java-diagnostics` using your own
account. For the first push, choose the visibility explicitly (private for
review, public when ready). Use your actual URL:

```bash
git remote add origin https://github.com/YOUR_USERNAME/java-diagnostics.git
git push -u origin main
```

Alternatively with authenticated GitHub CLI, after review:

```bash
gh repo create java-diagnostics --private --source=. --remote=origin --push
```

The GitHub Actions workflow will run a Java 21/26 matrix on push and PR.
Review failures before creating a release; use Dependabot PRs to review
dependency updates. For hardened public CI, pin actions to reviewed
full commit SHAs rather than floating major tags. Enable branch protection,
require passing CI, and use the wrapper validation action.

## Versioned releases

The initial build uses 0.1.0-SNAPSHOT. For a local release candidate:

```bash
./gradlew clean check publishToMavenLocal   -PpublicationGroup=io.github.YOUR_USERNAME -PreleaseVersion=0.1.0
```

Only after the tests pass, update your project metadata and version consistently
and tag it:

```bash
git tag -a v0.1.0 -m "Release 0.1.0"
git push origin v0.1.0
```

Use GitHub Releases to attach release artifacts and summarize CHANGELOG.
The Gradle build includes Maven publications, source JARs and Javadoc JARs.
Before public Maven Central publishing, verify namespace ownership, set
complete POM metadata (project URL, SCM, developer details), configure required
signing and the active Central Portal publishing flow for your account.
Do not put tokens, credentials or signing keys in the repository. There is no
automatic remote publish task; that is deliberate until ownership and release
requirements are confirmed.

References: [GitHub repositories](https://docs.github.com/en/repositories),
[Gradle Maven Publish](https://docs.gradle.org/current/userguide/publishing_maven.html),
[Central publishing](https://central.sonatype.org/publish/publish-guide/).
