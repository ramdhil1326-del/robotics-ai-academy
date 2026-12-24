/* ===================== CONFIG (edit these) ===================== */
const ACADEMY = {
  name: "RoboTech Academy",
  currency: "USD",
  passMark: 70,
  contact: "info@yourdomain.com"
};

const COURSES = [
  {
    id: "basic-robotics",
    title: "Basic Robotics",
    level: "Basic · 6 weeks",
    fee: 149,
    desc: "No experience needed. Learn electronics, sensors, motors, and programming, and build your first working robot.",
    modules: [
      "Introduction to robots and their parts",
      "Basic electronics: circuits, voltage, current, and breadboarding",
      "Microcontrollers and programming with Arduino",
      "Sensors: ultrasonic, infrared, and light sensors",
      "Motors and motor drivers: DC motors and servos",
      "Build project: line-following robot"
    ],
    exam: [
      { q: "Which unit measures electrical current?", o: ["Volt", "Ampere", "Ohm", "Watt"], a: 1 },
      { q: "What is the main role of a motor driver?", o: ["Store energy", "Control motor speed and direction", "Measure distance", "Display data"], a: 1 },
      { q: "An ultrasonic sensor measures distance by using:", o: ["Light intensity", "Sound echoes", "Magnetic fields", "Temperature"], a: 1 },
      { q: "What is a microcontroller?", o: ["A small computer that runs a program to control hardware", "A type of battery", "A motor", "A camera lens"], a: 0 },
      { q: "A servo motor is useful for:", o: ["Precise angle control", "Storing data", "Amplifying audio", "Charging batteries"], a: 0 }
    ]
  },
  {
    id: "intermediate-robotics",
    title: "Intermediate Robotics",
    level: "Intermediate · 10 weeks",
    fee: 349,
    desc: "Build on the basics with control systems, robot arm kinematics, computer vision, and ROS 2.",
    modules: [
      "Python for robotics and data handling",
      "Control systems: PID tuning for motors and balance",
      "Kinematics: forward and inverse kinematics of robot arms",
      "Computer vision with OpenCV: color and object tracking",
      "ROS 2 basics: nodes, topics, and services",
      "Capstone: robot arm pick-and-place project"
    ],
    exam: [
      { q: "In a PID controller, what does the 'P' term respond to?", o: ["Accumulated error", "Current error", "Rate of change of error", "Noise"], a: 1 },
      { q: "Inverse kinematics is used to:", o: ["Find joint angles that reach a target position", "Measure motor heat", "Store sensor data", "Charge the robot"], a: 0 },
      { q: "In ROS 2, a topic is used for:", o: ["Publish and subscribe to messages", "Storing firmware", "Powering motors", "Drawing graphics"], a: 0 },
      { q: "Which OpenCV task finds objects of one color in an image?", o: ["Color thresholding", "Compression", "Printing", "Encryption"], a: 0 },
      { q: "A robot arm with 3 rotating joints in a plane has how many degrees of freedom?", o: ["1", "2", "3", "6"], a: 2 }
    ]
  },
  {
    id: "advanced-robotics",
    title: "Advanced Robotics",
    level: "Advanced · 12 weeks",
    fee: 599,
    desc: "Autonomous mobile robots: localization and mapping (SLAM), path planning, machine learning for robots, and a capstone build.",
    modules: [
      "Robot dynamics and state estimation with Kalman filters",
      "SLAM: mapping and localization with lidar",
      "Path planning: A*, RRT, and obstacle avoidance",
      "Deep learning for perception with PyTorch",
      "Reinforcement learning for robot control",
      "Capstone: autonomous mobile robot in simulation and on hardware"
    ],
    exam: [
      { q: "What does SLAM stand for?", o: ["Simple Length Aerial Mapping", "Simultaneous Localization and Mapping", "Sensor Line Acquisition Model", "Static Layer Analysis Method"], a: 1 },
      { q: "A Kalman filter is mainly used to:", o: ["Estimate a system's state from noisy measurements", "Compress video", "Drive motors directly", "Store maps"], a: 0 },
      { q: "Which algorithm is commonly used for grid-based shortest-path planning?", o: ["A*", "K-means", "Softmax", "Dropout"], a: 0 },
      { q: "In reinforcement learning, the agent learns by:", o: ["Maximizing reward through trial and error", "Memorizing a fixed map", "Ignoring feedback", "Copying a human exactly"], a: 0 },
      { q: "Overfitting in a neural network means:", o: ["It performs well only on training data", "It runs too fast", "It has no parameters", "It uses GPS"], a: 0 }
    ]
  }
];

