package com.springboot;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.controller.*;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
public class CartOfferApplicationTests {

	private ObjectMapper mapper = new ObjectMapper();
	private static final String BASE_URL = "http://localhost:9001";
	private static final String OFFER_ENDPOINT = "/api/v1/offer";
	private static final String APPLY_OFFER_ENDPOINT = "/api/v1/cart/apply_offer";

	@Before
	public void setUp() throws Exception {
		System.out.println("Setting up test environment...");
	}

	@Test
	public void testFlatXOfferForP1Segment() throws Exception {
		System.out.println("=== Test Case 1: FLATX offer for P1 segment ===");
		
		OfferRequest offerRequest = new OfferRequest(1, "FLATX", 10, Arrays.asList("p1"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(1);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 190 (200-10)", 190, response.getCart_value());
	}

	@Test
	public void testPercentageOfferForP2Segment() throws Exception {
		System.out.println("=== Test Case 2: Percentage offer for P2 segment ===");
		
		OfferRequest offerRequest = new OfferRequest(2, "FLAT10%", 10, Arrays.asList("p2"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(2);
		applyRequest.setRestaurant_id(2);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 180 (200-20)", 180, response.getCart_value());
	}

	@Test
	public void testMultipleSegmentOffer() throws Exception {
		System.out.println("=== Test Case 3: Multiple segment offer ===");
		
		OfferRequest offerRequest = new OfferRequest(3, "FLATX", 15, Arrays.asList("p1", "p3"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest1 = new ApplyOfferRequest();
		applyRequest1.setCart_value(100);
		applyRequest1.setUser_id(1);
		applyRequest1.setRestaurant_id(3);
		
		ApplyOfferResponse response1 = applyOffer(applyRequest1);
		Assert.assertEquals("P1 user should get discount: 85 (100-15)", 85, response1.getCart_value());
		
		ApplyOfferRequest applyRequest3 = new ApplyOfferRequest();
		applyRequest3.setCart_value(100);
		applyRequest3.setUser_id(3);
		applyRequest3.setRestaurant_id(3);
		
		ApplyOfferResponse response3 = applyOffer(applyRequest3);
		Assert.assertEquals("P3 user should get discount: 85 (100-15)", 85, response3.getCart_value());
	}

	@Test
	public void testHighPercentageOffer() throws Exception {
		System.out.println("=== Test Case 4: High percentage offer ===");
		
		OfferRequest offerRequest = new OfferRequest(4, "FLAT25%", 25, Arrays.asList("p3"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(400);
		applyRequest.setUser_id(3);
		applyRequest.setRestaurant_id(4);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 300 (400-100)", 300, response.getCart_value());
	}

	@Test
	public void testNoOfferForUserSegment() throws Exception {
		System.out.println("=== Test Case 5: No matching offer for user segment ===");
		
		OfferRequest offerRequest = new OfferRequest(5, "FLATX", 20, Arrays.asList("p1"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(2);
		applyRequest.setRestaurant_id(5);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should remain 200 (no discount)", 200, response.getCart_value());
	}

	@Test
	public void testNoOfferForRestaurant() throws Exception {
		System.out.println("=== Test Case 6: No offer for restaurant ===");
		
		OfferRequest offerRequest = new OfferRequest(6, "FLATX", 30, Arrays.asList("p1"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(200);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(7);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should remain 200 (no offer for restaurant)", 200, response.getCart_value());
	}

	@Test
	public void testZeroCartValue() throws Exception {
		System.out.println("=== Test Case 7: Zero cart value ===");
		
		OfferRequest offerRequest = new OfferRequest(7, "FLATX", 10, Arrays.asList("p1"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(0);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(7);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be -10 (0-10)", -10, response.getCart_value());
	}

	@Test
	public void testFlatXGreaterThanCartValue() throws Exception {
		System.out.println("=== Test Case 8: FLATX offer greater than cart value ===");
		
		OfferRequest offerRequest = new OfferRequest(8, "FLATX", 100, Arrays.asList("p1"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(50);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(8);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be -50 (50-100)", -50, response.getCart_value());
	}

	@Test
	public void testHundredPercentOffer() throws Exception {
		System.out.println("=== Test Case 9: 100% discount ===");
		
		OfferRequest offerRequest = new OfferRequest(9, "FLAT100%", 100, Arrays.asList("p2"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(250);
		applyRequest.setUser_id(2);
		applyRequest.setRestaurant_id(9);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 0 (100% discount)", 0, response.getCart_value());
	}

	@Test
	public void testLargeCartValue() throws Exception {
		System.out.println("=== Test Case 10: Large cart value ===");
		
		OfferRequest offerRequest = new OfferRequest(10, "FLAT5%", 5, Arrays.asList("p3"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(10000);
		applyRequest.setUser_id(3);
		applyRequest.setRestaurant_id(10);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 9500 (10000-500)", 9500, response.getCart_value());
	}

	@Test
	public void testMinimumCartValue() throws Exception {
		System.out.println("=== Test Case 11: Minimum cart value ===");
		
		OfferRequest offerRequest = new OfferRequest(11, "FLAT1%", 1, Arrays.asList("p1"));
		boolean offerAdded = addOffer(offerRequest);
		Assert.assertTrue("Offer should be added successfully", offerAdded);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(1);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(11);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Cart value should be 0 (1-0.01 rounded)", 0, response.getCart_value());
	}

	@Test
	public void testMultipleOffersForSameRestaurant() throws Exception {
		System.out.println("=== Test Case 12: Multiple offers for same restaurant ===");
		
		OfferRequest offerRequest1 = new OfferRequest(12, "FLATX", 10, Arrays.asList("p1"));
		boolean offerAdded1 = addOffer(offerRequest1);
		Assert.assertTrue("First offer should be added successfully", offerAdded1);
		
		OfferRequest offerRequest2 = new OfferRequest(12, "FLATX", 20, Arrays.asList("p1"));
		boolean offerAdded2 = addOffer(offerRequest2);
		Assert.assertTrue("Second offer should be added successfully", offerAdded2);
		
		ApplyOfferRequest applyRequest = new ApplyOfferRequest();
		applyRequest.setCart_value(100);
		applyRequest.setUser_id(1);
		applyRequest.setRestaurant_id(12);
		
		ApplyOfferResponse response = applyOffer(applyRequest);
		Assert.assertEquals("Should apply first matching offer: 90 (100-10)", 90, response.getCart_value());
	}

	public boolean addOffer(OfferRequest offerRequest) throws Exception {
		String urlString = BASE_URL + OFFER_ENDPOINT;
		URL url = new URL(urlString);
		HttpURLConnection con = (HttpURLConnection) url.openConnection();
		con.setDoOutput(true);
		con.setRequestProperty("Content-Type", "application/json");
		con.setRequestMethod("POST");

		String postParams = mapper.writeValueAsString(offerRequest);
		System.out.println("Adding offer: " + postParams);
		
		OutputStream os = con.getOutputStream();
		os.write(postParams.getBytes());
		os.flush();
		os.close();

		int responseCode = con.getResponseCode();
		System.out.println("Add Offer Response Code: " + responseCode);

		if (responseCode == HttpURLConnection.HTTP_OK) {
			BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
			System.out.println("Add Offer Response: " + response.toString());
			return true;
		} else {
			System.out.println("Add Offer request failed.");
			return false;
		}
	}

	public ApplyOfferResponse applyOffer(ApplyOfferRequest applyOfferRequest) throws Exception {
		String urlString = BASE_URL + APPLY_OFFER_ENDPOINT;
		URL url = new URL(urlString);
		HttpURLConnection con = (HttpURLConnection) url.openConnection();
		con.setDoOutput(true);
		con.setRequestProperty("Content-Type", "application/json");
		con.setRequestMethod("POST");

		String postParams = mapper.writeValueAsString(applyOfferRequest);
		System.out.println("Applying offer: " + postParams);
		
		OutputStream os = con.getOutputStream();
		os.write(postParams.getBytes());
		os.flush();
		os.close();

		int responseCode = con.getResponseCode();
		System.out.println("Apply Offer Response Code: " + responseCode);

		if (responseCode == HttpURLConnection.HTTP_OK) {
			InputStream responseStream = con.getInputStream();
			ApplyOfferResponse response = mapper.readValue(responseStream, ApplyOfferResponse.class);
			System.out.println("Apply Offer Response: " + mapper.writeValueAsString(response));
			return response;
		} else {
			System.out.println("Apply Offer request failed.");
			throw new Exception("Apply offer failed with response code: " + responseCode);
		}
	}

	@Test
	public void checkFlatXForOneSegment() throws Exception {
		List<String> segments = new ArrayList<>();
		segments.add("p1");
		OfferRequest offerRequest = new OfferRequest(1,"FLATX",10,segments);
		boolean result = addOffer(offerRequest);
		Assert.assertEquals(result,true);
	}
}
