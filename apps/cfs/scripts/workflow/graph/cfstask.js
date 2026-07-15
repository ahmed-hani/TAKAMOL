var TabsCFSTask;
function initTabsCFSTask() {

    TabsCFSTask = new Ext.TabPanel('cfsTask-tabs');

    var tabGeneral = TabsCFSTask.addTab('General', '${tr.TaskType}');
    tabGeneral.on('activate', showTaskType);

    var tabActions = TabsCFSTask.addTab('Actions', '${tr.GEDActions}');
    tabActions.on('activate', showActions);


    var tabActionsWorkflow = TabsCFSTask.addTab('ActionsWKF', '${tr.WorkflowActions}');
    tabActionsWorkflow.on('activate', showActionsWorkflow);

    var tabBaskets = TabsCFSTask.addTab('Baskets', '${tr.Baskets}');
    tabBaskets.on('activate', showBaskets);

    var tabBasketsRights = TabsCFSTask.addTab('BasketsRights', '${tr.BasketsRights}');
    tabBasketsRights.on('activate', showBasketsRights);

    var tabRules = TabsCFSTask.addTab('RulesSQL', '${tr.RulesSQL}');
    tabRules.on('activate', showRulesSQL);

    var tabRules = TabsCFSTask.addTab('Rules', '${tr.Rules}');
    tabRules.on('activate', showRules);
    //tabBefore.setUrl("GetRecords?DBName=data&TableName=CASE_TYPE_DOCUMENT&Template=Records/frmRecord.htm&Code=BS");
    //tabBefore.setUrl("ShowPage?UseFM=yes&Template=/apps/bsk/templates/mng/bskFrameBasket.htm");
    //tabBefore.on('activate', loadIframe);
    //resizeIframes(TabsNode);
    TabsCFSTask.activate(0);
}


function showTaskType() {
   InsertTaskTypeIfNotExist();
   loadIframe("General");
}

function InsertTaskTypeIfNotExist() {
  var bExist = false
  var strURL=  "GetRecords?DBName=${sd.cfsDBName}&TableName=TASK_TYPE&Keys=${TaskType}"
  var xmlHttp = XmlHttp.create();
  xmlHttp.open("POST", strURL, false);
  xmlHttp.send(null);
  //alert (xmlHttp.responseText);
  var doc = xmlHttp.responseXML;
  if (doc.documentElement) {
    var elts = doc.getElementsByTagName('record');
    if (elts.length >0) {
      bExist = true;
    }
  }

  if(!bExist) {
     var strURL=  "Modify?redirect=xmlhttp&DBName=${sd.cfsDBName}&TableName=TASK_TYPE&${sd.cfsDBName}.TASK_TYPE.ID=${TaskType}";
     xmlHttp = XmlHttp.create();
     xmlHttp.open('POST', strURL, false);
     xmlHttp.send(null);
     //alert (xmlHttp.responseText);
  }
}

function showActions() {
   loadIframe("Actions");
}

function showActionsWorkflow() {
   loadIframe("ActionsWKF");
}

function showTimer() {
   loadIframe("Timer");
}

function showBaskets() {
   loadIframe("Baskets");
}

function showBasketsRights() {
   loadIframe("BasketsRights");
}

function showRules() {
   loadIframe("Rules");
}

function showRulesSQL() {
    loadIframe("RulesSQL");
 }


function loadIframe(tabId, url) {

        var div = $(tabId)
        var src;
        if (url) {
          src = url;
        }
        else {
          src = div.getAttribute("csURL");
        }
        var iframe = $(div).down();
        var loaded = div.getAttribute("csLoaded");
        var reload = div.getAttribute("csReload");
        if (reload || !loaded) {
            iframe.src = src;
            div.setAttribute("csLoaded", true);
        }
}

var cfstask = {
        save :  function() {
             return this.saveIframe("General")
                 && this.saveIframe("Actions")
                 && this.saveIframe("ActionsWKF")
                 && this.saveIframe("Baskets")
                 && this.saveIframe("BasketsRights")
                 && this.saveIframe("RulesSQL")
                 && this.saveIframe("Rules");
        },
             
        saveIframe :  function(id) {
            var bret = true;
            var iframe = $(id).down();
            
            if (iframe && iframe.contentWindow && iframe.contentWindow.callbackSave) {
                try {
                    bret = iframe.contentWindow.callbackSave();
                }
                catch(e) {
                    bret = false;
                    TabsCFSTask.activate(id);
                    loadIframe(id);
                    alert(e);
                }
            }
            return bret;
        }
}       
