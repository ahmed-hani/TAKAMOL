  var DS = null;

  function getDefaultCols() {
    return "*,250";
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
        if (refresh == "AUTOVIEW") {
            var vm = getViewManager();
            var frameView = vm.getFrame('frmView');
            if (frameView.cols = "*,0") {
                DS.setAutoView();
            }
        }
        
    }
    else {
        var docCount =  DS.getCount();

        var vm = getViewManager();
        if (vm) {

            var frmView = vm.getFrame('frmView');
            if (frmView) {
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
                // the doc is not loaded
                vm.setAttribute("VIEWCOLS", getDefaultCols());
            }
        }

        try {
            var frmTlb = window.parent.frames['frmThumbnails_tlb'];
            frmTlb.showAutoDoc('DOCVIEW');
            frmTlb.showToolbar();
            var frame = findFrame("recordView");
            if (frame && frame.onInitDocSet) {
                frame.onInitDocSet(DS);
            }
        }
        catch (e) {
        }
    }
    try {
      highlightFromThumbnails(DS);
    }
    catch(e) {}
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
    if (obj) {
    obj.className = className;
    }

  }

  function DocSet_refresh(docSet, autoview) {
    var frm_tlb = window.parent.frames['frmThumbnails_tlb'];
    if (frm_tlb) {
      frm_tlb.refreshThumbnails(docSet, autoview);
    } else {
       document.location.reload();
    }
  }

  function DocSet_setAutoView(DS, toggle) {
    var zImg = null;
    try {
        zImg = window.parent.frames['frmThumbnails_tlb'].document.getElementById('OpenCloseAIS');
    }
    catch(e) {}
      var vm = getViewManager();
      if (vm) {
        vm.saveConfiguration();
      var frameView = vm.getFrame('frmView');
        if ((frameView.cols == getDefaultCols() || !toggle) && frameView.cols != "0,*") {

          //var frameViewCols = vm.getParamConfiguration ("FRMVIEWCOLS", "50%,50%");
         
            if (DS.count>0) {        
                
                if (frameView.cols == "*,0") {
                	frameView.cols = getDefaultCols();
                }
                //thumbnails case
                else if ( frameView.cols == "*,250") {
                    var docsView = findFrame("docsView");
                    if (docsView && docsView.innerWidth < 280) {
                        frameView.cols = "50%,50%";
                    }
                }
            }
            else {
                frameView.cols = "*,0";
            }
            
          
          

          if(zImg){
            zImg.setAttribute("src","images/Records/ais_hide.gif");
          }

        }
        else if (toggle) {
          if (DS.count>0) {
              frameView.cols = getDefaultCols();
          }
          else {
              frameView.cols = "*,0";
          }
          if(zImg){
            zImg.setAttribute("src","images/Records/ais_show.gif");
          }
        }
      }

  }


  function DocSet_merge(docSet, all, catfilt) {
     var docs =  docSet.getSelectedDocs();
     var context = docSet.getContext();
     if (docs.length == 0 || all) {
       var url= 'Doc?Action=MergeFromRecord';
       url+= '&DBName=' + docSet.getDBName();
       url+= '&TableName=' + docSet.getTableName();
       url+= '&Code=' + docSet.getCode();
       if (context) {
           url += '&ContextParams=' + escape(context.getAllParamsString());
       }
       if(catfilt) {
          url+= '&CategoryFilter=' + catfilt;
       }
       url += "&TemplateError=EsException.htm";
     }
     else {
       var url= 'Doc?Action=MergeFromURI';
       for (var i=0; i<docs.length; i++) {
         url+= '&DocURI=' + docs[i].getURI();
       }
       if (context) {
           url += '&ContextParams=' + escape(context.getAllParamsString());
       }
       if(catfilt) {
           url+= '&CategoryFilter=' + catfilt;
        }
       url += "&TemplateError=EsException.htm";
     }
     window.open(url,null);
  }


  function DocSet_mergeTiff(docSet, all, catfilt) {
     var docs =  docSet.getSelectedDocs();
     if (docs.length == 0 || all) {
       var url= 'Doc?Action=MergeFromRecord';
       url+= '&DBName=' + docSet.getDBName();
       url+= '&TableName=' + docSet.getTableName();
       url+= '&Code=' + docSet.getCode();
       url+= '&Format=tiff';
       if(catfilt) {
          url+= '&CategoryFilter=' + catfilt;
       }
     }
     else {
       var url= 'Doc?Action=MergeFromURI';
       for (var i=0; i<docs.length; i++) {
         url+= '&DocURI=' + docs[i].getURI();
       }
       url+= '&Format=tiff';
       if(catfilt) {
           url+= '&CategoryFilter=' + catfilt;
        }
     }
     window.open(url,null);
  }

  function DocSet_zipDocs() {
      var docSet = getDocSet();
      var url= 'Doc?Action=ZipDocsFromRecord';
      url+= '&DBName=' + docSet.getDBName();
      url+= '&TableName=' + docSet.getTableName();
      url+= '&Code=' + docSet.getCode();
      window.open(url,null);
  }


  function getUpdateURL(doc) {
    var sService = '';
    var url= 'ShowPage?UseFM=yes&DocURI=' + doc.getURI() + '&Template=Records/frmDocUpdate.htm';
    url+='&ContextParams=';
    url+='R.UPLOAD.ShuntGroup='+ sService +';';
    url+='R.UPLOAD.ShuntURI=esdb:///'+doc.getDBName()+'/'+doc.getTableName()+'/;';
    return url;
  }

  function Doc_update(doc) {
   var url= getUpdateURL(doc);

   window.open(url,'frmDoc')
  }

  function Doc_selfdelete(doc) {
    var url="Doc?Action=Delete&DocURI=" + doc.getURI();
    url += "&TemplateError=Records/docError.htm";
    url += "&redirect=ShowPage?UseFM=yes;Template=Records/docRedirect;DoAfterInsert=REFRESH_THUMBNAILS";
    window.open(url,'frmDoc_messsages')
  }

  function Doc_download(doc) {
    var url="AisManager?Action=ViewDoc&VisuMode=Save&Location=" + doc.getURI() + '&TableName=' + doc.tableName +'&DBName=' + doc.dbName;
    window.open(url,'frmDoc')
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
    // check if view Frame is already opened and allow these docs to be opened
    if (window.currentViewerCanOpenThisDoc && currentViewerCanOpenThisDoc(doc)) {
       currentViewerSetDoc(doc);
    }
    else {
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
              <if "${sd.AllowWebDav}" == "yes">
              case "WEBDAV":
                showDocInWebdav(doc);
                break;
              </if>
              <if "${hasRight(GLOBALRIGHT.VISUALISATION.VISUMODE.DI,ais,user,${se.usercode})}" == "yes" >
              case "DI":
                showDocInDI(doc);
                break;
              </if>
              <if "${hasRight(GLOBALRIGHT.VISUALISATION.VISUMODE.UNIVERSALVIEWER,ais,user,${se.usercode})}" == "yes" && "${sys.ais-gwt}" =="true">
              case "UNIVERSALVIEWER":
                  showDocInUniversalViewer(doc);
                  break;
              </if>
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
      //default is view Manager is not found
      else {
        switch(openWay) {
          <if "${sd.AllowWebDav}" == "yes">
          case "WEBDAV":
            showDocInWebdav(doc);
            break;
          </if>
          <if "${hasRight(GLOBALRIGHT.VISUALISATION.VISUMODE.DI,ais,user,${se.usercode})}" == "yes" >
          case "DI":
            showDocInDI(doc);
            break;
          </if>
          <if "${hasRight(GLOBALRIGHT.VISUALISATION.VISUMODE.UNIVERSALVIEWER,ais,user,${se.usercode})}" == "yes" && "${sys.ais-gwt}" =="true">
          case "UNIVERSALVIEWER":
              showDocInUniversalViewer(doc);
              break;
          </if>
          case "FULLSCREEN":
          default :
            showDocInFullSreen(doc);
            break;
        }
      }
    }
  }

   
    var FRMDOC_CLONE = null;

    function showDocInDocView( doc ) {
        DS.setAutoView();
        var url = getUrlViewDoc( doc );
        try {
            // The Acrobat reader plugin refuses access to the view once a PDF is displayed,
            //  so other content could not be displayed when clicking arrows left & right to
            //  navigate throulh the list of documents.
            // So it is necessary to clone the first empty frame, then each time before to
            //  call winfow.open() the frmDoc frame is removed and a new copy of the cloned
            //  one is inserted.
            var frameset = window.parent.parent;
            // >> frameset.document.body.id = 'frmDocs'
            // >> frameset.document.body.childNodes[1] = HtmlFrameElement 'frmDoc'
            var body = frameset.document.body;
            var ifrm = searchfrm( body );
            if (ifrm != -1) {
                var frm = body.childNodes[ifrm];
                if (frm) {
                    if (! FRMDOC_CLONE) {
                        FRMDOC_CLONE = frm.cloneNode( true );
                    }
                    else {
                        var next = (body.childNodes.length > ifrm + 1) ? body.childNodes[ifrm + 1] : null;
                        body.removeChild( frm );
                        var safeclone = FRMDOC_CLONE.cloneNode( true );
                        if (next) {
                            body.insertBefore( safeclone, next );
                        }
                        else {
                            body.appendChild( safeclone );
                        }
                    }
                }
            }
            
            window.open( url, 'frmDoc' );
        }
        catch(e) {
            // alert( e );
        }
    }
    
    function searchfrm( body ) {
        var result = -1;
        for (i = 0; i < body.childNodes.length; i++) { 
            var name = body.childNodes[i].name;
            if (name == 'frmDoc') { 
                result = i;
                break;
            }
        }
        return result;
    }


  function showDocInFullSreen(doc) {
    var url = getUrlViewDoc(doc);
    var width = screen.width-10;
    var height = screen.height-35;
    window.open(url,'_blank','left=0,top=0,width='+width+',height='+height+',toolbar=no,menubar=yes,status=yes,resizable=yes');
  }
  
  
  <if "${sys.ais-gwt}" =="true">
  function showDocInUniversalViewer(doc) {
      <if "${se.CSRFId}" != "">
      var url =  "ShowPage?Template=apps/ais/templates/gwt/index.html&CSRFId=${se.CSRFId}#ViewerPlace:uri="+ doc.getURI() + "&fullView=false&TableName=" + doc.tableName + "&DBName=" + doc.dbName;
      <else>
      var url =  "apps/ais/templates/gwt/index.html#ViewerPlace:uri="+ doc.getURI() + "&fullView=false&TableName=" + doc.tableName + "&DBName=" + doc.dbName;
      </if>
      window.open(url);
  }
  </if>

  function getBaseUrl(){
    return "${sd.core-contexturl}";
  }

  function showDocInDI(doc){
    var localserverURL = "${sd.localserverURL}"; 
    if (false && localserverURL) {
        var url=localserverURL + "/api/edi/" + encodeURIComponent(doc.getURI());
        $.ajax( {
            type : 'GET',
            url : url,
            //contentType: 'application/json',
            success : function(result) {
                alert(result)
            },
            error: function (jqXHR, textStatus, errorThrown) { alert(textStatus) },
            headers: {
                "ES-Core-Context" : "${sd.core-contexturl}",
                "ES-Usercode" : "${se.usercode}",
                "ES-SessionId" : "${ca.JSESSIONID}",
                "ES-Accept-Server" : "application/octet-stream"
            },
            dataType : "json"
        });
    }
    else {
        var url=getBaseUrl()+";"+doc.getURI()+";"+doc.getKey()+"_"+doc.getFileName()+";edit";
        LaunchExe(doc, "DIAPI",url);
    }
  }

  function refreshThumbnails(autoview){
    var frm_tlb = window.parent.frames['frmThumbnails_tlb'];
    var docSet = frm_tlb.getDocSet();
    frm_tlb.refreshThumbnails(docSet, autoview);
  }

  <if "${sd.AllowWebDav}" == "yes">
  function showDocInWebdav(doc){
    var sExt = doc.getExtension();
    var url=getWDUrl(doc);
    switch(sExt){
       case "DOC":
       case "DOCX":
        LaunchExe(doc, "winword",url);
        break;
       case "XLS":
        LaunchExe(doc, "excel",url);
        break;
       case "PPT":
       case "PPTX":
        LaunchExe(doc, "powerpnt",url);
        break;
       case "MPP":
        LaunchExe(doc, "winproj",url);
        break;
       default:
        showDocInFullSreen(doc);
    }
  }
  </if>

    function LaunchExe(doc, application,url) {
      doc.WDCommand=application + " " + url;

      var iframe = document.getElementById("iframeWebDav");
      if (!iframe.getAttribute("csLoaded")) {
        iframe.src = "ShowPage?Template=Records/webdav.htm";
        iframe.setAttribute("csLoaded", "true");
      }
      else {
        iframe.contentWindow.executeCommand();
      }
    }


    function getWDCommand() {
        var doc = DS.getCurrentDoc();
        return doc.WDCommand;
    }

    <if "${sd.AllowWebDav}" == "yes">
    function getCookie(c_name)
    {
    if (document.cookie.length>0) {
      c_start=document.cookie.indexOf(c_name + "=")
      if (c_start!=-1){
        c_start=c_start + c_name.length+1
        c_end=document.cookie.indexOf(";",c_start)
        if (c_end==-1) c_end=document.cookie.length
        return unescape(document.cookie.substring(c_start,c_end))
        }
      }
    return ""
    }

    function getWDUrl(doc){
      var  jSessionID=getCookie("JSESSIONID");
      var  baseUrl=getBaseUrl();
      var url="\""+baseUrl+"/wd/doc/"+doc.getDBName()+"/"+doc.getDBTable();
      url+="/"+doc.getCode()+"/"+doc.getFileName() + ";jsessionid="+jSessionID+"\"";

      return url;
     }
    </if>


