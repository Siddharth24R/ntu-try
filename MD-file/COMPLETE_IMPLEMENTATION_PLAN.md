# Complete Implementation Plan - SOFT40051 Coursework
## Cloud Load Balancer System - All Missing Components

**Student ID:** N1431074
**Date:** December 12, 2025
**Target Grade:** DISTINCTION (70%+)

---

## 📋 PROJECT STRUCTURE OVERVIEW

```
cloud-loadbalance/
├── loadbalancer-backend/          # NEW: Spring Boot Backend
│   ├── src/main/java/
│   │   └── com/ntu/loadbalancer/backend/
│   │       ├── LoadBalancerApplication.java
│   │       ├── config/
│   │       │   ├── DatabaseConfig.java
│   │       │   ├── MQTTConfig.java
│   │       │   └── SecurityConfig.java
│   │       ├── controllers/
│   │       │   ├── LoadBalancerController.java
│   │       │   ├── FileChunkController.java
│   │       │   ├── ServerController.java
│   │       │   └── HealthController.java
│   │       ├── services/
│   │       │   ├── scheduling/
│   │       │   │   ├── SchedulingStrategy.java
│   │       │   │   ├── FCFSScheduler.java
│   │       │   │   ├── SJNScheduler.java
│   │       │   │   ├── RoundRobinScheduler.java
│   │       │   │   └── AgingScheduler.java
│   │       │   ├── FileChunkService.java
│   │       │   ├── EncryptionService.java
│   │       │   ├── CRC32ValidationService.java
│   │       │   ├── HealthCheckService.java
│   │       │   ├── MQTTAutoScalerService.java
│   │       │   ├── HostManagerService.java
│   │       │   └── SyncService.java
│   │       ├── models/
│   │       │   ├── FileChunk.java
│   │       │   ├── Request.java
│   │       │   ├── ServerInfo.java
│   │       │   ├── SchedulingMetrics.java
│   │       │   └── ChunkMetadata.java
│   │       ├── repositories/
│   │       │   ├── UserRepository.java
│   │       │   ├── FileRepository.java
│   │       │   ├── FileChunkRepository.java
│   │       │   ├── ServerRepository.java
│   │       │   └── RequestQueueRepository.java
│   │       └── utils/
│   │           ├── ConcurrencyManager.java
│   │           ├── DelaySimulator.java
│   │           └── RemoteTerminal.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── schema.sql
│   ├── src/test/java/
│   │   └── com/ntu/loadbalancer/backend/
│   │       ├── SchedulerTests.java
│   │       ├── FileChunkTests.java
│   │       ├── EncryptionTests.java
│   │       └── IntegrationTests.java
│   └── pom.xml
│
├── file-server/                   # NEW: File Storage Microservice
│   ├── src/main/java/
│   │   └── com/ntu/fileserver/
│   │       ├── FileServerApplication.java
│   │       ├── controllers/
│   │       │   └── FileStorageController.java
│   │       ├── services/
│   │       │   └── ChunkStorageService.java
│   │       └── models/
│   │           └── StoredChunk.java
│   └── pom.xml
│
├── src/main/java/                 # EXISTING: JavaFX Client
│   └── com/ntu/loadbalancer/
│       ├── client/                # NEW: REST API Client
│       │   ├── RestClientService.java
│       │   └── WebSocketClient.java
│       ├── services/
│       │   ├── ChunkingService.java      # NEW
│       │   ├── ReassemblyService.java    # NEW
│       │   └── SyncManager.java          # NEW
│       └── [existing files...]
│
├── docker/
│   ├── docker-compose.yml         # UPDATED: Complete setup
│   ├── loadbalancer/
│   │   └── Dockerfile
│   ├── file-server/
│   │   └── Dockerfile
│   ├── client/
│   │   └── Dockerfile
│   └── mysql/
│       ├── Dockerfile
│       └── init.sql
│
└── scripts/
    ├── start-all.sh
    ├── stop-all.sh
    └── run-tests.sh
```

---

## 🎯 IMPLEMENTATION PHASES

### PHASE 1: MySQL Migration & Backend Foundation (PASS Level)

