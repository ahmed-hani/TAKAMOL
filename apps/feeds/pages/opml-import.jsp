<jsp:useBean id="opml" scope="request" class="es.feeds.dir.OPMLManager" />
<% 
String path = opml.upload(request);
System.out.println(path);
opml.opmlImport(path);
out.println("ok");
%>
