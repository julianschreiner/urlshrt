package com.urlshortener.web;


import com.urlshortener.domain.urlshortener.service.HashAssignService;
import com.urlshortener.domain.urlshortener.service.HashReaderService;
import com.urlshortener.web.request.ShortUrlCreateRequestDto;
import com.urlshortener.web.request.ShortUrlResolveRequestDto;
import com.urlshortener.web.response.ShortUrlResolveDto;
import com.urlshortener.web.response.ShortUrlCreateDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/urlshortener")
@Tag(name = "UrlShortener")
public class UrlShortenerController {
    private final String domain;
    private final HashReaderService hashReaderService;
    private final HashAssignService hashAssignService;

    UrlShortenerController(
            @Value("${app.domain}") String domain,
            HashAssignService hashAssignService,
            HashReaderService hashReaderService
    ) {
        this.domain = domain;
        this.hashAssignService = hashAssignService;
        this.hashReaderService = hashReaderService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortUrlCreateDto> create(
            @RequestBody ShortUrlCreateRequestDto request
    ) {
        String destination = this.hashAssignService.assign(request.destinationUrl());
        if (destination == null) {
            return ResponseEntity.badRequest().build();
        }

        destination = this.domain + "/" + destination;
        return ResponseEntity.ok(new ShortUrlCreateDto(destination));
    }

    @GetMapping("/resolve")
    public ResponseEntity<ShortUrlResolveDto> resolve(
            @ModelAttribute ShortUrlResolveRequestDto request
    ) {
        try {
            String destination = this.hashReaderService.receiveUrl(request.hash());
            return ResponseEntity.ok(new ShortUrlResolveDto(destination));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
