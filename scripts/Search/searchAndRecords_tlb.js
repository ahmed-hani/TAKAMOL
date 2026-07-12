var RESULTLIST = false;
var TOOLBAR;
  Toolbar.frameRows =  new Array("0", "0", "0", "0", "0");
  Toolbar.tabs = new Array("search", "result",  "doubloons", "desc");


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




  Toolbar.prototype.getFrameDoubloons = function() {
      if (!this.frameDoubloons) {
        this.frameDoubloons = window.parent.document.getElementById('frmSearchAndRecords_Doubloons');
      }
      return this.frameDoubloons;
  }


  Toolbar.prototype.getRecordSet = function() {
      var rs = null;

      var frameResult = window.parent.frames['frmSearchAndRecords_Records'];
      var frameIdent = frameResult.frames['gIdent'];
      if (frameIdent) {
          var frame;
          //new frameset whithout frame toolbar
          if (frameIdent.getRecordSet) {
              frame = frameIdent
          }
          else {
              var frame = frameIdent.frames['frmIdents_container'];
          }
          rs = frame.getRecordSet();

      }
      return rs;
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
    var tabCenter = document.getElementById(tabId);
    var textLink = document.getElementById('tab_link_' + tabId);

		var centerSuffix;
		var linkSuffix;

    if (state) {
  		centerSuffix = "active";
		linkSuffix = "active";
    }
    else {
  		centerSuffix = "center";
		linkSuffix = "inactive";
    }

    if (tabCenter) {
      tabCenter.className = 'tabs_' + centerSuffix;
  	  textLink.className = 'tab_link_' + linkSuffix;
  	  if ("${se.language}"=="AR"){
  	  	tabCenter.style.styleFloat = "right";
  	  	tabCenter.style.cssFloat = "right";
		textLink.className = 'tab_link_' + linkSuffix + '_rtl';

  	  }
	}
  }

  Toolbar.prototype.loadSearch = function () {
    if (!this.isSearchLoaded()) {
      var mode = this.getMode();
      var formSend = document.forms.send;
      if (mode == this.MODE_SEARCHMULTI) {
        formSend.Template.value = "Search/frmSimpleMulti.htm";
      }
      else {
        formSend.Template.value = "Search/frmSearch.htm";
      }
      formSend.target = "frmSearchAndRecords_Search";
      formSend.submit();
      this.setSearchLoaded(true);
    }
  }

  Toolbar.prototype.loadDoubloons = function () {
      var frameDoubloons= this.getFrameDoubloons();
      var rs = this.getRecordSet();

      if (rs) {

          var url =  "ShowPage?UseFM=yes&Template=Records/Doubloons/frmIdentsMulti.htm&DBName=" + rs.getDBName();
          url += "&TableName=" + rs.getTableName();
          url += "&ProfileURI=" + rs.getProfileURI();
          url += "&ContextParams=${URLEncode(${ContextParams})}";
          checkAddSecurityToken();
          frameDoubloons.src= window.__ESSecurity.addSecurityToken(url);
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


  Toolbar.prototype.loadDesc = function() {
    checkAddSecurityToken();
    if (!this.isDescLoaded()) {
      var frameDesc= this.getFrameDesc();
      var url =  "ShowPage?UseFM=yes&Template=Records/description/frmDescription.htm&DBName=" + this.getDBName();
      url += "&TableName=" + this.getTableName();
      url += "&ContextParams=${URLEncode(${ContextParams})}";
      frameDesc.src= window.__ESSecurity.addSecurityToken(url);
      this.setDescLoaded(true);
    }
  }

  Toolbar.prototype.initTabs = function() {
      var mode = this.getMode();
      if (mode != this.MODE_SEARCHMULTI) {
          var dkey = null;
          var strURL=  "TableManager?Action=GetUnicityFields&DBName=" + this.getDBName();
          strURL += "&TableName=" + this.getTableName();

          var xmlHttp = XmlHttp.create();
          xmlHttp.open("POST", strURL, false);
          xmlHttp.send(null);
          var doc = xmlHttp.responseXML;
          if (doc && doc.documentElement) {
            var elts = doc.getElementsByTagName('Field');
            if (elts.length >0) {
               var doubloonsContainer = document.getElementById("tdDoubloons");
               if (doubloonsContainer != null) {
                   doubloonsContainer.style.display = "block";
               }
            }
          }
      }
  }



  function doOnload(mode, SearchType) {
    TOOLBAR = new Toolbar();
    TOOLBAR.initTabs();
    var mode = TOOLBAR.getMode();
    if (mode == TOOLBAR.MODE_SEARCH  || mode == TOOLBAR.MODE_SEARCHMULTI) {
      displaySearch(true);
    }
    else {
      var formSend = document.forms.send;
      formSend.Template.value = "Records/frmRecords.htm";
      formSend.target = "frmSearchAndRecords_Records";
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

  function displayDoubloons() {
      TOOLBAR.loadDoubloons();
      TOOLBAR.displayTab("doubloons");
  }

  function displayDesc() {
    TOOLBAR.loadDesc();
    TOOLBAR.displayTab("desc");
  }





