package com.demo.loan.notificationservice;

import com.netflix.conductor.client.worker.Worker;
import com.netflix.conductor.common.metadata.tasks.Task;
import com.netflix.conductor.common.metadata.tasks.TaskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationWorker implements Worker {

    private static final Logger logger = LoggerFactory.getLogger(NotificationWorker.class);

    @Override
    public String getTaskDefName() {
        return "send_notification";
    }

    @Override
    public TaskResult execute(Task task) {
        TaskResult result = new TaskResult(task);
        String workflowId = task.getWorkflowInstanceId();

        String email = (String) task.getInputData().get("email");
        String subject = (String) task.getInputData().get("subject");

        logger.info("=================================================");
        logger.info("[Notify-Svc]   Worker Started | WorkflowID: {}", workflowId);
        logger.info("[Notify-Svc]   >>> SENDING EMAIL <<<");
        logger.info("[Notify-Svc]   To:      {}", email);
        logger.info("[Notify-Svc]   Subject: {}", subject);

        // Simulation of SMTP delay
        try { Thread.sleep(200); } catch (InterruptedException e) {}

        logger.info("[Notify-Svc]   Status:  SENT (200 OK)");
        logger.info("=================================================");

        result.setStatus(TaskResult.Status.COMPLETED);
        return result;
    }
}