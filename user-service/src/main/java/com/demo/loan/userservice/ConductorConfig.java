package com.demo.loan.userservice;

import com.netflix.conductor.client.automator.TaskRunnerConfigurer;
import com.netflix.conductor.client.http.TaskClient;
import com.netflix.conductor.client.http.WorkflowClient;
import com.netflix.conductor.client.worker.Worker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ConductorConfig {

    @Bean
    public TaskClient taskClient() {
        TaskClient taskClient = new TaskClient();
        // Pointing to your Docker Conductor Server
        taskClient.setRootURI("http://localhost:8080/api/");
        return taskClient;
    }

    @Bean
    public TaskRunnerConfigurer taskRunnerConfigurer(TaskClient taskClient, List<Worker> workersList) {
        // This automatically finds all classes implementing 'Worker' (like FetchUserWorker)
        // and starts a background thread to poll the server for them.
        TaskRunnerConfigurer runner = new TaskRunnerConfigurer.Builder(taskClient, workersList)
                .withThreadCount(10)
                .build();
        
        runner.init(); // Start Polling!
        return runner;
    }

    @Bean
    public WorkflowClient workflowClient() {
        WorkflowClient client = new WorkflowClient();
        client.setRootURI("http://localhost:8080/api/"); // Point to Conductor Server
        return client;
    }
}