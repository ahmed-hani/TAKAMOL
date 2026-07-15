  var TOOLBAR;
  Toolbar.frameRows =  new Array("27", "0", "0", "0");
  Toolbar.tabs = new Array("search", "result", "desc");


  function Toolbar() {
    var body = document.body;
    this.dbName = body.getAttribute("csDBName");
    this.tableName = body.getAttribute("csTableName");
    this.mode = body.getAttribute("csMode");
    this.searchType = body.getAttribute("csSearchType");
    this.MODE_SEARCH = "search";
    this.MODE_SEARCHMULTI = "searchMulti"
    this.obj=body;
  }

  Toolbar.prototype.getMode = function() {
    return this.mode;
  }

  Toolbar.prototype.getDBName = function() {
    return this.dbName
  }

  Toolbar.prototype.getTableName = function() {
    return this.tableName
  }

  Toolbar.prototype.getSearchType = function() {
    return this.searchType
  }



  Toolbar.prototype.getFrameDesc = function() {
    if (!this.frameDesc) {
      this.frameDesc = window.parent.document.getElementById('frmSearchAndRecords_Desc');
    }
    return this.frameDesc;
  }

  Toolbar.prototype.getFrameSearch = function() {
    if (!this.frameSearch) {
      this.frameSearch = window.parent.document.getElementById('frmSearchAndRecords_Search');
    }
    return this.frameSearch;
  }

  Toolbar.prototype.getFrameResult = function() {
    if (!this.frameResult) {
      this.frameResult = window.parent.document.getElementById('frmSearchAndRecords_Records');
    }
    return this.frameResult;
  }

  Toolbar.prototype.isSearchLoaded = function() {
    var bRet = false;
    if (this.isSLoaded) {
      bRet = true;
    }
    return bRet;
  }

  Toolbar.prototype.setSearchLoaded = function(loaded) {
    this.isSLoaded = loaded;
  }

  Toolbar.prototype.isDescLoaded = function() {
    var bRet = false;
    if (this.isDLoaded) {
      bRet = true;
    }
    return bRet;
  }

  Toolbar.prototype.setDescLoaded = function(loaded) {
    this.isDLoaded = loaded;
  }


  Toolbar.prototype.getOtherTabs = function (tabId) {
    var otherTabs = new Array();
    for (var i=0; i<Toolbar.tabs.length; i++) {
      if (Toolbar.tabs[i] != tabId) {
        otherTabs.push(Toolbar.tabs[i]);
      }
    }
    return otherTabs;
  }

  Toolbar.prototype.getRank = function (tabId) {
    var rank=0;
    for (var i=0; i<Toolbar.tabs.length; i++) {
      if (Toolbar.tabs[i] == tabId) {
        rank = i+1;
        break;
      }
    }
    return rank;
  }


  Toolbar.prototype.getRows = function() {
    var rows = new Array(Toolbar.frameRows.length);
    for (i=0; i<Toolbar.frameRows.length; i++) {
      rows[i] = Toolbar.frameRows[i];
    }
    return rows;
  }

  Toolbar.prototype.displayTab = function (tabId) {
    var frame = window.parent.document.getElementById('frmSearchAndRecords');

    var rank = this.getRank(tabId);
    var rows = this.getRows();
    rows[rank] = "*";
    frame.rows = rows;

    this.showOneTab(tabId, true);
    var otherTabs = this.getOtherTabs(tabId);
    for (i=0; i<otherTabs.length; i++) {
      this.showOneTab(otherTabs[i], false);
    }
  }


  Toolbar.prototype.showOneTab = function (tabId, state) {
    var bgcolor;
    var bgcolor_lis;
    var suffix;

    if (state) {
      bgcolor = "#7C7C7C";
      txtColor = "#FFFFFF";
      bgcolor_lis = "#0F0F0F"
      suffix = "_on";
    }
    else {
      bgcolor = "#C5C5C5";
      txtColor = "#333333";
      bgcolor_lis = "#9C9C9C"
      suffix = "_off";
    }

    var tabLeft = document.getElementById('tab_' + tabId +'_left');
    var tabCenter = document.getElementById('tab_' + tabId +'_center');
    var tabRight = document.getElementById('tab_' + tabId +'_right');

    if (tabLeft) {

      document.getElementById('tab_' + tabId + '_left').src = "images/search_tab_left" + suffix + ".gif";
      document.getElementById('tab_' + tabId + '_right').src = "images/search_tab_right" + suffix + ".gif";
      document.getElementById('tab_' + tabId + '_center').style.backgroundImage = "url('images/search_tab_center" + suffix + ".gif')";
      document.getElementById('tab_' + tabId + '_txt').style.color = txtColor;

      document.getElementById('lis_' + tabId).style.backgroundColor = bgcolor_lis;

    }
  }

  Toolbar.prototype.loadSearch = function () {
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

  Toolbar.prototype.loadDesc = function() {
    if (!this.isDescLoaded()) {
      var frameDesc= this.getFrameDesc();
      var url =  "ShowPage?UseFM=yes&Template=Records/description/frmDescription.htm&DBName=" + this.getDBName();
      url += "&TableName=" + this.getTableName();
      url += "&ContextParams=${URLEncode(${ContextParams})}";
      checkAddSecurityToken();
      frameDesc.src= window.__ESSecurity.addSecurityToken(url);
      this.setDescLoaded(true);
    }
  }
  function checkAddSecurityToken() {
      if (!window.__ESSecurity){
          window.__ESSecurity = {};
      }
      if (!window.__ESSecurity.addSecurityToken) {
          window.__ESSecurity.addSecurityToken = donothing;
       }
}

function donothing(url) {
      return url;
}
  function doOnloadFaq(mode, SearchType) {
    TOOLBAR = new Toolbar();
    var mode = TOOLBAR.getMode();
    if (mode == TOOLBAR.MODE_SEARCH  || mode == TOOLBAR.MODE_SEARCHMULTI) {
      displaySearch(true);
    }
    else {
      var formSend = document.forms.send;
      formSend.Template.value = "apps/faq/templates/Records/frmRecords.htm";
      formSend.target = "frmSearchAndRecords_Records"
      displayResult();
      formSend.submit();
    }
  }



  function displaySearch() {
    TOOLBAR.loadSearch();
    TOOLBAR.displayTab("search");
  }

  function displayResult() {
    TOOLBAR.displayTab("result");
  }

  function displayDesc() {
    TOOLBAR.loadDesc();
    TOOLBAR.displayTab("desc");
  }





