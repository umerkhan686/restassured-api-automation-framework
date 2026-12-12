package com.api.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.base.AuthService;
import com.api.models.request.SignUpRequest;

import io.restassured.response.Response;

public class AccountCreationTest {
	
	@Test(description = "Verify if SignUp API is working....") 
	
	public void createAccountTest() {
		/*
		SignUpRequest signUpRequest = new SignUpRequest("asdf12345", "asdf1234", "asd@asd.ass", "asdf", "asdf", "0000000000");
		AuthService authService = new AuthService();
		Response response = authService.signUp(signUpRequest);
		System.out.println(response.getStatusCode());
		Assert.assertEquals(response.asPrettyString(), "User registered successfully!");
		*/
		
	SignUpRequest signUpRequest = new SignUpRequest.Builder()
		.userName("khan1234")
		.firstName("khan")
		.password("asdf1122")
		.email("asd@asd.aa")
		.lastName("asdf")
		.mobileNumber("9999999999").build();
	
	AuthService authService = new AuthService();
	Response response = authService.signUp(signUpRequest);
	System.out.println(response.getStatusCode());
	Assert.assertEquals(response.asPrettyString(), "User registered successfully!");
	
	}
}
