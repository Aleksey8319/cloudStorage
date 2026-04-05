package ru.netology.cloudStorage.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudStorage.dto.CloudFileDto;
import ru.netology.cloudStorage.service.CloudService;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
public class CloudController {
    private final CloudService cloudService;

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_WRITE')")
    @PostMapping("/file")
    public ResponseEntity<Void> uploadFile(@NotNull @RequestParam("file") MultipartFile multipartFile,
                                           @RequestParam("filename") String fileName) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username =auth.getName();
        log.info("Получили файл на загрузку {} от пользователя {}", fileName, username);
        if (cloudService.uploadFile(multipartFile, fileName)) {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_WRITE')")
    @DeleteMapping("/file")
    public ResponseEntity<Void> deleteFile(@RequestParam String filename) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username =auth.getName();
        log.info("Начинаем искать файл {} от пользователя {} для удаления", filename, username);
        if (cloudService.deleteFile(filename)) {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_READ')")
    @GetMapping("/file")
    public ResponseEntity<byte[]> getFile(@RequestParam String filename) {
        log.info("Запрос на получение скачивания файла {}", filename);
        CloudFileDto cloudFileDto = cloudService.getFile(filename);
        log.info("Запрос на скачивание файла {} получен. Начинаем скачивание...", filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cloudFileDto.getFileName() + "\"")
                .body(cloudFileDto.getResource());
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_WRITE')")
    @PutMapping("/file")
    public ResponseEntity<Void> putFile(@RequestParam String filename, @RequestBody CloudFileDto cloudFileDto) {
        if (cloudService.putFile(filename, cloudFileDto)) {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_READ')")
    @GetMapping("/list")
    public ResponseEntity<List<CloudFileDto>> getAllFile() {
        var result = cloudService.getAllFile();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
