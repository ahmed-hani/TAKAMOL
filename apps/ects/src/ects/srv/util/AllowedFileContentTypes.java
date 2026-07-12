// AKBAR SECURITY ANALYSIS AND FIX 05501
package ects.srv.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;


public class AllowedFileContentTypes {
	
	private String contentType;
	private final String[] allowedContentTypesList = {
	    "image/jpeg", "image/jpeg", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
	    "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
	    "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
	    "image/png", "application/pdf", "video/avi", "video/mkv", "video/mov", "video/mp4", "video/flv", 
	};
	
	public AllowedFileContentTypes(String contentType) {
		this.contentType = contentType;
	}
	
	public boolean isInvalid() {
		Set<String> allowedContentTypes = new HashSet<>(Arrays.asList(allowedContentTypesList));

		contentType = contentType.split(";")[0];

		System.out.println("contentType " + contentType + allowedContentTypes.contains(contentType));

		return !allowedContentTypes.contains(contentType);
	}
}
