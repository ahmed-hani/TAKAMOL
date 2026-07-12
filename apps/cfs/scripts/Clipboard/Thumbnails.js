  var DS = null;

  function getDefaultCols() {
    return "*,180";
  }

  function getFrameViewCols() {
    var cols = "";
    var doc = DS.getCurrentDoc();
    if (!doc || !doc.isDisplay()) {
      cols = getDefaultCols();
    }
    return cols;
  }


  function getViewManager() {
    var vm = null;
    try {
      var frametlb = getFrametlb();
      vm = frametlb.getViewManager()
    }
    catch(e) {}
    return vm;
  }


  function getFrametlb() {
    var frametlb = null;
    try {
      frametlb = window.parent.parent.parent.frames['tlb'];
    }
    catch(e) {}
    return frametlb;
  }


  function getDocSet() {
    return DS;
  }

  function initThumbnails(refresh) {
    if (refresh) {
      var doc = DS.getAutoDoc();
      DS.init();
    }
    else {
      var docCount = DS.getCount();
      var vm = getViewManager();
      var frmView = null;
      if (vm) {
        frmView = vm.getFrame('frmView');
        switch (vm.getViewID()) {
          case vm.VIEW_ALLFRAMES:
          case vm.VIEW_NOLIST:
            if (docCount > 0) {
              frmView.cols = getFrameViewCols();
            }
            else {
              frmView.cols = '*,0';
            }
            break;
          case vm.VIEW_PREVIEWDOCS:
          case vm.VIEW_ONLYDOCS:
            if (docCount > 0) {
              frmView.cols = '0,*';
            }
            else {
              frmView.cols = '*,0';
            }
            break;
         case vm.VIEW_PREVIEWRECORD:
         case vm.VIEW_ONLYRECORD:
          frmView.cols = '*,0';
          break;
        }
        //the doc is not loaded
        vm.setAttribute("VIEWCOLS", getDefaultCols());
      }

      try {
        window.parent.frames['frmThumbnails_tlb'].showAutoDoc('DOCVIEW')
      }
      catch (e) {}
    }

  }



  function createDocSet(docSetId) {
    DS = new DocSet(docSetId);
    DS.RIGHT_DELETE = "DELETE";
    DS.RIGHT_UPDATE = "UPDATE";
    DS.RIGHT_SIGNATURE = "SIGNATURE";
    DS.RIGHT_MANAGER = "GLOBALRIGHT.RIGHT";
    DS.RIGHT_MERGE = "GLOBALRIGHT.MERGE";
  }

  function initTlb(docSet) {
    var frm_tlb = window.parent.frames['frmThumbnails_tlb'];
    frm_tlb.refresh(docSet);
  }

  function DocSet_doAfterSetCurrentDoc(docSet) {
    docSet.init();
  }

  function DocSet_doAfterSelectDoc(docSet) {
    docSet.init();
  }

  function DocSet_init(docSet) {
    initTlb(docSet);
  }

  function Doc_doAfterSelect(doc, selected) {
    var className = 'thumbnail_off'
    if (selected) {
      className = 'thumbnail_on';
    }
    var obj =  doc.getObj().firstChild;
    while (obj != null && obj.nodeType != 1) {
        obj = obj.nextSibling;
    }
    obj.className = className;

  }

  function DocSet_refresh(docSet) {
    var frm_tlb = window.parent.frames['frmThumbnails_tlb'];
    frm_tlb.refreshThumbnails(docSet);
  }

  function DocSet_setAutoView(DS, toggle) {
    var vm = getViewManager();
    if (vm) {
      vm.saveConfiguration();
      var frameView = vm.getFrame('frmView');
      if ((frameView.cols == getDefaultCols() || !toggle) && frameView.cols != "0,*") {
        var frameViewCols = vm.getParamConfiguration ("FRMVIEWCOLS", "50%,50%");
        frameView.cols = frameViewCols;
      }
      else if (toggle) {
        frameView.cols = getDefaultCols();
      }
    }
  }


  function DocSet_merge(docSet, all) {
     var docs =  docSet.getSelectedDocs();
     if (docs.length == 0 || all) {
       var url= 'Doc?Action=MergeFromRecord';
       url+= '&DBName=' + docSet.getDBName();
       url+= '&TableName=' + docSet.getTableName();
       url+= '&Code=' + docSet.getCode();
     }
     else {
       var url= 'Doc?Action=MergeFromURI';
       for (var i=0; i<docs.length; i++) {
         url+= '&DocURI=' + docs[i].getURI();
       }
     }
     window.open(url,null);
  }


  function getUpdateURL(doc) {
    var sService = '';
    var url= 'ShowPage?UseFM=yes&DocURI=' + doc.getURI() + '&Template=Records/frmDocUpdate.htm';
    url+='&ContextParams=';
    url+='R.UPLOAD.ShuntURI='+ sService+';';
    url+='R.UPLOAD.ShuntGroup=esdb:///'+doc.getDBName()+'/'+doc.getTableName()+'/;';
    return url;
  }

  function Doc_update(doc) {
   var url= getUpdateURL(doc);

   window.open(url,'frmDoc')
  }

  function Doc_selfdelete(doc) {
    var url="Doc?Action=Delete&DocURI=" + doc.getURI();
    url += "&redirect=ShowPage?UseFM=yes;Template=Records/docRedirect;DoAfterInsert=REFRESH_THUMBNAILS";
    window.open(url,'frmDoc_messsages')
  }


  function Doc_sign(doc) {
    var url="Doc?Action=AddSignature&DocURI=" + doc.getURI();
    url += "&redirect=ShowPage?UseFM=yes;Template=Records/docRedirect;DoAfterInsert=REFRESH_THUMBNAILS";
    window.open(url,'frmDoc_messsages')
  }

  function Doc_updateRights(doc) {
      window.open('AisManager?Action=GetRightList&Format=image/jpeg&MaxSize=100&Location=' + doc.getURI () + '&Template=Records/docRights.htm', 'frmDoc');
  }



  function Doc_getRight(doc, rightCode) {
    var bRet = false;
    var objdoc = doc.getObj();
    var rightPerm = objdoc.getAttribute('csRight_' + rightCode);
    if (rightPerm.toLowerCase() == "true") {
      bRet = true;
    }
    return bRet;
  }

  function showDoc(e, docIndex, openWay) {
    if (!e.ctrlKey) {
      DS.showDoc(docIndex, openWay);
      e.stopPropagation ? e.stopPropagation() : e.cancelBubble = true;
    }
  }


  function Doc_show(doc, openWay) {

    var vm = getViewManager();
    var frmView = null;

    if (vm) {
      switch (vm.getViewID()) {
        case vm.VIEW_PREVIEWDOCS:
        case vm.VIEW_ONLYDOCS:
          showDocInDocView(doc);
          break;
        default:
          switch(openWay) {
            case "DOCVIEW":
              showDocInDocView(doc);
              break;
            case "ONLYDOCVIEW":
              showDocInOnlyDocView(vm, doc);
              break;
            case "FULLSCREEN":
            default :
              showDocInFullSreen(doc);
              break;
          }
          break;
      }
      //the doc is loaded
      vm.setAttribute("VIEWCOLS", "");
    }
    //default is view Manager is not founded
    else {
     // showDocInFullSreen(doc);
	 showDocInDocView(doc);
    }
  }




  function showDocInDocView(doc) {
    //DS.setAutoView();
    var url = getUrlViewDoc(doc);
    window.open(url, 'frmDoc');
  }

  function showDocInFullSreen(doc) {
    var url = getUrlViewDoc(doc);
    var width = screen.width-10;
    var height = screen.height-35;
    window.open(url,'_blank','left=0,top=0,width='+width+',height='+height+',toolbar=no,menubar=yes,status=yes,resizable=yes');
  }


