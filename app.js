(() => {
  "use strict";

  const STORAGE_KEY = "reelytics-state";
  const THEME_KEY = "reelytics-theme";
  const $ = (selector) => document.querySelector(selector);

  const freshState = () => ({
    total: 0,
    instagram: 0,
    tiktok: 0,
    youtube: 0,
    seconds: 0,
    tracking: false,
    days: [0, 0, 0, 0, 0, 0, 0]
  });

  let state;
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || "null");
    state = { ...freshState(), ...(saved || {}) };
    if (!Array.isArray(state.days) || state.days.length !== 7) state.days = freshState().days;
  } catch (_) {
    state = freshState();
  }

  let trackingTimer = null;
  let demoPlatform = 0;

  function save() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch (_) {}
  }

  function applyTheme(theme) {
    const dark = theme === "dark";
    document.documentElement.dataset.theme = dark ? "dark" : "light";
    const button = $("#themeBtn");
    if (button) {
      button.textContent = dark ? "Light mode" : "Dark mode";
      button.setAttribute("aria-label", dark ? "Switch to light mode" : "Switch to dark mode");
      button.setAttribute("aria-pressed", String(dark));
    }
    try { localStorage.setItem(THEME_KEY, dark ? "dark" : "light"); } catch (_) {}
  }

  function render() {
    const total = Number(state.total) || 0;
    $("#total").textContent = total;
    $("#time").textContent = "About " + Math.floor((Number(state.seconds) || 0) / 60) + " min of scrolling";
    $("#c-insta").textContent = state.instagram || 0;
    $("#c-tiktok").textContent = state.tiktok || 0;
    $("#c-shorts").textContent = state.youtube || 0;

    const max = Math.max(total, 1);
    $("#b-insta").style.width = Math.min(100, (state.instagram / max) * 100) + "%";
    $("#b-tiktok").style.width = Math.min(100, (state.tiktok / max) * 100) + "%";
    $("#b-shorts").style.width = Math.min(100, (state.youtube / max) * 100) + "%";

    const trackButton = $("#trackBtn");
    trackButton.textContent = state.tracking ? "Pause tracking" : "Start tracking";
    trackButton.setAttribute("aria-pressed", String(state.tracking));
    $("#status").textContent = state.tracking
      ? "Demo tracking is running"
      : "Tracking is off";
    $("#status").classList.toggle("on", !!state.tracking);

    renderWeek();
  }

  function renderWeek() {
    const strip = $("#strip");
    strip.innerHTML = "";
    const labels = ["M", "T", "W", "T", "F", "S", "S"];
    const max = Math.max(1, ...state.days);
    state.days.forEach((count, index) => {
      const day = document.createElement("div");
      day.className = "day" + (index === 6 ? " today" : "");
      day.setAttribute("role", "listitem");
      const number = document.createElement("b");
      number.textContent = count;
      const bar = document.createElement("div");
      bar.className = "col";
      bar.style.height = Math.max(3, (count / max) * 105) + "px";
      const label = document.createElement("span");
      label.textContent = labels[index];
      day.append(number, bar, label);
      strip.appendChild(day);
    });
  }

  function simulateOneReel() {
    if (!state.tracking) return;
    const platform = demoPlatform++ % 3;
    if (platform === 0) state.instagram++;
    else if (platform === 1) state.tiktok++;
    else state.youtube++;
    state.total++;
    state.seconds += 8;
    state.days[6] = (state.days[6] || 0) + 1;
    save();
    render();
  }

  function setTracking(enabled) {
    state.tracking = enabled;
    if (trackingTimer) {
      clearInterval(trackingTimer);
      trackingTimer = null;
    }
    if (enabled) trackingTimer = setInterval(simulateOneReel, 8000);
    save();
    render();
  }

  $("#themeBtn").addEventListener("click", () => {
    const current = document.documentElement.dataset.theme;
    applyTheme(current === "dark" ? "light" : "dark");
  });

  $("#trackBtn").addEventListener("click", () => setTracking(!state.tracking));

  $("#resetBtn").addEventListener("click", () => {
    setTracking(false);
    state = freshState();
    save();
    render();
  });

  let savedTheme = "light";
  try { savedTheme = localStorage.getItem(THEME_KEY) || "light"; } catch (_) {}
  applyTheme(savedTheme);
  render();
  if (state.tracking) setTracking(true);
})();