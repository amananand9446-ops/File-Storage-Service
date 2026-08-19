package com.assignment.filestorageservice.controller;

import com.assignment.filestorageservice.exception.FileNotFoundInStorageException;
import com.assignment.filestorageservice.model.StorageItem;
import com.assignment.filestorageservice.service.StorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class StorageController {

    private final StorageService storageService;

    public StorageController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<StorageItem> uploadFile(
            @RequestParam("file") MultipartFile file) throws IOException {

        StorageItem item = storageService.uploadFile(
                file.getOriginalFilename(),
                file.getContentType(),
                file.getBytes()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @GetMapping
    public ResponseEntity<List<StorageItem>> getAllFiles() {
        return ResponseEntity.ok(storageService.getAllFiles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StorageItem> getFile(@PathVariable String id) {

        StorageItem item = storageService.getFile(id);

        if (item == null) {
            throw new FileNotFoundInStorageException(
                    "File not found with id: " + id
            );
        }

        return ResponseEntity.ok(item);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadFile(
            @PathVariable String id) throws IOException {

        StorageItem item = storageService.getFile(id);

        if (item == null) {
            throw new FileNotFoundInStorageException(
                    "File not found with id: " + id
            );
        }

        byte[] data = storageService.downloadFile(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(item.getContentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + item.getFileName() + "\""
                )
                .body(data);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable String id) throws IOException {

        boolean deleted = storageService.deleteFile(id);

        if (!deleted) {
            throw new FileNotFoundInStorageException(
                    "File not found with id: " + id
            );
        }

        return ResponseEntity.noContent().build();
    }
}