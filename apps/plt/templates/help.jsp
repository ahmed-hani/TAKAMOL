<%@include  file="header.jsp"%>
<!--
<dohelp>
   <usercode><![CDATA[]]></usercode>
   <version><![CDATA[]]></version>
   <portleturls>
      <renderurlview><![CDATA[]]></renderurlview>
      <renderurledit><![CDATA[]]></renderurledit>
      <actionurlview><![CDATA[]]></actionurlview>
      <actionurledit><![CDATA[]]></actionurledit>
   </portleturls>
</dohelp>
-->
<table>
  <thead>
    <tr>
      <th align="center" colspan="2">
        <font size="+1" color="navy">
          <b><%=objPortletTools.translate("Help")%></b>
        </font>
      </th>
    </tr>
  </thead>
  <tr>
    <td align="right">
      <b><%=objPortletTools.translate("UserCode")%></b>
    </td>
    <td align="left">
      <%=objPortletTools.getSE("usercode")%>
    </td>
  </tr>
  <tr>
    <td align="right">
      <b><%=objPortletTools.translate("About")%></b>
    </td>
    <td align="left">
      <%=objPortletTools.getPortletsInfos()%>
    </td>
  </tr>
  <tr>
    <td align="right">
      <b><%=objPortletTools.translate("Help")%></b>
    </td>
    <td align="left">
      <%=objPortletTools.translate("Portlet_HelpGblMsg")%>
    </td>
  </tr>
</table>
