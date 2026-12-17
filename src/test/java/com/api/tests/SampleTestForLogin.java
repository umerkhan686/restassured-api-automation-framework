package com.api.tests;

import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class SampleTestForLogin {
	@Test(description = "ye mera login test hai!")
	public void loginTest() {
		RestAssured.baseURI = "http://64.227.160.186:8080";
		RequestSpecification x = RestAssured.given();
		RequestSpecification y = x.header("Content-Type", "application/json");
//		RequestSpecification z = y.body("{ \"phone\" : \"string\" , \"password\" : \"string\" }");
		RequestSpecification z = y.body("{ \"username\" : \"string\" , \"password\" : \"string\" }");
		Response response = z.post("/api/auth/login");
		System.out.println(response.asPrettyString());
		System.out.println(response.getStatusCode());
	}

}
