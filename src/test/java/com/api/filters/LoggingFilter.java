package com.api.filters;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

// Filter ek interceptor (chaukidar) hai jo har API request aur response ke beech mein chalta hai
public class LoggingFilter implements Filter {

	// Log4j2 Logger taaki sab Console aur logs/test.log dono mein save ho
	private static final Logger logger = LogManager.getLogger(LoggingFilter.class);

	// RestAssured khud is method ko call karta hai jab bhi koi API request jaati hai
	@Override
	public Response filter(FilterableRequestSpecification requestSpec,
			FilterableResponseSpecification responseSpec, FilterContext ctx) {

		// 1. Request server par bhejne se pehle uski details log karo
		logRequest(requestSpec);

		// 2. Ab asli HTTP request ko aage server par bhejo aur response pakdo
		Response response = ctx.next(requestSpec, responseSpec);

		// 3. Server se jo response aaya uski details log karo
		logResponse(response);

		// 4. Response ko test method ko wapas de do (Assertions ke liye)
		return response;
	}

	// Request ki details log karne wala helper method
	public void logRequest(FilterableRequestSpecification requestSpec) {
		logger.info("BASE URI: " + requestSpec.getBaseUri());
		logger.info("Request Header: " + requestSpec.getHeaders());
		logger.info("Request Payload: " + requestSpec.getBody());
	}

	// Response ki details log karne wala helper method
	public void logResponse(Response response) {
		logger.info("STATUS CODE: " + response.getStatusCode());
		logger.info("Response Header: " + response.headers());
		logger.info("Response Body: " + response.getBody().prettyPrint());
	}
}