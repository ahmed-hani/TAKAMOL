<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

<%@page import="es.cls.core.db.DBUtil"%>
<%@page import="es.cls.core.db.DBConnectionManager"%><html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>Insert title here</title>
</head>
<body>


<%

DBConnectionManager conMan;
String[]            dsNames;
boolean            ok;

conMan = DBConnectionManager.getInstance();

dsNames = conMan.getDataSourcesName();
ok = true;
for (int i=0 ; i < dsNames.length && ok ; i++) {
    String dbName;
    
    dbName = dsNames[i];
    
    ok = DBConnectionManager.checkConnection(dbName);   
}

if (ok) {
    out.print("UP");    
}
else {
    out.print("CRITICAL");    
}


%>

</body>
</html>