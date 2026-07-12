
/*
 * Ext-js use createContextualFragment method but this method doesn't exist in IE9.
 * see: dialog.show() in show method of task.htm templates
 * This code patch IE9 creating CreateContextualFragment method for Range object.
 */
if ((typeof Range !== "undefined") && !Range.prototype.createContextualFragment)
{
    Range.prototype.createContextualFragment = function(html)
    {
        var frag = document.createDocumentFragment(),
        div = document.createElement("div");
        frag.appendChild(div);
        div.outerHTML = html;
        return frag;
    };
}

function sendXmlHttpWKF(xmlrpc, formRedirect) {
  var response = execXmlHttpWKF(xmlrpc);
  verifyresponseXmlHttpWKF(response, formRedirect);
}

function execXmlHttpWKF(xmlrpc) {
  var xmlHttp = XmlHttp.create();
  var bAsync = false;
  xmlHttp.open('POST', 'Wkf?TemplateError=apps/dfs/templates/TplError.htm', bAsync);
  //xmlHttp.open('POST', 'Wkf', bAsync);
  //xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
  xmlHttp.setRequestHeader('charset', 'UTF-8');
  xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
  xmlHttp.send(xmlrpc);
  var vStr = xmlHttp.responseText;
  return vStr;
}


function verifyresponseXmlHttpWKF(vStr, formRedirect) {

  var processOK = false;
  if (vStr.substr(0, 5) == '<?xml') {
    var xmldoc=null;
    /*
     * document implementation exist in IE9 but it does not implement loadXML.
     * For IE prefer using activeXObject
     */
    if (window.ActiveXObject) {
        xmldoc = new ActiveXObject("Microsoft.XMLDOM");
        xmldoc.loadXML(vStr);
    } else if (document.implementation && document.implementation.createDocument) {
      xmldoc = document.implementation.createDocument("", "", null);
      xmldoc.loadXML(vStr);
    }
    if (xmldoc!=null && xmldoc.documentElement) {
      if (xmldoc.documentElement.nodeName.toUpperCase() != "ERROR") {
        if (formRedirect!=null){
          formRedirect.submit();
        }
        processOK = true;
      }
    }
  }
  if (processOK == false) {
        showError(vStr);
   }
}

function showError(message) {
    var vMsgDiv = document.getElementById('msg');
    if (vMsgDiv)  vMsgDiv.innerHTML = '';
    vMsgDiv.innerHTML = message;
    if (winList['WndDiv'])
      winList['WndDiv'].open();
}

function getXmlRpcFooterWKF()
{
  var xml = '';

  xml += '           </INPUT>\n'
  xml += '           ]]></string></value>\n';
  xml += '           </member>\n';
  xml += '           </struct>\n';
  xml += '         </value>\n';
  xml += '      </param>\n';
  xml += '   </params>\n';
  xml += '</methodCall>';

  return xml;
}



function getXmlRpcHeaderWKF(vMethodName,expand)
{
  var xml = '';
  xml = '<?xml version="1.0"?>\n';
  xml += '<methodCall>\n';
  xml += '   <methodName>' + vMethodName + '</methodName>\n';
  xml += '   <'+'params>\n';
  xml += '      <param>\n';
  xml += '         <value>\n';
  xml += '           <struct>\n';
  xml += '           <member>\n';
  xml += '           <name>Data</name>\n';
  xml += '           <value><string><![CDATA[\n';
  if(expand){
  xml += '           <INPUT expand="yes">\n'
 }else{
  xml += '           <INPUT>\n'
 }

  return xml;
}

function fStartProcess(processId) {

  var xml = getXmlRpcHeaderWKF("startProcess");
  xml += '<PROCESS>';
  xml += '  <ID>' + processId + '</ID>';
  xml += '</PROCESS>';
  xml += fAddArgurments();
  xml += getXmlRpcFooterWKF();
  sendXmlHttpWKF(xml, document.forms.redirectStartProcess);
}

/**
 * add argsFromFrame to retrieve args from child frame.
 * arg[i] contains the name,arg[i+1] contains the value
 */
