<jsp:useBean id="cm" scope="request" class="es.feeds.channel.ChannelManager" />
<%
  cm.deleteOldItems();
%>
