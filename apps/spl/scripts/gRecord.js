function viewLink(dbName, tableName, code)
{
  var formSend = document.forms.send;
  formSend.DBName.value = dbName;
  formSend.TableName.value = tableName;
  formSend.Code.value = code;
  formSend.submit();
}

function blankFunction() {
}

function disabledControles() {
  var inputLst = document.getElementsByTagName('INPUT');
  for (var i = 0; i < inputLst.length; i++) {
    if (inputLst[i] != undefined) {
      inputLst[i].setAttribute("disabled","disabled");
      inputLst[i].setAttribute("readonly","readonly");
    }
  }
  var areaLst = document.getElementsByTagName('TEXTAREA');
  for (i = 0; i < areaLst.length; i++) {
    if (areaLst[i] != undefined) {
      areaLst[i].setAttribute("disabled","disabled");
      areaLst[i].setAttribute("readonly","readonly");
    }
  }
  var selectLst = document.getElementsByTagName('SELECT');
  for (i = 0; i < selectLst.length; i++) {
    if (selectLst[i] != undefined) {
      selectLst[i].setAttribute("disabled","disabled");
      selectLst[i].setAttribute("readonly","readonly");
    }
  }
  var btnLst = document.getElementsByTagName('BUTTON');
  for (i = 0; i < btnLst.length; i++) {
    if (btnLst[i] != undefined) {
      btnLst[i].setAttribute("disabled","disabled");
      btnLst[i].setAttribute("readonly","readonly");
    }
  }
  var imgLst = document.getElementsByTagName('IMG');
  for (i = 0; i < imgLst.length; i++) {
    if (imgLst[i] != undefined) {
      var sOnClick = "" + imgLst[i].getAttribute("onclick");
      var sName = "" + imgLst[i].getAttribute("Name");
      if(sOnClick!= null && sOnClick.indexOf("assist",0) != -1) {
          imgLst[i].setAttribute("style","display:none");
          imgLst[i].setAttribute("width","0");
          imgLst[i].setAttribute("height","0");
      }
      if (imgLst[i].getAttribute("imglst") == undefined && sName != "splMerge") {
        imgLst[i].setAttribute("onclick","");
      }
    }
  }
  /*
  document.onmousedown = blankFunction;
  document.onmouseup = blankFunction;
  document.onmouseover = blankFunction;
  document.onmousemove = blankFunction;
  document.onmouseout = blankFunction;
  */
}

function doOnload()
{
  var vTA = document.getElementsByTagName('TEXTAREA');
  for (var i = 0; i < vTA.length; i++) {
    var vFType = vTA[i].getAttribute('csFType');
    if (vFType == 'HtmlArea') {
      vTextArea = vTA[i].id;
      editor = new HTMLArea(vTA[i].id);
      editor.generate();
      break;
    }
  }
  disabledControles();
//  RECORD = new Record();
//  RECORD.init('R1', Record.MODE_UPDATE);
}

