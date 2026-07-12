function findFrameRec(parentFrame, frameName) {
   if ( parentFrame ) {
      if ( parentFrame.frames ) {
         if ( parentFrame.frames[frameName] ) {
            return parentFrame.frames[frameName];
         } else {
            for (var i=0; i<parentFrame.frames.length; i++) {
               var frame = findFrameRec(parentFrame.frames[i], frameName);
               if ( frame ) { return frame; }
            }
         }
      }
   }
   return null;
}
function findFrame(fn) {
   // cherche d'abord dans tous les enfants du parent
   var ret = findFrameRec(parent, fn);

   // si ne trouve pas, recherche a partir de top
   if ( ! ret ) {
      ret = findFrameRec(top, fn);
   }
   return ret;
}
function openRight(sURL) {
  window.open(sURL,"bskObj");
  window.parent.hideIdent();
}
function getBSK(sBasketCode, sInfosData) {
    var sURL = "BSKUtilities?BSKService=MngObj"
             + "&Command=get"
             + "&BasketCode="+sBasketCode
             + "&InfosData="+sInfosData;
    openRight(sURL);
}
function refreshBSK() {
/*
    var sRedirect = ""+window.location.href;
    var idx = sRedirect.indexOf("BSKUtilities");
    if (idx != -1) {
      sRedirect = sRedirect.substring(idx);
    }
    if (sRedirect == "BSKUtilities") {
      document.forms.formViewBasket.submit();  
    } else {
      window.location.href=window.location;
    }
    */
  document.forms.formViewBasket.submit();  
}

function getRedirect() {
  var sReturn = "BSKUtilities?BSKService=MngObj"
              + ";Command=getList"
              + ";Template"+document.forms.formViewBasket.Template.value
              + ";BasketTypeCode="+document.forms.formViewBasket.BasketTypeCode.value
              + ";BasketCode="+document.forms.formViewBasket.BasketCode.value
              + ";PgNb="+document.forms.formViewBasket.PgNb.value
              + ";Count="+document.forms.formViewBasket.Count.value;
  return sReturn;
} 
function delBSK(sBasketCode, sURIs) {
   var sURL = "BSKUtilities?BSKService=MngObj"
             + "&Command=delObjects"
             + "&BasketCode="+sBasketCode
             + "&URIs="+sURIs;
  var xmlHttp = XmlHttp.create();
  var bAsync = false;
  xmlHttp.open('POST', sURL, bAsync);
  xmlHttp.setRequestHeader('charset', 'UTF-8');
  xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
  xmlHttp.send();
  var vStr = xmlHttp.responseText;
  var xmlDoc = XmlDocument.create();
   try{
        xmlDoc.loadXML(vStr);
        var error = xmlDoc.getElementsByTagName('ERROR')[0];
        if(error){
            throw error.firstChild.nodeValue;     
        }
    }catch(e){
        alert("${tr.ErrorWhileDeleting} \""+e+"\"");
    }
}
function transfer(sBasketCodeSrc,sBasketCodeTgt,sURIs) {
    var sURL = "BSKUtilities?BSKService=MngObj"
             + "&Command=transferObjects"
             + "&BasketCode="+sBasketCodeSrc
             + "&BasketCodeTgt="+sBasketCodeTgt
             + "&URIs="+sURIs
             + "&XML=false";
    var features = 'width=800, height=500, left=' + (screen.width - 800)/2;
    features += ', top=' + (screen.height - 500)/2 + ',resizable=1,scrollbars=1';
    window.open(sURL,'_blank',features);
    refreshBSK();
}
