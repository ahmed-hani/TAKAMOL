/*<!-- Version : $Revision$ --> */
vDecal1 = "&nbsp;&nbsp;&nbsp;&nbsp;";
vDecal2 = vDecal1 + vDecal1;//"&nbsp;&nbsp;&nbsp;&nbsp;";
vDecal3 = vDecal2 + vDecal1;//"&nbsp;&nbsp;&nbsp;&nbsp;";
vDecal4 = vDecal3 + vDecal1;//"&nbsp;&nbsp;&nbsp;&nbsp;";
vDecal5 = vDecal4 + vDecal1;//"&nbsp;&nbsp;&nbsp;&nbsp;";

/* ----------------------------------------------
    fnSetInfo sets the data format in the first parameter and provides the text to drop in second. The second line copies text.
 ----------------------------------------------*/
function fnSetInfo(event, vText) {                                                             
  event.dataTransfer.setData("Text", vText); 
  event.dataTransfer.effectAllowed = "copy";                 
}

function fnSetInfoTM(event, vKey, vText) {                                                             
  event.dataTransfer.setData("Text", vKey + "|" + vText); 
  event.dataTransfer.effectAllowed = "copy";                 
}

function fnSetInfoTMmove(event, vText) {                                                             
  event.dataTransfer.setData("Text", vText); 
  event.dataTransfer.effectAllowed = "copy";                 
}


/* ----------------------------------------------
   fnGetInfo is called by the target object in the ondrop event. 
   It cancels the default action and sets the cursor to the system copy icon. 
   Then it specifies the data format to retrieve. 
   Last, it sets the value property of oTarget object to the information from getData. 
 ----------------------------------------------*/ 
function V1_fnGetInfo(vObject) {
  event.returnValue = false;                           
  event.dataTransfer.dropEffect = "copy";              
  if (vObject.value != "" ){
    vObject.value = vObject.value + "/" +  event.dataTransfer.getData("Text");  
  }else{
    vObject.value = event.dataTransfer.getData("Text");
  }
}

function fnGetInfoTM(vObject) {
  event.returnValue = false;                           
  event.dataTransfer.dropEffect = "copy";              
  vObject.title = event.dataTransfer.getData("Text");
  var tmp = event.dataTransfer.getData("Text");
  var vKey = tmp.substring(0,tmp.indexOf("|") );
  var vValue = tmp.substring(tmp.indexOf("|") + 1,tmp.length);
  alert("${tr.Relationship_}" + vObject.csRelType);
  alert("${tr.Key_}" + vKey);
  alert("${tr.Value_}" + vValue);
}



function fnGetInfoShow(vObject, vObjectShow) {
  event.returnValue = false;                           
  event.dataTransfer.dropEffect = "copy";              
  if (vObject.value.length != "" ){
    var str1 = vObject.value;
    var str2 = event.dataTransfer.getData("Text");
	if (str2 != null){
      var s = str1.indexOf(str2,0);
      if (s < 0 ){
        vObject.value = vObject.value + "/" + event.dataTransfer.getData("Text");  
        vObjectShow.innerHTML = vObjectShow.innerHTML + "<br>" + vDecal1 + "<a href='#' onclick='fnDeleteItem(this, " + vObject.sourceIndex + ")'><IMG SRC='icons/icon22/FolderOut.gif' border=0>" + event.dataTransfer.getData("Text") + "</a>";  
      }
    }
  }else{
	if (event.dataTransfer.getData("Text") != null){
      vObject.value = event.dataTransfer.getData("Text");
      vObjectShow.innerHTML = vObjectShow.innerHTML + "<br>" + vDecal1 + "<a href='#' onclick='fnDeleteItem(this, " + vObject.sourceIndex + ")'><IMG SRC='icons/icon22/FolderOut.gif' border=0>" + event.dataTransfer.getData("Text") + "</a>";  
    }
  }
}


function fnGetInfoShow2(vObject, vObjectShow) {
  event.returnValue = false;                           
  event.dataTransfer.dropEffect = "copy";              
  if (vObject.value.length != "" ){
    var str1 = vObject.value;
    var str2 = event.dataTransfer.getData("Text");
	if (str2 != null){
      var s = str1.indexOf(str2,0);
      if (s < 0 ){
        vObject.value = vObject.value + "/" + event.dataTransfer.getData("Text");  
        vObjectShow.innerHTML = vObjectShow.innerHTML + "<br>" + vDecal2 + "<a href='#' onclick='fnDeleteItem(this, " + vObject.sourceIndex + ")'><IMG SRC='icons/icon22/FolderOut.gif' border=0>" + event.dataTransfer.getData("Text") + "</a>";  
      }
    }
  }else{
	if (event.dataTransfer.getData("Text") != null){
      vObject.value = event.dataTransfer.getData("Text");
      vObjectShow.innerHTML = vObjectShow.innerHTML + "<br>" + vDecal2 + "<a href='#' onclick='fnDeleteItem(this, " + vObject.sourceIndex + ")'><IMG SRC='icons/icon22/FolderOut.gif' border=0>" + event.dataTransfer.getData("Text") + "</a>";  
    }
  }

}


/* ----------------------------------------------
    fnCancelDefault Cancels the default action in ondragenter and ondragover so that the copy cursor is displayed until the selection is dropped.
 ----------------------------------------------*/
function fnCancelDefault(event) {                                            
  event.returnValue = false;                  
  event.dataTransfer.dropEffect = "copy";  
}


/* ----------------------------------------------
    fnDeleteItem Delete the selection 
 ----------------------------------------------*/
function fnDeleteItem(vObject, vItem){

  var str1 = document.all[vItem].value;
  var str2 = vObject.innerText;
  var s = str1.indexOf(str2,0);
  if (s == 0 ){
  	len_str1 = str1.length;
	len_str2 = str2.length;
	if (len_str1  == len_str2 ){
		str3 = "";
	}else{
	    var str3 = str1.substr(str2.length + 1);
	}
    document.all[vItem].value = str3;
    //efface/remplace contenu
    var N_Obj = vObject.sourceIndex - 1;
	vObject.outerHTML = "";
    document.all[N_Obj].outerHTML = "";
  }
  if (s > 0 ){
      var str3 = str1.substr(0, s -1) + str1.substr(s+1 + str2.length -1);
      document.all[vItem].value = str3;
	  var N_Obj = vObject.sourceIndex - 1;
	  //efface contenu
      vObject.outerHTML = "";
	  document.all[N_Obj].outerHTML = "";
  }
  
}
