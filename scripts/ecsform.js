var xmlTextArea;
var indentSize;


// Ajout d'une occurence d'un champ r&eacute;p&eacute;titif
function getInputCell(buttonElt) {
  var curCell = getChildByTagName(buttonElt.parentNode.parentNode, "TD");
  return curCell;
}


// Ajout d'une occurence d'un bloc r&eacute;p&eacute;titif
function getBlockCell(buttonElt) {
   var curCell;
   var curTr = buttonElt.parentNode.parentNode;
   var nextTr = curTr.nextSibling;
   
   while((nextTr != null) && (nextTr.nodeType != 1) && (nextTr.nodeName != "TR")) {
     nextTr = nextTr.nextSibling;
   }
   
   if(nextTr != null) {
     curCell = getLastChildByTagName(nextTr, "TD");
   }
   return curCell;
}


// Duplique la premiere ligne du tableau
function cloneRow(cellElt) {
   var curTable = getChildByTagName(cellElt, "TABLE");
   var curTBody = getChildByTagName(curTable, "TBODY");
   var newNode = curTBody.cloneNode(true);
   curTable.appendChild(newNode);
}


// Supprime la derni&egrave;re DIV ins&eacute;r&eacute;e
function removeRow(cellElt) {
   var curTable = getChildByTagName(cellElt, "TABLE");
   var curTBody = getLastChildByTagName(curTable, "TBODY");
   
   // Interdiction de supprimer le premier bloc
   if(curTBody != getChildByTagName(curTable, "TBODY")) {
      curTable.removeChild(curTBody);
   }
    // On clone le premier bloc que on ajoute � la fin puis on supprime le premier bloc
    // But : Supprimer lorque il reste une seule ligne au tableau, la reinitialise
    else {
      cloneRow(cellElt);
      curTable.removeChild(curTBody);
   } 
   
   
   return true;
}


// Supprime la DIV concern&eacute;e
function remove(buttonElt) {debugger
   var curTBody = buttonElt.parentNode.parentNode.parentNode;
   var curTable = curTBody.parentNode;
   var LastTBody = getLastChildByTagName(curTable, "TBODY");
   var FirstTBody = getChildByTagName (curTable, "TBODY");
   // Interdiction de supprimer le premier bloc
   if(LastTBody != FirstTBody)
      curTable.removeChild(curTBody);
   
   return true;
}



// Affichage d'un bloc choice
function displayBlock(buttonElt, blockNumber) {debugger
  var curElt;
  var firstTr = buttonElt.parentNode.parentNode;
  var parent = firstTr.parentNode;
  var curTr = firstTr.nextSibling;
  
  // On r&eacute;cup&egrave;re la DIV ayant le bon num&eacute;ro
  while(curTr) {
    if((curTr.nodeType == 1) && (curTr.tagName == "TR")) {
      var curDiv;
      var curTd = getChildByTagName(curTr, "TD");
      if(curTd != null) {
        curDiv = getChildByTagName(curTd, "DIV");
      }
      
      if((curDiv != null) && (curDiv.getAttribute("choice") == blockNumber)) {
        parent.removeChild(firstTr);
        curDiv.style.display = "block";
        return;
      }
    }

    curTr = curTr.nextSibling;
  }
}

function parseFormElement(htmlElt, indent) {debugger
   var curElt = htmlElt.firstChild;
   var str = "";
   var newIndent = indent;
   var prefixe = "";
   var suffixe = "";
   var i;
   
   for(i=0 ; i < (indent * indentSize) ; i++) {prefixe += " ";}
   if(indentSize >= 0) {suffixe = "\n";}
   
   if(htmlElt.tagName == "INPUT") {  
      var vType=htmlElt.getAttribute("type")
      if ( (vType== "text") || (htmlElt.getAttribute("csXML")== "yes") ) { 
        str += prefixe;
        if(htmlElt.value) {
         str += "<" + htmlElt.getAttribute("name") + ">";
         str += htmlElt.value;
         str += "</" + htmlElt.getAttribute("name") + ">";
        } else {
         str += "<" + htmlElt.getAttribute("name") + "/>";
        }
        str += suffixe;
      } else if (( vType=="checkbox"||vType=="radio") && htmlElt.getAttribute("csCheck")) { 
        var vValue=htmlElt.checked==true?"yes":"no";
        str += prefixe;
        
        str += "<" + htmlElt.getAttribute("name") + ">";
        str += vValue
        str += "</" + htmlElt.getAttribute("name") + ">";
        
        str += suffixe;
      }
   } else if(htmlElt.tagName == "TEXTAREA") {  
      str += prefixe;
      str += "<" + htmlElt.getAttribute("name") + ">";
      str += htmlElt.innerText;
      str += "</" + htmlElt.getAttribute("name") + ">";
      str += suffixe;
   } 
   else if(htmlElt.tagName == "IMG" && htmlElt.getAttribute("csControl")) {  
      str += prefixe;
      str += "<" + htmlElt.getAttribute("name") + ">";
      str += htmlElt.src;
      str += "</" + htmlElt.getAttribute("name") + ">";
      str += suffixe;  
   }
   else if (htmlElt.tagName == 'SELECT' ) {
      str += prefixe;
      str += "<" + htmlElt.getAttribute("name") + ">";
			var strValue = '' ;
			for (var k = 0; k < htmlElt.options.length; k++){
          if (htmlElt.options[k].selected == true){
  					strValue += htmlElt.options[k].value;
          }
      }
      str += strValue;
      str += "</" + htmlElt.getAttribute("name") + ">";
      str += suffixe;  
	 }  
   else if((htmlElt.tagName == "TBODY") && (htmlElt.getAttribute("id")) && (!htmlElt.getAttribute("csGroup"))) {
      newIndent++;
      str += prefixe;
      if (htmlElt.getAttribute("csRecord")== "yes") {
        str +='<record ';
        if (htmlElt.getAttribute("csUKValue"))
          str+='UniqueKeyValue="' + htmlElt.getAttribute("csUKValue")+ '"';; 
        str +='>\n';
      }
      else
        str +="<" +htmlElt.getAttribute("id")+ ">";
      str += suffixe;

      if (htmlElt.getAttribute("csControl")== "xml:") {
        str +='[[[[[[';
        if (htmlElt.getAttribute("csRoot"))
          str += "<" + htmlElt.getAttribute("csRoot") + ">";     
      }
   }
   while(curElt) {
      if((curElt.nodeType == 1) && (curElt.style.display != "none")) {
        str += parseFormElement(curElt, newIndent);
      }
      curElt = curElt.nextSibling;
   }
   if((htmlElt.tagName == "TBODY") && (htmlElt.getAttribute("id")) && (!htmlElt.getAttribute("csGroup"))) {
      if (htmlElt.getAttribute("csControl")== "xml:") {
        if (htmlElt.getAttribute("csRoot"))
          str += "</" + htmlElt.getAttribute("csRoot") + ">";     
        str += ']]]]]]';
      }    
      str += prefixe;

      if (htmlElt.getAttribute("csRecord")== "yes")
        str +='</record>'; 
      else
        str += "</" + htmlElt.getAttribute("id") + ">";
      str += suffixe;
   }
   return str;
}


