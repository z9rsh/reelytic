(() => {
  "use strict";
  const KEY = "reelytics-state";
  const THEME_KEY = "reelytics-theme";
  const $ = (s) => document.querySelector(s);
  const empty = () => ({ total: 0, instagram: 0, youtube: 0, seconds: 0, tracking: false, days: [0,0,0,0,0,0,0] });
  let state;
  try {
    const old = JSON.parse(localStorage.getItem(KEY) || "null");
    state = { ...empty(), ...(old || {}) };
  } catch (_) { state = empty(); }
  // Clear legacy simulated counters once; never present demo values as real history.
  try {
    if (localStorage.getItem("reelytics-clean-v2") !== "1") {
      state = empty();
      localStorage.setItem("reelytics-clean-v2", "1");
    }
  } catch (_) { state = empty(); }
  state.total = (Number(state.instagram) || 0) + (Number(state.youtube) || 0);
  state.instagram = Number(state.instagram) || 0;
  state.youtube = Number(state.youtube) || 0;
  state.seconds = Number(state.seconds) || 0;
  state.days = Array.isArray(state.days) && state.days.length === 7 ? state.days : empty().days;
  state.tracking = false;

  function save() {
    try { localStorage.setItem(KEY, JSON.stringify(state)); } catch (_) {}
  }
  function theme(mode) {
    const dark = mode === "dark";
    document.documentElement.dataset.theme = dark ? "dark" : "light";
    const b = $("#themeBtn");
    b.textContent = dark ? "Light mode" : "Dark mode";
    b.setAttribute("aria-pressed", String(dark));
    try { localStorage.setItem(THEME_KEY, mode); } catch (_) {}
  }
  function render() {
    $("#total").textContent = state.total;
    $("#time").textContent = "About " + Math.floor(state.seconds / 60) + " min of recorded scrolling";
    $("#c-insta").textContent = state.instagram;
    $("#c-shorts").textContent = state.youtube;
    const max = Math.max(1, state.total);
    $("#b-insta").style.width = (state.instagram / max * 100) + "%";
    $("#b-shorts").style.width = (state.youtube / max * 100) + "%";
    $("#trackBtn").textContent = "Tracking setup required";
    $("#trackBtn").setAttribute("aria-pressed", "false");
    $("#trackBtn").disabled = true;
    $("#status").textContent = "Waiting for real Android tracking data";
    $("#status").classList.remove("on");
    const strip = $("#strip");
    strip.replaceChildren();
    const labels = ["M","T","W","T","F","S","S"];
    const maxDay = Math.max(1, ...state.days);
    state.days.forEach((n, i) => {
      const d = document.createElement("div"); d.className = "day" + (i === 6 ? " today" : ""); d.setAttribute("role","listitem");
      const count = document.createElement("b"); count.textContent = n;
      const bar = document.createElement("div"); bar.className = "col"; bar.style.height = Math.max(3, n / maxDay * 105) + "px";
      const label = document.createElement("span"); label.textContent = labels[i];
      d.append(count, bar, label); strip.append(d);
    });
  }
  $("#themeBtn").addEventListener("click", () => theme(document.documentElement.dataset.theme === "dark" ? "light" : "dark"));
  $("#resetBtn").addEventListener("click", () => {
    state = empty(); save(); render();
  });
  let mode = "light";
  try { mode = localStorage.getItem(THEME_KEY) || "light"; } catch (_) {}
  theme(mode); save(); render();
})();