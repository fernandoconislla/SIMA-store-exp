# SIMA Store — M2 experimental lab

An isolated **Android Java + XML** experiment for **OWASP Mobile Top 10:2024 — M2: Inadequate Supply Chain Security**. It is **not** the finished SIMA Store game retailer.

## Objective

Identify a real third-party library embedded in an Android APK, determine its exact version from decompiled application artifacts, and reproduce a version-specific vulnerability.

| Build property | Dependency | CVE-2022-36033 |
| --- | --- | --- |
| `-PjsoupVersion=1.14.3` | `org.jsoup:jsoup:1.14.3` | Vulnerable |
| `-PjsoupVersion=1.15.3` | `org.jsoup:jsoup:1.15.3` | Patched for **this CVE only** |

**Upstream evidence:** [jsoup security advisory GHSA-gp7f-rwcx-9369](https://github.com/jhy/jsoup/security/advisories/GHSA-gp7f-rwcx-9369) and [upstream regression test/fix](https://github.com/jhy/jsoup/commit/4ea768d96b3d232e63edef9594766d44597b3882).

CVE-2022-36033 arises when untrusted HTML is cleaned with the nondefault setting `Safelist.preserveRelativeLinks(true)`. Crafted control characters can disguise a `javascript:` URL so that some older jsoup versions retain the unsafe `href`, while a browser may later interpret it as JavaScript.

## Confirmed results

GitHub Actions builds two APKs and executes the same tests against both versions. [Successful dual-version CI run](https://github.com/fernandoconislla/SIMA-store-exp/actions/runs/47147886221).

* Java 17 / Android SDK 35 / Gradle 8.9, with Android Gradle plugin 8.7.3.
* The resolved Maven dependency is packaged in Android DEX, and the original JAR's Maven metadata is preserved under `assets/dependencies/org.jsoup/jsoup/` along with a resolved-version record. This metadata is deliberately preserved to make the mobile reverse-engineering lesson reproducible.
* Both builds are checked by automated JADX and Apktool decompilation. Some unrelated JADX method reconstructions may fail; the pipeline verifies the recovered sources, Smali and Maven metadata separately.
* `JsoupCve202236033Test` proves that the crafted `href` **survives cleaning in 1.14.3** and **is removed by 1.15.3**. A benign HTTPS link is retained in both builds.
* Three JVM unit tests pass in each build.

## Run the experiment

Download the APK artifacts under **GitHub Actions → M2 dependency experiment**. They are named `m2-jsoup-1.14.3` and `m2-jsoup-1.15.3`.

To build locally, install Java 17 and the Android SDK (API 35), then run:

```bash
gradle :app:assembleDebug :app:testDebugUnitTest -PjsoupVersion=1.14.3
gradle :app:assembleDebug :app:testDebugUnitTest -PjsoupVersion=1.15.3
```

Each build writes `app/build/outputs/apk/debug/app-debug.apk`. The second command replaces the first output, so copy it before building the other version.

Inspect the actual APK, without relying on the source repository:

```bash
unzip -p app-debug.apk assets/dependencies/org.jsoup/jsoup/META-INF/maven/org.jsoup/jsoup/pom.properties
unzip -p app-debug.apk assets/dependencies/org.jsoup/jsoup/resolved.properties
```

Use JADX to find `org.jsoup.Jsoup` and Apktool to find `org/jsoup/Jsoup.smali`. Do not treat the existence of `org.jsoup` alone as proof of a specific version.

## Remaining acceptance gate: Android runtime

**Not yet validated on Genymotion or a physical device.** The current activity displays a harmless fixed review, so it does **not** exercise CVE-2022-36033 in the Android UI.

Next, build a review-preview screen that accepts untrusted review HTML, cleans it with `Safelist.basic().preserveRelativeLinks(true)`, and renders the result in a WebView. On the vulnerable APK, test whether clicking a crafted link actually executes JavaScript; repeat using the patched APK. Record screen behavior and device/Android System WebView versions. Only after verifying this behavior should M2 be integrated into the full SIMA Store retailer.

**Scope note:** This repository is for controlled educational testing. A vulnerability being present in a dependency does not, by itself, prove that an application is exploitable.
