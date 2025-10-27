package com.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dto.ResponseBO;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.model.User;
import com.service.ProfileService;
import com.service.ProfileServiceImpl;
import com.util.JsonUtil;


public class ProfileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	ProfileService profileService;

	Gson gson;

	@Override
	public void init() {
		profileService = new ProfileServiceImpl();
		gson = new Gson();
	}

    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}



	    

	    @Override
	    protected void doPut(HttpServletRequest request, HttpServletResponse response)
	            throws ServletException, IOException {
	    	 String jsonString = JsonUtil.readJsonBody(request);
	 	    JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);

	 	    // Step 2: Extract action
	 	    String action = jsonObject.get("action").getAsString();
	 	    System.out.println(action + " PUT called");

	 	    ResponseBO<?> res = null;

	       
	            switch (action) {
	                case "changePassword": {
	                    int userId = jsonObject.get("userId").getAsInt();
	                    String currentPassword = jsonObject.get("currentPassword").getAsString();
	                    String newPassword = jsonObject.get("newPassword").getAsString();

	                    res = profileService.changePassword(userId, currentPassword, newPassword);
	                    break;
	                }
	                case "updateProfile": {
	                	try {
	                	 User userToUpdate = new User();

	 	                userToUpdate.setId(jsonObject.get("id").getAsInt());
	 	                userToUpdate.setName(jsonObject.get("name").getAsString());
	 	                if (jsonObject.has("phone") && !jsonObject.get("phone").isJsonNull()) {
	 	                    userToUpdate.setPhone(jsonObject.get("phone").getAsString());
	 	                }

	 	                if (jsonObject.has("address") && !jsonObject.get("address").isJsonNull()) {
	 	                    userToUpdate.setAddress(jsonObject.get("address").getAsString());
	 	                }

	 	                if (jsonObject.has("city") && !jsonObject.get("city").isJsonNull()) {
	 	                    userToUpdate.setCity(jsonObject.get("city").getAsString());
	 	                }

	 	                if (jsonObject.has("country") && !jsonObject.get("country").isJsonNull()) {
	 	                    userToUpdate.setCountry(jsonObject.get("country").getAsString());
	 	                }

	 	                if (jsonObject.has("gender") && !jsonObject.get("gender").isJsonNull()) {
	 	                    userToUpdate.setGender(jsonObject.get("gender").getAsString());
	 	                }

	 	                if (jsonObject.has("dob") && !jsonObject.get("dob").isJsonNull()) {
	 	                    String dobStr = jsonObject.get("dob").getAsString();
	 	                    if (!dobStr.isEmpty()) { // Optional: skip empty strings
	 	                        userToUpdate.setDob(Date.valueOf(dobStr));
	 	                    }
	 	                }

	 	                res = profileService.updateProdile(userToUpdate);
	 	            } catch (Exception e) {
	 	                e.printStackTrace();
	 	                res = new ResponseBO<>(false, "Invalid data for User Update: " + e.getMessage(),
	 	                        null, HttpServletResponse.SC_BAD_REQUEST);
	 	            }

	                    break;
	                }

	                default:
	                    res = new ResponseBO<>(false, "Unknown action: " + action, null, HttpServletResponse.SC_BAD_REQUEST);
	                    break;
	            }
	            
	    		JsonUtil.sendJson(response, res);

	    }
	

	
	

}
