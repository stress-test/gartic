# AI Gartic Painter V2
Android prototype: image-to-sketch stroke generation and screen drawing through AccessibilityService.

## Build APK on GitHub
1. Create a new empty repository and upload the ZIP contents (including hidden `.github` folder).
2. Open Actions → Build AI Gartic Painter V2 → Run workflow.
3. Download artifact `AI-Gartic-Painter-V2-APK`, then extract `app-debug.apk`.

## Use
1. Install and open the app; choose an image.
2. Open Android Settings → Accessibility → Installed/Downloaded apps → AI Gartic Painter → enable.
3. Return to app. Set canvas bounds as percentages of full screen (defaults: 5,18,95,78) and tap TẠO NÉT VẼ.
4. Open Gartic Phone in Chrome and enter a drawing round with the blank canvas visible.
5. Pull down notifications and tap BẮT ĐẦU. Tap DỪNG to stop.

## Notes
This is a local edge-to-stroke prototype, not a semantic/cloud AI vision model. It smooths and orders detected edges into pen paths but cannot understand objects or guarantee human-like composition. You must calibrate canvas bounds; browser bars, zoom, orientation, and game layout affect alignment. Accessibility permission allows the app to send touch gestures. Test on a blank canvas first.
