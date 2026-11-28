package com.example.rental.service;

import com.example.rental.entity.*;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.PropertyRepository;
import com.example.rental.repository.TenantRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Service
public class PropertyImageService {

    static final long MAX_BYTES = 5L * 1024 * 1024;

    public record PropertyImage(Resource resource, MediaType mediaType) {}

    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final Path uploadRoot;

    public PropertyImageService(
            PropertyRepository properties,
            TenantRepository tenants,
            @Value("${rentflow.uploads.dir}") String uploadDir) {
        this.properties = properties;
        this.tenants = tenants;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create the upload folder " + uploadRoot, e);
        }
    }

    @Transactional
    public void upload(Long propertyId, MultipartFile file, String landlordUsername) {
        Property property = ownedBy(propertyId, landlordUsername);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Choose an image to upload.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("Images must be 5 MB or smaller.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        String extension = ImageSniffer.extensionFor(Arrays.copyOf(bytes, Math.min(bytes.length, 12)));
        if (extension == null) {
            throw new IllegalArgumentException("Only JPEG, PNG or WebP images are allowed.");
        }

        // The stored name is random, so it can't be guessed from the property.
        ImageCompressor.Result stored = ImageCompressor.compress(bytes, extension);
        String fileName = UUID.randomUUID() + "." + stored.extension();
        try {
            Files.write(uploadRoot.resolve(fileName), stored.bytes());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the image", e);
        }

        String previous = property.getImagePath();
        property.setImagePath(fileName);
        properties.save(property);

        if (previous != null) {
            deleteQuietly(previous);
        }
    }

    @Transactional
    public void remove(Long propertyId, String landlordUsername) {
        Property property = ownedBy(propertyId, landlordUsername);
        String previous = property.getImagePath();
        if (previous != null) {
            property.setImagePath(null);
            properties.save(property);
            deleteQuietly(previous);
        }
    }

    @Transactional(readOnly = true)
    public PropertyImage load(Long propertyId, Authentication authentication) {
        Property property = properties.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        // Anyone else gets the same "not found" answer, so this can't be used to probe property ids.
        if (!canView(property, authentication)) {
            throw new ResourceNotFoundException("Property not found");
        }
        if (property.getImagePath() == null) {
            throw new ResourceNotFoundException("This property has no photo");
        }

        Path file = uploadRoot.resolve(property.getImagePath()).normalize();
        if (!file.startsWith(uploadRoot) || !Files.exists(file)) {
            throw new ResourceNotFoundException("This property has no photo");
        }
        return new PropertyImage(new FileSystemResource(file), mediaTypeFor(file.getFileName().toString()));
    }

    private boolean canView(Property property, Authentication authentication) {
        String name = authentication.getName();
        if (name.startsWith("tenant:")) {
            Long tenantId = Long.valueOf(name.substring("tenant:".length()));
            return tenants.findById(tenantId)
                    .map(t -> t.getLeases().stream().anyMatch(l ->
                            l.getStatus() == LeaseStatus.ACTIVE
                            && l.getUnit().getProperty().getId().equals(property.getId())))
                    .orElse(false);
        }
        return property.getLandlord().getUser().getUsername().equals(name);
    }

    private Property ownedBy(Long propertyId, String landlordUsername) {
        Optional<Property> found = properties.findById(propertyId);
        return found
                .filter(p -> p.getLandlord().getUser().getUsername().equals(landlordUsername))
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));
    }

    private void deleteQuietly(String fileName) {
        try {
            Files.deleteIfExists(uploadRoot.resolve(fileName).normalize());
        } catch (IOException ignored) {
            // A leftover file is harmless. The property already points at the new one.
        }
    }

    private static MediaType mediaTypeFor(String fileName) {
        if (fileName.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (fileName.endsWith(".webp")) return MediaType.parseMediaType("image/webp");
        return MediaType.IMAGE_JPEG;
    }
}
