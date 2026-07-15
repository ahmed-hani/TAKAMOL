
$(document).ready(function() {

 var title     = "&#x0646;&#x0638;&#x0627;&#x0645; &#x0625;&#x062F;&#x0627;&#x0631;&#x0629; &#x0627;&#x0644;&#x0648;&#x062B;&#x0627;&#x0626;&#x0642;";
 var logo      = "\u0646\u0638\u0627\u0645 \u0627\u0644\u0645\u0631\u0627\u0633\u0644\u0627\u062a \u0627\u0644\u0627\u0644\u0643\u062a\u0631\u0648\u0646\u064a\u0629 \u0627\u0644\u0645\u0648\u062d\u062f";
 var parag     = "\u0645\u0646\u0635\u0629 \u0627\u0644\u0645\u0631\u0627\u0633\u0644\u0627\u062a \u0627\u0644\u0625\u0644\u0643\u062a\u0631\u0648\u0646\u064a\u0629 \u0627\u0644\u0645\u0648\u062d\u062f\u0629";
 var user_name = "\u0625\u0633\u0645 \u0627\u0644\u0645\u0633\u062a\u062e\u062f\u0645\u002e\u002e\u002e";
 var password  = "\u0643\u0644\u0645\u0629 \u0627\u0644\u0645\u0631\u0648\u0631\u002e\u002e\u002e";
 var submit    = "\u062a\u0633\u062c\u064a\u0644 \u062f\u062e\u0648\u0644";
 var copyright = "&#1606;&#1580;&#1605; &#1604;&#1582;&#1583;&#1605;&#1575;&#1578; &#1575;&#1604;&#1578;&#1571;&#1605;&#1610;&#1606;. &#1580;&#1605;&#1610;&#1593; &#1575;&#1604;&#1581;&#1602;&#1608;&#1602; &#1605;&#1581;&#1601;&#1608;&#1592;&#1577; © 2021";
 var link1     = "\u0625\u0639\u0627\u062f\u0629 \u062a\u0639\u064a\u064a\u0646 \u0643\u0644\u0645\u0629 \u0627\u0644\u0645\u0631\u0648\u0631";
 var link2     = "\u062a\u063a\u064a\u064a\u0631 \u0643\u0644\u0645\u0629 \u0627\u0644\u0645\u0631\u0648\u0631";
 var link3     = "\u0625\u0644\u063a\u0627\u0621 \u062a\u0623\u0645\u064a\u0646 \u0627\u0644\u062d\u0633\u0627\u0628";
 var link4     = "\u062a\u062d\u062f\u064a\u062b \u0645\u0639\u0644\u0648\u0645\u0627\u062a \u0627\u0644\u0625\u062a\u0635\u0627\u0644";
 document.getElementById("title").innerHTML=title;
 document.getElementById("logo").innerHTML=title;
 /*document.getElementById("parag").innerHTML=parag;*/
 document.getElementById("user_name").placeholder=user_name;
 document.getElementById("password").placeholder=password;
 document.getElementById("submit").innerHTML=submit;
// document.getElementById("copyright").innerHTML=copyright;
// document.getElementById("link1").innerHTML=link1;
// document.getElementById("link2").innerHTML=link2;
// document.getElementById("link3").innerHTML=link3;
// document.getElementById("link4").innerHTML=link4;
});

function forceLower(strInput){
	strInput.value=strInput.value.toLowerCase();
}