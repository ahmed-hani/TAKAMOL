<?xml version="1.0" encoding="UTF-8"?>
<jsp:useBean id="opml" scope="request" class="es.feeds.dir.OPMLManager" />
<% 
response.setContentType("text/xml");
out.println(opml.opmlExport());
%>
