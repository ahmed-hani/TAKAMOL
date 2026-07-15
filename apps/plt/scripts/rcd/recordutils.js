function getCounterValue(obj, realObj) {
  executeControl(realObj?realObj:obj)
}

function fOpenFormDate(vFileHtml, obj, realObj) {
  executeControl(realObj?realObj:obj)
}

function showDir(obj, realObj) {
  executeControl(realObj?realObj:obj)
}

function fnExecScr(obj, realObj){
  executeControl(realObj?realObj:obj)
}

function showHelpPage(obj, realObj){
  executeControl(realObj?realObj:obj)
}

function ESCTS_assistant(obj, realObj){
  executeControl(realObj?realObj:obj);
}

function showList(obj, realObj){ 
  executeControl(realObj?realObj:obj)
}

function showTM(obj, realObj){
  executeControl(realObj?realObj:obj)
}

function assist(objName, objName2, realObj){
  var obj = realObj;
  if (!obj) {
    obj = document.getElementById(objName);
  }
  executeControl(obj);
}

function  onChangeField(obj) {
  var field = Field.getFromObj(obj);
  field.changeField();  
}


function executeControl(obj){
  var field = Field.getFromObj(obj);
  field.assist();  
}

function checkSize(obj) {
  var field = Field.getFromObj(obj);
  field.checkSize();
}

var CURRENTFIELD = null;

function field_setCurrent(field) {
  CURRENTFIELD = field;
}

function getCurrentField() {
  return CURRENTFIELD;
}



function genericOnkeyup(e) {
    var ret =true;
    var n = false;
    var obj = e.srcElement;
    if (!obj) {
      n = true;
      obj = e.target;
    }
    if (e.keyCode ==27) {
      closeAssistant();
    }
    if (e.keyCode !=9 && e.keyCode == 113) {
      var field = Field.getFromObj(obj);
      field.help(obj);
    }
}

//FONCTIONS A REVOIR CAR NON DECONNECTEES DE L'INTERFACE
function isLabel(elt) {
  var isALabel = false;
  if (elt) {
    var id  = elt.id;
    if (id) {
      var idLength = id.length;
      if (idLength >4) {
        if (id.substr(idLength-4, 4) == "_lbl" ) {
          isALabel = true;
        }
      }
    }
  }
  return isALabel;
}


function field_setError(field, toggle) {
  var fieldObj = field.getObj();
  
  var obj = field.getAssistObj();
  
  field.getRealObj().style.backgroundColor= toggle?"#FF0000":"";
  obj.style.backgroundColor= toggle?"#FF0000":"";
  
  
  if (toggle) {
    if (obj.readOnly) {
    document.body.focus();
    }
    else {
  	  obj.focus();
    }
  }
}        
        
function openPopup (url) {
  var features = 'width=800, height=500, left=' + (screen.width - 800)/2;
  features += ', top=' + (screen.height - 500)/2 + ',resizable=1,scrollbars=1';
  window.open(url, '_blank', features);
}
