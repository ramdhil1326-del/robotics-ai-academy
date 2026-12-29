/* RoboTech Academy – front-end. All state lives on the server (Spring Boot API);
   the browser keeps no credentials. Auth is session/cookie based; CSRF is the
   XSRF-TOKEN cookie set by Spring Security, sent back as the X-XSRF-TOKEN header. */

const $ = (id) => document.getElementById(id);

let CONTENT = null; // GET /api/content
let ME = null;      // GET /api/me (null when logged out)

/* ---------- API helpers ---------- */
function csrfToken() {
  const m = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
  return m ? decodeURIComponent(m[1]) : null;
}

class ApiError extends Error {
  constructor(status, message, data) { super(message); this.status = status; this.data = data; }
}

async function api(method, path, body) {
  return apiAttempt(method, path, body, true);
}

/* Stale-cookie self-heal: after a server restart (or session loss) the browser
   still holds an XSRF-TOKEN that belongs to the old session. The filter now
   re-issues the cookie on every API response, so one public GET refreshes it
   and the mutating call can be retried exactly once. */
async function apiAttempt(method, path, body, allowRetry) {
  const opts = { method, credentials: "same-origin", headers: {} };
  if (body !== undefined) opts.headers["Content-Type"] = "application/json";
  if (method !== "GET") {
    const token = csrfToken();
    if (token) opts.headers["X-XSRF-TOKEN"] = token;
  }
  if (body !== undefined) opts.body = JSON.stringify(body);
  const res = await fetch(path, opts);
  if (res.status === 204) return null;
  const text = await res.text();
  let data = null;
  if (text) { try { data = JSON.parse(text); } catch (_) { data = null; } }
  if (!res.ok) {
    if (allowRetry && res.status === 403 &&
        data && /csrf token/i.test(String(data.message))) {
      const primed = await fetch("/api/health", { credentials: "same-origin" });
      if (primed.ok) {
        await new Promise((r) => setTimeout(r, 150)); // let the cookie settle
        return apiAttempt(method, path, body, false);
      }
    }
    const message = (data && data.message) ? data.message : ("Request failed (HTTP " + res.status + ")");
    throw new ApiError(res.status, message, data);
  }
  return data;
}

function msg(el, text, ok) {
  if (!text) { el.className = "msg"; el.textContent = ""; return; }
  el.className = "msg " + (ok ? "ok" : "err");
  el.textContent = text;
}

/* ---------- navigation ---------- */
function show(page) {
  document.querySelectorAll(".page").forEach((s) => s.classList.remove("show"));
  const target = $(page);
  if (target) target.classList.add("show");
  document.querySelectorAll("nav a").forEach((a) =>
    a.classList.toggle("active", a.dataset.page === page));
  if (page === "dashboard") renderDashboard();
  if (page === "exam") renderExamPage();
  if (page === "internship") renderInternship();
  window.scrollTo(0, 0);
}

document.querySelectorAll("[data-page]").forEach((el) =>
  el.addEventListener("click", (e) => { e.preventDefault(); show(el.dataset.page); }));

const mobileToggle = $("mobileToggle");
if (mobileToggle) mobileToggle.addEventListener("click", () =>
  document.querySelector("nav").classList.toggle("show"));

// Video playback: swap the play button for a YouTube iframe (delegated,
// bound once; videoGrid's contents are re-rendered, so delegation is required).
$("videoGrid").addEventListener("click", (e) => {
  const play = e.target.closest(".play");
  if (!play) return;
  const holder = play.closest(".video");
  const id = holder.dataset.id;
  if (!id) {
    // No YouTube ID configured for this demo yet: show a notice instead
    // of embedding a broken video.
    holder.innerHTML = `<div class="video-empty">No video available yet — the
      YouTube ID for this demo has not been set.</div>`;
    return;
  }
  holder.innerHTML = `<iframe src="https://www.youtube.com/embed/${id}"
    title="${holder.dataset.title}" allow="accelerometer; autoplay; clipboard-write;
    encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>`;
});

