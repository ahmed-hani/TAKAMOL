var isIE = window.ActiveXObject ? true : false;
var defSearch = "${tr.Search}...";

function init( oneblog){
var tb = new Ext.Toolbar("toolbar");	
if(${right}==1 || ${right}==2){
	tb.addButton({text: "${tr.Delete}", icon: "apps/everlinked/images/delete.gif", cls: "x-btn-text-icon",handler:deleteBlog});
}
	tb.addButton({text: "${tr.Refresh}", icon: "apps/everlinked/images/table_refresh.png", cls: "x-btn-text-icon",handler:function(){document.location=location}});
}

function search(event) {
  var ret = true;
  if (event == undefined) {
    event = window.event;
  }


  if (event.keyCode == 13) {
   doSearch();
   ret=false;
  }
 return ret;
}

function clearSearchText(ele) {
	if (ele.value == defSearch) {
		ele.value="";
	}
}

function resetSearchText(ele) {
	if (ele.value == "") {
		ele.value=defSearch;
	}
}

 String.prototype.trim = function () {
    return this.replace(/^\s*/, "").replace(/\s*$/, "");
}

	function doSearch(npage){
		eleSearch = $("q");
		var strSearch = eleSearch.value;
		var frm =document.forms['work'];
		var defCategory=$("select_category").value
		
		frm.CategoryId.value=defCategory;
		if (strSearch != defSearch){
			val=eleSearch.value;
			frm.keys.value=val;
		}
		if(npage){
			frm.page.value=npage;
		}
		if($("input_MaxRows")){
			frm.l_max.value=$("input_MaxRows").value;
		}
		if($("select_Moderation")){
			frm.ModCategory.value=$("select_Moderation").value;
		}
		frm.action.value="searchBlog"
		frm.Template.value="apps/everlinked/templates/blog/listBlogs.htm"
		frm.submit();
		
	}


function newComment(parentId,isSubCmnt,blogId){
	var subject = document.getElementById(blogId+'_subject').getAttribute('csSubject');
	var title = escape(subject);
	var sUrl="ShowPage?SpaceId=${SpaceId}&isComment=true&isSubComment="+isSubCmnt+"&blogId="+blogId+"&parentId="+parentId
	sUrl += "&subject= RE:"+title+"&Template=apps/everlinked/templates/blog/newBlog.htm&UseFM=yes"
	openNewWindow('${tr.NewComment}',sUrl,false,'icon_add',700,400);
}
	
