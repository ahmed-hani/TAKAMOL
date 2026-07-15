<jsp:useBean id="channel" scope="request" class="es.feeds.channel.ChannelBean" />
<% 
channel.processRequest(request);
response.sendRedirect(request.getParameter("url"));
%>
