var linkAction="";
var linkWin;
var latest_version = '${viewLatest}';
var SpaceId='${SpaceId}';
var text_edit = ${edit};
var sContent = ESdecode('${fmroot.el.WikiPagesImpls.WikiPagesImpl.PagesContentImpls[0].PagesContentImpl[0].tagedContent.@jsValue._text}');
var pContent = ESdecode('${fmroot.el.WikiPagesImpls.WikiPagesImpl.PagesContentImpls[0].PagesContentImpl[0].plainContent.@jsValue._text}');
var WikiId = '${fmroot.el.WikiPagesImpls.WikiPagesImpl.id._text}'
var firstPage="${firstPage}";
firstPage=!(firstPage=="false");
var Editor;
var right=${fmroot.el.@right._text}
function init(){
	var isInternetExplorer = window.ActiveXObject ? true : false;
	if(!text_edit){
		if (isInternetExplorer){
			$('div_detailsCopy').innerHTML=sContent
		}else{
			$('div_detailsCopy').innerHTML=pContent
		}
		$('div_details').innerHTML=sContent
		$('input_title').readOnly = true
	}else{
	if (isInternetExplorer){
			$('div_detailsCopy').innerHTML=sContent
		}else{
			$('div_detailsCopy').innerHTML=pContent
		}
		oFCKeditor = new FCKeditor('wiki_content','625px','400px','CWSWikiDefault') ;
		oFCKeditor.BasePath = "scripts/FCKeditor/" ;
		oFCKeditor.ReplaceTextarea();
		if(pContent!=""){
			$('wiki_content').value=sContent;
		}
	}
}
Ext.onReady(function(){
	var tb = new Ext.Toolbar("toolbar");	
	if(latest_version!="false"){
		if(text_edit&&(right==1||right==2)) {
			tb.addButton({text: "${tr.Save}", icon: "apps/everlinked/images/save.gif", cls: "x-btn-text-icon",handler:updateWiki});
		} else if(right==1||right==2){
			tb.addButton({ icon: "apps/everlinked/images/previous.gif", cls: "x-btn-text-icon",handler:function(){if(!firstPage){history.go(-1)} }});
			tb.addButton({ icon: "apps/everlinked/images/next.gif", cls: "x-btn-text-icon",handler:function(){window.history.go(1)}});
			tb.addSeparator();
			tb.addSpacer();
			tb.addButton({text: "${tr.Modify}", icon: "apps/everlinked/images/cog_edit.png", cls: "x-btn-text-icon",handler:modifyWiki});
		}
		tb.addButton({text: "${tr.Refresh}", icon: "apps/everlinked/images/table_refresh.png", cls: "x-btn-text-icon",handler:function(){document.location=location}});
	}else{
		tb.addButton({ icon: "apps/everlinked/images/previous.gif", cls: "x-btn-text-icon",handler:function(){if(!firstPage){history.go(-1)} }});
		tb.addButton({ icon: "apps/everlinked/images/next.gif", cls: "x-btn-text-icon",handler:function(){window.history.go(1)}});
	}
	
	if(latest_version != "false") {
		<if fmroot.el.WikiPagesImpls.WikiPagesImpl.PagesContentImpls[0].PagesContentImpl[0].versionNo._text != "1">
			var htmlVersions='<table id="tab_versions" width="100%" cellspacing="0" cellpadding="0" border="0">'
				+'<tr class="alternation"><td colspan="2" align="center" ><b><u>${tr.AvailableVersions}</u></b></td></tr>'
				+'<tr width="4px"><td colspan="2">&nbsp;</td></tr>'
				+'<assign i=0>'
				+'<assign classTR="">'
				+'<list fmroot.el.WikiPagesImpls.WikiPagesImpl.PagesContentImpls[0].PagesContentImpl as versions>'
				+'<if versions.versionNo._text != fmroot.el.WikiPagesImpls.WikiPagesImpl.PagesContentImpls[0].PagesContentImpl[0].versionNo._text>'
				+'<assign i=i+1>'
				+'<if i%2==0>'
				+'<assign classTR="alternation">'
				+'<else>'
				+'<assign classTR="">'
				+'</if>'
				+'<tr class="${classTR}" id="trVersion_${versions.id._text}" onMouseOver=\'mouseOverRow(this)\' onMouseOut=\'mouseOutRow(this)\' style="cursor:pointer" title="${tr.CreatedBy}:&nbsp;${versions.userCode._text} ${tr.OnThe}:&nbsp;${versions.creDate._text}" >'
				+'<td valign="top" align="left" onClick=\'showVersion("${fmroot.el.WikiPagesImpls.WikiPagesImpl.id._text}","${versions.versionNo._text}","${versions.id._text}")\'><b>${versions.versionNo._text}</b>:&nbsp;<i>${versions.creDate._text}</i></td>'
				+'<td valign="center" align="left" id="compare_${versions.id._text}" ><img src="icons/icon16/arrow_synchro.gif" onClick=\'compareVersions("div_versionp_${versions.id._text}","div_versiont_${versions.id._text}")\' title="${tr.CompareVersionWithLatest}" /></td>'
				+'<div id = "div_versionp_${versions.id._text}" style="display:none">'+ESdecode("${versions.plainContent.@jsValue._text}")+'</div>'
				+'<div id = "div_versiont_${versions.id._text}" style="display:none">'+ESdecode("${versions.tagedContent.@jsValue._text}")+'</div>'
				+'</tr>'						
				+'</if>'
				+'</list>'
				+'</table>';
			$('div_versions').innerHTML = htmlVersions;
		<else>
		var htmlVersions='<table id="tab_versions" width="100%" cellspacing="0" cellpadding="0" border="0">'
				+'<tr class="alternation"><td colspan="2" align="center" ><b><u>${tr.AvailableVersions}</u></b></td></tr>'
				+'<tr width="4px"><td colspan="2">&nbsp;</td></tr>'
				+'<tr><td><br><center style="color:red"><b>${tr.NoVersionsFound}!</b></center><br></td></tr>';
			$('div_versions').innerHTML = htmlVersions;
		</if>
	
		var categories='<table width="100%"<if isComment>style="display:none;"</if>>'
			+'<tbody id = "cat_body">'
			+'<tr class="alternation">'
			+'<td>&nbsp;&nbsp;<img src="apps/everlinked/images/folder_wrench.png"><b>${tr.Categories}</b></td>'
			+'</tr>'
			+'<list fmroot.el.WikiPagesImpls.WikiPagesImpl.TAGS.TAGGED.TAG as tag>'
			<if tag.@HASRIGHT._text=="true">
			+'<tr><td>&nbsp;&nbsp;<input id="${tag.DKEY._text}" checked type="checkbox" name="categories" value="${tag.DKEY._text}">'
			+'<assign catName = tag.LABEL._text + " ">'
			+'<if catName?length &gt; 10 ><span title='+ESdecode("${catName}")+'>'+ESdecode("${catName[0..10]}")+'...</span><else>${catName}</if></input></td></tr>'
			</if>
			+'</list>'
			+'<list fmroot.el.WikiPagesImpls.WikiPagesImpl.TAGS.UNTAGGED.TAG as tag>'
			<if tag.@HASRIGHT._text=="true">
			+'<tr><td>&nbsp;&nbsp;<input id="${tag.DKEY._text}"  type="checkbox" name="categories" value="${tag.DKEY._text}">'
			+'<assign catName = tag.LABEL._text + " ">'
			+'<if catName?length &gt; 10 ><span title='+ESdecode("${catName}")+'>'+ESdecode("${catName[0..10]}")+'...</span><else>${catName}</if></input>'
			+'<if tag.DKEY._text == fmroot.el.@wikiRootCat._text><img src="apps/everlinked/images/YellowStar.png" title="${tr.WikiRootCategory}" /></if></td></tr>'
			</if>
			+'</list>'
			+'</tbody>'
			+'</table>';
		$('div_categories').innerHTML = categories;
	}
	$('input_title').value= ESdecode('${fmroot.el.WikiPagesImpls.WikiPagesImpl.title.@jsValue._text}');
	<if "${edit}" == "true">
		$('div_details').innerHTML='<textarea name="wiki_content" id="wiki_content"></textarea>';
		$('div_details').style.border="";
		$('input_title').readOnly = false
	</if>
	init();
});

