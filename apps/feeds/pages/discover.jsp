<jsp:useBean id="site" scope="request" class="es.feeds.channel.Site" />
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"
    import="java.util.*"
    %>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Insert title here</title>
</head>
<body>
<% 
String url = request.getParameter("url");
List feedList = site.getFeedList(url);
System.out.println("feedList size = " + feedList.size());
if (feedList.size() > 1) {
    request.setAttribute("feedList", feedList);
    request.getRequestDispatcher("choose-link.vm").forward(request, response);
} else if (feedList.size() == 1) {
    Map map = (Map) feedList.get(0);
    String link = (String) map.get("resource");
    String title = (String) map.get("title");
    String linkType = (String) map.get("type");
    response.sendRedirect("choose-tags.vm?class=ucm,cm&url=" + url + "&link=" + link 
            + "&title=" + title + "&type=" + linkType);
} else {
    out.println("Feed channel not found");
}
%>

</body>
</html>