const VIDEOS = [
  { title: "Line-following robot demo", desc: "A basic robot tracking a black line using infrared sensors.", youtube: "" },
  { title: "Robot arm pick-and-place", desc: "Inverse kinematics and vision used to sort colored blocks.", youtube: "" },
  { title: "Autonomous mobile robot", desc: "Lidar mapping and path planning around obstacles.", youtube: "" }
];
/* ================================================================ */

const RND_PROJECTS = [
  { title: "Swarm coordination", desc: "Multiple small robots sharing position data to complete a task together.", lead: "Lab mentor TBD" },
  { title: "Soft gripper design", desc: "3D-printed compliant grippers for handling fragile objects.", lead: "Lab mentor TBD" },
  { title: "Vision-based warehouse robot", desc: "A mobile robot that finds and sorts items using a camera and a trained model.", lead: "Lab mentor TBD" }
];

const INTERNSHIP = { minScore: 80, durationWeeks: 12, stipendNote: "Stipend details to be confirmed" };

// ---------- Storage helpers ----------
const DB_KEY = "robotech_db_v1";
const getDB = () => JSON.parse(localStorage.getItem(DB_KEY) || '{"students":[],"session":null}');
const saveDB = db => localStorage.setItem(DB_KEY, JSON.stringify(db));
const currentUser = () => { const db = getDB(); return db.students.find(s => s.email === db.session) || null; };
const fmt = n => ACADEMY.currency + " " + n.toLocaleString();
const esc = s => String(s).replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));

// ---------- Navigation ----------
function show(page) {
  document.querySelectorAll("section.page").forEach(s => s.classList.toggle("show", s.id === page));
  document.querySelectorAll("nav a").forEach(a => a.classList.toggle("active", a.dataset.page === page));
  window.scrollTo(0, 0);
  if (page === "dashboard") renderDashboard();
  if (page === "exam") renderExam();
  if (page === "register") populateCourseSelect();
  if (page === "internship") renderInternship();
  if (page === "rnd") renderRnd();

  // Close mobile menu when navigating
  const nav = document.querySelector("nav");
  if (nav) nav.classList.remove("show");
}

document.addEventListener("click", e => {
  const el = e.target.closest("[data-page]");
  if (el) { e.preventDefault(); show(el.dataset.page); }
});

// Mobile menu toggle
const mobileToggle = document.getElementById("mobileToggle");
if (mobileToggle) {
  mobileToggle.addEventListener("click", () => {
    const nav = document.querySelector("nav");
    nav.classList.toggle("show");
  });
}

// ---------- Render courses ----------
const TAG_CLASS = ["", "l2", "l3"];
function renderCourses() {
  const fullHtml = COURSES.map((c, i) => `
    <div class="card">
      <span class="tag ${TAG_CLASS[i]}">${esc(c.level)}</span>
      <h3>${esc(c.title)}</h3>
      <p>${esc(c.desc)}</p>
      <div class="price">${fmt(c.fee)} <small>one-time fee</small></div>
      <strong>Course structure</strong>
      <ol class="modules">${c.modules.map(m => `<li>${esc(m)}</li>`).join("")}</ol>
      <a class="btn small blue" data-page="register">Enroll in this course</a>
    </div>`).join("");
  const simpleHtml = COURSES.map((c, i) => `
    <div class="card">
      <span class="tag ${TAG_CLASS[i]}">${esc(c.level)}</span>
      <h3>${esc(c.title)}</h3>
      <p>${esc(c.desc)}</p>
    </div>`).join("");
  const grid = document.getElementById("courseGrid");
  if (grid) grid.innerHTML = fullHtml;
  const homeGrid = document.getElementById("homeCourseGrid");
  if (homeGrid) homeGrid.innerHTML = simpleHtml;
}
function renderVideos() {
  const grid = document.getElementById("videoGrid");
  if (!grid) return;
  grid.innerHTML = VIDEOS.map((v, i) => `
    <div class="card">
      <div class="video">
        ${v.youtube
          ? `<iframe src="https://www.youtube.com/embed/${esc(v.youtube)}" allowfullscreen></iframe>`
          : `<button class="play" onclick="alert('Add a YouTube video ID to this video in the VIDEOS list in script.js.')">▶</button>`}
      </div>
      <h3 style="margin-top:14px">${esc(v.title)}</h3>
      <p>${esc(v.desc)}</p>
    </div>`).join("");
}
function populateCourseSelect() {
  const sel = document.getElementById("rCourse");
  if (!sel) return;
  sel.innerHTML = COURSES.map(c =>
    `<option value="${c.id}">${esc(c.title)} – ${fmt(c.fee)}</option>`).join("");
}

