<%@ taglib uri="http://java.sun.com/portlet" prefix="portlet" %>
<%@ page import="es.cls.plt.commons.IPortletTools" %>
<%@ page import="org.jdom.Element" %>

<portlet:defineObjects />
<% IPortletTools objPortletTools =  (IPortletTools)renderRequest.getPortletSession().getAttribute("PortletTools"); %>
<% Element eltRoot =  (Element)renderRequest.getPortletSession().getAttribute("PortletEltRoot"); %>
<!-- Template : <%=objPortletTools.getTemplatePath()%> -->
<!--
<p align="right">
  <table border="1">
    <tr>
      <td align="left">
        <i>
          <font size="-1">
            Portlet Mode: <b><%= renderRequest.getPortletMode().toString() %></b>
          </font>
          <br>
          <font size="-1">
            Window State: <b><%= renderRequest.getWindowState().toString() %></b>
          </font>
        </i>
      </td>
    </tr>
  </table>
</p>
-->