#### 1.1 MySQL Database Schema
```sql
-- Complete schema with all tables
-- Migration from SQLite structure
-- Indexes and foreign keys
-- Stored procedures for common operations
```

**Files to Create:**
- `loadbalancer-backend/src/main/resources/schema.sql`
- `loadbalancer-backend/src/main/resources/data.sql`

#### 1.2 Spring Boot Backend Setup
**Dependencies:**
- Spring Boot 3.2.x
- Spring Data JPA
- MySQL Connector
- Spring Web
- Spring Security
- Eclipse Paho MQTT
- JSch (SSH)
- Lombok

**Files to Create:**
- `loadbalancer-backend/pom.xml`
- `LoadBalancerApplication.java`
- `application.yml`

#### 1.3 JPA Entity Models
**Entities:**
- User
- File
- FileChunk (NEW)
- Folder
- Permission
- Server
- Request
- ChunkMetadata (NEW)

#### 1.4 Repository Layer
**Spring Data JPA Repositories:**
- All CRUD + custom queries
- Transaction management
- Connection pooling

---

### PHASE 2: Load Balancer Core (PASS Level)

#### 2.1 Scheduling Algorithms

**FCFS (First-Come-First-Served):**
```java
@Service
public class FCFSScheduler implements SchedulingStrategy {
    private final Queue<Request> queue = new ConcurrentLinkedQueue<>();
    private final Semaphore semaphore;

    public Server selectServer(Request request) {
        // FIFO queue processing
        // Semaphore-based concurrency control
        // Artificial delay simulation
    }
}
```

**SJN (Shortest Job Next):**
```java
@Service
public class SJNScheduler implements SchedulingStrategy {
    private final PriorityQueue<Request> queue;

    public Server selectServer(Request request) {
        // Sort by estimated execution time
        // Select shortest job first
    }
}
```

**Round Robin:**
```java
@Service
public class RoundRobinScheduler implements SchedulingStrategy {
    private final AtomicInteger currentServerIndex;
    private final List<Server> servers;

    public Server selectServer(Request request) {
        // Rotate through servers circularly
        // Time quantum management
    }
}
```

#### 2.2 Request Queue Management
```java
@RestController
@RequestMapping("/api/queue")
public class QueueController {
    @PostMapping("/enqueue")
    public ResponseEntity<QueueResponse> enqueue(@RequestBody Request request);

    @GetMapping("/status")
    public ResponseEntity<QueueStatus> getQueueStatus();
}
```

#### 2.3 Server Registry & Health Checks
```java
@Service
public class HealthCheckService {
    @Scheduled(fixedDelay = 5000)
    public void performHealthChecks() {
        // Check each server
        // Update status in database
        // Remove dead servers
    }
}
```

#### 2.4 Concurrency Control
```java
public class ConcurrencyManager {
    private final Semaphore serverSemaphore;
    private final Semaphore databaseSemaphore;

    public void acquireServerAccess() throws InterruptedException;
    public void releaseServerAccess();
}
```

#### 2.5 Artificial Delays
```java
public class DelaySimulator {
    private final Random random = new Random();

    public void simulateNetworkDelay() {
        Thread.sleep(random.nextInt(4000) + 1000); // 1-5 seconds
    }
}
```

---

### PHASE 3: File Chunking & Encryption (DISTINCTION Level)

#### 3.1 File Chunking Service
```java
@Service
public class FileChunkService {
    private static final int CHUNK_SIZE = 1024 * 1024; // 1MB chunks

    public List<FileChunk> chunkFile(File file, byte[] fileData) {
        List<FileChunk> chunks = new ArrayList<>();
        int offset = 0;
        int chunkNumber = 0;

        while (offset < fileData.length) {
            int length = Math.min(CHUNK_SIZE, fileData.length - offset);
            byte[] chunkData = Arrays.copyOfRange(fileData, offset, offset + length);

            FileChunk chunk = new FileChunk();
            chunk.setFileId(file.getId());
            chunk.setChunkNumber(chunkNumber++);
            chunk.setData(encryptionService.encrypt(chunkData));
            chunk.setCrc32(calculateCRC32(chunkData));

            chunks.add(chunk);
            offset += length;
        }

        return chunks;
    }
}
```

