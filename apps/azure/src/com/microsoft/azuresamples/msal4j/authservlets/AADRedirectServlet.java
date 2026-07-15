// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.

package com.microsoft.azuresamples.msal4j.authservlets;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class defines the endpoint for processing the redirect from AAD MSAL
 * Java apps using this sample's paradigm will require this.
 */
@WebServlet(name = "AADRedirectServlet", urlPatterns = "/auth/redirect")
public class AADRedirectServlet extends HttpServlet {
    private static Logger logger = Logger.getLogger(AADRedirectServlet.class.getName());

    @Override
    protected void doGet( HttpServletRequest req,  HttpServletResponse resp)
            throws ServletException, IOException {
    	  System.out.println("\n\n ------------------- req.getQueryString()----------- : "+req.getQueryString());
   //     logger.log(Level.FINE, "Request has come with params {0}", req.getQueryString());
        try {
            AuthHelper.processAADCallback(new IdentityContextAdapterServlet(req, resp));
            
            IdentityContextData context = new IdentityContextAdapterServlet(req, resp).getContext();
            System.out.println("\n\n ------------------- context.getAuthenticated()----------- : "+context.getAuthenticated());
            

System.out.println("Username: " + context.getUsername());
System.out.println("Roles: " + context.getRoles());
System.out.println("authenticated: " + context.getAuthenticated());

            if(context.getAuthenticated()){
            String userEmail=context.getAccount().username();
            String[] splited = userEmail.split("@");
            String usercode=splited[0];
            
            System.out.println("\n\n ------------------- userEmail----------- :"+userEmail);
            System.out.println("\n\n ------------------- usercode----------- :"+usercode+"\n\n\n");
            
            Cookie c = new Cookie("usercode", usercode);
            resp.addCookie(c);
            req.setAttribute("usercode", usercode);
            }
            	
//            req.getSession().setAttribute("et", "Connected");
//            logger.log(Level.INFO, "redirecting to home page.");
//            resp.addHeader("user", "1");
//            resp.sendRedirect("http://localhost:8080/NELC/loj");
//            req.setAttribute("message", "Hello world");
            RequestDispatcher dispatcher = req.getServletContext().getRequestDispatcher("/start");
            dispatcher.forward(req, resp);
        } catch (AuthException ex) {
        	System.out.println("\n\n final error message"+ ex.getMessage());
        	System.out.println("\n\n final ex.getStackTrace("+ Arrays.toString(ex.getStackTrace()));
            logger.log(Level.INFO, "redirecting to error page to display auth error to user.");
            resp.sendRedirect(resp.encodeRedirectURL(String.format(req.getContextPath() + "/auth_error_details?details=%s", ex.getMessage())));
        }
    }

}
