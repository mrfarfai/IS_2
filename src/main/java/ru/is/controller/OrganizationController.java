package ru.is.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import ru.is.model.Organization;
import ru.is.service.OrganizationService;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/organizations")
@CrossOrigin(origins = "*")
public class OrganizationController {
    
    @Autowired
    private OrganizationService organizationService;
    
    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;

    private void notifyClients(String type, Organization organization) {
        try {
            if (messagingTemplate != null) {
                Map<String, Object> message = new HashMap<>();
                message.put("type", type);
                message.put("organization", organization);
                messagingTemplate.convertAndSend("/topic/organizations", message);
            }
        } catch (Exception e) {
            System.err.println("WebSocket notification failed: " + e.getMessage());
        }
    }

    @PostMapping(produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> create(@Valid @RequestBody Organization organization) {
        try {
            Organization created = organizationService.create(organization);
            notifyClients("CREATE", created);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable int id) {
        return organizationService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Organization>> getAll() {
        List<Organization> organizations = organizationService.findAll();
        return ResponseEntity.ok(organizations);
    }

    @PutMapping(value = "/{id}", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @RequestBody Organization organization) {
        try {
            Organization updated = organizationService.update(id, organization);
            notifyClients("UPDATE", updated);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        try {
            Organization organization = organizationService.findById(id).orElse(null);
            organizationService.delete(id);
            if (organization != null) {
                notifyClients("DELETE", organization);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