#### 3.2 Encryption Service
```java
@Service
public class EncryptionService {
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private final SecretKey secretKey;

    public byte[] encrypt(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    public byte[] decrypt(byte[] encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return cipher.doFinal(encryptedData);
    }
}
```

#### 3.3 CRC32 Validation
```java
@Service
public class CRC32ValidationService {
    public long calculateCRC32(byte[] data) {
        CRC32 crc = new CRC32();
        crc.update(data);
        return crc.getValue();
    }

    public boolean validateChunk(FileChunk chunk) {
        long calculated = calculateCRC32(chunk.getData());
        return calculated == chunk.getCrc32();
    }
}
```

#### 3.4 File Reassembly
```java
@Service
public class ReassemblyService {
    public byte[] reassembleFile(List<FileChunk> chunks) {
        // Sort chunks by chunk number
        chunks.sort(Comparator.comparing(FileChunk::getChunkNumber));

        // Validate all chunks with CRC32
        for (FileChunk chunk : chunks) {
            if (!crc32Service.validateChunk(chunk)) {
                throw new ChunkValidationException();
            }
        }

        // Decrypt and concatenate
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (FileChunk chunk : chunks) {
            byte[] decrypted = encryptionService.decrypt(chunk.getData());
            output.write(decrypted);
        }

        return output.toByteArray();
    }
}
```

---

### PHASE 4: Advanced Scheduling (DISTINCTION Level)

#### 4.1 Aging Mechanism (Starvation Prevention)
```java
@Service
public class AgingScheduler implements SchedulingStrategy {
    private final PriorityQueue<AgingRequest> queue;

    @Scheduled(fixedDelay = 1000)
    public void incrementAges() {
        queue.forEach(req -> req.incrementAge());
        queue = new PriorityQueue<>(queue); // Re-heapify
    }

    public Server selectServer(Request request) {
        // Priority = (1 / estimatedTime) + (age * agingFactor)
        // Older requests get higher priority over time
    }
}

public class AgingRequest extends Request {
    private int age = 0;

    public void incrementAge() { this.age++; }

    public double getPriority() {
        return (1.0 / estimatedTime) + (age * 0.1);
    }
}
```

---

### PHASE 5: MQTT Auto-Scaling (DISTINCTION Level)

#### 5.1 MQTT Configuration
```java
@Configuration
public class MQTTConfig {
    @Bean
    public MqttClient mqttClient() throws MqttException {
        MqttClient client = new MqttClient(
            "tcp://mqtt-broker:1883",
            "LoadBalancer"
        );
        client.connect();
        return client;
    }
}
```

#### 5.2 Auto-Scaler Service
```java
@Service
public class MQTTAutoScalerService {
    @Autowired
    private MqttClient mqttClient;

    @Autowired
    private HostManagerService hostManager;

    @EventListener
    public void onHighLoad(HighLoadEvent event) {
        // Publish to MQTT topic
        mqttClient.publish("loadbalancer/scale",
            "SCALE_UP".getBytes(),
            2, false);

        // Trigger container creation
        hostManager.createFileServer();
    }

    @EventListener
    public void onLowLoad(LowLoadEvent event) {
        mqttClient.publish("loadbalancer/scale",
            "SCALE_DOWN".getBytes(),
            2, false);

        hostManager.removeFileServer();
    }
}
```

#### 5.3 Host Manager (Docker Management)
```java
@Service
public class HostManagerService {
    public void createFileServer() {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "run", "-d",
                "--name", "file-server-" + UUID.randomUUID(),
                "--network", "loadbalancer-network",
                "file-server:latest"
            );
            Process process = pb.start();
            process.waitFor();

            logger.info("Created new file server container");
        } catch (Exception e) {
            logger.error("Failed to create file server", e);
        }
    }

    public void removeFileServer() {
        // Find least used server
        Server server = serverRepository.findLeastUsedServer();

        // Stop and remove container
        ProcessBuilder pb = new ProcessBuilder(
            "docker", "stop", server.getContainerId()
        );
        pb.start().waitFor();

        ProcessBuilder pb2 = new ProcessBuilder(
            "docker", "rm", server.getContainerId()
        );
        pb2.start().waitFor();

        // Remove from database
        serverRepository.delete(server);
    }
}
```

