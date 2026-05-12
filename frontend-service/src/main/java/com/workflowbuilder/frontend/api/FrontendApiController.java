package com.workflowbuilder.frontend.api;

import com.workflowbuilder.frontend.service.BackendClientService;
import com.workflowbuilder.resilience.OutboundCallGuard;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ui-api")
public class FrontendApiController {

    private final BackendClientService backendClientService;
    private final OutboundCallGuard outboundCallGuard;

    public FrontendApiController(BackendClientService backendClientService, OutboundCallGuard outboundCallGuard) {
        this.backendClientService = backendClientService;
        this.outboundCallGuard = outboundCallGuard;
    }

    private <T> T wf(Supplier<T> supplier) {
        return outboundCallGuard.execute("workflowApi", supplier);
    }

    private <T> T ex(Supplier<T> supplier) {
        return outboundCallGuard.execute("executionApi", supplier);
    }

    private <T> T mon(Supplier<T> supplier) {
        return outboundCallGuard.execute("monitoringApi", supplier);
    }

    private void wfVoid(Runnable runnable) {
        outboundCallGuard.executeVoid("workflowApi", runnable);
    }

    @GetMapping("/workflows")
    public List<Map<String, Object>> listWorkflows() {
        return wf(() -> backendClientService.workflowClient().get()
                .uri("/api/workflows")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                }));
    }

    @PostMapping("/workflows")
    public Object createWorkflow(@RequestBody Map<String, Object> payload) {
        return wf(() -> backendClientService.workflowClient().post()
                .uri("/api/workflows")
                .body(payload)
                .retrieve()
                .body(Object.class));
    }

    @PutMapping("/workflows/{id}")
    public Object updateWorkflow(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return wf(() -> backendClientService.workflowClient().put()
                .uri("/api/workflows/{id}", id)
                .body(payload)
                .retrieve()
                .body(Object.class));
    }

    @PostMapping("/workflows/{id}/publish")
    public Object publishWorkflow(@PathVariable Long id) {
        return wf(() -> backendClientService.workflowClient().post()
                .uri("/api/workflows/{id}/publish", id)
                .retrieve()
                .body(Object.class));
    }

    @GetMapping("/workflows/{id}/graph")
    public Object getWorkflowGraph(@PathVariable Long id) {
        return wf(() -> backendClientService.workflowClient().get()
                .uri("/api/workflows/{id}/graph", id)
                .retrieve()
                .body(Object.class));
    }

    @GetMapping("/workflows/{id}/nodes")
    public Object listWorkflowNodes(@PathVariable Long id) {
        return wf(() -> backendClientService.workflowClient().get()
                .uri("/api/workflows/{id}/nodes", id)
                .retrieve()
                .body(Object.class));
    }

    @PostMapping("/workflows/{id}/nodes")
    public Object createWorkflowNode(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return wf(() -> backendClientService.workflowClient().post()
                .uri("/api/workflows/{id}/nodes", id)
                .body(payload)
                .retrieve()
                .body(Object.class));
    }

    @PutMapping("/workflows/{id}/nodes/{nodeKey}")
    public Object updateWorkflowNode(
            @PathVariable Long id,
            @PathVariable String nodeKey,
            @RequestBody Map<String, Object> payload
    ) {
        return wf(() -> backendClientService.workflowClient().put()
                .uri("/api/workflows/{id}/nodes/{nodeKey}", id, nodeKey)
                .body(payload)
                .retrieve()
                .body(Object.class));
    }

    @DeleteMapping("/workflows/{id}/nodes/{nodeKey}")
    public void deleteWorkflowNode(@PathVariable Long id, @PathVariable String nodeKey) {
        wfVoid(() -> backendClientService.workflowClient().delete()
                .uri("/api/workflows/{id}/nodes/{nodeKey}", id, nodeKey)
                .retrieve()
                .toBodilessEntity());
    }

    @GetMapping("/workflows/{id}/edges")
    public Object listWorkflowEdges(@PathVariable Long id) {
        return wf(() -> backendClientService.workflowClient().get()
                .uri("/api/workflows/{id}/edges", id)
                .retrieve()
                .body(Object.class));
    }

    @PostMapping("/workflows/{id}/edges")
    public Object createWorkflowEdge(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return wf(() -> backendClientService.workflowClient().post()
                .uri("/api/workflows/{id}/edges", id)
                .body(payload)
                .retrieve()
                .body(Object.class));
    }

    @DeleteMapping("/workflows/{id}/edges/{edgeKey}")
    public void deleteWorkflowEdge(@PathVariable Long id, @PathVariable String edgeKey) {
        wfVoid(() -> backendClientService.workflowClient().delete()
                .uri("/api/workflows/{id}/edges/{edgeKey}", id, edgeKey)
                .retrieve()
                .toBodilessEntity());
    }

    @PostMapping("/executions/trigger")
    public Object triggerWorkflow(@RequestBody Map<String, Object> payload) {
        return ex(() -> backendClientService.executionClient().post()
                .uri("/api/executions/trigger")
                .body(payload)
                .retrieve()
                .body(Object.class));
    }

    @GetMapping("/monitoring/dashboard")
    public Object dashboard() {
        return mon(() -> backendClientService.monitoringClient().get()
                .uri("/api/monitoring/dashboard")
                .retrieve()
                .body(Object.class));
    }
}
