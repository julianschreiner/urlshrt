package com.urlshortener.web;


import com.urlshortener.domain.urlshortener.service.HashReaderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.net.URI;
import java.util.NoSuchElementException;

@Controller
public class RedirectController {

    private final HashReaderService hashReaderService;

    RedirectController(HashReaderService hashReaderService) {
        this.hashReaderService = hashReaderService;
    }

    @GetMapping("/{hash:[A-Za-z0-9]{6}}")
    public ResponseEntity<Void> redirect(
            @PathVariable String hash
    ) {
        try {
            String destination = this.hashReaderService.receiveUrl(hash);
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(destination))
                    .build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
