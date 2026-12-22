package com.ssafy.bappool.upload;

import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/** API-F01 사진 저장. 확장자·MIME 확인 후 UUID 파일명으로 저장하고 URL 만 돌려준다 (N05) */
@Service
public class FileStorageService {
    private static final Map<String, String> ALLOWED = Map.of(
            "image/jpeg", "jpg", "image/png", "png", "image/webp", "webp");
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    @Value("${bappool.upload-dir}")
    private String uploadDir;

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ApiException(ErrorCode.VALIDATION_ERROR, "파일이 비어 있어요");
        if (file.getSize() > MAX_BYTES) throw new ApiException(ErrorCode.FILE_TOO_LARGE);
        String ext = ALLOWED.get(file.getContentType());
        if (ext == null) throw new ApiException(ErrorCode.UNSUPPORTED_FILE);

        LocalDate d = LocalDate.now();
        String sub = String.format("%d/%02d", d.getYear(), d.getMonthValue());
        String name = UUID.randomUUID() + "." + ext;
        try {
            Path dir = Paths.get(uploadDir, sub).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(name));
        } catch (IOException e) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR);
        }
        return "/uploads/" + sub + "/" + name;
    }
}
