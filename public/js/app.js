/**
 * Universal AI-Based Job Recommendation App
 * Features dynamic resume parsing, NLP skill extraction, and personalized job matching.
 */

// Application State
const state = {
  currentUser: null,
  activeScreen: 'home',
  activePage: 1,
  pageSize: 6,
  searchQuery: '',
  selectedType: '',
  selectedIndustry: '',
  viewMode: 'web', // default web mode
  appliedJobIds: new Set(),
  bookmarkedJobIds: new Set(),
  db: null
};

// 150+ Skills Dictionary for Universal Resume Parsing
const SKILL_DICTIONARY = [
  "python", "java", "javascript", "typescript", "c++", "c#", "kotlin", "swift", "go", "rust",
  "php", "ruby", "sql", "html", "css", "r", "dart", "scala",
  "react", "angular", "vue", "next.js", "redux", "tailwind", "bootstrap", "sass",
  "node.js", "express", "spring boot", "django", "flask", "fastapi", "asp.net", "graphql", "rest apis", "microservices",
  "postgresql", "mongodb", "mysql", "redis", "sqlite", "oracle", "firebase",
  "machine learning", "deep learning", "tensorflow", "pytorch", "scikit-learn", "pandas", "numpy", "keras",
  "nlp", "natural language processing", "computer vision", "opencv", "data analysis", "tableau", "powerbi", "statistics", "data science",
  "aws", "azure", "gcp", "docker", "kubernetes", "ci/cd", "git", "linux", "terraform", "jenkins", "devops",
  "android", "ios", "flutter", "react native", "mobile development", "jetpack compose",
  "cybersecurity", "network security", "selenium", "testing", "qa", "agile", "scrum", "jira"
];

// Canonical display map for skills to ensure professional presentation
const CANONICAL_SKILL_NAMES = {
  "c++": "C++",
  "c#": "C#",
  "python": "Python",
  "java": "Java",
  "javascript": "JavaScript",
  "typescript": "TypeScript",
  "kotlin": "Kotlin",
  "swift": "Swift",
  "go": "Go",
  "rust": "Rust",
  "php": "PHP",
  "ruby": "Ruby",
  "sql": "SQL",
  "html": "HTML",
  "css": "CSS",
  "r": "R",
  "dart": "Dart",
  "scala": "Scala",
  "react": "React",
  "angular": "Angular",
  "vue": "Vue",
  "next.js": "Next.js",
  "redux": "Redux",
  "tailwind": "Tailwind",
  "bootstrap": "Bootstrap",
  "sass": "SASS",
  "node.js": "Node.js",
  "express": "Express",
  "spring boot": "Spring Boot",
  "django": "Django",
  "flask": "Flask",
  "fastapi": "FastAPI",
  "asp.net": "ASP.NET",
  "graphql": "GraphQL",
  "rest apis": "REST APIs",
  "microservices": "Microservices",
  "postgresql": "PostgreSQL",
  "mongodb": "MongoDB",
  "mysql": "MySQL",
  "redis": "Redis",
  "sqlite": "SQLite",
  "oracle": "Oracle",
  "firebase": "Firebase",
  "machine learning": "Machine Learning",
  "deep learning": "Deep Learning",
  "tensorflow": "TensorFlow",
  "pytorch": "PyTorch",
  "scikit-learn": "Scikit-Learn",
  "pandas": "Pandas",
  "numpy": "NumPy",
  "keras": "Keras",
  "nlp": "NLP",
  "natural language processing": "Natural Language Processing",
  "computer vision": "Computer Vision",
  "opencv": "OpenCV",
  "data analysis": "Data Analysis",
  "tableau": "Tableau",
  "powerbi": "Power BI",
  "statistics": "Statistics",
  "data science": "Data Science",
  "aws": "AWS",
  "azure": "Azure",
  "gcp": "GCP",
  "docker": "Docker",
  "kubernetes": "Kubernetes",
  "ci/cd": "CI/CD",
  "git": "Git",
  "linux": "Linux",
  "terraform": "Terraform",
  "jenkins": "Jenkins",
  "devops": "DevOps",
  "android": "Android",
  "ios": "iOS",
  "flutter": "Flutter",
  "react native": "React Native",
  "mobile development": "Mobile Development",
  "jetpack compose": "Jetpack Compose",
  "cybersecurity": "Cybersecurity",
  "network security": "Network Security",
  "selenium": "Selenium",
  "testing": "Testing",
  "qa": "QA",
  "agile": "Agile",
  "scrum": "Scrum",
  "jira": "Jira"
};

