package com.dijkstra.util;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        
       @SuppressWarnings("unchecked")
       Map<String, Object> uploadResult = (Map<String, Object>) cloudinary.uploader().upload(
        file.getBytes(),
        ObjectUtils.asMap(
        "folder", "usuarios",
        "resource_type", "image"
    )
);

        
        return uploadResult.get("url").toString();
    }

    public void deleteImage(String imageUrl) throws IOException {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Extraer el public_id de la URL
            String publicId = extractPublicIdFromUrl(imageUrl);
            if (publicId != null) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            }
        }
    }

    private String extractPublicIdFromUrl(String url) {
        try {
            String[] parts = url.split("/");
            String filename = parts[parts.length - 1];
            return "usuarios/" + filename.split("\\.")[0];
        } catch (Exception e) {
            return null;
        }
    }
}