// ---------- Registration ----------
document.getElementById("regForm")?.addEventListener("submit", e => {
  e.preventDefault();
  const msg = document.getElementById("regMsg");
  const db = getDB();
  const email = document.getElementById("rEmail").value.trim().toLowerCase();
  const pass = document.getElementById("rPass").value;
  const courseId = document.getElementById("rCourse").value;
  const pay = document.getElementById("rPay").value;
  let student = db.students.find(s => s.email === email);
  if (student) {
    if (student.password !== pass) {
      msg.className = "msg err";
      msg.textContent = "This email already exists. Enter the correct password or log in.";
      return;
    }
  } else {
    student = {
      name: document.getElementById("rName").value.trim(),
      email,
      phone: document.getElementById("rPhone").value.trim(),
      password: pass,
      enrollments: []
    };
    db.students.push(student);
  }
  if (student.enrollments.some(en => en.courseId === courseId)) {
    msg.className = "msg err";
    msg.textContent = "You are already enrolled in this course.";
    return;
  }
  const course = COURSES.find(c => c.id === courseId);
  student.enrollments.push({
    courseId,
    fee: course.fee,
    payment: pay,
    status: pay.startsWith("Pay later") ? "Pending payment" : "Active",
    passed: false,
    score: null,
    certId: null,
    date: new Date().toISOString().slice(0, 10)
  });
  db.session = email;
  saveDB(db);
  msg.className = "msg ok";
  msg.textContent = `Welcome, ${student.name}! You are enrolled in ${course.title}. Check the Demo Videos, then start your course.`;
  e.target.reset();
});

// ---------- Login / dashboard ----------
document.getElementById("loginForm")?.addEventListener("submit", e => {
  e.preventDefault();
  const db = getDB();
  const email = document.getElementById("lEmail").value.trim().toLowerCase();
  const s = db.students.find(x => x.email === email && x.password === document.getElementById("lPass").value);
  const msg = document.getElementById("loginMsg");
  if (!s) {
    msg.className = "msg err";
    msg.textContent = "Wrong email or password.";
    return;
  }
  db.session = email;
  saveDB(db);
  renderDashboard();
});

document.getElementById("logoutBtn")?.addEventListener("click", () => {
  const db = getDB();
  db.session = null;
  saveDB(db);
  renderDashboard();
});

function renderDashboard() {
  const u = currentUser();
  const loginBox = document.getElementById("loginBox");
  const studentBox = document.getElementById("studentBox");
  if (loginBox) loginBox.style.display = u ? "none" : "block";
  if (studentBox) studentBox.style.display = u ? "block" : "none";
  if (!u) return;
  document.getElementById("welcome").textContent = "Welcome, " + u.name;
  document.getElementById("enrollRows").innerHTML = u.enrollments.map(en => {
    const c = COURSES.find(x => x.id === en.courseId);
    let action;
    if (en.status === "Pending payment") {
      action = `<button class="btn small" onclick="markPaid('${en.courseId}')">Mark paid (demo)</button>`;
    } else if (en.passed) {
      action = `<button class="btn small blue" onclick="show('exam')">View certificate</button>`;
    } else {
      action = `<button class="btn small blue" onclick="show('exam')">Take exam</button>`;
    }
    return `<tr><td>${esc(c.title)}</td><td>${fmt(en.fee)}</td><td>${esc(en.status)}${en.passed ? " · Passed (" + en.score + "%)" : ""}</td><td>${action}</td></tr>`;
  }).join("") || `<tr><td colspan="4">No enrollments yet.</td></tr>`;
}