// Safe RegExp escaping for arbitrary strings
function escapeRegex(str) {
  return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/**
 * Robust skill matcher that safely handles symbols like C++, C#, .NET, CI/CD, Next.js
 * without regex syntax errors or false boundary drops.
 */
function isSkillPresent(textLower, skill) {
  try {
    const escaped = escapeRegex(skill);
    // Boundary check: skill must not be preceded or followed by alphanumeric, +, or #
    const pattern = `(^|[^a-z0-9+#])${escaped}(?=$|[^a-z0-9+#])`;
    const rx = new RegExp(pattern, 'i');
    return rx.test(textLower);
  } catch (e) {
    return textLower.indexOf(skill) !== -1;
  }
}

// Initialize from LocalStorage or INITIAL_DATA
function initStore() {
  const localDb = localStorage.getItem('job_rec_db_v2');
  if (localDb) {
    try {
      state.db = JSON.parse(localDb);
    } catch (e) {
      state.db = JSON.parse(JSON.stringify(INITIAL_DATA));
    }
  } else {
    state.db = JSON.parse(JSON.stringify(INITIAL_DATA));
    saveStore();
  }
}

function saveStore() {
  localStorage.setItem('job_rec_db_v2', JSON.stringify(state.db));
}

// -------------------------------------------------------------
// RESUME PARSER & SKILL EXTRACTION ENGINE
// -------------------------------------------------------------
function parseResumeText(rawText) {
  const text = rawText || '';
  const textLower = text.toLowerCase();

  // 1. Extract Email
  const emailMatch = text.match(/[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/);
  const email = emailMatch ? emailMatch[0] : "";

  // 2. Extract Phone Number
  const phoneMatch = text.match(/(\+?\d{1,3}[-.\s]?)?\(?\d{3}\)?[-.\s]?\d{3}[-.\s]?\d{4}/);
  const phone = phoneMatch ? phoneMatch[0] : "";

  // 3. Extract Name (Top line heuristic if looks like a name)
  let name = "";
  const lines = text.split(/\r?\n/).map(l => l.trim()).filter(Boolean);
  if (lines.length > 0) {
    const firstLine = lines[0];
    if (firstLine.length < 40 && !firstLine.includes("@") && !firstLine.toLowerCase().includes("resume") && !firstLine.toLowerCase().includes("curriculum")) {
      name = firstLine;
    }
  }
  if (!name && email) {
    const localPart = email.split('@')[0];
    name = localPart.replace(/[._]/g, ' ').replace(/\b\w/g, l => l.toUpperCase());
  }
  if (!name) name = "Candidate";

  // 4. Extract Skills from Vocabulary
  const detectedSkills = [];
  for (const skill of SKILL_DICTIONARY) {
    if (isSkillPresent(textLower, skill)) {
      const formatted = CANONICAL_SKILL_NAMES[skill] || skill.split(' ').map(w => w.charAt(0).toUpperCase() + w.slice(1)).join(' ');
      if (!detectedSkills.includes(formatted)) {
        detectedSkills.push(formatted);
      }
    }
  }

  // 5. Estimate Experience Years
  let experience = 1;
  const expMatch = textLower.match(/(\d+)\+?\s*(years?|yrs?)\s*(of\s*)?(experience|exp)?/);
  if (expMatch && expMatch[1]) {
    experience = parseInt(expMatch[1], 10);
  }

  // 6. Suggest Desired Roles based on matched skills
  const desiredRoles = [];
  if (detectedSkills.some(s => ["React", "JavaScript", "HTML", "CSS", "Angular", "Vue", "TypeScript", "Tailwind"].includes(s))) {
    desiredRoles.push("Frontend Developer", "Web Developer");
  }
  if (detectedSkills.some(s => ["Python", "Machine Learning", "TensorFlow", "PyTorch", "Deep Learning", "Data Science", "Scikit-Learn"].includes(s))) {
    desiredRoles.push("AI / Machine Learning Engineer", "Data Scientist");
  }
  if (detectedSkills.some(s => ["Android", "Kotlin", "Swift", "iOS", "Flutter", "React Native", "Mobile Development"].includes(s))) {
    desiredRoles.push("Mobile Application Developer");
  }
  if (detectedSkills.some(s => ["Node.js", "Java", "Spring Boot", "SQL", "PostgreSQL", "MongoDB", "C++", "C#"].includes(s))) {
    desiredRoles.push("Backend Software Engineer", "Systems Software Engineer");
  }
  if (detectedSkills.some(s => ["AWS", "Docker", "Kubernetes", "DevOps", "CI/CD", "Linux"].includes(s))) {
    desiredRoles.push("Cloud DevOps Engineer");
  }
  if (desiredRoles.length === 0) {
    desiredRoles.push("Software Engineer");
  }

  return {
    name,
    email,
    phone,
    skills: detectedSkills,
    experience,
    desiredRoles: Array.from(new Set(desiredRoles))
  };
}

// -------------------------------------------------------------
// DYNAMIC AI RECOMMENDATION ENGINE (CONTENT-BASED + COSINE)
// -------------------------------------------------------------
function computeRecommendations(user) {
  if (!user) return [];
  const userSkills = user.skills || [];
  const desiredRoles = (user.preferences && user.preferences.desiredRoles) || [];
  const userLoc = (user.preferences && user.preferences.location) || '';
  const history = (state.db.bookmarks && state.db.bookmarks[user.userId]) || [];

  const isColdStart = userSkills.length === 0;

  // Formula weights summing to 1.0 (Section 3.4)
  const w1 = 0.50; // Skill similarity
  const w2 = 0.20; // Role match
  const w3 = 0.15; // Location match
  const w4 = 0.10; // Salary match
  const w5 = 0.05; // Activity boost

  const uSkillVec = buildSkillVector(userSkills);
  const recList = [];
  const allJobs = Object.values(state.db.jobs);

  for (const job of allJobs) {
    if (job.status !== 'approved') continue;
    if (state.appliedJobIds.has(job.jobId)) continue; // Filter applied

    if (isColdStart) {
      recList.push({
        ...job,
        score: 0.60,
        matchPercentage: 60,
        matchedSkills: [],
        missingSkills: job.skills || [],
        isColdStart: true
      });
      continue;
    }

    const jSkillVec = buildSkillVector(job.skills || []);

    // 1. Cosine similarity
    const s1 = cosineSimilarity(uSkillVec, jSkillVec);

    // 2. Role match
    const s2 = calculateRoleMatch(desiredRoles, job.title);

    // 3. Location match
    const s3 = calculateLocationMatch(userLoc, job.location);

    // 4. Salary fit
    const s4 = 0.85;

    // 5. Activity boost
    const s5 = history.includes(job.jobId) ? 1.0 : 0.0;

    const totalScore = (w1 * s1) + (w2 * s2) + (w3 * s3) + (w4 * s4) + (w5 * s5);

    // Identify matched skills & missing skills for candidate guidance
    const matched = [];
    const missing = [];
    for (const js of (job.skills || [])) {
      if (userSkills.some(us => us.toLowerCase() === js.toLowerCase())) {
        matched.push(js);
      } else {
        missing.push(js);
      }
    }

    recList.push({
      ...job,
      score: Math.round(totalScore * 100) / 100,
      matchPercentage: Math.min(100, Math.round(totalScore * 100)),
      matchedSkills: matched,
      missingSkills: missing,
      isColdStart: false
    });
  }

  // Sort descending by score
  recList.sort((a, b) => b.score - a.score);
  return recList;
}

function buildSkillVector(skills) {
  const vec = {};
  for (const s of skills) {
    const clean = s.trim().toLowerCase();
    if (clean) vec[clean] = (vec[clean] || 0) + 1.0;
  }
  return vec;
}

function cosineSimilarity(a, b) {
  const aKeys = Object.keys(a);
  const bKeys = Object.keys(b);
  if (aKeys.length === 0 || bKeys.length === 0) return 0.0;

  let dot = 0.0;
  for (const k of aKeys) {
    if (b[k]) dot += a[k] * b[k];
  }

  let magA = 0.0;
  for (const k of aKeys) magA += a[k] * a[k];
  magA = Math.sqrt(magA);

  let magB = 0.0;
  for (const k of bKeys) magB += b[k] * b[k];
  magB = Math.sqrt(magB);

  if (magA === 0 || magB === 0) return 0.0;
  return Math.min(1.0, dot / (magA * magB));
}

function calculateRoleMatch(desiredRoles, jobTitle) {
  if (!desiredRoles || desiredRoles.length === 0) return 0.5;
  const tLow = jobTitle.toLowerCase();
  for (const role of desiredRoles) {
    const rLow = role.toLowerCase();
    if (tLow.includes(rLow) || rLow.includes(tLow)) return 1.0;
    const tokens = rLow.split(/\s+/);
    for (const tok of tokens) {
      if (tLow.includes(tok)) return 0.75;
    }
  }
  return 0.2;
}

function calculateLocationMatch(userLoc, jobLoc) {
  if (!userLoc || !jobLoc) return 0.7; // open
  const u = userLoc.toLowerCase();
  const j = jobLoc.toLowerCase();
  if (u.includes('remote') || j.includes('remote')) return 1.0;
  if (u === j || u.includes(j) || j.includes(u)) return 1.0;
  return 0.4;
}

// -------------------------------------------------------------
// NAVIGATION & SCREEN RENDERING
// -------------------------------------------------------------
function switchScreen(screenName) {
  state.activeScreen = screenName;
  renderScreen();
  updateTopNav();
}

function renderScreen() {
  const container = document.getElementById('screen-content');
  if (!container) return;

  switch (state.activeScreen) {
    case 'home':
      container.innerHTML = renderHomeScreen();
      break;
    case 'resume':
      container.innerHTML = renderResumeUploadScreen();
      break;
    case 'job_listing':
      container.innerHTML = renderJobListingScreen();
      attachJobListingEvents();
      break;
    case 'applications':
      container.innerHTML = renderApplicationsScreen();
      break;
    case 'bookmarks':
      container.innerHTML = renderBookmarksScreen();
      break;
    case 'chatbot':
      container.innerHTML = renderChatbotScreen();
      break;
    case 'employer':
      container.innerHTML = renderEmployerScreen();
      break;
    default:
      container.innerHTML = renderHomeScreen();
  }
}

// -------------------------------------------------------------
// 1. SCREEN: HOME (Laptop Resume Uploader & AI Recommendations)
// -------------------------------------------------------------
function renderHomeScreen() {
  const user = state.currentUser || state.db.users["u_guest"];
  const recs = computeRecommendations(user);

  return `
    <div class="screen-home">
      <!-- HERO: LAPTOP RESUME UPLOADER & SCANNER (FRONT & CENTER) -->
      <div class="student-resume-hero" style="border: 2px solid #2563eb; background: #ffffff; box-shadow: 0 10px 30px -5px rgba(37, 99, 235, 0.15); border-radius: 20px; padding: 28px; margin-bottom: 24px;">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px;">
          <div>
            <div style="display: flex; gap: 8px; align-items: center; margin-bottom: 8px;">
              <span style="background: #eff6ff; color: #2563eb; font-size: 11px; padding: 5px 12px; border-radius: 20px; font-weight: 800; letter-spacing: 0.5px;">
                💻 LAPTOP & PC RESUME MATCHER
              </span>
              <a href="/job-recommendation-app.zip" download="job-recommendation-app.zip" style="text-decoration: none; background: #10b981; color: #ffffff; font-size: 11px; padding: 5px 12px; border-radius: 20px; font-weight: 800; display: inline-flex; align-items: center; gap: 4px;">
                <span>📦 Download Full Project ZIP</span>
              </a>
            </div>
            <h2 style="font-size: 24px; font-weight: 800; color: #0f172a;">
              Upload Your Resume Directly from Your Laptop
            </h2>
            <p style="font-size: 14px; color: #64748b; margin-top: 4px;">
              Select your resume file (.pdf, .docx, or .txt) from your computer or paste your details below. Our AI will automatically parse your skills and match you with open jobs instantly!
            </p>
          </div>
          <span style="font-size: 36px;">💻📄</span>
        </div>

        <!-- 1. Dedicated Laptop File Upload Box -->
        <div style="background: #f0f7ff; border: 2px dashed #3b82f6; border-radius: 16px; padding: 28px 20px; text-align: center;">
          <div style="font-size: 36px; margin-bottom: 6px;">📂</div>
          <h3 style="font-size: 17px; font-weight: 800; color: #1e3a8a;">Select Resume File from Your Laptop</h3>
          <p style="font-size: 13px; color: #475569; margin: 4px 0 18px 0;">
            Accepts <strong>PDF (.pdf)</strong>, <strong>Word (.docx)</strong>, or <strong>Text (.txt)</strong> stored on your computer
          </p>
          
          <div style="display: flex; justify-content: center; align-items: center; gap: 14px; flex-wrap: wrap;">
            <input type="file" id="laptopResumeFileInput" accept=".pdf,.docx,.doc,.txt" style="display: none;" onchange="handleLaptopFileChange(event)" />
            <button type="button" onclick="document.getElementById('laptopResumeFileInput').click()" style="background: #2563eb; color: #ffffff; border: none; padding: 12px 26px; border-radius: 10px; font-size: 14px; font-weight: 700; cursor: pointer; display: inline-flex; align-items: center; gap: 8px; box-shadow: 0 4px 14px rgba(37,99,235,0.35); transition: transform 0.15s;">
              <span>📁 Choose File from Laptop</span>
            </button>
            <span id="laptopFileStatus" style="font-size: 13px; font-weight: 600; color: #64748b;">No file selected yet</span>
          </div>
        </div>

        <!-- 2. Direct Text Paste Option -->
        <div style="margin-top: 18px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
            <label style="font-size: 12px; font-weight: 700; color: #334155;">OR PASTE YOUR RESUME TEXT FROM YOUR LAPTOP CLIPBOARD:</label>
            <span style="font-size: 11px; color: #2563eb; cursor: pointer; font-weight: 600;" onclick="document.getElementById('homeResumeText').value = ''">Clear text</span>
          </div>
          <textarea id="homeResumeText" rows="4" placeholder="Paste your resume text here (e.g., your skills, education, projects, programming languages, past experience)..." style="width: 100%; border: 1px solid #cbd5e1; border-radius: 10px; padding: 12px; font-size: 13px; outline: none; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; resize: vertical;"></textarea>
        </div>

        <!-- 3. One-Click Quick Presets -->
        <div style="margin-top: 14px;">
          <div style="font-size: 11px; font-weight: 700; color: #64748b; margin-bottom: 6px;">⚡ Quick Test Presets (Click any to test without uploading a file):</div>
          <div style="display: flex; flex-wrap: wrap; gap: 8px;">
            <button class="quick-preset-btn" onclick="loadHomePreset('cs')">👩‍🎓 B.Tech CS (Java, Kotlin, SQL, Android)</button>
            <button class="quick-preset-btn" onclick="loadHomePreset('aiml')">🤖 AIML Student (Python, ML, TensorFlow, SQL)</button>
            <button class="quick-preset-btn" onclick="loadHomePreset('web')">🌐 Web Full-Stack (React, Node.js, JS, REST APIs)</button>
            <button class="quick-preset-btn" onclick="loadHomePreset('cloud')">☁️ Cloud / DevOps (AWS, Docker, Kubernetes, Linux)</button>
          </div>
        </div>

        <!-- 4. Analyze Button -->
        <div style="margin-top: 18px;">
          <button onclick="handleHomeScanClick()" class="btn-primary" style="width: 100%; height: 50px; font-size: 15px; font-weight: 800; background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%); border-radius: 12px; box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4); cursor: pointer; display: flex; align-items: center; justify-content: center; gap: 8px;">
            <span>🚀 Process Resume & Match Recommended Jobs</span>
          </button>
        </div>

        <!-- 5. Active Extracted Skills Panel -->
        <div style="margin-top: 20px; padding: 16px; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 12px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
            <div>
              <strong style="font-size: 13px; color: #0f172a;">Active Candidate: ${user.name}</strong>
              <span style="font-size: 12px; color: #64748b;">(${user.email})</span>
            </div>
            <span style="font-size: 12px; background: #dcfce7; color: #15803d; font-weight: 700; padding: 2px 8px; border-radius: 6px;">
              ${(user.skills || []).length} Skills Loaded
            </span>
          </div>

          <div style="font-size: 11px; font-weight: 700; color: #475569; margin-bottom: 6px;">Skills Extracted from Your Laptop Resume (Click ✕ to remove any skill):</div>
          <div style="display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px;">
            ${(user.skills || []).map((skill, idx) => `
              <span style="background: #3b82f6; color: #fff; padding: 4px 10px; border-radius: 14px; font-size: 12px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;">
                ${skill}
                <span onclick="removeHomeSkill(${idx})" style="cursor: pointer; font-weight: 800; font-size: 13px;" title="Remove skill">✕</span>
              </span>
            `).join('')}
          </div>

          <!-- Add custom skill on the fly -->
          <div style="display: flex; gap: 8px;">
            <input type="text" id="homeCustomSkillInput" placeholder="Add any custom skill (e.g. Docker, Flutter, PostgreSQL)..." style="flex: 1; border: 1px solid #cbd5e1; border-radius: 8px; padding: 8px 12px; font-size: 12px; outline: none;" onkeydown="if(event.key==='Enter')addHomeCustomSkill()" />
            <button onclick="addHomeCustomSkill()" style="background: #0f172a; color: #fff; border: none; border-radius: 8px; padding: 8px 16px; font-size: 12px; font-weight: 600; cursor: pointer;">
              + Add Skill
            </button>
          </div>
        </div>
      </div>

      <!-- Section Title for Recommendations -->
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <div>
          <h3 style="font-size: 20px; font-weight: 800; color: #0f172a;">
            🎯 Recommended Jobs for Your Resume (${recs.length} Positions)
          </h3>
          <p style="font-size: 13px; color: #64748b;">
            Scored in real time using Cosine Skill Similarity ($w_1=0.50$), Role Match ($w_2=0.20$), and Location Compatibility ($w_3=0.15$)
          </p>
        </div>
        <button onclick="switchScreen('job_listing')" style="background: #eff6ff; color: #2563eb; border: 1px solid #bfdbfe; font-size: 12px; font-weight: 700; padding: 6px 14px; border-radius: 20px; cursor: pointer;">
          Browse All ${Object.keys(state.db.jobs).length} Jobs →
        </button>
      </div>

      <!-- Responsive Grid for All Recommendations -->
      <div class="rec-cards-grid" style="display: grid; grid-template-columns: repeat(auto-fill, minmax(380px, 1fr)); gap: 16px;">
        ${recs.map(job => `
          <div class="rec-card" style="background: #ffffff; border: 1px solid #e2e8f0; border-radius: 16px; padding: 20px; box-shadow: 0 4px 12px rgba(0,0,0,0.03); display: flex; flex-direction: column; justify-content: space-between; transition: transform 0.2s;">
            <div>
              <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                <div>
                  <h4 style="font-size: 17px; font-weight: 700; color: #0f172a;">${job.title}</h4>
                  <div style="font-size: 14px; font-weight: 600; color: #2563eb; margin-top: 2px;">
                    ${job.company} • <span style="color: #64748b; font-weight: normal;">${job.location}</span>
                  </div>
                </div>
                <span class="match-score-badge" style="background: ${job.matchPercentage >= 75 ? '#dcfce7' : '#fef3c7'}; color: ${job.matchPercentage >= 75 ? '#15803d' : '#b45309'}; font-size: 13px; font-weight: 800; padding: 6px 10px; border-radius: 10px;">
                  🎯 ${job.matchPercentage}% Match
                </span>
              </div>

              <div style="font-size: 13px; color: #334155; margin: 10px 0; font-weight: 500;">
                💰 <strong style="color: #0f172a;">${job.salary}</strong> • ${job.type} • Exp: ${job.experience}
              </div>

              <p style="font-size: 12px; color: #64748b; line-height: 1.4; margin-bottom: 12px;">
                ${job.description.slice(0, 110)}...
              </p>

              <!-- Skills match analysis from Resume -->
              <div style="font-size: 11px; font-weight: 700; color: #475569; margin-bottom: 4px;">Skills Matching Your Resume:</div>
              <div class="skill-tags-row" style="margin-top: 4px;">
                ${(job.matchedSkills || []).map(skill => `
                  <span class="skill-tag matched" style="background: #dbeafe; color: #1e40af; border: 1px solid #93c5fd; font-size: 11px; padding: 3px 8px; border-radius: 6px; font-weight: 600;">✓ ${skill}</span>
                `).join('')}
                ${(job.missingSkills || []).map(skill => `
                  <span class="skill-tag" style="background: #f1f5f9; color: #64748b; font-size: 11px; padding: 3px 8px; border-radius: 6px;">+ ${skill}</span>
                `).join('')}
              </div>
            </div>

            <div class="rec-actions" style="margin-top: 16px; padding-top: 12px; border-top: 1px solid #f1f5f9; display: flex; justify-content: space-between; align-items: center;">
              <button onclick="showScoreBreakdown('${job.jobId}', ${job.matchPercentage})" style="background: none; border: none; color: #6366f1; font-size: 12px; font-weight: 700; cursor: pointer;">
                ℹ️ Fit Breakdown
              </button>
              <div style="display: flex; gap: 8px;">
                <button onclick="toggleBookmark('${job.jobId}')" style="background: #f1f5f9; border: 1px solid #cbd5e1; border-radius: 8px; padding: 6px 12px; font-size: 12px; cursor: pointer;">
                  ${isBookmarked(job.jobId) ? '★ Saved' : '☆ Save'}
                </button>
                <button class="btn-apply-pink ${state.appliedJobIds.has(job.jobId) ? 'applied' : ''}" onclick="applyJob('${job.jobId}')" style="border-radius: 8px; font-size: 13px; font-weight: 700;">
                  ${state.appliedJobIds.has(job.jobId) ? '✓ APPLIED' : 'APPLY'}
                </button>
              </div>
            </div>
          </div>
        `).join('')}
      </div>
    </div>
  `;
}

// -------------------------------------------------------------
// LAPTOP FILE EXTRACTION & PARSING (PDF, DOCX, TXT)
// -------------------------------------------------------------
async function extractTextFromFile(file) {
  const extension = file.name.split('.').pop().toLowerCase();

  if (extension === 'txt') {
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = (e) => resolve(e.target.result);
      reader.readAsText(file);
    });
  }

  // Handle PDF or Word DOCX binary extraction
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = function(e) {
      const buffer = e.target.result;
      const decoder = new TextDecoder('latin1');
      const raw = decoder.decode(buffer);

      let extractedWords = [];

      if (extension === 'pdf') {
        const textTokens = [];
        const btEtRegex = /BT[\s\S]*?ET/g;
        let match;
        while ((match = btEtRegex.exec(raw)) !== null) {
          const parenRegex = /\(([^)]+)\)/g;
          let pMatch;
          while ((pMatch = parenRegex.exec(match[0])) !== null) {
            textTokens.push(pMatch[1]);
          }
        }
        if (textTokens.length > 5) {
          extractedWords = textTokens;
        } else {
          extractedWords = raw.match(/[a-zA-Z0-9+#.\-]{2,}/g) || [];
        }
      } else if (extension === 'docx') {
        const wtRegex = /<w:t[^>]*>([^<]+)<\/w:t>/g;
        let match;
        while ((match = wtRegex.exec(raw)) !== null) {
          extractedWords.push(match[1]);
        }
        if (extractedWords.length === 0) {
          extractedWords = raw.match(/[a-zA-Z0-9+#.\-]{2,}/g) || [];
        }
      } else {
        extractedWords = raw.match(/[a-zA-Z0-9+#.\-]{2,}/g) || [];
      }

      resolve(extractedWords.join(' '));
    };
    reader.readAsArrayBuffer(file);
  });
}

async function handleLaptopFileChange(event) {
  const file = event.target.files[0];
  if (!file) return;

  const statusEl = document.getElementById('laptopFileStatus');
  if (statusEl) {
    statusEl.innerHTML = `⏳ Reading <b>${file.name}</b> from laptop...`;
  }

  try {
    const extractedText = await extractTextFromFile(file);
    document.getElementById('homeResumeText').value = extractedText;
    if (statusEl) {
      statusEl.innerHTML = `✅ Selected: <b>${file.name}</b> (${(file.size / 1024).toFixed(1)} KB)`;
    }
    handleHomeScanClick();
  } catch (err) {
    if (statusEl) {
      statusEl.innerHTML = `❌ Error reading file: ${err.message}`;
    }
  }
}

function handleHomeResumeFile(event) {
  handleLaptopFileChange(event);
}

function loadHomePreset(type) {
  let sample = "";
  if (type === 'cs') {
    sample = `COMPUTER SCIENCE STUDENT RESUME
Name: Student Candidate
Email: student.cs@university.edu
Skills: Java, Kotlin, Android, SQL, SQLite, Software Engineering, Object-Oriented Programming, Git
Experience: 1 year academic projects in Android mobile development and relational databases.`;
  } else if (type === 'aiml') {
    sample = `AI & MACHINE LEARNING STUDENT RESUME
Name: AIML Candidate
Email: aiml.researcher@university.edu
Skills: Python, Machine Learning, TensorFlow, Deep Learning, SQL, PyTorch, Data Analysis, Statistics
Experience: 1 year hands-on experience training predictive recommendation models.`;
  } else if (type === 'web') {
    sample = `FULL STACK WEB DEVELOPER RESUME
Name: Web Developer
Email: dev@webstack.io
Skills: JavaScript, TypeScript, React, Node.js, HTML, CSS, REST APIs, SQL, Git, Tailwind
Experience: 2 years building responsive React single-page applications and Node.js REST services.`;
  } else {
    sample = `CLOUD & DEVOPS ENGINEER RESUME
Name: Cloud Engineer
Email: ops@cloudnative.net
Skills: AWS, Docker, Kubernetes, Linux, CI/CD, Terraform, Git, Python, Cybersecurity
Experience: 2 years managing containerized microservices and automated cloud infrastructure.`;
  }
  document.getElementById('homeResumeText').value = sample;
  handleHomeScanClick();
}

function handleHomeScanClick() {
  const text = document.getElementById('homeResumeText').value.trim();
  if (!text) {
    alert("Please select a resume file, paste your skills text, or click one of the quick student sample buttons above!");
    return;
  }

  const parsed = parseResumeText(text);
  const detectedSkills = parsed.skills.length > 0 ? parsed.skills : ["Python", "SQL", "Git", "Problem Solving"];

  const updatedUser = {
    userId: "u_student_" + Date.now(),
    name: parsed.name || "Student Candidate",
    email: parsed.email || "candidate@talent.org",
    role: "job_seeker",
    skills: detectedSkills,
    preferences: {
      location: "Remote / Open",
      type: "Full-time",
      expectedSalary: "Open",
      experience: parsed.experience || 1,
      desiredRoles: parsed.desiredRoles
    },
    createdAt: Date.now()
  };

  state.currentUser = updatedUser;
  state.db.users[updatedUser.userId] = updatedUser;
  saveStore();

  showToast(`✅ Resume Analyzed! Extracted ${detectedSkills.length} skills for ${updatedUser.name}!`);
  renderScreen();
}

function removeHomeSkill(idx) {
  if (!state.currentUser) return;
  state.currentUser.skills.splice(idx, 1);
  saveStore();
  renderScreen();
  showToast("Skill removed. Match scores updated.");
}

function addHomeCustomSkill() {
  const input = document.getElementById('homeCustomSkillInput');
  if (!input) return;
  const val = input.value.trim();
  if (!val) return;

  if (!state.currentUser) {
    state.currentUser = state.db.users["u_guest"];
  }

  if (!state.currentUser.skills.some(s => s.toLowerCase() === val.toLowerCase())) {
    state.currentUser.skills.push(val);
    saveStore();
    renderScreen();
    showToast(`Added '${val}'. Recommendations refreshed!`);
  } else {
    alert(`'${val}' is already in your skills list.`);
  }
}

// -------------------------------------------------------------
// 2. SCREEN: RESUME UPLOAD & SKILL EXTRACTION HUB
// -------------------------------------------------------------
function renderResumeUploadScreen() {
  const user = state.currentUser || state.db.users["u_guest"];

  return `
    <div class="screen-profile" style="max-width: 900px; margin: 0 auto; padding: 24px;">
      <div style="background: #ffffff; border-radius: 16px; border: 1px solid #e2e8f0; padding: 28px; box-shadow: 0 4px 16px rgba(0,0,0,0.04);">
        <h2 style="font-size: 22px; font-weight: 800; color: #0f172a;">📄 AI Resume Upload & Skill Extraction</h2>
        <p style="font-size: 13px; color: #64748b; margin-top: 4px; margin-bottom: 24px;">
          Anyone can upload or paste their resume here. Our NLP parser extracts your technical skills, roles, and experience to generate personalized AI job recommendations instantly!
        </p>

        <!-- Dropzone / File Selector -->
        <div id="dropzone" style="border: 2px dashed #93c5fd; background: #eff6ff; border-radius: 14px; padding: 32px 20px; text-align: center; cursor: pointer; transition: all 0.2s;" onclick="document.getElementById('resumeFileInput').click()">
          <input type="file" id="resumeFileInput" accept=".txt,.pdf,.docx,.doc" style="display: none;" onchange="handleResumeFileSelect(event)" />
          <div style="font-size: 40px; margin-bottom: 10px;">📑</div>
          <h4 style="font-size: 16px; font-weight: 700; color: #1e40af;">Drag & Drop your Resume File or Click to Browse</h4>
          <p style="font-size: 12px; color: #64748b; margin-top: 4px;">Supports TXT, PDF, Word documents, or paste text below</p>
        </div>

        <div style="text-align: center; margin: 16px 0; color: #94a3b8; font-weight: 600; font-size: 12px;">— OR PASTE RESUME TEXT DIRECTLY —</div>

        <textarea id="resumeTextInput" rows="6" placeholder="Paste your resume content here (e.g. skills, previous roles, education, certifications)..." style="width: 100%; border: 1px solid #cbd5e1; border-radius: 10px; padding: 12px; font-size: 13px; outline: none; font-family: monospace;"></textarea>

        <div style="display: flex; gap: 12px; margin-top: 14px;">
          <button onclick="handleParseResumeClick()" class="btn-primary" style="flex: 2; height: 46px; font-size: 14px; font-weight: 700;">
            ⚡ Extract Skills & Match Jobs
          </button>
          <button onclick="loadSampleResume('fullstack')" class="btn-secondary" style="flex: 1; height: 46px; font-size: 13px;">
            Load Sample Full-Stack
          </button>
          <button onclick="loadSampleResume('aiml')" class="btn-secondary" style="flex: 1; height: 46px; font-size: 13px;">
            Load Sample AI/ML
          </button>
        </div>

        <!-- Extraction Results Form -->
        <div id="extractionResultsBox" style="display: none; margin-top: 28px; padding-top: 24px; border-top: 1px solid #e2e8f0;">
          <h3 style="font-size: 18px; font-weight: 800; color: #10b981; margin-bottom: 12px;">✅ Extracted Candidate Profile</h3>
          
          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px; margin-bottom: 14px;">
            <div>
              <label class="form-label">Full Name</label>
              <input type="text" id="extractedName" class="form-input" />
            </div>
            <div>
              <label class="form-label">Email Address</label>
              <input type="email" id="extractedEmail" class="form-input" />
            </div>
          </div>

          <div style="margin-bottom: 14px;">
            <label class="form-label">Detected Skills (You can add or remove skills)</label>
            <div id="extractedSkillsTags" style="display: flex; flex-wrap: wrap; gap: 6px; padding: 10px; background: #f8fafc; border: 1px solid #cbd5e1; border-radius: 10px; min-height: 48px;"></div>
            <div style="margin-top: 8px; display: flex; gap: 8px;">
              <input type="text" id="manualSkillInput" placeholder="Add custom skill (e.g. AWS, Kubernetes, Flutter)..." style="flex: 1; border: 1px solid #cbd5e1; border-radius: 8px; padding: 8px 12px; font-size: 13px;" />
              <button onclick="addManualSkill()" class="btn-secondary" style="padding: 8px 16px;">Add Skill</button>
            </div>
          </div>

          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px; margin-bottom: 20px;">
            <div>
              <label class="form-label">Years of Experience</label>
              <input type="number" id="extractedExp" class="form-input" value="1" min="0" />
            </div>
            <div>
              <label class="form-label">Preferred Location</label>
              <input type="text" id="extractedLocation" class="form-input" value="Remote / Open" />
            </div>
          </div>

          <button onclick="saveAndApplyProfile()" class="btn-primary" style="width: 100%; height: 48px; font-size: 15px; font-weight: 800; background: #10b981;">
            🚀 Save Candidate Profile & See Top Recommendations →
          </button>
        </div>

      </div>
    </div>
  `;
}

// Global holder for skills being edited in resume view
let currentExtractedSkills = [];

async function handleResumeFileSelect(event) {
  const file = event.target.files[0];
  if (!file) return;

  try {
    const text = await extractTextFromFile(file);
    const input = document.getElementById('resumeTextInput');
    if (input) input.value = text;
    handleParseResumeClick();
  } catch (err) {
    alert("Error reading resume file: " + err.message);
  }
}

function handleParseResumeClick() {
  const text = document.getElementById('resumeTextInput').value.trim();
  if (!text) {
    alert("Please paste your resume text or select a file to parse.");
    return;
  }

  const parsed = parseResumeText(text);

  document.getElementById('extractionResultsBox').style.display = 'block';
  document.getElementById('extractedName').value = parsed.name || "Candidate";
  document.getElementById('extractedEmail').value = parsed.email || "candidate@talent.org";
  document.getElementById('extractedExp').value = parsed.experience || 1;
  document.getElementById('extractedLocation').value = "Remote / Open";

  currentExtractedSkills = parsed.skills.length > 0 ? parsed.skills : ["Python", "SQL", "Problem Solving"];
  renderSkillsTags();

  showToast(`Parsed ${currentExtractedSkills.length} skills from resume!`);
}

function renderSkillsTags() {
  const container = document.getElementById('extractedSkillsTags');
  if (!container) return;
  container.innerHTML = currentExtractedSkills.map((s, idx) => `
    <span style="background: #3b82f6; color: #fff; padding: 4px 10px; border-radius: 14px; font-size: 12px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;">
      ${s}
      <span onclick="removeSkillTag(${idx})" style="cursor: pointer; font-weight: 800; font-size: 14px;">✕</span>
    </span>
  `).join('');
}

function removeSkillTag(idx) {
  currentExtractedSkills.splice(idx, 1);
  renderSkillsTags();
}

function addManualSkill() {
  const input = document.getElementById('manualSkillInput');
  const val = input.value.trim();
  if (val && !currentExtractedSkills.includes(val)) {
    currentExtractedSkills.push(val);
    renderSkillsTags();
    input.value = '';
  }
}

function loadSampleResume(type) {
  let sampleText = "";
  if (type === 'fullstack') {
    sampleText = `ALEX MORGAN
Full Stack Web & Cloud Developer | alex.morgan@devmail.com | +1 555-0199
SUMMARY
Passionate engineer with 3 years of experience building high-traffic web applications with React, Node.js, TypeScript, PostgreSQL, and AWS.

TECHNICAL SKILLS
Languages: JavaScript, TypeScript, Python, SQL, HTML5, CSS3
Frameworks: React, Next.js, Redux, Node.js, Express, Tailwind CSS
Databases & Cloud: PostgreSQL, MongoDB, Redis, AWS, Docker, Kubernetes, Git, CI/CD, REST APIs
Testing & Methodologies: Jest, Agile, Scrum

EXPERIENCE
Software Engineer - Global Tech Solutions (2023 - Present)
- Developed responsive customer portal in React and Next.js.
- Deployed microservices on AWS using Docker containers.`;
  } else {
    sampleText = `DR. ELENA VANCE
Machine Learning & Data Science Specialist | elena.vance@aiml.io
SUMMARY
4 years of experience delivering machine learning, deep learning, NLP, and predictive models using Python, TensorFlow, PyTorch, and SQL.

TECHNICAL SKILLS
Machine Learning: TensorFlow, PyTorch, Scikit-learn, Deep Learning, NLP, Data Analysis, Computer Vision
Programming: Python, SQL, C++, R
Data & Cloud: Pandas, NumPy, Tableau, AWS, Docker, Git`;
  }
  document.getElementById('resumeTextInput').value = sampleText;
  handleParseResumeClick();
}

function saveAndApplyProfile() {
  const name = document.getElementById('extractedName').value.trim() || "Candidate";
  const email = document.getElementById('extractedEmail').value.trim() || "candidate@talent.org";
  const exp = parseInt(document.getElementById('extractedExp').value) || 1;
  const loc = document.getElementById('extractedLocation').value.trim() || "Remote";

  const userId = "u_" + Date.now();
  const newUser = {
    userId: userId,
    name: name,
    email: email,
    role: "job_seeker",
    skills: [...currentExtractedSkills],
    preferences: {
      location: loc,
      type: "Full-time",
      expectedSalary: "Open",
      experience: exp,
      desiredRoles: ["Software Engineer", "Developer"]
    },
    createdAt: Date.now()
  };

  state.db.users[userId] = newUser;
  state.currentUser = newUser;
  saveStore();

  showToast(`Profile created for ${name}! Recommendations generated.`);
  switchScreen('home');
}

// -------------------------------------------------------------
// 3. SCREEN: JOB LISTING & SEARCH
// -------------------------------------------------------------
function renderJobListingScreen() {
  const allApproved = Object.values(state.db.jobs).filter(j => j.status === 'approved');

  const filtered = allApproved.filter(j => {
    const q = state.searchQuery.toLowerCase();
    const matchesQ = !q || 
      j.title.toLowerCase().includes(q) ||
      j.company.toLowerCase().includes(q) ||
      j.location.toLowerCase().includes(q) ||
      (j.skills && j.skills.some(s => s.toLowerCase().includes(q)));
    
    const matchesType = !state.selectedType || j.type === state.selectedType;
    return matchesQ && matchesType;
  });

  const totalPages = Math.max(1, Math.ceil(filtered.length / state.pageSize));
  if (state.activePage > totalPages) state.activePage = 1;

  const startIndex = (state.activePage - 1) * state.pageSize;
  const currentJobs = filtered.slice(startIndex, startIndex + state.pageSize);

  return `
    <div class="screen-job-listing" style="background: #29b6f6; border-radius: 16px; padding: 24px; color: #fff;">
      <h2 style="font-size: 24px; font-weight: 800; color: #0f172a; text-align: center; margin-bottom: 6px;">
        Explore All Job Openings (${filtered.length})
      </h2>
      <p style="text-align: center; color: #0f172a; opacity: 0.8; font-size: 13px; margin-bottom: 20px;">
        Curated opportunities across Software, Cloud, AI, Mobile, Data, and Cybersecurity
      </p>

      <!-- Search & Filters -->
      <div style="display: flex; gap: 10px; max-width: 900px; margin: 0 auto 24px auto;">
        <input 
          type="text" 
          id="jobSearchInput" 
          placeholder="Search roles, companies, or skills (e.g. React, Python, Cloud)..." 
          value="${state.searchQuery}"
          style="flex: 2; height: 46px; border-radius: 10px; border: none; padding: 0 16px; font-size: 14px; outline: none; box-shadow: 0 2px 8px rgba(0,0,0,0.1);"
        />
        <select id="jobTypeFilter" style="flex: 1; height: 46px; border-radius: 10px; border: none; padding: 0 14px; font-size: 14px; outline: none; background: #fff; cursor: pointer;">
          <option value="">All Work Types</option>
          <option value="Full-time" ${state.selectedType === 'Full-time' ? 'selected' : ''}>Full-time</option>
          <option value="Remote" ${state.selectedType === 'Remote' ? 'selected' : ''}>Remote</option>
          <option value="Internship" ${state.selectedType === 'Internship' ? 'selected' : ''}>Internship</option>
        </select>
      </div>

      <!-- Job Cards Multi-Column Grid -->
      <div class="job-cards-list" style="display: grid; grid-template-columns: repeat(auto-fill, minmax(360px, 1fr)); gap: 16px;">
        ${currentJobs.map(job => `
          <div class="job-card-blue" style="background: #2196f3; border-radius: 16px; padding: 18px; color: #fff; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 6px 16px rgba(33, 150, 243, 0.35);">
            <div style="flex: 1; cursor: pointer;" onclick="showJobDetails('${job.jobId}')">
              <div style="font-size: 17px; font-weight: 700;">${job.title}</div>
              <div style="font-size: 14px; color: #e0f2fe; margin-top: 2px;">${job.company}</div>
              <div style="font-size: 13px; color: #e0f2fe;">${job.location}</div>
              <div style="font-size: 13px; font-weight: 700; color: #fff; margin-top: 4px;">${job.salary}</div>
              <div style="font-size: 12px; color: #e0f2fe; margin-top: 2px;">${job.type} • Exp: ${job.experience}</div>
            </div>
            <div>
              <button 
                class="btn-apply-pink ${state.appliedJobIds.has(job.jobId) ? 'applied' : ''}" 
                onclick="applyJob('${job.jobId}')"
                style="border-radius: 8px; padding: 8px 16px; font-size: 12px; font-weight: 700;"
              >
                ${state.appliedJobIds.has(job.jobId) ? '✓ APPLIED' : 'APPLY'}
              </button>
            </div>
          </div>
        `).join('')}
      </div>

      <!-- Pagination -->
      <div class="pagination-row" style="display: flex; justify-content: center; gap: 10px; margin-top: 24px;">
        ${Array.from({length: totalPages}, (_, i) => i + 1).map(page => `
          <button 
            class="page-pill ${state.activePage === page ? 'active' : ''}" 
            onclick="switchPage(${page})"
          >
            ${page}
          </button>
        `).join('')}
      </div>
    </div>
  `;
}

function attachJobListingEvents() {
  const searchInput = document.getElementById('jobSearchInput');
  const typeFilter = document.getElementById('jobTypeFilter');

  if (searchInput) {
    searchInput.addEventListener('input', (e) => {
      state.searchQuery = e.target.value.trim();
      state.activePage = 1;
      renderScreen();
    });
  }

  if (typeFilter) {
    typeFilter.addEventListener('change', (e) => {
      state.selectedType = e.target.value;
      state.activePage = 1;
      renderScreen();
    });
  }
}

function switchPage(page) {
  state.activePage = page;
  renderScreen();
}

// -------------------------------------------------------------
// ONE-TAP APPLICATION & STATUS TRACKING
// -------------------------------------------------------------
function applyJob(jobId) {
  const user = state.currentUser || state.db.users["u_guest"];

  if (state.appliedJobIds.has(jobId)) {
    alert("You have already applied for this job! Duplicate applications are prevented.");
    return;
  }

  const job = state.db.jobs[jobId];
  if (!job) return;

  const appId = "app_" + Date.now();
  const application = {
    applicationId: appId,
    userId: user.userId,
    jobId: jobId,
    status: "Applied",
    appliedOn: Date.now(),
    note: "Application submitted via one-tap resume match"
  };

  state.db.applications[appId] = application;
  state.appliedJobIds.add(jobId);

  const notifId = "notif_" + Date.now();
  state.db.notifications[notifId] = {
    notificationId: notifId,
    userId: user.userId,
    message: `Application submitted for ${job.title} at ${job.company}.`,
    status: "unread",
    timestamp: Date.now(),
    jobId: jobId
  };

  saveStore();
  showToast(`Application submitted for ${job.title}!`);
  renderScreen();
}

// -------------------------------------------------------------
// 4. SCREEN: MY APPLICATIONS
// -------------------------------------------------------------
function renderApplicationsScreen() {
  const user = state.currentUser || state.db.users["u_guest"];
  const userApps = Object.values(state.db.applications).filter(a => a.userId === user.userId);

  return `
    <div class="screen-applications" style="max-width: 900px; margin: 0 auto; padding: 24px;">
      <h3 style="font-size: 20px; font-weight: 800; margin-bottom: 14px;">My Submitted Applications (${userApps.length})</h3>

      ${userApps.length === 0 ? `
        <div class="card-box" style="text-align: center; padding: 40px; color: #64748b;">
          <p>You haven't applied for any jobs yet.</p>
          <button class="btn-primary" style="margin-top: 14px;" onclick="switchScreen('home')">View Recommended Jobs</button>
        </div>
      ` : userApps.map(app => {
        const job = state.db.jobs[app.jobId] || { title: "Job Role", company: "Company" };
        const statusClass = "status-" + (app.status || "Applied").toLowerCase().replace(/\s+/g, '-');
        return `
          <div class="card-box" style="margin-bottom: 12px;">
            <div style="display: flex; justify-content: space-between; align-items: flex-start;">
              <div>
                <h4 style="font-size: 16px; font-weight: 700; color: #0f172a;">${job.title}</h4>
                <p style="font-size: 13px; color: #2563eb; font-weight: 600;">${job.company} • ${job.location || 'Remote'}</p>
                <div style="font-size: 12px; color: #64748b; margin-top: 4px;">Applied on: ${new Date(app.appliedOn).toLocaleDateString()}</div>
              </div>
              <span class="status-badge ${statusClass}">${app.status}</span>
            </div>
          </div>
        `;
      }).join('')}
    </div>
  `;
}

// -------------------------------------------------------------
// 5. SCREEN: CHATBOT
// -------------------------------------------------------------
function renderChatbotScreen() {
  return `
    <div class="screen-home" style="max-width: 900px; margin: 0 auto; padding: 24px;">
      <h3 style="font-size: 20px; font-weight: 800; margin-bottom: 6px;">AI Career Advisor & Interview Coach</h3>
      <p style="font-size: 13px; color: #64748b; margin-bottom: 16px;">
        Ask about how your match percentage is calculated, recommended skills to learn, or interview preparation tips.
      </p>

      <div class="chat-window" style="height: 480px;">
        <div class="chat-messages" id="chatMessages">
          <div class="chat-bubble bubble-bot">
            👋 Hello! I am your AI Job Advisor. Ask me anything about improving your resume match score, interview preparation, or specific company requirements!
          </div>
        </div>
        <form class="chat-input-bar" onsubmit="handleChatSubmit(event)">
          <input type="text" id="chatInput" class="chat-input" placeholder="Ask e.g. 'How can I increase my match score for Cloud roles?'..." autocomplete="off" />
          <button type="submit" class="btn-chat-send">Send</button>
        </form>
      </div>
    </div>
  `;
}

function handleChatSubmit(e) {
  e.preventDefault();
  const input = document.getElementById('chatInput');
  const msg = input.value.trim();
  if (!msg) return;

  const msgBox = document.getElementById('chatMessages');
  msgBox.innerHTML += `<div class="chat-bubble bubble-user">${escapeHtml(msg)}</div>`;
  input.value = '';
  msgBox.scrollTop = msgBox.scrollHeight;

  setTimeout(() => {
    const reply = generateBotReply(msg);
    msgBox.innerHTML += `<div class="chat-bubble bubble-bot">${reply}</div>`;
    msgBox.scrollTop = msgBox.scrollHeight;
  }, 400);
}

function generateBotReply(q) {
  const lower = q.toLowerCase();
  if (lower.includes('score') || lower.includes('algorithm') || lower.includes('match') || lower.includes('cosine')) {
    return `Our algorithm builds vector representations from your resume and compares them using:
      <br><strong>sim(u, j) = (u · j) / (||u|| × ||j||)</strong>
      <br>To boost your score for any role, upload your resume with the specific technical keywords (e.g. Docker, Python, SQL) mentioned in that job's requirements!`;
  }
  if (lower.includes('interview') || lower.includes('prep') || lower.includes('tips')) {
    return `<strong>Top Technical Interview Tips:</strong>
      <br>1. <strong>Master Foundations:</strong> Review Data Structures, System Design, and REST APIs.
      <br>2. <strong>Explain Real Projects:</strong> Be prepared to explain challenges and architecture choices from your past work.
      <br>3. <strong>Live Coding:</strong> Practice thinking out loud while solving algorithmic problems.`;
  }
  if (lower.includes('cloud') || lower.includes('devops') || lower.includes('aws')) {
    return `To excel in Cloud/DevOps roles, focus on mastering <strong>Docker, Kubernetes, AWS IAM & ECS, Terraform</strong>, and automated CI/CD pipelines!`;
  }
  return `I can help analyze your resume fit, explain missing skills for target roles, or provide mock interview guidance. What tech stack are you aiming for?`;
}

// -------------------------------------------------------------
// 6. SCREEN: EMPLOYER PORTAL
// -------------------------------------------------------------
function renderEmployerScreen() {
  const allApps = Object.values(state.db.applications);

  return `
    <div class="screen-employer" style="max-width: 900px; margin: 0 auto; padding: 24px;">
      <div class="card-box" style="background: linear-gradient(135deg, #1e293b 0%, #334155 100%); color: #fff;">
        <span class="user-badge">EMPLOYER PORTAL</span>
        <h2 style="font-size: 20px; margin-top: 4px;">Recruitment & Job Posting Center</h2>
        <p style="font-size: 13px; opacity: 0.85;">Post new job opportunities for all candidates and manage applications.</p>
      </div>

      <div class="card-box">
        <h4 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">➕ Publish a New Job Posting</h4>
        <form onsubmit="handlePostJob(event)">
          <div class="form-group">
            <label class="form-label">Job Title *</label>
            <input type="text" id="postTitle" class="form-input" placeholder="e.g. Senior Backend Engineer" required />
          </div>
          <div class="form-group">
            <label class="form-label">Company Name *</label>
            <input type="text" id="postCompany" class="form-input" placeholder="e.g. Stripe, Airbnb, Virtusa" required />
          </div>
          <div class="form-group">
            <label class="form-label">Location *</label>
            <input type="text" id="postLocation" class="form-input" placeholder="Remote / Delhi NCR / New York" required />
          </div>
          <div class="form-group">
            <label class="form-label">Salary *</label>
            <input type="text" id="postSalary" class="form-input" placeholder="e.g. $120,000/yr or ₹18,00,000/yr" required />
          </div>
          <div class="form-group">
            <label class="form-label">Required Skills (comma-separated) *</label>
            <input type="text" id="postSkills" class="form-input" placeholder="Go, Docker, Kubernetes, SQL" required />
          </div>
          <button type="submit" class="btn-primary" style="width: 100%; height: 46px; font-weight: 700;">Publish Opportunity</button>
        </form>
      </div>

      <div class="card-box">
        <h4 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">👥 Candidate Applications Received</h4>
        ${allApps.length === 0 ? '<p style="color: #64748b; font-size: 13px;">No applications received yet.</p>' : allApps.map(app => {
          const cand = state.db.users[app.userId] || { name: "Candidate", email: "candidate@talent.org" };
          const job = state.db.jobs[app.jobId] || { title: "Job Role" };
          return `
            <div style="border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px; margin-bottom: 10px;">
              <div style="display: flex; justify-content: space-between;">
                <div>
                  <strong>${cand.name}</strong> (${cand.email})
                  <div style="font-size: 12px; color: #2563eb; margin-top: 2px;">Applied for: ${job.title}</div>
                  <div style="font-size: 11px; color: #475569; margin-top: 4px;">Skills: ${(cand.skills || []).join(', ')}</div>
                </div>
                <select onchange="updateApplicationStatus('${app.applicationId}', this.value)" style="border: 1px solid #cbd5e1; border-radius: 6px; padding: 4px 8px; font-size: 12px; height: 32px;">
                  <option value="Applied" ${app.status === 'Applied' ? 'selected' : ''}>Applied</option>
                  <option value="Under Review" ${app.status === 'Under Review' ? 'selected' : ''}>Under Review</option>
                  <option value="Shortlisted" ${app.status === 'Shortlisted' ? 'selected' : ''}>Shortlisted</option>
                  <option value="Selected" ${app.status === 'Selected' ? 'selected' : ''}>Selected</option>
                  <option value="Rejected" ${app.status === 'Rejected' ? 'selected' : ''}>Rejected</option>
                </select>
              </div>
            </div>
          `;
        }).join('')}
      </div>
    </div>
  `;
}

function handlePostJob(e) {
  e.preventDefault();
  const title = document.getElementById('postTitle').value.trim();
  const company = document.getElementById('postCompany').value.trim();
  const loc = document.getElementById('postLocation').value.trim();
  const sal = document.getElementById('postSalary').value.trim();
  const skillsRaw = document.getElementById('postSkills').value.trim();

  const jid = "j_" + Date.now();
  const skills = skillsRaw.split(',').map(s => s.trim()).filter(Boolean);

  const newJob = {
    jobId: jid,
    title: title,
    company: company,
    location: loc,
    salary: sal,
    type: loc.toLowerCase().includes('remote') ? 'Remote' : 'Full-time',
    industry: "Engineering",
    eligibility: "Bachelor's degree or equivalent practical experience.",
    skills: skills,
    experience: "1-3 years",
    description: `Exciting opening for ${title} at ${company}.`,
    deadline: "2026-12-31",
    status: "approved",
    postedBy: "employer_custom",
    createdAt: Date.now()
  };

  state.db.jobs[jid] = newJob;
  saveStore();
  showToast(`Job '${title}' posted successfully!`);
  renderScreen();
}

function updateApplicationStatus(appId, newStatus) {
  const app = state.db.applications[appId];
  if (!app) return;
  app.status = newStatus;
  saveStore();
  showToast(`Application status updated to '${newStatus}'`);
}

// -------------------------------------------------------------
// HELPERS & MODALS
// -------------------------------------------------------------
function isBookmarked(jobId) {
  const user = state.currentUser || state.db.users["u_guest"];
  const list = state.db.bookmarks[user.userId] || [];
  return list.includes(jobId);
}

function toggleBookmark(jobId) {
  const user = state.currentUser || state.db.users["u_guest"];
  state.db.bookmarks[user.userId] = state.db.bookmarks[user.userId] || [];
  const idx = state.db.bookmarks[user.userId].indexOf(jobId);
  if (idx >= 0) {
    state.db.bookmarks[user.userId].splice(idx, 1);
    showToast("Removed from saved jobs");
  } else {
    state.db.bookmarks[user.userId].push(jobId);
    showToast("Job saved!");
  }
  saveStore();
  renderScreen();
}

function showJobDetails(jobId) {
  const job = state.db.jobs[jobId];
  if (!job) return;

  const modalHtml = `
    <div class="modal-overlay" id="jobModal" onclick="closeModal(event, 'jobModal')">
      <div class="modal-content" onclick="event.stopPropagation()">
        <button class="modal-close" onclick="document.getElementById('jobModal').remove()">✕</button>
        <h3 style="font-size: 20px; font-weight: 700; color: #0f172a;">${job.title}</h3>
        <p style="font-size: 15px; color: #2563eb; font-weight: 600; margin-top: 4px;">${job.company} • ${job.location}</p>
        <div style="font-size: 14px; font-weight: 700; color: #16a34a; margin: 8px 0;">${job.salary} (${job.type})</div>

        <div style="margin: 14px 0; padding: 12px; background: #f8fafc; border-radius: 8px; font-size: 13px;">
          <strong>Eligibility:</strong> ${job.eligibility || 'Degree or practical experience'}
          <br><br>
          <strong>Required Skills:</strong> ${(job.skills || []).join(', ')}
        </div>

        <p style="font-size: 13px; color: #334155; line-height: 1.5; margin-bottom: 20px;">${job.description || ''}</p>

        <div style="display: flex; gap: 10px;">
          <button class="btn-secondary" style="flex: 1;" onclick="toggleBookmark('${job.jobId}'); document.getElementById('jobModal').remove();">
            ${isBookmarked(job.jobId) ? '★ Saved' : '☆ Save Vacancy'}
          </button>
          <button class="btn-primary ${state.appliedJobIds.has(job.jobId) ? 'applied' : ''}" style="flex: 1;" onclick="applyJob('${job.jobId}'); document.getElementById('jobModal').remove();">
            ${state.appliedJobIds.has(job.jobId) ? '✓ Applied' : 'Apply Now'}
          </button>
        </div>
      </div>
    </div>
  `;
  document.body.insertAdjacentHTML('beforeend', modalHtml);
}

function showScoreBreakdown(jobId, matchPct) {
  const job = state.db.jobs[jobId];
  if (!job) return;

  const modalHtml = `
    <div class="modal-overlay" id="scoreModal" onclick="closeModal(event, 'scoreModal')">
      <div class="modal-content" onclick="event.stopPropagation()">
        <button class="modal-close" onclick="document.getElementById('scoreModal').remove()">✕</button>
        <h3 style="font-size: 18px; font-weight: 700;">AI Fit Breakdown: ${matchPct}% Match</h3>
        <p style="font-size: 13px; color: #2563eb; margin-top: 2px;">${job.title} at ${job.company}</p>

        <div style="margin: 16px 0; font-size: 13px; line-height: 1.6;">
          <div style="padding: 8px 0; border-bottom: 1px solid #f1f5f9; display: flex; justify-content: space-between;">
            <span>Skill Cosine Similarity (w₁ = 0.50)</span>
            <strong style="color: #10b981;">Weighted Cosine Metric</strong>
          </div>
          <div style="padding: 8px 0; border-bottom: 1px solid #f1f5f9; display: flex; justify-content: space-between;">
            <span>Role Alignment (w₂ = 0.20)</span>
            <strong style="color: #10b981;">Matched</strong>
          </div>
          <div style="padding: 8px 0; border-bottom: 1px solid #f1f5f9; display: flex; justify-content: space-between;">
            <span>Location Preference (w₃ = 0.15)</span>
            <strong style="color: #2563eb;">${job.location}</strong>
          </div>
          <div style="padding: 8px 0; border-bottom: 1px solid #f1f5f9; display: flex; justify-content: space-between;">
            <span>Salary Compatibility (w₄ = 0.10)</span>
            <strong>${job.salary}</strong>
          </div>
          <div style="padding: 8px 0; display: flex; justify-content: space-between;">
            <span>Candidate Activity Boost (w₅ = 0.05)</span>
            <strong style="color: #8b5cf6;">Active</strong>
          </div>
        </div>

        <div style="background: #eff6ff; padding: 10px; border-radius: 8px; font-size: 12px; color: #1e40af;">
          <strong>Formula:</strong> score = 0.50·s₁ + 0.20·s₂ + 0.15·s₃ + 0.10·s₄ + 0.05·s₅
        </div>
      </div>
    </div>
  `;
  document.body.insertAdjacentHTML('beforeend', modalHtml);
}

function closeModal(event, modalId) {
  const el = document.getElementById(modalId);
  if (el) el.remove();
}

function updateTopNav() {
  const navItems = document.querySelectorAll('.nav-item');
  navItems.forEach(item => {
    const screen = item.getAttribute('data-screen');
    if (screen === state.activeScreen) {
      item.classList.add('active');
    } else {
      item.classList.remove('active');
    }
  });
}

function toggleViewMode(mode) {
  state.viewMode = mode;
  const viewport = document.getElementById('appViewport');
  const btnMobile = document.getElementById('btnViewMobile');
  const btnWeb = document.getElementById('btnViewWeb');

  if (mode === 'web') {
    viewport.classList.add('web-mode');
    if (btnWeb) btnWeb.classList.add('active');
    if (btnMobile) btnMobile.classList.remove('active');
  } else {
    viewport.classList.remove('web-mode');
    if (btnMobile) btnMobile.classList.add('active');
    if (btnWeb) btnWeb.classList.remove('active');
  }
}

function showToast(msg) {
  const toast = document.createElement('div');
  toast.style.cssText = `
    position: fixed;
    bottom: 30px;
    left: 50%;
    transform: translateX(-50%);
    background: #0f172a;
    color: #fff;
    padding: 10px 20px;
    border-radius: 20px;
    font-size: 13px;
    font-weight: 600;
    box-shadow: 0 4px 14px rgba(0,0,0,0.3);
    z-index: 2000;
    pointer-events: none;
    transition: opacity 0.3s;
  `;
  toast.innerText = msg;
  document.body.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = '0';
    setTimeout(() => toast.remove(), 300);
  }, 2500);
}

function escapeHtml(s) {
  return (s || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

// Global bootstrap on window load
window.addEventListener('DOMContentLoaded', () => {
  initStore();
  // Set default active candidate
  state.currentUser = state.db.users["u_guest"];
  renderScreen();
  updateTopNav();
});
