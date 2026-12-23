# AstraPlugin

AstraPlugin is an Android 12+ starter project for an ARMv7 (32-bit) Minecraft Bedrock companion/launcher workflow.

## Current status
- Android app scaffold (Java)
- ARMv7-only native ABI configuration
- GitHub Actions APK build workflow
- ChatGPT integration is a placeholder until a secure backend/API endpoint is configured
- Native library inspection/patching is **not implemented yet**; no game library is modified by this starter

## Build
Open this repository in Android Studio, or run the GitHub Actions workflow **Build Android APK**. The workflow builds a debug APK and uploads it as an artifact.

## Device target
- Android 12+
- armeabi-v7a (32-bit ARM)

## Security
Do not put OpenAI API keys in the Android app or commit them to this repository. Use a backend service to hold secrets. Only modify game files you own or are authorized to modify, and keep backups before any future patching work.

## GitHub write-access test
- Successful test commit made through the connected GitHub integration.
