<jsp:useBean id="schema" scope="request" class="es.cls.orm.hib.DBSchema" />
<jsp:setProperty name="schema" property="*" />
<% 
schema.createSchema();
%>
