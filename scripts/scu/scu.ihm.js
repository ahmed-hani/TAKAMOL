   
    var activeSelectionMode = "edition";

    function btnModeSelection(vState){
    	var mnuActive = "modelabel_" + activeSelectionMode;
    	var mnuNewActive = "modelabel_" + vState;
    	document.getElementById(mnuActive).className = "label_inactive";
    	document.getElementById(mnuNewActive).className = "label_active";
    	if(vState == "edition"){
    		btnModeEdition_onclick();
    	}else{
    		btnModeSelection_onclick();
    	}
    	activeSelectionMode = vState;
    }
    
    function OpenCloseSaveOptions(){
    	var SavingOption = document.getElementById("SaveOptions");
    	if(SavingOption.style.display == "block"){
    		SavingOption.style.display = "none";
    	}else{
    		SavingOption.style.display = "block";
    	}
    }
    
    function clearInput(obj){
      if(obj.getAttribute('csDefault') == "true"){
        obj.value='';
        obj.setAttribute('csDefault', 'false');
      }
    }
	
	function back() {
   try {
       var frmRecord = findFrame("recordView");
       if (frmRecord) {
           frmRecord.displayUploadView(false);
           var record = frmRecord.getRecord();
           if (record) {
               record.showDocs();
           }
       }
   }
   catch (e) {alert(e);}
   
}