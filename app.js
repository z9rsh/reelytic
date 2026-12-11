const defaults = {
  total: 126,
  tiktok: 48,
  instagram: 43,
  youtube: 35,
  tracking: true
};

const saved = JSON.parse(localStorage.getItem("reelytics-state") || "null");
let state = saved ? { ...defaults, ...saved } : { ...defaults };

const $ = (selector) => document.querySelector(selector);

function save() {
  localStorage.setItem("reelytics-state", JSON.stringify(state));
}

function render() {
  $("#totalCount").textContent = state.total;
  $("#tiktokCount").textContent = state.tiktok;
  $("#instagramCount").textContent = state.instagram;
  $("#youtubeCount").textContent = state.youtube;

  const trackButton = $("#trackButton");
  trackButton.classList.toggle("paused", !state.tracking);
  trackButton.querySelector("span:last-child").textContent = state.tracking ? "Tracking active" : "Tracking paused";

  const bars = document.querySelectorAll(".platform-stat .bar span");
  if (bars.length) {
    bars[0].style.width = `${Math.round(state.tiktok / Math.max(state.total, 1) * 100)}%`;
    bars[1].style.width = `${Math.round(state.instagram / Math.max(state.total, 1) * 100)}%`;
    bars[2].style.width = `${Math.round(state.youtube / Math.max(state.total, 1) * 100)}%`;
  }
}

render();

$("#trackButton").addEventListener("click", () => {
  state.tracking = !state.tracking;
  save();
  render();
  showToast(state.tracking ? "Tracking enabled" : "Tracking paused");
});

$("#themeButton").addEventListener("click", () => {
  document.body.classList.toggle("dark");
});

document.querySelectorAll(".nav-item[data-view]").forEach((button) => {
  button.addEventListener("click", () => {
    document.querySelectorAll(".nav-item[data-view]").forEach((item) => item.classList.remove("active"));
    button.classList.add("active");
    const title = button.querySelector("span").textContent;
    $("#pageTitle").textContent = title === "Overview" ? "Good morning, Jamie" : title;
  });
});

$("#periodButton").addEventListener("click", (event) => {
  const options = ["Today", "This week", "This month"];
  const current = event.currentTarget.childNodes[0].textContent.trim();
  const next = options[(options.indexOf(current) + 1) % options.length];
  event.currentTarget.childNodes[0].textContent = next + " ";
});

function showToast(message) {
  const toast = $("#toast");
  toast.textContent = message;
  toast.classList.add("show");
  clearTimeout(showToast.timer);
  showToast.timer = setTimeout(() => toast.classList.remove("show"), 1800);
}

const now = new Date();
$("#dateLabel").textContent = now.toLocaleDateString("en-US", {
  weekday: "long", month: "long", day: "numeric"
}).toUpperCase();
