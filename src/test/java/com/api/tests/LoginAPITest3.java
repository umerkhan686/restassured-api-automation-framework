package com.api.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.base.AuthService;

import static io.restassured.RestAssured.*;
import io.restassured.response.Response;

public class LoginAPITest3 {

	@Test
	public void loginTest() {
	    
		AuthService authService = new AuthService();
		Response response =  authService.login("{ \"username\" : \"string\" , \"password\" : \"string\" }");
		System.out.println("statuscode: " + response.getStatusCode());
		System.out.println(response.asPrettyString());
	}
}