/* ---------- catalog rendering ---------- */
function courseCard(c) {
  const tagClass = c.level.startsWith("Advanced") ? "tag l3"
    : c.level.startsWith("Intermediate") ? "tag l2" : "tag";
  const cur = CONTENT.currency;
  const hasSustainability = c.modules && c.modules.some(m => m.toLowerCase().includes("sdg") || m.toLowerCase().includes("sustainable"));
  const sustainabilityBadge = hasSustainability ? `<span class="tag" style="background:#e8f5e9;color:#2e7d32;font-size:0.7rem;padding:2px 6px;margin-bottom:8px">SDG-12</span>` : "";
  return `<div class="card">
      <span class="${tagClass}">${c.level}</span>
      ${sustainabilityBadge}
      <h3>${c.title}</h3>
      <div class="price">${cur} ${c.fee} <small>one-time</small></div>
      <p style="color:var(--muted);font-size:.92rem">${c.description}</p>
      <ol class="modules">${c.modules.map((m) => `<li>${m}</li>`).join("")}</ol>
    </div>`;
}

function videoCard(v) {
  const safe = (s) => String(s).replace(/&/g, "&amp;").replace(/"/g, "&quot;");
  return `<div class="card">
      <div class="video" data-id="${safe(v.youtubeId)}" data-title="${safe(v.title)}">
        <button class="play" type="button" title="Play ${safe(v.title)}">▶</button>
      </div>
      <h3>${v.title}</h3>
      <p style="color:var(--muted);font-size:.9rem">${v.description}</p>
    </div>`;
}

function renderCatalog() {
  $("courseGrid").innerHTML = CONTENT.courses.map(courseCard).join("");
  $("homeCourseGrid").innerHTML = CONTENT.courses.map(courseCard).join("");
  $("videoGrid").innerHTML = CONTENT.videos.map(videoCard).join("");
  $("rndGrid").innerHTML = CONTENT.rndProjects.map((p) => {
    const ecoBadge = p.title.toLowerCase().includes("eco") || p.description.toLowerCase().includes("eco") || p.title.toLowerCase().includes("solar") || p.description.toLowerCase().includes("solar") ? `<span class="tag" style="background:#e8f5e9;color:#2e7d32;font-size:0.7rem;padding:2px 6px;margin-bottom:8px">Eco</span>` : "";
    return `<div class="card"><span class="tag">R&D Project</span>${ecoBadge}<h3>${p.title}</h3><p>${p.description}</p><p style="color:var(--muted);font-size:.9rem">Lead: ${p.lead}</p></div>`;
  }).join("");
  $("rCourse").innerHTML = CONTENT.courses.map((c) =>
    `<option value="${c.id}">${c.title} – ${CONTENT.currency} ${c.fee}</option>`).join("");
  $("intMinScore").textContent = CONTENT.internship.minScore + "%";
  $("footName").textContent = CONTENT.academyName;
  $("contact").textContent = CONTENT.contact;
  $("examIntro").textContent =
    "Log in first. You need " + CONTENT.passMark + "% or higher to pass. " +
    "Your certificate is issued immediately after a pass.";
}

/* ---------- auth ---------- */
$("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const me = await api("POST", "/api/auth/login",
      { email: $("lEmail").value.trim(), password: $("lPass").value });
    ME = me;
    msg($("loginMsg"), "Welcome back, " + me.name + "!", true);
    renderDashboard();
    e.target.reset();
  } catch (err) {
    msg($("loginMsg"), err.status === 401 ? "Invalid email or password." : err.message, false);
  }
});

$("logoutBtn").addEventListener("click", async () => {
  try { await api("POST", "/api/auth/logout"); } catch (_) { /* session already gone */ }
  ME = null;
  renderDashboard();
  msg($("loginMsg"), "Logged out.", true);
});

/* ---------- registration + enrollment ---------- */
$("regForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const email = $("rEmail").value.trim();
  const password = $("rPass").value;
  try {
    await api("POST", "/api/auth/register", {
      name: $("rName").value.trim(),
      email,
      phone: $("rPhone").value.trim(),
      password,
    });
    const me = await api("POST", "/api/auth/login", { email, password });
    ME = me;
    const enrollment = await api("POST", "/api/me/enrollments",
      { courseId: $("rCourse").value, payment: $("rPay").value });
    msg($("regMsg"),
      "Account created and enrollment recorded (" + enrollment.status +
      "). You are logged in — take the final exam on the Exam & Certificate page when you are ready.", true);
    e.target.reset();
    renderDashboard();
  } catch (err) {
    const detail = err.status === 409
      ? "That email is already registered — use My Account to log in instead."
      : err.message;
    msg($("regMsg"), detail, false);
  }
});

