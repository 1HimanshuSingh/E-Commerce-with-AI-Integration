package com.himanshu.ecommerce.event;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@Tag(name = "Events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Track a behavior event (VIEW / CART / PURCHASE)")
    public void track(@RequestBody BehaviorEvent event, Authentication auth) {
        if (event.getUserId() == null && auth != null) {
            event.setUserId(auth.getName());
        }
        service.record(event);
    }
}