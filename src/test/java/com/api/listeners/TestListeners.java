package com.api.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

// ITestListener TestNG ke har event (Start, Pass, Fail, Skip) ko sunta hai
public class TestListeners implements ITestListener {

	// Log4j2 Logger banaya taaki Console + logs/test.log dono mein likh sake
	private static final Logger logger = LogManager.getLogger(TestListeners.class);

	// Jab poora Test Suite start hota hai (ek baar)
	@Override
	public void onStart(ITestContext context) {
		logger.info("Test Suite Started!!!");
	}

	// Jab poora Test Suite khatam hota hai (ek baar)
	@Override
	public void onFinish(ITestContext context) {
		logger.info("Test Suite Completed!!!");
	}

	// Har @Test method start hone se pehle
	@Override
	public void onTestStart(ITestResult result) {
		logger.info("Started!! " + result.getMethod().getMethodName());
	}

	// Jab koi @Test PASS ho jaye
	@Override
	public void onTestSuccess(ITestResult result) {
		logger.info("Passed!! " + result.getMethod().getMethodName());
	}

	// Jab koi @Test FAIL ho jaye (error level par log)
	@Override
	public void onTestFailure(ITestResult result) {
		logger.error("Failed!! " + result.getMethod().getMethodName());
	}

	// Jab koi @Test SKIP ho jaye
	@Override
	public void onTestSkipped(ITestResult result) {
		logger.info("Skipped!! " + result.getMethod().getMethodName());
	}
}