# Hirafi Mobile App

This is the native app entry for the Hirafi marketplace.

## Run it

```bash
cd apps/mobile
npm install
npm start
```

## Notes

- Built as a real native Expo app, not a WebView wrapper.
- Uses mocked marketplace data to demonstrate the product flow while the backend auth layer remains cookie-based in the web project.
- The app is structured so the same screens can later call the existing Hono + tRPC backend once the app auth flow is extended.
