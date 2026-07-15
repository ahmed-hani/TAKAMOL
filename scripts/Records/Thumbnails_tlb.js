  var actualFrameSize = 'open';

  function getDocSet() {
    return window.parent.frames['frmThumbnails_container'].getDocSet();
  }

  function getCurrentDoc() {
    var DS = getDocSet();
    return DS.getCurrentDoc();
  }

  function getViewManager() {
    var VM = null;
    if (window.parent.parent.parent.frames['tlb']) {
      VM = window.parent.parent.parent.frames['tlb'].getViewManager();
    }
    return VM;
  }

  function getClipBoardtlb(){
	var tlb=null;
	try {
    	var frmdocs=window.parent.parent.frames['frmDoc'];
    	if(frmdocs){
    		tlb=frmdocs.frames['frmdocclipboard_tlb'];
    	}
    }
	catch(e) {}
	return tlb;
  }
  
  
  function refresh(docSet) {
    var selectedCount = docSet.getSelectedCount();
	var tlb=getClipBoardtlb();
    if (selectedCount == 0) {
      setRight(docSet.RIGHT_DELETE, false);
      setRight(docSet.RIGHT_UPDATE, false);
      setRight(docSet.RIGHT_MANAGER, false);
      setRight(docSet.RIGHT_SIGNATURE, false);
      setRight("GLOBALRIGHT.MERGE", true);
      setRight("GLOBALRIGHT.MERGE.TIFF", false);
    }
    else if (selectedCount==1) {
      var doc = docSet.getCurrentDoc();
      setRightFromDoc(docSet.RIGHT_DELETE, doc);
      setRightFromDoc(docSet.RIGHT_UPDATE, doc);
      setRight(docSet.RIGHT_MANAGER, true);
      setRight(docSet.RIGHT_SIGNATURE, true);
      setRight("GLOBALRIGHT.MERGE", true);
      setRight("GLOBALRIGHT.MERGE.TIFF", false);
	  if(tlb){
		tlb.enableDisableIcons(true);
	  }
    }
    else if (selectedCount>1) {
      setRight(docSet.RIGHT_DELETE, false);
      setRight(docSet.RIGHT_UPDATE, false);
      setRight(docSet.RIGHT_MANAGER, false);
      setRight(docSet.RIGHT_SIGNATURE, false);
      //TODO enable MERGE on (rawFile, PDF) selection only
      setRight("GLOBALRIGHT.MERGE", true);
      //TODO enable MERGE.TIFF on rawFile selection only
      var docs = docSet.getSelectedDocs();
      var allDocsAreRaster = true;
      for (var i = 0; (i < docs.length) && allDocsAreRaster; i++) {
      	allDocsAreRaster = docs[i].isRaster();
      }
      setRight("GLOBALRIGHT.MERGE.TIFF", allDocsAreRaster);
	  if(tlb){
		tlb.enableDisableIcons(true);
	  }
    }
    initBrowsing(docSet);
  }

  function initBrowsing(docSet) {
  }

  function callResize() {
    changeSize(actualFrameSize);
    var imgToClick = document.getElementById('OpenCloseTlb');
      if(actualFrameSize == 'close') {
        imgToClick.src = 'images/Records/tlb_close.gif';
        actualFrameSize = 'open';
      }
      else {
        imgToClick.src = 'images/Records/tlb_open.gif';
        actualFrameSize = 'close';
      }
  }

  function changeSize(currState) {
    var currLink = parent.document.getElementById('frmThumbnails_main');
    var divToDisplay = parent.frames['frmThumbnails_tlb'];
      if(currState == 'open') {
          currLink.rows = '13,*';
          hideAllIcons();
      }
      else if (currState == 'close') {
          currLink.rows = '40,*';
          showAllIcons();
      }
  }

  function hideAllIcons() {
    document.getElementById('iconsTable').style.display = 'none';
  }

  function showAllIcons() {
    document.getElementById('iconsTable').style.display = 'block';
  }

  function showHideAIS() {
    DS= getDocSet();
    DS.setAutoView(true);
  }

  function clipBoardDoc(){
	 var docSet = getDocSet();
     docSet.setAutoView(false);
     var VM = getViewManager();
     if (VM) {
       VM.setView(VM.VIEW_PREVIEWDOCS);
     }
	 DocClipBoard();
  }

  	function getDocClipBoardURL(){
	 var url='ShowPage?UseFM=yes&Template=Records/frmDocClipBoard.htm';
	 return url;
	}

	function DocClipBoard(){
		var url= getDocClipBoardURL();
		window.open(url,'frmDoc');
	}

  function setRightFromDoc(rightCode, currentDoc) {
    var rightperm = currentDoc.getRight(rightCode);
    setRight(rightCode, rightperm);
  }

  function setRight(rightCode, rightperm) {
    var objImg = document.getElementById('img.' + rightCode);
    if (objImg) {
      setButtonState(objImg, rightperm);
    }
  }

  function getImgState(objImg) {
    return  !objImg.disabled;
  }

  function setButtonState(objImg, rightperm) {
    var imgState = getImgState(objImg);
    if (rightperm != imgState) {
      var objImgSrc = objImg.src;
      if (rightperm) {
        objImg.className = "active";
        objImg.disabled = false;
        $(objImg).attr("onclick", $(objImg).attr("csonclick"));
      }
      else {
          objImg.className = "disabled";
          objImg.disabled = true;
          $(objImg)
              .attr("csonclick", $(objImg).attr("onclick"))
              .attr("onclick", "");
         
      }
    }
  }


  function deleteDoc() {
	var currentDoc = getCurrentDoc();
    if (currentDoc) {
		var check = currentDoc.getStatus();
		if(check == "locked"){
			alert("${tr.ThisFileIsLockedAndCannotBeDeleted}!");
		} else if (confirm ("${tr.DoYouReallyWantToDeleteSelectedDocument}")) {
			currentDoc.selfdelete();
		}
	}
  }

  function signDoc() {
    var currentDoc = getCurrentDoc();
    if (currentDoc) {
      currentDoc.sign();
    }
  }


  function moveDocUp() {
	   var currentDoc = getCurrentDoc();
	   if (currentDoc) {
	     currentDoc.moveUp();
	   }
  }
  function moveDocDown() {
	   var currentDoc = getCurrentDoc();
	   if (currentDoc) {
	     currentDoc.moveDown();
	   }
  }


  function updateDoc() {
     var docSet = getDocSet();
     docSet.setAutoView(false);
     var currentDoc = docSet.getCurrentDoc();
     if (currentDoc) {
       currentDoc.update();
     }
  }

  function updateRightsDoc() {
     var docSet = getDocSet();
     docSet.setAutoView(false);
     var currentDoc = getCurrentDoc();
     if (currentDoc) {
       currentDoc.updateRights();
     }
  }

  function mergeDocs(obj, all, catfilter) {
        var docSet = getDocSet();
        var DS = getDocSet();
        DS.merge(all, catfilter);
 }

  function mergeDocsTiff(obj, all, catfilter) {
        var docSet = getDocSet();
        var DS = getDocSet();
        DS.mergeTiff(all, catfilter);
   }
  
  function zipDocs () {
	  var docSet = getDocSet();
	  if (docSet) {
		  docSet.zipDocs();
	  }
  }

  function showFirstDoc(openWay) {
    var docSet = getDocSet();
    var doc = docSet.getFirstDoc();
    if (doc) {
      doc.show(openWay);
    }
  }

  function showNextDoc(openWay) {
    var docSet = getDocSet();
    var doc = docSet.getNextDoc();
    if (doc) {
      doc.show(openWay);
    }
  }

  function showPrevDoc(openWay) {
    var docSet = getDocSet();
    var doc = docSet.getPreviousDoc();
    if(doc) {
      doc.show(openWay);
    }
  }

  function showLastDoc(openWay) {
    var docSet = getDocSet();
    var doc = docSet.getLastDoc();
    if (doc) {
      doc.show(openWay);
    }
  }


  function showAutoDoc(openWay) {
    var docSet = getDocSet();
    var doc = docSet.getAutoDoc();
    if (doc) {
      doc.show(openWay);
    }
  }
  
  function showToolbar() {
      var docSet = getDocSet();
      var rightUpdate = false;
      var rightDelete = false;
      var objRightUpdate = false;
      var objRightDelete = false;
      for (var i=1;i<=docSet.getCount();i++) {
          var docObj = docSet.getDocObj(i);
          if (docObj) {
              objRightUpdate = ( docObj.getAttribute("csRight_UPDATE")=== "true" );
              objRightDelete = ( docObj.getAttribute("csRight_DELETE")=== "true" );
              rightUpdate = rightUpdate || objRightUpdate;
              rightDelete = rightDelete || objRightDelete;
          }
      }
      var key;
      var updateDisplay  = rightUpdate?'':'none';      
      var tds = document.getElementsByName("write");
      for(var i = 0; i < tds.length; i++) {
         tds[i].style.display = updateDisplay;
      }

      var deleteDisplay = rightDelete?'block':'none';
      var tds = document.getElementsByName("delete");
      for(var i = 0; i < tds.length; i++) {
          tds[i].style.display = deleteDisplay;
       }
      
      var divToolbar = document.getElementsByClassName("toolbar_main")[0];
      if (divToolbar) {
          divToolbar.style.display = 'block';
      }
  }

  function displayThumbnails( doctoload) {
    var form = document.forms.send;
    form.DocToLoad.value = doctoload;
    form.Refresh.value = "";
    form.submit();
  }

  function refreshThumbnails(docSet, autoview) {
    var form = document.forms.send;
    var currentDoc = docSet.getCurrentDoc();
    if (currentDoc) {
      form.DocToLoad.value = currentDoc.getIndex();
    }
    form.Refresh.value = autoview?"AUTOVIEW":"true";
    //to review
    form.DocToLoad.value = "LAST";
    form.submit();
  }


  function onCategoryKeyUp(event) {

    if (event == undefined || event == null) {
        event = window.event;
    }

    if (event && event.keyCode == 13) {

	    var cat = document.getElementById('Category');
		var form = document.forms.send;
		form.Category.value = cat.value;

	    form.submit();
    }
  }
