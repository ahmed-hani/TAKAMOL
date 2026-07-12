
function builQuery(criteria){
	var query = "";
    query = "cs_contents:(" + criteria + "*)";
    query += " OR cs_docs:(" + criteria + "*)";
    query += " OR cs_annots:(" + criteria + "*)";
	return query;
}

function showRecordFromIndexFaq(relIndex, viewCode) {
  var checked = true;
  var record = getRecord();
  if (record) {
    checked = record.autoSave();
  }
  if (checked) {
    var recordIndex =  RS.getRecord(relIndex);
    if (recordIndex) {
      var VM = getViewManager();
      if ( VM != null) {
        if (viewCode) {
          VM.setView(viewCode);
        }
        else {
          VM.setAutoView(recordIndex);
        }
        recordIndex.showDocs();
      }
    }
	showRecordFaq(RS,relIndex);
  }
}

 function doOnloadFaq() {
    try {
        ct = new Context(document.body);
        CT = ct;
    }
    catch (e) {
    }
    doOnchangeTemplateFaq();
  }

  function doOnchangeTemplateFaq() {
    var frameIdents = window.parent.parent.document.getElementById('gIdent');
    var forgetcontext = "false";
    if (CT) {
        forgetcontext = CT.getParam("R.LIST.ForgetContext");
    }
    if (forgetcontext == "true") {
        displayListWithGetRecordsFaq(null);
    }
    else {
        var query = frameIdents.getAttribute('csQuery');
        if (query) {
          displayListWithFTSearchFaq(query);
        }
        else {
          displayListWithGetRecordsFaq(frameIdents);
        }
      }
     if (CT && CT.getParam("R.LIST.OpenInsert") == 'true') {
       setTimeout ( addRecord, "500" );
     }
  }

  function displayListWithFTSearchFaq(query) {
    var formSend = document.forms.send;
    var servlet = 'FTSearch'
    formSend.action=servlet;
    formSend.Servlet.value=servlet;
    formSend.Query.value = unescape(query);
    setTemplate(formSend);
    formSend.submit();
  }

  function displayListWithGetRecordsFaq(frameIdents) {
    var formSend = document.forms.send;
    var servlet = 'GetRecords'
    formSend.action=servlet;
    formSend.Servlet.value=servlet;
    var where;
    var orderBy;
    var keys;
    var keepKeys;
    if (frameIdents) {
      var where = unescape(frameIdents.getAttribute('csWhere'));
      where = where.replace(/\"/g, "\\\"");
      var orderBy = frameIdents.getAttribute('csOrderBy');
      var keys = frameIdents.getAttribute('csKeys');
      var keepKeys = frameIdents.getAttribute('csKeepKeys');
    }
    displayListFaq(where, orderBy, keys, keepKeys);
  }

  function displayListFaq(where, orderBy, keys, keepKeys) {
    var formSend = document.forms.send;
    var servlet = 'GetRecords'
    formSend.action=servlet;
    formSend.Servlet.value=servlet;

    where = where?where:"";
    orderBy = orderBy?orderBy:"";
    keys = keys?keys:"";
    keepKeys = keepKeys?keepKeys:"";

    formSend.Where.value = where;
    formSend.OrderBy.value = orderBy;
    formSend.Keys.value = keys;
    formSend.KeepKeys.value = keepKeys;
    if (formSend.ContextParams) {
        if (CT) {
            formSend.ContextParams.value = CT.getAllParamsString();
        }
        else {
            formSend.ContextParams.value = "";
        }
    }
    setTemplateFaq(formSend)
    formSend.submit();
  }


  function setTemplateFaq(formSend) {
	formSend.Template.value = "apps/faq/templates/Records/gIdents.htm";
  }
  
  function getTemplate(record) {
  var template = 'apps/faq/templates/Records/frmRecord.htm';
    mode = record.getMode();
  if (mode && mode == Record.MODE_UPDATE) {
      template = 'apps/faq/templates/Records/frmUpdate.htm';
  }
  return template;
}

function record_showFaq(record, mode, target) {
if (record) {
    record.setMode(mode);
    var url = 'ShowPage?UseFM=yes&DBName=' + record.getDBName() + '&TableName=' + record.getTableName();
    url += '&Code=' + record.getKey() + '&Template='+getTemplate(record);
    url += '&IsUKFieldAlpha=' + record.isUkFieldAlpha();
    var recordSet = record.getRecordSet();
    if (recordSet) {
      url += '&BasketType=' + recordSet.getAttribute("BasketType", true);
    }
    var context = record.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    if (target) {
      target.location=url;
    }
    else {
      window.open(url, 'recordView');
    }
  }
}

  
  function loadSearch() {
    if (!this.isSearchLoaded()) {
      var mode = this.getMode();
      var formSend = document.forms.send;
      if (mode == this.MODE_SEARCHMULTI) {
        formSend.Template.value = "apps/faq/templates/Search/frmSimpleMulti.htm";
      }
      else {
        formSend.Template.value = "apps/faq/templates/Search/frmSearch.htm";
      }
      formSend.target = "frmSearchAndRecords_Search";
      formSend.submit();
      this.setSearchLoaded(true);
    }
  }
  
 
  function showRecordFaq(RS , rowIndex) {
	var record = RS.getRecord(rowIndex);
	if (record) {
	  RS.setCurrentRecord(record);
	  showFaq(record , null ,null);
	}
	return record;
  }
  

function showFaq(record,mode, target) {
    try {
      record_showFaq(record, mode, target);
    }
    catch (e) {}
  }
