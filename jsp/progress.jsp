<%@ page language="java" contentType="text/html"
	import="es.cls.core.tools.*"%>
<%
    String code = request.getParameter("code");
    ProgressItem item = Progress.getItem(code);
    if (item != null) {
%>
<div><span style="float: left; font-size: 0.7em; color: white; background-color: blue;"><%=item.getCode()%></span>
	<div style="float: right; font-size: 0.7em; color: white; background-color: blue;">[<%=item.getCurrentNbr()%>]&nbsp;-&nbsp;<%=item.getPercent()%>%
	</div>
</div>
<p>&nbsp;</p>
<div>
	<div class="score-outer" style="margin-top: 0px; width: 5cm; margin-top: 5px; background-color: yellow;">
		<div class="score-inner" style="width: <%=item.getPercent()%>%; height: 2mm; background-color: green;">
			&nbsp;
		</div>
	</div>
</div>
<%
    }
%>