var defaultEmptyOK = false

function doMouseOver()
{
  var vElem;

  vElem = GetElement(window.event.srcElement);
  if (vElem != null)
  {
    window.status = vElem.document.body.cs_docType + '-focus'; 
  	if (vElem.cs_dhtml == 'disp') vElem.bgColor='#F2DACE';
    if (vElem.cs_dhtml == 'buttonCell') vElem.className='outset';
    if (vElem.className == 'dim') makeVisible(vElem,0);
    if (vElem.className == 'vibrate') {
      init(vElem);
      rattleImage();
    }
  }
}

function doMouseOut()
{
  var vElem;
  vElem = GetElement(window.event.srcElement);
  if (vElem != null)
  {
    if (vElem.cs_dhtml == 'disp') vElem.bgColor='';
    if (vElem.cs_dhtml == 'buttonCell') vElem.className='AllBorders';
    if (vElem.className == 'dim') makeVisible(vElem,1);
    if (vElem.className == 'vibrate') stopRattle(vElem);
  }
}

function doMouseDown()
{
  var vElem;                                                      
  var vTmp = '';
  var vName = '';                
  var vPos = 0;
         
  vElem = GetElement(window.event.srcElement);
  if (vElem != null)
  {
    if (vElem.cs_action != undefined)
    {
      if ((vElem.cs_action != undefined) && (vElem.cs_action.substr(0,1) == '@')) {
        vName = vElem.cs_action.substr(1); 
		document.forms[0].Action.value =  document.all[vName].value;}
	  else                                                      
        document.forms[0].Action.value = vElem.cs_action;
        
      if ((vElem.cs_params != undefined) && (vElem.cs_params.substr(0,1) == '@')) {
        vName = vElem.cs_params.substr(1);
		vPos = vName.indexOf('.value');        
        if (vPos != -1) {
          vName = vName.substr(0, vPos); 
		  document.forms[0].params.value =  document.all[vName].value}
        else {		              
		  document.forms[0].params.value =  document.all[vName].cs_params;}
        }
      else
        document.forms[0].params.value = vElem.cs_params;

      document.forms[0].FieldID.value = vElem.id;
      document.forms[0].FieldValue.value = vElem.value;
      document.forms[0].Text.value = vElem.innerText;
    }
    if (vElem.cs_dhtml == 'disp') vElem.bgColor='#006699';
    if (vElem.cs_dhtml == 'buttonCell') vElem.className='inset';
  }                                  
}

function doMouseUp()
{
  var vDoc
  var vElem;
  vElem = GetElement(window.event.srcElement);
  if (vElem != null  && document.body.cs_mode != undefined)
  {
    if (vElem.cs_dhtml == 'disp') vElem.bgColor='#F2DACE';     
    if (vElem.cs_dhtml == 'buttonCell') vElem.className='outset';

    if (vElem.cs_action == 'showOpers') showOpers();
    if (vElem.cs_action == 'switchOpers') switchOpers();
    if (vElem.cs_action == 'selectAll') selectAll();
  	if (vElem.cs_action == 'unselectAll') unselectAll();
	
	if (document.body.cs_mode != 'direct' && vElem.cs_actionType != 'local') {
	  if (vElem.cs_target == undefined) {
        document.forms[0].TargetName.value = document.forms[0].target;    
      	document.forms[0].submit();}
	  else {
	    vDoc = getTargetDoc(vElem.cs_target); 

    	vDoc.forms[0].Action.value 	   = document.forms[0].Action.value;
        vDoc.forms[0].params.value     = document.forms[0].params.value;

        vDoc.forms[0].FieldID.value    = document.forms[0].FieldID.value;
    	vDoc.forms[0].FieldValue.value = document.forms[0].FieldValue.value;
    	vDoc.forms[0].Text.value 	   = document.forms[0].Text.value;
        vDoc.forms[0].TargetName.value = document.forms[0].target; 
	    vDoc.forms[0].submit();
	  }
	}
  }
}

