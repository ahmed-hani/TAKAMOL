/*<!-- version : $Revision: 1.2 $  --> */

/* ------------------------------------------- */
/*  variables et constantes                    */
/* ------------------------------------------- */
var strReplacePlus = "±";  //Alt + 0177



function fJournalElem(Type, Key){
  var strUrl =  "GetRecords?Template=apps/sae/Templates/RM/traceElem" ;
  strUrl += "&Type=" + Type;
  strUrl += "&GUID=" + Key;
  var wnd = window.open(strUrl, "_Journal", "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=450, height=200, left=100, top=50");
  wnd.focus();
}


function fJournalDate( user, laDate){
  var strUrl =  "GetRecords?Template=apps/sae/Templates/RM/traceDate" ;
  strUrl += "&Date=" + laDate;
  strUrl += "&User=" + user;
  var wnd = window.open(strUrl, "_Journal", "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=450, height=200, left=100, top=50");
  wnd.focus();
}


function fJournalSession( user, session, laDate){
  var strUrl =  "GetRecords?Template=apps/sae/Templates/RM/traceSession" ;
  strUrl += "&Date=" + laDate;
  strUrl += "&User=" + user;
  strUrl += "&Session=" + session;
  var wnd = window.open(strUrl, "_Journal", "toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=450, height=200, left=100, top=50");
  wnd.focus();
}



function findFrameRec(parentFrame, frameName)
{
   if ( parentFrame )
   {
      if ( parentFrame.frames )
      {
         if ( parentFrame.frames[frameName] )
         {
            return parentFrame.frames[frameName];
         }
         else
         {
            for (var i=0; i<parentFrame.frames.length; i++)
            {
               var frame = findFrameRec(parentFrame.frames[i], frameName);
               if ( frame ) { return frame; }
            }
         }
      }
   }
   return null;
}

// recherche une frame par son nom
function findFrame(fn)
{
   // cherche d'abord dans tous les enfants du parent
   var ret = findFrameRec(parent, fn);

   // si ne trouve pas, recherche &agrave; partir de top
   if ( ! ret )
   {
      ret = findFrameRec(top, fn);
   }
   return ret;
}


function openPopup( vurl, idfr, W, H, L, T){
    var s = "directories=no, location=no, resizable=yes, menubar=no,scrollbars=yes,status=no,toolbar=no,";
    s += "width=" + W + ",height=" + H + ", left=" + L + ", top=" + T;

    NFW = window.open( vurl, idfr, s);
    NFW.focus()   ;

    return NFW;
}


//* -------------------------------------------------- *//
//* Verification de la longeur des champs Textarea ----*//
//* -------------------------------------------------- *//
function verifySize(doc, objName){
  var obj = doc.getElementById(objName);
  if(obj.getAttribute('csFieldName') != null){
    if(obj.getAttribute('csFieldName') != ""){
      if(obj.getAttribute('maxlength') != null){
        if(obj.getAttribute('maxlength') != "" ){
          var maxLen  = obj.getAttribute('maxlength') ;
          var cursize = obj.size ;
          var curLen  = obj.value.length;
          if(curLen > maxLen){
            alert("Trop de caracteres dans " + obj.id);
            return "Error";
          }
        }
      }
    }
  }
  return "";
}

function verifySizes(doc){
  var vTA = doc.getElementsByTagName('TEXTAREA');
  for (var i = 0; i < vTA.length; i++) {
    if(verifySize(doc, vTA[i].id) != ""){
      return "Error";
      break;
    }
  }
  return "";
}

function reOpenWithExcel( document){
  var strUrl = document.location;
  strUrl += "&ContentType=application/xls&fileType=document.xls";

  var wnd = window.open(strUrl, "_excel");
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



//* -------------------------------------------------- *//

// Gestion du cadre tips par roll over
function move(e) {
    
    if (navigator.appName!="Microsoft Internet Explorer") {
      if(document.getElementById("curseur") != null){
        document.getElementById("curseur").style.left=e.pageX + 5+"px";
        document.getElementById("curseur").style.top=e.pageY + 10+"px";
      }
    }else {
      if(document.getElementById("curseur") != null){
        document.getElementById("curseur").style.left=20+event.x+document.body.scrollLeft+"px";
        document.getElementById("curseur").style.top=10+event.y+document.body.scrollTop+"px";
      }
    }
}
document.onmousemove = move; 

function tooltipShow(obj) {
  if(obj){
    document.getElementById("curseur").innerHTML = obj;
  }
    document.getElementById("curseur").style.display ="table";
}

function tooltipHide() {
    document.getElementById("curseur").style.display ="none";
}

var frame = window.parent.frames['srPath'];

// ** Gestion des styles de boutons ** 

function MouseOverAndOut(state, btn){
  var buttonLeft = document.getElementById(btn + "left");
  var buttonRight = document.getElementById(btn + "right");
  var buttonCenter = document.getElementById(btn + "center");
  if(state == 'over'){
    buttonLeft.className = "btnMain_left";
    buttonRight.className = "btnNext_right";
    buttonCenter.className = "btnMain_center";  
  }
  if(state == 'out'){
    buttonLeft.className = "btnMain_left_off";
    buttonRight.className = "btnNext_right_off";
    buttonCenter.className = "btnMain_center_off";  
  }
}
