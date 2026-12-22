package com.ssafy.bappool.upload;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UploadController {
    private final FileStorageService storage;

    /** API-F01  multipart/form-data, 필드 이름 file → {"url":"/uploads/2026/12/uuid.jpg"} */
    @PostMapping("/api/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@LoginUser SessionUser user, @RequestParam("file") MultipartFile file) {
        return Map.of("url", storage.store(file));
    }
}
