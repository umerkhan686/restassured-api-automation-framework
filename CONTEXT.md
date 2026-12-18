# Project & Learning Context (Session Handoff)

> **Purpose:** Keep this file in the Git repo so whenever you switch laptops (`git clone` / `git pull`), any new chat immediately has full context of your progress, learning style, and exact next steps.
>
> **How to resume in a new chat:**  
> *"Read `CONTEXT.md` and `INTERVIEW_QUESTIONS.txt` — let's continue from where we left off!"*

---

## 1. Learner Profile & Goal
- **Background:** Already knows **Core Java** and **Selenium** (needs only 3–4 days revision before interviews).
- **Target Role:** **2–3 YOE QA Automation / SDET** in **Noida / Gurgaon (NCR)** job market.
- **Course Reference:** Tech With Jatin — *Complete API Automation Framework - Rest Assured* (full notes stored in `STUDY_NOTES.md`).
- **GitHub Repo:** `https://github.com/umerkhan686/restassured-api-automation-framework.git`
- **Practice App:** `http://64.227.160.186:8080/swagger-ui/index.html` *(note: port 8080 occasionally goes down temporarily; test with `Test-NetConnection 64.227.160.186 -Port 8080`)*.

---

## 2. Teaching & Working Rules (Follow Strictly!)
1. **Active Learning First (No Spoilers):** Do **NOT** give full code solutions upfront unless explicitly asked. Give high-level hints or ask him to write it himself first, then review his code.
2. **Hands-On Git Learning:** Do **NOT** run Git commands for him. Guide him so he runs `git status`, `git add .`, `git commit`, `git push`, `git pull`, and branching himself.
3. **Pattern-Based Explanations:** Explain concepts using simple mental patterns and analogies (e.g., `T → A → B`, `POJO ↔ Jackson ↔ JSON`, `4 Rooms` picture) and clarify common terms (`payload`, `endpoint`, `POJO`, `staging`, etc.) simply.
4. **Language Style:** Explain concepts in simple Hinglish/English; write **interview answers in crisp, short, spoken English**.
5. **Interview Answer Format (Strictly follow `INTERVIEW_QUESTIONS.txt` rules):**
   - **Bucket 1 (`Q1–Q6`):** Max 30–45 sec (1–2 line definition + 1 real example).
   - **Bucket 2 (`Q7–Q12`):** Always use exact project class & method names (`BaseService`, `AuthService.login()`, `UserProfileManagementService.getProfile()`, `response.as(LoginResponse.class)`, etc.).
   - **Bucket 3 (`Q13–Q18`):** Always use the 4-Step Debugging Flow (`Check Logs/DevTools → Isolate Root Cause → Exact Technical Fix → Prevention`).
   - Keep answers **short, punchy, and easy to memorize**—avoid long paragraphs.

---

## 3. Current Framework Progress (~75% Complete)

### Completed Code (`src/test/java/com/api/`)
- **`pom.xml`:** `RestAssured 5.5.0`, `TestNG 7.10.2`, `Jackson Databind & Core 2.17.2`
- **`com.api.base`:**
  - `BaseService.java` (`Base_URL`, `RequestSpecification`, `setAuthToken()`, `getRequest()`, `postRequest()`, `puttRequest()`)
  - `AuthService.java` (`login()`, `signUp()`, `forgotPassword()`)
  - `UserProfileManagementService.java` (`getProfile()`, `updateProfile()`)
- **`com.api.models.request`:** `LoginRequest.java`, `SignUpRequest.java` (Builder Pattern), `ProfileRequest.java` (Builder Pattern)
- **`com.api.models.response`:** `LoginResponse.java`, `UserProfileResponse.java`
- **`com.api.tests`:** `LoginAPITest1.java`, `LoginAPITest2.java`, `LoginAPITest3.java` (+ self-written `InvalidLoginTest`), `AccountCreationTest.java`, `ForgotPasswordTest.java`, `GetProfileInfoTest.java`, `UpdateProfileTest.java`

### Remaining Code (~25% Left)
- [ ] `LoggingFilter.java` (`implements Filter`) + `src/test/resources/log4j2.xml` (plus `log4j-api` & `log4j-core` in `pom.xml`)
- [ ] `TestListener.java` (`implements ITestListener`)
- [ ] `suite.xml` + `maven-surefire-plugin` in `pom.xml` + `.github/workflows/maven.yml`
- [ ] Practice **Git Level 2** (`git checkout -b feature/...`, Pull Request, merge into `main`)

---

## 4. Interview Questions Progress (`10 / 18` Locked in `INTERVIEW_QUESTIONS.txt`)
- **Locked (`[x]`):** `Q1`, `Q2`, `Q3`, `Q4`, `Q5`, `Q6`, `Q8`, `Q9`, `Q10`, `Q14`
- **Remaining (`[ ]`):**
  - **Bucket 2:** `Q7` (End-to-End Walkthrough + CI/CD), `Q11` (`LoggingFilter` + `Log4j2`), `Q12` (`ThreadLocal<RequestSpecification>` for parallel runs)
  - **Bucket 3:** `Q13`, `Q15`, `Q16`, `Q17`, `Q18`

---

## 5. Immediate Next Step
1. Build **`LoggingFilter` + `Log4j2`** (unlocks **`Q11`**) — ideally on a new Git feature branch (`git checkout -b feature/logging-filter`) to practice Git Level 2!
2. Then build **`TestListener` + `suite.xml` + GitHub Actions** (unlocks **`Q7` & `Q12`**).
3. Finally, lock **Bucket 3 (`Q13, Q15–Q18`)** and run a full **18-Question Mock Interview**.

---

## 6. 4 Interview-Winning Pillars (Must Include in Q7 & Project Walkthrough)
1. **Framework & CI/CD Depth:** Explain SOM (`BaseService`, `AuthService`, `UserProfileManagementService`), POJOs/Builder, Filters/Listeners, and GitHub Actions (`mvn test`).
2. **Toolset Fluency:** Be ready to explain how we used RestAssured, TestNG, Jackson, Log4j2, Postman, Selenium, and Git together.
3. **Speak in Results (Quantify Impact):** Mention concrete outcomes (e.g., *reduced manual regression effort by ~60%, caught auth/contract breaks early in CI*).
4. **Hands-On & Scenarios:** Be ready to write RestAssured / Selenium / locator snippets live and answer Bucket 3 debugging scenarios.
