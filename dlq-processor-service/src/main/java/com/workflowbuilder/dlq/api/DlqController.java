package com.workflowbuilder.dlq.api;

import com.workflowbuilder.dlq.service.DlqReplayService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dlq")
public class DlqController {
    private final DlqReplayService service;

    public DlqController(DlqReplayService service) {
        this.service = service;
    }

    @GetMapping("/messages")
    public List<String> messages() {
        return service.list();
    }

    @PostMapping("/replay")
    public Map<String, Object> replay() {
        return Map.of("replayed", service.replayAll());
    }
}
