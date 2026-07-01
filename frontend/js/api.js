/* api.js — fetch helpers for all backend endpoints */

const BASE = "";   // same origin

async function apiGet(path) {
  const r = await fetch(BASE + path);
  return r.json();
}

async function apiPost(path, body) {
  const r = await fetch(BASE + path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });
  return r.json();
}

/* Load full application state */
async function getState() { return apiGet("/api/state"); }

/* Save student */
async function saveStudent(name, semester) {
  return apiPost("/api/student", { name, semester });
}

/* Add a subject */
async function addSubject(name, totalChapters) {
  return apiPost("/api/subjects/add", { name, totalChapters });
}

/* Remove a subject */
async function removeSubject(id) {
  return apiPost("/api/subjects/remove", { id });
}

/* Generate roadmap */
async function generateRoadmap(examDate, dailyStudyHours, prepLevel) {
  return apiPost("/api/generate", { examDate, dailyStudyHours, prepLevel });
}

/* Update chapter status */
async function updateProgress(week, dayOfWeek, subjectId, chapterNumber, status) {
  return apiPost("/api/progress/update", { week, dayOfWeek, subjectId, chapterNumber, status });
}

/* Reset all data */
async function resetAll() { return apiPost("/api/reset", {}); }

/* ── Shared nav helper: mark active link ─────────────────────────────────── */
function markActiveNav() {
  const page = location.pathname.replace(/^\//, "") || "index.html";
  document.querySelectorAll("nav a").forEach(a => {
    const href = a.getAttribute("href").replace(/^\//, "");
    if (href === page) a.classList.add("active");
  });
}

/* ── Day helpers ─────────────────────────────────────────────────────────── */
const DAY_SHORT = ["","Mon","Tue","Wed","Thu","Fri","Sat","Sun"];
const DAY_FULL  = ["","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"];

function getDateLabel(startDate, week, dayOfWeek) {
  const d = new Date(startDate);
  d.setDate(d.getDate() + (week - 1) * 7 + (dayOfWeek - 1));
  return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short" });
}