function fSubmitTask(TaskId, transition,argsFromFrame) {
  var xml = getXmlRpcHeaderWKF("submitTask");
  if (transition) {
    xml += '<TASK transition="' + transition + '">';
  }
  else {
    xml += '<TASK>';
  }
  xml += '  <ID>'+ TaskId + '</ID>';
  xml += '</TASK>';
  xml += fAddArgurments(argsFromFrame);
  xml += getXmlRpcFooterWKF();

  sendXmlHttpWKF(xml, document.forms.redirectSubmitTask);
}
/**
 * add argsFromFrame to retrieve args from child frame.
 * arg[i] contains the name,arg[i+1] contains the value
 */
function fAddArgurments(argsFromFrame) {
  var formOutput = document.forms.output;
  var xml = "";
  if (formOutput) {
    xml += '<ARGUMENTS>';
    for (var i=0; i < formOutput.elements.length; i++) {
      var objValue = "";
      obj = formOutput.elements[i];
      if (obj.tagName == 'INPUT' || obj.tagName == 'SELECT') {
        if (obj.type == 'checkbox')
          objValue = obj.checked;
        else
          objValue = obj.value;
      }
      else if (obj.tagName == 'TEXTAREA')
        objValue = obj.innerText;

      xml += '  <ARGUMENT>';
      xml += '    <NAME>' + obj.name + '</NAME>';
      xml += '    <VALUE>[[[[[[' + objValue + ']]]]]]</VALUE>';
      xml += '  </ARGUMENT>';
    }
    /*
     * add argsFromFrame to retrieve args from child frame.
     * arg[i] contains the name,arg[i+1] contains the value
     */
    if(argsFromFrame && argsFromFrame.length%2==0) {
	    for(var i=0;i<argsFromFrame.length;i=i+2) {
	    	 xml += '  <ARGUMENT>';
	         xml += '    <NAME>' + argsFromFrame[i] + '</NAME>';
	         xml += '    <VALUE>[[[[[[' + argsFromFrame[i+1] + ']]]]]]</VALUE>';
	         xml += '  </ARGUMENT>';
	    }
    }
    xml += '</ARGUMENTS>';
  }
  return xml;
}
function fRedirectTask() {
  window.open('about:blank', '_self');
  if (window.parent && window.parent.LIST) {
    window.parent.LIST.document.forms.send.submit();
  }
  if (window.parent && window.parent.BskIdent && window.parent.BskIdent.fRedirectTask) {
    window.parent.BskIdent.fRedirectTask();
  }
}


function fInitCheckBoxes() {
  fInitFormCheckBoxes(document.forms.input);
  fInitFormCheckBoxes(document.forms.output);
}

function fInitFormCheckBoxes(form) {
  if (form)
    for (var i = 0; i < form.elements.length; i++) {
      var vElt = form.elements[i];
      if (vElt.tagName == 'INPUT' && vElt.type == 'checkbox')
        if (vElt.value=="true")
          vElt.checked=true;
    }
}

function fInit() {
  fInitCheckBoxes();
  winInit();
}


function showHideDetails(butDetails, ShowLabel, HideLabel) {
    var detailsDiv = document.getElementById("details");
    if (detailsDiv.style.display == "none"){
      var details = document.getElementById("container").value;
      var newDetails = details.replace(/\r\n/g, "<BR>");
      newDetails = newDetails.replace(/\n/g, "<BR>");
      detailsDiv.innerHTML = newDetails;
      detailsDiv.style.display = "";
      butDetails.value = HideLabel;
    }
    else {
      detailsDiv.style.display = "none";
      butDetails.value = ShowLabel;
    }
  }


function fSetPage(iPage) {
  fSetPagingInfos(iPage);
  document.forms.send.submit();
}

function fRefresh() {
  fSetPagingInfos();
  document.forms.send.submit();
}

function fSetPagingInfos(iNewPage) {
  var page = iNewPage;
  var newTPP;

  if (page== null) {
      try {
        page = document.body.getAttribute("csPage");
      } catch (e) {page =0}
  }

  try {
    newTPP = document.getElementById("TPP").value;
  } catch (e) { }




  document.forms.send.Page.value = page;
  document.forms.send.MaxPerPage.value = newTPP;
}



