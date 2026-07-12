<jsp:useBean id="admin" scope="request" class="es.feeds.admin.ServerAdmin" />
<% 
String action = request.getParameter("action");
out.println(admin.doAction(action));
%>
