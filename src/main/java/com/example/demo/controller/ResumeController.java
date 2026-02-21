package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.services.GroqService;
import com.example.demo.utils.PdfExtractor;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private GroqService groqService;

    @PostMapping("/upload")
    public String uploadAndAnalyze(
            @RequestParam("file") MultipartFile file) throws Exception {

        // Step 1: Extract text from PDF
        String resumeText = PdfExtractor.extractText(file);

        // Step 2: Send text to Groq
        return groqService.analyzeResume(resumeText);
    }
    
    @PostMapping("/upload-and-match")
    public String uploadAndMatch(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobDescription") String jobDescription) throws Exception {

        // Extract text from PDF or DOCX
        String resumeText = PdfExtractor.extractText(file);

        // Send to Groq
        return groqService.matchResumeWithJD(resumeText, jobDescription);
    }
}