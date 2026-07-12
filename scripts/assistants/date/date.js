function returnDateFormat(inDayElem) {
  var day   = inDayElem.getAttribute('csDay');
  var month = (document.calControl.month.selectedIndex)+1;
  var year  = document.calControl.year.value;

  if (day) {
    if ((""+month).length == 1)
       month="0"+month;
    day=parseInt(day);
    if ((""+day).length == 1)
      day = "0" + day;

    if (day != "   ") {
      var field = Assistants.getCurrentField(window);
      var strURL=  "Date.dfl?DBName=" + field.getRecord().getDBName() + "&TableName=" + field.getRecord().getTableName() +
      "&FieldName=" + field.getName() +"&Date=" + year + month + day;
      
      
  
      
      var ftype = field.getSqlType().toUpperCase();
      if (ftype == "TIMESTAMP" || ftype =="TIME") {
      	var hh = document.getElementById("HH").value;
    	var mm = "";
    	var ss = "";
    	
    	if (hh.length>0) {
    	    if (hh.length == 1) {
    	        hh="0"+hh;
    	    }
    	    mm = document.getElementById("mm").value;
        	if (mm.length>0) {
        	    if (mm.length == 1) {
                    mm="0"+mm;
                }
        	    ss = document.getElementById("ss").value;
                if (ss.length>0) {
                    if (ss.length == 1) {
                        ss="0"+ss;
                    }
                }
        	}
        	
    	}
    	strURL += hh+mm+ss;

      }
      
      var usf = document.getElementById("useVisibleFormat");
      if (usf && !usf.checked) {
          var sdf = field.getSearchDateFormat();
          strURL += "&Format=" + sdf;
      }
      
      var xmlHttp = XmlHttp.create();
      // Utilisation de xmlHttp en mode synchrone , sinon impossible de fermer
      // la fenetre sous Mozilla
      xmlHttp.open("POST", strURL, false);
      xmlHttp.send(null);
      field.setControlValue(xmlHttp.responseText);
      Assistants.closeAssistant(window);
    }
  }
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


function setToday() {
    // SET DAY MONTH AND YEAR TO TODAY'S DATE
    var now   = new Date();
    var day   = now.getDate();
    var month = now.getMonth();
    var year  = now.getYear();
    if (year < 200) {
        year += 1900;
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
    return false;
  } else {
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

    var nowDay;
    if (day == 0) {
        nowDay = now.getDate();
    } else {
        nowDay = day;
    }
    var days         = getDaysInMonth(month+1,year);
    var firstOfMonth = new Date (year, month, 1);
    var startingPos  = firstOfMonth.getDay();
    days += startingPos;

    // MAKE BEGINNING NON-DATE BUTTONS BLANK
    for (i = 0; i < startingPos; i++) {
    document.getElementById("but" + i ).innerHTML = " ";
    }

    // SET VALUES FOR DAYS OF THE MONTH
    for (i = startingPos; i < days; i++)
    {
       if(( i-startingPos+1) < 10)
       {

  document.getElementById("but" + i ).setAttribute('csDay',i-startingPos+1);
  document.getElementById("but" + i ).innerHTML = i-startingPos+1;
       }
       else
       {
  document.getElementById("but" + i ).setAttribute('csDay',i-startingPos+1);
  document.getElementById("but" + i ).innerHTML = i-startingPos+1;
       }
    }

    // MAKE REMAINING NON-DATE BUTTONS BLANK
    for (i=days; i<42; i++)  {
  document.getElementById("but" + i ).innerHTML = " ";
    }

    // GIVE FOCUS TO CORRECT DAY
    document.getElementById("but" + (focusDay + startingPos - 1)).innerHTML = "<strong>" + document.getElementById("but" + (focusDay + startingPos - 1)).innerHTML + "</strong>";


    var field = Assistants.getCurrentField(window);

    var ftype = field.getSqlType().toUpperCase();
    if (ftype == "TIMESTAMP" || ftype =="TIME") {
    	document.getElementById("HOUR").style.display = "block";
    	var hh = document.getElementById("HH");
    	var mm = document.getElementById("mm");
    	var ss = document.getElementById("ss");
    	if ((hh.value == "") && (mm.value == "") && (ss.value == "")) {
    		var d = new Date();
    		hh.value = d.getHours();
    		mm.value = d.getMinutes();
    		ss.value = d.getSeconds();
    	}
    }
    
    
    var mode = field.getRecord().getMode();
    if ( mode == "SEARCH_SQL" || mode == "SEARCH_FT") {
        
        var sf = document.getElementById("SEARCHFORMAT");
        sf.style.display = "block";
        
        var uvf = document.getElementById("useVisibleFormat");
        uvf.checked = false;
    }
     


}