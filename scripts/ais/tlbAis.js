    var gButtonFirstPage =null;
    var gButtonPreviousPage =null;
    var gButtonNextPage =null;
    var gButtonLastPage =null;
    var gButtonFlipH =null;
    var gButtonFlipV =null;
    var gButtonFlipR =null;

    var gSelectVisuMode = null;
    var gSelectFormat = null;
    var gSelectScale = null;
    var gSelectRotate = null;

    var gConfigHasChanged=false;
    var gCurrentPage =0;
    var gScale;

    var MaxPage;
    var Height;
    var Width;
    var Raster;
    var Extension;
    var MaxImgMultiPage;
    
    /* AIS Screen Width & Height */
    var ScreenWidth = 630;
    var ScreenHeight = 460;

    function fFirstPage(obj){
      if (isEnable(obj)) {
        gCurrentPage = 1;
        initBrowserButtons();
        initPages();
        fShowPage();
      }
    }

    function fNextPage(obj){
      if (isEnable(obj)) {
        gCurrentPage+=1;
        initBrowserButtons();
        initPages();
        fShowPage();
      }
    }


    function fPreviousPage(obj){
      if (isEnable(obj)) {
        gCurrentPage-=1;
        initBrowserButtons();
        initPages();
        fShowPage();
      }
    }

    function fLastPage(obj){
      if (isEnable(obj)) {
        gCurrentPage = MaxPage;
        initBrowserButtons();
        initPages();
        fShowPage();
      }
    }

    function initScale() {
      if (gScale && Width>0) {
        var roundScale;
        if (gScale == "FULLWIDTH") {
          roundScale = Math.floor(((document.body.clientWidth-15)*100)/Width);
          if (roundScale > 100) {
            roundScale = 100;
          }
        }
        else if (gScale == "FULLHEIGHT"){
            roundScale = Math.floor(((document.body.clientHeight-90)*100)/Width);
            if (roundScale > 100) {
              roundScale = 100;
            }            
        } 
        else {
          var scale = parseInt(gScale);
          if (scale) {
            roundScale = Math.round(scale);
          }
        }
        setScale(roundScale);
      }
    }

    function numericSort(a, b, ascending)
    {
       var asc = 1;
       if (!ascending)
         asc = -1;
       var numA = parseInt(a);
       var numB = parseInt(b);
       if(numA > numB)
          return asc;
       if(numA < numB)
          return -asc;
       return 0;
    }

    function numericAscendingSort(a, b)
    {
       return numericSort(a, b, true);
    }

    function numericDescendingSort(a, b)
    {
       return numericSort(a, b, false);
    }


    function addRotation(rotation) {
      if (gSelectRotate) {
        addOptionAndSort (gSelectRotate, ""+rotation, "�", true);
      }
    }

    function addScale(scale) {
      setScale(scale);
    }

    function setScale(scale) {
      if (gSelectScale) {
        addOptionAndSort (gSelectScale, ""+scale, "px", false);
      }
      document.forms.send.Scale.value = scale;
    }

    function addOptionAndSort(obj, valueToInsert, stringToAdd, ascending) {
      var values = new Array();
      if (obj.options != null) {
        var nbOptions = obj.options.length;
        for (i=0;i<nbOptions;i++) {
          values[i]= obj.options[i].value;
        }
        values[nbOptions] = valueToInsert;

        if (ascending)
            values.sort(numericAscendingSort)
          else
            values.sort(numericDescendingSort)

          for (i=obj.options.length;i>=0;i--)
            obj.options[i]=null

          var curValue=null;
          for (i=0;i<values.length;i++) {
            if (curValue != values[i]) {
              curValue = values[i];
              var selected = false;
              var rankOption = obj.options.length;
              myOption = new Option(values[i]+stringToAdd,values[i], false, false);
              obj.options[rankOption]=myOption
               if (valueToInsert == values[i]) {
              myOption.selected = selected;
              obj.selectedIndex = i;
            }
            }
          }
        }
    }



    function firstInit() {
      gButtonFirstPage =document.getElementById('firstPage');
      gButtonPreviousPage =document.getElementById('previousPage');
      gButtonNextPage =document.getElementById('nextPage');
      gButtonLastPage =document.getElementById('lastPage');
      gButtonFlipH = document.getElementById('flipH');
      gButtonFlipV =  document.getElementById('flipV');
      gButtonFlipR =  document.getElementById('flipR');

      gSelectVisuMode = document.getElementById("visuMode.select");
      gSelectFormat = document.getElementById("format.select");
      gSelectScale = document.getElementById("scale.select");
      gSelectRotate = document.getElementById("rotate.select");


      MaxPage = parseInt(document.body.getAttribute('csMaxPage'));
      
      /* Picture Width & Height */
      Height = parseInt(document.body.getAttribute('csHeight'));
      Width = parseInt(document.body.getAttribute('csWidth'));
            
      Raster = document.body.getAttribute('csRaster') == "true";
      Extension = document.body.getAttribute('csExtension');
      MaxImgMultiPage  = document.body.getAttribute('csMaxImgMultiPage');

      gCurrentPage=parseInt(document.body.getAttribute('csPage'));
      if (!gCurrentPage || isNaN(gCurrentPage) ) {
        gCurrentPage = 1;
      }
      if (MaxPage>0 && gCurrentPage > MaxPage) {
        gCurrentPage = MaxPage;
      }

      gScale = document.body.getAttribute('csScale');
      if (Raster && parent) {
//        parent.document.getElementById("frameAis").cols="300,*,0";
      }

      initScale();
      initBrowserButtons();
      initPages();
      fShowPage();
      if (Raster) {
         var obj = document.getElementById("tlbAisDiv");
         if (obj) {
            fToolbar_Show(obj);
         }
      }
      else {
          var obj = parent.document.getElementById("ifrPos");
          if (obj) {
                      fToolbar_Hide(obj);
          }
      }
    }

    function initBrowserButtons() {
      if (gButtonPreviousPage && gButtonNextPage) {
        if (gCurrentPage == 1) {
          setButtonState(gButtonPreviousPage, false);
          setButtonState(gButtonFirstPage, false);
        }
        else {
          setButtonState(gButtonPreviousPage, true);
          setButtonState(gButtonFirstPage, true);
        }

        if (MaxPage <= gCurrentPage) {
          setButtonState(gButtonNextPage, false);
          setButtonState(gButtonLastPage, false);
        }
        else {
          setButtonState(gButtonNextPage, true);
          setButtonState(gButtonLastPage, true);
        }
      }
    }

    function initPages() {
      var div_pages = document.getElementById("Pages");
      if (div_pages) {
        div_pages.innerHTML = gCurrentPage +"/" + MaxPage;
      }
    }




    function isEnable(obj){
      var ret =false;

      try {
          if (obj.className=="cursorPointer")
            ret = true;
      }
      catch (e) {}

      return ret;
    }

    function isON(objImg) {
      var ret =false;

      try {
          ret = objImg.src.indexOf("__on")>-1
      }
      catch (e) {}

      return ret;
    }

    function isOFF(objImg) {
      var ret =false;

      try {
          ret = objImg.src.indexOf("_off")>-1
      }
      catch (e) {}

      return ret;
    }

    function fFlipH (obj){
      if (isEnable(obj)) {
        setButtonState(obj, false);
        setButtonState(gButtonFlipV, true);
        setButtonState(gButtonFlipR, true);
        document.forms.send.Transform.value="FlipHorizontal";
        fShowPage();
      }
    }

    function fFlipV (obj){
      if (isEnable(obj)) {
        setButtonState(obj, false);
        setButtonState(gButtonFlipH, true);
        setButtonState(gButtonFlipR, true);
        document.forms.send.Transform.value="FlipVertical";
        fShowPage();
      }
    }

    function fFlipR (obj){
      if (isEnable(obj)) {
        setButtonState(obj, false);
        setButtonState(gButtonFlipH, true);
        setButtonState(gButtonFlipV, true);
        document.forms.send.Transform.value="";
        fShowPage();
      }
    }

    function fConfigChange() {

    }

    function isForceRefresh() {
      var forceRefresh = true;
      return forceRefresh;
    }


    function fRefresh() {
      fShowPage();
    }


    function setButtonOFF (objImg) {
      var ret =false;

      if (isON(objImg)) {
        objImg.src = objImg.src.substr(0,(objImg.src.length-8)) + '_off.gif';
        ret = true;
      }
      return ret;
    }

    function setButtonON(objImg) {
      var ret =false;

      if (isOFF(objImg)) {
        objImg.src = objImg.src.substr(0,(objImg.src.length-8)) + '__on.gif';
        ret = true;
      }
      return ret;
    }


    function setButtonState(objImg, state) {
      var l_state;
      if(state != undefined) {
        l_state =state;
      }
      else {
        l_state = !isEnable(objImg);
      }
      if (l_state) {
        if (setButtonON(objImg)) {
            objImg.className = "cursorPointer";
            objImg.disabled=false;
        }
      }
      else {
        if (setButtonOFF(objImg)) {
            objImg.className = "cursorDefault";
            objImg.disabled=true;
        }
      }
    }


    function fChangeScaleType(e) {
      var x = e.screenX-200;
      var y = e.screenY+20;
      var url = "ShowPage?UseFM=yes&Template=ais/scale.htm";
      modalWin(url, 'addScale', x, y, 250,120);
    }

    function fAddRotateValue(e) {
      var x = e.screenX-200;
      var y = e.screenY+20;
      var url = "ShowPage?UseFM=yes&Template=ais/rotate.htm";
      modalWin(url, 'addRotate', x, y, 250,120);
    }


    function modalWin(url, name, left, top, width, height) {
      if (window.showModalDialog) {
        var features = 'dialogHeight:' + height + 'px';
        features += ';dialogLeft:' + left + 'px';
        features += ';dialogTop:' + top + 'px';
        features += ';dialogWidth:' + width + 'px';
        features += ';status:no';
        features += ';help:no';
        wd = window.showModalDialog(url, this, features);
      } else {
        var features = 'left=' +left+ ',top='+ top;
        features+= ',width=' + width + ',height=' + height;
        features+= ',toolbar=no,menubar=no,status=no,resizable=no,modal=yes';
        wd = window.open(url, name, features);
        wd.focus();
      }
    }
    
    var ScreenWidth;
    var ScreenHeight;
    
    function getWinSize(){
          if (document.body && document.body.offsetWidth) {
              ScreenWidth = window.parent.document.body.offsetWidth;
              ScreenHeight = window.parent.document.body.offsetHeight;
          }
          if (document.compatMode=='CSS1Compat' && document.documentElement && document.documentElement.offsetWidth ) {
              ScreenWidth = window.parent.document.documentElement.offsetWidth;
              ScreenHeight = window.parent.document.documentElement.offsetHeight;
          }
          if (window.innerWidth && window.innerHeight) {
              ScreenWidth = window.parent.window.innerWidth;
              ScreenHeight = window.parent.window.innerHeight;
          } 
    }



    function fShowPage() {
      if (Extension == ".eml") {
        document.forms.sendMMS.submit();
      }
      else {
        showPageGen();
      }
    }

        
    function save() {
      var formSave = document.forms.save;
      var format = gSelectFormat.value;
      var rotate =0;
        if (gSelectRotate) {
           rotate = gSelectRotate.value;
      }
      formSave.Rotate.value=rotate;
      formSave.Format.value=format;
      formSave.Page.value=gCurrentPage;
      formSave.submit();
    }

        
    function saveAs() {
      var formSave = document.forms.save;
      var format = gSelectFormat.value;
      var scale = 100;
      if (gSelectScale) {
           scale = gSelectScale.value;
      }  
      var rotate =0;
        if (gSelectRotate) {
           rotate = gSelectRotate.value;
      }     
      formSave.Rotate.value=rotate;
      formSave.Format.value=format;
      formSave.Page.value=gCurrentPage;
      formSave.Scale.value=scale;
      formSave.VisuMode.value="SaveAs";
      formSave.submit();
    }
    function showPageGen() {
      getWinSize();
      var formSend = document.forms.send;
      var visuMode = gSelectVisuMode.value;
      var docURI = formSend.Location.value;
      var objDispFileName=formSend.dispfilename;
      var filename="";
      if(objDispFileName!=null){
         filename = formSend.dispfilename.value;
      }
      initByVisuMode(visuMode);
      var format = gSelectFormat.value;

      // direct OSS mode
      var sdirecturl = document.body.getAttribute('csdirecturl');
      if (sdirecturl && sdirecturl!="") {
          window.open(sdirecturl, 'mainAis');
          return;
      }
      //conversion PDF pour un raster
        if (format == "application/pdf" && Raster) {
        window.open("Doc?Action=MergeFromURI&DocURI=" + docURI + "&RsltFile=Doc.pdf&dispfilename="+filename, 'mainAis');
        return;
      }

      var scale = 100;
      var rotate =0;         


      if (visuMode !="DefineMask" && visuMode !="AppletZoom") {
          var ImageWidthRatio;
        var ImageHeightRatio;
        if(Height != 0 && Width != 0){
              ImageWidthRatio = Math.floor((ScreenWidth*100) / Width);
            ImageHeightRatio = Math.floor(((ScreenHeight - 95)*100) / Height);
        }else{
              ImageWidthRatio = '100';
            ImageHeightRatio = '100';            
        }
        var ScaleInputValue = document.getElementById("scale.select");

          if (gSelectScale) {
              if(gSelectScale.value == "FULLWIDTH"){
                scale = ImageWidthRatio;     
              } else if(gSelectScale.value == "FULLHEIGHT"){
              scale = ImageHeightRatio;
            } else  if(gSelectScale.value == "BESTFIT"){
                if(ImageWidthRatio > 100 && ImageHeightRatio > 100){
                    if(ImageWidthRatio > ImageHeightRatio){
                        scale = ImageHeightRatio;
                    }else{
                        scale = ImageWidthRatio;
                    }                    
                }else if (ImageWidthRatio > 100){
                    scale = ImageHeightRatio;
                }else if (ImageHeightRatio > 100){
                    scale = ImageWidthRatio;
                }else{
                    if(ImageWidthRatio > ImageHeightRatio){
                        scale = ImageHeightRatio;
                    }else{
                        scale = ImageWidthRatio;
                    }
                }
              } else {
                scale = ScaleInputValue.value;
              }
            ScaleInputValue.value = scale;
        }
        if (gSelectRotate) {
           rotate = gSelectRotate.value;
        }
      }

      formSend.VisuMode.value=visuMode;
      formSend.Rotate.value=rotate;
      formSend.Format.value=format;
      formSend.Page.value=gCurrentPage;
      formSend.Scale.value=scale;

      var obj = document.getElementById("tlbAisDiv");
      if (obj) {
        fToolbar_Mode(visuMode);
      }
      formSend.submit();
    }


    function topdf(docURI) {
      window.open("Doc?Action=MergeFromURI&DocURI=" + docURI);
    }

    var Container =null;
    var ContainerNextSibling =null;
    var ObjImg = null;

    function resetSelect() {
      if (Container && ContainerNextSibling && ObjImg) {
        Container.style.display = "none";
        Container.parentNode.insertBefore(Container, ContainerNextSibling);
        setButtonState(ObjImg);
        Container =null;
        ContainerNextSibling =null;
        ObjImg = null;
      }
    }


    function show(obj, state) {
      var syleDisplay = state?"":"none";
      if (obj){
        obj.style.display=syleDisplay;
      }
    }



    function initByVisuMode(visumode) {
      switch (visumode) {
        case "Direct":
        case "AppletSpan":
          showOneProperty('pageBrowser', true)
          showOneProperty('format', true)
          showOneProperty('scale', true)
          showOneProperty('rotate', true)
          showOneProperty('mirror', true)
          break;
        case "AppletZoom":
          showOneProperty('pageBrowser', true)
          showOneProperty('format', true)
          showOneProperty('scale', true)
          showOneProperty('rotate', false)
          showOneProperty('mirror', true)
          break;
        case "DefineMask":
          showOneProperty('pageBrowser', false)
          showOneProperty('format', false)
          showOneProperty('scale', false)
          showOneProperty('rotate', false)
          showOneProperty('mirror', false)
          break;
        case "Maxim":
          if ( MaxImgMultiPage == 'yes') {
             showOneProperty('pageBrowser', false)
          }
          else {
             showOneProperty('pageBrowser', true)
          }
          showOneProperty('format', false)
          showOneProperty('scale', false)
          showOneProperty('rotate', false)
          showOneProperty('mirror', false)
          break;
      }
    }

    function showOneProperty(propertyName, state) {
      var objects = new Array();
      switch(propertyName) {
        case 'visumode':
        case 'format':
        case 'scale':
        case 'rotate':
          var img =  document.getElementById(propertyName + ".img");
          if (img) {
            show(img.parentNode, state);
            if (state) {
//              initSelect();
            }
            else {
              show(document.getElementById(propertyName + ".container"), state);           }
            }
          break;
        case 'pageBrowser':
          var browser = document.getElementById("pageBrowser");
          show(browser, state);
          break;
        case 'mirror':
          show(document.getElementById("mirror.restore"), state);
          show(document.getElementById("mirror.horizontal"), state);
          show(document.getElementById("mirror.vertical"), state);
          break;
      }
    }



    function showOneSelect(objName, state) {
      var td = document.getElementById(objName + ".container");
      var img =  document.getElementById(objName + ".img");
      if (img && img.parentNode.style.display!="none") {
        if (state) {
          if (td && img) {
            td.style.display="";
            img.className="cursorHelp";
            img.disabled=true;
          }
        }
        else {
          if (td && img) {
            td.style.display="none";
            img.className="cursorPointer";
            img.disabled=false;
          }
        }
      }
    }

    function showAllSelect() {
      showOneSelect('visumode', true);
      showOneSelect('format', true);
      showOneSelect('scale', true);
      showOneSelect('rotate', true);
    }

    function hideAllSelect() {
      showOneSelect('visumode', false);
      showOneSelect('format', false);
      showOneSelect('scale', false);
      showOneSelect('rotate', false);
    }

    function showSelectAtRight(objImg) {
      var buffer  = document.getElementById("buffer");
      setButtonState(objImg);
      resetSelect();

      ObjImg = objImg;
      var obj = objImg.parentNode;
      Container = obj.nextSibling;
      while (Container != null && Container.nodeType != 1) {
          Container = Container.nextSibling;
      }

      ContainerNextSibling = Container.nextSibling;
      while (ContainerNextSibling != null && ContainerNextSibling.nodeType != 1) {
          ContainerNextSibling = ContainerNextSibling.nextSibling;
      }

      Container.parentNode.insertBefore(Container, buffer);
      Container.style.display = "";
    }
        
        function fToolbar_Show(obj){
      obj.style.display = "block";        
        }
        
        function fToolbar_Hide(obj){
      obj.style.display = "none";        
      window.parent.document.getElementById("mainAis").style.zIndex = "500";
      window.parent.document.getElementById("mainAis").style.top = "0";
      window.parent.document.getElementById("div_tlbHidden").style.display = "block";                 
      document.getElementById("tlbAisDiv").setAttribute("csState","closed");    
        }
        
        function fToolbar_Mode(visuMode){    
          var formatTable = document.getElementById("table.format");
          var editionTable = document.getElementById("table.edition");
          var zoomTable = document.getElementById("table.zoom");
            var rotationTable = document.getElementById("table.rotation");
            var freeRotationTable = document.getElementById("table.freeRotate");
            var flipTable = document.getElementById("table.flips");
            
            var separatorList = document.getElementsByTagName("TD");

          if(visuMode == "Direct"){
              formatTable.style.display = "block";
              editionTable.style.display = "block";
              try {
                 zoomTable.style.display = "block";
                 rotationTable.style.display = "block";
                 freeRotationTable.style.display = "block";
                 flipTable.style.display = "block";
                   for( var i = 0 ; i < separatorList.length ; i++){
                     if(separatorList[i].className == "empty"){
                         separatorList[i].className = "separator";
                       }
                    }      
                }
              catch(e) {}
            }else if(visuMode == "AppletSpan" || visuMode == "AppletZoom" || visuMode == "DefineMask" || visuMode == "Maxim"){
              formatTable.style.display = "none";
              editionTable.style.display = "none";
              zoomTable.style.display = "none";
              rotationTable.style.display = "none";
              freeRotationTable.style.display = "none";
              flipTable.style.display = "none";
                for( var i = 0 ; i < separatorList.length ; i++){
                  if(separatorList[i].className == "separator"){
                      separatorList[i].className = "empty";
                    }
                 }      
            }
        }