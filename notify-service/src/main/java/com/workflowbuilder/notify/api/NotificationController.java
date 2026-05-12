package com.workflowbuilder.notify.api;

import com.workflowbuilder.notify.service.NotificationSink;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notify")
public class NotificationController {
    private final NotificationSink sink;

    public NotificationController(NotificationSink sink) {
        this.sink = sink;
    }

    @GetMapping("/messages")
    public List<String> messages() {
        return sink.latest();
    }
}