function showDocInOnlyDocView(vm, doc) {
    vm.setView(vm.VIEW_ONLYDOCS);
    url = getUrlViewDoc(doc);
    window.open(url, 'frmDoc');
  }


  function getUrlViewDoc(doc) {
    var extension = doc.getExtension();
    var url = "Doc?Action=MergeFromURI&DocURI="+doc.getURI()+"&WantAnnot=no&NotPrintable=yes";
    /*
    var url = 'ShowPage?UseFM=yes&Template=ais/frmAis.htm&Location=' + doc.getURI() + '&Scale_=FULLWIDTH';
    var page = "1";

    switch (extension) {
      case "SVG" :
        url += '&Format=application/pdf';
      case "SVG" :
      case "PDF" :
      case "TIF" :
      case "TIFF" :
        page = doc.getAutoPage();
        break;
    }
    url += "&Page="+ page;
    */


    switch (extension) {
      case "MOV" :
      case "AVI" :
      case "WMA" :
        url = "GetVideo?UniqueKeyValue="+ doc.getKey();
      break;

    }
    var context = doc.getContext();
    if (context) {
      url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    return url;
  }

  function selectDoc(e, docIndex) {

    if (e.ctrlKey) {

      DS.selectDoc(docIndex);
    }
    else {

      DS.setCurrentDoc(docIndex);
    }
  }


  function DocSet_getAutoDoc(docSet) {
    var docToLoad = docSet.getAttribute("DocToLoad");
    var autodoc = null;
    if (docToLoad) {
      autodoc =  docSet.getDocFromIndex(docToLoad);
    }
    if (!autodoc) {
      var autoload = docSet.getAttribute("AutoLoad");
      if (autoload && autoload == "yes") {
        autodoc = docSet.getFirstDoc();
      }
    }
    return autodoc;
  }

  function Doc_getAutoPage() {
    return "1";
  }


  function openPDFToolbox(uri, descr) {
     DS.setAutoView(false);

    window.open( "AisManager?Action=GetInfo&Template=ais/pdftoolbox&FullInfo=yes&Location="+uri+"&Description="+descr, "frmDoc");
  }

  function closePDFToolbox() {
     window.opener.DS.setAutoView(true);
  }
