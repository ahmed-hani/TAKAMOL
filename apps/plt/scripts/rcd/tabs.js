//Tabulations management
function selectFieldsGroup(groupIndex,sKey) {
  var table = document.getElementById("fieldsTable"+sKey);
  //unselect first tab
  var tab = document.getElementById("tab_0"+sKey);
  tab.className = "unseltab";
  for (var i=0; i<table.tBodies.length;i++) {
    var tbody = table.tBodies[i];
    var tbodyID = tbody.id;
    //Annotations exception
    if (tbodyID) {
      //unselect all tabs
      tab = document.getElementById("tab_" + (i)+sKey);
      tab.className = "unseltab";
      //display the current fields group
      var display = 'none'
      var tbody = table.tBodies[i];
      if (groupIndex =='0' || tbodyID == "fieldsGroup_" + groupIndex+sKey) {
        display ='';
      }
      tbody.style.display = display;
    }
  }
  //select the current tab
  var selectedTab = document.getElementById("tab_" + groupIndex+sKey);
  if (selectedTab) {
    selectedTab.className = "seltab";
    selectedTab.setAttribute('csOldClass', 'seltab');
  }
}



function rollOver(tabIndex,sKey){
  var tab = document.getElementById('tab_'+tabIndex+sKey);
  oldClass = tab.className;
  //save old class
  tab.setAttribute('csOldClass', oldClass);
  tab.className = 'seltab_rollover';
}

function rollOut(tabIndex,sKey){
  var tab = document.getElementById('tab_'+tabIndex+sKey);
  oldClass = tab.getAttribute('csOldClass');
  tab.className = oldClass;
}

function checkTabs(sKey){
  if (!sKey) { sKey = ""; }
  var tabsCount = document.getElementById('tabs'+sKey).getElementsByTagName('TD').length;
    if (tabsCount == 1){
      document.getElementById('divTabs'+sKey).style.display = "none";
    }
}
