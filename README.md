# Loan Processing POC: Event-Driven Orchestration

## 📖 Overview

This project demonstrates a **Distributed Orchestration Architecture** for a Loan Processing System using **Netflix Conductor**.

Unlike traditional monolithic processes or direct peer-to-peer microservice calls, this system uses the **Worker Pattern**. We have three physically separate microservices that "poll" for work, execute business logic, and return results. This ensures **Decoupling**, **Scalability**, and **Resilience**.

## 🏗 Architecture Components

* **Orchestrator:** Netflix Conductor (Orkes Community Docker Image).
* **Trigger:** Spring Boot REST Controller (Located in the User Service).
* **Microservices (3 Independent Spring Boot Apps):**
* **User Service (Port 8081):** Fetches user profile/KYC data (Simulated DB) and acts as the API Gateway.
* **Loan Service (Port 8082):** Executes the Drools-style logic to evaluate eligibility.
* **Notification Service (Port 8083):** Handles downstream alerts (Email/SMS simulation).


* **External Integration:** HTTP System Task (Simulates calling a 3rd Party Credit Bureau).

---

## 🚀 Setup & Execution Guide

### 1. Start Infrastructure (Docker)

We use a standalone Docker image for the Conductor Server and UI.

```bash
# Navigate to the resources folder
cd res

# Start the containers
docker compose up -d

# Verify the UI is running at:
# http://localhost:5000

```

### 2. Register Definitions

You must register the "Blueprints" (Tasks and Workflow) with the server before running the code.

*Note: Since the Docker container uses memory persistence, you must run this every time you restart Docker.*

```bash
# In the 'res' folder
curl -X POST -H "Content-Type: application/json" -d @tasks.json http://localhost:8080/api/metadata/taskdefs
curl -X POST -H "Content-Type: application/json" -d @workflow.json http://localhost:8080/api/metadata/workflow

```

### 3. Run Workers (3 Terminals)

You need to start all three microservices. You can run them via your IDE or separate terminals.

**Terminal 1: User Service**

```bash
# Runs on Port 8081 (Contains the FetchUserWorker & LoanController)
cd user-service
mvn spring-boot:run

```

**Terminal 2: Loan Service**

```bash
# Runs on Port 8082 (Contains the LoanEligibilityWorker)
cd loan-service
mvn spring-boot:run

```

**Terminal 3: Notification Service**

```bash
# Runs on Port 8083 (Contains the NotificationWorker)
cd notification-service
mvn spring-boot:run

```

*Ensure each `application.properties` defines the correct `server.port`.*

### 4. Trigger the Workflow

You can start the process using the REST API exposed by the **User Service (Port 8081)**.

**Option A: Using CLI / Terminal**

```bash
curl -X POST http://localhost:8081/apply \
     -H "Content-Type: application/json" \
     -d '{"accountId": "user_123"}'

```

**Option B: Using Postman**

* **Method:** `POST`
* **URL:** `http://localhost:8081/apply`
* **Body (JSON):** `{"accountId": "user_123"}`

**Option C: Using Conductor UI**

* Go to **Run Workflow**.
* Select `loan_processing_poc`.
* **Version:** Select the latest version available.
* Input JSON: `{"accountId": "user_123"}`.

---

## 🧪 Testing Scenarios

### Scenario 1: The Happy Path (Auto-Approval + Manual Resume)

* **Condition:** User has a high credit score (>700).
* **Flow:**
1. **Parallel Fetch:** User Service (8081) & Credit Bureau (HTTP) fetch data simultaneously.
2. **Decision:** Loan Service (8082) calculates Score 765 → **Approved**.
3. **Wait State:** Workflow pauses at `wait_for_manager`.
4. **Resume:** You manually complete the task using the "Manager API" (See below).
5. **Notification:** Notification Service (8083) sends "Congratulations" email.



### Scenario 2: The SLA Breach (Timer)

* **Condition:** Manager forgets to approve the loan.
* **Action:** Trigger the workflow and **do nothing**.
* **Result:**
1. Workflow pauses at `wait_for_manager`.
2. Wait **30 seconds**.
3. **Timer Fires:** The system automatically completes the task to enforce the SLA.
4. **Notification:** Email sent automatically.



## 🔧 How to Manually Approve (Resume Workflow)

When the workflow is in the `wait_for_manager` state (Status: RUNNING):

1. Open the Workflow in the **UI** (`http://localhost:5000`).
2. Click on the **`wait_for_manager`** box.
3. Copy the **Task ID** from the side panel.
4. Run this command to simulate a Manager's approval:

```bash
curl -X POST http://localhost:8080/api/tasks \
     -H "Content-Type: application/json" \
     -d '{
           "workflowInstanceId": "YOUR_WORKFLOW_ID_HERE",
           "taskId": "YOUR_TASK_ID_HERE",
           "status": "COMPLETED",
           "outputData": {
             "managerComment": "Approved manually"
           }
         }'

```