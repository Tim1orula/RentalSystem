package com.example.rental.controller;

import com.example.rental.service.PropertyImageService;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/property")
public class PropertyImageController {

    private final PropertyImageService images;

    public PropertyImageController(PropertyImageService images) {
        this.images = images;
    }

    @PostMapping(value = "/{propertyId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('LANDLORD')")
    public ResponseEntity<Void> upload(
            @PathVariable Long propertyId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        images.upload(propertyId, file, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{propertyId}/image")
    @PreAuthorize("hasAuthority('LANDLORD')")
    public ResponseEntity<Void> remove(@PathVariable Long propertyId, Authentication authentication) {
        images.remove(propertyId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    // Landlords of the property and tenants with an active lease in it.
    @GetMapping("/{propertyId}/image")
    @PreAuthorize("hasAnyAuthority('LANDLORD','TENANT')")
    public ResponseEntity<Resource> image(@PathVariable Long propertyId, Authentication authentication) {
        PropertyImageService.PropertyImage image = images.load(propertyId, authentication);
        return ResponseEntity.ok()
                .contentType(image.mediaType())
                .cacheControl(CacheControl.noCache().mustRevalidate())
                .body(image.resource());
    }
}
