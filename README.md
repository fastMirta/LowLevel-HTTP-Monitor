# Java HTTP/1.1 Server

A multi-threaded HTTP/1.1 server built from scratch in Java — no frameworks, no embedded containers. Handles concurrent persistent connections over TLS and supports full CRUD file operations.

![CI](https://github.com/<your-username>/http-server/actions/workflows/ci.yml/badge.svg)

---

## Features

- **TLS/HTTPS** — full SSL/TLS via Java `SSLContext` with a PKCS12 keystore; no third-party SSL library
- **Persistent connections** — HTTP keep-alive per the HTTP/1.1 spec; connection stays open until the client sends `Connection: close` or disconnects
- **Multi-threaded** — fixed thread pool via `ExecutorService`; multiple clients handled concurrently
- **Full CRUD file operations** — GET, POST, PUT, PATCH, DELETE on arbitrary files under a configurable working directory
- **Custom HTTP parser** — hand-written request parser with validation (method, HTTP version, headers, body length)
- **Request routing** — path-based routing to root, echo, and file handlers
- **Structured logging** — SLF4J + Logback throughout; no `System.out` in production paths

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Build | Maven |
| TLS | `javax.net.ssl.SSLContext` + PKCS12 keystore |
| Logging | SLF4J + Logback |
| Testing | JUnit 5 |

---

## Architecture

An incoming TCP connection is accepted by `Main` and submitted to a thread-pool worker as a `ConnectionHandler`. The handler reads the raw stream, passes it to `Parser` which validates and builds an `HttpRequest`, then `Router` matches the path to the right handler. The handler returns an `HttpResponse`, `ResponseBuilder` serialises it to wire format, and it's written back to the socket. The socket stays open for subsequent requests unless the client signals closure.

```
Client
  │
  ▼
Main (SSLServerSocket, accepts connections)
  │
  ▼
ConnectionHandler  (thread-pool worker, manages keep-alive loop)
  │
  ├─► Parser         (validates HTTP version, parses method/path/headers/body)
  │
  ├─► Router         (matches path → handler)
  │       ├── RootHandler   (/)
  │       ├── EchoHandler   (/echo/*)
  │       └── FileHandler   (/files/*)
  │
  └─► ResponseBuilder (serialises HttpResponse → raw HTTP string)
```

---

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/` | Returns `Hello, World!` |
| GET | `/echo/{message}` | Echoes the path segment back |
| GET | `/files/{name}` | Returns the file content |
| POST | `/files/{name}` | Creates a new file; `409 Conflict` if it already exists |
| PUT | `/files/{name}` | Creates or replaces a file |
| PATCH | `/files/{name}` | Appends to an existing file |
| DELETE | `/files/{name}` | Deletes an existing file |

---

## Setup

### Prerequisites

- Java 17
- Maven
- A PKCS12 keystore — generate a self-signed one with:

```bash
keytool -genkeypair -alias myserver -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore keystore.p12 -validity 365
```

### Environment variables

```bash
# The password you set when generating the keystore
export KEYSTORE_PASSWORD=your_password

# Absolute path to the directory that file operations read from and write to
export WORKING_DIRECTORY=/path/to/files
```

### Run

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.tamir.Main"
```

Server starts on port `4221`.

---

## Testing with curl

The `-k` flag is required because the server uses a self-signed certificate.

```bash
# Root
curl -k https://localhost:4221/

# Echo
curl -k https://localhost:4221/echo/hello

# File CRUD
curl -k -X POST  https://localhost:4221/files/test.txt -d "hello world"
curl -k           https://localhost:4221/files/test.txt
curl -k -X PUT   https://localhost:4221/files/test.txt -d "updated content"
curl -k -X PATCH https://localhost:4221/files/test.txt -d " appended"
curl -k -X DELETE https://localhost:4221/files/test.txt

# Keep-alive — both requests sent on the same TCP connection
curl -k --http1.1 https://localhost:4221/ https://localhost:4221/echo/test
```

---

## Running tests

```bash
mvn test
```

---

## Known limitations

- Uses a self-signed certificate — browsers will show a security warning
- Thread pool is fixed at 2 workers
- HTTP/1.1 only; no HTTP/2 or WebSocket support
- No compression (`Content-Encoding: gzip`) — planned