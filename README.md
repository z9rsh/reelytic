# Reelytics web demo

A browser-based dashboard mockup for short-video usage analytics (Instagram Reels, TikTok, YouTube Shorts).

## View locally

Open `index.html` in a browser, or serve this folder:

```
python3 -m http.server 8000
```

- **Start tracking** simulates reels being counted. Counts, tracking state and theme are saved in this browser's local storage.
- **Reset today** clears today's counts after a confirmation.
- **Dark mode** follows your system setting until you toggle it.

This is a visual demo. Unlike the Android accessibility service, a regular web page cannot monitor scrolling in other apps.