function updateWiki() {
	var wikititle = $('input_title').value;
	var oEditor = FCKeditorAPI.GetInstance('wiki_content','','100%') ;
	var plainContent = oEditor.GetHTML( true );
	if(wikititle.replace(/^\s+|\s+$/g, '') == "" || plainContent.replace(/\<br>/g, '').replace(/\<P>/g, '').replace(/\<\/P>/g, '').replace(/\&nbsp;/g, '').replace(/^\s+|\s+$/g, '') == ""){
		alert("${tr.AllFieldsAreMandatory}")
		return;
	}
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
	var frm = document.forms.work;
	frm.action.value='update';
	frm.VersionNo.value='${fmroot.el.WikiPagesImpls.WikiPagesImpl.PagesContentImpls[0].PagesContentImpl[0].versionNo._text}';
	frm.Template.value='apps/everlinked/templates/done.htm';
	frm.WIKI_TITLE.value=wikititle
	frm.PLAIN_CONTENT.value=plainContent;
	frm.CATEGORIES_ID.value = catIds;
	frm.TAGED_CONTENT.value=plainContent;
	frm.submit();	
}

function modifyWiki(){
	document.location.href="ShowPage?SpaceId=${SpaceId}&viewLatest="+latest_version+"&WikiId="+WikiId+"&edit=true&Template=apps/everlinked/templates/wiki/viewWiki.htm&UseFM=yes"
}

