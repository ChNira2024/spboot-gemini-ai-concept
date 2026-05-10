package com.niranjana.search.summarize;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SearchSummarizeAssistantApplication {
	private static final Logger log = LoggerFactory.getLogger(SearchSummarizeAssistantApplication.class);
	
	public static void main(String[] args) {
		SpringApplication.run(SearchSummarizeAssistantApplication.class, args);
		log.info("SearchSummarizeAssistantApplication is started...");
	}

}