function markPaid(courseId) {
  const db = getDB();
  const u = db.students.find(s => s.email === db.session);
  u.enrollments.find(x => x.courseId === courseId).status = "Active";
  saveDB(db);
  renderDashboard();
}

// ---------- Exam ----------
let activeExam = null;

function renderExam() {
  const u = currentUser();
  const area = document.getElementById("examArea");
  document.getElementById("certArea").innerHTML = "";
  document.getElementById("examMsg").className = "msg";
  if (!u) {
    area.innerHTML = `<div class="notice">Please <a href="#" data-page="dashboard">log in</a> to take an exam.</div>`;
    return;
  }
  const active = u.enrollments.filter(en => en.status === "Active");
  if (!active.length) {
    area.innerHTML = `<div class="notice">You need an active enrollment. Payment may be pending.</div>`;
    return;
  }
  area.innerHTML = `<label>Select course</label><select id="examSelect">${active.map(en => {
    const c = COURSES.find(x => x.id === en.courseId);
    return `<option value="${c.id}">${esc(c.title)}${en.passed ? " (passed – view certificate)" : ""}</option>`;
  }).join("")}</select><button class="btn blue" onclick="startExam()">Start exam</button><div id="examBody"></div>`;
}

function startExam() {
  const courseId = document.getElementById("examSelect").value;
  const u = currentUser();
  const en = u.enrollments.find(x => x.courseId === courseId);
  if (en.passed) { showCertificate(en); return; }
  const c = COURSES.find(x => x.id === courseId);
  activeExam = c;
  document.getElementById("examBody").innerHTML = `
    <h3 style="margin-top:20px">${esc(c.title)} – Final Exam</h3>
    ${c.exam.map((q, i) => `
      <div class="q"><p>${i + 1}. ${esc(q.q)}</p>
        ${q.o.map((o, j) => `<label><input type="radio" name="q${i}" value="${j}"> ${esc(o)}</label>`).join("")}
      </div>`).join("")}
    <button class="btn" onclick="submitExam()">Submit exam</button>`;
  document.getElementById("examBody").scrollIntoView({ behavior: "smooth" });
}

function submitExam() {
  const c = activeExam;
  const unanswered = c.exam.findIndex((_, i) => !document.querySelector(`input[name="q${i}"]:checked`));
  const msg = document.getElementById("examMsg");
  if (unanswered !== -1) {
    msg.className = "msg err";
    msg.textContent = `Please answer question ${unanswered + 1}.`;
    return;
  }
  let correct = 0;
  c.exam.forEach((q, i) => {
    if (Number(document.querySelector(`input[name="q${i}"]:checked`).value) === q.a) correct++;
  });
  const score = Math.round(correct / c.exam.length * 100);
  const db = getDB();
  const u = db.students.find(s => s.email === db.session);
  const en = u.enrollments.find(x => x.courseId === c.id);
  en.score = score;
  if (score >= ACADEMY.passMark) {
    en.passed = true;
    en.certId = "RTA-" + c.id.toUpperCase().replace(/[^A-Z]/g, "").slice(0, 4) + "-" + Date.now().toString(36).toUpperCase();
    en.certDate = new Date().toISOString().slice(0, 10);
    saveDB(db);
    msg.className = "msg ok";
    msg.textContent = `You passed with ${score}%! Your certificate is ready below.`;
    showCertificate(en);
  } else {
    saveDB(db);
    msg.className = "msg err";
    msg.textContent = `You scored ${score}%. You need ${ACADEMY.passMark}% to pass. Review the modules and try again.`;
    document.getElementById("examBody").innerHTML = "";
  }
}

