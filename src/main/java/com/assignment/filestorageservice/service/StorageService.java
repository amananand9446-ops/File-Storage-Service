package com.assignment.filestorageservice.service;

import com.assignment.filestorageservice.model.StorageItem;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StorageService {

    private final Map<String, StorageItem> storage = new ConcurrentHashMap<>();

    private final Path storageDirectory = Paths.get("storage");

    public StorageService() throws IOException {
        Files.createDirectories(storageDirectory);
    }

    public StorageItem uploadFile(String fileName, String contentType, byte[] data)
            throws IOException {

        String id = UUID.randomUUID().toString();

        String storedFileName = id + "_" + fileName;

        Path filePath = storageDirectory.resolve(storedFileName);

        Files.write(filePath, data);

        StorageItem item = new StorageItem(
                id,
                fileName,
                contentType,
                data.length,
                filePath.toString()
        );

        storage.put(id, item);

        return item;
    }

    public List<StorageItem> getAllFiles() {
        return new ArrayList<>(storage.values());
    }

    public StorageItem getFile(String id) {
        return storage.get(id);
    }

    public byte[] downloadFile(String id) throws IOException {
        StorageItem item = storage.get(id);

        if (item == null) {
            return null;
        }

        return Files.readAllBytes(Paths.get(item.getStoragePath()));
    }

    public boolean deleteFile(String id) throws IOException {
        StorageItem item = storage.get(id);

        if (item == null) {
            return false;
        }

        Files.deleteIfExists(Paths.get(item.getStoragePath()));
        storage.remove(id);

        return true;
    }
}