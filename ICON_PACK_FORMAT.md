# Icon Pack Format Documentation

## Overview
ThemeForge icon packs are ZIP files containing custom app icons, metadata, and optional wallpapers. This format allows for easy sharing and distribution of icon themes.

## File Structure
```
icon_pack.zip
├── theme.json              # Metadata and configuration
├── icons/                  # App icon directory
│   ├── default.png         # Default fallback icon (recommended)
│   ├── com_android_chrome.png
│   ├── com_google_android_apps_maps.png
│   ├── com_spotify_music.png
│   └── ...
└── wallpapers/             # Optional wallpapers directory
    ├── wallpaper1.png
    ├── wallpaper2.jpg
    └── ...
```

## theme.json Format
```json
{
  "metadata": {
    "name": "My Awesome Icon Pack",
    "version": "1.0",
    "author": "Your Name",
    "description": "A beautiful icon pack for Android",
    "packageName": "com.example.myiconpack",
    "iconCount": 50,
    "hasWallpapers": true,
    "createdAt": 1640995200000,
    "minSdkVersion": 21,
    "targetSdkVersion": 34
  },
  "icons": {
    "com.android.chrome": "com_android_chrome.png",
    "com.google.android.apps.maps": "com_google_android_apps_maps.png",
    "com.spotify.music": "com_spotify_music.png",
    "default": "default.png"
  },
  "wallpapers": [
    "wallpaper1.png",
    "wallpaper2.jpg"
  ]
}
```

## Icon Naming Convention
- Package names are normalized by replacing dots (.) with underscores (_)
- Example: `com.android.chrome` → `com_android_chrome.png`
- Special characters are replaced with underscores
- Always include a `default.png` for apps without specific icons

## Icon Requirements
- Format: PNG (recommended), JPG, JPEG, WEBP
- Recommended size: 192x192 pixels (will be scaled as needed)
- Square aspect ratio preferred
- Transparent background for PNG files

## Wallpaper Requirements
- Format: PNG, JPG, JPEG, WEBP
- Recommended minimum resolution: 1080x1920 pixels
- Any aspect ratio supported

## Creating Icon Packs

### Using ThemeForge App
1. Open ThemeForge app
2. Navigate to Settings → Icon Pack Manager
3. Tap "Import Icon Pack"
4. Select your ZIP file using the file picker
5. The app will validate and import the icon pack

### Manual Creation
1. Create the directory structure as shown above
2. Add your icons to the `icons/` directory with proper naming
3. Create the `theme.json` file with correct metadata
4. Optionally add wallpapers to the `wallpapers/` directory
5. ZIP all files and directories

## Exporting Icon Packs
1. Open ThemeForge app
2. Navigate to Settings → Icon Pack Manager
3. Find your icon pack in the list
4. Tap the menu (⋮) button
5. Select "Export"
6. Choose where to save the ZIP file

## Best Practices
- Always include a `default.png` icon
- Use consistent icon style and design
- Optimize file sizes for faster import/export
- Test your icon pack on different devices
- Include popular apps in your icon pack
- Use descriptive names and versions
- Add meaningful descriptions to help users

## Validation
The app validates icon packs during import:
- Checks for required `theme.json` file
- Validates JSON format and required fields
- Ensures at least one icon exists
- Verifies file formats are supported
- Checks for consistent naming

## Example Apps Mapping
Common Android apps and their package names:
```
Chrome: com.android.chrome
Gmail: com.google.android.gm
Google Maps: com.google.android.apps.maps
YouTube: com.google.android.youtube
WhatsApp: com.whatsapp
Instagram: com.instagram.android
Facebook: com.facebook.katana
Spotify: com.spotify.music
Netflix: com.netflix.mediaclient
Amazon: com.amazon.mShop.android.shopping
```

## Troubleshooting
- **Import fails**: Check that theme.json exists and is valid JSON
- **Icons not appearing**: Verify package names match exactly
- **Large file size**: Optimize images and remove unnecessary files
- **App crashes**: Ensure all required metadata fields are present