/* ---------- dashboard ---------- */
async function renderDashboard() {
  let me = null;
  try { me = await api("GET", "/api/me"); } catch (_) { me = null; }

  const loggedIn = !!me;
  $("loginBox").style.display = loggedIn ? "none" : "block";
  $("studentBox").style.display = loggedIn ? "block" : "none";
  if (!loggedIn) { ME = null; return; }
  ME = me;
  $("welcome").textContent = me.name + " (" + me.email + ")";
  const rows = await api("GET", "/api/me/enrollments");
  $("enrollRows").innerHTML = rows.length === 0
    ? `<tr><td colspan="4">No enrollments yet — enroll from the Register page.</td></tr>`
    : rows.map((en) => `
      <tr>
        <td>${en.courseTitle}${en.passed ? " ✓" : ""}</td>
        <td>${CONTENT.currency} ${en.fee}</td>
        <td>${en.status === "PENDING_PAYMENT" ? "Pending payment" : "Active"}</td>
        <td>${en.status === "PENDING_PAYMENT"
          ? `<button class="btn small blue" data-paid="${en.courseId}">Mark as paid</button>`
          : (en.passed ? "Passed" : "Enrolled")}</td>
      </tr>`).join("");
  $("enrollRows").querySelectorAll("[data-paid]").forEach((b) =>
    b.addEventListener("click", async () => {
      try {
        const updated = await api("POST", "/api/me/enrollments/" + b.dataset.paid + "/mark-paid");
        msg($("dashMsg"), "Payment confirmed for " + updated.courseTitle + ".", true);
        renderDashboard();
      } catch (err) {
        msg($("dashMsg"), err.message, false);
      }
    }));
}

/* ---------- exam ---------- */
let examCourseId = null;
let examPassed = false;

async function renderExamPage() {
  const area = $("examArea");
  const cert = $("certArea");
  area.innerHTML = "";
  cert.innerHTML = "";
  examPassed = false;
  if (!ME) {
    msg($("examMsg"), "Please log in from My Account first.", false);
    return;
  }
  try {
    const papers = await api("GET", "/api/me/exam/papers");
    if (papers.length === 0) {
      msg($("examMsg"), "", true);
      area.innerHTML = `<div class="notice">You have no eligible exam yet. Enroll in a course on the
        Register page (or check My Account) and mark the payment as confirmed, then return here
        to take the final exam.</div>`;
      return;
    }
    if (papers.length > 1) {
      // One exam at a time; let the student pick which. The picker lives in
      // examArea but outside the paper box, so openExam() won't wipe it.
      const select = document.createElement("select");
      select.className = "exam-picker";
      select.innerHTML = papers.map((p) =>
        `<option value="${p.courseId}">${p.courseTitle}</option>`).join("");
      select.addEventListener("change", () => openExam(select.value, papers));
      area.appendChild(select);
    }
    await openExam(papers[0].courseId, papers);
  } catch (err) {
    msg($("examMsg"),
      err.status === 401 ? "Session expired — please log in again from My Account." : err.message, false);
  }
}

async function openExam(courseId, papers) {
  examCourseId = courseId;
  examPassed = false;
  let paper = papers ? papers.find((p) => p.courseId === courseId) : null;
  if (!paper) paper = await api("GET", "/api/me/exam/" + courseId);
  const area = $("examArea");
  // The paper box is re-rendered in place so the course picker (if any)
  // stays mounted above it.
  let box = area.querySelector(".exam-paper");
  if (!box) {
    box = document.createElement("div");
    box.className = "exam-paper";
    area.appendChild(box);
  }
  box.innerHTML = `
    <h2>${paper.courseTitle} — Final Exam (${paper.questions.length} questions, ${CONTENT.passMark}% to pass)</h2>
    ${paper.questions.map((q, i) => `
      <div class="q"><p>${i + 1}. ${q.question}</p>
      ${q.options.map((o, j) => `
        <label><input type="radio" name="q${i}" value="${j}"> ${o}</label>`).join("")}
      </div>`).join("")}
    <button class="btn" id="submitExamBtn" type="button">Submit Answers</button>`;
  $("submitExamBtn").addEventListener("click", submitExam);
  msg($("examMsg"), "", true);
  $("certArea").innerHTML = "";
}

