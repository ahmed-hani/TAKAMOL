<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"
    import="es.cls.ft.*, java.util.*"
    %>
<%  
FTIndex index = new FTIndex();
String indexName = request.getParameter("IndexName");
String fieldName = request.getParameter("FieldName");
String tmplFieldName = request.getParameter("TFN");
String value = request.getParameter(tmplFieldName);
System.out.println(indexName + " - " + fieldName + " - " + value + " - " + request.getQueryString());

List list = index.readContent(indexName, value, fieldName, 15);
out.println("<div>");
for (int i = 0; i < list.size(); i++) {
    ESTerm term = (ESTerm) list.get(i);
    out.println("<div><span class='term'>" + term.text + "</span><span class='count'>" + term.count + "</span></div>");
}
out.println("</div>");
System.out.println(list.size());
%>
