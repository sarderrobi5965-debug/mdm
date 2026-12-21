# EMI Device Manager

This repository now contains a small, native Android starter app. The original repository had no APK or application source.

## What is included

- A transparent, consent-gated local demo enrollment flow. The demo state is saved on-device so it survives app restarts.
- A starter dashboard describing device inventory, EMI-plan status, policy/compliance, notifications, and support.
- A disabled Google admin sign-in placeholder; it does not authenticate anyone until a Google OAuth client and backend are configured.
- A local admin/customer desk for creating demo accounts, assigning an enrollment code, verifying codes, recording recharge amounts, and changing account status.
- Separate customer details for name, phone, email, device serial/IMEI, monthly EMI, due amount, and recharge history.
- Manual QR/enrollment-code entry for testing; camera and real QR decoding are not enabled.
- No permissions, network requests, tracking, remote lock, or device-control behavior. Demo enrollment does not contact a server or send device data.

## Recommended direction

For Android devices financed through EMI, use Android Enterprise with an approved Enterprise Mobility Management (EMM) provider. For financing-related restrictions, confirm eligibility and requirements with Google and your legal/compliance team before implementation. Do not silently enroll or control a customer's personal device.

Suggested implementation phases:

1. Define customer consent, notice, grace-period, dispute, and unlock policies.
2. Select an Android Enterprise EMM/backend and configure organization enrollment.
3. Add authenticated admin roles, device inventory, EMI-plan status, policy assignment, and an audit log.
4. Add customer-visible notifications and a support/dispute flow.
5. Test enrollment, policy changes, unenrollment, and recovery on test devices before production. The in-app demo currently tests only the local consent/status flow.

Headwind MDM is an open-source Android MDM option to evaluate for general device management. It is not a drop-in EMI-financing lock solution; verify its current maintenance, Android Enterprise support, licensing, and legal suitability before adopting it. Avoid copying another project's full source into this repository without reviewing and preserving its license.

## Google admin sign-in

The Google sign-in button is intentionally disabled until the server and OAuth client are configured. When ready, the server must verify Google's ID token and decide admin roles from a server-side allowlist. Do not grant admin access just because an email address is typed into the app, and never collect a Google password in this app.

## Build

The Gradle wrapper is included, so a separate system Gradle installation is not needed. On first build it downloads the pinned Gradle 8.9 distribution.

1. Install Android Studio and, in **Tools > SDK Manager**, install Android SDK Platform 35 and Android SDK Build-Tools 35.0.0.
2. Set Android Studio's Gradle JDK to JDK 17 (required by Android Gradle Plugin 8.7.3). Android Studio can use its bundled JDK.
3. Open this project in Android Studio, or run `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`).
4. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

The Android SDK is machine-specific and should not be committed to this repository. Android Studio can create `local.properties` for the installed SDK path; that file is ignored by Git. The app uses the Android platform UI toolkit and does not request device permissions.
