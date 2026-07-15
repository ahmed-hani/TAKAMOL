<jsp:useBean id="prog" scope="session" class="es.feeds.admin.Progress" />
<%@ page language="java" contentType="text/javascript; charset=ISO-8859-1"  
    pageEncoding="ISO-8859-1"
    import="es.cls.core.AppBean" %>
  $("parsingProg").innerHTML = '<div class="score-outer"><div class="score-inner" style="width: <%=prog.getParsingPrc()%>cm">&nbsp;</div></div>  <%= AppBean.getProperty("parsingProg") %>';
  $("mailingProg").innerHTML = '<div class="score-outer"><div class="score-inner" style="width: <%=prog.getMailingPrc()%>cm">&nbsp;</div></div>  <%= AppBean.getProperty("mailingProg") %>';
  $("dmProg").innerHTML = '<div class="score-outer"><div class="score-inner" style="width: <%=prog.getDMPrc()%>cm">&nbsp;</div></div>  <%= AppBean.getProperty("dmProg") %>';
  $("gdmProg").innerHTML = '<div class="score-outer"><div class="score-inner" style="width: <%=prog.getGDMPrc()%>cm">&nbsp;</div></div>  <%= AppBean.getProperty("gdmProg") %>';
  $("purgingProg").innerHTML = '<div><span class="ctr" style="margin-left: <%=prog.getPrc("purgingProg")%>cm"><%=AppBean.getProperty("purgingProg-i")%></span><div class="score-outer" style="margin-top: 0px"><div class="score-inner" style="width: <%=prog.getPrc("purgingProg")%>cm">&nbsp;</div></div></div>  <%= AppBean.getProperty("purgingProg") %>';
  