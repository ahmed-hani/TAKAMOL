 var paramsModifyIndex;
 var arrayAnalyser = new Array();
 var paramsFsFolders;

$(document).ready(function() {
	$("#fsfolders").makeEditable();
    })
    
   function update () {
      var indexName = document.getElementById("INDEXNAME").value;
      var indexPath = document.getElementById("INDEXPATH").value.replace(/\\/g,"/");
      var incIndexDelay = document.getElementById("INCINDEXDELAY").value;
      var periods = document.getElementById("PERIODS").value;
      var period = document.getElementById("selPeriodicity").value;
      
      elt = document.getElementById("ANALYSERNAME");
      var analyzerName = elt.value;
      var analyserClass = getSelectedOption(elt).getAttribute('csClass');
      //recuperation des parametres
      elt = document.getElementById("div_" + analyzerName);
      var indexParameter = getAnalyserParams(elt);
      if (indexName == "" || indexPath == "" || indexParameter == "" ) {
        alert(pleaseFillRequiredFields);
      }
      else if (indexParameter == -1) {
         alert("Pas de ' ou \" pour les caracteres non separateurs");
      }
      else {
       paramsModifyIndex = "FP_INDEX_NAME=" + indexName + "*" + 
       "FP_INDEX_PATH=" + indexPath + "*" + 
       "FP_INCINDEX_DELAY=" + incIndexDelay + "*" + 
       "FP_PERIOD=" + period + "*" + 
       "FP_PERIODS=" + periods  + "*" +
       "FP_DATAFLOW=" + indexParameter + "*" + 
       "FP_ANALYZER=" + analyserClass + "*" + 
       "FP_INDEX_NAME_OLD=" + oldIndexName;
       
       $("#fsfolders").hideEditor();
       paramsFsFolders = $("#fsfolders").getData();
       cmdIndex('ModifyIndex',indexName);
     }
   }
  
  function initcheckboxMinParams (xmlIndexAnalyserProperties) {
      var xmlDoc = XmlDocument.create();
      xmlDoc.loadXML(xmlIndexAnalyserProperties);
      var ListAnalyserProperty = xmlDoc.getElementsByTagName('PROPERTY');
      for (i = 0; i < ListAnalyserProperty.length; i++) {
	  var type = ListAnalyserProperty[i].getElementsByTagName('TYPE')[0].firstChild.nodeValue;
	  if (type == "max") {
	      var elt = document.getElementById("minAnalyserParams");
	      elt.removeAttribute('checked');
	      elt.checked = false;
	      break;
	  }
      }
  }


  function initTemplate() {
    initAnalyser(analyser);
    initcheckboxMinParams(anProps);
    showParams();
    initRedirectTemplate('index_list.htm');
    // window.open('ShowPage?Template=Blank.htm','tabs');
  }
  