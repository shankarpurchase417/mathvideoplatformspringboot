package com.mathvideoplatform.course.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface S3Service {

    /**
     * AWS S3 par file upload karne ke liye method.
     *
     * @param file   Jo file upload karni hai (video ya thumbnail).
     * @param folder S3 bucket ke andar ka folder (e.g., "videos" ya "thumbnails").
     * @return Upload ki gayi file ka public URL.
     * @throws IOException Agar file upload mein koi samasya aati hai.
     */
    String uploadFile(MultipartFile file, String folder) throws IOException;

    /**
     * AWS S3 se ek file delete karne ke liye method.
     *
     * @param fileUrl Purana file ka URL jo delete karna hai.
     */
    void deleteFile(String fileUrl);
}