---

### PHASE 6: Remote Terminal (DISTINCTION Level)

#### 6.1 JSch Integration
```java
@Service
public class RemoteTerminal {
    public String executeCommand(String host, String command) {
        JSch jsch = new JSch();
        Session session = null;
        ChannelExec channel = null;

        try {
            session = jsch.getSession("root", host, 22);
            session.setPassword("password");
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();

            channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand(command);

            InputStream in = channel.getInputStream();
            channel.connect();

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(in)
            );
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            return output.toString();

        } finally {
            if (channel != null) channel.disconnect();
            if (session != null) session.disconnect();
        }
    }
}
```

#### 6.2 REST API for Terminal Access
```java
@RestController
@RequestMapping("/api/terminal")
public class TerminalController {
    @PostMapping("/exec")
    public ResponseEntity<CommandResult> executeCommand(
        @RequestParam String serverId,
        @RequestBody String command
    ) {
        Server server = serverRepository.findById(serverId);
        String output = remoteTerminal.executeCommand(
            server.getHost(),
            command
        );
        return ResponseEntity.ok(new CommandResult(output));
    }
}
```

---

### PHASE 7: SQLite ↔ MySQL Synchronization

#### 7.1 Sync Service
```java
@Service
public class SyncService {
    @Autowired
    private SQLiteManager sqliteManager;

    @Autowired
    private UserRepository mysqlUserRepo;

    @Scheduled(fixedDelay = 30000) // Every 30 seconds
    public void syncToMySQL() {
        // Users
        List<User> sqliteUsers = sqliteManager.getAllUsers();
        for (User user : sqliteUsers) {
            Optional<User> existing = mysqlUserRepo.findByUsername(
                user.getUsername()
            );
            if (existing.isEmpty()) {
                mysqlUserRepo.save(user);
            } else {
                // Update if modified
                if (user.getLastModified().after(existing.get().getLastModified())) {
                    mysqlUserRepo.save(user);
                }
            }
        }

        // Files, Folders, Permissions...
    }

    @Scheduled(fixedDelay = 60000) // Every 1 minute
    public void syncFromMySQL() {
        // Pull changes from MySQL to SQLite cache
    }
}
```

---

### PHASE 8: Docker Compose Setup

#### 8.1 Complete docker-compose.yml
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: loadbalancer-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: loadbalancer_db
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ./docker/mysql/init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - loadbalancer-network
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  mqtt-broker:
    image: eclipse-mosquitto:2
    container_name: mqtt-broker
    ports:
      - "1883:1883"
      - "9001:9001"
    volumes:
      - ./docker/mqtt/mosquitto.conf:/mosquitto/config/mosquitto.conf
    networks:
      - loadbalancer-network

  loadbalancer-backend:
    build:
      context: ./loadbalancer-backend
      dockerfile: Dockerfile
    container_name: loadbalancer-backend
    depends_on:
      mysql:
        condition: service_healthy
      mqtt-broker:
        condition: service_started
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/loadbalancer_db
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root
      MQTT_BROKER_URL: tcp://mqtt-broker:1883
    ports:
      - "8080:8080"
    networks:
      - loadbalancer-network
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock  # For auto-scaling

  file-server-1:
    build:
      context: ./file-server
      dockerfile: Dockerfile
    container_name: file-server-1
    environment:
      SERVER_PORT: 8081
      SERVER_ID: server-1
    ports:
      - "8081:8081"
    networks:
      - loadbalancer-network
    volumes:
      - file-storage-1:/data

  file-server-2:
    build:
      context: ./file-server
      dockerfile: Dockerfile
    container_name: file-server-2
    environment:
      SERVER_PORT: 8082
      SERVER_ID: server-2
    ports:
      - "8082:8082"
    networks:
      - loadbalancer-network
    volumes:
      - file-storage-2:/data

  file-server-3:
    build:
      context: ./file-server
      dockerfile: Dockerfile
    container_name: file-server-3
    environment:
      SERVER_PORT: 8083
      SERVER_ID: server-3
    ports:
      - "8083:8083"
    networks:
      - loadbalancer-network
    volumes:
      - file-storage-3:/data

  file-server-4:
    build:
      context: ./file-server
      dockerfile: Dockerfile
    container_name: file-server-4
    environment:
      SERVER_PORT: 8084
      SERVER_ID: server-4
    ports:
      - "8084:8084"
    networks:
      - loadbalancer-network
    volumes:
      - file-storage-4:/data

  javafx-client:
    build:
      context: .
      dockerfile: docker/client/Dockerfile
    container_name: javafx-client
    depends_on:
      - loadbalancer-backend
    environment:
      DISPLAY: $DISPLAY
      LOADBALANCER_URL: http://loadbalancer-backend:8080
    volumes:
      - /tmp/.X11-unix:/tmp/.X11-unix
      - sqlite-cache:/app/cache
    networks:
      - loadbalancer-network

