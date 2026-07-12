<%@page import="es.feeds.GlobalConstants"%>
<%@page import="es.cls.orm.hib.DataAccess"%>
<%@page import="es.cls.core.clsStaticData"%>
<%@page import="java.util.Date"%>
<%@page import="es.feeds.item.Item"%>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"  pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Select Page/title>
</head>
<body>
<%
  Item item = new Item();
  String cid = clsStaticData.getParamString("feeds-select-channel-id", "2000");
  item.setChannelId(Integer.parseInt(cid));
  item.setTitle(request.getParameter("title"));
  item.setContent(request.getParameter("content"));
  item.setLink(request.getParameter("link"));
  item.setMailed(new Integer(0));
  item.setInterest(new Integer(0));
  Date date = new Date();
  item.setCreDate(date);
  item.setCreated(date);
  try {
      DataAccess dao = new DataAccess(GlobalConstants.FEEDS_DBNAME);
      item = (Item) dao.saveOrUpdate(item);
      item.prepIncIndexing("I");
  }
  catch (Exception e) {
      clsStaticData.tra.warn("Save or Update error", e);
  }
%>

<p>OK ... New Item Key = <%=item.getKey()%></p>
</body>
</html>