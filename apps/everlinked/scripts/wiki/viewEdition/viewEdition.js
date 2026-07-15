var ids,lbs,_ISLEAVING=false;
var _LOCKUSER;
function loadDiv(sURL,callback,bAsync,data)
{
	var rtVal = "";
	if (bAsync == null)
					bAsync = false;
	var xmlHttp = XmlHttp.create();
	xmlHttp.open("GET", sURL, bAsync);
	xmlHttp.setRequestHeader("Cache-Control", "no-cache");
	xmlHttp.setRequestHeader("Pragma", "no-cache");
	if(bAsync){
		xmlHttp.onreadystatechange = function () {
			if (xmlHttp.readyState == 4){
				if(callback){
					if(data){
						callback(xmlHttp.responseText,data)
					}else{
						callback(xmlHttp.responseText)
					}
				}
			}
		}
	}
	var LikeNetScape = /Netscape/i;
	if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1)
	{
		xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
		xmlHttp.setRequestHeader('charset','UTF8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		xmlHttp.send(null);
	}
	else
	{
		xmlHttp.setRequestHeader("If-Modified-Since", "Sat, 1 Jan 2000 00:00:00 GMT");
		xmlHttp.setRequestHeader('charset', 'UTF-8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		xmlHttp.send();
	}
	if (!bAsync)
		rtVal = xmlHttp.responseText;

	return rtVal;
}

function $(id){return document.getElementById(id);}

function openHistory(wiki){
	if(ids&&lbs){
		var hisIDs="";
		var hisLBs="";
		if(id>0){
			var hisIDs=ids[0];
			var hisLBs=lbs[0];
			for(i=1;i<id;i++){
				hisIDs+="#sep#"+ids[i];
				hisLBs+="#sep#"+lbs[i];
			}
		}
		document.forms.send.history_ID.value=hisIDs;
		document.forms.send.history_TITLE.value=hisLBs;
		openWiki(ids[id])
	}
}
function clearSearch(){
	document.forms.frmSearch.search.value = "";
	document.forms.frmSearch.searchBy.value = "chbxTitle;chbxContent;";
	fSearch();
}

function removeFilter(){
	document.forms.frmSearch.search.value = "";
	document.forms.frmSearch.searchBy.value = "chbxTitle;chbxContent;";
	document.forms.frmSearch.author.value = "";
	document.forms.frmSearch.category.value = "";
	document.forms.frmSearch.archiveDate.value = "";
	document.forms.frmSearch.selected.value = "-1";
	document.forms.frmSearch.SpaceId.value = _SPACEID;
	fSearch();
}

function search(event) {
	var ret = true;
	if (event == undefined) {
		event = window.event;
	}

	if (event.keyCode == 13) {
		searchKeys($("txt_search").value)
		ret=false;
	}
	return ret;
}
function validateSearchBtn(){

if($("txt_search").value!=""){
		$("btn_search").disabled=false;
	}else{
		$("btn_search").disabled=true;
	}
}
function clearSearchText(ele) {
	if (ele.value == defSearch) {
		ele.value="";
	}
}

function resetSearchText(ele) {
	if (ele.value == "") {
		ele.value=defSearch;
		$("btn_search").disabled=true;
	}
}

function checkSearchBy(id1,id2,id3){
	if(!document.getElementById(id1).checked && !document.getElementById(id2).checked){
		document.getElementById(id3).checked = true;
	}
}

function searchKeys(keys){
	var isConnected = checkSession();
	if(isConnected){
		if(keys != defSearch){
			var searchBy = "";
			if(document.getElementById("chbxTitle").checked){
				searchBy += "chbxTitle;"
			}
			if(document.getElementById("chbxContent").checked){
				searchBy += "chbxContent;"
			}
			if(document.getElementById("chbxHistory").checked){
				searchBy += "chbxHistory;"
			}
			document.forms.frmSearch.searchBy.value=searchBy;
			document.forms.frmSearch.search.value=escape(keys);
			document.forms.frmSearch.SpaceId.value=_SPACEID;
			fSearch();
		}
	}
}

function searchAuthors(author){
	var isConnected = checkSession();
	if(isConnected){
		document.forms.frmSearch.author.value=author;
		document.forms.frmSearch.SpaceId.value=_SPACEID;
		fSearch();
	}
}

function searchArchive(archive){
	var isConnected = checkSession();
	if(isConnected){
		document.forms.frmSearch.archiveDate.value=archive;
		document.forms.frmSearch.SpaceId.value=_SPACEID;
		fSearch();
	}
}

function searchCat(catids){
	var isConnected = checkSession();
	if(isConnected){
		document.forms.frmSearch.category.value=catids;
		document.forms.frmSearch.selected.value=catids;
		document.forms.frmSearch.SpaceId.value=_SPACEID;
		fSearch();
	}
}

function fSearch(){

	document.forms.frmSearch.submit();

	showLoading('main');
}

function fSend(){
	showLoading('main');
}

function showLoading(divid){
	if($(divid)){
		$(divid).innerHTML="<table width='100%' height='100%' ><tr><td align='center'><img src='apps/everlinked/css/images/default/shared/blue-loading.gif'></td></tr></table>";
	}
}

function showPage(pageNbr){
	document.forms.frmSearch.recordInPage.value = $('recInPage').value;
	document.forms.frmSearch.CurrentPage.value = pageNbr;
	fSearch();
}

function showPrevPage(currentPage,nbrOfPages){
	currentPage--;
	if(currentPage > 0){
		showPage(currentPage);
	}
}

function showNextPage(currentPage,nbrOfPages){
	currentPage++;
	if(currentPage <= nbrOfPages){
		showPage(currentPage);
	}
}

function changeRecPerPage(count){
	document.forms.frmSearch.recordInPage.value = count;
	fSearch();
}

function openWindow(url,title,width,height){
	var left =(screen.width - width)/2;
	var top  = (screen.height - height)/2;
	var wd;

	var features = 'left=' +left+ ',top='+ top;
	features+= ',width=' + width + ',height=' + height;
	features+= ',toolbar=no,menubar=no,status=no,scrollbars=yes,resizable=no';

	wd =  window.open(getBaseHref()+url, title, features);
	wd.focus();
	return wd;
}
function openNewWikiWindow(url,title,width,height){
	var left =(screen.width - width)/2;
	var top  = (screen.height - height)/2;
	var wd;

	var features = 'left=' +left+ ',top='+ top;
	features+= ',width=' + width + ',height=' + height;
	features+= ',toolbar=no,menubar=no,status=no,scrollbars=no,resizable=yes';

	wd =  window.open(getBaseHref()+url, title, features);
	wd.focus();
	return wd;
}
function openNormalWindow(url,title,width,height){
	var left =(screen.width - width)/2;
	var top  = (screen.height - height)/2;
	var wd;


	wd =  window.open(getBaseHref()+url, title);
	wd.focus();
	return wd;
}
function showVersion(url) {
    var title = this.title;
    var width = 700;
    var height = 300;

    var left =(screen.width - width)/2;
    var top  = (screen.height - height)/2;
    var wd;

	if (window.showModalDialog) {
		var features = 'dialogHeight:' + height + 'px';
		features += ';dialogLeft:' + left + 'px';
		features += ';dialogTop:' + top + 'px';
		features += ';dialogWidth:' + width + 'px';
		features += ';status:no';
		features += ';resizable:yes';
		features += ';help:no';
		var ret= window.showModalDialog(url, "", features);
    } else {
		var features = 'left=' +left+ ',top='+ top;
		features+= ',width=' + width + ',height=' + height;
		features+= ',toolbar=no,menubar=no,status=no,resizable=yes,modal=yes';
		window.onclick = checkFocus;
		wd = window.open(getBaseHref()+surl, title, features);
    }
}

function compareVersions(VersionId,CurrentId) {
	var olderVersion;
	var currentVersion;
	var isInternetExplorer = window.ActiveXObject ? true : false;
	if (isInternetExplorer){
		olderVersion = document.getElementById('div_versiont_'+VersionId);
		currentVersion = document.getElementById('div_currentt_'+CurrentId);
	}else{
		olderVersion = document.getElementById('div_versionp_'+VersionId);
		currentVersion = document.getElementById('div_currentp_'+CurrentId);
	}
	var text1 = olderVersion.innerHTML;

	var text2 = currentVersion.innerHTML;
	openWindow("","${tr.CompareVersions}",900,500);
	var frm = document.forms.compare;
	frm.target="${tr.CompareVersions}";
	frm.Text1.value = text1;
	frm.Text2.value = text2;
	frm.Template.value = "apps/everlinked/templates/wiki/viewEdition/viewComparison.htm";
	frm.submit();
}
function askConfirm(){
	var isConnected = checkSession();
	var needUnlock=true;
	if(isConnected){
		if(!_ISLEAVING){
			//check if the article is locked by another user, if yes do nothing
			var status = checkLocked();
			if(status=="lockedbyThisUser"){
				if(CKEDITOR.instances.wiki_content.checkDirty()){
					if(confirm("${tr.ChangesHaveBeenMadeInThisArticle,DoYouWantToSaveThoseChanges?}")){
						fUpdate();
						needUnlock=false;
					}
				}
				if(needUnlock&&confirm("${tr.DoYouWishToUnlockThisArticle?}")){
					unlockArticle();
				}
				_ISLEAVING = true;
			}
		}
	}
}

function checkLocked(){
	var url="ELUtilities?Service=Wiki&action=checkLocked&wikiID="+_WIKIID;
	var retemp = SendXmlHttp(url);
	var xmlDoc = XmlDocument.create();
	try{
		xmlDoc.loadXML(retemp);
		var root=xmlDoc.getElementsByTagName('el')[0]
		var result=root.getElementsByTagName('Result')[0]
		_LOCKUSER=result.getAttribute('lockuser')
	}catch(e){
		alert(e.message);
	}
	return result.firstChild.nodeValue;
}

function unlockArticle(){
	var isConnected = checkSession();
	if(isConnected){
		var url="ELUtilities?Service=Wiki&action=unlockArticle&wikiID="+_WIKIID;
		var retemp = SendXmlHttp(url);
		var xmlDoc = XmlDocument.create();
		try{
			xmlDoc.loadXML(retemp);
		}catch(e){
			alert(e.message);
		}
		_ISLEAVING = true;
	}
}

function lockArticle(){
	var isConnected = checkSession();
	if(isConnected){
		var url="ELUtilities?Service=Wiki&action=lockArticle&wikiID="+_WIKIID;
		var retemp = SendXmlHttp(url);
		var xmlDoc = XmlDocument.create();
		try{
			xmlDoc.loadXML(retemp);
		}catch(e){
			alert(e.message);
		}
		_ISLEAVING = true;
	}
}

function DeleteWiki(){
	var isConnected = checkSession();
	if(isConnected){
		var asklock = checkLocked();
		if(asklock=="lockedbyThisUser"){
			if(confirm("${tr.AreYouSureYouWantToDeleteThisArticle?}")){
				var url="ELUtilities?Service=Wiki&action=deleteWiki&wikiID="+_WIKIID;
				var retemp = SendXmlHttp(url);
				var xmlDoc = XmlDocument.create();
				try{
					xmlDoc.loadXML(retemp);
					var root=xmlDoc.getElementsByTagName('el')[0]
					var result=root.getElementsByTagName('Result')[0]
					if(result.firstChild.nodeValue!="done"){
						alert(result.firstChild.nodeValue);
					}else{
						_ISLEAVING=true;
						window.open(getBaseHref()+"cws/wiki/"+_SPACENAME, "_self")   ;
						return  true;
					}
				}catch(e){
						alert(e.message);
					}
				return false;
			}
		}else if(asklock=="lockedbyanotheruser"){
			alert("${tr.ThisArticleIsLockedByAnotherUser} ("+_LOCKUSER+"), ${tr.ItCannotBeDeleted}")
			//window.open (getBaseHref()+"cws/wiki/"+_SPACEID+"/"+_WIKICODE,"_self");
		}
	}
}

function verifyNumeric(event) {
	var ret = false;
	if (event == undefined) {
		event = window.event;
	}
	if (event.keyCode == 13) {
		changeRecPerPage($('recInPage').value);
	}
	else if (event.keyCode == 8) {
		ret = true;
	}
	else {
		var obj = document.getElementById('recInPage');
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

function ELopen(module,objectId,subObjectId){
	switch (module){
		case "Blog":openURL("ELUtilities?Service=Blog&action=viewBlog&Template=apps/everlinked/templates/blog/listBlogs.htm&BlogId="+objectId+"&UseFM=yes&fromSummary=true",'${tr.ViewBlog}');break;
		case "Events":openURL("ELUtilities?Service=Events&action=update&EventId="+objectId+"&Template=apps/everlinked/templates/events/add.htm",'${tr.UpdateEvent}');break;
		case "Tasks":openURL("ShowPage?id="+objectId+"&object=TasksImpl&Service=Tasks&Template=apps/everlinked/templates/frm_update.htm",'${tr.ModifyTask}');break;
		case "Wiki":openLink(objectId);break;
		default:alert("no Action For The Module "+module);break;
	}
}

function openURL(url,name){
	var left = (screen.width - 850)/2;
	var top = (screen.height - 515)/2;
	var wd;

	var features = 'left=' +left+ ',top='+ top;
	features+= ',width=850,height=515';
	features+= ',toolbar=no,menubar=no,status=no,scrollbars=yes,resizable=yes';

	wd =  window.open(getBaseHref()+url, "", features);
	wd.focus();
}

function openModeByAdmin(spaceid,wikicode,viewMode,lockdate,lockuser,fullname){
	var isConnected = checkSession();
	if(isConnected){
		if(confirm("${tr.ThisArticleIsLockedByAnotherUser}("+fullname+"), ${tr.IfYouPressOK,ThisUserWillNotBeAbleToApplyHisChanges,DoYouWantToContinue?}")){
			openMode(spaceid,wikicode,viewMode,lockdate,lockuser)
		}
	}
}

function openMode(spaceid,wikicode,viewMode,lockdate,lockuser){
	var isConnected = checkSession();
	if(isConnected){
		document.forms.navigation.action="cws/wiki/"+spaceid+"/"+wikicode;
		document.forms.navigation.mode.value=viewMode;
		document.forms.navigation.lockDate.value=lockdate;
		document.forms.navigation.lockUser.value=lockuser;
		document.forms.navigation.submit();
	}
}
function openWiki(spaceid,wikicode,title,wikiID){

	if(document.getElementById('history_info')!=null){
		var history=document.getElementById('history_info').innerHTML;
		//alert("oldHistorybefore:"+history)
		history=history.replace(/<HISTORY>/g,"");
		history=history.replace(/<\/HISTORY>/g,"");

		//alert("oldHistory:"+history)
		var LikeNetScape = /Netscape/i;
		var strxml=''
			strxml+='<HISTORY>'
			if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1){
				var sId = "<id>" + wikiID + "</id>";
			}else{
				var sId = "<ID>" + wikiID + "</ID>";
			}
				if(history.indexOf(sId)==-1){
					strxml+=history;
					strxml+='<HIST>'
					strxml+= '<SPACEID>'
					strxml+= spaceid
					strxml+= '</SPACEID>'
					strxml+= '<CODE>'
					strxml+= wikicode
					strxml+= '</CODE>'
					strxml+='<DESC>'
					strxml+=title
					strxml+='</DESC>'
					strxml+='<ID>'
					strxml+=wikiID
					strxml+='</ID>'
					strxml+='</HIST>'
				}else{
					history = history.substring(0,history.indexOf(sId) + sId.length + '</hist>'.length);
					strxml+=history;
				}

			strxml+='</HISTORY>'
		//alert("NewHist:"+strxml)
		document.forms.navigation.action="cws/wiki/"+spaceid+"/"+wikicode;
		document.forms.navigation.historyXml.value=strxml;
		document.forms.navigation.submit();

	}else{
		window.open (getBaseHref()+"cws/wiki/"+spaceid+"/"+wikicode,"_self");
	}
}
function initNavigation(){
	var objNav=document.getElementById("history_info");
	var LikeNetScape = /Netscape/i;
	if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1){
		hist="hist";
		spaceid="spaceid";
		code="code";
		desc="desc";
		id="id";
	}else{
		hist="HIST";
		spaceid="SPACEID";
		code="CODE";
		desc="DESC";
		id="ID";
	}
	if(objNav){
		if(objNav.innerHTML!=""){
			var xmlobject = XmlDocument.create();
			xmlobject.loadXML(objNav.innerHTML);
			var hists=xmlobject.getElementsByTagName(hist);
			var historyHtm="";
			var mainPage="<a class='more-link' href='cws/wiki/"+_SPACENAME+"'>${tr.MainPage}</a>";
			var imgArr=" <img src='apps/core/images/pages/pres_arrow.gif' height='10'/> ";
			if(hists.length!=0){
				for(var i=0;i<hists.length;i++){
					var articleSpaceID =hists[i].getElementsByTagName(spaceid)[0].firstChild.nodeValue;
					var articleCode =hists[i].getElementsByTagName(code)[0].firstChild.nodeValue;
					var articleTitle =hists[i].getElementsByTagName(desc)[0].firstChild.nodeValue;
					var articleID =hists[i].getElementsByTagName(id)[0].firstChild.nodeValue;
					var link="<a class='more-link' href='javascript:openWiki("+articleSpaceID+",\""+articleCode+"\",\""+escape(escape(articleTitle))+"\",\""+articleID+"\")'>"+articleTitle+"</a>";
					if(i==0){
						if(hists.length==1){
							historyHtm=mainPage
							historyHtm+=imgArr
							historyHtm+=articleTitle;
						}else{
							historyHtm=mainPage
							historyHtm+=imgArr
							historyHtm+=link;
						}
					}else {
						if(i==hists.length-1){
							historyHtm+=imgArr+articleTitle;
						}else{
							historyHtm+=imgArr+link;
						}
					}
				}
				$("navigation-bar").innerHTML="<b>${tr.Location} : </b>"+historyHtm;
				$("navigation-bar").style.display="block";
				document.forms.navigation.historyXml.value=objNav.innerHTML;
			}
		}
	}
}
function getBaseHref(){
 	var base=""
 	var thebase = document.getElementsByTagName("base");
	if(thebase.length>0){
		base=thebase[0].href ;
	}
	return  base;
}
function openNewWiki(){

	openNewWikiWindow("ELUtilities?SpaceId="+_SPACEID+"&Service=Wiki&action=newWiki&removeSysCat=false&Template=apps/everlinked/templates/wiki/viewEdition/newWiki.htm&doReload=yes&UseFM=yes",'reply',800,520);
}
function reload(){
	document.location.href=document.location.href;
}
function initSpaceNameDesc(){
			var nameDesc="&nbsp;&nbsp;<span style='font-size:200%;width:100%; text-align:left;'>"+_SPACENAME+"</span>";
			nameDesc+=" <br> <img class='quoteleft' src='apps/everlinked/images/quote_left.png'/> ";
			nameDesc+=_SPACEDESCRIPTION;
			nameDesc+=" <img class='quoteright' src='apps/everlinked/images/quote_right.png'/> ";
			document.getElementById("spaceNameDec").innerHTML = nameDesc;
}

function addRemoveFavorites(wikiId){
	var isConnected = checkSession();
	if(isConnected){
		var starID="star_"+wikiId;
		if(document.getElementById(starID).src.indexOf("apps/everlinked/images/wiki/WhiteStar.png")>=0){
			addToFavorites(wikiId);
			document.getElementById(starID).title = "${tr.RemoveFromFavorites}";
		}else{
			removeFromFavorites(wikiId);
			document.getElementById(starID).title = "${tr.AddToFavorites}";
		}
	}
}

function addToFavorites(wikiId){
	var isConnected = checkSession();
	if(isConnected){
		var addToFav="ELUtilities?Service=Wiki&action=addToFavorites&wikiID="+wikiId;
		var retemp = SendXmlHttp(addToFav);
		var xmlDoc = XmlDocument.create();
		try{
			xmlDoc.loadXML(retemp);
			var root=xmlDoc.getElementsByTagName('el')[0];
			var result=root.getElementsByTagName('Result')[0];
			if(result.firstChild.nodeValue!="true"){
				alert(result.firstChild.nodeValue);
			}else{
				var starID="star_"+wikiId;
				document.getElementById(starID).src = "apps/everlinked/images/wiki/YellowStar.png";
				loadFavrites();
			}
		}catch(e){
			alert(e);
		}
	}
}
function exportHTML(zip){
	var isConnected = checkSession();
	if(isConnected){
		var all=confirm("${tr.DoYouWantToExportAllTheWikis?}");
		var s=_SPACEID;
		if(all){
			s="";
		}
		if(zip){
			openNormalWindow("ShowPage?SpaceId="+s+"&All="+all+"&sAction=ZIP&Template=apps/everlinked/templates/wiki/viewEdition/exporting.htm",'${tr.ExportHtml}',780,520);

		}else{
			openNormalWindow("ShowPage?SpaceId="+s+"&All="+all+"&sAction=&Template=apps/everlinked/templates/wiki/viewEdition/exporting.htm",'${tr.ExportHtml}',780,520);
		}
	}
}

function removeFromFavorites(wikiId){
	var isConnected = checkSession();
	if(isConnected){
		var addToFav="ELUtilities?Service=Wiki&action=removeFromFavorites&wikiID="+wikiId;
		var retemp = SendXmlHttp(addToFav);
		var xmlDoc = XmlDocument.create();
		try{
			xmlDoc.loadXML(retemp);
			var root=xmlDoc.getElementsByTagName('el')[0];
			var result=root.getElementsByTagName('Result')[0];
			if(result.firstChild.nodeValue!="true"){
				alert(result.firstChild.nodeValue);
			}else{
				var starID="star_"+wikiId;
				document.getElementById(starID).src = "apps/everlinked/images/wiki/WhiteStar.png";
				loadFavrites();
			}
		}catch(e){
			alert(e);
		}
	}
}

	function voteForThisArticle(wikiId, divID){
		var isConnected = checkSession();
		if(isConnected){
			var vote="ELUtilities?Service=Wiki&action=vote&wikiID="+wikiId;
			var retemp = SendXmlHttp(vote);
			var xmlDoc = XmlDocument.create();
			try{
				xmlDoc.loadXML(retemp);
				var root=xmlDoc.getElementsByTagName('el')[0];
				var result=root.getElementsByTagName('Result')[0];
				if(result.firstChild.nodeValue!="true"){
					alert(result.firstChild.nodeValue);
					document.getElementById('btn_vote').disabled=true;
				}else{
					var articles = document.getElementById(divID).getElementsByTagName('input');
					var objVote=document.getElementById('nbOfVotes_'+wikiId);
					var curVote=parseInt(objVote.getAttribute("csVotes"))+1;
					objVote.innerHTML =curVote;
					objVote.setAttribute("csVotes",curVote);
					for(var i =0; i<articles.length; i++){
						var objVote=articles[i];
						var curPoints=parseInt(objVote.getAttribute("csPoints"))-1;
						objVote.value ="${tr.Vote}("+curPoints+")";
						objVote.setAttribute("csPoints",curPoints);
						objVote.title="${tr.YouStillHave} "+curPoints+" ${tr.VotingPointsForThisMonth}"
						if(curPoints==0){
							objVote.disabled=true;
						}
					}
					loadVotes();
				}
			}catch(e){
				alert(e);
			}
		}
	}


	function SendXmlHttp(sURL,sData, bAsync) //it works with FIREFOX and IE
		{
			var rtVal = "";
			if (bAsync == null)
							bAsync = false;
			var xmlHttp = XmlHttp.create();
			xmlHttp.open("POST", sURL, bAsync);
			var LikeNetScape = /Netscape/i;
			if (LikeNetScape.exec(navigator.appName) || navigator.userAgent.indexOf('Opera') != -1)
			{
				xmlHttp.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded'); // Netscape Browser
				xmlHttp.setRequestHeader('charset','UTF8');
				xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
				xmlHttp.send(sData);
			}
			else
			{
				xmlHttp.setRequestHeader('charset', 'UTF-8');
				xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
				xmlHttp.send();
			}
			if (!bAsync)
				rtVal = xmlHttp.responseText;
			return rtVal;
		}

		function fUpdate()
		{
			var isConnected = checkSession();
			if(isConnected){
				var asklock = checkLocked();
				if(asklock=="lockedbyThisUser"){
					var doLock = document.getElementById('check_unlock').checked;
					var title = document.getElementById('input_title').value;
					var catIds = "";
					var Categories = document.getElementById('cat_body').getElementsByTagName('INPUT');
					for (var i = 0 ; i < Categories.length ; i++){
						var catInput = Categories[i];
						if(catInput.checked == true){
							catIds +=catInput.id +"/";
						}
					}

					if(catIds.length == 0){
						alert("${tr.PleaseChooseACategory}")
						return;
					}

					var plainContent =  CKEDITOR.instances.wiki_content.getData();

					if(title.replace(/^\s+|\s+$/g, '') == "" || plainContent.replace(/\<br>/g, '').replace(/\&nbsp;/g, '').replace(/^\s+|\s+$/g, '') == ""){
						alert("${tr.AllFieldsAreMandatory}")
						return;
					}
					plainContent=plainContent.replace(/<script/g,"script");
					plainContent=plainContent.replace(/<\/script/g,"script");
					plainContent=plainContent.replace(/<input/g,"input");
					var sURL="ELUtilities?Service=Wiki&action=modifyWiki&SpaceId="+_SPACEID+"&WikiId="+_WIKIID+"&CATEGORIES_ID="+catIds;
					var strxml=''
						strxml+='<methodCall>'
						strxml+='<methodName>updateWIKI</methodName>'
							strxml+='<param>'
							  strxml+='<value>'
							  strxml+='<struct>'
								strxml+='<member>'
								 strxml+= '<name>Content</name>'
								  strxml+='<value><string><![CDATA['
							strxml+=plainContent;
								  strxml+=']]></string></value>'
							   strxml+= '</member>  '
							   strxml+='<member>'
								 strxml+= '<name>Title</name>'
								  strxml+='<value><string><![CDATA['
							strxml+=title;
								  strxml+=']]></string></value>'
							   strxml+= '</member>  '
							   strxml+='<member>'
								 strxml+= '<name>doLock</name>'
								  strxml+='<value><string><![CDATA['
							strxml+=doLock;
								  strxml+=']]></string></value>'
							   strxml+= '</member>  '
							 strxml+= '</struct>'
							   strxml+= '</value>'
							strxml+='</param>'

						strxml+='</methodCall>'

					var rtVal = "";
					var xmlHttp = XmlHttp.create();

					xmlHttp.open('POST', sURL, false);

					xmlHttp.setRequestHeader('charset', 'UTF-8');
					xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
					xmlHttp.send(strxml);
					rtVal = xmlHttp.responseText;
					_ISLEAVING=true;
					window.open (getBaseHref()+"cws/wiki/"+_SPACEID+"/"+_WIKICODE,"_self");
					return rtVal;
				}else if(asklock=="unlocked"){
					if(confirm("${tr.ThisArticleIsUnlocked,DoYouWantToLockItAndProceed?}")){
						lockArticle();
						fUpdate();
					}
				}else if(asklock=="lockedbyanotheruser"){
					alert("${tr.ThisArticleIsLockedByAnotherUser} ("+_LOCKUSER+"), ${tr.ItCannotBeModified}")
					//window.open (getBaseHref()+"cws/wiki/"+_SPACEID+"/"+_WIKICODE,"_self");
				}
			}
		}

		function onLoad(mode,categories,basehref){
			initSideBar(_SPACEID,categories,_RIGHT);
			initSpaceNameDesc();
			if(mode=='modify'){
				initCKEditor(basehref);
			 }
			initNavigation();
			checkSideBar();
		}

		function initCKEditor(basehref){

			CKEDITOR.replace( 'wiki_content', {
        			toolbar : 'wiki',
        			uiColor : '#CEDFF2',
        			skin:'kama',
        			SPACE_ID:_SPACEID,
        			extraPlugins :"wiki",
        			filebrowserBrowseUrl:getBaseHref()+'ELUtilities?Service=Documents&action=getDocuments&Template=apps/everlinked/templates/blog/viewEdition/blogDocumentsList.htm&SpaceId='+_SPACEID+"&",
        			language : '${se.language}',
        			baseHref : basehref,
   					 on:
			{

			}
			 } );
		}


		function checkUncheck(id){
			if(document.getElementById(id).checked==true){
				document.getElementById(id).checked=false;
			}else{
				document.getElementById(id).checked=true;
			}
		}
		function logOut(){
			var zURL = "logout?redirect=start";
			window.open(getBaseHref()+zURL, '_top');
		}
		function openImport(){
			var isConnected = checkSession();
			if(isConnected){
				openWindow("ShowPage?Template=apps/everlinked/templates/spaces/import.htm&SpaceId="+_SPACEID,'reply',780,500);
			}
		}

		function exportModules(){
			var isConnected = checkSession();
			if(isConnected){
				document.forms.exportXML.SpaceId.value=_SPACEID;
				document.forms.exportXML.submit();
			}
		}


		function loadReferences(code){
			if(loadDiv){
				$("reference_img_"+code).src="apps/everlinked/images/toggle_minus.gif";

				var FIREFOX = /Firefox/i.test(navigator.userAgent);
				if (FIREFOX) {
					$("reference_img_"+code).setAttribute("onclick","hideReferences('"+code+"');");// for FF
				}else{
					$("reference_img_"+code).onclick = function() {hideReferences(code);}; // for IE
				}

				url="ELUtilities?Service=Wiki&action=getReferences&spaceID="+_SPACEID+"&code="+code;
				rd=$("referenced_div_"+code);
				if(rd.style.display == "block"){
				  hideReferences(code);
				}else{
  				rd.style.display="block";
  				if($("referenced_div_"+code).getAttribute("loadReferences")!="true"){
  					loadDiv(url,fillReferences,true,code);
  				}
				}
			}
		}

		function fillReferences(strxml,code){
			try{
				var xmlDoc = XmlDocument.create();
				xmlDoc.loadXML(strxml);
				var wikis=xmlDoc.getElementsByTagName('Wiki');
				var wikiTitles=xmlDoc.getElementsByTagName('title');
				var wikiCodes=xmlDoc.getElementsByTagName('code');
				rd=$("referenced_div_"+code);
				rd.setAttribute("loadReferences", "true");

				var strhtml="<table class='include-table' width='100%'>";
				if(wikis.length==0){
					strhtml+="<tr class='error-div'><td><font>${tr.ThisArticleIsNotReferencedYet}</font></td></tr>"
					strhtml+="<tr align='right'><td><a class='more-link' href=javascript:hideReferences('"+code+"')>[${tr.Hide}]</a></td></tr>"
				}else{

					for(var i=0;i<wikis.length;i++){
						var wikiTitle =wikiTitles[i].firstChild.nodeValue;
						var wikiCode = wikiCodes[i].firstChild.nodeValue;

						strhtml+="<tr><td><li><a id='id_"+wikiCode+"' class='more-link' href='cws/wiki/"+_SPACEID+"/"+wikiCode+"'>"+wikiTitle+"</a></li></td></tr>"
					}
					strhtml+="<tr align='right'><td><a class='more-link' href=javascript:hideReferences('"+code+"')>[${tr.Hide}]</a></td></tr>"
				}

			}catch(e){
				var strhtml="<table width='100%' class='include-table' id='filterTable'>";
				strhtml+="<tr class='error-div'><td><font>${tr.ThisArticleIsNotReferencedYet}</font></td></tr>"
				strhtml+="<tr align='right'><td><a class='more-link' href=javascript:hideReferences('"+code+"')>[${tr.Hide}]</a></td></tr>"
			}
			strhtml+="</table>";
			strhtml+="<hr>";
			rd.innerHTML=strhtml;
		}

		function hideReferences(code){
			$("reference_img_"+code).src="apps/everlinked/images/toggle_plus.gif";
			$("referenced_div_"+code).style.display="none";

			var FIREFOX = /Firefox/i.test(navigator.userAgent);
			if (FIREFOX) {
				$("reference_img_"+code).setAttribute("onclick","loadReferences('"+code+"');");// for FF
			}else{
				$("reference_img_"+code).onclick = function() {loadReferences(code);}; // for IE
			}
		}

		function checkSession() {
			var ret = true;
			var xmlHttp = XmlHttp.create();
			xmlHttp.open('POST', 'ShowPage?Template=apps/ihm/templates/checkConnexion.txt&UseFM=yes' , false);
			xmlHttp.setRequestHeader('charset', 'UTF-8');
			xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
			xmlHttp.send('');
			var userConnected = xmlHttp.responseText;
			if(userConnected.indexOf("guest") != -1){
				alert("${tr.YouAreDisconnected,PleaseConnectFirst}")
				ret=false;
			}
			return ret;
		}

		function setdocLink(ext, uri, id, docname){
			if(!_ISLEAVING){
				if(docname == "none"){
					docname=$('rec_'+id).getAttribute('docName');
				}
				var link="javascript:getUrlViewDoc('"+ext+"', '"+uri+"', '"+id+"')";
				try{
					var CKEDITOR=parent.CKEDITOR;
					editor = CKEDITOR.dialog.getCurrent()._.editor
					var selectedText = '';
					try{
						var selection = editor.getSelection();
						if (selection.getType() == CKEDITOR.SELECTION_TEXT) {
							if (CKEDITOR.env.ie) {
								selection.unlock(true);
								selectedText = selection.getNative().createRange().text;
							} else {
								selectedText = selection.getNative();
							}
						}
					}catch(ex){
						selectedText="";
					}
					if(selectedText==""){
						selectedText=docname
					}
					editor.insertHtml("<a href=\""+link+"\">" +selectedText + "</a>");
					CKEDITOR.dialog.getCurrent().hide();
				}catch(e){
					alert(e.message)
				}
				_ISLEAVING=true;
			}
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
				openWindow(url,"DocumentView",'900',700);

			}
