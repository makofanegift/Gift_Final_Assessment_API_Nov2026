# Ndosi API Automation Framework

![Ndosi API CI](../../actions/workflows/ndosiAPI-ci.yml/badge.svg)

An API test automation framework for the Ndosi Automation platform, built with **Java 21**, **Rest-Assured**, **TestNG** and **Maven**. It tests one end-to-end user journey: register a user, approve them as an admin, promote them to admin, then log in as that user.

---

## Table of contents

1. [What this project tests](#what-this-project-tests)
2. [Tech stack](#tech-stack)
3. [Project structure](#project-structure)
4. [How the framework works](#how-the-framework-works)
5. [Prerequisites](#prerequisites)
6. [Getting started](#getting-started)
7. [Running the tests](#running-the-tests)
8. [Test scenarios](#test-scenarios)
9. [API endpoints covered](#api-endpoints-covered)
10. [CI/CD pipeline](#cicd-pipeline)
11. [Test reports](#test-reports)
12. [Troubleshooting](#troubleshooting)
13. [Security notes](#security-notes)

---

## What this project tests

The tests call the live API at `https://www.ndosiautomation.co.za/APIDEV/` and check the following flow:

```
Register new user  ->  Admin logs in  ->  Admin approves the user
        ->  Admin changes the user's role to admin  ->  New user logs in
```

Each step checks the HTTP status code and the key values in the response.

---

## Tech stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 21 | Programming language |
| Maven | 3.x | Build and dependency management |
| Rest-Assured | 7.0.0 | Sending API requests and reading responses |
| TestNG | 7.12.0 | Test runner and assertions |
| JavaFaker | 1.0.2 | Random names and emails for new users |
| Gson / json-simple | 2.15.0 / 1.1.1 | JSON handling |
| GitHub Actions | n/a | Automated pipeline |

---

## Project structure

```
.
├── .github/workflows/
│   └── ndosiAPI-ci.yml            # CI pipeline
├── pom.xml                        # Maven dependencies and build config
└── src/test/java/
    ├── Commons/
    │   ├── BasePath.java          # Base URL and endpoint paths
    │   └── TestData.java          # Test data (random user data, admin credentials)
    ├── PayloadBuilder/            # Builds the JSON request bodies
    │   ├── RegisterUserPayload.java
    │   ├── LoginUserPayload.java
    │   └── UpdateUserRolePayload.java
    ├── RequestBuilder/            # Sends the API requests
    │   ├── RegisterUserRequestBuilder.java
    │   ├── LoginUserRequestBuilder.java
    │   └── UpdateUserRoleRequestBuilder.java
    └── Tests/
        └── NdosiApiTest.java      # The test cases
```

---

## How the framework works

The code is split into layers. Each layer has one job, which keeps the tests short and easy to change.

| Layer | Folder | Job |
|-------|--------|-----|
| Tests | `Tests` | Decide what to check. Call request builders and assert on the results. |
| Request builders | `RequestBuilder` | Send the HTTP request and keep values needed later (IDs, tokens). |
| Payload builders | `PayloadBuilder` | Build the JSON body for a request. |
| Commons | `Commons` | Hold URLs and test data in one place. |

### How data moves between tests

The tests depend on each other. A value from one step is stored in a `static` field and used by the next step:

| Step | Value stored | Used by |
|------|--------------|---------|
| Register | User ID, email, password | Approve, role update, new user login |
| Admin login | Admin token | Approve and role update (`Authorization: Bearer <token>`) |
| Approve | Approval status | Assertion in the test |
| Role update | Success message | Assertion in the test |
| New user login | Email and role | Assertions in the test |

### Reusing the login request

`LoginUserRequestBuilder` has one private `login(email, password)` method. Both the admin login and the new user login call it, so the login request is written only once.

---

## Prerequisites

- **JDK 21** (`java -version` should show 21)
- **Maven 3.8+** (`mvn -version`)
- **Git**
- Internet access to `www.ndosiautomation.co.za`. Disconnect any VPN or proxy that blocks the site.
- Optional: IntelliJ IDEA with the TestNG plugin

---

## Getting started

```bash
# 1. Clone the repository
git clone <your-repository-url>
cd Gift_Final_Assessment_API_Nov2026

# 2. Download dependencies and compile
mvn test-compile
```

If `mvn test-compile` finishes with `BUILD SUCCESS`, you are ready to run the tests.

---

## Running the tests

### From the command line

```bash
mvn test
```

### From IntelliJ IDEA

Right-click `NdosiApiTest` (or click the green arrow next to the class name) and choose **Run 'NdosiApiTest'**.

> **Important:** run the whole class, not a single test method. The tests depend on each other (see below), so running one method alone makes TestNG fail with *"depends on method ... which is not annotated with @Test or not included"*.

---

## Test scenarios

All tests are in `Tests/NdosiApiTest.java` and run in this order:

| # | Test | Depends on | What it checks |
|---|------|------------|----------------|
| 1 | `testRegister` | none | Status `201`. A user ID is returned. |
| 2 | `testLogin` | `testRegister` | Admin login returns status `200` and a token. |
| 3 | `testApproveRegisteredUser` | `testLogin` | Status `200`. Approval status is `approved`. |
| 4 | `testUpdateUserRole` | `testApproveRegisteredUser` | Status `200`. Message is `User role updated successfully`. |
| 5 | `testNewUserLogin` | `testUpdateUserRole` | New user can log in (status `200`) and the role is `admin`. |

If a test fails, the tests after it are **skipped**. That is intended, because they need the earlier results.

---

## API endpoints covered

Base URL: `https://www.ndosiautomation.co.za/APIDEV/`

| Method | Endpoint | Purpose | Auth |
|--------|----------|---------|------|
| POST | `/register` | Register a new user | None |
| POST | `/login` | Log in and receive a token | None |
| PUT | `/admin/users/{userId}/approve` | Approve a registered user | Admin Bearer token |
| PUT | `/admin/users/{userId}/role` | Change a user's role | Admin Bearer token |

Endpoint paths are defined in `Commons/BasePath.java`.

---

## CI/CD pipeline

The pipeline is defined in `.github/workflows/ndosiAPI-ci.yml` and uses GitHub Actions.

### When it runs

- On every **push** and **pull request**
- **Manually**, from the Actions tab (`workflow_dispatch`)
- **Every night at midnight South African time**

The schedule uses the cron `0 22 * * *`. GitHub schedules run in UTC, and South Africa (SAST) is UTC+2 with no daylight saving, so 22:00 UTC is 00:00 SAST. Scheduled runs only start from the default branch and can be delayed by a few minutes.

### Jobs

| Job | What it does |
|-----|--------------|
| `build` | Sets up Java 21 and runs `mvn test-compile` |
| `api-test` | Runs after `build` and executes `mvn test`, then uploads reports |

A new run on the same branch cancels any older run still in progress.

---

## Test reports

After a run, reports are in:

- `target/surefire-reports/` (Maven Surefire reports)
- `test-output/` (TestNG HTML reports, if generated)

In GitHub, open the run and download the **api-test-results** artifact from the bottom of the page. Artifacts are kept for 7 days.

---

## Troubleshooting

| Problem | Likely cause | Fix |
|---------|--------------|-----|
| `java.net.ConnectException` | VPN, proxy or firewall blocking the site | Disconnect the VPN, or run `Test-NetConnection www.ndosiautomation.co.za -Port 443` in PowerShell |
| `testX() is depending on method ... not included` | A single dependent test was run on its own | Run the whole `NdosiApiTest` class |
| `401 Invalid email or password` for the new user | Wrong credentials, or the user was not saved | Make sure `testRegister` ran and passed first |
| `Cannot resolve method 'getString(String)'` in IntelliJ | IDE index out of date | Maven tool window, then **Reload All Maven Projects**, or **File > Invalidate Caches** |
| Token or ID is `null` | Wrong JSON path | Check the response. The admin token is at `data.token`, and the user is at `data.user.*` on login |
| Registration returns an error | Email already used, or the group ID is no longer valid | Check `groupID` in `TestData.java` |

---

## Security notes

- `TestData.java` contains the admin email and password in plain text. Do not use real production credentials.
- Request logging (`.log().all()`) prints passwords and tokens. In CI these show up in the Actions logs. For a shared repository, move credentials to **GitHub Secrets** and remove or reduce the logging.