async function submitExam() {
  const questions = document.querySelectorAll("div.q");
  const selected = [];
  for (let i = 0; i < questions.length; i++) {
    const checked = document.querySelector(`input[name="q${i}"]:checked`);
    if (!checked) {
      msg($("examMsg"), "Please answer every question before submitting.", false);
      return;
    }
    selected.push(Number(checked.value));
  }
  if (examPassed) return; // guard: a passed exam cannot be resubmitted
  const btn = $("submitExamBtn");
  btn.disabled = true;
  try {
    const result = await api("POST", "/api/me/exam/" + examCourseId, { answers: selected });
    renderExamResult(result);
  } catch (err) {
    msg($("examMsg"), err.message, false);
  } finally {
    if (!examPassed) btn.disabled = false;
  }
}

function renderExamResult(result) {
  const cert = $("certArea");
  if (result.passed) {
    examPassed = true;
    $("submitExamBtn").disabled = true;
    msg($("examMsg"),
      `Passed ${result.courseTitle} with ${result.score}%. ` +
      `Certificate ${result.certId} issued on ${result.certDate}.`, true);
    cert.innerHTML = certificateHtml({
      type: "Course Completion", studentName: ME.name, courseTitle: result.courseTitle,
      score: result.score, certId: result.certId, certDate: result.certDate,
    });
  } else {
    msg($("examMsg"),
      `Score: ${result.score}% (pass mark ${result.passMark}%). ${result.message} You may retake the exam.`,
      false);
  }
}

function certificateHtml(c) {
  const isInt = c.type === "Internship";
  return `<div class="certificate">
      <p style="margin:0;font-size:.8rem;letter-spacing:3px">CERTIFICATE OF ${isInt ? "INTERNSHIP" : "COMPLETION"}</p>
      <h2>${isInt ? "R&D Internship" : c.type}</h2>
      <p>${CONTENT.academyName} certifies that</p>
      <div class="name">${c.studentName}</div>
      <p>${isInt
        ? "has successfully completed the R&D internship at " + c.courseTitle
        : "has successfully completed " + c.courseTitle +
          (c.score != null ? ` with a score of ${c.score}%` : "")}</p>
      <p>certificate ID: ${c.certId} · issued ${c.certDate}</p>
      <p style="margin-top:30px">— ${CONTENT.academyName} —</p>
      <p class="no-print"><button class="btn small blue" type="button"
        onclick="window.print()">Print</button></p>
    </div>`;
}

/* ---------- internship ---------- */
async function renderInternship() {
  const area = $("intArea");
  const cert = $("intCert");
  area.innerHTML = "";
  cert.innerHTML = "";
  if (!ME) {
    msg($("intMsg"), "Please log in from My Account first.", false);
    return;
  }
  try {
    const elig = await api("GET", "/api/me/internship/eligibility");
    if (!elig.eligible) {
      msg($("intMsg"), "Not eligible yet: " + elig.message, false);
      return;
    }
    msg($("intMsg"), "Eligible: " + elig.message + " Accept the internship below.", true);
    area.innerHTML = `
      <div class="card">
        <h3>R&D Internship — ${CONTENT.internship.durationWeeks} weeks</h3>
        <p>${CONTENT.internship.stipendNote}</p>
        <button class="btn" id="claimIntBtn" type="button">Accept Internship &amp; Issue Certificate</button>
      </div>`;
    $("claimIntBtn").addEventListener("click", claimInternship);
  } catch (err) {
    msg($("intMsg"), err.status === 401 ? "Session expired — please log in again." : err.message, false);
  }
}

async function claimInternship() {
  try {
    const certDto = await api("POST", "/api/me/internship");
    msg($("intMsg"), "Internship accepted. Certificate issued — print it below.", true);
    $("intArea").innerHTML = "";
    $("intCert").innerHTML = certificateHtml({
      type: "Internship", studentName: certDto.studentName, courseTitle: certDto.courseTitle,
      certId: certDto.certId, certDate: certDto.certDate,
    });
  } catch (err) {
    if (err.status === 409) {
      // Already claimed: fetch the existing certificate.
      try {
        const existing = await api("GET", "/api/me/internship");
        msg($("intMsg"), "You already accepted this internship. Your certificate is shown below.", true);
        $("intCert").innerHTML = certificateHtml({
          type: "Internship", studentName: existing.studentName, courseTitle: existing.courseTitle,
          certId: existing.certId, certDate: existing.certDate,
        });
      } catch (e2) {
        msg($("intMsg"), e2.message, false);
      }
    } else {
      msg($("intMsg"), err.status === 401 ? "Session expired — please log in again." : err.message, false);
    }
  }
}

