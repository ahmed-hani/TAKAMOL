
function DatePicker(window,document)
{
	this.ownerWin = window;
	this.ownerDoc = document;
	this.obj  =null;
	this.isGregorian = false;
	this.relatedField=false;
	this.defaultt=false;
	this.dateFormat="";
	this.translatedName="";
	this.isMand="";
	this.name="";
	this.language="";
	this.objectValue = "";
	this.disableOldDate = "";
	this.readonly = "";
	this.isNextDate = false;
}

DatePicker.prototype.setIsNextDate = function(value){
	
	this.isNextDate = value;
}

DatePicker.prototype.setObjectValue=function(value)
{
	this.objectValue = value;
}

DatePicker.prototype.setreadonly=function(value)
{
	this.readonly = value;
}

DatePicker.prototype.setTranslatedName=function(value)
{
	this.translatedName = value;
	
}

DatePicker.prototype.setLanguage=function(value)
{
	this.language = value;
}

DatePicker.prototype.setIsGregorian=function(value)
{
	this.isGregorian = value;
}

DatePicker.prototype.setRelatedField=function(value)
{
	this.relatedField=value;
}

DatePicker.prototype.setName=function(value)
{
	this.name=value;
}

DatePicker.prototype.setId=function(value)
{
	this.obj=value;
}

DatePicker.prototype.setIsMand=function(value)
{
	this.isMand=value;
}

DatePicker.prototype.setDefault=function(value)
{
	this.defaultt = value;
}

DatePicker.prototype.setDateFormat=function(value)
{
	this.dateFormat = value;
}

DatePicker.prototype.setDisableOldDate=function(value)
{
	this.disableOldDate = value;
}


DatePicker.prototype.initiate=function()
{
	
	var tr = document.createElement("tr");
	tr.id="tr_"+this.name;
	
	 var td1 = document.createElement("td")
	 tr.append(td1);
	 var span = document.createElement("span");
	 span.setAttribute("class","title_span");
	 span.innerHTML=this.translatedName;
	 td1.append(span);
	 
		if(element.isMand =="1")
		{
			var man = document.createElement("span");
			man.setAttribute("class","sp_mandatory");
			man.innerHTML="*";
			td1.append(man)
		}
	 
	var td2 = document.createElement("td");
	tr.append(td2);
	td2.className ="custom-td";
	
	var dateInput = document.createElement("input");
	dateInput.setAttribute("type","text");
	dateInput.setAttribute("isMand",this.isMand);
	dateInput.setAttribute("relatedField",this.relatedField);
	dateInput.id=this.name;
	dateInput.setAttribute("onchange","onChangeDate(this)");
	dateInput.className = "calendarPicker";
	dateInput.readOnly = true;
	
	var iTag = document.createElement("i");
	iTag.setAttribute("onclick","ClickNearestDatePicker(this)");
	iTag.className = "icon icon-calendarControl";
	td2.append(dateInput);
	td2.append(iTag);
	
	this.ownerWin.document.getElementById(this.obj).append(tr);
	initCalendarControlD(this.name,this.isGregorian,this.relatedField,this.defaultt,this.dateFormat,this.language,this.disableOldDate);
//	alert(this.objectValue);
//	if(this.objectValue != null)
//	{
//		if(this.objectValue != "")
//		{
//			$("#"+this.name).val(this.objectValue);  
////			dateInput.disabled = true;
//		}
//	}
	if(this.readonly == 'true') dateInput.disabled = true;
	
	
	
}

function initCalendarControlD(id,isGregorian,relatedField,defaultt,dateFormat,language,disableOldDate,_isNextDate)
{	

    var isEmpty = "false";
    
    if($("#"+id).val()==""){
        isEmpty="true";
    }
	
    var calendarType = 'islamic';
	if(isGregorian=="true")
	{
		calendarType = 'gregorian';
	}
	
	InitializeDatePickerD(calendarType, language.toLowerCase(), disableOldDate ,id, relatedField,defaultt,language);
//    if(isEmpty=="true"){
//    	$("#"+id).val("");
//    }
}

function ClickNearestDatePicker(CalendarIcon) 
{
    $(CalendarIcon).siblings('.calendarPicker').focus();
}

