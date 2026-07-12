<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"
    import="es.feeds.item.*"
    %>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Item interest</title>
</head>
<body>
<div style="height: 100%; width: 100%; ">
<div style="top: 50%; text-align: center;">
<%  
String itemId = request.getParameter("Item");
if (itemId != null && itemId.length() > 0) {
    ItemManager im = new ItemManager();
    Item item = im.incInterest(Integer.parseInt(itemId));
    if (item != null) {
    	out.println("Total interest for item : <span style='font-weight: bold'>[" + item.getTitle() 
                	+ "]</span>  = " + item.getInterest());
    }
}
%>
</div>
</div>
</body>