function changeImage(row,mode,msgType){
		var chk=document.getElementById("chk_"+row+"_"+msgType);
		var img=document.getElementById("img_"+row+"_"+msgType);
	
		if(mode=="out"){
			if(!chk.checked){
			img.style.display="";
			chk.style.display="none";
			}
		}else{
			if(!chk.checked){
			img.style.display="none";
			chk.style.display="";
			}
		}
	}
	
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
	
	function listByCategory(obj,fromSearch){
		var categoryId = obj.value;
		if(categoryId == "") {
			categoryId="-1";
		}
		var frm=document.forms["work"];
		if(fromSearch == "true"){
			frm.action.value="searchBlog"
		}else{
			frm.action.value="searchBlog"
		}
		frm.CategoryId.value=categoryId;
		frm.keys.value=$("q").value
		frm.Template.value="apps/everlinked/templates/blog/listBlogs.htm"
		frm.submit();
	}

	function getUrlViewDoc(extension,docURI,dockey) {
    var url = 'ShowPage?UseFM=yes&Template=Templates/ais/frmAis.htm&Location=' + docURI + '&Scale=FULLWIDTH';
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

function getPage(npage){
	var defCategory=document.getElementById('select_category').value
	var frm=document.forms['work'];
	frm.CategoryId.value=defCategory;
	frm.Template.value="apps/everlinked/templates/blog/listBlogs.htm"
	
	if(npage){
	frm.page.value=npage;
	}
	if($("input_MaxRows")){
	frm.l_max.value=$("input_MaxRows").value;
	}
	frm.action.value="searchBlog";
	frm.submit();
}

	function verifyNumeric(event,fromSearch) {
	  var ret = false;
	  if (event == undefined) {
		event = window.event;
	  }
	  if (event.keyCode == 13) {
		if(fromSearch=="true"){
			doSearch(1);
		}else {
			getPage(1)
		}
	  }
	  else if (event.keyCode == 8) {
		ret = true;
	  }
	  else {
		var obj = $("input_MaxRows");
		var filter = '0123456789';
		if (obj.value == "")
		  filter = '123456789';
		var charCode = -1;
		if (document.all) {
		  charCode = event.keyCode;
		}
		else {
		  charCode = event.charCode;
		}
		if (filter.indexOf(String.fromCharCode(charCode))>-1) {
			ret =true;
		}
	  }
	  return ret;
	}

	function deleteBlog() {
	
	var frm = document.forms["work"];
	var result=$("Frm_MsgTable")
	var xml="<?xml version='1.0' encoding='UTF-8'?>"
	xml +="<Messages>\n"
	var msgTitles="";
	if(result){
		var rows=result.getElementsByTagName("input");
		var cp=0;
		for(i=0;i<rows.length;i++){
			if(rows[i].checked){
			cp++;
				var msgId=rows[i].getAttribute("uid")
				var msgType=rows[i].getAttribute("mType");
				var msgTitle=rows[i].getAttribute("bTitle");
				/*  if(msgType == "blog"){
								
					var keys="ELopen(event,'Blog',"+msgId
					var url="ELUtilities?Service=gen&action=Search&type=Wiki&keys="+keys+"&searchType=SQL"
					var retemp = SendXmlHttp(url);
					var xmlDoc = XmlDocument.create();
					xmlDoc.loadXML(retemp);
					var wikiCount=xmlDoc.getElementsByTagName("SearchResult")[0].getAttribute("count_wiki")
					if(wikiCount != "0"){
						var wikiTitles="";
						for(var j=0;j<xmlDoc.getElementsByTagName("WikiPagesImpl").length;j++){
							if(wikiTitles == ""){
								wikiTitles = ESdecode(xmlDoc.getElementsByTagName("WikiPagesImpl")[j].getElementsByTagName("title")[0].getAttribute("jsValue"));//.firstChild.nodeValue
							}else{
								wikiTitles += ","+ESdecode(xmlDoc.getElementsByTagName("WikiPagesImpl")[j].getElementsByTagName("title")[0].getAttribute("jsValue"));//.firstChild.nodeValue
							}
							if(msgTitles == ""){
								msgTitles = ESdecode(msgTitle);
							}else{
								msgTitles += ","+ESdecode(msgTitle);
							}
						}
					}else{
						xml += "<Message type='"+msgType+"' id='"+msgId+"' />\n"	
					}
				}else{
					xml += "<Message type='"+msgType+"' id='"+msgId+"' />\n"
				}*/
				xml += "<Message type='"+msgType+"' id='"+msgId+"' />\n"
			}
		}
		xml +="</Messages>"
		
		if(cp==0){
			alert("${tr.YouMustSelectACheckbox}");
			return;
		}
		if(confirm("${tr.AreYouSureYouWantToDeleteTheSelectedMessages}")){
			if(msgTitles != ""){
				alert("${tr.YouCannotDeleteTheFollowingItem(s)} "+msgTitles+" ${tr.It/TheyIs/AreReferencedByTheWikiPage(s)}"+wikiTitles)
			}			
			frm.xmlMessages.value = xml;
			frm.action.value="deleteBlog";
			frm.Template.value = "apps/everlinked/templates/blog/listBlogs.htm";
			frm.submit();
		}
	}	
}
//moderation functionalities
function approve(commentId){
	var url = "ELUtilities?Service=Blog&action=setModeration";
		url += "&commentIds=" + commentId;
		url += "&SpaceId=${SpaceId}";
		url += "&Moderation=approve";
		var xmlHttp = XmlHttp.create();
		xmlHttp.open('POST', url, true);
		xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
		xmlHttp.setRequestHeader('charset', 'UTF-8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		 xmlHttp.onreadystatechange = function () {
		  if (xmlHttp.readyState == 4) {
		  if ( xmlHttp.responseText.toUpperCase().indexOf("DONE") != -1 ){
		       document.getElementById("div_approve_"+commentId).style.display = "none";
		       document.getElementById("div_reject_"+commentId).style.display = "";
			   document.getElementById("div_error_"+commentId).style.display = "none";
			   document.getElementById("img_status_"+commentId).src="icons/icon16/flag_green.gif";
		  }else if ( xmlHttp.responseText.toUpperCase().indexOf("ERROR") != -1 ){
			 document.getElementById("div_error_"+commentId).style.display = "";

			}
		  }
		}
		xmlHttp.send(null);
}

function reject(commentId){
	var url = "ELUtilities?Service=Blog&action=setModeration";
		url += "&commentIds=" + commentId;
		url += "&SpaceId=${SpaceId}";
		url += "&Moderation=reject";
		var xmlHttp = XmlHttp.create();
		xmlHttp.open('POST', url, true);
		xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
		xmlHttp.setRequestHeader('charset', 'UTF-8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		 xmlHttp.onreadystatechange = function () {
		  if (xmlHttp.readyState == 4) {
		  if ( xmlHttp.responseText.toUpperCase().indexOf("DONE") != -1 ){
		       document.getElementById("div_approve_"+commentId).style.display = "";
		       document.getElementById("div_reject_"+commentId).style.display = "none";
			   document.getElementById("div_error_"+commentId).style.display = "none";
			   document.getElementById("img_status_"+commentId).src="icons/icon16/flag_red.gif";
		  }else if ( xmlHttp.responseText.toUpperCase().indexOf("ERROR") != -1 ){
			 document.getElementById("div_error_"+commentId).style.display = "";

			}
		  }
		}
		xmlHttp.send(null);
}
function submitModeration(){
	var modAction = document.getElementById("select_Moderation_Action").value;
	if(modAction.length > 0){
		var form = document.forms.frmsetModeration;
		eleSearch = $("q");
		var strSearch = eleSearch.value;
		if (strSearch != defSearch){
			val=eleSearch.value;
			form.keys.value=val;
		}
		form.Moderation.value = modAction;
		var commentIds = "";
		var inputs = document.getElementById('Frm_MsgTable').getElementsByTagName('INPUT');
		for(var i = 0 ; i < inputs.length ; i++){
			var type = inputs[i].type;
			if(type == "checkbox"){
				if(inputs[i].checked){
				   if(commentIds.length == 0){
						commentIds += inputs[i].getAttribute("uid");
					}else{
						commentIds += "," + inputs[i].getAttribute("uid");
					}
				}
			}
		}
		form.commentIds.value = commentIds;
		form.l_max.value=document.getElementById("input_MaxRows").value;
		//alert(commentIds);
		if(commentIds.length == 0){
			alert("${tr.PleaseChooseAComment}");
		}else{
			form.submit();
		}
	}
}