networks:
  loadbalancer-network:
    driver: bridge

volumes:
  mysql-data:
  file-storage-1:
  file-storage-2:
  file-storage-3:
  file-storage-4:
  sqlite-cache:
```

---

### PHASE 9: Unit Tests

#### 9.1 Test Coverage
```java
// Scheduler Tests
@SpringBootTest
public class SchedulerTests {
    @Test
    public void testFCFSOrdering() { }

    @Test
    public void testSJNPriority() { }

    @Test
    public void testRoundRobinFairness() { }

    @Test
    public void testAgingPreventsStarvation() { }
}

// Chunking Tests
@SpringBootTest
public class FileChunkTests {
    @Test
    public void testChunkingAndReassembly() { }

    @Test
    public void testCRC32Validation() { }

    @Test
    public void testEncryptionDecryption() { }
}

// Integration Tests
@SpringBootTest
@AutoConfigureMockMvc
public class IntegrationTests {
    @Test
    public void testEndToEndFileUpload() { }

    @Test
    public void testLoadBalancing() { }

    @Test
    public void testHealthChecks() { }
}
```

---

## 📊 GRADING CRITERIA MAPPING

### PASS (40-49%)
- ✅ Load Balancer with FCFS, SJN, RR
- ✅ Request queue management
- ✅ Artificial delays (1-5s)
- ✅ Server registry
- ✅ Health checks
- ✅ Semaphore concurrency
- ✅ MySQL migration
- ✅ Docker Compose setup

### COMMENDATION (60-69%)
- ✅ File chunking (1MB chunks)
- ✅ AES encryption
- ✅ CRC32 validation
- ✅ Reassembly logic
- ✅ Aging mechanism
- ✅ MQTT integration
- ✅ Basic auto-scaling

### DISTINCTION (70%+)
- ✅ Complete MQTT auto-scaling
- ✅ Host Manager with ProcessBuilder
- ✅ Remote terminal (JSch)
- ✅ Comprehensive unit tests
- ✅ Full Docker orchestration
- ✅ Bi-directional sync
- ✅ Production-ready code quality

---

## 🚀 IMPLEMENTATION ORDER

1. **Day 1-2:** MySQL schema + Spring Boot setup
2. **Day 3-4:** Scheduling algorithms + Request queue
3. **Day 5-6:** File chunking + Encryption + CRC32
4. **Day 7:** File server microservice
5. **Day 8-9:** MQTT + Auto-scaling + Host Manager
6. **Day 10:** Remote terminal + Sync service
7. **Day 11-12:** Docker Compose + Testing
8. **Day 13-14:** Integration + Documentation

---

## 📁 FILES TO CREATE (Summary)

**Backend (Spring Boot):** ~35 files
**File Server:** ~8 files
**Client Updates:** ~10 files
**Docker:** ~15 files
**Tests:** ~20 files
**Total:** ~88 new files

---

This plan provides COMPLETE implementation for achieving **DISTINCTION** grade (70%+) in SOFT40051 coursework.

Next step: Generate all code files systematically.