function InitializeDatePickerD(calendarType, calendarLanguage,
		disableOldDate, fieldName , 
		relatedFieldName,defaultt,language, isNextDate)
{
	

	var fieldId = fieldName;
	var relatedFieldId = relatedFieldName;
	var calendar = $.calendars.instance();
    var formats = ['mm/dd/yyyy', 'M d, yyyy', 'MM d, yyyy',
        'mm/dd/yy', 'dd/mm/yyyy', 'mm/dd/yyyy (\'w\'w)',
        '\'Day\' d \'of\' MM, YYYY', calendar.ATOM, calendar.COOKIE,
        calendar.FULL, calendar.ISO_8601, calendar.JULIAN,
        calendar.RFC_822, calendar.RFC_850, calendar.RFC_1036,
        calendar.RFC_1123, calendar.RFC_2822, calendar.RSS,
        calendar.TICKS, calendar.TIMESTAMP, calendar.W3C];
    
    var cal = $.calendars.instance(calendarType, calendarLanguage);
    if (language == "en") {
        calendarLanguage = '';
        cal = $.calendars.instance(calendarType);
    }
    if(defaultt.length > 0 )
   	{
    	var disable = defaultt.split("/");
    	if(disable.length > 1)
   		{
    		defaultt        = disable[0];
    		disableOldDate  = disable[1];
   		}
   	}
    if (disableOldDate != "true") 
    {
        var today = new Date();
        var minDateVal = (today.getDate()) + "/" + (today.getMonth() + 1) + "/" + today.getFullYear();
        $("#"+fieldId).calendarsPicker({ calendar: cal, minDate: convertDatess('gregorian', calendarType, today.getFullYear(), today.getMonth() + 1, today.getDate()), dateFormat: 'dd/mm/yyyy'  });
        if("TODAY" == defaultt)
       	{
        	if(calendarType == 'gregorian')
       		{
        	 $("#"+fieldId).val(minDateVal)
       		}
        	else
       		{
       			var converting  = { calendar: cal, minDate: convertDatess('gregorian', calendarType, today.getFullYear(), today.getMonth() + 1, today.getDate()), dateFormat: 'dd/mm/yyyy'  };
       			$("#"+fieldId).val(converting.minDate);
       		}
       	}
        
    }
    else if (disableOldDate === "true")
    {
      var today = new Date();
      var maxDateVal = (today.getDate()) + "/" + (today.getMonth() + 1) + "/" + today.getFullYear();
      $("#"+fieldId).calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy' });
      if("TODAY" == defaultt)
       {
        if(calendarType == 'gregorian')
         {
         $("#"+fieldId).val(maxDateVal)
         }
        else
         {
           var converting  = { calendar: cal, maxDate: convertDatess('gregorian', calendarType, today.getFullYear(), today.getMonth() + 0, today.getDate()), dateFormat: 'dd/mm/yyyy'  };
           $("#"+fieldId).val(converting.maxDate);
         }
       }
    }
//    else
//    {
//    	 var today = new Date();
//         var minDateVal = (today.getDate()) + "/" + (today.getMonth() + 1) + "/" + today.getFullYear();
//        $("#"+fieldId).calendarsPicker({ calendar: cal, dateFormat: 'dd/mm/yyyy' });
//        
//    	
//        
//        if("TODAY" == defaultt)
//       	{
//        	if(calendarType == 'gregorian')
//       		{
//        		$("#"+fieldId).val(minDateVal)
//       		}
//        	else
//       		{
//       			var converting  = { calendar: cal, minDate: convertDatess('gregorian', calendarType, today.getFullYear(), today.getMonth() + 1, today.getDate()), dateFormat: 'dd/mm/yyyy'  };
//       			$("#"+fieldId).val(converting.minDate);
//       		}
//       	}
//    }
//    if(isNextDate == true){
//    	
//    }
}

if(!('contains' in String.prototype)) {
    String.prototype.contains = function(str, startIndex) {
             return -1 !== String.prototype.indexOf.call(this, str, startIndex);
    };
}
 
 function onChangeDate(obj)
 {
 	  var elt=$("#"+obj.id);
 	  var eltVal = elt.val();
 	  if(eltVal=="" || eltVal=='undefined' || eltVal=='undefined' == undefined || eltVal==null)
 	  {
 		  eltVal = "";
 		  
 	  }
 	  var curid=elt.attr("id");
 	  if(curid.contains("HIJRI")){
 		  var newElt=$("#"+obj.getAttribute("relatedField"));
 		  var resDate = "";
 		  if(eltVal!="")
 		  {
	    		  var from = elt.val().split("/");
	    		  var date = new Date();
	    		  date.setDate(from[0]);
	    		  date.setMonth(from[1], from[0]);
	    		  date.setFullYear(from[2], from[1], from[0]);
	    		  var res = hijriGregorianConvertt( date.getDate(),date.getMonth(), date.getFullYear());
	    		  resDate = res.day+"/"+res.month+"/"+res.year;
 		  }
 		  else
 		  {
                 resDate = "";
           }
 		  $("#"+obj.getAttribute("relatedField")).val(resDate); 
 		  $("#"+obj.getAttribute("relatedField")).val(resDate);
 		 $("#"+obj.id).val(eltVal); 
 	  }else{
 		  var newElt=$("#"+obj.getAttribute("relatedField"));
 		  var resDate = "";
 		  if(eltVal!="")
 		  {
 			  var from = eltVal.split("/");
     		  var date = new Date();
     		  date.setDate(from[0]);
     		  date.setMonth(from[1], from[0]);
     		  date.setFullYear(from[2], from[1], from[0]);
     		  var res = gregorianHijriConvertt( date.getDate(),date.getMonth(), date.getFullYear());
     		  resDate = res.day+"/"+res.month+"/"+res.year;
 		  }else{
                 resDate = "";
           }
 		  $("#"+obj.getAttribute("relatedField")).val(resDate); 
 		  $("#"+obj.getAttribute("relatedField")).val(resDate);
 		  $("#"+obj.id).val(eltVal);  
 	  }   
 }
 
 function gregorianHijriConvertt(day, month, year) {
		var d = parseInt(day);
		var m = parseInt(month);
		var y = parseInt(year);
		var delta = 0;

		var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
		var convertedDate = $.calendars.instance("Islamic").fromJD(JD);

		var result = {};
		result.month = pad(convertedDate.month());
		result.day = pad(convertedDate.day());
		result.year = convertedDate.formatYear();
		
		return result;
	}

	function hijriGregorianConvertt(day, month, year) {
		var d = parseInt(day);
		var m = parseInt(month);
		var y = parseInt(year);

		var JD = $.calendars.instance("Islamic").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
		var convertedDate = $.calendars.instance("gregorian").fromJD(JD);
		
		var result = {};
		result.month = pad(convertedDate.month());
		result.day = pad(convertedDate.day());
		result.year = convertedDate.formatYear();
		
		return result;

	}
	
	function convertDatess(fromCalendarType, toCalendareType, year, month, day) {
	    var JD = $.calendars.instance(fromCalendarType).newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	    var convertedDate = $.calendars.instance(toCalendareType).fromJD(JD);
	    return pad(convertedDate.day()) + "/" + pad(convertedDate.month()) + "/" + convertedDate.formatYear();
	}