function doKeyUp() {
    var elt = null;
    var ci = 0;
    var ri = 0;
    var nbr = 0;
    var eltTBody;
    if ((event.keyCode == 38) || (event.keyCode == 40)) {
      elt = event.srcElement;
      if (elt.tagName == 'INPUT') {
        var eltTD = elt.parentElement;
        if (eltTD.tagName == "TD") {
          ci = eltTD.cellIndex;
          var eltTR = eltTD.parentElement;
          if (eltTR.tagName == "TR") {
            ri = eltTR.sectionRowIndex;
            eltTBody = eltTR.parentElement;
            nbr = eltTBody.children.length;
            if ((event.keyCode == 40) && (ri < (nbr - 1))) {ri += 1;}
            if ((event.keyCode == 38) && (ri > 0)) {ri -= 1;}
            eltTBody.children[ri].children[ci].children[0].select();            
          }
        }
      }
    }
}

function doFieldChange()
{
  if (this.csFieldName != undefined) {
    this.csChanged = true;
  }
}

function doKeyPress()
{
  var elt;
  
  elt = event.srcElement;
  if (elt.csFieldName != undefined && elt.tagName == 'DIV') {
    elt.csChanged = true;
  }
}


function fAdmIconSel(vTemplate)
{
  var vURL = '';
	if (window.event.srcElement.name!="logo" && window.event.srcElement.name != null)
	{
    vURL = 'GetRecords?Template=' + vTemplate + '&MenuName=' + window.event.srcElement.name;
		window.open(vURL, 'sub');
		for (var i=0; i<document.images.length;i++)
		{
			if (document.images[i].name!="logo")
			{
				document.images[i].filters.alpha.opacity=30;
				document.images[i].Selected=0;
			}
		}
		window.event.srcElement.filters.alpha.opacity=100;
		window.event.srcElement.Selected=1;
	}
}

function makeVisible(cur,which)
{
	if (which==0)
		cur.filters.alpha.opacity=100;
	else
	{
		if (cur.Selected!=1)
			cur.filters.alpha.opacity=30;
	}	
}

var rector=3;
var stopit=0;
var a=1;

function init(which)
{
	stopit=0;
	shake=which;
	shake.style.left=0;
	shake.style.top=0;
}

function rattleImage()
{
	if ((!document.all&&!document.getElementById)||stopit==1)
	return
	if (a==1) {
		shake.style.top=parseInt(shake.style.top)+rector;
	}	else if (a==2) {
		shake.style.left=parseInt(shake.style.left)+rector;
	}	else if (a==3) {
		shake.style.top=parseInt(shake.style.top)-rector;
	}	else {
		shake.style.left=parseInt(shake.style.left)-rector;
	}
	if (a<4) { a++; } else { a = 1;}
	setTimeout("rattleImage()",150);
}

function stopRattle(which)
{
	stopit=1;
	which.style.left=0;
	which.style.top=0;
}


function GetElement(vSrc)
{
  var vElem;
  if ((vSrc.cs_dhtml != undefined) || (vSrc.cs_action != undefined)) vElem = vSrc
  else 
  {
    if ((vSrc.parentElement != null) && ((vSrc.parentElement.cs_dhtml != undefined) || (vSrc.parentElement.cs_action != undefined))) 
	    vElem = vSrc.parentElement;
  }
  if ((vSrc.className == 'dim') || (vSrc.className == 'vibrate')) vElem = vSrc;
  return vElem;
}

function Enable()
{
  var vDoc ;
  var i = 0;
  var j = 0;
  for (i=0; i<document.parentElement.frames.length; i++)
  {
    vDoc = document.parentElement.frames[i].document;
    if (vDoc.body.id == 'DE')
    {
      for (j=0; j<vDoc.all.length; j++)
      {
        if ((vDoc.all[j].tagName = 'INPUT') && (vDoc.all[j].cs_FieldName != 'undefined') && (vDoc.all[j].cs_ReadOnly == 'undefined'))
        {vDoc.all[j].readOnly = False;}
      }
    }
  }
}

