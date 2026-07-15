var Store = [];
var SelectedIndex;
 
debugger;
$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
$("#TRANSFER_TO_DEPTIdHidden").val(GetQueryString('TRANSFER_TO_DEPT'))
$("#EXTERNAL_REFERENCEIdHidden").val(GetQueryString('EXTERNAL_REFERENCE'))
$("#F_EXTERNAL_REFERENCEIdHidden").val(GetQueryString('F_EXTERNAL_REFERENCE'))
$("#T_EXTERNAL_REFERENCEIdHidden").val(GetQueryString('T_EXTERNAL_REFERENCE'))
$("#ISEXTERNALIdHidden").val(GetQueryString('ISEXTERNAL'))


$("#REFERENCE_NUMBER").val(GetQueryString('REFERENCE_NUMBER'))
$("#LABEL").val(GetQueryString('LABEL'))
$("#TRANSFER_DATE").val(GetQueryString('TRANSFER_DATE'))
$("#TRANSFER_FROM_DEPT_AR").val(GetQueryString('TRANSFER_FROM_DEPT_AR'))
$("#TRANSFER_RECIPIENT_AR").val(GetQueryString('TRANSFER_RECIPIENT_AR'))

$(document).ready(function () {
	
	
     BuildGrid();
});

 

function BuildGrid() {
    var url = document.getElementById("ActionsUrlHidden").value + 'externaltracking';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        TRANSFER_TO_DEPT: $("#TRANSFER_TO_DEPTIdHidden").val(),
        ISEXTERNAL: $("#ISEXTERNALIdHidden").val(),
        EXTERNAL_REFERENCE: $("#EXTERNAL_REFERENCEIdHidden").val(),
        T_EXTERNAL_REFERENCE: $("#T_EXTERNAL_REFERENCE").val()
    });
    CallWebMethod(url, data, function (data) {
    	debugger;
        for (var i = 0; i < data.responsejars.length; i++) {
        
        	 
        	 
            Store.push({ 
            	external: data.responsejars[i].external,
            	DEPT_NAME:data.responsejars[i].DEPT_NAME,
            	DOCSTAT_NAME:data.responsejars[i].DOCSTAT_NAME,
            	TRN_DATE:data.responsejars[i].TRN_DATE
            	});

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

     

            CreateTd(tr, data.responsejars[i].external);
            CreateTd(tr, data.responsejars[i].DEPT_NAME);
            CreateTd(tr, data.responsejars[i].DOCSTAT_NAME);
            CreateTd(tr, data.responsejars[i].TRN_DATE);
            
              
       
            $("#table tbody").append(tr);
            
        }
        
       
         
        // mfd - issue m373 <-
    }, function (error) { });

}
function createPDF() {
	debugger;
    var sTable = document.getElementById('tab').innerHTML;
     var TRANSFER_RECIPIENT_AR  = $("#TRANSFER_RECIPIENT_AR").val();
    var REFERENCE_NUMBER  =  $("#REFERENCE_NUMBER").val() ;
    var TRANSFER_FROM_DEPT_AR  =  $("#TRANSFER_FROM_DEPT_AR").val() ;
    var TRANSFER_DATE  =  $("#TRANSFER_DATE").val() ;
    var LABEL  =  $("#LABEL").val() ;
    LABEL = decodeURIComponent(LABEL);
    TRANSFER_RECIPIENT_AR = decodeURIComponent(TRANSFER_RECIPIENT_AR);
    REFERENCE_NUMBER = decodeURIComponent(REFERENCE_NUMBER);
    TRANSFER_FROM_DEPT_AR = decodeURIComponent(TRANSFER_FROM_DEPT_AR);
    TRANSFER_DATE = decodeURIComponent(TRANSFER_DATE);
    var style = "<style>";
    style = style + "table {width: 100%;font: 17px Calibri;}";
    style = style + "table, th, td {border: solid 1px #DDD; border-collapse: collapse;";
    style = style + "padding: 2px 3px;text-align: center;}";
    style = style + "</style>";

    // CREATE A WINDOW OBJECT.
    var win = window.open('', '', 'height=700,width=700');
 	var body = "";
 
	body = "<html lang='ar' dir='rtl'>" + "<head>" + "<title></title> " + "</head> " + "<body>    "
			+ "		<table border= '0'  cellspacing= '0'  cellpadding= '0'  style= 'width: 100%; font-family: Calibri;font-size: 18px' >    "
			+ "        	<tr> " + "            	<td></td>    " + "            </tr>    "
			+ "            <tr>"
			+ "            	<td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +   
			+ "<br/>" + "المملكة العربية السعودية" + "<br/>"
			+ "وزارة الشؤون البلدية والقروية" +

			"                </td>" + "			</tr>" + "            <tr>"
			+ "            <td style= 'padding: 10px 20px 10px 20px; text-align: right;' >  "
			+ "            	<table border= '0'  style= ' width: 100%; font-family:Calibri;font-size: 16px' > "
			+ "                  <tbody style= 'background-color: #efefef; line-height: 30px;' >   "
			+ "                  	<tr>  "
			+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >  "
			+ "                            	<b>رقم المعاملة</b>  " + "                        </td> "
			+ "                        <td style= 'padding: 0px 20px; text-align: right; text-align: right;'  > " + REFERENCE_NUMBER + " </td> "
			+ "                    </tr>" + "                    <tr>      "
			+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >"
			+ "                            	<b>من الجهة</b>      " + "                        </td> "
			+ "                        <td style= 'padding: 0px 20px; text-align: right;' > " + TRANSFER_FROM_DEPT_AR + " </td> "
			+ "                    </tr>" + "                    <tr>    "
			+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >  "
			+ "                            	<b>إلى الجهة</b>  " + "                        </td> "
			+ "                        <td style= 'padding: 0px 20px; text-align: right;' > "
			+ TRANSFER_RECIPIENT_AR + "</td> " + "                    </tr>"
			+ "                    <tr>    "
			+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' > "
			+ "                            	<b>الموضوع</b> " + "                        </td> "
			+ "                            	<b> </b> " + "                        </td> "
			+ "                        <td style= 'padding: 0px 20px; text-align: right;' >" + LABEL + "</td>"
			+ "                    </tr>" + "                    <tr>       "
			+ "                        <td style= 'background-color: #efefef;width:100px;padding: 0px 20px' >"
			+ "                            	<b>تاريخ المعاملة</b>          "
			+ "                        </td> " + "                        <td style= 'padding: 0px 20px; text-align: right;' > "
			+ TRANSFER_DATE + " </td> " + "                    </tr>" + "               </tbody>  "
			+ "          </table>    " + "       </td>    " + "    </tr>   " + "    <tr>   "
			+ "    		<td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >"
 			+   "     <br/><br />سجل الاحالات   " + "            </td>    "
			+ "     </tr>  " + "		</table> " + "</body> " + "</html>";
    win.document.write('<htmllang=ar dir=rtl><head>');
    win.document.write('<title>سجل المعاملات  فى الامانة</title>');   // <title> FOR PDF HEADER.
    win.document.write(style);          // ADD STYLE INSIDE THE HEAD TAG.
    win.document.write('</head>');
    win.document.write('<body>');
    win.document.write(body);
    win.document.write(sTable);         // THE TABLE CONTENTS INSIDE THE BODY TAG.
    win.document.write('</body></html>');
	
    win.document.close(); 	// CLOSE THE CURRENT WINDOW.

    win.print();    // PRINT THE CONTENTS.
}
 
 

/**
 * @author: JMS
 * Delete Linked Correspondence
 */
 
