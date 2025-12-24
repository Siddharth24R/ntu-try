# Docker Build Error Fix - "pom.xml not found"

**Date**: December 13, 2025
**Status**: ✅ FIXED

---

## Problem

When building the Docker image using `docker-compose build`, the build failed with:

```
failed to calculate checksum of ref: "/pom.xml": not found
```

The error occurred at the line `COPY pom.xml .` in the Dockerfile.

---

## Root Cause

The `pom.xml` file was **missing** from the `loadbalancer-backend/` directory.

The directory structure was:
```
loadbalancer-backend/
├── Dockerfile
└── src/
```

But the Dockerfile expected:
```
loadbalancer-backend/
├── Dockerfile
├── pom.xml      <-- MISSING!
└── src/
```

---

## Solution

Created the missing `loadbalancer-backend/pom.xml` file with all required dependencies:

- Spring Boot 3.2.1
- Spring Data JPA
- MySQL Connector
- Lombok
- Eclipse Paho MQTT
- JSch (SSH library)
- Spring Boot Actuator
- Validation API

---

## Additional Fixes

While fixing the build, discovered and fixed several compilation errors:

### 1. FileEntity - Missing Fields
**Problem**: Controller referenced `setFileName()`, `setFileType()`, `setUserId()`, `setEncrypted()` but entity had different field names.

**Fix**: Updated FileEntity.java:
- Changed `filename` → `fileName`
- Added `fileType` field
- Added `userId` field
- Changed `encryptionEnabled` → `encrypted`

### 2. ServerEntity - Missing Field
**Problem**: Controller referenced `getMaxConnections()` / `setMaxConnections()` but field didn't exist.

**Fix**: Added `maxConnections` field to ServerEntity.java:
```java
@Column(name = "max_connections")
private Integer maxConnections = 100;
```

### 3. FileChunkService - Unnecessary Try-Catch
**Problem**: IOException was caught but never thrown by `ByteArrayOutputStream.write()`.

**Fix**: Removed unnecessary try-catch block around output.write() call.

---

## Verification

Build completed successfully:

```bash
$ docker images | grep loadbalancer
cloud-loadbalance-loadbalancer   latest      2a9c65f7361f   45 seconds ago   469MB
```

---

## How to Build

### Build Single Service
```bash
docker-compose build loadbalancer
```

### Build All Services
```bash
docker-compose build
```

### Build and Start
```bash
docker-compose up -d
```

---

## Docker Compose Context Configuration

The build context in `docker-compose.yml` is correctly configured:

```yaml
loadbalancer:
  build:
    context: ./loadbalancer-backend  # Build context
    dockerfile: Dockerfile            # Dockerfile location
```

This means:
- Docker looks for files relative to `./loadbalancer-backend/`
- The Dockerfile is at `./loadbalancer-backend/Dockerfile`
- When Dockerfile says `COPY pom.xml .`, it looks for `./loadbalancer-backend/pom.xml`

---

## Key Takeaway

**Always ensure all files referenced by COPY commands exist in the build context directory before building the Docker image!**

Check your directory structure:
```bash
ls -la loadbalancer-backend/
# Should show:
# - Dockerfile
# - pom.xml
# - src/
```

---

## Status: ✅ RESOLVED

All files are now in place and the Docker build succeeds without errors.