function disable()
{
  var vDoc;
  var i = 0;
  var j = 0;
  for (i=0; i<document.parentElement.frames.length; i++)
  {
    vDoc = document.parentElement.frames[i].document;
    if (vDoc.body.id == 'DE')
    {
      for (j=0; j<vDoc.all.length; j++)
      {
        if ((vDoc.all[j].tagName = 'INPUT') && (vDoc.all[j].cs_FieldName != 'undefined') && (vDoc.all[j].cs_ReadOnly == 'undefined'))
        {vDoc.all[j].readOnly = True;}
      }
    }
  }
}

function doChange(vObj)
{
  document.forms[0].params.value = vObj.cs_params;
  document.forms[0].FieldID.value = vObj.id;
  document.forms[0].FieldValue.value = vObj.value;
  document.forms[0].Action.value = vObj.cs_action;
}

function doChangeAndSubmit(vObj)
{
  document.forms[0].params.value = vObj.params;
  document.forms[0].FieldID.value = vObj.id;
  document.forms[0].FieldValue.value = vObj.value;
  document.forms[0].Action.value = 'FieldChange';
  document.forms[0].submit();
}

function doFocus()
{
	if ((window.parent.document.all[window.name] != null) && (document.body.cs_action == 'DrawBorder')) 
  	{
  		window.parent.document.all[window.name].style.border='2 solid #FF0000';
		document.forms[0].action = window.name + '-focus';
		document.forms[0].submit();  	
  	}                                    
    window.status = window.name + '-focus'; 
}

function doBlur()
{
  	if ((window.parent.document.all[window.name] != null) && (document.body.cs_action == 'DrawBorder')) 
  	{
  	window.parent.document.all[window.name].style.border='';
  	}
}

function showOpers()
{
  var i = 0;
  var j = 0;
  var vDoc;

  for (i=0;i<parent.frames.length;i++)
  {
    if (parent.frames[i].document.body.cs_docType == 'qbe')
    {
      vDoc = parent.frames[i].document;
      for (j=0;j<vDoc.all.length;j++)
      {
        if (vDoc.all[j].type == 'select-one')
	{
	  if (vDoc.all[j].style.display == 'none')
	  {vDoc.all[j].style.display = '';} else
	  {vDoc.all[j].style.display = 'none';}
	}
      }      
    }
  }
}

function switchOpers()
{
  var i = 0;
  var j = 0;
  var vDoc;

  for (i=0;i<parent.frames.length;i++)
  {
    if (parent.frames[i].document.body.cs_docType == 'qbe')
    {
      vDoc = parent.frames[i].document;
      for (j=0;j<vDoc.all.length;j++)
      {
        if (vDoc.all[j].type == 'select-one')
	{
	  if (vDoc.all[j].value == 'AND')
	  {vDoc.all[j].value = 'OR';} else
	  {vDoc.all[j].value = 'AND';}
	}
      }      
    }
  }
}

function selectAll()
{
  var i = 0;
  var j = 0;
  var vDoc;
   
  for (i=0;i<parent.frames.length;i++)
  {
    if ((parent.frames[i].document.body.cs_docType == 'results') || (parent.frames[i].document.body.cs_docType == 'basket'))
    {
      vDoc = parent.frames[i].document;
      for (j=0;j<vDoc.all.length;j++)
      {
        if ((vDoc.all[j].tagName == 'INPUT') && (vDoc.all[j].type == 'checkbox'))
	{
	  vDoc.all[j].checked = true;
	}
      }
    }
  }
}

function unselectAll()
{
  var i = 0;
  var j = 0;
  var vDoc;

  for (i=0;i<parent.frames.length;i++)
  {
    if ((parent.frames[i].document.body.cs_docType == 'results') || (parent.frames[i].document.body.cs_docType == 'basket'))
    {
      vDoc = parent.frames[i].document;
      for (j=0;j<vDoc.all.length;j++)
      {
        if ((vDoc.all[j].tagName == 'INPUT') && (vDoc.all[j].type == 'checkbox'))
	{
	  vDoc.all[j].checked = false;
	}
      }
    }
  }
}