function showVersion(pageId,versionNo,contentId) {
	parent.openNewWindow('${tr.Version}'+" "+versionNo,"ShowPage?WikiId="+pageId+"&ContentId="+contentId+"&VersionNo="+versionNo+"&Template=apps/everlinked/templates/wiki/viewVersion.htm&edit=false&viewLatest=false&SpaceId="+SpaceId+"&UseFM=yes",false,'',700,300);
}

function compareVersions(IdP,IdT) {
var olderVersion;
var currentVersion =document.getElementById('div_detailsCopy');
var isInternetExplorer = window.ActiveXObject ? true : false;
if (isInternetExplorer){
	olderVersion = document.getElementById(IdT);
}else{
	olderVersion = document.getElementById(IdP);
}
 var text1 = olderVersion.innerHTML;
 var text2 = currentVersion.innerHTML;
parent.openNewWindow("${tr.CompareVersions}",'','','',700,300);
	var frm = document.forms.compare;
	frm.target="${tr.CompareVersions}";
	frm.Text1.value = text1;
	frm.Text2.value = text2;
	frm.SpaceId.value= ${SpaceId};
	frm.viewLatest.value = latest_version;
	frm.WikiId.value = WikiId;
	frm.edit.value = 'false';
	frm.Template.value = "apps/everlinked/templates/wiki/viewComparison.htm";
	frm.submit();	
}
function mouseOverRow(obj) {
	obj.style.backgroundColor = "#DFE8F6";
}
function mouseOutRow(obj) {
	obj.style.backgroundColor = "";
}

function ELopen(module,objectId,subObjectId){
	switch (module){
		case "Blog":parent.openNewWindow('${tr.ViewBlog}',"ELUtilities?Service=Blog&action=viewBlog&Template=apps/everlinked/templates/blog/listBlogs.htm&BlogId="+objectId+"&UseFM=yes&fromSummary=true");break;													
		case "Events":parent.openNewWindow('${tr.UpdateEvent}',"ELUtilities?Service=Events&action=update&EventId="+objectId+"&Template=apps/everlinked/templates/events/add.htm",false,'icon_edit',600,300);break;
		case "Tasks":parent.openNewWindow('${tr.ModifyTask}',"ShowPage?id="+objectId+"&object=TasksImpl&Service=Tasks&Template=apps/everlinked/templates/frm_update.htm",false,'icon_edit',600,300);break;
		case "Wiki":document.location.href="ShowPage?SpaceId=${SpaceId}&viewLatest=true&WikiId="+objectId+"&edit=false&Template=apps/everlinked/templates/wiki/viewWiki.htm&UseFM=yes&firstPage=false";break;
		default:alert("no Action For The Module "+module);break;
	}
 


}
function openURL(url,name){
	parent.openNewWindow(name,url)
}