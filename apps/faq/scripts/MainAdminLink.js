function init(){
vURL = "ShowPage?Template=/apps/faq/templates/frmFaq.htm";
window.open(vURL, "configurationMainTarget");
}

function SearchAndList(){
vURL = "ShowPage?Template=/apps/faq/templates/Search/frmSearchAndList_faq.htm&TableName=CSFAQ&DBName=dPortal&UseFM=yes&ContextParams=R.LIST.OrderBy=RELEVANCE";
window.open(vURL, "main");
}

function addnew(){
vURL = "ShowPage?Template=/apps/faq/templates/Records/frm_add_faq.htm";
window.open(vURL, "configurationMainTarget");
}

function showRec(code){

vURL = "ShowPage?Template=/apps/faq/templates/Records/frmRecord.htm&TableName=CSFAQ&DBName=dPortal&Code="+code;
window.open(vURL, "recordView");
}