function getSelectedKeys(doc)
{
  var str = ''; 
  for (var i = 0; i < doc.all.length; i++) {
    var elt = doc.all[i];
	  if (elt.tagName == 'INPUT' && elt.type == 'checkbox' && elt.csAction == 'select' && elt.checked) {
      if (str != '') { str += ', '; }
		  str += elt.value;
		} 
	}
  return str;
}

function getTargetDoc(vStr)
{
  var i = 0;
  var j = 0;
  var vDocType = '';
  var vDoc;

  vStr = ',' + vStr + ',';
  for (i=0;i<parent.frames.length;i++) {
    vDocType = ',' + parent.frames[i].document.body.cs_docType + ',';
    if (vStr.indexOf(vDocType) >= 0) return parent.frames[i].document;}
  return null;
}

function getParentTable(obj)
{
  var ret = obj;
  while (ret.tagName != 'BODY') {
    if (ret.tagName == 'TABLE') {
      return ret;
    } else {
      ret = ret.parentElement;
    }
  }
  return null;
}

function checkAll(obj) 
{
  var vChecked = obj.checked;
  var vCol = 0;
  var vTag = obj.parentElement.tagName;

  if (vTag != 'TD' && vTag != 'TH') { return; }
  vCol = obj.parentElement.cellIndex;
  var vTable = getParentTable(obj);
  
  for (var i = 0; i < vTable.rows.length; i++) {
    elt = vTable.rows[i].cells[vCol].children[0];
    if (elt.tagName == 'INPUT' && elt.type == 'checkbox' && elt.csAction == 'select') {
		  elt.checked = vChecked;
		} 
	}
}


// Returns true if character c is a digit 
// (0 .. 9).
function isDigit (c)
{   return ((c >= "0") && (c <= "9"))
}

function isEmpty(s)
{   return ((s == null) || (s.length == 0))
}

function isInteger (s)
{   var i;

    if (s == '') return true;

    if (isEmpty(s)) 
       if (isInteger.arguments.length == 1) return defaultEmptyOK;
       else return (isInteger.arguments[1] == true);

    // Search through string's characters one by one
    // until we find a non-numeric character.
    // When we do, return false; if we don't, return true.

    for (i = 0; i < s.length; i++)
    {   
        // Check that current character is number.
        var c = s.charAt(i);

        if (!isDigit(c)) return false;
    }

    // All characters are numbers.
    return true;
}


function isDate (s)
{
    if (s == '') return true;
    var year = '', month = '', day = '';
    var ss;

    ss = s.split('/');
    if (ss.length != 3) return false;

    day = ss[0];
    month = ss[1];
    year = ss[2];

    var intYear = parseInt(year);
    var intMonth = parseInt(month);
    var intDay = parseInt(day);

    if (intDay > 31) return false;
    if (intMonth > 12) return false;

    return true;
}


function validateForm(vForm)
{
  var i = 0;
  var elt;
  var errs = '';
  var tagExists = false;
  
  for (i=0;i<vForm.children.length;i++)
  {
   	  elt = vForm.children[i];
	  if (elt.id == 'cs_errors') 
	  {
	   	 elt.innerHTML = '';
		 tagExists = true;
	  }
  }
  
  for (i=0;i<vForm.elements.length;i++)
  {
    elt = vForm.elements[i];

    if (elt.cs_type == 'num')
    {
      if (isInteger(elt.value) == false)
      {
	errs += '<li>' + elt.cs_label + ': doit être numérique</li>'
      }
    }

    if (elt.cs_type == 'date')
    {
      if (isDate(elt.value) == false)
      {
	errs += '<li>' + elt.cs_label + ': doit être une date valide</li>'
      }
    } 
  }

  if (errs != '')
  {
    if (tagExists == true) 
	{
	    vForm.children['cs_errors'].innerHTML = errs;
	}
	else
	{
     	errs = '<ul id="cs_errors">' + errs + '</ul>';
    	vForm.insertAdjacentHTML('afterBegin', errs);
    	return false;
	}
  }
  return true;
}

function blank(vChamp){
// efface un champ dont l'identifiant est passe en parametre
	document.all[vChamp].value=vChamp;
}

