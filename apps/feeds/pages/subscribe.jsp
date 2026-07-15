<jsp:useBean id="ucm" scope="request" class="es.feeds.subscription.UCMBean" />
<jsp:setProperty name="ucm" property="*" />
<% ucm.updateUserChannel(); %>
Writing...