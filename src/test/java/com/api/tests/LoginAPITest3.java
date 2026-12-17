package com.api.tests;

import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.api.base.AuthService;
import com.api.models.request.LoginRequest;
import com.api.models.response.LoginResponse;

import static io.restassured.RestAssured.*;
import io.restassured.response.Response;


@Listeners(com.api.listeners.TestListeners.class)
public class LoginAPITest3 {
	
	@Test(description = "Verify if Login API is working....")
	public void loginTest() {
	    LoginRequest loginRequest = new LoginRequest("string" , "string");
		AuthService authService = new AuthService();
		Response response =  authService.login(loginRequest);
		System.out.println("statuscode: " + response.getStatusCode());
		LoginResponse loginResponse =response.as(LoginResponse.class);
		
		System.out.println(response.asPrettyString());
		System.out.println(loginResponse.getEmail());
		System.out.println(loginResponse.getToken());
		System.out.println(loginResponse.getId());
		
		Assert.assertTrue(loginResponse.getToken() != null);
		Assert.assertEquals(loginResponse.getEmail(), "asd@asd.ads");
		Assert.assertEquals(loginResponse.getId(), 38);
	}
	
//	@Test public void invalidLoginTest() 
	{
		LoginRequest loginReg = new LoginRequest("string", "wrong123");
		AuthService auth = new AuthService();
		Response res  = auth.login(loginReg);
		System.out.println("statuscode:" + res.getStatusCode());
		System.out.println(res.asPrettyString());
		Assert.assertEquals(res.getStatusCode(), 401);
	}
	
	
}
