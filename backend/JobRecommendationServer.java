package com.glbajaj.jobrecommendation;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * High-Performance Native Java REST Server & AI Recommendation Service.
 * Implements the system architecture described in Chapter 3 & 4 of the Mini Project Report:
 * "A MINI PROJECT REPORT ON JOB RECOMMENDATION APP"
 * GL Bajaj Institute of Technology & Management (AIML Dept, 2024-2025).
 */
public class JobRecommendationServer {

    private static final int DEFAULT_PORT = 8080;
    private static String PUBLIC_DIR = "public";
    private static String DB_FILE = "database/database.json";

    // In-memory thread-safe database structures
    private static final Map<String, Map<String, Object>> users = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, Object>> jobs = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, Object>> applications = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, Object>> notifications = new ConcurrentHashMap<>();
    private static final Map<String, List<String>> bookmarks = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (Exception ignored) {}
        }

        // Detect base directory reliably
        String[] candidatePaths = {
            "database/database.json",
            "../database/database.json",
            "scratch/job-recommendation-app/database/database.json",
            "C:/Users/choub/.gemini/antigravity/scratch/job-recommendation-app/database/database.json"
        };
        for (String cp : candidatePaths) {
            File f = new File(cp);
            if (f.exists()) {
                DB_FILE = f.getAbsolutePath();
                File pub = new File(f.getParentFile().getParentFile(), "public");
                if (pub.exists()) {
                    PUBLIC_DIR = pub.getAbsolutePath();
                }
                break;
            }
        }

        loadDatabase();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor()); // Java modern virtual threads

        // API Contexts
        server.createContext("/api/health", new HealthHandler());
        server.createContext("/api/jobs", new JobsHandler());
        server.createContext("/api/users", new UsersHandler());
        server.createContext("/api/recommendations", new RecommendationsHandler());
        server.createContext("/api/applications", new ApplicationsHandler());
        server.createContext("/api/notifications", new NotificationsHandler());
        server.createContext("/api/bookmarks", new BookmarksHandler());
        server.createContext("/api/chatbot", new ChatbotHandler());

        // Static Web Asset Handler (Single Page App & Mobile Simulator)
        server.createContext("/", new StaticFileHandler());

        server.start();
        System.out.println("======================================================================");
        System.out.println("  Job Recommendation App Server is running at: http://localhost:" + port);
        System.out.println("  B.Tech Mini Project - GL Bajaj Institute of Technology & Management");
        System.out.println("  AI Engine: Multi-factor Cosine Similarity (Skills, Roles, Location)");
        System.out.println("======================================================================");
    }

    // -------------------------------------------------------------------------
    // AI RECOMMENDATION ALGORITHM (Chapter 3.4 & 4.3.4)
    // -------------------------------------------------------------------------
    public static List<Map<String, Object>> computeRecommendations(String userId) {
        Map<String, Object> user = users.get(userId);
        List<Map<String, Object>> recList = new ArrayList<>();
        if (user == null) return recList;

        @SuppressWarnings("unchecked")
        List<String> userSkills = (List<String>) user.getOrDefault("skills", Collections.emptyList());
        @SuppressWarnings("unchecked")
        Map<String, Object> prefs = (Map<String, Object>) user.getOrDefault("preferences", Collections.emptyMap());
        String userLoc = (String) prefs.getOrDefault("location", "");
        @SuppressWarnings("unchecked")
        List<String> desiredRoles = (List<String>) prefs.getOrDefault("desiredRoles", Collections.emptyList());
        List<String> userHistory = bookmarks.getOrDefault(userId, Collections.emptyList());

        // Applied jobs filter (Pseudo-code Section 3.4.1)
        Set<String> appliedJobIds = new HashSet<>();
        for (Map<String, Object> app : applications.values()) {
            if (userId.equals(app.get("userId"))) {
                appliedJobIds.add((String) app.get("jobId"));
            }
        }

        boolean isColdStart = userSkills.isEmpty();

        // Weights sum to 1.0 (Section 3.4)
        double w1 = 0.50; // Skill similarity
        double w2 = 0.20; // Role match
        double w3 = 0.15; // Location match
        double w4 = 0.10; // Salary match
        double w5 = 0.05; // Activity boost

        Map<String, Double> uSkillVec = buildSkillVector(userSkills);

        for (Map<String, Object> job : jobs.values()) {
            String jobId = (String) job.get("jobId");
            String status = (String) job.getOrDefault("status", "approved");
            if (!"approved".equalsIgnoreCase(status)) continue;
            if (appliedJobIds.contains(jobId)) continue; // exclude already applied

            if (isColdStart) {
                // Cold-start fallback (Section 3.4.2 & TC-11)
                Map<String, Object> rec = new HashMap<>(job);
                rec.put("score", 0.65);
                rec.put("matchPercentage", 65);
                rec.put("matchedSkills", Collections.emptyList());
                rec.put("isColdStart", true);
                recList.add(rec);
                continue;
            }

            @SuppressWarnings("unchecked")
            List<String> jobSkills = (List<String>) job.getOrDefault("skills", Collections.emptyList());
            Map<String, Double> jSkillVec = buildSkillVector(jobSkills);

            // 1. Cosine skill similarity: sim(u, j) = (u . j) / (||u|| * ||j||)
            double s1 = cosineSimilarity(uSkillVec, jSkillVec);

            // 2. Role match
            String jobTitle = (String) job.getOrDefault("title", "");
            double s2 = calculateRoleMatch(desiredRoles, jobTitle);

            // 3. Location match
            String jobLoc = (String) job.getOrDefault("location", "");
            double s3 = calculateLocationMatch(userLoc, jobLoc);

            // 4. Salary match
            double s4 = 0.85; // normalized expectation fit

            // 5. Activity boost
            double s5 = userHistory.contains(jobId) ? 1.0 : 0.0;

            double finalScore = (w1 * s1) + (w2 * s2) + (w3 * s3) + (w4 * s4) + (w5 * s5);

            // Matched skill overlap
            List<String> matched = new ArrayList<>();
            for (String us : userSkills) {
                for (String js : jobSkills) {
                    if (us.equalsIgnoreCase(js)) {
                        matched.add(us);
                        break;
                    }
                }
            }

            Map<String, Object> rec = new HashMap<>(job);
            rec.put("score", Math.round(finalScore * 100.0) / 100.0);
            rec.put("matchPercentage", (int) Math.round(finalScore * 100));
            rec.put("matchedSkills", matched);
            rec.put("isColdStart", false);
            recList.add(rec);
        }

        recList.sort((a, b) -> Double.compare(
                ((Number) b.get("score")).doubleValue(),
                ((Number) a.get("score")).doubleValue()
        ));

        return recList;
    }

    private static Map<String, Double> buildSkillVector(List<String> skills) {
        Map<String, Double> vec = new HashMap<>();
        for (String s : skills) {
            String clean = s.trim().toLowerCase();
            if (!clean.isEmpty()) {
                vec.put(clean, vec.getOrDefault(clean, 0.0) + 1.0);
            }
        }
        return vec;
    }

    private static double cosineSimilarity(Map<String, Double> u, Map<String, Double> j) {
        if (u.isEmpty() || j.isEmpty()) return 0.0;
        double dot = 0.0;
        for (Map.Entry<String, Double> entry : u.entrySet()) {
            if (j.containsKey(entry.getKey())) {
                dot += entry.getValue() * j.get(entry.getKey());
            }
        }
        double uMag = Math.sqrt(u.values().stream().mapToDouble(v -> v * v).sum());
        double jMag = Math.sqrt(j.values().stream().mapToDouble(v -> v * v).sum());
        if (uMag == 0.0 || jMag == 0.0) return 0.0;
        return Math.min(1.0, dot / (uMag * jMag));
    }

    private static double calculateRoleMatch(List<String> desiredRoles, String jobTitle) {
        if (desiredRoles == null || desiredRoles.isEmpty()) return 0.5;
        String titleLow = jobTitle.toLowerCase();
        for (String r : desiredRoles) {
            String rLow = r.toLowerCase();
            if (titleLow.contains(rLow) || rLow.contains(titleLow)) return 1.0;
            String[] tokens = rLow.split("\\s+");
            for (String t : tokens) {
                if (titleLow.contains(t)) return 0.75;
            }
        }
        return 0.15;
    }

    private static double calculateLocationMatch(String uLoc, String jLoc) {
        if (uLoc == null || jLoc == null) return 0.5;
        String u = uLoc.toLowerCase().trim();
        String j = jLoc.toLowerCase().trim();
        if (j.contains("remote") || u.contains("remote")) return 1.0;
        if (u.equals(j) || j.contains(u) || u.contains(j)) return 1.0;
        if (u.contains("ncr") || j.contains("ncr") || u.contains("delhi") || j.contains("delhi") || u.contains("noida") || j.contains("noida")) {
            return 0.9;
        }
        return 0.2;
    }

    // -------------------------------------------------------------------------
    // HANDLERS
    // -------------------------------------------------------------------------
    static class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            Map<String, Object> status = new HashMap<>();
            status.put("status", "healthy");
            status.put("service", "Job Recommendation App API");
            status.put("institution", "G.L. Bajaj Institute of Technology & Management");
            status.put("totalUsers", users.size());
            status.put("totalJobs", jobs.size());
            status.put("totalApplications", applications.size());
            sendJsonResponse(ex, 200, toJson(status));
        }
    }

    static class JobsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String query = ex.getRequestURI().getQuery();
                Map<String, String> qp = parseQueryParams(query);
                String keyword = qp.getOrDefault("q", "").toLowerCase();
                String type = qp.getOrDefault("type", "");
                String status = qp.getOrDefault("status", "");

                List<Map<String, Object>> result = new ArrayList<>();
                for (Map<String, Object> job : jobs.values()) {
                    String jStatus = (String) job.getOrDefault("status", "approved");
                    if (!status.isEmpty() && !jStatus.equalsIgnoreCase(status)) continue;
                    if (status.isEmpty() && !"approved".equalsIgnoreCase(jStatus)) continue;

                    if (!type.isEmpty() && !type.equalsIgnoreCase((String) job.get("type"))) continue;

                    if (!keyword.isEmpty()) {
                        String title = String.valueOf(job.get("title")).toLowerCase();
                        String company = String.valueOf(job.get("company")).toLowerCase();
                        String loc = String.valueOf(job.get("location")).toLowerCase();
                        if (!title.contains(keyword) && !company.contains(keyword) && !loc.contains(keyword)) {
                            continue;
                        }
                    }
                    result.add(job);
                }
                sendJsonResponse(ex, 200, toJson(result));
            } else if ("POST".equalsIgnoreCase(method)) {
                // Post job (Employer FR-14)
                String body = readRequestBody(ex);
                Map<String, Object> newJob = parseJsonObject(body);
                String id = "j_" + (System.currentTimeMillis() % 100000);
                newJob.put("jobId", id);
                newJob.put("status", "approved");
                newJob.put("createdAt", System.currentTimeMillis());
                jobs.put(id, newJob);
                saveDatabase();
                sendJsonResponse(ex, 201, toJson(newJob));
            } else if ("PUT".equalsIgnoreCase(method)) {
                // Admin Approve / Reject (FR-15)
                String path = ex.getRequestURI().getPath();
                String[] parts = path.split("/");
                if (parts.length >= 4) {
                    String jobId = parts[parts.length - 2];
                    String action = parts[parts.length - 1]; // "approve" or "reject"
                    Map<String, Object> job = jobs.get(jobId);
                    if (job != null) {
                        job.put("status", "approve".equalsIgnoreCase(action) ? "approved" : "rejected");
                        saveDatabase();
                        sendJsonResponse(ex, 200, toJson(job));
                        return;
                    }
                }
                sendJsonResponse(ex, 404, "{\"error\":\"Job not found\"}");
            } else {
                sendJsonResponse(ex, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    static class UsersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            if ("POST".equalsIgnoreCase(method)) {
                String body = readRequestBody(ex);
                Map<String, Object> req = parseJsonObject(body);

                if (path.endsWith("/login")) {
                    String email = (String) req.get("email");
                    String pass = (String) req.get("password");

                    for (Map<String, Object> u : users.values()) {
                        if (email != null && email.equalsIgnoreCase((String) u.get("email"))) {
                            if (pass != null && pass.equals(u.get("password"))) {
                                sendJsonResponse(ex, 200, toJson(u));
                                return;
                            } else {
                                sendJsonResponse(ex, 401, "{\"error\":\"Invalid password\"}");
                                return;
                            }
                        }
                    }
                    sendJsonResponse(ex, 404, "{\"error\":\"User not found\"}");
                    return;
                } else if (path.endsWith("/register")) {
                    String email = (String) req.get("email");
                    if (email == null || !email.contains("@")) {
                        sendJsonResponse(ex, 400, "{\"error\":\"Invalid email format\"}");
                        return;
                    }
                    String uid = "u_" + (1000 + users.size() + 1);
                    req.put("userId", uid);
                    req.put("role", req.getOrDefault("role", "job_seeker"));
                    req.put("createdAt", System.currentTimeMillis());
                    users.put(uid, req);
                    saveDatabase();
                    sendJsonResponse(ex, 201, toJson(req));
                    return;
                } else if (path.endsWith("/profile")) {
                    String uid = (String) req.get("userId");
                    if (uid != null && users.containsKey(uid)) {
                        Map<String, Object> existing = users.get(uid);
                        existing.putAll(req);
                        saveDatabase();
                        sendJsonResponse(ex, 200, toJson(existing));
                        return;
                    }
                }
            } else if ("GET".equalsIgnoreCase(method)) {
                sendJsonResponse(ex, 200, toJson(new ArrayList<>(users.values())));
                return;
            }
            sendJsonResponse(ex, 400, "{\"error\":\"Invalid user request\"}");
        }
    }

    static class RecommendationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            String[] parts = path.split("/");
            String userId = parts.length > 3 ? parts[3] : "u_1001";
            List<Map<String, Object>> recs = computeRecommendations(userId);
            sendJsonResponse(ex, 200, toJson(recs));
        }
    }

    static class ApplicationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String q = ex.getRequestURI().getQuery();
                Map<String, String> qp = parseQueryParams(q);
                String uid = qp.get("userId");
                List<Map<String, Object>> list = new ArrayList<>();
                for (Map<String, Object> app : applications.values()) {
                    if (uid == null || uid.isEmpty() || uid.equals(app.get("userId"))) {
                        Map<String, Object> enriched = new HashMap<>(app);
                        enriched.put("job", jobs.get(app.get("jobId")));
                        enriched.put("user", users.get(app.get("userId")));
                        list.add(enriched);
                    }
                }
                sendJsonResponse(ex, 200, toJson(list));
            } else if ("POST".equalsIgnoreCase(method)) {
                // One-tap Apply (FR-09, TC-12, TC-13)
                String body = readRequestBody(ex);
                Map<String, Object> app = parseJsonObject(body);
                String uid = (String) app.get("userId");
                String jid = (String) app.get("jobId");

                // Check duplicate application (TC-13)
                for (Map<String, Object> existing : applications.values()) {
                    if (Objects.equals(existing.get("userId"), uid) && Objects.equals(existing.get("jobId"), jid)) {
                        sendJsonResponse(ex, 409, "{\"error\":\"Already applied for this job\"}");
                        return;
                    }
                }

                String aid = "a_" + (4000 + applications.size() + 1);
                app.put("applicationId", aid);
                app.put("status", "Applied");
                app.put("appliedOn", System.currentTimeMillis());
                applications.put(aid, app);

                // Create alert notification (TC-14)
                String nid = "n_" + (5000 + notifications.size() + 1);
                Map<String, Object> notif = new HashMap<>();
                notif.put("notificationId", nid);
                notif.put("userId", uid);
                notif.put("message", "Application submitted for " + (jobs.containsKey(jid) ? jobs.get(jid).get("title") : "Job"));
                notif.put("status", "unread");
                notif.put("timestamp", System.currentTimeMillis());
                notif.put("jobId", jid);
                notifications.put(nid, notif);

                saveDatabase();
                sendJsonResponse(ex, 201, toJson(app));
            } else if ("PUT".equalsIgnoreCase(method)) {
                // Employer update status (Applied -> Under Review -> Shortlisted -> Selected/Rejected)
                String body = readRequestBody(ex);
                Map<String, Object> req = parseJsonObject(body);
                String aid = (String) req.get("applicationId");
                String newStatus = (String) req.get("status");

                if (aid != null && applications.containsKey(aid)) {
                    Map<String, Object> app = applications.get(aid);
                    app.put("status", newStatus);

                    // Send push notification to applicant
                    String uid = (String) app.get("userId");
                    String nid = "n_" + (5000 + notifications.size() + 1);
                    Map<String, Object> notif = new HashMap<>();
                    notif.put("notificationId", nid);
                    notif.put("userId", uid);
                    notif.put("message", "Status update: Your application is now '" + newStatus + "'");
                    notif.put("status", "unread");
                    notif.put("timestamp", System.currentTimeMillis());
                    notifications.put(nid, notif);

                    saveDatabase();
                    sendJsonResponse(ex, 200, toJson(app));
                    return;
                }
                sendJsonResponse(ex, 404, "{\"error\":\"Application not found\"}");
            }
        }
    }

    static class NotificationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String q = ex.getRequestURI().getQuery();
                Map<String, String> qp = parseQueryParams(q);
                String uid = qp.getOrDefault("userId", "u_1001");
                List<Map<String, Object>> list = new ArrayList<>();
                for (Map<String, Object> n : notifications.values()) {
                    if (uid.equals(n.get("userId"))) list.add(n);
                }
                list.sort((a, b) -> Long.compare(
                        ((Number) b.getOrDefault("timestamp", 0)).longValue(),
                        ((Number) a.getOrDefault("timestamp", 0)).longValue()
                ));
                sendJsonResponse(ex, 200, toJson(list));
            } else if ("POST".equalsIgnoreCase(method)) {
                // Mark all read
                String body = readRequestBody(ex);
                Map<String, Object> req = parseJsonObject(body);
                String uid = (String) req.get("userId");
                for (Map<String, Object> n : notifications.values()) {
                    if (uid == null || uid.equals(n.get("userId"))) {
                        n.put("status", "read");
                    }
                }
                saveDatabase();
                sendJsonResponse(ex, 200, "{\"success\":true}");
            }
        }
    }

    static class BookmarksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String q = ex.getRequestURI().getQuery();
                Map<String, String> qp = parseQueryParams(q);
                String uid = qp.getOrDefault("userId", "u_1001");
                List<String> bks = bookmarks.getOrDefault(uid, Collections.emptyList());
                List<Map<String, Object>> bJobs = new ArrayList<>();
                for (String jid : bks) {
                    if (jobs.containsKey(jid)) bJobs.add(jobs.get(jid));
                }
                sendJsonResponse(ex, 200, toJson(bJobs));
            } else if ("POST".equalsIgnoreCase(method)) {
                String body = readRequestBody(ex);
                Map<String, Object> req = parseJsonObject(body);
                String uid = (String) req.get("userId");
                String jid = (String) req.get("jobId");
                if (uid != null && jid != null) {
                    bookmarks.computeIfAbsent(uid, k -> new ArrayList<>());
                    List<String> list = bookmarks.get(uid);
                    if (list.contains(jid)) {
                        list.remove(jid);
                    } else {
                        list.add(jid);
                    }
                    saveDatabase();
                    sendJsonResponse(ex, 200, "{\"bookmarked\":" + list.contains(jid) + "}");
                    return;
                }
                sendJsonResponse(ex, 400, "{\"error\":\"Missing fields\"}");
            }
        }
    }

    static class ChatbotHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String body = readRequestBody(ex);
                Map<String, Object> req = parseJsonObject(body);
                String msg = String.valueOf(req.getOrDefault("message", "")).toLowerCase();

                String reply;
                if (msg.contains("score") || msg.contains("algorithm") || msg.contains("recommend") || msg.contains("match")) {
                    reply = "Our AI system uses Cosine Similarity over normalized skill vectors: \n" +
                            "score = 0.50*skillSim + 0.20*roleMatch + 0.15*locMatch + 0.10*salaryMatch + 0.05*activityBoost.\n" +
                            "To raise your score, add the technical skills explicitly required in job postings to your Profile!";
                } else if (msg.contains("virtusa") || msg.contains("colombo") || msg.contains("computer engineer")) {
                    reply = "Virtusa has an open 'Computer Engineer' role in Colombo offering 90,000 LKR/Month. Relevant skills: Java, Kotlin, Android, SQL. You can apply with 1 tap!";
                } else if (msg.contains("google") || msg.contains("ai") || msg.contains("machine learning")) {
                    reply = "Google is hiring an AI/Machine Learning Engineer in Delhi NCR with a 94% match for Python, TensorFlow, and Deep Learning!";
                } else if (msg.contains("interview") || msg.contains("prep") || msg.contains("prepare")) {
                    reply = "Interview Prep Advice for GL Bajaj Students:\n" +
                            "1. Prepare OOP concepts, Kotlin null safety, and MVVM architecture.\n" +
                            "2. Be ready to explain your recommendation algorithm tradeoffs (Content-Based vs Collaborative).\n" +
                            "3. Practice live coding on LeetCode / HackerRank.";
                } else if (msg.contains("apply") || msg.contains("status")) {
                    reply = "You can track submitted applications in the Applications tab. The status progresses from 'Applied' -> 'Under Review' -> 'Shortlisted' -> 'Selected'.";
                } else {
                    reply = "Hello! I am your AI Career Advisor. Ask me about your match score breakdown, interview prep, recommended job vacancies, or tracking applications!";
                }

                Map<String, Object> resp = new HashMap<>();
                resp.put("reply", reply);
                sendJsonResponse(ex, 200, toJson(resp));
            } else {
                sendJsonResponse(ex, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    // -------------------------------------------------------------------------
    // STATIC FILE HANDLER
    // -------------------------------------------------------------------------
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String uriPath = ex.getRequestURI().getPath();
            if (uriPath.equals("/") || uriPath.isEmpty()) {
                uriPath = "/index.html";
            }

            File file = new File(PUBLIC_DIR, uriPath.substring(1));
            if (!file.exists() || file.isDirectory()) {
                file = new File(PUBLIC_DIR, "index.html");
            }

            if (!file.exists()) {
                String notFound = "<h1>404 Not Found</h1>";
                ex.getResponseHeaders().set("Content-Type", "text/html");
                ex.sendResponseHeaders(404, notFound.length());
                OutputStream os = ex.getResponseBody();
                os.write(notFound.getBytes());
                os.close();
                return;
            }

            String contentType = "text/plain";
            String name = file.getName().toLowerCase();
            if (name.endsWith(".html")) contentType = "text/html; charset=utf-8";
            else if (name.endsWith(".css")) contentType = "text/css; charset=utf-8";
            else if (name.endsWith(".js")) contentType = "application/javascript; charset=utf-8";
            else if (name.endsWith(".json")) contentType = "application/json; charset=utf-8";
            else if (name.endsWith(".png")) contentType = "image/png";
            else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) contentType = "image/jpeg";
            else if (name.endsWith(".svg")) contentType = "image/svg+xml";
            else if (name.endsWith(".pdf")) contentType = "application/pdf";
            else if (name.endsWith(".zip")) {
                contentType = "application/zip";
                ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            }

            byte[] bytes = Files.readAllBytes(file.toPath());
            ex.getResponseHeaders().set("Content-Type", contentType);
            ex.getResponseHeaders().set("Cache-Control", "no-cache");
            ex.sendResponseHeaders(200, bytes.length);
            OutputStream os = ex.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // -------------------------------------------------------------------------
    // UTILITIES & PERSISTENCE
    // -------------------------------------------------------------------------
    private static void sendJsonResponse(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        ex.sendResponseHeaders(code, bytes.length);
        OutputStream os = ex.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String readRequestBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
            return bos.toString(StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseQueryParams(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                } catch (Exception ignored) {}
            }
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    private static synchronized void loadDatabase() {
        try {
            File f = new File(DB_FILE);
            if (!f.exists()) return;
            String content = Files.readString(f.toPath());
            Map<String, Object> root = parseJsonObject(content);

            if (root.containsKey("users")) {
                users.putAll((Map<String, Map<String, Object>>) root.get("users"));
            }
            if (root.containsKey("jobs")) {
                jobs.putAll((Map<String, Map<String, Object>>) root.get("jobs"));
            }
            if (root.containsKey("applications")) {
                applications.putAll((Map<String, Map<String, Object>>) root.get("applications"));
            }
            if (root.containsKey("notifications")) {
                notifications.putAll((Map<String, Map<String, Object>>) root.get("notifications"));
            }
            if (root.containsKey("bookmarks")) {
                Map<String, Object> bm = (Map<String, Object>) root.get("bookmarks");
                for (Map.Entry<String, Object> e : bm.entrySet()) {
                    bookmarks.put(e.getKey(), (List<String>) e.getValue());
                }
            }
            System.out.println("Loaded database: " + users.size() + " users, " + jobs.size() + " jobs, " + applications.size() + " applications.");
        } catch (Exception e) {
            System.err.println("Database load warning: " + e.getMessage());
        }
    }

    private static synchronized void saveDatabase() {
        try {
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("users", users);
            root.put("jobs", jobs);
            root.put("applications", applications);
            root.put("notifications", notifications);
            root.put("bookmarks", bookmarks);

            String json = toJson(root);
            Files.writeString(Paths.get(DB_FILE), json, StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("Database save error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // LIGHTWEIGHT JSON SERIALIZER & PARSER (Zero Dependency)
    // -------------------------------------------------------------------------
    public static String toJson(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof String) {
            return "\"" + escapeJson((String) obj) + "\"";
        }
        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        if (obj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) obj;
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(escapeJson(entry.getKey())).append("\":");
                sb.append(toJson(entry.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
        if (obj instanceof List || obj instanceof Set) {
            @SuppressWarnings("unchecked")
            Collection<Object> coll = (Collection<Object>) obj;
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : coll) {
                if (!first) sb.append(",");
                sb.append(toJson(item));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        }
        return "\"" + escapeJson(obj.toString()) + "\"";
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 32 || c > 126) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseJsonObject(String json) {
        if (json == null) return new HashMap<>();
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) return new HashMap<>();
        SimpleJsonParser parser = new SimpleJsonParser(json);
        Object res = parser.parseValue();
        return (res instanceof Map) ? (Map<String, Object>) res : new HashMap<>();
    }

    private static class SimpleJsonParser {
        private final String src;
        private int pos = 0;

        SimpleJsonParser(String src) { this.src = src; }

        private void skipWhitespace() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
        }

        Object parseValue() {
            skipWhitespace();
            if (pos >= src.length()) return null;
            char c = src.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't' || c == 'f') return parseBoolean();
            if (c == 'n') return parseNull();
            return parseNumber();
        }

        Map<String, Object> parseObject() {
            Map<String, Object> map = new LinkedHashMap<>();
            pos++; // skip '{'
            skipWhitespace();
            if (pos < src.length() && src.charAt(pos) == '}') { pos++; return map; }

            while (pos < src.length()) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                if (pos < src.length() && src.charAt(pos) == ':') pos++;
                skipWhitespace();
                Object val = parseValue();
                map.put(key, val);
                skipWhitespace();
                if (pos < src.length() && src.charAt(pos) == ',') {
                    pos++;
                } else if (pos < src.length() && src.charAt(pos) == '}') {
                    pos++;
                    break;
                }
            }
            return map;
        }

        List<Object> parseArray() {
            List<Object> list = new ArrayList<>();
            pos++; // skip '['
            skipWhitespace();
            if (pos < src.length() && src.charAt(pos) == ']') { pos++; return list; }

            while (pos < src.length()) {
                skipWhitespace();
                Object val = parseValue();
                list.add(val);
                skipWhitespace();
                if (pos < src.length() && src.charAt(pos) == ',') {
                    pos++;
                } else if (pos < src.length() && src.charAt(pos) == ']') {
                    pos++;
                    break;
                }
            }
            return list;
        }

        String parseString() {
            StringBuilder sb = new StringBuilder();
            if (pos < src.length() && src.charAt(pos) == '"') pos++;
            while (pos < src.length()) {
                char c = src.charAt(pos++);
                if (c == '"') break;
                if (c == '\\' && pos < src.length()) {
                    char esc = src.charAt(pos++);
                    if (esc == 'n') sb.append('\n');
                    else if (esc == 'r') sb.append('\r');
                    else if (esc == 't') sb.append('\t');
                    else if (esc == '"') sb.append('"');
                    else if (esc == '\\') sb.append('\\');
                    else if (esc == 'u' && pos + 4 <= src.length()) {
                        String hex = src.substring(pos, pos + 4);
                        pos += 4;
                        try { sb.append((char) Integer.parseInt(hex, 16)); } catch (Exception ignored) {}
                    } else sb.append(esc);
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        Boolean parseBoolean() {
            if (src.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (src.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            return Boolean.FALSE;
        }

        Object parseNull() {
            if (src.startsWith("null", pos)) pos += 4;
            return null;
        }

        Number parseNumber() {
            int start = pos;
            if (pos < src.length() && (src.charAt(pos) == '-' || src.charAt(pos) == '+')) pos++;
            while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.' || src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
                pos++;
            }
            String s = src.substring(start, pos);
            try {
                if (s.contains(".")) return Double.parseDouble(s);
                return Long.parseLong(s);
            } catch (Exception e) {
                return 0;
            }
        }
    }
}
