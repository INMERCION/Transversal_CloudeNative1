package cl.duoc.kafka_admin_service.controller;

import cl.duoc.kafka_admin_service.dto.CreateTopicRequest;
import cl.duoc.kafka_admin_service.dto.TopicDetailsResponse;
import cl.duoc.kafka_admin_service.dto.UpdateTopicConfigRequest;
import cl.duoc.kafka_admin_service.service.KafkaAdminService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/kafka")
public class KafkaAdminController {

    private final KafkaAdminService service;

    public KafkaAdminController(KafkaAdminService service) {
        this.service = service;
    }

    // ==========================================
    // CREAR TOPICO
    // POST /api/admin/kafka/topics
    // ==========================================
    @PostMapping("/topics")
    public ResponseEntity<String> crearTopic(
        @Valid @RequestBody CreateTopicRequest request
    ) {

        service.crearTopic(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body("Topico creado correctamente: " + request.name());
    }

    // ==========================================
    // LISTAR TOPICOS
    // GET /api/admin/kafka/topics
    // ==========================================
    @GetMapping("/topics")
    public ResponseEntity<List<String>> listarTopics() {

        return ResponseEntity.ok(
            service.listarTopics()
        );
    }

    // ==========================================
    // ELIMINAR TOPICO
    // DELETE /api/admin/kafka/topics/{name}
    // ==========================================
    @DeleteMapping("/topics/{name}")
    public ResponseEntity<Void> eliminarTopic(
        @PathVariable String name
    ) {

        service.eliminarTopic(name);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/topics/{name}")
    public ResponseEntity<TopicDetailsResponse> obtenerTopic(
        @PathVariable String name
    ) {
        return ResponseEntity.ok(service.obtenerTopic(name));
    }

    @PatchMapping("/topics/{name}/config")
    public ResponseEntity<Void> actualizarConfig(
        @PathVariable String name,
        @Valid @RequestBody UpdateTopicConfigRequest request
    ) {
        service.actualizarConfig(name, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/consumer-groups")
    public ResponseEntity<List<String>> listarConsumerGroups() {
        return ResponseEntity.ok(service.listarConsumerGroups());
    }
}
