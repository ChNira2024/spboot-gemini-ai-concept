package com.niranjana.search.summarize.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.niranjana.search.summarize.dto.ResearchRequest;
import com.niranjana.search.summarize.service.ResearchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/research")
@Tag(name = "Research API", description = "AI-powered content processing")
public class ResearchController {
	private static final Logger log = LoggerFactory.getLogger(ResearchController.class);
	
    private ResearchService researchService;
    
    public ResearchController(ResearchService researchService) {
	super();
	this.researchService = researchService;
	}

	@PostMapping("/summarize")
    @Operation(summary = "Process content using AI (summarize/suggest)")
    public ResponseEntity<String> processContent(@Valid @RequestBody ResearchRequest request) {
		log.info("ResearchController class, processContent method: {}", request);
        return ResponseEntity.ok(researchService.processContent(request));
    }
}