function updateTerm(num){
	vValeur=document.all["value:"+num].value;
	document.all["vTerms"].value=vValeur;
	vIndexSelect=document.all["index:"+num];
	document.all["vIndexName"].value=vIndexSelect.options[vIndexSelect.selectedIndex].value;
}
	
function quiMettreAJour(num){
	vQuiMettreAJour="value:"+num;
}

function  changeOperators(vSelect){
// prend en entree un objet SELECT et actualise les operateurs en fonction
// de l'index qui a le meme numero que lui

	var vOption = document.createElement("OPTION");
	var vTNum = new Array(1, 2, 4, 8, 16, 32, 64, 128, 256, 512);
	var vTOpr = new Array('=', '>', '>=', '<', '<=', 'Entre', ' = ', 'ET', 'OU', 'SAUF');	
	vIndexNum=vSelect.id.substring(6);
	
	vOper=mon_tableau[vSelect.options[vSelect.selectedIndex].value];

	if (vOper==null) vOper=1023;

	vCompars=document.all("compar:"+vIndexNum);
	vCpt=vCompars.options.length;
	

	for (i=0;i<vCpt;i++){
		vCompars.options.remove(0);
		
	};
	vOption = document.createElement("OPTION");
	vOption.text="=";
	vOption.value="1";
	
	for (i=0; i < vTNum.length; i++) {
      if(vOper & vTNum[i]){
		vOption = document.createElement("OPTION");
		vOption.text = vTOpr[i];
		vOption.value = vTNum[i];
		vCompars.add(vOption);
	  }
	}
}

// Cette fonction était dans un fichier séparé (open.js)
function fOpenForm(vFileHtml, vDateField) {
  var vtop
  var vleft
  var vUrl
  vtop = window.screenTop + document.activeElement.offsetTop + document.activeElement.offsetHeight  ;
  vleft = window.screenLeft + document.activeElement.offsetLeft + document.activeElement.offsetWidth  ;
  if ( vleft + 210 > window.screen.availWidth )
  {
    vleft = window.screen.availWidth - 210;
  }

  if ( vtop + 270 > window.screen.availHeight )
  {
    vtop = window.screen.availHeight - 280;
  }

  vUrl = 'WIDTH=200,HEIGHT=250 top=' + vtop + ' left=' + vleft ;
  calendar = window.open(vFileHtml + '?field=' + vDateField,'cal',vUrl);
  calendar.document.all['OpenerDate'].value = vDateField;
}


//Les fonctions qui suivent étaient dans le fichier calend.js

function setDate() {
    var p = 0;
    var vLoc = "abcd";
    var vDateField = "abcd";
//    this.dateField   = opener.dateField;
    vLoc = location.search;
    p = vLoc.indexOf("=");
    vDateField = vLoc.substr(p+1);
    this.dateField   = opener.document.all[vDateField];
    this.inDate      = this.dateField.value;

    // SET DAY MONTH AND YEAR TO TODAY'S DATE
    var now   = new Date();
    var day   = now.getDate();
    var month = now.getMonth();
    var year  = now.getYear();
    if (year < 100) {
        year += 1900;
    }
    else {
//        year += 2000;
    }

    // IF A DATE WAS PASSED IN THEN PARSE THAT DATE
    if (inDate.indexOf('/')) {
        var inMonth = inDate.substring(inDate.indexOf("/") + 1, inDate.lastIndexOf("/"));
            if (inMonth.substring(0,1) == "0" && inMonth.length > 1)
                inMonth = inMonth.substring(1,inMonth.length);
            inMonth = parseInt(inMonth);
        var inDay   = inDate.substring(0,inDate.indexOf("/"));
            if (inDay.substring(0,1) == "0" && inDay.length > 1)
                inDay = inDay.substring(1,inDay.length);
            inDay = parseInt(inDay);
        var inYear  = parseInt(inDate.substring(inDate.lastIndexOf("/") + 1, inDate.length));

        if (inDay) {
            day = inDay;
        }
        if (inMonth) {
            month = inMonth-1;
        }
        if (inYear) {
            year = inYear;
        }
    }
    this.focusDay                           = day;
    document.calControl.month.selectedIndex = month;
    document.calControl.year.value          = year;
    displayCalendar(day, month, year);
}


