package es.cls.ctsc;

import java.io.IOException;
import java.security.Principal;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.srv.core.ESServlet;

public class SamlServlet extends ESServlet {
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
System.out.println("\n\n\n\n\n\n SAML");
		super.doPost(request, response);
	}

	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		System.out.println("\n\n\n\n\n\n SAML");
		super.doGet(request, response);
	}
}
