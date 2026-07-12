<%@ page language="java" contentType="text/javascript; charset=ISO-8859-1"  
    pageEncoding="ISO-8859-1"
    import="java.util.*, es.cls.core.AppBean" %>
<%
Set set = request.getParameterMap().entrySet();
Iterator iter = set.iterator();
while (iter.hasNext()) {
    Map.Entry entry = (Map.Entry) iter.next();
    String[] value = (String[]) entry.getValue();
    AppBean.setProperty((String) entry.getKey(), value[0]);
}
%>
