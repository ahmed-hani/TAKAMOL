var SEARCH_IS_LOADED = false;

  function doOnload(mode, SearchType) {
    var mode = document.body.getAttribute("csMode");
    var searchType = document.body.getAttribute("csSearchType");
    if (mode == "search" || mode == "searchMulti") {
      displaySearch(true);
    }
    else {
      var formSend = document.forms.send;
      formSend.Template.value = "Records/frmRecords.htm";
      formSend.target = "frmSearchAndRecords_Records"
      displayResult();
      formSend.submit();
    }
  }
function loadSearch(reload) {
  if (!SEARCH_IS_LOADED || reload) {
    var mode = document.body.getAttribute("csMode");
    var searchType = document.body.getAttribute("csSearchType");
    
    var formSend = document.forms.send;
    if (mode == "searchMulti") {
      formSend.Template.value = "Search/frmSimpleMulti.htm";
    }
    else {
      formSend.Template.value = "Search/frmSearch.htm";
    }
    formSend.target = "frmSearchAndRecords_Search";
    formSend.submit();
  
    SEARCH_IS_LOADED = true;
  } 
}
  
function cleanTabsStyle(){
    document.getElementById('tab_corner_1').className = "tabs_corner_off_off";
    document.getElementById('tab_corner_2').className = "tabs_corner_off_off";
    document.getElementById('tab_corner_3').className = "tabs_corner_off_off";
    document.getElementById('tab_corner_4').className = "tabs_corner_off_off";
    document.getElementById('tab_link_1').className = "tab_link_inactive";	
    document.getElementById('tab_link_2').className = "tab_link_inactive";	
    document.getElementById('tab_link_3').className = "tab_link_inactive";	
    document.getElementById('tab_1').className = "tabs_center";
    document.getElementById('tab_2').className = "tabs_center";
    document.getElementById('tab_3').className = "tabs_center";
}
function displaySearch(reload) {
    loadSearch(reload);
    var frame = window.parent.document.getElementById('frmSearchAndRecords');
    frame.rows = "27, *, 0, 0";
    cleanTabsStyle();		
    document.getElementById('tab_corner_1').className = "tabs_corner_off_on";
    document.getElementById('tab_corner_2').className = "tabs_corner_on_off";
    document.getElementById('tab_link_1').className = "tab_link_active";	
    document.getElementById('tab_1').className = "tabs_active";
}

function displayResult() {
    var frame = window.parent.document.getElementById('frmSearchAndRecords');
    frame.rows = "27, 0, *, 0";
		cleanTabsStyle();
    document.getElementById('tab_corner_2').className = "tabs_corner_off_on";
    document.getElementById('tab_corner_3').className = "tabs_corner_on_off";
    document.getElementById('tab_link_2').className = "tab_link_active";	
    document.getElementById('tab_2').className = "tabs_active";
}
function displayResultHDS() {
    var frame = window.parent.document.getElementById('frmSearchAndRecords');
    frame.rows = "27, 0, 0, *";
		cleanTabsStyle();
    document.getElementById('tab_corner_3').className = "tabs_corner_off_on";
    document.getElementById('tab_corner_4').className = "tabs_corner_on_off";
    document.getElementById('tab_link_3').className = "tab_link_active";	
    document.getElementById('tab_3').className = "tabs_active";
}

  function folderNext() {
    var wnd = getFrmSearchAndRecordsRecords();
    if (wnd) {
      wnd.showNextRecord();
    }
  }
  function folderPrev() {
    var wnd = getFrmSearchAndRecordsRecords();
    if (wnd) {
      wnd.showPrevRecord();
    }
  }
  function getFrmSearchAndRecordsRecords() {
    var wnd = findFrame('gIdent');
    return wnd; 
  }
