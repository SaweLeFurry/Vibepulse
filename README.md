# VibePulse

A small native Android vibration controller.

## Features
- 20%, 40%, 60%, 80%, and 100% duty-cycle presets
- Custom ON and OFF durations in milliseconds
- Amplitude slider (only enabled when Android reports amplitude-control support)
- Hold-to-vibrate; release or leave the app to stop
- Emergency STOP button
- Uses Android's native repeating `VibrationEffect` waveform

## Build
Push this repository to GitHub. The included GitHub Actions workflow builds a debug APK on every push to `main`, and also supports manual runs from the Actions tab.

The APK is published as the workflow artifact named `VibePulse-debug-apk`.

## Notes
Amplitude control depends on the phone's vibration hardware. If the device does not report support, Android uses its default vibration amplitude and the slider is disabled. Duty-cycle presets work by changing the ON/OFF timing, not by changing motor strength.
