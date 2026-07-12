var librairies = "<script type='text/javascript' LANGUAGE='JavaScript' SRC='ShowPage?Template=../scripts/xmlextras.js&ContentType=text/javascript&UseFM=yes'></script>";
librairies += "<script type='text/javascript' LANGUAGE='JavaScript' SRC='ShowPage?Template=/apps/capture/scripts/common.js&ContentType=text/javascript&UseFM=yes'></script>";
librairies += "<script type='text/javascript' LANGUAGE='JavaScript' SRC='ShowPage?Template=/apps/capture/scripts/header.js&ContentType=text/javascript&UseFM=yes'></script>";

document.write(librairies);

var forms = "<form id='Form_GetNewJob' name='Form_GetNewJob' method='POST' action='Capture' target='targetSubMenu' style='display:none;'>"; 
forms += "<input id='Action' name='Action' type='hidden' value='Build' />";
forms += "<input id='Cmd' name='Cmd' type='hidden' value='GetNewJob' />";
forms += "<input id='Name' name='Name' type='hidden' value='' />";
forms += "<input id='Confirm' name='Confirm' type='hidden' value='true' />";
forms += "<input id='FM' name='FM' type='hidden' value='yes' />";
forms += "<input id='Template' name='Template' type='hidden' value='/apps/capture/templates/jobcreation'/>";
forms += "</form>";
      
document.write(forms);      
      
      
      
      
    
