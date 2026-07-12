var hijriMonths = {};	
hijriMonths['1'] = "Muḥarram";
hijriMonths['2'] = "Ṣafar";
hijriMonths['3'] = "Rabi'I";
hijriMonths['4'] = "Rabi'II";
hijriMonths['5'] = "Jumada I";
hijriMonths['6'] = "Jumada II";
hijriMonths['7'] = "Rajab";
hijriMonths['8'] = "Shaabān";
hijriMonths['9'] = "Ramadan";
hijriMonths['10'] = "Shawwal";
hijriMonths['11'] = "Dhū al-Qa‘dah";
hijriMonths['12'] = "Dhū al-Ḥijjah";

var gregorianMonths = {};    
gregorianMonths['1'] = "January";
gregorianMonths['2'] = "February";
gregorianMonths['3'] = "March";
gregorianMonths['4'] = "April";
gregorianMonths['5'] = "May";
gregorianMonths['6'] = "June";
gregorianMonths['7'] = "July";
gregorianMonths['8'] = "August";
gregorianMonths['9'] = "September";
gregorianMonths['10'] = "October";
gregorianMonths['11'] = "November";
gregorianMonths['12'] = "December";

var daysShort = {};	
daysShort['1'] = "Mon";
daysShort['2'] = "Tue";
daysShort['3'] = "Wed";
daysShort['4'] = "Thu";
daysShort['5'] = "Fri";
daysShort['6'] = "Sat";
daysShort['7'] = "Sun";

var days = {};	
days['1'] = "Monday";
days['2'] = "Tuesday";
days['3'] = "Wednesday";
days['4'] = "Thursday";
days['5'] = "Friday";
days['6'] = "Saturday";
days['7'] = "Sunday";
function arabicNumber(enNum){
	var c = {
        1: "1",
        2: "2",
        3: "3",
        4: "4",
        5: "5",
        6: "6",
        7: "7",
        8: "8",
        9: "9",
        0: "0"
    }
	return enNum.toString().replace(/\d/g, function(enNum) {
                return c[enNum]
            }).replace(/,/g, ",");
}