function showDocInOnlyDocView(vm, doc) {
    vm.setView(vm.VIEW_ONLYDOCS);
    url = getUrlViewDoc(doc);
    window.open(url, 'frmDoc');
  }


  function getUrlViewDoc(doc) {
    //in documentViewers.js
    var url = getDocumentViewerURL(doc)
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
    if (docToLoad == "LAST") {
        autodoc =  docSet.getLastDoc();
    }
    else if (docToLoad) {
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



  function openPDFToolbox(uri, descr, docIndex) {
     DS.setAutoView(false);
     var target = "frmDoc";
     var sURL = "AisManager?Action=GetInfo"
              + "&Template=ais/pdftoolbox"
              + "&FullInfo=yes"
              + "&Location="+uri
              + "&Description="+descr;
    if (docIndex && DS) {
      var currentDoc = DS.setCurrentDoc(docIndex);
       if (currentDoc) {
         if (currentDoc.getContext().getParam("R.ProfileURI")) {
           sURL += "&ProfileURI="+currentDoc.getContext().getParam("R.ProfileURI");
         }
         if (currentDoc.getContext().getParam("R.Target")) {
           target = currentDoc.getContext().getParam("R.Target");
           sURL += "&Target="+target;
         }
       }
     }
     window.open(sURL , target);
  }

  function closePDFToolbox() {
     window.opener.DS.setAutoView(true);
  }


  function openTIFToolbox(uri, descr, docIndex) {
     DS.setAutoView(false);
     var target = "frmDoc";
     var sURL = "AisManager?Action=GetInfo"
              + "&Template=ais/tifftoolbox"
              + "&FullInfo=yes"
              + "&Location="+uri
              + "&Description="+descr;
    if (docIndex && DS) {
      var currentDoc = DS.setCurrentDoc(docIndex);
       if (currentDoc) {
         if (currentDoc.getContext().getParam("R.ProfileURI")) {
           sURL += "&ProfileURI="+currentDoc.getContext().getParam("R.ProfileURI");
         }
         if (currentDoc.getContext().getParam("R.Target")) {
           target = currentDoc.getContext().getParam("R.Target");
           sURL += "&Target="+target;
         }
       }
     }
     window.open(sURL , target);
  }

  function closeTIFToolbox() {
     window.opener.DS.setAutoView(true);
  }



  function showImageMetadata( uri, descr, index) {
      window.open("ShowPage?UseFM=yes&Template=apps/ais/templates/metadata_editor&uri="+uri+"&descr="+descr, '');
  }


  try {
  /* Context Menu Animation and Management*/
  $(document).ready(function(){
     var docset = getDocSet();
     var dbname = docset.getDBName();
     var tablename = docset.getTableName();
     var code = docset.getCode();

     $.browser.chrome = /chrome/.test(navigator.userAgent.toLowerCase());

     if(isDocument(dbname, tablename, code) && ($.browser.chrome || $.browser.mozilla)) {
         $("#fileupload").show();
     };

     
     $(".contextMenu_tools").click(openMenu);

     $(".contextMenu_top").click(closeMenu);

     var maxfilesize;
     try  {
         maxfilesize = parseInt(docset.getAttribute("MaxFileSize"))  ;
     }
     catch(e) {
         maxfilesize = 2000000;
     }

     $("#fileupload").filedrop({
        //maxfiles: 25,
        maxfilesize: maxfilesize,
        url: 'Doc?Action=Attach&DBName=' + dbname + '&TableName=' + tablename + '&Code=' + code,

        error: function(err, file) {
            switch(err) {
                case 'BrowserNotSupported':
                    alert("${tr.BrowserNotSupported}");
                    break;
                case 'TooManyFiles':
                    alert("${tr.TooManyFiles}");
                    break;
                case 'FileTooLarge':
                    alert("${tr.FileTooLarge}");
                    break;
                default:
                    break;
            }
        },

        afterAll:function(){
           getDocSet().refresh();
        }
    });
 });
 }
 catch(e) {
 }


 function isDocument(dbname, tablename, code) {
     var bRet = false;

     $.ajax( {
         type : 'POST',
         url : "GetRecords",
         async: false,
         data : {
             "DBName" : dbname,
             "TableName" : tablename,
             "Keys" : code
         },

         success : function(xml) {
             var docs = $(xml).find('Documents:first').text();
             bRet = (docs == "yes");
         },
         dataType : "xml"
     });


     return bRet;


 }

 function openMenu(e) {
     closeAllContextMenu();
     var idx = $(e.target).attr("csIndex");
     var mnuId = "grow_" + idx;
     DS.setCurrentDoc(parseInt(idx)+1);
     openCloseMenu($("#" + mnuId), 400);
     
     checkLocalServer();
 }

 
 function checkLocalServer() {
     var doc = DS.getCurrentDoc();
     var idx = doc.getIndex();
     $("#checkInOut_" + idx).hide();
     var localserverURL = "${sd.localserverURL}"; 
     if (localserverURL) {
     
         var url=localserverURL + "/api/docs/" + encodeURIComponent(doc.getURI());
         $.ajax( {
             type : 'GET',
             url : url,
             success : function(result) {
                 $("#checkInOut_" + idx).show();
                 displayCheckInOutMenus(result.exists);
             },
             error: function (jqXHR, textStatus, errorThrown) {
                 $("#checkInOut_" + idx).hide();
             },
             headers: {
                 "ES-Core-Context" : "${sd.core-contexturl}",
                 "ES-Usercode" : "${se.usercode}",
                 "ES-SessionId" : "${ca.JSESSIONID}",
             },
             dataType : "json"
         });
     }    
     
 }
 

 
 function displayCheckInOutMenus(exists) {
     var doc = DS.getCurrentDoc();
     var idx = doc.getIndex();
     var lockuser = doc.getAttribute("Locker");
     
     $("#checkIn_" + idx).hide();
     $("#checkOut_" + idx).hide();
     $("#unlock_" + idx).hide();
     
     if (!lockuser || lockuser == "${se.usercode}") {
         $("#checkOut_" + idx).show()
     }
     if (lockuser == "${se.usercode}") {
         if (exists) {
             $("#checkIn_" + idx).show();
             $("#unlock_" + idx).show();
         }
     }
 }
 
 
 
 
 
 function checkOut() {
     
     var doc = DS.getCurrentDoc();
     var localserverURL = "${sd.localserverURL}"; 
     if (localserverURL) {
         var url=localserverURL + "/api/docs/" + encodeURIComponent(doc.getURI());
         $.ajax( {
             type : 'GET',
             url : url,
             success : function(result) {
                 //alert(result);
                 doc.setAttribute("Locker", result.locker);
             },
             error: function (jqXHR, textStatus, errorThrown) { alert(textStatus) },
             headers: {
                 "ES-Core-Context" : "${sd.core-contexturl}",
                 "ES-Usercode" : "${se.usercode}",
                 "ES-SessionId" : "${ca.JSESSIONID}",
                 "ES-Accept-Server" : "application/octet-stream"
                 
             },
             dataType : "json"
         });
     }
 }
 
 
 
 
 
 function checkIn() {
     var doc = DS.getCurrentDoc();
     var localserverURL = "${sd.localserverURL}"; 
     if (localserverURL) {
         var url=localserverURL + "/api/docs/" + encodeURIComponent(doc.getURI());
         $.ajax( {
             type : 'POST',
             url : url,
             data: {revisionType:"MIN", description:"test"},
             //contentType: 'application/json',
             success : function(result) {
                 //alert(result)
                 DS.refresh();
             },
             error: function (jqXHR, textStatus, errorThrown) { alert(textStatus) },
             headers: {
                 "ES-Core-Context" : "${sd.core-contexturl}",
                 "ES-Usercode" : "${se.usercode}",
                 "ES-SessionId" : "${ca.JSESSIONID}",
                 "ES-Accept-Server" : "application/octet-stream"
             },
             dataType : "json"
         });
     }
 }
 
 
 function unlock() {
     var doc = DS.getCurrentDoc();
     var url="Doc"
     $.ajax( {
         type : 'POST',
         url : url,
         data: {
             Action : "Unlock",
             DocURI:doc.getURI()
         },
         success : function(result) {
             doc.setAttribute("Locker", $(result).find("LockUser").text());
         },
         error: function (jqXHR, textStatus, errorThrown) { alert(textStatus) },
         
         dataType : "xml"
     });
 }
 
 
 
 
 

 function closeMenu(e) {
     var mnuId = "grow_" + $(e.target).attr("csIndex");
     openCloseMenu($("#" + mnuId), 100);
 }


 function closeAllContextMenu() {
     openCloseMenu($(".contextMenu:visible"), 200);
 }

 function openCloseMenu(obj, duration) {
     obj.animate({
         top:'-70px',
         opacity: 'toggle'
       }, duration, 'linear', function() {}
     );
 }

 /* From thumbnails_tlb */

   function updateDoc() {
     var docSet = getDocSet();
     docSet.setAutoView(false);
     var currentDoc = docSet.getCurrentDoc();
     if (currentDoc) {
       currentDoc.update();
     }
  }
  function deleteDoc() {
     var docSet = getDocSet();
     if (confirm ("${tr.DoYouReallyWantToDeleteSelectedDocument}")) {
       var currentDoc = docSet.getCurrentDoc();
       if (currentDoc) {
         currentDoc.selfdelete();
       }
     }
  }
  function DownloadFile() {
     var docSet = getDocSet();
       var currentDoc = docSet.getCurrentDoc();
       if (currentDoc) {
         currentDoc.download();
       }
  }

  function updateRightsDoc() {
     var docSet = getDocSet();
     docSet.setAutoView(false);
     var currentDoc = docSet.getCurrentDoc();
     if (currentDoc) {
       currentDoc.updateRights();
     }
  }
  function signDoc() {
    var docSet = getDocSet();
    var currentDoc = docSet.getCurrentDoc();
    if (currentDoc) {
      currentDoc.sign();
    }
  }


  function addToBasket(obj, uri) {
    if (obj && uri) {
        var url = "BSKUtilities?BSKService=MngObj"
              + "&Command=put"
              + "&XML=false"
              + "&BasketCode=" + obj.parentNode.parentNode.getElementsByTagName('select')[0].value
              + "&InfosData=" + uri;
        var xmlHttp = XmlHttp.create();
        xmlHttp.open("POST", url, false);
        xmlHttp.send(null);
        var responseText = xmlHttp.responseText;
        if (responseText.toUpperCase().indexOf("ERROR") != -1) {

        }
        else {
            closeAllContextMenu();
        }
    }
  }
  function permalinkDoc() {
    var docSet = getDocSet();
    var currentDoc = docSet.getCurrentDoc();
    var uri=currentDoc.getURI();
      window.open("Permalink?UseFM=yes&Action=CreatePermalink&Template=apps/core/templates/permalink/permalink_uri.htm&Uri="+uri, 'Permalink', "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=1024, height=270");

  }
  
  function doOcr(){    
    var docSet = DS.getCurrentDoc();
    var tablename = docSet.getDBTable();
    var filename = docSet.getFileName();
    var URI = docSet.getURI();
    var width = 350; 
    var height = 400;
    var left = (screen.width/2)-(width/2);
    var top = (screen.height/2)-(height/2);
    var resizable = 'no' ; 
    var features = 'width=' + width + ',height=' + height + ',resizable=' + '0' +',top=' + top + ',left=' + left + ',resizable=false';
    var url = "ShowPage?Template=apps/core/templates/ocr/ocr.htm&UseFM=yes&URI=" + URI+"&tablename=" + tablename + "&filename="+ filename;    
    var wd = window.open(url,'OCR',features);
    
    wd.focus();
  }