function showCertificate(en) {
  const u = currentUser();
  const c = COURSES.find(x => x.id === en.courseId);
  document.getElementById("examBody").innerHTML = "";
  document.getElementById("certArea").innerHTML = `
    <div class="certificate">
      <div>${esc(ACADEMY.name)}</div>
      <h2>Certificate of Completion</h2>
      <p>This certifies that</p>
      <div class="name">${esc(u.name)}</div>
      <p>has successfully completed the course<br><strong>${esc(c.title)}</strong><br>with a score of ${en.score}%</p>
      <p>Date: ${en.certDate} &nbsp;·&nbsp; Certificate ID: <strong>${esc(en.certId)}</strong></p>
      <p style="margin-top:28px">_______________________<br>Instructor, ${esc(ACADEMY.name)}</p>
    </div>
    <div class="no-print" style="text-align:center"><button class="btn blue" onclick="window.print()">Print / Save as PDF</button></div>`;
}

// ---------- R&D Lab ----------
function renderRnd() {
  const grid = document.getElementById("rndGrid");
  if (!grid) return;
  grid.innerHTML = RND_PROJECTS.map(p => `
    <div class="card"><h3>${esc(p.title)}</h3><p>${esc(p.desc)}</p><span class="tag">${esc(p.lead)}</span></div>`).join("");
}

// ---------- Internship ----------
function topResult(u) {
  return u.enrollments
    .filter(en => en.passed && en.score >= INTERNSHIP.minScore)
    .sort((a, b) => b.score - a.score)[0] || null;
}

function renderInternship() {
  const u = currentUser();
  const area = document.getElementById("intArea");
  const certArea = document.getElementById("intCert");
  certArea.innerHTML = "";
  document.getElementById("intMsg").className = "msg";
  if (!u) {
    area.innerHTML = `<div class="notice">Please <a href="#" data-page="dashboard">log in</a> to check your internship eligibility.</div>`;
    return;
  }
  const best = topResult(u);
  if (!best) {
    area.innerHTML = `<div class="notice">You are not eligible yet. Pass a course with ${INTERNSHIP.minScore}% or higher to unlock the internship.</div>`;
    return;
  }
  if (u.internship) {
    area.innerHTML = `<div class="notice">You have completed the internship. Your certificate is shown below.</div>`;
    showInternshipCert(u);
    return;
  }
  area.innerHTML = `
    <div class="result" style="background:#e8f5e9;color:var(--ok)">You are eligible. Your top result is ${best.score}% in ${esc(COURSES.find(c => c.id === best.courseId).title)}.</div>
    <p>The internship runs for ${INTERNSHIP.durationWeeks} weeks in our R&amp;D Lab. ${esc(INTERNSHIP.stipendNote)}.</p>
    <button class="btn blue" onclick="claimInternship()">Accept internship &amp; get certificate</button>`;
}

function claimInternship() {
  const db = getDB();
  const u = db.students.find(s => s.email === db.session);
  if (!u || u.internship) return;
  const best = topResult(u);
  if (!best) return;
  u.internship = {
    certId: "RTA-INT-" + Date.now().toString(36).toUpperCase(),
    date: new Date().toISOString().slice(0, 10),
    basedOn: best.courseId,
    score: best.score
  };
  saveDB(db);
  document.getElementById("intMsg").className = "msg ok";
  document.getElementById("intMsg").textContent = "Internship accepted. Your certificate is ready.";
  renderInternship();
}

function showInternshipCert(u) {
  const course = COURSES.find(c => c.id === u.internship.basedOn);
  document.getElementById("intCert").innerHTML = `
    <div class="certificate">
      <div>${esc(ACADEMY.name)}</div>
      <h2>Internship Certificate</h2>
      <p>This certifies that</p>
      <div class="name">${esc(u.name)}</div>
      <p>has completed the R&amp;D Laboratory internship program<br>after achieving <strong>${u.internship.score}%</strong> in <strong>${esc(course.title)}</strong>.</p>
      <p>Date: ${u.internship.date} &nbsp;·&nbsp; Certificate ID: <strong>${esc(u.internship.certId)}</strong></p>
      <p style="margin-top:28px">_______________________<br>Head of R&amp;D, ${esc(ACADEMY.name)}</p>
    </div>
    <div class="no-print" style="text-align:center"><button class="btn blue" onclick="window.print()">Print / Save as PDF</button></div>`;
}

// ---------- Init ----------
document.getElementById("yr").textContent = new Date().getFullYear();
renderCourses();
renderVideos();
populateCourseSelect();
renderRnd();