package com.urlshortener.web;


import com.urlshortener.domain.urlshortener.service.HashAssignService;
import com.urlshortener.domain.urlshortener.service.HashPoolCreateService;
import com.urlshortener.domain.urlshortener.service.HashReaderService;
import com.urlshortener.web.response.PoolCreateDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/urlshortener/admin")
@Tag(name = "AdminUrlShortener")
public class AdminController {
    private static final Logger LOG = LoggerFactory.getLogger(AdminController.class);

    private final HashPoolCreateService hashPoolCreateService;

    AdminController(HashPoolCreateService hashPoolCreateService) {
        this.hashPoolCreateService = hashPoolCreateService;
    }

    @PostMapping("/pool")
    public ResponseEntity<PoolCreateDto> createPool() {
        try {
            this.hashPoolCreateService.createAvailableHashes();
        } catch (Exception e) {
            LOG.error("Failed to create hash pool", e);
            return ResponseEntity.internalServerError().body(new PoolCreateDto(false));
        }

        return ResponseEntity.ok(new PoolCreateDto(true));
    }

}
