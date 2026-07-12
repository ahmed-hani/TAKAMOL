<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"
    import="javax.servlet.http.*, java.util.*"
    %>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Session Variables</title>
</head>
<body>
  <table>
    <tr>
      <th>Name</th>
      <th>Value</th>
    </tr>
    <%  
    Enumeration en = session.getAttributeNames();
    while (en.hasMoreElements()) {
        String name = (String) en.nextElement();
        out.println("<tr><td>" + name + "</td><td>" + session.getAttribute(name) 
                + "</td></tr>");
    }
    %>
  </table>
</body>
</html>