# iOS app

The iOS target runs the shared Rust/egui player in a UIKit window. Google and Spotify
account sign-in is hidden in this build until an iOS-compatible authentication flow is
available. Local file pickers, opening downloaded files in a file manager, and system-tray
controls are also unavailable.

## Build and run

On a Mac with Xcode installed:

1. Install Rust and the device/simulator targets:

   ```sh
   rustup target add aarch64-apple-ios aarch64-apple-ios-sim x86_64-apple-ios
   ```

2. Open `Musicat.xcodeproj`, choose the Musicat scheme and an iPhone or iPad simulator,
   then build and run. The Xcode build phase builds the Rust static library for the
   selected Apple target.

For a physical device, select a development team in Xcode's Signing & Capabilities.
The current host project is for local Xcode testing; it is not configured for App Store
distribution.