// Cr&eacute;ation d'un document XML &agrave; partir des &eacute;l&eacute;ments du formulaire
function parseForm(action) {
   var xmlString;
   var tabs = 0;
debugger
   if(indentSize == null) {indentSize = 0;}
   myForm = document.forms["submitForm"];
   xmlResult = myForm.elements["Data"];
   xmlString = parseFormElement(document.documentElement, tabs);
   xmlResult.value = xmlString;
   myForm.action = action;
   myForm.submit();
   
   return true;
}


function getRecEltByIdName(htmlElt, name) {
   var curElt = htmlElt.firstChild;
   var RetElt = null;

   if((htmlElt.tagName == "TBODY") && (htmlElt.getAttribute("id"))) { 
      if (htmlElt.getAttribute("id") == name)
        return htmlElt;
   }

   while(curElt) {
      RetElt = getRecEltByIdName(curElt, name);
      if (RetElt != null)
        break;
      curElt = curElt.nextSibling;
   }
   return  RetElt;
}


function clone(cellElt, name) {debugger
   var curTable = getChildByTagName(cellElt, "TABLE");
   var curTBody = getLastChildByTagName(curTable, "TBODY");
   var newNode = curTBody.cloneNode(true);
   var nCount = getRecCountByProp(curTBody, name);
   setRecCountByProp(newNode, name, nCount); 
   curTable.appendChild(newNode);
}


function getRecCountByProp(htmlElt, name) {
   var curElt = htmlElt.firstChild;
   var RetCount = null;

   if((htmlElt.tagName == "INPUT")) { 
      if (htmlElt.getAttribute(name)) {
        var sCount = htmlElt.value;
        var nCount = parseInt(sCount);
        var nAdd = parseInt(htmlElt.getAttribute(name));
        return nCount+nAdd;
      }
   }

   while(curElt) {
      RetCount = getRecCountByProp(curElt, name);
      if (RetCount != null)
        break;
      curElt = curElt.nextSibling;
   }
   return  RetCount;
}


function setRecCountByProp(htmlElt, name, nCount) {
   var curElt = htmlElt.firstChild;
   var RetElt = null;

   if((htmlElt.tagName == "INPUT") && (htmlElt.getAttribute(name))) { 
      htmlElt.value=nCount
      return htmlElt;
   }

   while(curElt) {
      RetElt = setRecCountByProp(curElt, name, nCount);
      if (RetElt != null)
        break;
      curElt = curElt.nextSibling;
   }
   return  RetElt;
}

function DebugNode(htmlElt) {
   var curElt = htmlElt.firstChild;

   if((htmlElt.tagName == "TBODY") && (htmlElt.getAttribute("id"))) { 
      alert ("TBODY " + htmlElt.getAttribute("id"));
   }
   if((htmlElt.tagName == "INPUT")&& ((htmlElt.getAttribute("type")== "text"))) {
      alert ("INPUT " + htmlElt.name);
   }

   while(curElt) {
      DebugNode(curElt);
      curElt = curElt.nextSibling;
   }
}

// Retourne le premier &eacute;l&eacute;ment fils de nom name
function getChildByTagName(elt, name) {
   var curChild = elt.firstChild;
  
   while(curChild) {
      if(curChild.nodeType == 1) {
         if(curChild.tagName == name) {return curChild;}
      }
      curChild = curChild.nextSibling;
   }
   
   return null;
}


// Retourne le dernier &eacute;l&eacute;ment fils de nom name
function getLastChildByTagName(elt, name) {
   var curChild = elt.lastChild;
  
   while(curChild) {
      if(curChild.nodeType == 1) {
         if(curChild.tagName == name) {return curChild;}
      }
      curChild = curChild.previousSibling;
   }
   
   return null;
}
