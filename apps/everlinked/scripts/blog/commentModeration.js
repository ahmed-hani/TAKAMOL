var isIE = window.ActiveXObject ? true : false;
var defSearch = " ${tr.Search}...";

	function showTR(id1,id2,_type){
	
		var obj=document.getElementById(id1);
		var obj2=document.getElementById(id2);
		if(obj.style.display=="none"){
			obj.style.display="";
			if(_type=="comment"){
				if(isIE){
					obj2.setAttribute("className","MsgHd HdSel")
				}else{
					obj2.setAttribute("class","MsgHd HdSel")
				}
			}else{
				if(isIE){
					obj2.setAttribute("className","MsgHd Rt HdSel")
				}else{
					obj2.setAttribute("class","MsgHd Rt HdSel")
				}
			}
		}else{
			obj.style.display="none";
			if(_type=="comment"){
				if(isIE){
					obj2.setAttribute("className","MsgHd HdUnSel")
				}else{
					obj2.setAttribute("class","MsgHd HdUnSel")
				}
			} else {
				if(isIE){
					obj2.setAttribute("className","MsgHd Rt HdUnSel")
				}else{
					obj2.setAttribute("class","MsgHd Rt HdUnSel")
				}
			}
		}
		
	}
	
	function reject(){
		alert('rejected!')
	}
	
	function approve(){
		alert('approved!')
	}
	
	function getUrlViewDoc(extension,docURI,dockey) {
    var url = 'ShowPage?UseFM=yes&Template=apps/everlinked/templates/document/frmAis.htm&Location=' + docURI + '&Scale=FULLWIDTH';
    var page = "1";
    switch (extension) {
      case "SVG" :
        url += '&Format=application/pdf';
      case "SVG" :
      case "PDF" :
      case "TIF" :
    }
    url += "&Page="+ page;


    switch (extension) {
      case "MOV" :
      case "AVI" :
      case "WMA" :
        url = "GetVideo?UniqueKeyValue="+ docKey;
      break;

      }

    openNewWindow("${tr.DocumentView}",url,false,'',800);  
    return url;
  }

