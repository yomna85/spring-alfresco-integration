package com.example.alfresco;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/alfresco")
public class AlfrescoController {

    private final AlfrescoService alfrescoService;

    public AlfrescoController(AlfrescoService alfrescoService) {
        this.alfrescoService = alfrescoService;
    }


    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
        File tempFile = File.createTempFile("upload-", file.getOriginalFilename());
        file.transferTo(tempFile);
        String response = alfrescoService.uploadFile(tempFile);
        tempFile.delete();
        return response;
    }

    @PostMapping(
            value = "/upload-metadata",
            consumes = { MediaType.MULTIPART_FORM_DATA_VALUE }
    )
    public ResponseEntity<String> uploadWithMetaData(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") String metadataJson) {
        try {
            // حوّل JSON ل Map
            ObjectMapper mapper = new ObjectMapper();
            Map<String, String> metadata = mapper.readValue(metadataJson, new TypeReference<Map<String, String>>() {});

            String response = alfrescoService.uploadFileWithMetadata(file, metadata);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }


    @GetMapping("/download/{nodeId}")
    public ResponseEntity<byte[]> download(@PathVariable String nodeId) {
        byte[] fileBytes = alfrescoService.downloadFile(nodeId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", nodeId + ".bin");

        return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/search")
    public String search(@RequestParam String query) {
        return alfrescoService.search(query);
    }
}