function fLockTaskButton(obj, task_id,lock) {
    var vMsgDiv = document.getElementById('msg');
    vMsgDiv.innerHTML = '';
    var xml = '';
    xml += getXmlRpcHeaderWKF("lockTask");
    xml += '<TASK>';
    xml += '  <ID>' + task_id + '</ID>';
    xml += '</TASK>';
    var lockMode = lock;
    if (lockMode == true) {
        lockMode = "LOCK";
    }
    else if (lockMode == false){
        lockMode = "SWITCH";
    }
    xml += '<LOCK_VALUE>' + lockMode + '</LOCK_VALUE>';

    xml += getXmlRpcFooterWKF();
    var formRedirect = document.forms.redirect;
    var responseText = execXmlHttpWKF(xml);
//trim
    responseText = responseText.replace(/^\s*|\s*$/g,"");
    responseText = responseText.replace(/\r*|\n*$/g,"");
        
        if (responseText.substr(0,5) == "<?xml") {
            var doc = XmlDocument.create();
            doc.loadXML(responseText);
            //interactive error
            var error =  doc.getElementsByTagName("error");
            if (error.length>0) {
                var interactive = error[0].getAttribute("interactive");
                if(interactive == "true") {
                    var eltMessage = doc.getElementsByTagName("message")[0];
                    var message = eltMessage.text || eltMessage.textContent;
                    if (confirm(message + "\n${tr.DoYouWantToContinue?}")) {
                        fLockTaskButton(obj, task_id,"UNLOCK_FORCE");
                    }
                }
            }
            
            else {
                var eltLocked = doc.getElementsByTagName("IS_LOCKED")[0];
                var islocked = (eltLocked.text || eltLocked.textContent);
                if (islocked.toUpperCase() == "TRUE") {
                    obj.src = "icons/icon16/icon_secu_alert.png";
                    openModal('${tr.TaskSuccessfullyLocked}');
                }
                else {
                    obj.src = "icons/icon16/icon_secu.png";
                    openModal('${tr.TaskSuccessfullyUnLocked}');
                }
            }
        }
        else {
            vMsgDiv.innerHTML = responseText;
            if (winList['WndDiv']) winList['WndDiv'].open();
        }
    
    
  }

function openModal(msg){
    $("<div id='modalwnd'></div>").appendTo($("#TASKS_LIST"));
    $("#modalwnd").html("<img src='icons/icon48/accept.png' /><br/><br/>"+msg);
    $("#modalwnd").fadeIn();
    $('#modalwnd').css('bottom','-30px');
    setTimeout("$('#modalwnd').css('bottom','-500px')", 3000);
}


function removeTasks(bsk, prefixURI) {
    var tasksURI = new Array();
    var tableTasks = document.getElementById("TASKS");

    var url="BSKUtilities?BSKService=MngObj&Command=del&BasketCode="+bsk+"&InfosData=";
    var rows = tableTasks.tBodies[0].rows;
    for (var i=0; i<rows.length; i++) {
      var checkbox = rows[i].cells[1].getElementsByTagName("INPUT")[0];
      if (checkbox.checked) {
          var taskId = checkbox.value;
          tasksURI.push(prefixURI + taskId);
      }
    }
    url +=  tasksURI.join(",")

    var xmlHttp = XmlHttp.create();
    xmlHttp.open('POST', url, false);
    xmlHttp.setRequestHeader('charset', 'UTF-8');
    xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttp.send();

    var responseText = xmlHttp.responseText;;
    if(responseText.indexOf("error")<0){
        window.parent.refreshActiveNode();
    }
}

function checkAll(obj){
  if(obj.checked == true){
     var chkbxList = document.getElementsByTagName("input");
     for (var i = 0 ; i < chkbxList.length ; i++){
        if (chkbxList[i].type == "checkbox"){
          chkbxList[i].checked = "checked";
        }
     }
   }else{
     var chkbxList = document.getElementsByTagName("input");
     for (var i = 0 ; i < chkbxList.length ; i++){
        if (chkbxList[i].type == "checkbox"){
          chkbxList[i].checked = "";
        }
     }
   }
}

function changeBasket(obj) {
}


