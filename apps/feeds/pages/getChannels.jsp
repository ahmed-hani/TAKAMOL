<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"
    import="es.feeds.channel.*, es.feeds.subscription.*, java.util.*,
    es.cls.core.clsStaticData, org.jdom.Element"
    %>
<%
String cn = clsStaticData.getParamString("ContextName");
String infoType = request.getParameter("infoType");
FeedUser user = new FeedUserManager().getFeedUser(infoType);
if (user != null) {
String content = user.getContent();

org.jdom.input.SAXBuilder builder = new org.jdom.input.SAXBuilder();
org.jdom.Document doc = builder.build(new java.io.StringReader(content));
Element rootElt = doc.getRootElement();
List cols = rootElt.getChildren();
for (int j = 0; j < cols.size(); j++) {
    Element col = (Element) cols.get(j);
%>
<span id="col-<%=j%>" class="column">
<%
    List channels = col.getChildren();
    for (int i = 0; i < channels.size(); i++) {
        Element channelElt = (Element) channels.get(i);
        String channelId = channelElt.getAttributeValue("id");
        Channel channel = new ChannelManager().getChannelById(Integer.parseInt(channelId));
        int procRate = channel.getProcRate().intValue() * 60;
        %>
        <span class="channel" channelId="<%=channel.getId()%>">
        <div class="channel-header"><img id="img-<%=channel.getId()%>" src="<%=cn%>/images/other/minus.gif" class="mp" onclick="showHide(this);" />&nbsp;<a href="<%=channel.getUrl()%>" target="_blank"><%=channel.getTitle()%></a></div>
        <div id="$channel.id" class="channel-body">Loading...</div>
        <script type="text/javascript" language="javascript" charset="utf-8">
//         <![CDATA[
            new Ajax.PeriodicalUpdater("$channel.id", "channelItems.vm", {method: 'get', parameters: "class=im&channelId=$channel.id", frequency: <%=procRate%>});
//         ]]>
        </script>
        </span>
<%
    }
%>
</span>
<%
}} else {
%>
  <span id="col-1" class="column">&nbsp;</span>
  <span id="col-2" class="column">&nbsp;</span>
  <span id="col-3" class="column">&nbsp;</span>
<%
}
%>