/* ---------- live AI assistant ---------- */
const chat = { open: false, busy: false };

function chatBubble(role, text) {
  const safe = (s) => String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  return `<div class="chat-msg ${role}"><span>${safe(text)}</span></div>`;
}

function renderChips(items) {
  const box = $("chatChips");
  if (!box || !items || items.length === 0) { box.style.display = "none"; return; }
  box.style.display = "flex";
  box.innerHTML = items.map((t) => `<button type="button" data-q="${String(t).replace(/"/g, "&quot;")}">${t}</button>`).join("");
  box.querySelectorAll("button").forEach((b) => b.addEventListener("click", () =>
    askAssistant(b.dataset.q)));
}

async function askAssistant(text) {
  text = (text || "").trim();
  if (!text || chat.busy) return;
  chat.busy = true;
  $("chatMsgs").insertAdjacentHTML("beforeend", chatBubble("user", text));
  $("chatMsgs").insertAdjacentHTML("beforeend",
    `<div class="chat-msg bot typing" id="chatTyping"><span>…</span></div>`);
  scrollChat();
  let data = null;
  try {
    data = await api("POST", "/api/assistant", { message: text });
  } catch (err) {
    data = { answer: "Sorry, I could not reach the assistant. Please try again, or email us instead.", followUps: [] };
  }
  const typing = $("chatTyping");
  if (typing) typing.remove();
  $("chatMsgs").insertAdjacentHTML("beforeend", chatBubble("bot", data.answer));
  renderChips(data.followUps);
  scrollChat();
  chat.busy = false;
}

function scrollChat() {
  const el = $("chatMsgs");
  el.scrollTop = el.scrollHeight;
}

function openChat() {
  chat.open = true;
  $("chatPanel").classList.add("open");
  if ($("chatMsgs").children.length === 0) {
    const starter = CONTENT
      ? "Hi! I'm the " + CONTENT.academyName + " assistant. Ask me about courses, fees, exams, the R&D lab, or the internship."
      : "Hi! I'm the RoboTech Academy assistant. Ask me about courses, fees, exams, or the internship.";
    $("chatMsgs").innerHTML = chatBubble("bot", starter);
    renderChips(["What are the course fees?", "How do I pass the exam?", "Tell me about the internship"]);
  }
}

function closeChat() {
  chat.open = false;
  $("chatPanel").classList.remove("open");
}

function initChatWidget() {
  $("chatBtn").addEventListener("click", () => (chat.open ? closeChat() : openChat()));
  $("chatClose").addEventListener("click", closeChat);
  $("chatForm").addEventListener("submit", (e) => {
    e.preventDefault();
    askAssistant($("chatInput").value);
    $("chatInput").value = "";
  });
  if (CONTENT) $("chatName").textContent = CONTENT.academyName + " Assistant";
}

/* ---------- boot ---------- */
window.addEventListener("DOMContentLoaded", async () => {
  // Printing: the stylesheet only paints section.page.print, so scope the
  // print to the section that is currently shown and holds a certificate.
  window.addEventListener("beforeprint", () => {
    document.querySelectorAll("section.page.show .certificate")
      .forEach((c) => c.closest("section.page").classList.add("print"));
  });
  window.addEventListener("afterprint", () => {
    document.querySelectorAll("section.page.print")
      .forEach((s) => s.classList.remove("print"));
  });

  $("yr").textContent = new Date().getFullYear();
  try {
    CONTENT = await api("GET", "/api/content");
    renderCatalog();
  } catch (err) {
    document.body.insertAdjacentHTML("afterbegin",
      `<div style="background:#ffebee;color:#c62828;padding:14px;text-align:center">
        Could not load the academy catalog (${err.message}). Is the backend running?
      </div>`);
    return;
  }
  try { ME = await api("GET", "/api/me"); } catch (_) { ME = null; }
  show("home");
  initChatWidget();
});
