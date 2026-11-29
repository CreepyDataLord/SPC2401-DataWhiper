# KYUCampusGrade

**SPC 2401: Distributed Operating Systems, Kirinyaga University**
**Group 2: The DataWhiper**

KYUCampusGrade is a distributed grading service for the campus, built with Java RMI. A `GradeService` remote object on a server host stores marks per student and unit. Lecturer clients submit and publish marks. Student clients read their marks and subscribe to be notified when marks are published. A registry lets clients find the service by name, and many clients can connect at once.

## Features

| Area | What it does |
|------|--------------|
| Remote invocation | `submitMark`, `getMark`, `publishMarks`, `subscribe`, `unsubscribe` exposed through RMI |
| Validation | Marks must be 0 to 100; unknown student or unit raises `MarkNotFoundException` |
| Notification | Students subscribe with a **lease**; `publishMarks` pushes a callback to each subscriber |
| Concurrency | Thread-safe `MarkStore`; notifications run on a separate thread pool; no lock is held during a callback (avoids the deadlock in Section 4.2) |
| Resilience | Unreachable listeners are skipped and removed without stopping the others |
| Configuration | No hard-coded host or port: set with `-D` options or environment variables |

Still in progress: request-ID deduplication and client retry (6.4), automated tests (7.1 to 7.3), and performance benchmarks (7.4).

## Architecture

```
Lecturer client ──┐                        ┌── StudentListener (callback)
                  ├──► RMI Registry ──► GradeServiceImpl ──► MarkStore
Student client ───┘      (port 1099)            │
                                               └──► Notifier (lease table + thread pool)
```

| Package | Contents |
|---------|----------|
| `kyu.grade.common` | `GradeService`, `StudentListener`, exceptions, `Config` |
| `kyu.grade.server` | `MarkStore`, `Notifier`, `GradeServiceImpl`, `RegistryMain`, `ServerMain` |
| `kyu.grade.client` | `LecturerClient`, `StudentClient` |

## Repository layout

```
/src        Java source
/tests      JUnit tests
/docs       Report and diagrams
/evidence   Logs, screenshots, test output
README.md   Build and run steps
TEAM.md     Group name, members, roles
```

## Requirements

- JDK 21 or newer (developed on JDK 25)
- Optional: Maven 3.9+ (for `mvn test` once tests are added)

## Build

From the repository root (PowerShell):

```
mkdir target\classes -Force
javac -d target/classes (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Or use IntelliJ: **Maven panel → kyucampusgrade → Lifecycle → compile**.

## Run

Use a separate terminal for each step, in this order.

```
# 1. Registry
java -cp target/classes kyu.grade.server.RegistryMain

# 2. Server
java -cp target/classes kyu.grade.server.ServerMain

# 3. Student client (stays running and waits for notifications)
java -cp target/classes kyu.grade.client.StudentClient KYU001

# 4. Lecturer client
java -cp target/classes kyu.grade.client.LecturerClient submit KYU001 SPC2401 78
java -cp target/classes kyu.grade.client.LecturerClient publish SPC2401
```

The student terminal prints `[notification] marks published for SPC2401` and the student's mark.

Student client commands: `get <unit>`, `resub`, `quit`.

## Configuration

| Setting | Property | Environment variable | Default |
|---------|----------|----------------------|---------|
| Registry host | `-Dkyu.host` | `KYU_HOST` | `localhost` |
| Registry port | `-Dkyu.port` | `KYU_PORT` | `1099` |
| Service name | `-Dkyu.service` | | `GradeService` |
| Notifier threads | `-Dkyu.pool` | | `20` |
| Default lease (s) | `-Dkyu.lease` | | `3600` |

Example: `java -Dkyu.host=192.168.1.10 -cp target/classes kyu.grade.client.StudentClient KYU001`

## Team

See [TEAM.md](TEAM.md) for members, registration numbers and roles.

## Workflow

Work is done on feature branches and merged into `main` through reviewed pull requests. Tasks are tracked as GitHub Issues.
