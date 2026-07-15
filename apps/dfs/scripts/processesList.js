function fViewProcess(process_id) {
  var xml = '';
  xml += getXmlRpcHeaderWKF("getProcess");
  xml += '<PROCESS>'
  xml += '  <ID>' + process_id + '</ID>';
  xml += '</PROCESS>'
  xml += '<REQUIRED_ATTRIBUTES><NAME/></REQUIRED_ATTRIBUTES>';
  xml += getXmlRpcFooterWKF();
  document.forms.sendVisu.ProcessId.value = process_id;
  document.forms.sendVisu.xmlrpc.value = xml;
  document.forms.sendVisu.submit();
}


function fDeleteProcess(process_id) {
  var xml = '';
  xml += getXmlRpcHeaderWKF("deleteProcess");
  xml += '<PROCESS>'
  xml += '  <ID>' + process_id + '</ID>';
  xml += '</PROCESS>'
  xml += getXmlRpcFooterWKF();
  //alert(xml);
  var formRedirect = document.forms.redirectDelete;
  sendXmlHttpWKF(xml, formRedirect);
}

function fVisuInstances(process_id) {
  document.forms.sendVisuInstances.ProcessId.value = process_id;
  document.forms.sendVisuInstances.submit();
}