function setToday() {
    // SET DAY MONTH AND YEAR TO TODAY'S DATE
    var now   = new Date();
    var day   = now.getDate();
    var month = now.getMonth();
    var year  = now.getYear();
    if (year < 100) {
        year += 1900;
    }
    else {
//        year += 2000;
    }
    this.focusDay                           = day;
    document.calControl.month.selectedIndex = month;
    document.calControl.year.value          = year;
    displayCalendar(day, month, year);
}


function isFourDigitYear(year) {
    if (year.length != 4) {
        alert ("${tr.YearMustBeFourDigits}");
        document.calControl.year.select();
        document.calControl.year.focus();
    }
    else {
        return true;
    }
}


function selectDate() {
    var year  = document.calControl.year.value;
    if (isFourDigitYear(year)) {
        var day   = 0;
        var month = document.calControl.month.selectedIndex;
        displayCalendar(day, month, year);
    }
}


function setPreviousYear() {
    var year  = document.calControl.year.value;
    if (isFourDigitYear(year)) {
        var day   = 0;
        var month = document.calControl.month.selectedIndex;
        year--;
        document.calControl.year.value = year;
        displayCalendar(day, month, year);
    }
}


function setPreviousMonth() {
    var year  = document.calControl.year.value;
    if (isFourDigitYear(year)) {
        var day   = 0;
        var month = document.calControl.month.selectedIndex;
        if (month == 0) {
            month = 11;
            if (year > 1000) {
                year--;
                document.calControl.year.value = year;
            }
        }
        else {
            month--;
        }
        document.calControl.month.selectedIndex = month;
        displayCalendar(day, month, year);
    }
}


function setNextMonth() {
    var year  = document.calControl.year.value;
    if (isFourDigitYear(year)) {
        var day   = 0;
        var month = document.calControl.month.selectedIndex;
        if (month == 11) {
            month = 0;
            year++;
            document.calControl.year.value = year;
        }
        else {
            month++;
        }
        document.calControl.month.selectedIndex = month;
        displayCalendar(day, month, year);
    }
}


function setNextYear() {
    var year  = document.calControl.year.value;
    if (isFourDigitYear(year)) {
        var day   = 0;
        var month = document.calControl.month.selectedIndex;
        year++;
        document.calControl.year.value = year;
        displayCalendar(day, month, year);
    }
}


function displayCalendar(day, month, year) {       

    day     = parseInt(day);
    month   = parseInt(month);
    year    = parseInt(year);
    var i   = 0;
    var now = new Date();

    if (day == 0) {
        var nowDay = now.getDate();
    }
    else {
        var nowDay = day;
    }
    var days         = getDaysInMonth(month+1,year);
    var firstOfMonth = new Date (year, month, 1);
    var startingPos  = firstOfMonth.getDay();
    days += startingPos;

    // MAKE BEGINNING NON-DATE BUTTONS BLANK
    for (i = 0; i < startingPos; i++) {
//        document.calButtons.elements[i].value = " "+" "+" "+" "+" ";
	document.all["but" + i ].innerText = " ";
    }

    // SET VALUES FOR DAYS OF THE MONTH
    for (i = startingPos; i < days; i++)  
    {
       if(( i-startingPos+1) < 10)
       {

	document.all["but" + i ].innerText = i-startingPos+1;
//        document.calButtons.elements[i].value = i-startingPos+1+" "+" ";
//        document.calButtons.elements[i].value = " "+document.calButtons.elements[i].value;
//        document.calButtons.elements[i].onClick = "returnDate"
       }
       else
       {
	document.all["but" + i ].innerText = i-startingPos+1;
//        document.calButtons.elements[i].value = i-startingPos+1;
//        document.calButtons.elements[i].onClick = "returnDate"
       }
    }

    // MAKE REMAINING NON-DATE BUTTONS BLANK
    for (i=days; i<42; i++)  {
//        document.calButtons.elements[i].value = " "+" "+" "+" "+" ";
	document.all["but" + i ].innerText = " ";
    }

    // GIVE FOCUS TO CORRECT DAY
//    document.calButtons.elements[focusDay+startingPos-1].focus();
	document.all["but" + (focusDay + startingPos - 1)].innerHTML = "<strong>" + document.all["but" + (focusDay + startingPos - 1)].innerText + "</strong>"
}


