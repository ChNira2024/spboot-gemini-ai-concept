package com.niranjana.search.summarize.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ResearchRequest {

    @NotBlank(message = "Content must not be empty")
    private String content;

    @NotBlank(message = "Operation is required")
    @Pattern(regexp = "summarize|suggest", message = "Operation must be 'summarize' or 'suggest'")
    private String operation;

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getOperation() {
		return operation;
	}

	public void setOperation(String operation) {
		this.operation = operation;
	}

	public ResearchRequest(@NotBlank(message = "Content must not be empty") String content,
			@NotBlank(message = "Operation is required") @Pattern(regexp = "summarize|suggest", message = "Operation must be 'summarize' or 'suggest'") String operation) {
		super();
		this.content = content;
		this.operation = operation;
	}

	public ResearchRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "ResearchRequest [content=" + content + ", operation=" + operation + "]";
	}
    
    
}