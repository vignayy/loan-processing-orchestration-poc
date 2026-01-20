package com.demo.loan.userservice;

import com.netflix.conductor.client.http.WorkflowClient;
import com.netflix.conductor.common.metadata.workflow.StartWorkflowRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class LoanController {

    private static final Logger logger = LoggerFactory.getLogger(LoanController.class);

    @Autowired
    private WorkflowClient workflowClient;

    @PostMapping("/apply")
    public String applyForLoan(@RequestBody Map<String, String> requestBody) {
        String accountId = requestBody.get("accountId");

        logger.info("=================================================");
        logger.info("[API-Gateway]  Received Loan Application: {}", accountId);

        // 1. Prepare Request
        StartWorkflowRequest workflowRequest = new StartWorkflowRequest();
        workflowRequest.setName("loan_processing_poc");

        workflowRequest.setVersion(1);

        // 2. Set Inputs
        Map<String, Object> input = new HashMap<>();
        input.put("accountId", accountId);
        workflowRequest.setInput(input);

        // 3. Trigger Conductor
        String workflowId = workflowClient.startWorkflow(workflowRequest);

        logger.info("[API-Gateway]  Workflow Triggered Successfully");
        logger.info("[API-Gateway]  Tracking ID: {}", workflowId);
        logger.info("=================================================");

        return "Application Received! Tracking ID: " + workflowId;
    }
}