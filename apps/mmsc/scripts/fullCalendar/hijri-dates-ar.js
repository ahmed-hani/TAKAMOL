var hijriMonths = {};	
hijriMonths['1'] = "محرم";
hijriMonths['2'] = "صفر";
hijriMonths['3'] = "ربيع الأول";
hijriMonths['4'] = "ربيع الثاني";
hijriMonths['5'] = "جمادى الأول";
hijriMonths['6'] = "جمادى الثاني";
hijriMonths['7'] = "رجب";
hijriMonths['8'] = "شعبان";
hijriMonths['9'] = "رمضان";
hijriMonths['10'] = "شوال";
hijriMonths['11'] = "ذو القعدة";
hijriMonths['12'] = "ذو الحجة";


var gregorianMonths = {};	
//gregorianMonths['1'] = "كانون الثاني";
//gregorianMonths['2'] = "شباط";
//gregorianMonths['3'] = "آذار";
//gregorianMonths['4'] = "نيسان";
//gregorianMonths['5'] = "أيار";
//gregorianMonths['6'] = "حزيران";
//gregorianMonths['7'] = "تموز";
//gregorianMonths['8'] = "آب";
//gregorianMonths['9'] = "أيلول";
//gregorianMonths['10'] = "تشرين الأول";
//gregorianMonths['11'] = "تشرين الثاني";
//gregorianMonths['12'] = "كانون الأول";

gregorianMonths['1'] = "يناير";
gregorianMonths['2'] = "فبراير";
gregorianMonths['3'] = "مارس";
gregorianMonths['4'] = "أبريل";
gregorianMonths['5'] = "مايو";
gregorianMonths['6'] = "يونيو";
gregorianMonths['7'] = "يوليو";
gregorianMonths['8'] = "أغسطس";
gregorianMonths['9'] = "سبتمبر";
gregorianMonths['10'] = "أكتوبر";
gregorianMonths['11'] = "تنوفمبر";
gregorianMonths['12'] = "ديسمبر";

var daysShort = {};	
daysShort['1'] = "الإثنين";
daysShort['2'] = "الثلاثاء";
daysShort['3'] = "الأربعاء";
daysShort['4'] = "الخميس";
daysShort['5'] = "الجمعة";
daysShort['6'] = "السبت";
daysShort['7'] = "الأحد";

var days = {};	
days['1'] = "الإثنين";
days['2'] = "الثلاثاء";
days['3'] = "الأربعاء";
days['4'] = "الخميس";
days['5'] = "الجمعة";
days['6'] = "السبت";
days['7'] = "الأحد";
function arabicNumber(enNum){
	var c = {
        1: "۱",
        2: "۲",
        3: "۳",
        4: "٤",
        5: "۵",
        6: "٦",
        7: "۷",
        8: "۸",
        9: "۹",
        0: "۰"
    }
	return enNum.toString().replace(/\d/g, function(enNum) {
                return c[enNum]
            }).replace(/,/g, "،");
}
