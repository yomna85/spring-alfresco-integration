package com.example.alfresco;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

@Service
public class AlfrescoService {

    private final RestTemplate restTemplate = new RestTemplate();

    private final String username = "admin";
    private final String password = "admin";
    private final String alfrescoTicket = "TICKET_f924c70ad7dc8b02fc75dd065f1084ff69841578"; //configure it by http://localhost:8080/alfresco/api/-default-/public/authentication/versions/1/tickets
    private final String alfrescoBaseUrl = "http://localhost:8080/alfresco/api/-default-/public/alfresco/versions/1";
    private final String searchUrl = "http://localhost:8080/alfresco/api/-default-/public/search/versions/1/search";

    // auth basic header
    private HttpHeaders createAuthHeaders() {
        String auth = username + ":" + password;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + encodedAuth);
        return headers;
    }

    public String uploadFile(File file) {
        String url = alfrescoBaseUrl + "/nodes/-root-/children?alf_ticket=" + alfrescoTicket;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("filedata", new FileSystemResource(file));
        body.add("name", file.getName());

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, String.class);

        return response.getBody();
    }

    public String uploadFileWithMetadata(MultipartFile file, Map<String, String> metadata) throws IOException {
        String url = alfrescoBaseUrl + "/nodes/-root-/children?alf_ticket=" + alfrescoTicket;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("filedata", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        });
        body.add("name", file.getOriginalFilename());

        // الميتاداتا
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            body.add("properties[" + entry.getKey() + "]", entry.getValue());
        }

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, String.class);

        return response.getBody();
    }

    public byte[] downloadFile(String nodeId) {
        String url = alfrescoBaseUrl + "/nodes/" + nodeId + "/content?alf_ticket=" + alfrescoTicket;

        ResponseEntity<byte[]> response = restTemplate.exchange(
                url, HttpMethod.GET, null, byte[].class);

        return response.getBody();
    }

// search on files or on metadata

    public String search(String query) {
        HttpHeaders headers = createAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String requestJson = "{ \"query\": { \"query\": \"" + query + "\" } }";

        HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                searchUrl, HttpMethod.POST, entity, String.class);

        return response.getBody();
    }
}
