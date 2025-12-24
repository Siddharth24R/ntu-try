# SOFT40051 – Advanced Software Engineering
## Coursework Specification (MD Version)

> **Source**: NTU Coursework Assessment Specification (PDF)
>
> **Purpose of this file**: This Markdown file is a structured, developer‑friendly version of the official NTU coursework brief. It is intended for **project planning, self‑assessment, and AI assistance**, not as a submission document.

---

## 1. Module Overview

- **Module Code:** SOFT40051  
- **Module Title:** Advanced Software Engineering  
- **Assessment Type:** Individual Coursework (100%)  
- **Deadline:** 15 January 2026 – 2:30pm (UK time)  
- **Submission Method:** NOW Dropbox (Presentation + Source Code)  
- **Live Demo:** **Mandatory – failure results in module failure**

---

## 2. Learning Outcomes Assessed

This coursework assesses the following Module Learning Outcomes (MLOs):

- **MLO1:** Advanced understanding of software solutions using high‑level languages
- **MLO2:** Advanced software implementation principles (procedural & OO)
- **MLO3:** Judgement in selecting procedural vs OO constructs
- **MLO4:** Expertise in OO software design and tool selection
- **MLO5:** Ability to design, implement, and document a robust software system
- **MLO6:** Advanced use of software development tools

---

## 3. Assessment Scenario

You must design and implement a **cloud load balancer and simulated cloud infrastructure** using **Java and Docker**.

### Required Containers (Target‑Dependent)

- JavaFX GUI + SQLite container
- Load Balancer container
- MySQL database container
- File storage container(s):
  - Pass: 1 container
  - Commendation: 2+ containers
  - Distinction: 4 containers

---

## 4. Core Functional Requirements (PASS LEVEL)

### User Management
- Login / Logout
- Create users (minimum 1‑character credentials allowed)
- Delete users (admin only)
- Update password (encrypted)
- Default admin account: `admin / admin`

### User Roles
- STANDARD user
- ADMIN user (can manage users)

### File Management
- Create files
- Update files
- Delete files
- Upload / Download files

### Databases
- **SQLite:** local session data & temporary metadata
- **MySQL:** remote storage of users, file metadata, ACLs

### GUI
- JavaFX interface (SceneBuilder required)
- Must be intuitive and functional

---

## 5. COMMENDATION‑LEVEL REQUIREMENTS

### Load Balancer

- Implement **at least 3 scheduling algorithms**:
  - FCFS
  - SJN
  - Round Robin
  - (others optional)

- Artificial latency: **1–5 seconds**
- Health‑check mechanism for file containers

### File Handling

- File partitioning
- Encryption of chunks
- CRC32 validation
- File reconstruction

### Concurrency

- Semaphores for upload/download/delete
- Aging mechanism to prevent starvation

### Host Manager

- Java `ProcessBuilder`
- Starts/stops Docker containers

### Remote Terminal

- JSch‑based SSH access to containers

---

## 6. DISTINCTION‑LEVEL REQUIREMENTS

- SQLite ↔ MySQL synchronisation
- Conflict resolution strategies
- MQTT‑based auto‑scaling
- Jenkins CI/CD container
- GitHub server container
- Elastic scalability of file storage

---

## 7. Tools & Constraints (STRICT)

### Mandatory

- **Language:** Java
- **GUI:** JavaFX (Swing is NOT allowed)
- **IDE:** NetBeans
- **Build:** Maven
- **Databases:** SQLite + MySQL
- **Containers:** Docker / Docker Compose

### Allowed Libraries

- BCrypt (password hashing)
- Eclipse Paho MQTT
- JSch (SSH)
- JUnit (testing)
- SLF4J / Logback (logging)

### Not Allowed / Not Expected

- ❌ Spring Boot
- ❌ Spring MVC / Spring Security
- ❌ Non‑Java GUI frameworks
- ❌ Fake data or fake services

---

## 8. Deliverables

### Mandatory Submissions

1. **Presentation PDF (max 6 slides)** – Draft
2. **Presentation PDF (max 6 slides)** – Final
3. **Zipped NetBeans Project(s)**

### Source Control

- Private Git repository on **https://olympus.ntu.ac.uk**
- Frequent commits expected

---

## 9. Live Demonstration (CRITICAL)

You must demonstrate:

- Concurrent file operations
- Load balancer effectiveness
- Container health handling
- Ownership and understanding of the system

Failure to demo = **FAIL MODULE**

---

## 10. Generative AI Usage Rules

### Traffic‑Light System

- 🟢 Grammar & spelling checks
- 🟠 Research, structuring, refactoring (must be acknowledged)
- 🔴 Generating full solutions, fake data, fake references

### Requirements

- Complete **GenAI Acknowledgement Form**
- Retain AI outputs as evidence
- You remain fully responsible for all work

---

## 11. Marking Overview

| Grade | Expectation |
|-----|------------|
| Pass | Core functionality, basic load balancer, working GUI |
| Commendation | Concurrency, multiple algorithms, containers |
| Distinction | Distributed system, scaling, CI/CD |

---

## 12. Professional Skills Developed

- Distributed systems
- Container orchestration
- Concurrency control
- Secure software design
- Version control
- Live technical presentation

---

## 13. Important Notes

- Presentation **must use NTU template**
- >6 slides = penalties
- System must compile in module Docker container
- You must understand and explain **your own code**

---

**This file is a Markdown translation of the NTU coursework brief and should be treated as a planning and reference document only.**