// GET NUMBER OF DAYS IN MONTH
function getDaysInMonth(month,year)  {
    var days;
    if (month==1 || month==3 || month==5 || month==7 || month==8 ||
        month==10 || month==12)  days=31;
    else if (month==4 || month==6 || month==9 || month==11) days=30;
    else if (month==2)  {
        if (isLeapYear(year)) {
            days=29;
        }
        else {
            days=28;
        }
    }
    return (days);
}


// CHECK TO SEE IF YEAR IS A LEAP YEAR
function isLeapYear (Year) {
    if (((Year % 4)==0) && ((Year % 100)!=0) || ((Year % 400)==0)) {
        return (true);
    }
    else {
        return (false);
    }
}


// SET FORM FIELD VALUE TO THE DATE SELECTED
function returnDate(inDay)
{
    var day   = inDay;
    var month = (document.calControl.month.selectedIndex)+1;
    var year  = document.calControl.year.value;

  if (inDay != " ") {

    if ((""+month).length == 1)
    {
        month="0"+month;
    }

    day=parseInt(day);

    if (day != "   ") {
        dateField.value = day + "/" + month + "/" + year;
        window.close()
    }
  }
}

function getControlParam(str, param)
{
  var p1 = 0;
  var p2 = 0;
    
  p1 = str.indexOf(param);
  if (p1 < 0) {
    alert("${tr.MissingParameter}" + param);
    return;
  }
  p1 = p1 + param.length + 1;
  p2 = str.indexOf(';', p1);
  if (p2 < 0) {
    return str.substr(p1);
  } else {
    return str.substr(p1, p2 - p1);
  }
}

function showHelpPage(obj)
{

  var vCType = obj.csControl.substr(0, 4);
  var vCObj  = obj.csControl.substr(5);
  var vUrl = '';
  var vTmpl = '';
  var vTableName = '';
  var vRetField = '';
  
  if (vCType == 'link') {
    if (obj.csMulti == 'checked') {
      vTmpl = 'multiLink';
    } else {
      vTmpl = 'simpleLink';
    }
    
    vTableName = getControlParam(vCObj, 'TableName');
    vRetField = getControlParam(vCObj, 'returnField');

/*    vUrl = '/dPortal/GetRecords?Template=' + vTmpl + '&DBName=' + document.body.csDataBase
         + '&TableName=' + vTableName + '&returnFields=' + vRetField
         + '&openerFields=' + obj.csFieldName; 
*/
    vUrl = 'GetRecords?Template=' + vTmpl + '&DBName=' + document.body.csDataBase
         + '&TableName=' + vTableName + '&returnFields=' + vRetField
         + '&openerFields=' + obj.csFieldName; 
  }
  window.open(vUrl,null,"toolbar=yes, location=no, directories=no, status=no, menubar=no, scrollbars=yes, resizable=yes, width=500, height=400, left=200, top= 200");
  
}



  function sendData(vMode)
  {
    var xml = '';
    var obj = '';
    var rec = '';
    
    xml = '<?xml version="1.0"?>\n';
    xml += '<methodCall>\n';
    xml += '   <methodName>' + vMode + '</methodName>\n';
    xml += '   <params>\n';
    xml += '      <param>\n';
    xml += '         <value>\n';
    xml += '           <struct>\n';
    xml += '	     <member>\n';
    xml += '	       <name>Data</name>\n';
    xml += '	       <value><string><![CDATA[\n';
    
    xml += '<' + document.body.csTableName + '>\n'
 
    for (i=1; i < document.all.length; i++) {
      obj = document.all[i];
      if (obj.csUKValue != undefined) {
        if (rec != '') {
          xml += rec; 
          xml += '  </record>'; 
        }
        rec = '  <record UniqueKeyValue="' + obj.csUKValue + '">\n';
      }
      if ((obj.csFieldName != undefined) && (obj.csChanged == true)) {
        if ((obj.tagName == 'DIV') || (obj.tagName == 'TEXTAREA')) { 
          rec += '    <' + obj.csFieldName + '><![CDATA[' + obj.innerHTML + ']]>' + '</' + obj.csFieldName + '>\n';
        } else {    
          rec += '    <' + obj.csFieldName + '>' + obj.value + '</' + obj.csFieldName + '>\n';
        }
      } 
    } // for (i...)

    if (rec != '') {
      xml += rec; 
      xml += '  </record>\n'; 
    }
    xml += '</' + document.body.csTableName + '>\n'

    xml += ']]></string></value>\n';
    xml += '	     </member>\n';
    xml += '	     <member>\n';
    xml += '	       <name>TableName</name>\n';
    xml += '	       <value><string>' + document.body.csTableName + '</string></value>\n';
    xml += '	     </member>\n';
    if ((document.body.csDataBase != undefined) && (document.body.csDataBase != '')) {
      xml += '	     <member>\n';
      xml += '	       <name>DBName</name>\n';
      xml += '	       <value><string>' + document.body.csDataBase + '</string></value>\n';
      xml += '	     </member>\n';
    }
    xml += '           </struct>\n';
    xml += '	</value>\n';
    xml += '      </param>\n';
    xml += '   </params>\n';
    xml += '</methodCall>';
    
    document.forms.send.xmlrpc.value = xml;
//    alert(xml);
    document.forms.send.submit();
  } // function




