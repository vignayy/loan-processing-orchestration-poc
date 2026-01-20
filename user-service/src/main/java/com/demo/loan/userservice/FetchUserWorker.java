package com.demo.loan.userservice;

import com.netflix.conductor.client.worker.Worker;
import com.netflix.conductor.common.metadata.tasks.Task;
import com.netflix.conductor.common.metadata.tasks.TaskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FetchUserWorker implements Worker {

    private static final Logger logger = LoggerFactory.getLogger(FetchUserWorker.class);

    @Override
    public String getTaskDefName() {
        return "fetch_user_details";
    }

    @Override
    public TaskResult execute(Task task) {
        TaskResult result = new TaskResult(task);
        String workflowId = task.getWorkflowInstanceId(); // Traceability

        logger.info("=================================================");
        logger.info("[User-Service] Worker Started | WorkflowID: {}", workflowId);

        // 1. Read Input
        String accountId = (String) task.getInputData().get("accountId");
        logger.info("[User-Service] Fetching profile for Account: {}", accountId);

        // 2. Simulate Database Lookup (Mock)
        if (accountId != null) {
            // DEMO NOTE: simulating a 500ms Database Latency
            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            result.setStatus(TaskResult.Status.COMPLETED);

            // Output Payload
            result.addOutputData("userName", "Vignay Bandari");
            result.addOutputData("creditScore", 765); // Change this to < 700 to test Rejection flow
            result.addOutputData("kycStatus", "VERIFIED");

            logger.info("[User-Service] Data Found: Name=Vignay Bandari, Score=765");
        } else {
            result.setStatus(TaskResult.Status.FAILED);
            result.setReasonForIncompletion("No accountId provided in input");
            logger.error("[User-Service] FAILED: Missing Input");
        }

        logger.info("[User-Service] Task Completed Successfully");
        logger.info("=================================================");

        return result;
    }
}