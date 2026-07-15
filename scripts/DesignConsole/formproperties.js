/*
<!-- Version : $Revision$ -->
*/

var prewindow;

function retrieve(){
    prewindow = window.dialogArguments;
    var vDoc = prewindow.parent[1].document;
    //var form1 = prewindow.parent[1].document.getElementById('work');
    var form1 = prewindow.parent[1].document.forms.work;
    var curform = document.forms.formproperties.elements;
    if (form1 == undefined ){
        return;
    } 
//esV3    	curform.FileName.value = form1.FileName
//esV3    	curform.FormTitle.value = form1.FormTitle
//        curform.FormTitle.value = vDoc.title;
//esV3    	curform.csslink.value = prewindow.parent[1].document.all.csslink.href;
//esV3    	curform["Description"].value = form1["Description"];
    vFileName = document.getElementById("FileName");
    vdescription = document.getElementById("Description");
    vFormTitle = document.getElementById("FormTitle");
    vFileName.value = prewindow.parent.frames(0).document.forms["saveModel"].ParamSeq.value ;
    vdescription.value  = prewindow.parent.frames(0).document.forms["saveModel"].Description.value ;
    vFormTitle.value = vDoc.title;
}


function save(){
    var vDoc = prewindow.parent[1].document;
    var form1 = prewindow.parent[1].document.forms[0];
    var curform = document.forms.formproperties.elements;

	if (form1 == undefined ){
      return;
    } //HCL
	form1.empty = 0;
	form1.FileName = curform.FileName.value;
	form1.FormTitle = curform.FormTitle.value;
	prewindow.parent[1].document.title = form1.FormTitle;
 
/* esV3    if (prewindow.parent[1].document.all.csslink != "undefined" ) {
    	prewindow.parent[1].document.all.csslink.href = curform.csslink.value;
    }else{
    	prewindow.parent[1].document.all.csslink.setAttribute("href",curform.csslink.value);
    }*/
	vFileName = document.getElementById("FileName");
	vFormTitle = document.getElementById("FormTitle");
	vdescription = document.getElementById("Description");

//esV3	prewindow.parent.frames(0).document.forms["saveModel"].UserCode.value = curform.UserName.value ;
   	vDoc.title = vFormTitle.value;
	prewindow.parent.frames(0).document.forms["saveModel"].ParamSeq.value = vFileName.value ;
	prewindow.parent.frames(0).document.forms["saveModel"].Description.value = vdescription.value ;
	window.close();
}


function cancel(){
	window.close();
}


function validateaction1(){
	if (window.event.keyCode == 13){
	   if (window.event.srcElement != "undefined"){
		  	save();
            //esV3 document.all.ok.click();
		}
	}
}