window.onfocus = doFocus;
window.onblur = doBlur;

document.onmouseover = doMouseOver;
document.onmouseout = doMouseOut;
document.onmousedown = doMouseDown;
document.onmouseup = doMouseUp;
document.onkeypress = doKeyPress;

for (var i=0; i < document.all.length; i++) {
  if (document.all[i].csFieldName != undefined) {
    document.all[i].onchange = doFieldChange;
  }
}



function showSelectList(obj){

  var vCType = obj.csControl.substr(0, 4);
  var vCObj  = obj.csControl.substr(5);
  var vUrl = '';
  var vTmpl = '';
  var vTableName = '';
  var vRetField = '';
  var vValue = '' ;
  
  if (vCType == 'link') {
    if (obj.csMulti == 'Databases'){
		vTmpl = 'selectDataBases';
		vDbName = '';
	}

    vTableName = getControlParam(vCObj, 'TableName');
    vRetField = getControlParam(vCObj, 'returnField');

    if (obj.csMulti == 'Tables'){
		vTmpl = 'selectTables';
  		if (document.all.csDataBase != undefined || document.all.csDataBase != "" || document.all.csDataBase !=""){
			vDbName = "";
         	if (document.all.csDataBase.value != "") {
				vDbName = '&DBName=' + document.all.csDataBase.value;			 					 			 
			}
		} else {
			 vDbName = '&DBName=' + window.opener.document.all.csDataBase.value;
		}
	}
	if (obj.csMulti == 'Fields' ){
//HCL
		vTmpl = 'selectFields';
		vDbName = '';
  		if (document.all.csDataBase != undefined || document.all.csDataBase != "" || document.all.csDataBase !=""){
			vDbName = '';
         	if (document.all.csDataBase.value != "") {
				vDbName = '&DBName=' + document.all.csDataBase.value;			 					 			 
			}
		} else {
			 vDbName = '&DBName=' + window.opener.document.all.csDataBase.value;
 			csFieldName
		}
		vValue = document.all.csTableName.value;
	}
	
//HCL ajout "/DorisPortal/"
//    vUrl = '/DorisPortal/GetData?Template=' + vTmpl  + vDbName
    vUrl = 'GetRecords?Template=' + vTmpl + vDbName
         + '&TableName=' + vTableName + '&returnFields=' + vRetField
         + '&openerFields=' + obj.csFieldName
		 + '&Value=' + vValue; 
  }
//HCL tests
//alert(vUrl);
  window.open(vUrl,null,"toolbar=no, location=no, directories=no, status=no, menubar=no, scrollbars=yes, width=600, height=400, left=200, top= 200");
}

