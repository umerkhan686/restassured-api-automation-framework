package com.api.base;

import com.api.filters.LoggingFilter;
import com.api.models.request.LoginRequest;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class BaseService {  // wrapper for REst Assured
	// BASE URI
	// CREATING THE REQUEST
	//HANDLING THE RESPONSE
	
	private static final String Base_URL = "http://64.227.160.186:8080";
	private RequestSpecification requestSpecification;
	
	// Poori framework mein ek baar LoggingFilter attach ho jayega
	static {
		RestAssured.filters(new LoggingFilter());
	}
	
	public BaseService(){
		requestSpecification = RestAssured.given().baseUri(Base_URL);
		
	}
	
	protected void setAuthToken(String token) {
		requestSpecification.header("Authorization" , "Bearer "+token);
		
	}
	
	protected Response getRequest(String endpoint) {
		return requestSpecification.get(endpoint);
	}
	
	protected Response postRequest(Object payload, String endpoint) {
		 return requestSpecification.contentType(ContentType.JSON).body(payload).post(endpoint);
	}
	
	protected Response puttRequest(Object payload, String endpoint) {
		 return requestSpecification.contentType(ContentType.JSON).body(payload).put(endpoint);
	}

}
