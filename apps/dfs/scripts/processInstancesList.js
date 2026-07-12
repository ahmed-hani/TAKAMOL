

//sorting
function fSort(SortFieldName, SortAscending) {
  var formSend = document.forms.send;
  formSend.SortFieldName.value = SortFieldName;
  formSend.SortAscending.value = SortAscending;
  formSend.submit();
}

// Process management functions
function fSuspendProcessInstances(pi_id) {
  var xml = '';
  xml += getXmlRpcHeaderWKF("suspendProcessInstances");
  xml += '<FILTERS>';
  xml += '  <FILTER>';
  xml += '    <FIELD_NAME>ID</FIELD_NAME>';
  xml += '    <OPERATOR>EQ</OPERATOR>';
  xml += '    <VALUE type="Id">' + pi_id + '</VALUE>';
  xml += '  </FILTER>';
  xml += '</FILTERS>';
  xml += getXmlRpcFooterWKF();
  //alert(xml);
  var formRedirect = document.forms.redirectSuspend;
  sendXmlHttpWKF(xml, formRedirect);
}

function fStopProcessInstances(pi_id) {
  var xml = '';
  xml += getXmlRpcHeaderWKF("stopProcessInstances");
  xml += '<FILTERS>';
  xml += '  <FILTER>';
  xml += '    <FIELD_NAME>ID</FIELD_NAME>';
  xml += '    <OPERATOR>EQ</OPERATOR>';
  xml += '    <VALUE type="Id">' + pi_id + '</VALUE>';
  xml += '  </FILTER>';
  xml += '</FILTERS>';
  xml += getXmlRpcFooterWKF();
  //alert(xml);
  var formRedirect = document.forms.redirectStop;
  sendXmlHttpWKF(xml, formRedirect);
}

function fResumeProcessInstances(pi_id) {
  var xml = '';
  xml += getXmlRpcHeaderWKF("resumeProcessInstances");
  xml += '<FILTERS>';
  xml += '  <FILTER>';
  xml += '    <FIELD_NAME>ID</FIELD_NAME>';
  xml += '    <OPERATOR>EQ</OPERATOR>';
  xml += '    <VALUE type="Id">' + pi_id + '</VALUE>';
  xml += '  </FILTER>';
  //xml += '  <FILTER>ALL</FILTER>';
  xml += '</FILTERS>';
  xml += getXmlRpcFooterWKF();
  //alert(xml);
  var formRedirect = document.forms.redirectResume;
  sendXmlHttpWKF(xml, formRedirect);
}

function fVisuHistory (pi_id) {
  var formHistory = document.forms.history;
  formHistory.ProcessInstanceId.value = pi_id;
  formHistory.submit();
}


function fDeleteProcessInstance(pi_id) {
  var xml = '';
  xml += getXmlRpcHeaderWKF("deleteProcessInstances");
  xml += '<FILTERS>';
  xml += '  <FILTER>';
  xml += '    <FIELD_NAME>ID</FIELD_NAME>';
  xml += '    <OPERATOR>EQ</OPERATOR>';
  xml += '    <VALUE type="Id">' + pi_id + '</VALUE>';
  xml += '  </FILTER>';
  //xml += '  <FILTER>ALL</FILTER>';
  xml += '</FILTERS>';
  xml += getXmlRpcFooterWKF();
  //alert(xml);
  var formRedirect = document.forms.redirectDelete;
  sendXmlHttpWKF(xml, formRedirect);
}


function fVisuProcDef(pi_id) {
  var url = "ShowPage?UseFM=yes&Template=apps/jbpm/templates/graph.htm&ProcessInstanceId=" + pi_id;
  window.open(url,'_popup');
}

