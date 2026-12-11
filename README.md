# Reelytics web demo

A browser-based dashboard mockup for short-video usage analytics.

## View locally

Open `index.html` in a browser, or serve this folder with:

```sh
python3 -m http.server 8000
```

The tracking button toggles the demo's tracking status. Counts and status are
stored in this browser's local storage. The appearance button toggles dark mode.

This is a visual web demo; unlike the Android accessibility service, a regular
web page cannot monitor scrolling in other apps.
