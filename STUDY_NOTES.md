# End-to-End API Automation Framework Notes (RestAssured + Java + TestNG)

> **Reference:** Tech with Jatin — *Complete API Automation Framework - Rest Assured* (Part 1 & Part 2 Combined)  
> **Target Repository:** `SDET-Hybrid-Framework` *(your local practice project: `APITestingFramework`)*

---

## Table of Contents & Progress Tracker
- [x] [1. Practice Application & Swagger Setup](#1-practice-application--swagger-setup-swift-banking-app)
- [ ] [2. Project Folder Structure (Service Object Model)](#2-project-folder-structure-service-object-model)
- [ ] [3. `pom.xml` Configuration](#3-pomxml-configuration)
- [ ] [4. Service Layer (`com.api.base`) — Service Object Model](#4-service-layer-comapibase--service-object-model-som)
- [ ] [5. Models / POJOs (`com.api.models`) — Serialization & Deserialization](#5-models--pojos-comapimodels--serialization--deserialization)
- [ ] [6. Logging, Filters & TestNG Listeners](#6-logging-filters--testng-listeners)
- [ ] [7. Test Classes (`com.api.tests`)](#7-test-classes-comapitests) *(Step 7A done: `LoginAPITest1` & `LoginAPITest2`)*
- [ ] [8. TestNG Suite & GitHub Actions CI/CD](#8-testng-suite--github-actions-cicd)
- [ ] [9. Top Interview Q&A Quick Revision](#9-top-interview-qa-quick-revision)

---

## 1. Practice Application & Swagger Setup (Swift Banking App)

- **Base URI:** `http://64.227.160.186:8080`
- **Swagger UI URL:** http://64.227.160.186:8080/swagger-ui/index.html
- **Backup Public Practice APIs:** https://reqres.in | https://restful-booker.herokuapp.com

### End-to-End Practice Flow
1. Open Swagger UI and register your own user via `POST /api/auth/signup` *(note: demo credentials like `uday1234` / `uday1234` may fail on the shared server if reset/changed, so register your own unique user)*.
2. Call `POST /api/auth/login` to generate a JWT **Bearer Token**.
3. Pass `Authorization: Bearer <token>` in headers to test protected endpoints (`GET /api/users/profile`, `PUT /api/users/profile`).

---

## 2. Project Folder Structure (Service Object Model)

```text
SDET-Hybrid-Framework
├── src/test/java
│   ├── com.api.base            # BaseService, AuthService, UserProfileManagementService
│   ├── com.api.models
│   │   ├── request             # LoginRequest, SignUpRequest, ProfileRequest
│   │   └── response            # LoginResponse, UserProfileResponse
│   ├── com.api.filters         # LoggingFilter (RestAssured Interceptor)
│   ├── com.api.listeners       # TestListener (TestNG ITestListener)
│   └── com.api.tests           # LoginAPITest, AccountCreationTest, GetProfileTest, UpdateProfileTest
├── src/test/resources
│   └── log4j2.xml              # Log4j2 Console + File Appender Config
├── logs/                       # Auto-generated execution logs (add to .gitignore)
├── suite.xml                   # TestNG Execution Suite
├── pom.xml                     # Maven Dependencies & Surefire Plugin
└── .github/workflows/maven.yml # GitHub Actions CI/CD Pipeline
```

---

## 3. `pom.xml` Configuration

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.api</groupId>
    <artifactId>SDET-Hybrid-Framework</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
    </properties>

    <dependencies>
        <!-- 1. RestAssured -->
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <version>5.5.0</version>
            <scope>test</scope>
        </dependency>

        <!-- 2. TestNG -->
        <dependency>
            <groupId>org.testng</groupId>
            <artifactId>testng</artifactId>
            <version>7.10.2</version>
            <scope>test</scope>
        </dependency>

        <!-- 3. Jackson Databind (POJO Serialization & Deserialization) -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.17.2</version>
        </dependency>

        <!-- 4. JSON Schema Validator -->
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>json-schema-validator</artifactId>
            <version>5.5.0</version>
            <scope>test</scope>
        </dependency>

        <!-- 5. Log4j2 (API + Core) -->
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-api</artifactId>
            <version>2.23.1</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-core</artifactId>
            <version>2.23.1</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.5</version>
                <configuration>
                    <suiteXmlFiles>
                        <suiteXmlFile>${suite}.xml</suiteXmlFile>
                    </suiteXmlFiles>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 4. Service Layer (`com.api.base`) — Service Object Model (SOM)

### A. `BaseService.java` *(Wrapper over RestAssured)*
- Encapsulates `RequestSpecification`, `BASE_URL`, Authorization headers, and HTTP verbs (`GET`, `POST`, `PUT`, `DELETE`).
- Registers `LoggingFilter` once inside a `static` block.

```java
package com.api.base;

import static io.restassured.RestAssured.*;
import com.api.filters.LoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class BaseService {
    private static final String BASE_URL = "http://64.227.160.186:8080";
    private RequestSpecification requestSpecification;

    static {
        filters(new LoggingFilter());
    }

    public BaseService() {
        requestSpecification = given().baseUri(BASE_URL);
    }

    protected void setAuthToken(String token) {
        requestSpecification.header("Authorization", "Bearer " + token);
    }

    protected Response postRequest(Object payload, String endpoint) {
        return requestSpecification.contentType(ContentType.JSON).body(payload).post(endpoint);
    }

    protected Response putRequest(Object payload, String endpoint) {
        return requestSpecification.contentType(ContentType.JSON).body(payload).put(endpoint);
    }

    protected Response getRequest(String endpoint) {
        return requestSpecification.get(endpoint);
    }

    protected Response deleteRequest(String endpoint) {
        return requestSpecification.delete(endpoint);
    }
}
```

### B. `AuthService.java`

```java
package com.api.base;

import java.util.HashMap;
import io.restassured.response.Response;

public class AuthService extends BaseService {
    private static final String BASE_PATH = "/api/auth/";

    public Response login(Object payload) {
        return postRequest(payload, BASE_PATH + "login");
    }

    public Response signUp(Object payload) {
        return postRequest(payload, BASE_PATH + "signup");
    }

    public Response forgotPassword(String emailAddress) {
        HashMap<String, String> payload = new HashMap<>();
        payload.put("email", emailAddress);
        return postRequest(payload, BASE_PATH + "forgot-password");
    }
}
```

### C. `UserProfileManagementService.java`

```java
package com.api.base;

import io.restassured.response.Response;

public class UserProfileManagementService extends BaseService {
    private static final String BASE_PATH = "/api/users";

    public Response getProfile(String token) {
        setAuthToken(token);
        return getRequest(BASE_PATH + "/profile");
    }

    public Response updateProfile(String token, Object payload) {
        setAuthToken(token);
        return putRequest(payload, BASE_PATH + "/profile");
    }
}
```

---

## 5. Models / POJOs (`com.api.models`) — Serialization & Deserialization

### A. Request Models (`com.api.models.request`)

#### `LoginRequest.java`
```java
package com.api.models.request;

public class LoginRequest {
    private String username;
    private String password;

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
```

#### `SignUpRequest.java` *(Builder Design Pattern)*
> **Why Builder Pattern?** Eliminates parameter-order confusion in long constructors and allows chaining fields in any order before calling `.build()`.

```java
package com.api.models.request;

public class SignUpRequest {
    private String username, password, email, firstName, lastName, mobileNumber;

    private SignUpRequest(String username, String password, String email, String firstName, String lastName, String mobileNumber) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.mobileNumber = mobileNumber;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getMobileNumber() { return mobileNumber; }

    public static class Builder {
        private String username, password, email, firstName, lastName, mobileNumber;

        public Builder username(String username) { this.username = username; return this; }
        public Builder password(String password) { this.password = password; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder firstName(String firstName) { this.firstName = firstName; return this; }
        public Builder lastName(String lastName) { this.lastName = lastName; return this; }
        public Builder mobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; return this; }

        public SignUpRequest build() {
            return new SignUpRequest(username, password, email, firstName, lastName, mobileNumber);
        }
    }
}
```

### B. Response Models (`com.api.models.response`)
> **Jackson Deserialization Rule:** Always include a public default **no-argument constructor** in every Response POJO, otherwise `response.as(ClassName.class)` throws a `MismatchedInputException`.

#### `LoginResponse.java`
```java
package com.api.models.response;

import java.util.List;

public class LoginResponse {
    private String token;
    private String type;
    private int id;
    private String username;
    private String email;
    private List<String> roles;

    public LoginResponse() {}

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}
```

#### `UserProfileResponse.java`
```java
package com.api.models.response;

public class UserProfileResponse {
    private int id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String mobileNumber;

    public UserProfileResponse() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
}
```

---

## 6. Logging, Filters & TestNG Listeners

### A. `src/test/resources/log4j2.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
    <Appenders>
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{HH:mm:ss} [%t] %-5level %logger{36} - %msg%n"/>
        </Console>
        <File fileName="logs/test.log" name="File">
            <PatternLayout pattern="%d{HH:mm:ss} [%t] %-5level %logger{36} - %msg%n"/>
        </File>
    </Appenders>
    <Loggers>
        <Root level="info">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="File"/>
        </Root>
    </Loggers>
</Configuration>
```

### B. `LoggingFilter.java` (`com.api.filters`)
```java
package com.api.filters;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class LoggingFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(LoggingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification reqSpec, FilterableResponseSpecification resSpec, FilterContext ctx) {
        logRequest(reqSpec);
        Response response = ctx.next(reqSpec, resSpec);
        logResponse(response);
        return response;
    }

    public void logRequest(FilterableRequestSpecification reqSpec) {
        logger.info("BASE URI: " + reqSpec.getBaseUri());
        logger.info("Request Header: " + reqSpec.getHeaders());
        logger.info("Request Payload: " + reqSpec.getBody());
    }

    public void logResponse(Response response) {
        logger.info("Status Code: " + response.getStatusCode());
        logger.info("Response Header: " + response.headers());
        logger.info("Response Body: " + response.getBody().prettyPrint());
    }
}
```

### C. `TestListener.java` (`com.api.listeners`)
```java
package com.api.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {
    private static final Logger logger = LogManager.getLogger(TestListener.class);

    public void onStart(ITestContext context) { logger.info("Test Suite Started"); }
    public void onFinish(ITestContext context) { logger.info("Test Suite Completed"); }
    public void onTestStart(ITestResult result) { logger.info("Started: " + result.getMethod().getMethodName()); }
    public void onTestSuccess(ITestResult result) { logger.info("Passed: " + result.getMethod().getMethodName()); }
    public void onTestFailure(ITestResult result) { logger.error("Failed: " + result.getMethod().getMethodName()); }
    public void onTestSkipped(ITestResult result) { logger.info("Skipped: " + result.getMethod().getMethodName()); }
}
```

---

## 7. Test Classes (`com.api.tests`)

### A. `LoginAPITest.java` *(Basic Standalone Test)*
```java
package com.api.tests;

import static io.restassured.RestAssured.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginAPITest {

    @Test(description = "Verify if login API is working")
    public void loginTest() {
        baseURI = "http://64.227.160.186:8080";

        Response response = given()
                .header("Content-Type", "application/json")
                .body("{\"username\": \"uday1234\", \"password\": \"uday1234\"}")
                .post("/api/auth/login");

        System.out.println(response.asPrettyString());
        Assert.assertEquals(response.getStatusCode(), 200);
    }
}
```

### B. `AccountCreationTest.java` *(Using Builder Pattern)*
```java
package com.api.tests;

import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import com.api.base.AuthService;
import com.api.models.request.SignUpRequest;
import io.restassured.response.Response;

@Listeners(com.api.listeners.TestListener.class)
public class AccountCreationTest {

    @Test(description = "Verify user account creation via Builder pattern")
    public void createAccountTest() {
        SignUpRequest signUpRequest = new SignUpRequest.Builder()
                .username("disha12345")
                .email("disha12345@yahoo.com")
                .firstName("Disha")
                .lastName("Bhatt")
                .password("disha123")
                .mobileNumber("7777712345")
                .build();

        AuthService authService = new AuthService();
        Response response = authService.signUp(signUpRequest);
        Assert.assertEquals(response.getStatusCode(), 200);
    }
}
```

### C. `GetProfileTest.java` *(Token Chaining: Login -> Get Profile)*
```java
package com.api.tests;

import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import com.api.base.AuthService;
import com.api.base.UserProfileManagementService;
import com.api.models.request.LoginRequest;
import com.api.models.response.LoginResponse;
import com.api.models.response.UserProfileResponse;
import io.restassured.response.Response;

@Listeners(com.api.listeners.TestListener.class)
public class GetProfileTest {

    @Test(description = "Verify Get Profile using Bearer Token from Login API")
    public void getProfileInfoTest() {
        AuthService authService = new AuthService();
        Response response = authService.login(new LoginRequest("uday1234", "uday1234"));
        LoginResponse loginResponse = response.as(LoginResponse.class);

        UserProfileManagementService userService = new UserProfileManagementService();
        Response profileResponse = userService.getProfile(loginResponse.getToken());

        UserProfileResponse userProfile = profileResponse.as(UserProfileResponse.class);
        Assert.assertEquals(userProfile.getUsername(), "uday1234");
    }
}
```

---

## 8. TestNG Suite & GitHub Actions CI/CD

### A. `suite.xml`
```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="API Test Suite">
    <test name="API Tests">
        <classes>
            <class name="com.api.tests.GetProfileTest"/>
        </classes>
    </test>
</suite>
```
- **CLI Run Command:** `mvn clean test -Dsuite=suite`

### B. `.github/workflows/maven.yml`
```yaml
name: API Test Framework

on:
  push:
    branches: [ "main" ]
  pull_request:
    branches: [ "main" ]
  schedule:
    - cron: '0 18 * * *' # Runs daily at 11:30 PM IST (6:00 PM UTC)

jobs:
  build:
    runs-on: ubuntu-latest
    permissions:
      checks: write
      contents: read

    steps:
    - uses: actions/checkout@v4

    - name: Set up JDK 11
      uses: actions/setup-java@v4
      with:
        java-version: '11'
        distribution: 'temurin'
        cache: maven

    - name: Execute API Tests
      run: mvn clean test -Dsuite=suite

    - name: Upload Execution Logs
      if: always()
      uses: actions/upload-artifact@v4
      with:
        name: api-test-logs
        path: logs/

    - name: Publish TestNG Results
      if: always()
      uses: dorny/test-reporter@v1
      with:
        name: TestNG API Results
        path: target/surefire-reports/junitreports/TEST-*.xml
        reporter: java-junit
```

---

## 9. Top Interview Q&A Quick Revision

1. **Service Object Model (SOM) vs Page Object Model (POM):**  
   POM encapsulates UI pages and WebElements (`@FindBy`); SOM encapsulates backend microservices/controllers (`AuthService`, `UserProfileManagementService`) extending a common `BaseService` wrapper.

2. **Why `Object` parameter in `BaseService.postRequest(Object payload, String endpoint)`?**  
   Demonstrates **Polymorphism**: since `Object` is the parent class of all Java classes, any Request POJO (`LoginRequest`, `SignUpRequest`) or `HashMap` can be passed without overloading the method.

3. **Why `private` constructor in Builder Pattern?**  
   Prevents external classes from calling `new SignUpRequest(...)` directly, forcing object creation through the inner static class `Builder` and `.build()`.

4. **What is a RestAssured Filter?**  
   An interface (`io.restassured.filter.Filter`) that intercepts HTTP requests before they hit the server and HTTP responses before they reach test assertions, allowing centralized request/response logging or header masking.

5. **Why `static` block for `RestAssured.filters(new LoggingFilter())`?**  
   Ensures the filter is initialized only once when `BaseService` is loaded into memory, avoiding duplicate log entries during parallel test execution.
