package vn.iotstar.service;

import org.apache.commons.io.FilenameUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.Exception.StorageException;
import vn.iotstar.Exception.StorageFileNotFoundException;
import vn.iotstar.config.StorageProperties;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileSystemStorageServiceImpl implements IStorageService {
    private final Path rootLocation;

    public FileSystemStorageServiceImpl(StorageProperties properties) {
        this.rootLocation = Paths.get(properties.getLocation()).toAbsolutePath().normalize();
    }

    @Override
    public String getStorageFilename(MultipartFile file, String id) {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        return "p" + id + (StringUtils.hasText(extension) ? "." + extension : "");
    }

    @Override
    public void store(MultipartFile file, String storedFilename) {
        if (file == null || file.isEmpty()) {
            throw new StorageException("Không thể lưu file rỗng.");
        }
        String safeName = Paths.get(storedFilename).getFileName().toString();
        Path destination = rootLocation.resolve(safeName).normalize();
        if (!destination.startsWith(rootLocation)) {
            throw new StorageException("Không thể lưu file bên ngoài thư mục upload.");
        }
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Không thể lưu file: " + safeName, e);
        }
    }

    @Override
    public Path load(String filename) {
        Path file = rootLocation.resolve(filename).normalize();
        if (!file.startsWith(rootLocation)) {
            throw new StorageFileNotFoundException("Không tìm thấy file: " + filename);
        }
        return file;
    }

    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new StorageFileNotFoundException("Không đọc được file: " + filename);
        } catch (IOException e) {
            throw new StorageFileNotFoundException("Không đọc được file: " + filename);
        }
    }

    @Override
    public void delete(String storedFilename) {
        try {
            Files.deleteIfExists(load(storedFilename));
        } catch (IOException e) {
            throw new StorageException("Không thể xóa file: " + storedFilename, e);
        }
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Không thể khởi tạo thư mục upload.", e);
        }
    }
}
