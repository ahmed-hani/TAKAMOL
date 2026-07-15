
var selcell=null;
var curobject;
var newobj=0;
var range;
var prewindow;


/*
 * Shows the applied Properties for the selected type.
 *
*/
function applprop(type){
	var prop=document.forms.properties.elements

	switch (type){
 		case ("text"):
		case ("password"):
		case ("file"):
		case ("hidden"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="none";
			 document.all.row3.style.display="block";
			 document.all.row4.style.display="block";
//#			 document.all.row5.style.display="block";
//#			 document.all.row6.style.display="block";
//#			 document.all.row7.style.display="block";
			 document.all.row8.style.display="block";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="block";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="none";
			 document.all.row13.style.display="block";
			 break;
			 		 
		case ("textarea"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="none";
			 document.all.row3.style.display="block";
			 document.all.row4.style.display="block";
//#			 document.all.row5.style.display="block";
//#			 document.all.row6.style.display="block";
//#			 document.all.row7.style.display="block";
			 document.all.row8.style.display="block";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="block";
			 document.all.row11.style.display="block";
			 document.all.row12.style.display="none";
			 document.all.row13.style.display="block";
			 break;
		
		case ("select-one"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="block";
			 document.all.row3.style.display="block";
			 document.all.row4.style.display="block";
//#			 document.all.row5.style.display="block";
//#			 document.all.row6.style.display="block";
//#			 document.all.row7.style.display="block";
			 document.all.row8.style.display="block";
			 document.all.row9.style.display="block";
			 document.all.row10.style.display="block";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="none";
			 document.all.row13.style.display="block";
			 break;
			
		case ("checkbox"):
		
		case ("radio"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="none";
			 document.all.row3.style.display="block";
			 document.all.row4.style.display="block";
//#			 document.all.row5.style.display="block";
//#			 document.all.row6.style.display="block";
//#			 document.all.row7.style.display="block";
			 document.all.row8.style.display="block";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="none";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="none";
			 document.all.row13.style.display="block";
			 break;		
			
		case ("output"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="none";
			 document.all.row3.style.display="block";
			 document.all.row4.style.display="block";
//#			 document.all.row5.style.display="block";
//#			 document.all.row6.style.display="block";
//#			 document.all.row7.style.display="none";
			 document.all.row8.style.display="none";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="none";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="block";
			 document.all.row13.style.display="none";
			 break;
			 
		case ("label"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="block";
			 document.all.row3.style.display="none";
			 document.all.row4.style.display="none";
//#			 document.all.row5.style.display="none";
//#			 document.all.row6.style.display="none";
//#			 document.all.row7.style.display="none";
			 document.all.row8.style.display="none";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="none";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="block";
			 document.all.row13.style.display="none";
			 break;
			 		 			 
		case ("button"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="block";
			 document.all.row3.style.display="none";
			 document.all.row4.style.display="none";
//#			 document.all.row5.style.display="none";
//#			 document.all.row6.style.display="none";
//#			 document.all.row7.style.display="none";
			 document.all.row8.style.display="none";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="none";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="none";
			 document.all.row13.style.display="block";
			 break;

		case ("wordpro"):
			 document.all.row1.style.display="block";
			 document.all.row2.style.display="none";
			 document.all.row3.style.display="none";
			 document.all.row4.style.display="none";
//#			 document.all.row5.style.display="none";
//#			 document.all.row6.style.display="none";
//#			 document.all.row7.style.display="none";
			 document.all.row8.style.display="none";
			 document.all.row9.style.display="none";
			 document.all.row10.style.display="none";
			 document.all.row11.style.display="none";
			 document.all.row12.style.display="none";
			 document.all.row13.style.display="block";
			 break;
		}
}



/*
 * Open a pop up Window Where the user can right his own definition for given property
 *
*/
function Opendefine(button){
var define=document.forms.properties.elements.definepar
 
	define.definesource = button.name;
	define.definetxt = button.definetxt;
	define.definelb = button.definelb;
	define.definetitle = button.definetitle;
	window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/define",window.self, "dialogWidth: 390px; dialogHeight: 520px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}


function Opendefineevent(){
	window.showModalDialog("ShowPage?UseFM=YES&Template=DesignConsole/defineevent",window.self, "dialogWidth: 390px; dialogHeight: 520px; edge: raised; status: no; unadorned: yes; help:no; center: yes");
}


/*
 * same as the getactiveelement function of the menubar.js or the tablearea.js
*/
function getactiveelement(){
	var sel = prewindow.document.selection;
	var rng = sel.createRange();
	
	if (sel.type!="Control"){
		rng.expand("character");
		el = rng.parentElement();
	}else{
		el=rng.item(0);
	}
	 return el;
}



/*
 * load saved information form the table to this form
*/
function retrieve(){

	//HCL 
	retrieveFieldName();

	prewindow=window.dialogArguments.parent[1];
	cellpointer=prewindow.parent[0].document.all.tempcell;
	var prop=document.forms.properties.elements;
 
	var sel = prewindow.document.selection;
	range = sel.createRange();	

	if (cellpointer.cellstart==null || cellpointer.cellfinish==null){
		curobject=getactiveelement();
		if(curobject.tagName=="TABLE"){
			window.close();
		    return;
	    }
	} else {	
		selcell=cellpointer.cellstart;
		curobject=selcell.children(0);
	}

	if (curobject==undefined || curobject==null){
	if (selcell.innerHTML == ""){
		newobj=1;
	} else {
		prop.Type.value="label";
		//prop.value1.value=selcell.innerHTML;
		prop.csFieldName.value=selcell.innerHTML;
		applprop(prop.Type.value);
		return;
		}
	}else if (curobject.tagName=="TABLE"){
			newobj=1;
		}

	// gives the new element a  unique ID
	if (newobj==1){
		for (i=0;;i++){
			idstr="Object_"+i;
			if(prewindow.document.all[idstr]==undefined) { break; }
		}  
		prop.objectid.value=idstr;		
		applprop(prop.Type.value);
	    return;
	}
	
	taglbl1=curobject.tagName;
	prop.objectid.value=curobject.id;
	prop.defcss.definetxt=curobject.style.cssText;

	switch (taglbl1){
		case ("SELECT"):
			//? prop.csFieldName.value=curobject.options(0).text;
			//prop.value1.value=curobject.options(0).text;
			prop.csFieldName.value=curobject.csFieldName;
			prop.csType.value=curobject.csType;
//#	  	  prop.informat.value=curobject.inFormat;
//#		  prop.outdefault.value=curobject.outDefault;
//#		  prop.outformat.value=curobject.outFormat;
//		  prop.csMandatory.checked=curobject.csMandatory;
			if( curobject.csMandatory == "true"){ prop.csMandatory.options(0).selected = true;}
			if( curobject.csMandatory == "false" ){ prop.csMandatory.options(1).selected = true;}

			prop.sttype.value=curobject.lstType;
			prop.stquery.definetxt=curobject.lstQuery;
			prop.size1.value=curobject.size;
			prop.Type.value="select-one";
			prop.csControl.value=curobject.csControl;
			break; 			 
			 
		case ("INPUT"):
			prop.csFieldName.value=curobject.csFieldName;
			prop.csType.value=curobject.csType;
//#	  	   prop.informat.value=curobject.inFormat;
//#		   prop.outdefault.value=curobject.outDefault;
//			prop.csMandatory.checked=curobject.csMandatory;
			if( curobject.csMandatory == "true"){ prop.csMandatory.options(0).selected = true;}
			if( curobject.csMandatory == "false" ){ prop.csMandatory.options(1).selected = true;}
//#				 prop.outformat.value=curobject.outFormat;

//# HCL 30-11-2001 
			if( curobject.csCopy == "yes"){ prop.csCopy.options(0).selected = true;}
			if( curobject.csCopy == "no" ){ prop.csCopy.options(1).selected = true;}
			if( curobject.csCopy == "ifEmpty" ){ prop.csCopy.options(2).selected = true;}
			if( curobject.csCopy == "ifNotEmpty" ){ prop.csCopy.options(3).selected = true;}
			if( curobject.csPaste == "yes"){ prop.csPaste.options(0).selected = true;}
			if( curobject.csPaste == "no" ){ prop.csPaste.options(1).selected = true;}
			if( curobject.csPaste == "ifEmpty" ){ prop.csPaste.options(2).selected = true;}
			if( curobject.csPaste == "ifNotEmpty" ){ prop.csPaste.options(3).selected = true;}
			if( curobject.csPaste == "add" ){ prop.csPaste.options(4).selected = true;}
			prop.csControl.value=curobject.csControl;

			prop.Type.value=curobject.type;
				 
			switch(prop.Type.value){
				case ("text"):
       				//HCL prop.value1.value=curobject.value;
			 		prop.size1.value=curobject.size;
					prop.csFieldName.value=curobject.csFieldName;
					break;
				case ("password"):
       				//HCL prop.value1.value=curobject.value;
			 		prop.size1.value=curobject.size;
					prop.csFieldName.value=curobject.csFieldName;
					break;
				case ("file"):
				case ("hidden"):
					//HCL prop.value1.value=curobject.value;
			 		prop.size1.value=curobject.size;
					prop.csFieldName.value=curobject.csFieldName;
					break;
				case ("checkbox"):
				case ("radio"):
	 				//HCL prop.value1.value=curobject.checked;
					break; 
			} 
			break;
		case ("TEXTAREA"):
			//HCL prop.value1.value=curobject.value;
			prop.csFieldName.value=curobject.csFieldName;
			prop.csType.value=curobject.csType;
//#	  	   prop.informat.value=curobject.inFormat;
//#			   prop.outdefault.value=curobject.outDefault;
//prop.csMandatory.checked=curobject.csMandatory;
			if( curobject.csMandatory == "true"){ prop.csMandatory.options(0).selected = true;}
			if( curobject.csMandatory == "false" ){ prop.csMandatory.options(1).selected = true;}
//#				 prop.outformat.value=curobject.outFormat;
			prop.Type.value="textarea";
			prop.size1.value=curobject.size;
			prop.rows1.value=curobject.rows;
			prop.csControl.value=curobject.csControl;
			break;

		case ("BUTTON"):
			//HCL prop.value1.value=curobject.value;
			prop.Type.value="button";
			break;

		case ("H1"):
		case ("H2"):
		case ("H3"):
		case ("H4"):
		case ("H5"):
		case ("H6"):
		case ("LABEL"):
			prop.tagstyle.value=curobject.tagName;
			if (curobject.csFieldName==undefined){
				prop.Type.value="label";
			 	//HCL prop.value1.value=curobject.innerHTML;
			}else {
				prop.Type.value="output";
			 	prop.csFieldName.value=curobject.csFieldName;
			 	prop.csType.value=curobject.csType;
//#	  	 		 prop.outdefault.value=curobject.outDefault;
//#			 	 prop.outformat.value=curobject.outFormat;
			 	 //prop.csMandatory.checked=curobject.csMandatory;
				if( curobject.csMandatory == "true"){ prop.csMandatory.options(0).selected = true;}
				if( curobject.csMandatory == "false" ){ prop.csMandatory.options(1).selected = true;}
				//HCL prop.value1.value=curobject.innerHTML;
			 }
			 break;

		case ("DIV"):
			if (curobject.type=="wordpro") {
				prop.Type.value="wordpro";
			}else{ newobj=1;}
			break;			 		 

		default:
			newobj=1;
			break;
	}

	if (newobj==1){
		for (i=0;;i++){
			idstr="Object_"+i;
			if ( prewindow.document.all[idstr]==undefined ){ break; }
		}  
		prop.objectid.value=idstr;		
		applprop(prop.Type.value);
	    return;
	}
			 
	conf=prop;
	combolength=document.forms.properties.elements.eventselection.length;
	// loads the code of each event module
	for (i=0;i<combolength;i++){
		eventname=document.forms.properties.elements.eventselection.item(i).value;
		if (curobject[eventname]!=undefined){   
			str2=curobject[eventname];
			if (str2.length==0)  /// the Object is not a String
			{ 	 var str = new String(curobject[eventname]);
			     len=str.length;
			     conf.eventspecifications[eventname]=str.substring(23,len-2);
			} else {
				conf.eventspecifications[eventname]=curobject[eventname];
			}
		}
					 
	}
	applprop(prop.Type.value); //Change the display according to saved attributes
}


//HCL 18/10/2001	
function gettdelement(){
	vSrc=getactiveelement();
	while (vSrc!=null && vSrc.tagName!="TD"){
		vSrc = vSrc.parentElement;
	}
	return vSrc;
}

//HCL 18/10/2001	
function retrieveFieldName() {   
	prewindow = window.dialogArguments;
	cellpointer = prewindow.parent[0].document.all.tempcell;
	if ( cellpointer.cellstart == null || cellpointer.cellfinish == null){
		selcell = gettdelement();
		if ( selcell == null) {
			window.close()
			return;
		}
	} else {selcell = cellpointer.cellstart; }
	curtable = selcell.parentElement.parentElement.parentElement;
	var frm = document.forms.properties.elements;
	if (curtable.csDataBase != undefined) {frm.csDataBase.value = curtable.csDataBase; }
	if (curtable.csTableName != undefined) {frm.csTableName.value = curtable.csTableName; }
}



/*
 * save or creates the object into the design mode;
*/
function save()
{

var prop=document.forms.properties.elements
var idsave=prop.objectid.value;

prewindow.parent[0].document.all.undoactivate.click();
draw(prop.Type.value,prop.objectid.value);
tmpobject.style.cssText=prop.defcss.definetxt;
Type=prop.Type.value;

//HCL 12-09-2001 11H ok 
for (i = 0 ; i < prop.Type.options.length ; i++ ){
	if(prop.Type.options(i).selected == true){ tmpobject.Type = prop.Type.options(i).value;}
}

//# HCL 30-11-2001
if( prop.csCopy.options(0).selected == true){ tmpobject.csCopy = "yes"; }
if( prop.csCopy.options(1).selected == true ){ tmpobject.csCopy = "no";}
if( prop.csCopy.options(2).selected == true ){ tmpobject.csCopy = "ifEmpty";}
if( prop.csCopy.options(3).selected == true ){ tmpobject.csCopy = "ifNotEmpty";}
if( prop.csPaste.options(0).selected == true ){ tmpobject.csPaste = "yes";}
if( prop.csPaste.options(1).selected == true ){ tmpobject.csPaste = "no";}
if( prop.csPaste.options(2).selected == true ){ tmpobject.csPaste = "ifEmpty";}
if( prop.csPaste.options(3).selected == true ){ tmpobject.csPaste = "ifNotEmpty";}
if( prop.csPaste.options(4).selected == true ){ tmpobject.csPaste = "add";}
			
switch (Type){
	case ("text"):
		tmpobject.csFieldName=prop.csFieldName.value;
		tmpobject.csType=prop.csType.value;
//#	  	tmpobject.inFormat=prop.informat.value;
//#		tmpobject.outDefault=prop.outdefault.value;
//#		tmpobject.outFormat=prop.outformat.value;
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
		if (prop.size1.value==""){prop.size1.value=6;}
		tmpobject.size=prop.size1.value;
		//tmpobject.Type=prop.Type.value;
		tmpobject.value =  "${record." + prop.csFieldName.value + "}" ; //HCL
		
		tmpobject.csControl=prop.csControl.value;
      	break;

	case ("password"):
		tmpobject.csFieldName=prop.csFieldName.value;
		tmpobject.csType=prop.csType.value;
		// tmpobject.csMandatory=prop.csMandatory.checked;
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
		if (prop.size1.value==""){ prop.size1.value=6;}
		tmpobject.size=prop.size1.value;
		//tmpobject.Type=prop.Type.value;
		tmpobject.value = "${record." + prop.csFieldName.value + "}" ; //HCL
		tmpobject.csControl=prop.csControl.value;
      	break;
			 
	case ("file"):
			 
	case ("hidden"):
	//HCL tmpobject.value=prop.value1.value;
		tmpobject.csFieldName=prop.csFieldName.value
		tmpobject.csType=prop.csType.value
//#	  	tmpobject.inFormat=prop.informat.value
//#		tmpobject.outDefault=prop.outdefault.value
//#		tmpobject.outFormat=prop.outformat.value
		// tmpobject.csMandatory=prop.csMandatory.checked
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
		if (prop.size1.value=="")
			prop.size1.value=6;
		tmpobject.size=prop.size1.value;
		//tmpobject.Type=prop.Type.value;
		tmpobject.value = "${record." + prop.csFieldName.value + "}" ; //HCL
		tmpobject.csControl=prop.csControl.value;
		break;
						
	case ("button"):
		 //HCL tmpobject.value=prop.value1.value;
		 break;
				
	case ("label"):
		 //HCL tmpobject.innerHTML=prop.value1.value;
		 break;
		
	case ("output"):
		tmpobject.innerHTML="${"+prop.csFieldName.value+"}";
		tmpobject.csFieldName=prop.csFieldName.value
		tmpobject.csType=prop.csType.value
//#	  	tmpobject.outDefault=prop.outdefault.value
//#		tmpobject.outFormat=prop.outformat.value
		// tmpobject.csMandatory=prop.csMandatory.checked
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
		break;
						 
	case ("textarea"):
		//HCL tmpobject.value=prop.value1.value;
		tmpobject.value = "${record." + prop.csFieldName.value + "}" ; //HCL
			 
		tmpobject.csFieldName=prop.csFieldName.value
		tmpobject.csType=prop.csType.value
//#	  	tmpobject.inFormat=prop.informat.value
//#		tmpobject.outDefault=prop.outdefault.value
//#		tmpobject.outFormat=prop.outformat.value
		//tmpobject.csMandatory=prop.csMandatory.checked
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
		if (prop.size1.value=="")
			prop.size1.value=6;
		tmpobject.size=prop.size1.value;
		if (prop.rows1.value=="")
			prop.rows1.value=1;
		tmpobject.rows=prop.rows1.value;
		tmpobject.csControl=prop.csControl.value;
		break;
				 
	case ("select-one"):
		var oOption = document.createElement("OPTION");
        //HCL oOption.text=prop.value1.value;
        //HCL oOption.value=prop.value1.value;
//HCL reste à définir les valeurs
        tmpobject.add(oOption);
		tmpobject.csFieldName=prop.csFieldName.value;
		tmpobject.csType=prop.csType.value;
//#	  	tmpobject.inFormat=prop.informat.value;
//#		tmpobject.outDefault=prop.outdefault.value;
//#		tmpobject.outFormat=prop.outformat.value;
		//tmpobject.csMandatory=prop.csMandatory.checked;
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
		tmpobject.lstType=prop.sttype.value;
		tmpobject.lstQuery=prop.stquery.definetxt;
		if (prop.size1.value=="")
		prop.size1.value=6;
		tmpobject.size=prop.size1.value;
        break; 			 
	case ("checkbox"):
				
	case ("radio"):
		//HCL tmpobject.checked=prop.value1.value;
		tmpobject.csFieldName=prop.csFieldName.value
		tmpobject.csType=prop.csType.value
//#	  	tmpobject.inFormat=prop.informat.value
//#		tmpobject.outDefault=prop.outdefault.value
		//tmpobject.csMandatory=prop.csMandatory.checked
		if(prop.csMandatory.options(0).selected == true){ tmpobject.csMandatory = true;}
		if(prop.csMandatory.options(1).selected == true){ tmpobject.csMandatory = false;}
//#		tmpobject.outFormat=prop.outformat.value
		tmpobject.csControl=prop.csControl.value;
        break; 
	}

// below is done the writing back of the element on the document itself

	if (newobj==1)	{
		if (cellpointer.cellstart==null || cellpointer.cellfinish==null){ 
			range.pasteHTML(tmpobject.outerHTML);
		}else{
			selcell.innerHTML = tmpobject.outerHTML;
		}
	}else{
		curobject.outerHTML = tmpobject.outerHTML;
	}
	window.close();
}


function cancel()
{
  window.close();
  range.select();
}



/*
 * Creates the new object and attach to it the EVENT routines
 * this function is called by save and help in creating the object but 
 * without setting all of it attributes									
*/
function draw(type,objectid)
{
var prop=document.forms.properties.elements
///////////// here it is constructed the event routines and put in a string called eventstr/////
var eventstr="";

	conf=document.forms.properties.elements;
	combolength=document.forms.properties.elements.eventselection.length;
	for(i=0;i<combolength;i++) {
		eventname=document.forms.properties.elements.eventselection.item(i).value;
		if (conf.eventspecifications[eventname]!=undefined) {
			temp=conf.eventspecifications[eventname].split("\""); /// Code done to replace " with '
			eventcode="";
			if (temp.length==0)
				eventcode=conf.eventspecifications[eventname];
			else{
				eventcode=temp[0];
				for (j=1;j<temp.length;j++)
			 		if (j==temp.length)
						eventcode=eventcode + temp[j];
					else
						eventcode=eventcode + "'" + temp[j];
			}			 
			eventstr=eventstr + " " + eventname + "=\"" + eventcode + "\"";
		}
	}
 ////////////// end of constructing the event routines/////////

switch (type){
	case ('text'):
	case ('checkbox'):
	case ("radio"):
	case('file'):
	case ('password'):
	case ('hidden'):
//HCL		str="<input type='" + type + "' id='"+ objectid + "' " + eventstr + ">";
		str="<input type='" + type + "' id='"+ objectid + "' " + eventstr + "  csCopy='yes' csPaste='yes' csControl='' >";
		break;
	case ('select-one'):
 		str="<select id='"+ objectid + "'"+ "'" + eventstr + " ></select>";
		break;
	case('textarea'):
		str="<textarea id='"+ objectid + "'"+ "'" + eventstr + "  csCopy='yes' csPaste='yes' csControl='' ></textarea>"
		break;
	case ('button'):
		str="<button id='" + objectid + "'" + eventstr + "></button>";
		break;
	case('label'):
		str="<" + prop.tagstyle.value + " id='" + objectid + "'> </" + prop.tagstyle.value + ">"
		break;
	case('output'):
		str="<" + prop.tagstyle.value +" id='" + objectid + "'" + eventstr + ">{" + prop.csFieldName.value + "}</" + prop.tagstyle.value + ">"  
		break;
	case('wordpro'):
		str="<DIV " + " id='" + objectid + "' " + eventstr + " type='wordpro' Contenteditable='false'ALIGN='center'></DIV>"
		str1="<DIV CONTENTEDITABLE='false'>"
		str1= str1 +	"<img border=1 style='border-color:#c6c3c6' src='./img/bold.gif' alt='Bold' onclick=\"document.execCommand('Bold');\" onmouseout='changestyleout(this)' onmouseover='changestyle(this)' onmousedown='changestyleclick(this)' onmouseup='changestyle(this)'>"
		str1= str1 + "<img border=1 style='border-color:#c6c3c6' src='./img/italic.gif' alt='Italic' onclick=\"document.execCommand('Italic');\" onmouseout='changestyleout(this)' onmouseover='changestyle(this)' onmousedown='changestyleclick(this)' onmouseup='changestyle(this)'>"
		str1= str1 + "<img border=1 style='border-color:#c6c3c6' src='./img/underline.gif' alt='Underline' onclick=\"document.execCommand('Underline');\" onmouseout='changestyleout(this)' onmouseover='changestyle(this)' onmousedown='changestyleclick(this)' onmouseup='changestyle(this)'>"
		str1= str1 + "</DIV>"
		str1= str1 + "<DIV CONTENTEDITABLE='false' ALIGN=left STYLE='height:100%;width:100%;background-color:white; font-face:Arial; padding:3; border:inset; overflow=auto;'  csCopy='yes' csPaste='yes' >"
		str1= str1 + "</DIV>"
		break;
	}
	
	tmpobject=document.createElement(str);
	if(type=="wordpro")	{
		tmpobject.innerHTML=str1;
	}
}



/*
 * pushes the OK button when the user presses the Enter key of the keyboard
*/
function validateaction1(){
	if (window.event.keyCode==13)
		if (window.event.srcElement!="undefined")
	  		document.all.ok.click();
}

