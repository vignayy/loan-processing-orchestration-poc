package com.demo.loan.loanservice;

import com.netflix.conductor.client.worker.Worker;
import com.netflix.conductor.common.metadata.tasks.Task;
import com.netflix.conductor.common.metadata.tasks.TaskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class LoanEligibilityWorker implements Worker {

    private static final Logger logger = LoggerFactory.getLogger(LoanEligibilityWorker.class);

    @Override
    public String getTaskDefName() {
        return "calculate_loan_eligibility";
    }

    @Override
    public TaskResult execute(Task task) {
        TaskResult result = new TaskResult(task);
        String workflowId = task.getWorkflowInstanceId();

        logger.info("=================================================");
        logger.info("[Loan-Engine]  Worker Started | WorkflowID: {}", workflowId);

        // 1. Extract Inputs (Orchestrated Data)
        Map<String, Object> userDetails = (Map<String, Object>) task.getInputData().get("userDetails");
        Map<String, Object> creditBureau = (Map<String, Object>) task.getInputData().get("creditBureauData");

        // Validate Inputs
        if (userDetails == null) {
            logger.error("[Loan-Engine]  FAILED: Missing Internal User Details");
            result.setStatus(TaskResult.Status.FAILED);
            return result;
        }

        // 2. Parse Data (Defensive Coding)
        // Conductor passes "creditBureauData" (from the HTTP task) even if it failed, so we check for null
        String bureauName = (creditBureau != null) ? (String) creditBureau.get("name") : "Unknown (API Failed)";

        int creditScore = 0;
        if (userDetails.get("creditScore") instanceof Number) {
            creditScore = ((Number) userDetails.get("creditScore")).intValue();
        }

        logger.info("[Loan-Engine]  Analyzing Applicant: {}", bureauName);
        logger.info("[Loan-Engine]  Internal Score: {}", creditScore);

        // 3. Apply Drools/Business Rules
        if (creditScore >= 700) {
            result.addOutputData("eligibility", "APPROVED");
            result.addOutputData("approvedAmount", 50000);
            result.addOutputData("interestRate", "5.5%");
            logger.info("[Loan-Engine]  DECISION: >>> APPROVED <<<");
        } else {
            result.addOutputData("eligibility", "REJECTED");
            result.addOutputData("reason", "Credit Score below 700 threshold");
            logger.warn("[Loan-Engine]  DECISION: >>> REJECTED <<<");
        }

        result.setStatus(TaskResult.Status.COMPLETED);
        logger.info("=================================================");

        return result;
    }
}