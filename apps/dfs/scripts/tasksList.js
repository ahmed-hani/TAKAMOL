      // Workflow functions
      function fLockTask(obj, task_id) {
        var vMsgDiv = document.getElementById('msg');
        vMsgDiv.innerHTML = '';
        var xml = '';
        xml += getXmlRpcHeaderWKF("lockTask");
        xml += '<TASK>';
        xml += '  <ID>' + task_id + '</ID>';
        xml += '</TASK>';
        xml += '<LOCK_VALUE>SWITCH</LOCK_VALUE>';
        xml += getXmlRpcFooterWKF();
        var formRedirect = document.forms.redirect;
        var responseText = execXmlHttpWKF(xml);
        //alert (responseText);
       
        if (responseText.toUpperCase().indexOf("ERROR") == -1) {
          var doc = XmlDocument.create();
          doc.loadXML(responseText); 
          if (doc) {
            var eltLocked = doc.getElementsByTagName("IS_LOCKED")[0];
            var islocked = (eltLocked.text || eltLocked.textContent);
            if (islocked.toUpperCase() == "TRUE") {
              obj.src = "icons/icon16/icon_secu.png";
              alert('${tr.TaskSuccessfullyLocked}');
            }
            else {
              obj.src = "icons/icon16/icon_secu_off.png";
              alert('${tr.TaskSuccessfullyUnLocked}');
            }                
          }
        } 
        else {        
          vMsgDiv.innerHTML = responseText;
          if (winList['WndDiv']) winList['WndDiv'].open();
        }
      }
      


      function fVisuTask(task_id, status) {
        var xml = '';
        xml += getXmlRpcHeaderWKF("getUserTask");
        xml += '<TASK';
        if (status) {
            xml += ' State="' +  status +  '"' 
        }
        xml += '>';
        xml += '  <ID>' + task_id + '</ID>';
        xml += '</TASK>';
        xml += '<REQUIRED_ATTRIBUTES><LABEL/></REQUIRED_ATTRIBUTES>';
        xml += getXmlRpcFooterWKF();
        document.forms.sendVisu.TaskId.value = task_id;
        document.forms.sendVisu.xmlrpc.value = xml;
        document.forms.sendVisu.submit();
      }

      function fVisuDocuments(task_id) {
        document.forms.sendVisuDocs.TaskId.value = task_id;
        document.forms.sendVisuDocs.submit();
      }

      function fSort(SortFieldName, SortAscending) {
        var formSend = document.forms.send;
        formSend.SortFieldName.value = SortFieldName;
        formSend.SortAscending.value = SortAscending;
        formSend.submit();
      }

      function fUpload(task_id) {
        var formSend = document.forms.upload;
        formSend.TaskId.value = task_id;
        formSend.submit();
      }
