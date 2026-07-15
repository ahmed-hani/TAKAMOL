function ULSsa6(){var o=new Object;o.ULSTeamName="Microsoft SharePoint Foundation";o.ULSFileName="core.debug.js";return o;}
// _lcid="1033" _version="14.0.4762"
// _localBinding
// Version: "14.0.4762"
// Copyright (c) Microsoft Corporation.  All rights reserved.
function GetXMLHttpRequestObject()
{ULSsa6:;
	return new XMLHttpRequest();
}
function insertAdjacentElement (obj, where, parsedNode) {ULSsa6:;
	if (obj.insertAdjacentElement)
		return obj.insertAdjacentElement(where, parsedNode);
	switch (where){
		case 'beforeBegin':
			return obj.parentNode.insertBefore(parsedNode,obj)
			break;
		case 'afterBegin':
			return obj.insertBefore(parsedNode,obj.firstChild);
			break;
		case 'beforeEnd':
			return obj.appendChild(parsedNode);
			break;
		case 'afterEnd':
			if (obj.nextSibling)
				return obj.parentNode.insertBefore(parsedNode,obj.nextSibling);
			else
				return obj.parentNode.appendChild(parsedNode);
			break;
	}
}
function insertAdjacentHTML(obj, where, htmlStr) {ULSsa6:;
	if (obj.insertAdjacentHTML)
		return obj.insertAdjacentHTML(where, htmlStr);
	var r=obj.ownerDocument.createRange();
	r.setStartBefore(obj);
	var parsedHTML=r.createContextualFragment(htmlStr);
	return insertAdjacentElement(obj, where, parsedHTML)
}
function insertAdjacentText(obj, where, txtStr) {ULSsa6:;
	if (obj.insertAdjacentText)
		return obj.insertAdjacentText(where, txtStr);
	var parsedText=document.createTextNode(txtStr)
	return insertAdjacentElement(obj, where, parsedText)
}
function contains(obj, elem) {ULSsa6:;
	var isParent=false;
	do {
		if ((isParent=obj==elem))
			break;
		elem=elem.parentNode;
	} while (elem !=null);
	return isParent;
}
function getFirstElementByName(obj, name) {ULSsa6:;
	if (obj.name==name)
		return obj;
	var Child=obj.firstChild;
	while (Child && Child !='undefined') {
		var ret=getFirstElementByName(Child, name);
		if (ret) return ret;
		Child=Child.nextSibling;
	}
}
function documentGetElementsByName(name) {ULSsa6:;
	if (!browseris.ie && document.getElementsByName)
		return document.getElementsByName(name);
	var matches=[];
	var allEls=document.getElementsByTagName("*"),
				l=allEls.length;
	for (var i=0; i < l; i++)
	{
		if (allEls[i].name==name || (typeof(allEls[i].getAttribute) !="unknown" && allEls[i].getAttribute && allEls[i].getAttribute("name")==name))
			matches.push(allEls[i]);
	}
	return matches;
}
function getFirstChild(el)
{ULSsa6:;
	var node=el.firstChild;
	while(node && node.nodeType==3) node=node.nextSibling;
	return node;
}
var IsMenuShown=false;
var ChevronContainer=null;
var itemTableDeferred=null;
var imageCell=null;
var onKeyPress=false;
var downArrowText=null;
var currentEditMenu=null;
var currentItemID=null;
var currentItemAppName=null;
var currentItemProgId=null;
var currentItemIcon=null;
var currentItemOpenControl=null;
var currentItemFileUrl=null;
var currentItemFSObjType=null;
var currentItemContentTypeId=null;
var currentItemCheckedOutUserId=null;
var currentItemCheckoutExpires=null;
var currentItemModerationStatus=null;
var currentItemUIString=null;
var currentItemCheckedoutToLocal=null;
var bIsCheckout=0;
var currentItemCanModify=null;
var currentItemPermMaskH=null;
var currentItemPermMaskL=null;
var currentItemEvtType=0;
var currentItemIsEventsExcp=null;
var currentItemIsEventsDeletedExcp=null;
var currentItemContentTypeId=null;
String.prototype.trim=function() {ULSsa6:; return this.replace(/^\s\s*/, '').replace(/\s\s*$/, ''); };
var L_Edit_Text="Edit";
var L_SharepointSearch_Text="Search this site...";
var L_CreateWebPageDialogWidth_Text="400";
var L_CreateWebPageDialogHeight_Text="250";
var g_MaximumSelectedItemsAllowed=100;
var L_BulkSelection_TooManyItems="You cannot select more than 100 items at once.";
var g_ExpGroupWPState=new LRUCache();
var DocOpen={"CLIENT" : 0, "BROWSER" : 1};
function FilterNoteField(view, fieldName, fieldValue, keyCode)
{ULSsa6:;
	if (keyCode !=13) return;
	event.returnValue=false;
	var strDocUrl=window.location.href;
	pagedPart=/&Paged=TRUE&p_[^&]*&PageFirstRow=[^&]*/gi;
	strDocUrl=strDocUrl.replace(pagedPart, "");
	viewGuid=GetUrlKeyValue("View", true);
	if (viewGuid=="")
	{
		strDocUrl=StURLSetVar2(strDocUrl, "View", view);
		viewGuid=view;
	}
	if (view.toUpperCase() !=viewGuid.toUpperCase())
	{
		var encodedView=escapeProperly(view);
		if (encodedView.toUpperCase() !=viewGuid.toUpperCase())
		{
			var pattern=/\?[^?]*/i;
			var idxQuery=strDocUrl.indexOf("?");
			if (idxQuery !=-1)
			   strDocUrl=strDocUrl.replace(pattern,"?View="+view);
			else
			   strDocUrl=strDocUrl+"?View="+view;
		}
	}
	var arrayField=strDocUrl.match("FilterField([0-9]+)="+fieldName);
	if (!arrayField)
	{
		var idxQuery=strDocUrl.indexOf("?");
		if (idxQuery !=-1)
			strDocUrl=strDocUrl+"&";
		else
			strDocUrl=strDocUrl+"?";
		i=0;
		do
		{
			i++;
			FilterArray=strDocUrl.match("FilterField"+							i+"=[^&]*"+"&FilterValue"+							i+"=[^&]*");
		} while (FilterArray);
		strDocUrl=strDocUrl+"FilterField"+i+							"="+fieldName+"&FilterValue"+							i+"="+escapeProperly(fieldValue);
		strDocUrl=strDocUrl.replace("Filter=1&", "");
	}
	else
	{
		filterNo=parseInt(arrayField[1]);
		var arrayValue=strDocUrl.match("&FilterValue"+							filterNo+"=[^&]*");
		strTemp="&"+arrayField[0]+arrayValue[0];
		strNewFilter="&FilterField"+arrayField[1]+							"="+fieldName+"&FilterValue"+							arrayField[1]+"="+escapeProperly(fieldValue);
		strDocUrl=strDocUrl.replace(strTemp, strNewFilter);
		strDocUrl=strDocUrl.replace("Filter=1&", "");
	}
	window.location.href=STSPageUrlValidation(strDocUrl);
}
function _SelectField(view, selectID)
{ULSsa6:;
	var strDocUrl=window.location.href;
	var strHash=window.location.hash;
	var fViewReplaced=false;
	var pattern=/\#.*/i;
	strDocUrl=strDocUrl.replace(pattern, "");
	viewGuid=GetUrlKeyValue("View", true);
	pageView=GetUrlKeyValue("PageView", true);
	var idForm=GetUrlKeyValue("ID", true);
	var contentTypeIdForm=GetUrlKeyValue("ContentTypeId", true);
	if (view.toUpperCase() !=viewGuid.toUpperCase())
	{
		var encodedView=escapeProperly(view);
		if (encodedView.toUpperCase() !=viewGuid.toUpperCase())
		{
			var pattern=/\?[^?]*/i;
			var idxQuery=strDocUrl.indexOf("?");
			if (idxQuery !=-1)
				strDocUrl=strDocUrl.replace(pattern,"?View="+view);
			else
				strDocUrl=strDocUrl+"?View="+view;
			fViewReplaced=true;
		}
	}
	if (!fViewReplaced && (GetUrlKeyValue("SelectedID") !=""))
	{
		var selectIDOld=/&SelectedID=[^&]*/gi;
		strDocUrl=strDocUrl.replace(selectIDOld, "");
		selectIDOld=/\?SelectedID=[^&]*&?/;
		strDocUrl=strDocUrl.replace(selectIDOld, "?");
	}
	strDocUrl=strDocUrl+"&SelectedID=";
	strDocUrl=strDocUrl+selectID;
	if (fViewReplaced && (pageView !=""))
	{
		strDocUrl=strDocUrl+"&PageView="+pageView;
	}
	if (idForm !="")
	{
		strDocUrl=strDocUrl+"&ID="+idForm;
	}
	if (contentTypeIdForm !="")
	{
		strDocUrl=strDocUrl+"&ContentTypeId="+contentTypeIdForm;
	}
	if (strHash !="")
	{
	strDocUrl=strDocUrl+strHash;
	}
	_SubmitFormPost(strDocUrl);
	return false;
}
function _FilterField(view, fieldName, fieldValue, selOption)
{ULSsa6:;
	return FilterFieldV3(view, fieldName, fieldValue, selOption, false);
}
function FilterFieldV3(view, fieldName, fieldValue, selOption, bReturnUrl)
{ULSsa6:;
	var strDocUrl=CanonicalizeUrlEncodingCase(window.location.href);
	var curl=new CUrl(strDocUrl);
	strDocUrl=curl.query;
	var arrayField=strDocUrl.match("[&\?]Paged=TRUE[^&]*");
	if (arrayField)
	{
		var pagedPart=/&p_[^&]*/gi;
		strDocUrl=strDocUrl.replace(pagedPart, "");
		pagedPart=/&PageFirstRow=[^&]*/gi;
		strDocUrl=strDocUrl.replace(pagedPart, "");
		pagedPart=/&PageLastRow=[^&]*/gi;
		strDocUrl=strDocUrl.replace(pagedPart, "");
		pagedPart=/&PagedPrev=TRUE[^&]*/i;
		strDocUrl=strDocUrl.replace(pagedPart, "");
		arrayField=strDocUrl.match("[\?]Paged=TRUE[^&]*");
		if (arrayField)
		{
			var idxQuery=strDocUrl.substr(arrayField["index"]).indexOf("&");
			if (idxQuery !=-1)
			{
				strDocUrl=strDocUrl.substr(0, arrayField["index"]+1)+					strDocUrl.substr(idxQuery+arrayField["index"]+1);
			}
			else
			{
				strDocUrl=strDocUrl.substr(0, arrayField["index"]);
			}
		}
		else
		{
			pagedPart=/&Paged=TRUE[^&]*/i;
			strDocUrl=strDocUrl.replace(pagedPart, "");
		}
	}
	viewGuid=GetUrlKeyValue("View", true);
	if (viewGuid=="")
	{
		strDocUrl=StURLSetVar2(strDocUrl, "View", view);
		viewGuid=view;
	}
	if (view.toUpperCase() !=viewGuid.toUpperCase())
	{
		var encodedView=escapeProperly(view);
		if (encodedView.toUpperCase() !=viewGuid.toUpperCase())
		{
			var pattern=/\?[^?]*/i;
			var idxQuery=strDocUrl.indexOf("?");
			if (idxQuery !=-1)
			   strDocUrl=strDocUrl.replace(pattern,"?View="+view);
			else
			   strDocUrl=strDocUrl+"?View="+view;
		}
	}
	arrayField=strDocUrl.match("FilterField([0-9]+)="+fieldName+"&");
	if (!arrayField)
	{
		if (0==selOption)
		{
			strDocUrl=strDocUrl.replace("Filter=1&", "");
			strDocUrl=strDocUrl.replace("?Filter=1", "");
		}
		else
		{
			var idxQuery=strDocUrl.indexOf("?");
			if (idxQuery !=-1)
				strDocUrl=strDocUrl+"&";
			else
				strDocUrl=strDocUrl+"?";
			i=0;
			do
			{
				i++;
				FilterArray=strDocUrl.match("FilterField"+i+"=[^&]*");
			} while (FilterArray);
			strDocUrl=strDocUrl+"FilterField"+i+"="+fieldName+									"&FilterValue"+i+"="+escapeProperly(fieldValue);
			strDocUrl=strDocUrl.replace("Filter=1&", "");
		}
	}
	else
	{
		filterNo=parseInt(arrayField[1]);
		var arrayValue=strDocUrl.match("FilterValue"+filterNo+"=[^&]*");
		var arrayOp=strDocUrl.match("&FilterOp"+filterNo+"=[^&]*");
		var arrayLookupId=strDocUrl.match("&FilterLookupId"+filterNo+"=[^&]*");
		var arrayData=strDocUrl.match("&FilterData"+filterNo+"=[^&]*");
		var strTemp="&"+arrayField[0]+arrayValue[0];
		if (0==selOption)
		{
			if (strDocUrl.indexOf(strTemp)==-1)
			{
				strTemp=arrayField[0]+arrayValue[0]+"&";
			}
			strDocUrl=strDocUrl.replace(strTemp, "");
			if (arrayOp)
				strDocUrl=strDocUrl.replace(arrayOp[0], "");
			if (arrayLookupId)
				strDocUrl=strDocUrl.replace(arrayLookupId[0], "");
			if (arrayData)
				strDocUrl=strDocUrl.replace(arrayData[0], "");
			j=filterNo+1;
			FilterArray=strDocUrl.match("FilterField"+j+"=[^&]*");
			for ( i=filterNo ; FilterArray; i++)
			{
				strNew="FilterField"+i;
				strOld="FilterField"+j;
				strDocUrl=strDocUrl.replace(strOld, strNew);
				strNew="FilterValue"+i;
				strOld="FilterValue"+j;
				strDocUrl=strDocUrl.replace(strOld, strNew);
				strNew="FilterOp"+i;
				strOld="FilterOp"+j;
				strDocUrl=strDocUrl.replace(strOld, strNew);
				strNew="FilterLookupId"+i;
				strOld="FilterLookupId"+j;
				strDocUrl=strDocUrl.replace(strOld, strNew);
				strNew="FilterData"+i;
				strOld="FilterData"+j;
				strDocUrl=strDocUrl.replace(strOld, strNew);
				j++;
				FilterArray=strDocUrl.match("FilterField"+j+"=[^&]*");
			}
			strDocUrl=strDocUrl.replace("Filter=1&", "");
			strDocUrl=strDocUrl.replace("?Filter=1", "");
			strDocUrl=strDocUrl.replace("&Filter=1", "");
		}
		else
		{
			var strFirstChar;
			if (strDocUrl.indexOf(strTemp)==-1)
			{
				strTemp="?"+arrayField[0]+arrayValue[0]
				strFirstChar="?";
			}
			else
			{
				strFirstChar="&";
			}
			var strNewFilter=strFirstChar+"FilterField"+arrayField[1]+							"="+fieldName+"&FilterValue"+							arrayField[1]+"="+escapeProperly(fieldValue);
			strDocUrl=strDocUrl.replace(strTemp, strNewFilter);
			strDocUrl=strDocUrl.replace("Filter=1&", "");
			strDocUrl=strDocUrl.replace("&Filter=1", "");
		}
	}
	arrayField=strDocUrl.match("FilterField([0-9]+)=");
	if (!arrayField)
		strDocUrl=strDocUrl+"&FilterClear=1";
	else
		strDocUrl=strDocUrl.replace("&FilterClear=1", "");
	curl.query=strDocUrl;
	strDocUrl=curl.ToString();
	if (bReturnUrl)
	{
		var ich=strDocUrl.indexOf('?');
		ich=strDocUrl.substr(ich+1).indexOf('?');
		if (ich >=0)
			
		return strDocUrl;
	}
	else
		_SubmitFormPost(strDocUrl);
}
function CanonicalizeUrlEncodingCase(str)
{ULSsa6:;
	var strOut="";
	var ix;
	for (ix=0; ix < str.length; ix++)
	{
		var curChar=str.charAt(ix);
		if (curChar=='%' && (ix+2) < str.length)
		{
			strOut+=curChar;
			ix++;
			strOut+=str.charAt(ix).toString().toUpperCase();
			ix++;
			strOut+=str.charAt(ix).toString().toUpperCase();
		}
		else
		{
			strOut+=curChar;
		}
	}
	return strOut;
}
function _SetControlValue(controlId, value)
{ULSsa6:;
	var control=document.getElementById(controlId);
	if (control !=null)
		 control.value=value;
}
var bValidSearchTerm=false;
function SetSearchView()
{ULSsa6:;
	if (typeof(bValidSearchTerm) !="undefined")
		bValidSearchTerm=true;
}
function GroupCollapse()
{ULSsa6:;
	return typeof(_groupCollapse) !="undefined" && _groupCollapse;
}
function HandleFilter(evt, url)
{ULSsa6:;
	if (FV4UI())
	{
		{ var defd; try { defd=typeof(inplview.HandleFilterReal); } catch (e) { defd='undefined'; } if (defd !='undefined') { inplview.HandleFilterReal(evt, url); } else { var str="inplview.HandleFilterReal"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; inplview.HandleFilterReal(evt, url); }; EnsureScript(rg[0], defd, fnd); } }};
		return;
	}
	_SubmitFormPost(url);
}
function _SubmitFormPost(url, bForceSubmit, bDemoteIntoFormBody)
{ULSsa6:;
	if (typeof(MSOWebPartPageFormName) !="undefined")
	{
		var form=document.forms[MSOWebPartPageFormName];
		if (null !=form)
		{
			if ((bForceSubmit !=undefined && bForceSubmit==true)
				|| !form.onsubmit || (form.onsubmit() !=false))
			{
				if (typeof(WebForm_OnSubmit)=='function')
				{
					WebForm_OnSubmit();
				}
				if (window.location.search.match("[?&]IsDlg=1"))
					url+=(url.indexOf('?')==-1 ? "?IsDlg=1" : "&IsDlg=1");
				if (FV4UI())
				{
					try
					{
						currentTabId=SP.Ribbon.PageManager.get_instance().get_ribbon().get_selectedTabId();
						if (currentTabId)
						{
							url=StURLSetVar2(url, "InitialTabId", escapeProperly(currentTabId));
							url=StURLSetVar2(url, "VisibilityContext", "WSSTabPersistence");
						}
					}
					catch(e)
					{
					}
				}
				if (bDemoteIntoFormBody !=undefined && bDemoteIntoFormBody==true)
				{
					url=DemoteIntoFormBody(form, url, "owsfileref");
					url=DemoteIntoFormBody(form, url, "NextUsing");
				}
				form.action=STSPageUrlValidation(url);
				form.method="POST";
				if (isPortalTemplatePage(url))
					form.target="_top";
				if (!bValidSearchTerm)
					_ClearSearchTerm("");
				form.submit();
			}
		}
	}
}
function DemoteIntoFormBody(form, strUrl, strKey)
{ULSsa6:;
	var strVal=GetUrlKeyValue(strKey, false, strUrl);
	if (strVal.length > 0)
	{
		var obj=document.createElement("INPUT");
		if (obj !=null)
		{
			obj.setAttribute("type", "hidden");
			obj.setAttribute("id", strKey);
			obj.setAttribute("name", strKey);
			obj.setAttribute("value", strVal);
			form.appendChild(obj)
			return RemoveUrlKeyValue(strKey, strUrl);
		}
	}
	return strUrl;
}
function RemoveUrlKeyValue(keyName, url)
{ULSsa6:;
	var re=new RegExp(keyName+"=[^&]*&");
	url=url.replace(re, "");
	re=new RegExp(keyName+"=[^&]*");
	url=url.replace(re, "");
	return url;
}
function _RefreshPageTo(evt, url, bForceSubmit)
{ULSsa6:;
	return _SubmitFormPost(url, bForceSubmit);
}
var g_varSkipRefreshOnFocus=0;
function RefreshOnFocus()
{ULSsa6:;
	if (typeof(g_varSkipRefreshOnFocus)=="undefined" ||
		!g_varSkipRefreshOnFocus)
	{
		_RefreshPage(1);
	}
}
function RefreshOnFocusForOneRow()
{ULSsa6:;
	RefreshOnFocus();
}
function DisableRefreshOnFocus()
{ULSsa6:;
	g_varSkipRefreshOnFocus=1;
}
function SetWindowRefreshOnFocus()
{ULSsa6:;
	window.onbeforeunload=DisableRefreshOnFocus;
	window.onfocus=RefreshOnFocus;
}
function RemoveParametersFromUrl(url)
{ULSsa6:;
	var paramsBeginPos=url.indexOf('?');
	if (paramsBeginPos==-1)
		return url;
	else
		return url.substr(0, paramsBeginPos);
}
function _GoToPageRelative(url)
{ULSsa6:;
	if (url.substr(0, 4) !="http" && url.substr(0,1) !="/")
	{
		var currentPage=RemoveParametersFromUrl(window.location.href);
		var pos=currentPage.lastIndexOf("/");
		if (pos > 0)
			url=currentPage.substring(0, pos+1)+url;
	}
	GoToPage(url);
}
function _EnterFolder(url)
{ULSsa6:;
	var currentPage=RemoveParametersFromUrl(window.location.href);
	var newPage=RemoveParametersFromUrl(url);
	var newPageIsRelativeCurrentPage=newPage !=null && newPage.length > 0 &&
		newPage.charAt(0)=='/' &&
		newPage.length < currentPage.length && currentPage.indexOf(newPage)==(currentPage.length - newPage.length);
	if (!newPageIsRelativeCurrentPage && newPage.toLowerCase() !=currentPage.toLowerCase())
		STSNavigate(url);
	else
		_SubmitFormPost(url);
}
function _HandleFolder(ele, objEvent, url, fTransformServiceOn, fShouldTransformExtension,
	fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId, strHtmlType, strServerFileRedirect,
	strCheckoutUser, strCurrentUser, strRequireCheckout, strCheckedoutTolocal, strPermmask)
{ULSsa6:;
	var hasHtmlType=(strHtmlType && strHtmlType !="");
	var hasServerFileRedirect=		(strServerFileRedirect && strServerFileRedirect !="");
	if (hasHtmlType &&  hasServerFileRedirect)
	{
		return DispEx(ele, objEvent, fTransformServiceOn, fShouldTransformExtension,
			fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId,
			strHtmlType, strServerFileRedirect, strCheckoutUser,
			strCurrentUser, strRequireCheckout, strCheckedoutTolocal,
			strPermmask);
	}
	else
	{
		if (objEvent)
		{
			CancelEvent(objEvent);
		}
		_EnterFolder(url);
		return false;
	}
}
function UseDialogsForFormsPages(formUrl)
{ULSsa6:;
	if (!FV4UI())
		return false;
	var myCtx=null;
	var listName=GetUrlKeyValue("LISTID", false, formUrl.toUpperCase());
	if (listName=="")
		listName=GetUrlKeyValue("LIST", false, formUrl.toUpperCase());
	if (listName !="" && g_ctxDict !=null)
	{
		for (var ctxId in g_ctxDict)
			{
				var ctxT=g_ctxDict[ctxId];
				if (ctxT.listName.toUpperCase()==listName.toUpperCase())
				{
					myCtx=ctxT;
					break;
				}
			}
	}
	if (myCtx==null || !myCtx.NavigateForFormsPages)
	{
		return true;
	}
	return false;
}
function _EditItemWithCheckoutAlert(event, Url, bCheckout, bIsCheckedOutToLocal, strDocument, strhttpRoot,
			strCurrentUser, strCheckoutUser)
{ULSsa6:;
	if (CheckoutAlertBeforeNavigate(Url, bCheckout, bIsCheckedOutToLocal, strDocument, strhttpRoot,
			strCurrentUser, strCheckoutUser))
	{
		if (bCheckout && UseDialogsForFormsPages(Url))
			NewOrEditV4Core(event, Url, true );
		else
			_EditItem2(event, Url);
	}
}
function _STSNavigateWithCheckoutAlert(Url, bCheckout, bIsCheckedOutToLocal, strDocument, strhttpRoot,
			strCurrentUser, strCheckoutUser)
{ULSsa6:;
	if (CheckoutAlertBeforeNavigate(Url, bCheckout, bIsCheckedOutToLocal, strDocument, strhttpRoot,
			strCurrentUser, strCheckoutUser))
	{
		 STSNavigate(Url);
	}
}
function ShowInPopUI(evt, currentCtx, strUrl)
{ULSsa6:;
	var fn=function()
	{ULSsa6:;
		if (currentCtx==null && evt.fromRibbon && evt.currentCtx)
			currentCtx=evt.currentCtx;
		if (typeof(currentCtx) !='undefined' &&
			currentCtx !=null &&
			currentCtx.clvp !=null)
		{
			var clvp=currentCtx.clvp;
			GetFocusInfo(evt, clvp);
			clvp.ShowPopup(strUrl);
		}
		else
		{
			STSNavigate(strUrl);
		}
	};
	EnsureScript("inplview", typeof(inplview), fn);
}
function TakeOfflineToClientReal(scope, siteTemplate, siteUrl, listBaseType, listTemplateId, listGuid, folderUrl)
{ULSsa6:;
	try
	{
		if(TakeOfflineDisabled(scope, siteTemplate, listBaseType, listTemplateId))
			return;
		if(g_OfflineClient !=null)
		{
			g_OfflineClient.TakeOffline(
				scope,
				siteTemplate,
				siteUrl,
				listBaseType,
				listTemplateId,
				listGuid,
				folderUrl
			);
		}
	}
	catch(e)
	{
		alert(e.message);
	}
}
function CheckoutAlertBeforeNavigate(Url, bCheckout, bIsCheckedOutToLocal, strDocument, strhttpRoot,
			strCurrentUser, strCheckoutUser)
{ULSsa6:;
	if (typeof(strCurrentUser)=="undefined" || strCurrentUser==null || strCurrentUser=="")
		strCurrentUser=currentItemCheckedOutUserId;
	if ((typeof(strCheckoutUser)=="undefined" || strCheckoutUser==null || strCheckoutUser=="")
		  && typeof(ctx) !="undefined")
	{
		strCheckoutUser=ctx.CurrentUserId;
	}
	if (bIsCheckedOutToLocal=="1")
	{
		alert(L_CannotEditPropertyForLocalCopy_Text);
		return false;
	}
	if (strCurrentUser !=null &&
		strCurrentUser !="" &&
		strCheckoutUser !=null &&
		strCurrentUser !=strCheckoutUser)
	{
		alert(L_CannotEditPropertyCheckout_Text);
		return false;
	}
	if (bCheckout=="1" )
	{
		if (confirm(L_ConfirmCheckout_Text))
		{
			if (strDocument.charAt(0)=="/" || strDocument.substr(0,3).toLowerCase()=="%2f")
				strDocument=document.location.protocol+"//"+document.location.host+strDocument;
			return CheckoutviaXmlhttp(strhttpRoot,strDocument);
		 }
		else
			return false;
	}
	return true;
}
function CheckoutviaXmlhttp(strhttpRoot, strDocument)
{ULSsa6:;
	var xh;
	var req;
	xh=new XMLHttpRequest();
	if (xh==null)
		return false;
	xh.open("POST", strhttpRoot+"/_vti_bin/lists.asmx", false);
	xh.setRequestHeader("Content-Type", "text/xml; charset=utf-8");
	xh.setRequestHeader("SOAPAction", "http://schemas.microsoft.com/sharepoint/soap/CheckOutFile");
	var soapData='<?xml version="1.0" encoding="utf-8"?>'+		'<soap:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" '+		'xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">'+		'<soap:Body>'+		'<CheckOutFile xmlns="http://schemas.microsoft.com/sharepoint/soap/"><pageUrl>'+		strDocument+'</pageUrl></CheckOutFile></soap:Body></soap:Envelope>'
	xh.send(soapData);
	if (xh.status==200 &&  xh.responseText.indexOf("true") !=0)
	{
		return true;
	}
	else
		return false;
}
var g_ExtensionNotSupportCheckoutToLocal=new Array("ascx","asp", "aspx", "htm", "html","master","odc", "exe", "bat","com", "cmd", "onetoc2");
var g_ExtensionDefaultForRead=new Array("jpg", "jpeg","bmp", "png", "gif","onetoc2", "one", "odc");
function FSupportCheckoutToLocal(strExtension)
{ULSsa6:;
	var fRet=true;
	if (strExtension==null || strExtension=="")
		return false;
	strExtension=strExtension.toLowerCase();
	var ix=0;
	for (ix=0; ix < g_ExtensionNotSupportCheckoutToLocal.length; ix++)
	{
		if (strExtension==g_ExtensionNotSupportCheckoutToLocal[ix])
			return false;
	}
	return true;
}
function FDefaultOpenForReadOnly(strExtension)
{ULSsa6:;
	var fRet=false;
	if (strExtension==null || strExtension=="")
		return true;
	strExtension=strExtension.toLowerCase();
	var ix=0;
	for (ix=0; ix < g_ExtensionDefaultForRead.length; ix++)
	{
		if (strExtension==g_ExtensionDefaultForRead[ix])
			return true;
	}
	return false;
}
function CheckoutDocument(strhttpRoot, strDocument, strOpenControl)
{ULSsa6:;
	var stsOpen=null;
	var fRet=true;
	var fClientCheckout=false;
	if (strDocument.charAt(0)=="/" || strDocument.substr(0,3).toLowerCase()=="%2f")
		strDocument=document.location.protocol+"//"+document.location.host+strDocument;
	var strextension=SzExtension(unescapeProperly(strDocument));
	if (FSupportCheckoutToLocal(strextension) &&
		strOpenControl=="SharePoint.OpenDocuments.3")
	{
		stsOpen=StsOpenEnsureEx2(strOpenControl);
	}
	if (stsOpen !=null)
	{
		try
		{
			fRet=stsOpen.CheckoutDocumentPrompt(unescapeProperly(strDocument), false, "");
			if (fRet)
			{
				RefreshOnFocus();
			}
			fClientCheckout=fRet;
			if (fClientCheckout || !(IsSupportedMacBrowser() || IsSupportedFirefoxOnWin()))
				return fRet;
		}
		catch (e)
		{
		}
	}
	 if (!fClientCheckout)
	 {
		var url="FileName="+escapeProperly(unescapeProperly(strDocument))+"&Checkout=true";
		NavigateToCheckinAspx(strhttpRoot, url);
	 }
	 return true;
}
function NewOrEditV4Core(evt, url, bForceRefreshOnCancel)
{ULSsa6:;
	if (evt !=null)
	{
		var focusCallback=function ()
		{ULSsa6:;
			var clvp=CLVPFromEventReal(evt);
			GetFocusInfo(evt, clvp);
		}
		EnsureScript("inplview", typeof(InitAllClvps), focusCallback);
	}
	if (bForceRefreshOnCancel)
		_OpenPopUpPage(url, RefreshOnDialogClose);
	else
		_OpenPopUpPage(url, RefreshPage);
	return false;
}
function _NewItem2(evt, url)
{ULSsa6:;
	if (UseDialogsForFormsPages(url))
	{
		return NewOrEditV4Core(evt, url);
	}
	else
	{
		_NewItem(url);
	}
}
function _NewItem(url)
{ULSsa6:;
	GoToPage(url);
}
function _EditItem2(evt, url)
{ULSsa6:;
	if (UseDialogsForFormsPages(url))
	{
		return NewOrEditV4Core(evt, url);
	}
	_EditItem(url);
}
function _EditItem(url)
{ULSsa6:;
	GoToPage(url);
}
function _CorrectUrlForRefreshPageSubmitForm()
{ULSsa6:;
	var existingServerFilterHash=window.location.hash;
	if (existingServerFilterHash.indexOf("ServerFilter=")==1)
	{
	  existingServerFilterHash=existingServerFilterHash.replace(/-/g, '&').replace(/&&/g, '-');
	  var serverFilterRootFolder=GetUrlKeyValue("RootFolder", true,existingServerFilterHash);
	  var currentRootFolder=GetUrlKeyValue("RootFolder", true);
	  if(""==serverFilterRootFolder && "" !=currentRootFolder)
	  {
		existingServerFilterHash+="&RootFolder="+currentRootFolder;
	  }
	  var curl=new CUrl(window.location.href);
	  curl.hash="";
	  curl.query="?"+existingServerFilterHash.substr("ServerFilter=".length+1);
	  return curl.ToString();
	}
	else
	{
	  return window.location.href;
	}
}
function _RefreshPage(dialogResult)
{ULSsa6:;
	if (dialogResult==1)
	{
		_SubmitFormPost(_CorrectUrlForRefreshPageSubmitForm());
	}
	else
	{
		var focusCallback=function ()
		{ULSsa6:;
			SetFocusBack(dialogResult);
		}
		EnsureScript("inplview", typeof(InitAllClvps), focusCallback);
	}
}
function RefreshOnDialogClose()
{ULSsa6:;
	_RefreshPage(SP.UI.DialogResult.OK);
}
function OpenPopUpPageWithTitle(url, callback, width, height,title)
{ULSsa6:;
	var fn=function ()
	{ULSsa6:;
		var dOpt={url: url, args: null, title: title, dialogReturnValueCallback: callback, width: width, height: height};
		var dlg=SP.UI.ModalDialog.showModalDialog(dOpt);
	};
	var defd;
	try
	{
		defd=typeof(SP.UI.ModalDialog.showModalDialog);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.UI.Dialog.js", defd, fn);
}
function _OpenPopUpPage(url, callback, width, height)
{ULSsa6:;
	OpenPopUpPageWithTitle(url, callback, width, height,null);
}
function _RemoveQueryStringsAndHash(url)
{ULSsa6:;
	if (url)
	{
		var index=url.indexOf("#");
		if (index >=0)
		{
			url=url.substr(0, index);
		}
		index=url.indexOf("?");
		if (index >=0)
		{
			url=url.substr(0, index);
		}
	}
	return url;
}
function _OpenCreateWebPageDialog(url)
{ULSsa6:;
	if (!url && typeof(_spPageContextInfo) !="undefined" && _spPageContextInfo.webServerRelativeUrl)
	{
		url=_spPageContextInfo.webServerRelativeUrl;
		if (url.charAt(url.length-1) !="/")
		{
			url=url+"/";
		}
		url=url+"_layouts/createwebpage.aspx";
	}
	var currentPageUrl=window.location.href;
	currentPageUrl=_RemoveQueryStringsAndHash(currentPageUrl);
	url=StURLSetVar2(url, "Url", escapeProperly(currentPageUrl));
	if (FV4UI())
	{
		var width=parseInt(L_CreateWebPageDialogWidth_Text);
		var height=parseInt(L_CreateWebPageDialogHeight_Text);
		if (isNaN(width))
		{
			width=400;
		}
		if (isNaN(height))
		{
			height=250;
		}
		_OpenPopUpPage(url, null, width, height);
	}
	else
	{
		GoToPage(url);
	}
}
function PreventDefaultNavigation()
{ULSsa6:;
		var evt=window.event;
		if (evt)
		{
			if (!evt.preventDefault)
				evt.returnValue=false;
			else
				evt.preventDefault();
		}
}
function _EditLink2(elm, ctxNum)
{ULSsa6:;
	var fn=function()
	{ULSsa6:;
		var url=GetGotoLinkUrl(elm);
		if (url==null)
			return;
		var ctxT=window["ctx"+ctxNum];
		if (ctxT !=null && ctxT.clvp !=null)
		{
			var clvp=ctxT.clvp;
			if (FV4UI() && !ctxT.NavigateForFormsPages)
			{
				PreventDefaultNavigation();
				clvp.ShowPopup(url);
				return false;
			}
		}
		GoToLink(elm);
	}
	EnsureScript("inplview", typeof(inplview), fn);
}
function EditLink(elm, ctxNum)
{ULSsa6:;
	if (FV4UI())
	{
		EditLink2(elm, ctxNum);
	}
	else
	{
		GotoLink(elm);
	}
}
function _GoBack(defViewUrl)
{ULSsa6:;
	window.location.href=unescapeProperly(GetSource(defViewUrl));
}
function _ReplyItem(url, threading, guid, subject)
{ULSsa6:;
	if(threading.length>=504)
	{
		var L_ReplyLimitMsg_Text="Cannot reply to this thread. The reply limit has been reached.";
		alert(L_ReplyLimitMsg_Text);
	} else
	{
		url+="?Threading="+threading;
		url+="&Guid="+guid;
		url+="&Subject="+subject;
		GoToPage(url);
	}
}
function GoBacktoCurrentIssue(url, issueid)
{ULSsa6:;
	url+='?ID='+issueid;
	GoToPage(url);
}
function _ExportToDatabase(strSiteUrl, strListID, strViewID, fUseExistingDB)
{ULSsa6:;
	if(g_expDatabase==null)
	{
		var databaseBtnText=GetCookie("databaseBtnText");
		if(databaseBtnText !=null && databaseBtnText !='0')
		{
			try
			{
				g_expDatabase=new ActiveXObject('SharePoint.ExportDatabase');
			}
			catch(e)
			{
				return null;
			}
		}
		else if(databaseBtnText==null)
			GetDataBaseInstalled();
		else
			return null;
	}
	if(g_expDatabase !=null)
	{
		var L_NoWSSClient_Text="To export a list, you must have a Microsoft SharePoint Foundation-compatible application and Microsoft Internet Explorer 7.0 or greater.";
		var L_ExportDBFail_Text="Export to database failed. To export a list, you must have a Microsoft SharePoint Foundation-compatible application.";
		if (browseris.ie5up && browseris.win32)
		{
			try
			{
				g_expDatabase.SiteUrl=makeAbsUrl(strSiteUrl);
				g_expDatabase.ListID=strListID;
				g_expDatabase.ViewID=strViewID;
				g_expDatabase.DoExport(fUseExistingDB);
			}
			catch(e)
			{
				alert(L_ExportDBFail_Text);
				return;
			}
		}
		else
		{
			alert(L_NoWSSClient_Text);
		}
	}
}
function _ExportList(using)
{ULSsa6:;
	if(g_ssImporterObj==null)
	{
		EnsureSSImporter();
	}
	if(g_ssImporterObj==null)
	{		
		if(g_fSSImporter || GetCookie("EnsureSSImporter")==null)
		{
			EnsureSSImporter(true);
		}		
	 }
	var L_ExportListSpreadsheet_Text="To export a list, you must have a Microsoft SharePoint Foundation-compatible application.";
	if (IsSupportedMacBrowser())
	{
		if (g_fSSImporter && g_ssImporterObj.IqyExportEnabled)
		{
			var exportHandled=g_ssImporterObj.IqyExport(makeAbsUrl(using));
			if (!exportHandled)
			{
				window.location.href=STSPageUrlValidation(makeAbsUrl(using));
			}
		}
		else
		{
			if (confirm(L_ExportListSpreadsheet_Text))
			{
				window.location.href=STSPageUrlValidation(makeAbsUrl(using));
			}
		}
	}
	else
	{
		if ( (g_fSSImporter && g_ssImporterObj.IqyImportEnabled()) || confirm(L_ExportListSpreadsheet_Text))
		{
			window.location.href=STSPageUrlValidation(makeAbsUrl(using));
		}
	}
}
function ExportDiagram(weburl,listguid, listid, listname, viewname, viewguid)
{ULSsa6:;
	if(g_objDiagramLaunch==null)
	{
		var digInstalled=GetCookie("digInstalled");
		if(digInstalled !=null && digInstalled !='0')
		{
			try
			{
				g_objDiagramLaunch=new ActiveXObject("DiagramLaunch.DiagramLauncher");
			}
			catch(e)
			{
				return null;
			}
		}
		else if(digInstalled==null)
			GetDiagramLaunchInstalled();
		else
			return null;
	}
	try
	{
		var bstrTemplate="";
		var bstrURI=weburl;
		var bstrViewGUID=viewguid;
		var bstrListGUID=listguid;
		var iListID=listid;
		g_objDiagramLaunch.CreateDiagram(bstrTemplate, bstrURI, bstrViewGUID, bstrListGUID, listname, viewname, iListID);
	}
	catch(e)
	{
		var L_DiagramLaunchFail_Text="Unable to create diagram.";
		alert (L_DiagramLaunchFail_Text);
	}
}
function OpenTasks(weburl,listguid, listid, listname, viewname, viewguid)
{ULSsa6:;
	if(g_objProjectTaskLaunch==null)
	{
		var projInstalled=GetCookie("projInstalled");
		if(projInstalled !=null && projInstalled !='0')
		{
			try
			{
				g_objProjectTaskLaunch=new ActiveXObject("TaskLaunch.TaskLauncher");
			}
			catch(e)
			{
				return null;
			}
		}
		else if(projInstalled==null)
			GetProjectTaskLaunchInstalled();
		else
			return null;
	}
	if(g_objProjectTaskLaunch !=null)
	{
		try
		{
			var bstrTemplate="";
			var bstrURI=weburl;
			var bstrViewGUID=viewguid;
			var bstrListGUID=listguid;
			var iListID=listid;
			g_objProjectTaskLaunch.OpenTasks(bstrTemplate, bstrURI, bstrViewGUID, bstrListGUID, listname, viewname, iListID);
		}
		catch(e)
		{
			var L_OpenTasksFail_Text="Unable to open tasks.";
			alert (L_OpenTasksFail_Text);
		}
	}
}
var ListCtrlObj;
var fListControl=false;
var fListErrorShown=false;
var L_EditInGrid_Text="The list cannot be displayed in Datasheet view for one or more of the following reasons: \n\n- A datasheet component compatible with Microsoft SharePoint Foundation is not installed.\n- Your Web browser does not support ActiveX controls. \n- A component is not properly configured for 32-bit or 64-bit support.";
function CatchListCreateError(strIgnore1, strIgnore2, strIgnore3)
{ULSsa6:;
	alert(L_EditInGrid_Text);
	fListErrorShown=true;
	return false;
}
function EnsureListControl()
{ULSsa6:;
	if (!fListControl)
	{
		fListErrorShown=false;
		if (browseris.ie5up && browseris.win32)
		{
			var functionBody=				"try"
+"{"
+"    ListCtrlObj=new ActiveXObject(\"ListNet.ListNet\");"
+"    if (ListCtrlObj)"
+"        fListControl=true;"
+"} catch (e)"
+"{"
+"    fListControl=false;"
+"};";
			var EnsureListControlInner=new Function(functionBody);
			EnsureListControlInner();
		}
		else
		{
			window.onerror=CatchListCreateError;
			ListCtrlObj=new ActiveXObject("ListNet.ListNet");
			if (ListCtrlObj)
				fListControl=true;
		}
	}
	ListCtrlObj=null;
	return fListControl;
}
var L_NoQuestion_Text="The survey contains no questions.";
var L_NoVoteAllowed_Text="You are not allowed to respond again to this survey.";
function IsVoteOK(notAllowed)
{ULSsa6:;
	if (1==notAllowed)
		alert(L_NoQuestion_Text);
	else if (2==notAllowed)
		alert(L_NoVoteAllowed_Text);
	else
		return true;
}
function hasHighChar(str)
{ULSsa6:;
	var ix=0;
	for (ix=0; ix < str.length; ix++)
	{
		if (str.charCodeAt(ix)>127)
		return true;
	}
	return false;
}
function _ClearSearchTerm(guidView)
{ULSsa6:;
	if (typeof(MSOWebPartPageFormName) !="undefined")
	{
		var form=document.forms[MSOWebPartPageFormName];
		if (null !=form)
		{
			if (guidView !=null)
			{
				var frmElem=form["SearchString"+guidView];
				if (frmElem !=null)
					frmElem.value="";
			}
		}
	}
	bValidSearchTerm=true;
}
function _SubmitSearchRedirect(strUrl)
{ULSsa6:;
	var frm=document.forms["frmSiteSearch"];
	if (frm==null)
	{
		if (typeof(MSOWebPartPageFormName) !="undefined")
			frm=document.forms[MSOWebPartPageFormName];
	}
	if (frm !=null)
	{
		var searchText=frm.elements["SearchString"].value.trim();
		if (searchText===L_SharepointSearch_Text || searchText==='')
		{
			return false;
		}
		strUrl=strUrl+"?k="+escapeProperly(searchText);
		var searchScope=frm.elements["SearchScope"];
		if (searchScope !=null)
		{
			var searchScopeUrl=searchScope.value;
			if (searchScopeUrl)
			{
				strUrl=strUrl+"&u="+escapeProperly(searchScopeUrl);
			}
		}
	window.location.href=strUrl;
	}
	return false;
}
function ShowGridUrlInHTML(strUrl)
{ULSsa6:;
	if (strUrl.indexOf("?") > 0)
		strUrl=strUrl+"&";
	else
		strUrl=strUrl+"?";
	strUrl=strUrl+"ShowInGrid=HTML";
	return strUrl;
}
function SearchOnBodyLoad()
{ULSsa6:;
	var searchBox=document.getElementById('idSearchString');
	if (searchBox !=null && (searchBox.value.trim()===L_SharepointSearch_Text || searchBox.value.trim()===''))
	{
		searchBox.className="ms-sharepointsearchtext";
	}
}
function SearchOnBlur()
{ULSsa6:;
	var searchBox=document.getElementById('idSearchString');
	if (searchBox !=null && searchBox.value.trim()==='')
	{
		searchBox.value=L_SharepointSearch_Text;
		searchBox.className="ms-sharepointsearchtext";
	}
}
function SearchOnFocus()
{ULSsa6:;
	var searchBox=document.getElementById('idSearchString');
	if (searchBox !=null && searchBox.value.trim()===L_SharepointSearch_Text)
	{
		searchBox.value="";
		searchBox.className="ms-searchtext";
	}
}
function SubmitSearch()
{ULSsa6:;
	_SubmitSearchForView("");
}
function _SubmitSearchForView(ViewGuid)
{ULSsa6:;
	var frm=document.forms[0];
	var srchCtlName="SearchString"+ViewGuid;
	var searchText=frm.elements[srchCtlName].value;
	if (""==searchText)
	{
		var L_Enter_Text="Please enter one or more search words.";
		alert(L_Enter_Text);
		frm.elements[srchCtlName].focus();
	}
	else
	{
		var strDocUrl;
		strDocUrl=RemovePagingArgs(frm.action);
		if (typeof(bGridViewPresent) !="undefined" && bGridViewPresent)
			strDocUrl=ShowGridUrlInHTML(strDocUrl);
		frm.action=strDocUrl;
		frm.submit();
	}
}
function IsKeyDownSubmit(event)
{ULSsa6:;
	if (event !=null)
	{
		var charCode;
		var bKeyModifiers;
		if (browseris.ie)
		{
			charCode=event.keyCode;
			bKeyModifiers=event.altKey || event.ctrlKey;
		}
		else
		{
			charCode=event.which;
			bKeyModifiers=event.modifers &
						   (event.ALT_MASK | event.CONTROL_MASK);
		}
		if ((charCode==13) && !bKeyModifiers)
			return true;
	}
	return false;
}
function SearchViewKeyDown(guidView)
{ULSsa6:;
	if (IsKeyDownSubmit(event))
		_SubmitSearchForView(guidView);
}
function SearchKeyDown(event, strUrl)
{ULSsa6:;
	if (IsKeyDownSubmit(event))
	{
		_SubmitSearchRedirect(strUrl);
		return false;
	}
	return true;
}
function SearchKeyDownGoSearch(event)
{ULSsa6:;
	if(IsKeyDownSubmit(event))
	{
		GoSearch();
		return false;
	}
	return true;
}
function _AlertAndSetFocus(msg, fieldName)
{ULSsa6:;
	fieldName.focus();
	fieldName.select();
	window.alert(msg);
}
function _AlertAndSetFocusForDropdown(msg, fieldName)
{ULSsa6:;
	fieldName.focus();
	window.alert(msg);
}
function setElementValue(elemName, elemValue)
{ULSsa6:;
	var elem=document.getElementsByName(elemName).item(0);
	if (elem==null)
		return false;
	elem.value=elemValue;
	return true;
}
function GetMultipleSelectedText(frmElem) {ULSsa6:;
	if (frmElem) {
		var strret;
		strret="";
		for(var i=0; i < frmElem.options.length; i++)
			{
			if (frmElem.options[i].selected)
				strret+=","+frmElem.options[i].text;
			}
		if (strret.length > 0)
			strret=strret.substring(1);
		return strret;
	}
	else
		return "";
}
function GetCBSelectedValues(frm) {ULSsa6:;
	if (frm==null)
		return;
	var value=new Object();
	value.strList="";
	value.fAllChecked=true;
	for (var i=0;i<frm.elements.length;i++)
		{
		var e=frm.elements[i];
		if (e.type=="checkbox" && !e.disabled )
			{
			if (e.checked)
				{
				if (value.strList !="")
					value.strList+=",";
				value.strList+=e.value;
				}
			else
				value.fAllChecked=false;
			}
		}
	return value;
}
var fNewDoc=false;
var fNewDoc2=false;
var fNewDoc3=false;
var L_EditDocumentProgIDError_Text="'Edit Document' requires a Microsoft SharePoint Foundation-compatible application and web browser.";
var L_EditDocumentRuntimeError_Text="The document could not be opened for editing.  A Microsoft SharePoint Foundation compatible application could not be found to edit the document.";
var L_SPDesignerDownloadWindow_Text="Microsoft SharePoint Designer";
var SPDesignerDownloadUrl="http://r.office.microsoft.com/r/rlidBrowserToSPD";
var SPDesignerProgID="SharePoint.WebPartPage.Document";
function editDocumentWithProgID(strDocument, varProgID)
{ULSsa6:;
	if (fNewDoc)
	{
		if (strDocument.charAt(0)=="/" || strDocument.substr(0,3).toLowerCase()=="%2f")
			strDocument=document.location.protocol+"//"+document.location.host+strDocument;
		if ((!fNewDoc2) && (!fNewDoc3))
		{
			if(!EditDocumentButton.EditDocument(strDocument, varProgID))
				alert(L_EditDocumentRuntimeError_Text);
		}
		else
		{
			if(!EditDocumentButton.EditDocument2(window, strDocument, varProgID))
				alert(L_EditDocumentRuntimeError_Text);
		}
	}
	else
	{
		alert(L_EditDocumentProgIDError_Text);
	}
}
function GetSPDDownLoadUrl()
{ULSsa6:;
	var lang=navigator.userLanguage;
	if (!lang) lang=navigator.browserLanguage;
	return SPDesignerDownloadUrl+"?clid="+lang;
}
function EditInSPD(strDocument, bRefresh)
{ULSsa6:;
	var strSPDRedirectUrl=GetSPDDownLoadUrl();
	if (strDocument.charAt(0)=="/" )
	{
		strDocument=document.location.protocol+"//"+document.location.host+strDocument;
	}
	var EditDocument=StsOpenEnsureEx2("SharePoint.OpenDocuments.3");
	if (EditDocument !=null)
	{
		if(!EditDocument.EditDocument3(window, strDocument, false,SPDesignerProgID))
		{
			OpenPopUpPageWithTitle(strSPDRedirectUrl,null,null,null,L_SPDesignerDownloadWindow_Text);
		}
		else
		{
			if(bRefresh)
			{
				window.onfocus=RefreshOnNextFocus;
			}
		}
	}
	else
	{
		OpenPopUpPageWithTitle(strSPDRedirectUrl,null,null,null,L_SPDesignerDownloadWindow_Text);
	}
}
function editDocumentWithProgID2(strDocument, varProgID, varEditor, bCheckout,strhttpRoot, strCheckouttolocal)
{ULSsa6:;
	var errorCode=editDocumentWithProgIDNoUI(strDocument, varProgID, varEditor, bCheckout,strhttpRoot, strCheckouttolocal);
	if (errorCode==1)
	{
		if(varProgID==SPDesignerProgID)
		{
			var strSPDRedirectUrl=GetSPDDownLoadUrl();
			OpenPopUpPageWithTitle(strSPDRedirectUrl,null,null,null,L_SPDesignerDownloadWindow_Text);
		}
		else
		{
			alert(L_EditDocumentRuntimeError_Text);
		}
		window.onfocus=RefreshOnNextFocus;
	}
	else if (errorCode==2)
	{
		alert(L_EditDocumentProgIDError_Text);
	}
}
function editDocumentWithProgIDNoUI(strDocument, varProgID, varEditor, bCheckout,strhttpRoot, strCheckouttolocal)
{ULSsa6:;
	var objEditor;
	var fRet;
	var fUseLocalCopy=false;
	varEditor=varEditor.replace(/(?:\.\d+)$/, '');
	if (strDocument.charAt(0)=="/" || strDocument.substr(0,3).toLowerCase()=="%2f")
		strDocument=document.location.protocol+"//"+document.location.host+strDocument;
	var strextension=SzExtension(unescapeProperly(strDocument));
	if (FSupportCheckoutToLocal(strextension))
	{
		try
		{
			objEditor=StsOpenEnsureEx2(varEditor+".3");
			if (objEditor !=null )
			{
				if (bCheckout=="1")
				{
					if (!objEditor.CheckoutDocumentPrompt(strDocument, true, varProgID))
					return 1;
				}
				else
				{
					if (strCheckouttolocal=="1")
					fUseLocalCopy=true;
					if (!objEditor.EditDocument3(window, strDocument, fUseLocalCopy, varProgID))
					return 1;
				}
				var  fRefreshOnNextFocus=false;
				fRefreshOnNextFocus=objEditor.PromptedOnLastOpen();
				if (fRefreshOnNextFocus)
				{
					window.onfocus=RefreshOnNextFocus;
				}
				else
				{
					SetWindowRefreshOnFocus();
				}
				return;
			}
		}
		catch(e)
		{
		}
	}
	if (bCheckout=="1")
	{
		if (confirm(L_ConfirmCheckout_Text))
			NavigateToCheckinAspx(strhttpRoot,"FileName="+escapeProperly(unescapeProperly(strDocument))+"&Checkout=true");
		else
			return;
	}
	objEditor=StsOpenEnsureEx2(varEditor);
	if (objEditor !=null)
	{
		try
		{
			if (!objEditor.EditDocument2(window, strDocument, varProgID))
				return 1;
			window.onfocus=RefreshOnNextFocus;
			return;
		}
		catch (e)
		{
		}
		try
		{
			window.onfocus=null;
			if (SzExtension(strDocument)=="ppt" && varProgID=="")
				varProgID="PowerPoint.Slide";
			if (!objEditor.EditDocument(strDocument, varProgID))
				return 1;
			SetWindowRefreshOnFocus();
			return;
		}
		catch (e)
		{
			return 2;
		}
	}
	return 1;
}
function RefreshOnNextFocus()
{ULSsa6:;
	SetWindowRefreshOnFocus();
}
function createNewDocumentWithProgID2Ex(evt, strTemplate, strSaveLocation, strProgID, strProgID2, bXMLForm)
{ULSsa6:;
	createNewDocumentWithProgID2(strTemplate, strSaveLocation, strProgID, strProgID2, bXMLForm);
}
function createNewDocumentWithProgID2(strTemplate, strSaveLocation, strProgID, strProgID2, bXMLForm)
{ULSsa6:;
	if (!createNewDocumentWithProgIDCore(strTemplate, strSaveLocation, strProgID, bXMLForm, false))
	{
		createNewDocumentWithProgIDCore(strTemplate, strSaveLocation, strProgID2, bXMLForm, true);
	}
}
function createNewDocumentWithProgIDEx(evt, strTemplate, strSaveLocation, strProgID, bXMLForm)
{ULSsa6:;
	createNewDocumentWithProgID(strTemplate, strSaveLocation, strProgID, bXMLForm);
}
function createNewDocumentWithProgID(strTemplate, strSaveLocation, strProgID, bXMLForm)
{ULSsa6:;
	createNewDocumentWithProgIDCore(strTemplate, strSaveLocation, strProgID, bXMLForm, true);
}
function createNewDocumentWithProgIDCore(strTemplate, strSaveLocation, strProgID, bXMLForm, bWarning)
{ULSsa6:;
	var objEditor;
	var L_NewDocumentRuntimeError_Text;
	var L_NewDocumentError_Text;
	var fRefreshOnNextFocus=false;
	if (bXMLForm)
	{
		var L_NewDocumentRuntimeError_Text=L_NewFormLibTb1_Text;
		var L_NewDocumentError_Text=L_NewFormLibTb2_Text;
	}
	else
	{
		var L_NewDocumentRuntimeError_Text=L_NewDocLibTb1_Text;
		var L_NewDocumentError_Text=L_NewDocLibTb2_Text;
	}
	try
	{
		objEditor=StsOpenEnsureEx2(strProgID+".2");
		if (!objEditor.CreateNewDocument2(window, strTemplate, strSaveLocation))
			alert(L_NewDocumentRuntimeError_Text);
		fRefreshOnNextFocus=objEditor.PromptedOnLastOpen();
		if (fRefreshOnNextFocus)
		{
			window.onfocus=RefreshOnNextFocus;
		}
		else
		{
			SetWindowRefreshOnFocus();
		}
		return true;
	}
	catch (e)
	{
	}
	try
	{
		objEditor=StsOpenEnsureEx2(strProgID+".1");
		window.onfocus=null;
		if (!objEditor.CreateNewDocument(strTemplate, strSaveLocation))
			alert(L_NewDocumentRuntimeError_Text);
		SetWindowRefreshOnFocus();
		return true;
	}
	catch (e)
	{
		if (bWarning)
			alert(L_NewDocumentError_Text);
	}
}
function createNewDocumentWithRedirect2(evt, strTemplate, strSaveLocation, strProgID, bXMLForm, strRedirectUrl, sron, defaultItemOpen)
{ULSsa6:;
	createNewDocumentWithRedirect(strTemplate, strSaveLocation, strProgID, bXMLForm, strRedirectUrl, sron, defaultItemOpen)
}
function createNewDocumentWithRedirect(strTemplate, strSaveLocation, strProgID, bXMLForm, strRedirectUrl, sron, defaultItemOpen)
{ULSsa6:;
	if(sron)
	{
		if(IsClientAppInstalled(strProgID))
		{
			createNewInClient(strTemplate, strSaveLocation, strProgID, bXMLForm);
		}
		else
		{
			createNewInBrowser(strRedirectUrl, strSaveLocation, defaultItemOpen);
		}
	}
	else
	{
		if (IsClientAppInstalled(strProgID) && defaultItemOpen !=1)
		{
			createNewInClient(strTemplate, strSaveLocation, strProgID, bXMLForm);
		}
		else
		{
			createNewInBrowser(strRedirectUrl, strSaveLocation, defaultItemOpen);
		}
	}
}
function createNewInClient(strTemplate, strSaveLocation, strProgID, bXMLForm)
{ULSsa6:;
	var strIndependentProgId=strProgID.replace(/(?:\.\d+)$/, '');
	createNewDocumentWithProgID(strTemplate, strSaveLocation, strIndependentProgId, bXMLForm);
}
function createNewInBrowser(strRedirectUrl, strSaveLocation, defaultItemOpen)
{ULSsa6:;
	strRedirectUrl=strRedirectUrl+"&SaveLocation="+makeAbsUrl(escapeProperly(strSaveLocation));
	strRedirectUrl=AddSourceToUrl(strRedirectUrl);
	strRedirectUrl=strRedirectUrl+"&DefaultItemOpen="+defaultItemOpen
	STSNavigate(strRedirectUrl);
}
function LRUCache()
{ULSsa6:;
	this.state=new Array();
	this.ageStack=new Array();
	this.count=0;
}
function LRUCache_Add(cache, itemName)
{ULSsa6:;
	if (!cache)
	{
		return;
	}
	oldAge=cache.state[itemName];
	if (oldAge !=null)
	{
		cache.ageStack[oldAge]=null;
	}
	else
	{
		cache.count++;
	}
	age=cache.ageStack.length;
	cache.state[itemName]=age;
	cache.ageStack.push(itemName);
}
function LRUCache_Remove(cache, itemName)
{ULSsa6:;
	if (!cache)
		return;
	age=cache.state[itemName];
	if (age !=null)
	{
		cache.ageStack[age]=null;
		cache.state[itemName]=null;
		cache.count--;
	}
	else
	{
	}
}
function _AddGroupToCookie(groupName)
{ULSsa6:;
	var webPartID=ExpGroupFetchWebPartID(groupName);
	if (webPartID==null)
		return;
	LRUCache_Add(g_ExpGroupWPState, webPartID);
	if (g_ExpGroupTable[webPartID]==null)
	{
		g_ExpGroupTable[webPartID]=new LRUCache();
	}
	var groupString=ExpGroupFetchGroupString(groupName);
	if (groupString==null)
		return;
	LRUCache_Add(g_ExpGroupTable[webPartID], groupString);
	ExpGroupRenderCookie();
}
function _RemoveGroupFromCookie(groupName)
{ULSsa6:;
	var webPartID=ExpGroupFetchWebPartID(groupName);
	if (webPartID==null)
		return;
	if (g_ExpGroupTable[webPartID]==null)
		return;
	LRUCache_Add(g_ExpGroupWPState, webPartID);
	var groupString=ExpGroupFetchGroupString(groupName);
	if (groupString==null)
		return;
	var aGroupString;
	for (aGroupString in g_ExpGroupTable[webPartID].state)
	{
		if (g_ExpGroupTable[webPartID].state[aGroupString] !=null &&
			aGroupString.substring(0,groupString.length)==groupString)
		{
			LRUCache_Remove(g_ExpGroupTable[webPartID], aGroupString);
		}
	}
	ExpGroupRenderCookie();
}
function ExpGroupRenderCookie()
{ULSsa6:;
	if (!g_ExpGroupWPState)
		return;
	var newWPString=ExpGroupWPListName+"=";
	var numWPRendered=0;
	var ix;
	for (ix=g_ExpGroupWPState.ageStack.length - 1; ix >=0; ix--)
	{
		if (g_ExpGroupWPState.ageStack[ix] !=null)
		{
			var webPartID=g_ExpGroupWPState.ageStack[ix];
			if (numWPRendered==ExpGroupMaxWP)
			{
				DeleteCookie(ExpGroupCookiePrefix+webPartID);
				break;
			}
			else if (g_ExpGroupTable[webPartID]==null)
			{
				numWPRendered++;
				if (numWPRendered > 1)
					newWPString+=escape(ExpGroupCookieDelimiter);
				newWPString+=escape(webPartID);
			}
			else if (g_ExpGroupTable[webPartID].count==0)
			{
				DeleteCookie(ExpGroupCookiePrefix+webPartID);
			}
			else if (numWPRendered < ExpGroupMaxWP)
			{
				numWPRendered++;
				ExpGroupRenderCookieForWebPart(webPartID);
				if (numWPRendered > 1)
					newWPString+=escape(ExpGroupCookieDelimiter);
				newWPString+=escape(webPartID);
			}
		}
	}
	if (numWPRendered==0)
	{
		DeleteCookie(ExpGroupWPListName);
	}
	else
	{
		document.cookie=newWPString;
	}
}
function ExpGroupRenderCookieForWebPart(webPartID)
{ULSsa6:;
	if (!g_ExpGroupTable[webPartID].ageStack)
		return;
	var newCookieString=ExpGroupCookiePrefix+webPartID+"=";
	var bFirst=true;
	var ix;
	for (ix=g_ExpGroupTable[webPartID].ageStack.length - 1; ix >=0; ix--)
	{
		if (g_ExpGroupTable[webPartID].ageStack[ix] !=null)
		{
			var groupString=g_ExpGroupTable[webPartID].ageStack[ix];
			var newPortion="";
			if (!bFirst)
				newPortion+=escape(ExpGroupCookieDelimiter);
			newPortion+=escape(groupString);
			if (newCookieString.length+newPortion.length <=ExpGroupMaxCookieLength)
			{
				newCookieString+=newPortion;
				bFirst=false;
			}
		}
	}
	document.cookie=newCookieString+";";
}
function ExpDataViewGroupOnPageLoad()
{ULSsa6:;
	ExpGroupOnPageLoad("PageLoad");
}
function ExpGroupOnPageLoad(isDataView)
{ULSsa6:;
	flag=document.getElementById("GroupByColFlag");
	if (flag !=null)
	{
		g_ExpGroupNeedsState=true;
		ExpGroupParseCookie(isDataView);
	}
}
function ExpGroupParseCookie(isDataView)
{ULSsa6:;
	var webPartListString=GetCookie(ExpGroupWPListName);
	if (webPartListString==null)
		return;
	g_ExpGroupParseStage=true;
	var webPartList=webPartListString.split(ExpGroupCookieDelimiter);
	var ix;
	for (ix=webPartList.length - 1; ix >=0; ix--)
	{
		var webPartID=webPartList[ix];
		LRUCache_Add(g_ExpGroupWPState, webPartID);
		if (g_ExpGroupTable[webPartID]==null)
		{
			if (document.getElementById("GroupByCol"+webPartID) !=null)
				ExpGroupParseCookieForWebPart(webPartID, isDataView);
		}
	}
	g_ExpGroupParseStage=false;
	if (g_ExpGroupQueue.length > 0)
	{
		ExpGroupFetchData(g_ExpGroupQueue.shift(), isDataView);
	}
}
function ExpGroupParseCookieForWebPart(webPartID, isDataView)
{ULSsa6:;
	var groupListString=GetCookie(ExpGroupCookiePrefix+webPartID);
	if (groupListString==null)
		return;
	var groupList=groupListString.split(ExpGroupCookieDelimiter);
	var ix;
	g_ExpGroupTable[webPartID]=new LRUCache();
	for (ix=groupList.length - 1; ix >=0; ix--)
	{
		var groupString=groupList[ix];
		LRUCache_Add(g_ExpGroupTable[webPartID], groupString);
	}
	var loadedGroups=new Array();
	var viewTable=document.getElementById("GroupByCol"+webPartID).parentNode;
	tbodyTags=viewTable.getElementsByTagName("TBODY");
	for (ix=0; ix < tbodyTags.length; ix++)
	{
		var groupString=tbodyTags[ix].getAttribute("groupString");
		if (groupString !=null)
		{
			var tbodyId=tbodyTags[ix].id;
			if (tbodyId==null)
				continue;
			var groupName=tbodyId.substring(4, tbodyId.length);
			if (g_ExpGroupTable[webPartID].state[groupString] !=null &&
				loadedGroups[groupName]==null)
			{
				ExpCollGroup(groupName, "img_"+groupName, isDataView);
				loadedGroups[groupName]=true;
				tbody=document.getElementById("tbod"+groupName+"_");
				if (tbody !=null)
				{
					isLoaded=tbody.getAttribute("isLoaded");
					if (isLoaded=="false")
						g_ExpGroupQueue.push(groupName);
				}
			}
		}
	}
	var aGroupName;
	for (aGroupName in loadedGroups)
	{
		var index=aGroupName.indexOf("_");
		if (index !=aGroupName.length - 1 && index !=-1)
		{
			var parentName=aGroupName.substring(0, index+1);
			if (loadedGroups[parentName]==null)
			{
				var parentString=ExpGroupFetchGroupString(parentName);
				if (parentString !=null)
				{
					LRUCache_Add(g_ExpGroupWPState, parentString);
					ExpCollGroup(parentName, "img_"+parentName, isDataView);
					loadedGroups[parentString]=true;
				}
				else
				{
				}
			}
		}
	}
}
function _ExpGroupBy(formObj)
{ULSsa6:;
	if ((browseris.w3c) && (!browseris.ie)) {
		document.all=document.getElementsByTagName("*");
	}
	docElts=document.all;
	numElts=docElts.length;
	images=formObj.getElementsByTagName("IMG");
	img=images[0];
	srcPath=img.src;
	index=srcPath.lastIndexOf("/");
	imgName=srcPath.slice(index+1);
	var displayStr="auto";
	if (imgName=='plus.gif')
	{
		displayStr="";
		img.src='/_layouts/images/minus.gif';
	}
	else
	{
		displayStr="none";
		img.src='/_layouts/images/plus.gif';
	}
	oldName=img.name;
	img.name=img.alt;
	img.alt=oldName;
	spanNode=img;
	while(spanNode !=null)
	{
		spanNode=spanNode.parentNode;
		if (spanNode !=null &&
			spanNode.id !=null &&
			spanNode.id.length > 5 &&
			spanNode.id.substr(0, 5)=="group")
			break;
	}
	parentNode=spanNode;
	while(parentNode !=null)
	{
		parentNode=parentNode.parentNode;
		if (parentNode !=null &&
			parentNode.tagName=="TABLE")
			break;
	}
	lastNode=null;
	if (parentNode !=null)
	{
		lastNode=parentNode.lastChild;
		if (lastNode !=null && lastNode.tagName=="TBODY")
			lastNode=lastNode.lastChild;
		if (lastNode !=null && lastNode.tagName=="TR" && lastNode.lastChild !=null)
			lastNode=lastNode.lastChild;
	}
	for(var i=0;i<numElts;i++)
	{
		var childObj=docElts.item(i);
		if (childObj==spanNode)
			break;
	}
	ID=spanNode.id.slice(5);
	displayStyle=displayStr;
	for(var j=i+1; j<numElts; j++)
	{
		var childObj=docElts.item(j);
		if (childObj.id.length > 5 &&
			childObj.id.substr(0, 5)=="group")
		{
			curID=childObj.id.slice(5);
			if (curID <=ID)
				return;
		}
		parentNode=childObj;
		while(parentNode !=null)
		{
			parentNode=parentNode.parentNode;
			if (parentNode==spanNode)
				break;
		}
		if (parentNode==spanNode)
			continue;
		if (childObj.id !=null && childObj.id.substring(0, 5)=="group")
			displayStr=displayStyle;
		if (childObj.id !=null && childObj.id.substring(0, 8)=="footer"+ID)
			displayStr=displayStyle;
		if (displayStyle !="none" &&
			childObj !=img &&
			childObj.tagName=="IMG" &&
			childObj.src !=null)
		{
			if (childObj.src.slice(childObj.src.length - 25)=='/_layouts/images/plus.gif')
			{
				displayStr="none";
			}
			else if (childObj.src.slice(childObj.src.length - 26)=='/_layouts/images/minus.gif')
			{
				displayStr="";
			}
		}
		if (childObj.tagName==spanNode.tagName &&
			childObj.id !="footer")
		{
			childObj.style.display=displayStr;
		}
		if ((childObj.tagName=="TABLE" && lastNode==null) || childObj==lastNode)
			break;
	}
}
function SzExtension(szHref)
{ULSsa6:;
	var sz=new String(szHref);
	var re=/^.*\.([^\.]*)$/;
	return sz.replace(re, "$1").toLowerCase();
}
function SzServer(szHref)
{ULSsa6:;
	var sz=new String(szHref);
	var re=/^([^:]*):\/\/([^\/]*).*$/;
	return sz.replace(re, "$1://$2");
}
var v_stsOpenDoc=null;
var v_strStsOpenDoc=null;
function NavigateParentOrSelf(ele, strUrl)
{ULSsa6:;
	if(ele.target=="_top")
	{
		window.frameElement.navigateParent(strUrl);
	}
	else
	{
		STSNavigate(strUrl);
	}
}
function StsOpenEnsureEx(szProgId)
{ULSsa6:;
	if (v_stsOpenDoc==null || v_strStsOpenDoc !=szProgId)
	{
	 if (window.ActiveXObject)
		{
			try
			{
				v_stsOpenDoc=new ActiveXObject(szProgId);
				v_strStsOpenDoc=szProgId;
			}
			catch(e)
			{
				v_stsOpenDoc=null;
				v_strStsOpenDoc=null;
			};
		}
	}
	return v_stsOpenDoc;
}
function _DispDocItem(ele,strProgId)
{ULSsa6:;
	return _DispDocItemEx(ele,'FALSE','FALSE','FALSE',strProgId);
}
function _DispDocItemExWithServerRedirect(ele, objEvent, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strProgId, iDefaultItemOpen, strServerFileRedirect)
{ULSsa6:;
	var fIsServerFile=strServerFileRedirect !=null && strServerFileRedirect !="";
	var fIsClientAppInstalled=IsClientAppInstalled(strProgId) && HasRights(0x10, 0x0);
	if (fIsServerFile)
	{
	   strServerFileRedirect=strServerFileRedirect.substring(1);
	   fIsServerFile=(strServerFileRedirect !="");
	}
	if (fIsServerFile)
	{
		if (iDefaultItemOpen==1 || !fIsClientAppInstalled)
		{
			var strUrl=strServerFileRedirect;
			strUrl=AddSourceToUrl(strUrl);
			strUrl=strUrl+"&DefaultItemOpen="+DocOpen.BROWSER;
			if (window.location.search.match("[?&]IsDlg=1"))
				window.frameElement.navigateParent(strUrl);
			else
			{
				if(objEvent.shiftKey || objEvent.ctrlKey)
				{
				   return true;
				}
				else
				{
					NavigateParentOrSelf(ele, strUrl);
				}
			}
			objEvent.cancelBubble=true;
			objEvent.returnValue=false;
			return false;
		}
	}
	return DispDocItemExWithEvent(ele, objEvent, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strProgId);
}
var L_OpenDocumentLocalError_Text="This document was being edited offline, but there is no application configured to open the document from SharePoint.  The document can only be opened for reading.";
function _DispDocItemEx(ele, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strProgId)
{ULSsa6:;
	return DispDocItemExWithEvent(ele, null, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strProgId);
}
function DispDocItemExWithEvent(ele, objEvent, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strProgId)
{ULSsa6:;
	itemTable=FindSTSMenuTable(ele, "CTXName");
	if ((!browseris.ie || !browseris.win32) && !IsSupportedMacBrowser() && !IsSupportedFirefoxOnWin())
	{
		if (browseris.ie)
			event.cancelBubble=false;
		var strUrl=ele.href;
		if (window.location.search.match("[?&]IsDlg=1"))
			window.frameElement.navigateParent(strUrl);
		else
			STSNavigate(strUrl);
		return false;
	}
	var stsOpen;
	var szHref;
	var szExt;
	var fRet=true;
	var szFileType=itemTable !=null ? GetAttributeFromItemTable(itemTable, "Ext", "FileType") : "";
	var szAppId="";
	var tblFileDlg=document.getElementById("FileDialogViewTable");
	if (tblFileDlg !=null)
	{
		if (browseris.ie)
		{
			event.cancelBubble=false;
			event.returnValue=false;
		}
		return true;
	}
	szHref=itemTable !=null ? GetAttributeFromItemTable(itemTable, "Url", "ServerUrl") : "";
	if (szHref==null || szHref=="")
		szHref=ele.href;
	else
		szHref=SzServer(ele.href)+szHref;
	szExt=SzExtension(szHref);
	if ((currentItemProgId==null) && (itemTable!=null))
		currentItemProgId=GetAttributeFromItemTable(itemTable, "Type", "HTMLType");
	if (currentItemProgId !=null)
		szAppId=currentItemProgId;
	if (FDefaultOpenForReadOnly(szExt))
	{
	   if (strProgId.indexOf("SharePoint.OpenDocuments") >=0)
			strProgId="SharePoint.OpenDocuments.3";
	}
	else if (!FSupportCheckoutToLocal(szExt))
	{
		strProgId="";
	}
	if ((currentItemCheckedOutUserId==null) && (itemTable!=null))
		currentItemCheckedOutUserId=itemTable.COUId;
	if ((currentItemCheckedoutToLocal==null) && (itemTable!=null))
		currentItemCheckedoutToLocal=GetAttributeFromItemTable(itemTable, "COut", "IsCheckedoutToLocal ");
	if( ((currentItemCheckedOutUserId !=null) &&
		(currentItemCheckedOutUserId !="") &&
		(currentItemCheckedOutUserId==ctx.CurrentUserId ) &&
		(strProgId==""  || ((strProgId.indexOf("SharePoint.OpenDocuments")) >=0)) &&
		FSupportCheckoutToLocal(szExt))||
		(strProgId=="SharePoint.OpenDocuments"))
	{
		strProgId="SharePoint.OpenDocuments.3";
	}
	var stsopenVersion=2;
	if(strProgId !='' && HasRights(0x10, 0x0))
	{
		if ((strProgId.indexOf(".3")) >=0)
			stsopenVersion=3;
		stsOpen=StsOpenEnsureEx2(strProgId);
		if (stsOpen==null && stsopenVersion==3)
		{
			strProgId=strProgId.replace(".3",".2");
			stsOpen=StsOpenEnsureEx2(strProgId);
			stsopenVersion=2;
		}
	}
	if (stsOpen !=null)
	{
		if (stsopenVersion==2 ||
			((itemTable==null) && (currentItemCheckedOutUserId==null))||
			(ctx.isVersions==1 && (itemTable==null || itemTable.isMostCur=="0")))
		{
			try
			{
				if ((currentItemCheckedOutUserId !=null) &&
					(currentItemCheckedOutUserId !="") &&
					(currentItemCheckedOutUserId==ctx.CurrentUserId ||
					ctx.CurrentUserId==null ))
				{
					if (currentItemCheckedoutToLocal=='1')
					{
						 alert(L_OpenDocumentLocalError_Text);
						 fRet=false;
					}
					else
						fRet=stsOpen.EditDocument2(window, szHref, szAppId);
				}
				else
				{
					fRet=stsOpen.ViewDocument2(window, szHref, szAppId);
				}
			}
			catch(e)
			{
				fRet=false;
			}
			if (fRet)
				window.onfocus=RefreshOnNextFocus;
		}
		else
		{
			var iOpenFlag=0;
			if (currentItemCheckedOutUserId !="")
			{
				if ((currentItemCheckedOutUserId !=ctx.CurrentUserId) && ( ctx.CurrentUserId !=null))
					iOpenFlag=1;
				else if (currentItemCheckedoutToLocal==null ||
					currentItemCheckedoutToLocal !='1')
					iOpenFlag=2;
				else
					iOpenFlag=4;
			}
			else if (!HasRights(0x0, 0x4)    ||
					  FDefaultOpenForReadOnly(szExt))
				iOpenFlag=1;
			else if (ctx.isForceCheckout==true)
				iOpenFlag=3;
			try
			{
				fRet=stsOpen.ViewDocument3(window, szHref,iOpenFlag, szAppId);
			}
			catch(e)
			{
				fRet=false;
			}
			if (fRet)
			{
				var fRefreshOnNextFocus=stsOpen.PromptedOnLastOpen();
				if (fRefreshOnNextFocus)
					window.onfocus=RefreshOnNextFocus;
				else
					SetWindowRefreshOnFocus();
			}
		}
	}
	else if (currentItemCheckedoutToLocal=='1')
	{
		 alert(L_OpenDocumentLocalError_Text);
	}
	if (stsOpen==null || !fRet)
	{
		if (fTransformServiceOn=='TRUE' &&
			fShouldTransformExtension=='TRUE' &&
			fTransformHandleUrl=='TRUE')
		{
			if (itemTable==null)
				return fRet;
			if (browseris.ie)
			{
				event.cancelBubble=true;
				event.returnValue=false;
			}
			else if(IsSupportedMacBrowser() || IsSupportedFirefoxOnWin())
			{
				if (objEvent.preventDefault)
					objEvent.preventDefault();
				if (objEvent.stopPropagation)
					objEvent.stopPropagation();
			}
			var getHttpRoot=new Function("return "+itemTable.getAttribute("CTXName")+".HttpRoot;");
			var strUrl=getHttpRoot()+"/_layouts"+"/htmltrverify.aspx?doc="+escapeProperly(szHref);
			if (window.location.search.match("[?&]IsDlg=1"))
				window.frameElement.navigateParent(strUrl);
			else
				GoToPage(strUrl);
		}
		else if (window.location.search.match("[?&]IsDlg=1"))
			window.frameElement.navigateParent(ele.href);
		else
			STSNavigate(ele.href);
		return false;
	}
	if (browseris.ie)
	{
		event.cancelBubble=true;
		event.returnValue=false;
	}
	else if (IsSupportedMacBrowser() || IsSupportedFirefoxOnWin())
	{
		 if (stsOpen !=null && fRet)
		 {
	         if (objEvent.preventDefault)
	     	     objEvent.preventDefault();
	         if (objEvent.stopPropagation)
	      	     objEvent.stopPropagation();
	     }
	     return true;
	}
	return fRet;
}
function DispDocItemEx2(ele, objEvent, fTransformServiceOn, fShouldTransformExtension,
	fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId, strServerFileRedirect)
{ULSsa6:;
	var fRedirect=false;
	var fIsServerFile=strServerFileRedirect !=null && strServerFileRedirect !="";
	var fIsClientAppInstalled=IsClientAppInstalled(strProgId) && HasRights(0x10, 0x0);
	if (fIsServerFile)
	{
		if (iDefaultItemOpen==1 || !fIsClientAppInstalled)
		{
			var strUrl=strServerFileRedirect;			
			strUrl=AddSourceToUrl(strUrl);
			strUrl=strUrl+"&DefaultItemOpen="+DocOpen.BROWSER;
			if (window.location.search.match("[?&]IsDlg=1"))
				window.frameElement.navigateParent(strUrl);
			else
			{
				if(objEvent.shiftKey || objEvent.ctrlKey)
				{
				   return true;
				}
				else
				{
					NavigateParentOrSelf(ele, strUrl);
				}
			}
			objEvent.cancelBubble=true;
			objEvent.returnValue=false;
			return false;
		}
		else if (fIsClientAppInstalled)
		{
			if (strProgId=="" || strProgId.indexOf("SharePoint.OpenDocuments") >=0)
			{
				  return DispDocItemExWithEvent(ele, objEvent, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strHtmlTrProgId);
			}
			else
			{
				if (!ViewDoc(ele.href, strProgId))
				{
					var errorCode=editDocumentWithProgIDNoUI(ele.href, currentItemProgId, strProgId, false, ctx.HttpRoot, "0");
					if ((errorCode==1) || (errorCode==2))
					{
						var strUrl=AddSourceToUrl(strServerFileRedirect);
						if (window.location.search.match("[?&]IsDlg=1"))
							window.frameElement.navigateParent(strUrl);
						else
						{
							NavigateParentOrSelf(ele, strUrl);
						}
					}
				}
				objEvent.cancelBubble=true;
				objEvent.returnValue=false;
				return false;
			}
		}
	}
	return DispDocItemExWithEvent(ele, objEvent, fTransformServiceOn, fShouldTransformExtension, fTransformHandleUrl, strProgId);
}
function DispDocItemExWithOutContext(ele, objEvent, fTransformServiceOn, fShouldTransformExtension,
	fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId, strHtmlType, strServerFileRedirect,
	strCheckoutUser, strCurrentUser, strRequireCheckout, strCheckedoutTolocal, strPermmask)
{ULSsa6:;
	DispEx(ele, objEvent, fTransformServiceOn, fShouldTransformExtension,
			fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId, strHtmlType, strServerFileRedirect,
			strCheckoutUser, strCurrentUser, strRequireCheckout, strCheckedoutTolocal, strPermmask);
}
function AddSourceToUrl(url)
{ULSsa6:;
	var source=GetSource();
	var totalUrlLength=url.length+source.length;
	if(totalUrlLength > 1950)
	{
		return url;
	}
	else
	{
		var ch=url.indexOf('?') >=0 ? '&' : '?';
		return (url+ch+"Source="+source);		
	}
}
function _VerifyFolderHref(ele, objEvent, url, strHtmlTrProgId, iDefaultItemOpen, strProgId, strHtmlType, strServerFileRedirect)
{ULSsa6:;
	var fIsServerFile=		strHtmlType !=null && strHtmlType !="" &&
		strServerFileRedirect !=null && strServerFileRedirect !="";
	if (fIsServerFile)
	{
	   strServerFileRedirect=strServerFileRedirect.substring(1);
	   fIsServerFile=(strServerFileRedirect !="");
	}
	if (fIsServerFile)
	{
		var strUrl=strServerFileRedirect;
		strUrl=AddSourceToUrl(strUrl);
		strUrl=strUrl+"&DefaultItemOpen="+DocOpen.BROWSER;
		ele.href=STSPageUrlValidation(strUrl);
		objEvent.cancelBubble=true;
		objEvent.returnValue=true;
		DetachEvent('mousedown', VerifyFolderHref, ele);
	}
	return false;
}
function _VerifyHref(ele, objEvent, iDefaultItemOpen, strProgId, strServerFileRedirect)
{ULSsa6:;
	var fIsServerFile=strServerFileRedirect !=null && strServerFileRedirect !="";
	var fIsClientAppInstalled=IsClientAppInstalled(strProgId) && HasRights(0x10, 0x0);
	if (fIsServerFile)
	{
	   strServerFileRedirect=strServerFileRedirect.substring(1);
	   fIsServerFile=(strServerFileRedirect !="");
	}
	if(fIsServerFile)
	{
		if (iDefaultItemOpen==1 || !fIsClientAppInstalled)
		{
			var strUrl=strServerFileRedirect;
			strUrl=AddSourceToUrl(strUrl);
			strUrl=strUrl+"&DefaultItemOpen="+DocOpen.BROWSER
			ele.href=STSPageUrlValidation(strUrl);
			objEvent.cancelBubble=true;
			objEvent.returnValue=true;
		}
		DetachEvent('mousedown', VerifyHref, ele);
	}
	return false;
}
function _DispEx(ele, objEvent, fTransformServiceOn, fShouldTransformExtension,
	fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId, strHtmlType, strServerFileRedirect,
	strCheckoutUser, strCurrentUser, strRequireCheckout, strCheckedoutTolocal, strPermmask)
{ULSsa6:;
	if(objEvent.shiftKey || objEvent.ctrlKey)
	{
	   return true;
	}
	var tblFileDlg=document.getElementById("FileDialogViewTable");
	if (tblFileDlg !=null)
	{
		objEvent.cancelBubble=false;
		objEvent.returnValue=false;
		return true;
	}
	if (typeof(ctx)=="undefined" || ctx==null)
		ctx=new ContextInfo();
	ctx.CurrentUserId=strCurrentUser;
	if (strRequireCheckout=='1')
		ctx.isForceCheckout=true;
	else
		ctx.isForceCheckout=false;
	currentItemCheckedOutUserId=strCheckoutUser;
	currentItemCheckedoutToLocal=strCheckedoutTolocal;
	currentItemProgId=strHtmlType;
	if (strPermmask !=null && strPermmask !='')
		{
		SetCurrentPermMaskFromString(strPermmask, null);
		if (iDefaultItemOpen=="0" && !HasRights(0x0, 0x20))
			iDefaultItemOpen="1";
		}
	objEvent.cancelBubble=true;
	if (strServerFileRedirect !=null && strServerFileRedirect !='')
		strServerFileRedirect=strServerFileRedirect.substring(1);
	return DispDocItemEx2(ele, objEvent, fTransformServiceOn, fShouldTransformExtension,
		fTransformHandleUrl, strHtmlTrProgId, iDefaultItemOpen, strProgId, strServerFileRedirect);
}
function IsClientAppInstalled(strProgId)
{ULSsa6:;
	var stsOpen=null;
	if(strProgId !='')
	{
		stsOpen=StsOpenEnsureEx2(strProgId);
	}
	return stsOpen !=null;
}
function ViewDoc(url,strProgId)
{ULSsa6:;
	var stsOpen=StsOpenEnsureEx2(strProgId);
	var fRet=false;
	if (stsOpen !=null)
	{
		try
		{
			fRet=stsOpen.ViewDocument2(window, url);
		}
		catch(e)
		{
			fRet=false;
		}
	}
	return fRet;
}
function _PortalPinToMyPage(eForm, portalUrl, instanceID)
{ULSsa6:;
	eForm.action=portalUrl+'_vti_bin/portalapi.aspx?Cmd=PinToMyPage';
	eForm.ReturnUrl.value=window.location.href;
	eForm.ListViewUrl.value=MakeMtgInstanceUrl(eForm.ListViewUrl.value, instanceID);
	eForm.submit();
}
function _PortalPinToMyPage(eForm, portalUrl, instanceId, listTitle, listDescription, listViewUrl, baseType, serverTemplate)
{ULSsa6:;
	eForm.action=portalUrl+'_vti_bin/portalapi.aspx?Cmd=PinToMyPage';
	SetFieldValue(eForm,"ReturnUrl",window.location.href);
	SetFieldValue(eForm,"ListViewUrl",MakeMtgInstanceUrl(listViewUrl, instanceId));
	SetFieldValue(eForm,"ListTitle",listTitle);
	SetFieldValue(eForm,"ListDescription",listDescription);
	SetFieldValue(eForm,"BaseType",baseType);
	SetFieldValue(eForm,"ServerTemplate",serverTemplate);
	eForm.submit();
}
function SetFieldValue(eForm, fieldName, value)
{ULSsa6:;
	var field=eForm[fieldName];
	if (field==null)
	{
		field=document.createElement("INPUT");
		field.setAttribute("type","hidden");
		field.setAttribute("name",fieldName);
		eForm.appendChild(field);
	}
	field.value=value;
}
function _MoveToViewDate(strdate, view_type, ctxid)
{ULSsa6:;
	if (FV4UI() && typeof(_fV4Calendar) !="undefined" && _fV4Calendar)
	{
		var fn=function(){ULSsa6:;
			var ctrl;
			if (ctxid)
				ctrl=SP.UI.ApplicationPages.CalendarInstanceRepository.lookupInstance(ctxid);
			else
				ctrl=SP.UI.ApplicationPages.CalendarInstanceRepository.firstInstance();
			if (ctrl){
				if (view_type !=null)
					ctrl.moveToViewType(view_type);
				else
					ctrl.moveToDate(strdate);
			}
		};
		AjaxCalendarCall(fn);
	}
	else
	{
		MoveToViewDatePostBack(strdate, view_type);
	}
}
function MoveToViewDatePostBack(strdate, view_type)
{ULSsa6:;
	var wUrl=window.location.href;
	if (strdate !=null)
		wUrl=StURLSetVar2(wUrl,"CalendarDate",escapeProperly(strdate));
	if (view_type !=null)
		wUrl=StURLSetVar2(wUrl,"CalendarPeriod",view_type);
	_SubmitFormPost(wUrl, true);
}
function AjaxCalendarCall(fn)
{ULSsa6:;
	var defd;
	try
	{
		defd=typeof(SP.UI.ApplicationPages.CalendarInstanceRepository);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.js", defd, fn);
}
function _MoveToDate(strdate, ctxid)
{ULSsa6:;
	_MoveToViewDate(strdate, null, ctxid);
}
function MoveToToday()
{ULSsa6:;
	_MoveToViewDate("", null);
}
function MoveView(viewtype)
{ULSsa6:;
	_MoveToViewDate(null , viewtype);
}
function _ClickDay(date)
{ULSsa6:;
	_MoveToDate(date);
}
function GetIframe()
{ULSsa6:;
	return null;
}
function _GetMonthView(str)
{ULSsa6:;
	var wUrl=window.location.href;
	var ExpWeek=document.getElementById("ExpandedWeeksId");
	if(ExpWeek!=null)
		ExpWeek.value=str;
	else
		return ;
	_SubmitFormPost(wUrl, true);
}
function NewItemDT(url,day, time)
{ULSsa6:;
	if (url==null)
		return ;
	if (time !=null)
	  url=StURLSetVar2(url,"CalendarTime",time);
	if (day !=null)
	  url=StURLSetVar2(url,"CalendarDate",day);
	_NewItem(url, false);
}
function ClickTime(url, time)
{ULSsa6:;
  NewItemDT(url, null, time);
}
function NewItemDay(url, day)
{ULSsa6:;
  NewItemDT(url, day, null);
}
function ScrollToAnchorInInnerScrollPane(formName, hiddenFieldName, textInHref)
{ULSsa6:;
	try
	{
		var form=document.getElementById(formName);
		var anchor=document.getElementById(form[hiddenFieldName].value);
		if (typeof(anchor)=="undefined" || anchor==null)
			throw "";
		var iconAnchor=anchor.parentNode.previousSibling;
		if (typeof(iconAnchor) !="undefined" && iconAnchor !=null)
		{
			var expandIconAnchor=iconAnchor.previousSibling;
			if (typeof(expandIconAnchor) !="undefined" && expandIconAnchor !=null)
				anchor=expandIconAnchor;
			else
				anchor=iconAnchor;
		}
		else
			throw "";
	}
	catch(e)
	{
		var tempAnchor=null;
		var anchorLength=document.anchors.length;
		for (var i=0; i < anchorLength; i++)
		{
			tempAnchor=document.anchors[i];
			var href=tempAnchor.href;
			if (href.search(textInHref) !=-1)
			{
				anchor=tempAnchor;
				break;
			}
		}
	}
	if (typeof(anchor) !="undefined" && anchor !=null)
	{
		var tableNode=anchor.parentNode;
		while (tableNode !=null && tableNode.tagName !="TABLE")
			tableNode=tableNode.parentNode;
		if (typeof(tableNode) !="undefined" && tableNode !=null)
		{
			var treeViewDiv=tableNode.parentNode;
			while (treeViewDiv !=null && (treeViewDiv.tagName !="DIV" || treeViewDiv.style.overflow !="auto"))
				treeViewDiv=treeViewDiv.parentNode;
			if (typeof(treeViewDiv) !="undefined" && treeViewDiv !=null)
			{
				var x=anchor.offsetLeft;
				treeViewDiv.scrollLeft=x;
				treeViewDiv.scrollTop=tableNode.offsetTop - treeViewDiv.clientHeight+tableNode.offsetHeight;
			}
		}
	}
}
function FilterChoice(opt, ctrl, strVal, filterVal)
{ULSsa6:;
	var i;
	var cOpt=0;
	var bSelected=false;
	var strHtml="";
	var strId=opt.id;
	var strName=opt.name;
	var strMatch="";
	var strMatchVal="";
	var strOpts=ctrl.choices;
	var rgopt=strOpts.split("|");
	var x=AbsLeft(ctrl);
	var y=AbsTop(ctrl)+ctrl.offsetHeight;
	var elmWorkspace=document.getElementById("s4-workspace");
	if(elmWorkspace)
		y -=AbsTop(elmWorkspace);
	var strHidden=ctrl.optHid;
	var iMac=rgopt.length - 1;
	var iMatch=-1;
	var unlimitedLength=false;
	var strSelectedLower="";
	if (opt !=null && opt.selectedIndex >=0)
	{
		bSelected=true;
		strSelectedLower=opt.options[opt.selectedIndex].innerText;
	}
	for (i=0; i < rgopt.length; i=i+2)
	{
		var strOpt=rgopt[i];
		while (i < iMac - 1 && rgopt[i+1].length==0)
		{
			strOpt=strOpt+"|";
			i++;
			if (i < iMac - 1)
			{
				strOpt=strOpt+rgopt[i+1];
			}
			i++;
		}
		var strValue=rgopt[i+1];
		var strLowerOpt=strOpt.toLocaleLowerCase();
		var strLowerVal=strVal.toLocaleLowerCase();
		if (filterVal.length !=0)
			bSelected=true;
		if (strLowerOpt.indexOf(strLowerVal)==0)
		{
			var strLowerFilterVal=filterVal.toLocaleLowerCase();
			if ((strLowerFilterVal.length !=0) && (strLowerOpt.indexOf(strLowerFilterVal)==0) && (strMatch.length==0))
				bSelected=false;
			if (strLowerOpt.length > 20)
			{
				unlimitedLength=true;
			}
			if (!bSelected || strLowerOpt==strSelectedLower)
			{
				strHtml+="<option selected value=\""+strValue+"\">"+STSHtmlEncode(strOpt)+"</option>";
				bSelected=true;
				strMatch=strOpt;
				strMatchVal=strValue;
				iMatch=i;
			}
			else
			{
				strHtml+="<option value=\""+strValue+"\">"+STSHtmlEncode(strOpt)+"</option>";
			}
			cOpt++;
		}
	}
	var strHandler=" ondblclick=\"HandleOptDblClick()\" onkeydown=\"HandleOptKeyDown()\"";
	var strOptHtml="";
	if (unlimitedLength)
	{
		strOptHtml="<select tabIndex=\"-1\" ctrl=\""+ctrl.id+"\" name=\""+strName+"\" id=\""+strId+"\""+strHandler;
	}
	else
	{
		strOptHtml="<select class=\"ms-lookuptypeindropdown\" tabIndex=\"-1\" ctrl=\""+ctrl.id+"\" name=\""+strName+"\" id=\""+strId+"\""+strHandler;
	}
	if (cOpt==0)
	{
		strOptHtml+=" style=\"display:none;position:absolute;z-index:2;left:"+x+			"px;top:"+y+			"px\" onfocusout=\"OptLoseFocus(this)\"></select>";
	}
	else
	{
		strOptHtml+=" style=\"position:absolute;z-index:2;left:"+x+			"px;top:"+y+			"px\""+			" size=\""+(cOpt <=8 ? cOpt : 8)+"\""+			(cOpt==1 ? "multiple=\"true\"" : "")+			" onfocusout=\"OptLoseFocus(this)\">"+			strHtml+			"</select>";
	}
	opt.outerHTML=strOptHtml;
	var hid=document.getElementById(strHidden);
	if (iMatch !=0 || rgopt[1] !="0" )
		hid.value=strMatchVal;
	else
		hid.value="0";
	if (iMatch !=0 || rgopt[1] !="0" )
		return strMatch;
	else return "";
}
function _OptLoseFocus(opt)
{ULSsa6:;
	var ctrl=document.getElementById(opt.ctrl);
	if (opt.selectedIndex >=0)
		_SetCtrlFromOpt(ctrl, opt);
	opt.style.display="none";
}
function SetCtrlMatch(ctrl, opt)
{ULSsa6:;
	var hid=document.getElementById(ctrl.optHid);
	hid.value=opt.options[opt.selectedIndex].value;
	if (hid.value !=0)
		ctrl.match=opt.options[opt.selectedIndex].innerText;
	else
		ctrl.match="";
}
function _SetCtrlFromOpt(ctrl, opt)
{ULSsa6:;
	var hid=document.getElementById(ctrl.optHid);
	hid.value=opt.options[opt.selectedIndex].value;
	if (opt.options[opt.selectedIndex].value==0)
	{
		ctrl.value=opt.options[opt.selectedIndex].innerText;
		ctrl.match="";
	}
	else
	{
		ctrl.value=opt.options[opt.selectedIndex].innerText;
		ctrl.match=ctrl.value;
	}
}
function HandleOptDblClick()
{ULSsa6:;
	var opt=event.srcElement;
	var ctrl=document.getElementById(opt.ctrl);
	_SetCtrlFromOpt(ctrl, opt);
	SetCtrlMatch(ctrl, opt);
	opt.style.display="none";
}
function HandleOptKeyDown()
{ULSsa6:;
	var opt=event.srcElement;
	var ctrl=document.getElementById(opt.ctrl);
	var key=event.keyCode;
	switch (key)
	{
	case 13:
	case 9:
		_SetCtrlFromOpt(ctrl, opt)
		event.returnValue=false;
		opt.style.display="none";
		return;
	default:
		break;
	}
	return;
}
function CommitInlineEditChange(tr, cancel)
{ULSsa6:;
	if (tr.cells.length > 0)
	{
		c=tr.cells[0];
		if (c.width=="1%")
			eval(cancel==true ? c.firstChild.lastChild.href : c.firstChild.firstChild.href);
		else if (tr.cells.length > 1)
		{
			c=tr.cells[1];
			if (c.width="1%")
				eval(cancel==true ? c.firstChild.lastChild.href : c.firstChild.firstChild.href);
		}
	}
}
function InlineEditNextTR(tr, nextTr, element, down)
{ULSsa6:;
	if (nextTr !=null)
	{
		_inlineEditString=tr.getAttribute("automode")+"#";
		var index=null;
		while(element !=null && element.nodeType==1 &&
			 element.getAttribute("automode")==null)
		{
			var siblingCount=0;
			var sibling=element.previousSibling;
			while(sibling !=null)
			{
				siblingCount++;
				sibling=sibling.previousSibling;
			}
			if (index==null)
				index=siblingCount;
			else
				index=siblingCount+","+index;
			element=element.parentNode;
		}
		_inlineEditString+=index;
		var tab=nextTr;
		while (tab !=null && tab.tagName !="TABLE")
			tab=tab.parentNode;
		if (tab !=null && nextTr !=null && nextTr.getAttribute("iid") !=null)
		{
			var inlineEditString=tab.getAttribute("inlineedit");
			if (inlineEditString !=null)
			{
				inlineEditString=inlineEditString.replace('{@ID}', '{'+IdFromRow(nextTr)+'}');
				inlineEditString=inlineEditString.replace("__cancel;", "__commit;dvt_inlineedit={"+_inlineEditString+"};");
				eval(inlineEditString);
			 }
		 }
		 else if (down==true && nextTr !=null)
		 {
			if (nextTr.cells.length > 0)
			{
				var inlineEditString=null;
				c=nextTr.cells[0];
				if (c.width=="1%")
				{
					inlineEditString=c.firstChild.href;
				}
				else if (nextTr.cells.length > 1)
				{
					c=nextTr.cells[1];
					if (c.width="1%")
						inlineEditString=c.firstChild.href;
				}
				if (inlineEditString !=null)
				{
					inlineEditString=inlineEditString.replace("__cancel;", "__commit;dvt_inlineedit={"+_inlineEditString+"};");
					eval(inlineEditString);
				}
			}
		 }
	}
}
function HandleInlineEditKeyDown(ctrl)
{ULSsa6:;
	var element=event.srcElement;
	if (element.tagName !="INPUT")
		return;
	var key=event.keyCode;
	var tr=ctrl.parentNode;
	switch (key)
	{
	case 27:
		CommitInlineEditChange(tr, true);
		break;
	case 38:
		var nextTr=tr.previousSibling;
		InlineEditNextTR(tr, nextTr, element);
		break;
	case 13:
	case 40:
		var nextTr=tr.nextSibling;
		InlineEditNextTR(tr, nextTr, element, true);
		break;
	default:
		break;
	}
	if (window.event)
		window.event.cancelBubble=true;
	else if (ctrl !=null)
		ctrl.stopPropagation();
}
function EnsureSelectElement(ctrl, strId)
{ULSsa6:;
	var select=document.getElementById(strId);
	if (select==null)
	{
		select=document.createElement("SELECT");
		ctrl.parentNode.appendChild(select);
		select.outerHTML="<select id=\""+strId+"\" ctrl=\""+ctrl.id+"\" class=\"ms-lookuptypeindropdown\" name=\""+strId+"\" style=\"display:none\" onfocusout=\"OptLoseFocus(this)\"></select>";
		FilterChoice(select, ctrl, ctrl.value, "");
	}
	return document.getElementById(strId);;
}
function HandleKey()
{ULSsa6:;
	var key=event.keyCode;
	var ctrl=event.srcElement;
	var str=ctrl.value;
	var opt=EnsureSelectElement(ctrl, ctrl.opt);
	var bNeedMatch=false;
	var strLower;
	var strMatchLower;
	switch (key)
	{
	case 8:
		if (str.length > 0)
		{
			str=str.substr(0, str.length - 1);
		}
		bNeedMatch=true;
		break;
	case 16:
	case 17:
	case 18:
		return;
	case 9:
	case 16:
	case 17:
	case 18:
		return;
	case 13:
		strLower=ctrl.value.toLocaleLowerCase();
		strMatchLower=ctrl.match.toLocaleLowerCase();
		if (strMatchLower.indexOf(strLower) !=0)
			ctrl.match=FilterChoice(opt, ctrl, ctrl.value, "");
		if (opt.style.display !="none")
		{
			ctrl.value=ctrl.match;
			opt.style.display="none";
			event.returnValue=false;
		}
		return;
	case 27:
		opt.style.display="none";
		event.returnValue=false;
		return;
	case 38:
		if (opt.style.display !="none")
		{
			if (opt.selectedIndex > 0)
				opt.selectedIndex=opt.selectedIndex - 1;
			else
				opt.selectedIndex=opt.options.length - 1;
			SetCtrlMatch(ctrl, opt);
			event.returnValue=false;
		}
		return;
	case 40:
		if (opt.style.display !="none" && opt.selectedIndex < opt.options.length - 1)
		{
			opt.selectedIndex=opt.selectedIndex+1;
			SetCtrlMatch(ctrl, opt);
			event.returnValue=false;
			return;
		}
		bNeedMatch=true;
		break;
	case 46:
		break;
	default:
		break;
	}
	if (bNeedMatch);
		ctrl.match=FilterChoice(opt, ctrl, str, "");
}
function ShowDropdown(textboxId)
{ULSsa6:;
	var ctrl=document.getElementById(textboxId);
	var str=ctrl.value;
	var opt=EnsureSelectElement(ctrl, ctrl.opt);
	ctrl.match=FilterChoice(opt, ctrl, "", ctrl.value);
	ctrl.focus();
}
function HandleChar()
{ULSsa6:;
	var ctrl=event.srcElement;
	var str=ctrl.value;
	var opt=document.getElementById(ctrl.opt);
	var key=event.keyCode;
	if (key==13)
		return;
	str=str+String.fromCharCode(key).toLocaleLowerCase();
	ctrl.match=FilterChoice(opt, ctrl, str, "");
}
function HandleLoseFocus()
{ULSsa6:;
	var ctrl=event.srcElement;
	var opt=document.getElementById(ctrl.opt);
	if (opt !=null && opt.style.display !="none" && document.activeElement !=opt)
		_OptLoseFocus(opt);
}
function HandleChange()
{ULSsa6:;
	var ctrl=event.srcElement;
	var str=ctrl.value;
	var opt=document.getElementById(ctrl.opt);
	ctrl.match=FilterChoice(opt, ctrl, str, "");
}
function IsSafeHref(
	href)
{ULSsa6:;
	return (href.match(new RegExp("^http://", "i")) ||
			href.match(new RegExp("^https://", "i")) ||
			href.match(new RegExp("^ftp://", "i")) ||
			href.match(new RegExp("^file://", "i")) ||
			href.match(new RegExp("^mailto:", "i")) ||
			href.match(new RegExp("^news:", "i")) ||
			href.match(new RegExp("^pnm://", "i")) ||
			href.match(new RegExp("^mms://", "i")) ||
			href.match(new RegExp("^/", "i")) ||
			href.match(new RegExp("^#", "i")) ||
			href.match(new RegExp("^\\\\\\\\", "i")));
}
var L_UnknownProtocolUrlError_Text="Hyperlinks must begin with http://, https://, mailto:, news:, ftp://, file://, /, # or \\\\. Check the address and try again.";
var L_UrlTooLongError_Text="The URL for the location must be no longer than 256 characters without the query parameters. The query parameters start at the question mark (?)."
function IsSafeHrefAlert(
	href,
	fAllowRelativeLinks)
{ULSsa6:;
	if (href.match("^[^?]{257}"))
	{
		alert(L_UrlTooLongError_Text);
		return false;
	}
	else if (IsSafeHref(href))
	{
		return true;
	}
	else
	{
		if (href.match("^[a-zA-Z]*:"))
		{
			alert(L_UnknownProtocolUrlError_Text);
			return false;
		}
		else if (true==fAllowRelativeLinks)
		{
			return true;
		}
		else
		{
			alert(L_UnknownProtocolUrlError_Text);
			return false;
		}
	}
}
function Discuss(strUrl)
{ULSsa6:;
	var L_IE5upRequired_Text="'Discuss' requires a Microsoft SharePoint Foundation-compatible application and Microsoft Internet Explorer 7.0 or greater.";
	if (browseris.ie5up && browseris.win32)
		window.parent.location.href=strUrl;
	else
		alert(L_IE5upRequired_Text);
}
var g_AdditionalNavigateHierarchyQString="";
function GetAdditionalNavigateHierarchyQString()
{ULSsa6:;
	return g_AdditionalNavigateHierarchyQString;
}
function SetAdditionalNavigateHierarchyQString(additionalQString)
{ULSsa6:;
	g_AdditionalNavigateHierarchyQString=additionalQString;
}
function ProcessDefaultNavigateHierarchy(nodeDiv, dataSourceId, dataPath, url, listInContext, type, form, qsCore, submitPath)
{ULSsa6:;
	if (typeof(_spCustomNavigateHierarchy)=="function")
	{
		_spCustomNavigateHierarchy(nodeDiv,dataSourceId,dataPath,url,listInContext,type);
	}
	else
	{
		if (listInContext==false)
		{
			top.location=url;
		}
		else
		{
			var par=document.createElement('INPUT');
			par.type='hidden';
			par.name='_spTreeNodeClicked';
			par.value=dataPath;
			form.appendChild(par);
			var qs="?RootFolder="+escapeProperly(url)+qsCore+"&"+g_AdditionalNavigateHierarchyQString;
			_SubmitFormPost(submitPath+qs);
			return false;
		}
	}
}
function ParseMultiColumnValue(fieldValue, delimiter)
{ULSsa6:;
	var subColumnValues=new Array();
	if (delimiter==null)
		delimiter=';#';
	var lead=delimiter.charCodeAt(0);
	var trail=delimiter.charCodeAt(1);
	if (fieldValue==null || fieldValue.length==0)
		return subColumnValues;
	var strLead=delimiter.charAt(0);
	var strLeadLead=strLead+strLead;
	var escape=new RegExp(strLeadLead, "g");
	var unescape=delimiter.charAt(0);
	var start=0;
	if (fieldValue.substr(0, 2)==delimiter)
		start=2;
	var end=start;
	var bContainEscapedCharacters=false;
	var totalLength=fieldValue.length;
	while (end < totalLength)
	{
		var index=fieldValue.indexOf(strLead, end);
		if (index >=0)
		{
			end=index;
			end++;
			if (fieldValue.charCodeAt(end)==trail)
			{
				if (end - 1 > start)
				{
					var strSubColumn=fieldValue.substr(start, end - start - 1);
					if (bContainEscapedCharacters)
						strSubColumn=strSubColumn.replace(escape, unescape);
					subColumnValues.push(strSubColumn);
					bContainEscapedCharacters=false;
				}
				else
				{
					subColumnValues.push('');
				}
				end++;
				start=end;
				continue;
			}
			else if (fieldValue.charCodeAt(end)==lead)
			{
				end++;
				bContainEscapedCharacters=true;
				continue;
			}
			else
			{
				throw "ArgumentException";
			}
		}
		else
		{
			end=totalLength;
		}
	}
	if (end > start)
	{
		var strSubColumn=fieldValue.substr(start, end - start);
		if (bContainEscapedCharacters)
			strSubColumn=strSubColumn.replace(escape, unescape);
		subColumnValues.push(strSubColumn);
	}
	return subColumnValues;
}
function ConvertMultiColumnValueToString(
	subColumnValues,
	delimiter,
	bAddLeadingTailingDelimiter)
{ULSsa6:;
	if (delimiter==null)
		delimiter=";#";
	if (bAddLeadingTailingDelimiter==null)
		bAddLeadingTailingDelimiter=true;
	var strLead=delimiter.charAt(0);
	var strLeadLead=strLead+strLead;
	var escape=new RegExp(delimiter.charAt(0), "g");
	var bHasValue=false;
	var sb='';
	for (var i=0; i < subColumnValues.length; i++)
	{
		var strSubColumn=subColumnValues[i];
		if (strSubColumn !=null && strSubColumn.length > 0)
			strSubColumn=strSubColumn.replace(escape, strLeadLead);
		if (strSubColumn !=null && strSubColumn.length > 0)
			bHasValue=true;
		if (bAddLeadingTailingDelimiter || i !=0)
			sb+=delimiter;
		sb+=strSubColumn;
	}
	if (bHasValue)
	{
		if (bAddLeadingTailingDelimiter)
		{
			sb+=delimiter;
		}
		return sb;
	}
	else
		return '';
}
var httpFolderTarget=null;
var httpFolderSource=null;
var httpFolderDiv=null;
function NavigateHttpFolderCore()
{ULSsa6:;
	if (httpFolderDiv==null)
	{
		httpFolderDiv=document.createElement('DIV');
		document.body.appendChild(httpFolderDiv);
		httpFolderDiv.onreadystatechange=NavigateHttpFolderCore;
		httpFolderDiv.addBehavior('#default#httpFolder');
	}
	if (httpFolderDiv.readyState=="complete")
	{
		httpFolderDiv.onreadystatechange=null;
		try
		{
			var targetFrame=document.frames.item(httpFolderTarget);
			if (targetFrame !=null)
			{
				targetFrame.document.body.innerText=					L_WebFoldersRequired_Text;
			}
		}
		catch (e) {}
		var isOk=false;
		try
		{
			var ret="";
			ret=httpFolderDiv.navigateFrame(httpFolderSource,
				httpFolderTarget);
			if (ret=="OK")
				isOk=true;
		}
		catch (e) { }
		if (!isOk &&
			0==httpFolderSource.search("http://[a-zA-Z0-9\-\.]+(:80)?/"))
		{
			var sUrl=httpFolderSource
				.replace(/http:\/\/([a-zA-Z0-9\-\.]+)(:80)?[\/]/, "//$1/")
				.replace(/[\/]/g, "\\");
			try
			{
				var targetFrame=document.frames.item(httpFolderTarget);
				if (targetFrame !=null)
				{
					targetFrame.onload=null;
					targetFrame.document.location.href=sUrl;
					isOk=true;
				}
			}
			catch (e) { }
		}
		if (!isOk)
		{
			alert(L_WebFoldersError_Text);
		}
	}
}
function NavigateHttpFolder(urlSrc, frameTarget)
{ULSsa6:;
	if ('/'==urlSrc.charAt(0))
	{
		urlSrc=document.location.protocol+"//"+document.location.host+			urlSrc;
	}
	httpFolderSource=urlSrc;
	httpFolderTarget=frameTarget;
	NavigateHttpFolderCore();
}
function NavigateHttpFolderIfSupported(urlSrc, frameTarget)
{ULSsa6:;
	if (frameTarget=="_blank")
	{
		if (SupportsNavigateHttpFolder())
		{
			NavigateHttpFolder(urlSrc, frameTarget);
		}
		else
		{
			alert(L_WebFoldersError_Text);
		}
	}
	else
	{
		alert(L_NoExplorerView_Text);
	}
}
function AutoIndexForRelationshipsConfirmation()
{ULSsa6:;
	var L_Lookup_AutoIndexForRelationships_Confirm_Text="To enable relationship behaviors on this column, it needs to be indexed. Do you want this column to be indexed?";
	var message=L_Lookup_AutoIndexForRelationships_Confirm_Text;
	return confirm(message);
}
function SetHomePage2(webRoot)
{ULSsa6:;
	if (!window.confirm(SP.Res.confirmWelcomePage))
		return;
	var cctx=new SP.ClientContext();
	var rootFolder=cctx.get_web().get_rootFolder();
	var url="";
	if (webRoot.length > 0)
	{
		var url=(new CUrl(document.URL)).path;
		var cch=url.indexOf("//");
		url=url.substr(cch+2);
		cch=url.indexOf("/");
		url=url.substr(cch);
		url=unescapeProperly(url);
		url=url.substr(webRoot.length);
		if (url.indexOf("/")==0)
			url=url.substr(1);
		var cch=url.indexOf("?");
		if (cch > 0)
			url=url.substr(0, cch);
	}
	rootFolder.set_welcomePage(url);
	rootFolder.update();
	var noti=STSHtmlEncode(SP.Res.sending);
	var id=addNotification(noti, true);
	cctx.executeQueryAsync(function () {ULSsa6:;removeNotification(id); addNotification(STSHtmlEncode(SP.Res.pageIsSiteHomePage), false); });
}
function SetHomePage(webRoot)
{ULSsa6:;
	var fn=function () {ULSsa6:; SetHomePage2(webRoot); };
	if (typeof(SP) !='undefined')
		EnsureScript("SP.js", typeof(SP.ClientContext), fn);
	else
		EnsureScript("SP.js", typeof(SP), fn);
}
function SendEmail(strItemUrl)
{ULSsa6:;
	{ var defd; try { defd=typeof(SP.Ribbon.EMailLink.openMailerWithUrl); } catch (e) { defd='undefined'; } if (defd !='undefined') { SP.Ribbon.EMailLink.openMailerWithUrl(strItemUrl); } else { var str="SP.Ribbon.EMailLink.openMailerWithUrl"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; SP.Ribbon.EMailLink.openMailerWithUrl(strItemUrl); }; EnsureScript(rg[0], defd, fnd); } }};
}
function TryCopyStringToClipboard(strText)
{ULSsa6:;
	if( window.clipboardData && clipboardData.setData )
	{
		clipboardData.setData("Text", strText);
	}
	else
	{
	   netscape.security.PrivilegeManager.enablePrivilege('UniversalXPConnect');
	   var str=Components.classes["@mozilla.org/supports-string;1"].createInstance(Components.interfaces.nsISupportsString);
	   if (!str) return false;
	   str.data=strText;
	   var trans=Components.classes["@mozilla.org/widget/transferable;1"].createInstance(Components.interfaces.nsITransferable);
	   if (!trans) return false;
	   trans.addDataFlavor("text/unicode");
	   trans.setTransferData("text/unicode", str, strText.length * 2);
	   var clipid=Components.interfaces.nsIClipboard;
	   var clip=Components.classes["@mozilla.org/widget/clipboard;1"].getService(clipid);
	   if (!clip) return false;
	   clip.setData(trans,null,clipid.kGlobalClipboard);	
	}
	return true;
}
function CopyStringToClipboard(str)
{ULSsa6:;
	var bSuccess=false;
	try
	{
	   bSuccess=TryCopyStringToClipboard(str);
	}
	catch (err)
	{
	   bSuccess=false;
	}
	if (!bSuccess)
	{
	   alert(SP.Res.clipboardNoAccess);
	}
}
function CopyPageAddressToClipboard()
{ULSsa6:;
	CopyStringToClipboard(window.location.href);
}
function showViewSelector(evt, elm, opt)
{ULSsa6:;
	if (evt==null) evt=window.event;
	CancelEvent(evt);
	elm=EnsureValidPositioningElement(evt, elm);
	elm=AdjustViewSelectorParentInTitleArea(elm);
	var fn=function () {ULSsa6:; SP.Application.UI.ViewSelectorMenuBuilder.showMenu(elm, opt); };
	var defd;
	try
	{
		defd=typeof(SP.Application.UI.ViewSelectorMenuBuilder.showMenu);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.js", defd, fn);
}
function EnsureValidPositioningElement(evt, elm)
{ULSsa6:;
	if (elm !=null)
		return elm;
	var srcElm=GetEventSrcElement(evt);
	var parentElm=srcElm;
	while (parentElm !=null && parentElm.tagName !="BODY")
	{
		if (parentElm.tagName=="TD" &&
			  (parentElm.className=="ms-viewselector" || parentElm.className=="ms-viewselectorhover"))
			return parentElm;
		parentElm=parentElm.parentNode;
	}
	return srcElm;
}
function AdjustViewSelectorParentInTitleArea(elm)
{ULSsa6:;
	if (elm && elm.className=='ms-ltviewselectormenuheader' && elm.childNodes)
	{
		var cNodes=elm.childNodes;
		for (var i=0; i < cNodes.length; i++)
		{
			var selectorElm=cNodes[i];
			if (selectorElm && selectorElm.id &&
					selectorElm.id.indexOf('ListTitleViewSelectorMenu') >=0)
				return selectorElm;
		}
	}
	return elm;
}
function EnsureCheckoutAndChangeLayoutModeToEdit(listId, itemId, bPersonalView)
{ULSsa6:;
	var item;
	var checkoutCallback=function()
	{ULSsa6:;
		{ var defd; try { defd=typeof(browserScript.MSOLayout_ChangeLayoutMode); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOLayout_ChangeLayoutMode(bPersonalView); } else { var str="browserScript.MSOLayout_ChangeLayoutMode"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOLayout_ChangeLayoutMode(bPersonalView); }; EnsureScript(rg[0], defd, fnd); } }};
	};
	var getItemCallback=function()
	{ULSsa6:;
		var user=item.get_item("CheckoutUser");
		if (!user)
		{
			if (confirm(L_ConfirmCheckout_Text))
			{
				var context2=new SP.ClientContext();
				var list2=context2.get_web().get_lists().getById(new SP.Guid(listId));
				item=list2.getItemById(itemId);
				item.get_file().checkOut();
				context2.executeQueryAsync(checkoutCallback);
			}
		}
		else
		{
			checkoutCallback();
		}
	};
	var fn=function()
	{ULSsa6:;
		var context=new SP.ClientContext();
		var list=context.get_web().get_lists().getById(new SP.Guid(listId));
		item=list.getItemById(itemId);
		context.load(
			item,
			"CheckoutUser");
		context.executeQueryAsync(getItemCallback);
	};
	var defd;
	try
	{
		defd=typeof(SP.ClientContext);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.js", defd, fn);
}
function _ChangeLayoutMode(p1, p2)
{ULSsa6:;
	{ var defd; try { defd=typeof(browserScript.MSOLayout_ChangeLayoutMode); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOLayout_ChangeLayoutMode(p1, p2); } else { var str="browserScript.MSOLayout_ChangeLayoutMode"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOLayout_ChangeLayoutMode(p1, p2); }; EnsureScript(rg[0], defd, fnd); } }};
}
function OpenWebPartMenuFromLink(p1, p2, p3, p4)
{ULSsa6:;
	while (p2 !=null && p2.parentNode !=null && p2.tagName !="TD")
		p2=p2.parentNode;
	OpenWebPartMenu(p1, p2, p3, p4);
}
function OpenWebPartMenu(p1, p2, p3, p4, p5)
{ULSsa6:;
	{ var defd; try { defd=typeof(browserScript.MSOWebPartPage_OpenMenu); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOWebPartPage_OpenMenu(p1, p2, p3, p4, p5); } else { var str="browserScript.MSOWebPartPage_OpenMenu"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOWebPartPage_OpenMenu(p1, p2, p3, p4, p5); }; EnsureScript(rg[0], defd, fnd); } }};
	return true;
}
function UpdateWebPartMenuFocus(elem, elmClass, editClass)
{ULSsa6:;
	if (elem)
		elem.className=elmClass;
	var child=null;
	if (elem && elem.childNodes)
	{
		child=elem.childNodes[0];
		if (child && child.tagName=="SPAN")
			child.className=editClass;
	}
}
function _WebPartMenuKeyboardClick(elem, expectedKeyCode1, expectedKeyCode2, event)
{ULSsa6:;
	{ var defd; try { defd=typeof(browserScript.MSOMenu_KeyboardClick); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOMenu_KeyboardClick(elem, expectedKeyCode1, expectedKeyCode2, event); } else { var str="browserScript.MSOMenu_KeyboardClick"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOMenu_KeyboardClick(elem, expectedKeyCode1, expectedKeyCode2, event); }; EnsureScript(rg[0], defd, fnd); } }};
}
function _ShowToolPane2Wrapper(p1, p2, p3)
{ULSsa6:;
	{ var defd; try { defd=typeof(browserScript.MSOTlPn_ShowToolPane2Wrapper); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOTlPn_ShowToolPane2Wrapper(p1, p2, p3); } else { var str="browserScript.MSOTlPn_ShowToolPane2Wrapper"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOTlPn_ShowToolPane2Wrapper(p1, p2, p3); }; EnsureScript(rg[0], defd, fnd); } }};
}
function ChangeWebPartPageView(bPersonalView)
{ULSsa6:;
	{ var defd; try { defd=typeof(browserScript.MSOLayout_ToggleView); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOLayout_ToggleView(bPersonalView); } else { var str="browserScript.MSOLayout_ToggleView"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOLayout_ToggleView(bPersonalView); }; EnsureScript(rg[0], defd, fnd); } }};
}
function _SetupFixedWidthWebParts()
{ULSsa6:;
	{ var defd; try { defd=typeof(browserScript.MSOWebPartPage_SetupFixedWidthWebParts); } catch (e) { defd='undefined'; } if (defd !='undefined') { browserScript.MSOWebPartPage_SetupFixedWidthWebParts(); } else { var str="browserScript.MSOWebPartPage_SetupFixedWidthWebParts"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; browserScript.MSOWebPartPage_SetupFixedWidthWebParts(); }; EnsureScript(rg[0], defd, fnd); } }};
}
function EnsureSelectionHandlerOnFocusDeferred(evt, cbx, ctxNum)
{ULSsa6:;
	var tab=cbx;
	while (tab.tagName !="TABLE")
		tab=tab.parentNode;
	EnsureSelectionHandlerDeferred(evt, tab, ctxNum);
}
function ChangeWikiPageMode(editMode)
{ULSsa6:;
	{ var defd; try { defd=typeof(ribbon.ChangeWikiPageMode); } catch (e) { defd='undefined'; } if (defd !='undefined') { ribbon.ChangeWikiPageMode(editMode); } else { var str="ribbon.ChangeWikiPageMode"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; ribbon.ChangeWikiPageMode(editMode); }; EnsureScript(rg[0], defd, fnd); } }};
}
function EnsureSelectionHandlerDeferred(evt, tab, ctxNum)
{ULSsa6:;
	var ctxCur=window["ctx"+ctxNum];
	if (!FV4UI() || !ctxCur)
	{
		tab.onmouseover=null;
		return;
	}
	ctxInitItemState(ctxCur);
	var i;
	var rows=tab.rows;
	for (i=0; i < rows.length; i++)
	{
		var r=rows[i];
		if (HasCssClass(r, "ms-viewheadertr"))
		{
			var c=r.cells[0];
			if (c)
			{
				var cbx=c.getElementsByTagName("INPUT")[0];
				if (cbx !=null)
				{
					ctxCur.SelectAllCbx=cbx;
					ctxCur.TableCbxFocusHandler=cbx.onfocus;
					cbx.onfocus=null;
					cbx.className="s4-selectAllCbx";
			   }
			}
		}
		var iid=r.getAttribute("iid");
		if (iid !=null)
		{
			var curSelected=false;
			if (ItemIsCurrentlySelected(ctxCur, iid))
			{
				curSelected=true;
				ctxCur.CurrentSelectedItems++;
			}
			if (ItemIsCurrentlyVisible(r))
			{
				ctxCur.TotalListItems++;
				ctxCur.LastSelectableRowIdx=i;
			}
			if (r.cells.length > 0)
			{
				c=r.cells[0];
				var itmCbx=c.getElementsByTagName("INPUT")[0];
				if (itmCbx)
				{
					if (!curSelected)
						itmCbx.checked=false;
					if(!itmCbx._setup)
					{
						itmCbx._setup=true;
						var tt=TooltipOfRow(r);
						if (tt !=null)
							itmCbx.title=tt;
						itmCbx.onblur=HideItemCbx;
						itmCbx.onfocus=DisplayItemCbx;
						itmCbx.onclick=ToggleItemRowSelection;
						c.onclick=ToggleItemRowSelection;
					}
					if (r.getAttribute("automode")==null)
						r.onclick=SingleItemSelect;
				}
				UpdateAutoMode(r);
				AddSpaceToEmptyTDs(r);
				AddBorderToLastCell(r);
			}
		}
	}
	ctxCur.TableMouseoverHandler=tab.onmouseover;
	tab.onmouseover=null;
	if (tab.getAttribute("handleDeleteInit")==null)
	{
		tab.setAttribute("handleDeleteInit", "true");
		$addHandler(tab, "keydown", function (ei) {ULSsa6:; HandleItemDelete(ei, ctxNum); });
	}
}
function ItemIsSelectable(row)
{ULSsa6:;
	if (!row || !ItemHasiid(row) || !ItemIsCurrentlyVisible(row))
		return false;
	return true;
}
function ItemIsCurrentlyVisible(row)
{ULSsa6:;
	if (!row || !row.parentNode)
		return false;
	if (GetCurrentEltStyle(row.parentNode, "display")=="none" ||
		   GetCurrentEltStyle(row, "display")=="none")
		return false;
	return true;
}
function ItemIsCurrentlySelected(ctxCur, iid)
{ULSsa6:;
	if (!ctxCur || !iid)
		return false;
	var dictSel=GetSelectedItemsDict(ctxCur);
	if ((dictSel==null) || (dictSel[iid]==null))
		return false;
	return true;
}
function ItemHasiid(row)
{ULSsa6:;
	if (!row || (row.getAttribute("iid")==null))
		return false;
	return true;
}
function HandleItemDelete(ei, ctxNum)
{ULSsa6:;
	if (ei.keyCode==Sys.UI.Key.del)
	{
		var ctxCur=window["ctx"+ctxNum];
		{ var defd; try { defd=typeof(inplview.DeleteSelectedItems); } catch (e) { defd='undefined'; } if (defd !='undefined') { inplview.DeleteSelectedItems(ctxCur); } else { var str="inplview.DeleteSelectedItems"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; inplview.DeleteSelectedItems(ctxCur); }; EnsureScript(rg[0], defd, fnd); } }};
		return false;
	}
}
function GetItemRow2(obj)
{ULSsa6:;
	var o=obj;
	while (o !=null && o.nodeType==1 && o.tagName !="BODY" && o.getAttribute("iid")==null)
	{
		if (typeof(o.parentNode)=="undefined" || o.parentNode==null || typeof(o.parentNode.tagName)=="undefined")
		{
			o=null;
			break;
		}
		o=o.parentNode;
	}
	if (o !=null && o.nodeType==1 && o.tagName=="TR")
		return o;
	return null;
}
function GetItemRow(evt)
{ULSsa6:;
	if (evt==null) evt=window.event;
	var o=GetEventSrcElement(evt);
	return GetItemRow2(o);
}
function TooltipOfRow(tr)
{ULSsa6:;
	var cs=tr.cells;
	var i=0;
	for (i=0; i < cs.length; i++)
	{
		var c=cs[i];
		if (HasCssClass(c, "ms-vb-title"))
			return c.innerText;
	}
	var iid=tr.getAttribute("iid");
	if (iid !=null)
	{
		var r=iid.split(',');
		if (r.length > 2)
			return ""+r[1];
	}
	return null;
}
function AlertCheckOut()
{ULSsa6:;
	alert(L_MustCheckout_Text);
}
function UpdateAutoModeImage(evt)
{ULSsa6:;
	if (evt==null) evt=window.event;
	if (evt !=null)
	{
		var aTag=evt.srcElement !=null ? evt.srcElement : evt.currentTarget;
		if (aTag && aTag.tagName=="A")
		{
			if (evt.type=="blur")
				RemoveCssClassFromElement(aTag, "ms-inlineEditLink");
			else if (evt.type=="focus")
				AddCssClassToElement(aTag, "ms-inlineEditLink");
		}
	}
}
function AddAutoModeTag(c, tr, image)
{ULSsa6:;
	var aTag=document.createElement("A");
	aTag.onblur=UpdateAutoModeImage;
	aTag.onfocus=UpdateAutoModeImage;
	var tab=tr;
	while (tab.tagName !="TABLE")
		tab=tab.parentNode;
	if (c.getAttribute("requiresCheckout") !=null)
		aTag.onclick=AlertCheckOut;
	else
	{
		var inlineEditString=tab.getAttribute("inlineedit");
		if (inlineEditString !=null)
		{
			aTag.href=inlineEditString.replace('{@ID}', '{'+IdFromRow(tr)+'}');
		}
	}
	var img=document.createElement("IMG");
	img.className="s4-itm-inlineedit";
	img.src=image;
	img.border=0;
	img.alt=L_Edit_Text;
	aTag.appendChild(img);
	c.appendChild(aTag);
}
function GetItemRowCbx(tr)
{ULSsa6:;
	var cbx=null;
	if (tr !=null && tr.cells && tr.cells.length > 0)
	{
		var c=tr.cells[0];
		cbx=c.getElementsByTagName("INPUT")[0];
	}
	return cbx;
}
function UpdateAutoMode(tr)
{ULSsa6:;
	if (tr !=null)
	{
		var ctxCur=CtxFromRow(tr);
		if (!ctxCur || !ctxCur.InlineEdit)
			return;
		if (tr.cells && tr.cells.length > 0)
		{
			var c=tr.cells[0];
			if (c.innerHTML=="" && c.width=="1%")
			{
				if (c.getAttribute("requiresCheckout")==null)
					c.onclick=ClickToEdit;
				AddAutoModeTag(c, tr, "/_layouts/images/edititem.gif");
			}
			else if (tr.cells.length > 1)
			{
				c=tr.cells[1];
				if (c.innerHTML=="" && c.width=="1%")
				{
					if (c.getAttribute("requiresCheckout")==null)
						c.onclick=ClickToEdit;
					AddAutoModeTag(c, tr, "/_layouts/images/edititem.gif");
				}
			}
		}
	}
}
function ClickToEdit(evt)
{ULSsa6:;
	var tr=GetItemRow(evt);
	if (tr !=null && tr.cells.length > 1)
	{
		c=tr.cells[1];
		var a=c.firstChild;
		if (a !=null)
		{
			var img=a.firstChild;
			if (img !=null && img.tagName=="IMG")
				img.src="/_layouts/images/spinnyrefresh.gif";
		}
	}
	if (window.event)
		window.event.cancelBubble=true;
	else if (evt !=null)
		evt.stopPropagation();
}
function HideItemCbx(evt)
{ULSsa6:;
	if (evt==null) evt=window.event;
	var tr=GetItemRow(evt);
	var itemCbx=GetItemRowCbx(tr);
	if (itemCbx && itemCbx.tagName=="INPUT")
	{
		itemCbx.style.top='';
		itemCbx.style.position='';
		itemCbx.onmouseout=null;
	}
}
function DisplayItemCbx(evt)
{ULSsa6:;
	if (evt==null) evt=window.event;
	var tr=GetItemRow(evt);
	var itemCbx=GetItemRowCbx(tr);
	if (itemCbx && itemCbx.tagName=="INPUT")
	{
		itemCbx.style.top='0px';
		itemCbx.style.position='relative';
		itemCbx.onmouseout=HideItemCbx;
	}
}
function Log(str)
{ULSsa6:;
	var div=document.createElement("DIV");
	div.innerHTML=str;
	document.body.appendChild(div);
}
function _ToggleAllItems(evt, cbx, ctxNum)
{ULSsa6:;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSSelectOrDeselectAllStart);
	if (evt==null) evt=window.event;
	MenuHtc_hide();
	ToggleAllItems2(cbx, ctxNum, cbx.checked);
	if (window.event)
		window.event.cancelBubble=true;
	else
		evt.stopPropagation();
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSSelectOrDeselectAllEnd);
	return false;
}
function ToggleAllItems2(cbx, ctxNum, f)
{ULSsa6:;
	var ctxCur=window["ctx"+ctxNum];
	if (!ctxCur)
	{
		cbx.checked=false;
		return;
	}
	var tb=cbx;
	while (tb.tagName !="TABLE")
		tb=tb.parentNode;
	var rows=tb.rows;
	var totalItems=CountTotalItems(ctxCur);
	if (totalItems==0)
	{
		cbx.checked=false;
		return;
	}
	if (f)
	{
		if (totalItems > g_MaximumSelectedItemsAllowed)
		{
			cbx.checked=false;
			alert(L_BulkSelection_TooManyItems);
			return;
		}
		SelectAllItems(ctxCur, rows);
	}
	else
		DeselectAllItems(ctxCur, rows, true );
}
function SelectAllItems(ctxCur, rows)
{ULSsa6:;
	if (!ctxCur || !rows)
		return;
	var i;
	var lastIdx=ctxCur.LastSelectableRowIdx;
	for (i=1; i < lastIdx; i++)
	{
		var r=rows[i];
		var iid=r.getAttribute("iid");
		if (iid !=null)
		{
			if (ItemIsCurrentlyVisible(r))
				ToggleItemRowSelection2(ctxCur, r, true, false );
		}
	}
	ToggleItemRowSelection2(ctxCur, rows[lastIdx], true, true );
}
function DeselectAllItems(ctxCur, rows, bNeedsRefresh)
{ULSsa6:;
	if (!ctxCur || !rows)
		return;
	var i;
	var lastIdx=ctxCur.LastSelectableRowIdx;
	for (i=1; i <=lastIdx; i++)
	{
		var r=rows[i];
		var iid=r.getAttribute("iid");
		if (iid !=null)
		{
			var rgiid=iid.split(",");
			SelectListItem(ctxCur, iid, rgiid, r, false);
		}
	}
	if (bNeedsRefresh)
		RefreshCommandUI();
}
function DeselectCollapsedGroup(ctxCur, tbody)
{ULSsa6:;
	if (!tbody)
		return;
	var rows=tbody.rows;
	var lastIdx=GetLastSelectableRowIdx(tbody, ItemHasiid);
	if (rows && lastIdx !=-1)
	{
		for (var i=0; i < lastIdx; i++)
		{
			var row=rows[i];
			if (ItemHasiid(row))
				ToggleItemRowSelection2(ctxCur, row, false, false );
		}
		ToggleItemRowSelection2(ctxCur, rows[lastIdx], false, true );
	}
}
function HandleSingleGroupByRow(ctxCur, child, fOpen)
{ULSsa6:;
	if (!ctxCur || !child)
		return;
	var iid=child.getAttribute("iid");
	if (iid==null)
		return;
	if (!fOpen)
	{
		ctxCur.TotalListItems--;
		if (ItemIsCurrentlySelected(ctxCur, iid))
			ToggleItemRowSelection2(ctxCur, child, false, true );
	}
	else
	{
		ctxCur.TotalListItems++;
	}
}
function RefreshCommandUI()
{ULSsa6:;
	if (IsFullNameDefined('SP.Ribbon.PageManager'))
	{
		var instance=SP.Ribbon.PageManager.get_instance();
		if (instance)
			instance.get_commandDispatcher().executeCommand(Commands.CommandIds.ApplicationStateChanged, null);
	}
}
function _CommandUIExecuteCommand(commandId)
{ULSsa6:;
	if (IsFullNameDefined('SP.Ribbon.PageManager'))
	{
		var instance=SP.Ribbon.PageManager.get_instance();
		if (instance)
			instance.get_commandDispatcher().executeCommand(commandId, null);
	}
}
function OnItemSelectionChanged(ctx, strGroupName, bUpdateRibbon)
{ULSsa6:;
	var ctxCur=ctx;
	if (FV4UI())
	{
		var _clvpsInited=function()
		{ULSsa6:;
			var args=new Array();
			if ((typeof _ribbon !='undefined') && _ribbon)
			{
				if (bUpdateRibbon)
				{
					ctxCur.clvp.EnsureEcbInfo(RefreshCommandUI, args, strGroupName);
				}
				else
				{
					ctxCur.clvp.EnsureEcbInfo(null, null, strGroupName);
				}
			}
		}
		EnsureScript("inplview", typeof(InitAllClvps), _clvpsInited);
	}
}
function IdFromRow(tr)
{ULSsa6:;
	var iid=tr.getAttribute("iid");
	var rgiid=iid.split(",");
	return rgiid[1];
}
function CtxFromRow(tr)
{ULSsa6:;
	var iid=tr.getAttribute("iid");
	var rgiid=iid.split(",");
	var ctxNum=rgiid[0];
	return window["ctx"+ctxNum];
}
function GroupNameFromRow(tr)
{ULSsa6:;
	var parentNode=tr.parentNode;
	var str=parentNode.id;
	if (str==null || str=="")
	{
		siblingNode=parentNode.previousSibling;
		if (siblingNode !=null && siblingNode.childNodes.length==0 &&
			siblingNode.tagName==parentNode.tagName)
			str=siblingNode.id;
	}
	if (str==null || str=="")
		return null;
	var strGroupName=str.substr(4, str.length - 6);
	return (strGroupName=="") ? null : strGroupName;
}
function GroupStringFromGroupName(strGroupName)
{ULSsa6:;
	if (strGroupName==null || strGroupName=="")
		return null;
	var ele=document.getElementById("titl"+strGroupName+"_");
	if (ele==null)
		return null;
	var strGroupString=ele.getAttribute("groupString");
	return (strGroupString=="") ? null : strGroupString;
}
function SingleItemSelect(evt)
{ULSsa6:;
	if (evt==null) evt=window.event;
	var o=GetEventSrcElement(evt);
	if (o !=null && ElementContainsLink(o))
		return;
	if(clearECBMenu(o))
	{
		CancelEvent(evt);
		return false;
	}
	var tr=GetItemRow(evt);
	var tab=tr;
	while (tab.tagName !="TABLE")
		tab=tab.parentNode;
	var rows=tab.rows;
	var ctxCur=CtxFromRow(tr);
	var iid=tr.getAttribute("iid");
	var rgiid=iid.split(",");
	var fSelect=false;
	if (!ItemIsCurrentlySelected(ctxCur, iid))
	{
		fSelect=true;
		if (CountSelectedItems(ctxCur) > 0)
		{
			var rowIdx;
			for (rowIdx=0; rowIdx < rows.length; rowIdx++)
			{
				var r=rows[rowIdx];
				if (ItemIsSelectable(r))
					ToggleItemRowSelection2(ctxCur, r, false, false );
			}
		}
	}
	ToggleItemRowSelection2(ctxCur, tr, fSelect, true );
	UpdateSelectAllCbx(ctxCur, fSelect);
	CancelEvent(evt);
	return true;
}
function ElementContainsLink(obj)
{ULSsa6:;
	while (obj !=null && obj.tagName !="TD")
	{
		if (obj.tagName=="A")
			return true;
		obj=obj.parentNode;
	}
	return false;
}
function clearECBMenu(src)
{ULSsa6:;
	if (g_menuHtc_lastMenu==null)
		return false;
	if (src !=null)
	{
		var td=src;
		while (td !=null && td.tagName !="TD")
			td=td.parentNode;
		var currentRow=GetItemRow2(td);
		MenuHtc_hide();
		if (tdHasEcbMenu(td))
			OnChildItem(td);
	}
	return true;
}
function tdHasEcbMenu(td)
{ULSsa6:;
	var i;
	for (i=0; i < td.childNodes.length; i++)
	{
		var child=td.childNodes[i];
		if (child.nodeType==1 && child.tagName=="DIV")
		{
			var ctx=child.getAttribute("CTXName");
			if (ctx !=null && ctx !="")
				return true;
		}
	}
	return false;
}
function ToggleItemRowSelection(evt)
{ULSsa6:;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSSelectItemStart);
	if (evt==null) evt=window.event;
	MenuHtc_hide();
	var tr=GetItemRow(evt);
	var ctxCur=CtxFromRow(tr);
	var iid=tr.getAttribute("iid");
	var fSelect=!ItemIsCurrentlySelected(ctxCur, iid);
	if (fSelect && (CountSelectedItems(ctxCur)==g_MaximumSelectedItemsAllowed))
	{
		var itemCbx=GetItemRowCbx(tr);
		itemCbx.checked=false;
		alert(L_BulkSelection_TooManyItems);
		CancelEvent(evt);
		return true;
	}
	ToggleItemRowSelection2(ctxCur, tr, fSelect, true );
	UpdateSelectAllCbx(ctxCur, fSelect);
	if (window.event)
		window.event.cancelBubble=true;
	else
		evt.stopPropagation();
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSSelectItemEnd);
	return true;
}
function ToggleItemRowSelection2(ctxCur, tr, fSelect, fUpdateRibbon)
{ULSsa6:;
	var iid=tr.getAttribute("iid");
	var rgiid=iid.split(",");
	if (rgiid[1]=="")
		return;
	SelectListItem(ctxCur, iid, rgiid, tr, fSelect);
	OnItemSelectionChanged(ctxCur, GroupNameFromRow(tr), fUpdateRibbon);
	return true;
}
function UpdateSelectAllCbx(ctxCur, fSelect)
{ULSsa6:;
	if (!ctxCur || !ctxCur.SelectAllCbx)
		return;
	ctxCur.SelectAllCbx.checked=false;
	if (fSelect)
	{
		var total=CountTotalItems(ctxCur);
		var selected=CountSelectedItems(ctxCur);
		if ((selected==total) && (selected > 0))
			ctxCur.SelectAllCbx.checked=true;
	}
}
function SelectListItem(ctx, iid, rgiid, tr, fSelect)
{ULSsa6:;
	var cbx=GetItemRowCbx(tr);
	cbx.checked=fSelect;
	if (typeof(ctx.dictSel)=="undefined")
		ctx.dictSel=[];
	if (fSelect)
	{
		AddCssClassToElement(tr, "s4-itm-selected");
		if (ctx.dictSel[iid]==null)
		{
			ctx.CurrentSelectedItems++;
			ctx.dictSel[iid]={ id : rgiid[1], fsObjType: rgiid[2] };
		}
	}
	else
	{
		RemoveCssClassFromElement(tr, "s4-itm-selected");
		if (ctx.dictSel[iid] !=null)
		{
			delete ctx.dictSel[iid];
			ctx.CurrentSelectedItems--;
		}
	}
}
function CountTotalItems(ctxCur)
{ULSsa6:;
	if (ctxCur.TotalListItems==null)
		ctxCur.TotalListItems=0;
	return ctxCur.TotalListItems;
}
function CountSelectedItems(ctxCur)
{ULSsa6:;
	if (ctxCur.CurrentSelectedItems==null)
		ctxCur.CurrentSelectedItems=0;
	return ctxCur.CurrentSelectedItems;
}
function GetCtxRgiidFromIid(iid)
{ULSsa6:;
	if (iid==null)
		return null;
	var rgiid=iid.split(",");
	if (rgiid.length !=3)
		return null;
	if (rgiid[1]=="")
		return null;
	var ctxNum=rgiid[0];
	var ctxT=window["ctx"+ctxNum];
	if (ctxT==null)
		return null;
	if (typeof(ctxT.dictSel)=="undefined")
		ctxT.dictSel=[];
	if (ctxT.CurrentSelectedItems==null)
		ctxT.CurrentSelectedItems=0;
	return {ctx:ctxT, rgiid:rgiid};
}
function SelectListItemNative(iid, bSelect)
{ULSsa6:;
	var o=GetCtxRgiidFromIid(iid);
	if (o==null)
		return false;
	var ctxT=o.ctx;
	var rgiid=o.rgiid;
	if (bSelect)
	{
		if (ctxT.CurrentSelectedItems==g_MaximumSelectedItemsAllowed)
			return false;
		if (ctxT.dictSel[iid]==null)
		{
			ctxT.CurrentSelectedItems++;
			ctxT.dictSel[iid]={ id : rgiid[1], fsObjType: rgiid[2] };
		}
	}
	else
	{
		if (ctxT.dictSel[iid] !=null)
		{
			delete ctxT.dictSel[iid];
			ctxT.CurrentSelectedItems--;
		}
	}
	OnItemSelectionChanged(ctxT, null, true);
	return true;
}
function DeselectAllListItemsNative(iid)
{ULSsa6:;
	var o=GetCtxRgiidFromIid(iid);
	if (o==null)
		return false;
	var ctxT=o.ctx;
	ctxT.dictSel=[];
	ctxT.CurrentSelectedItems=0;
	OnItemSelectionChanged(ctxT, null, true);
	return true;
}
function GetSelectedItemsNative()
{ULSsa6:;
	var ctxT=GetCurrentCtx();
	if (ctxT==null || typeof(ctxT.dictSel)=="undefined")
		 return [];
	var  i=0;
	var dictSelRet=[];
	for (var key in ctxT.dictSel)
	{
		dictSelRet[i]={ id : ctxT.dictSel[key].id, fsObjType: ctxT.dictSel[key].fsObjType };
		i++;
	}
	return dictSelRet;
}
function GetSelectedListNative()
{ULSsa6:;
	var ctxT=GetCurrentCtx();
	if (ctxT==null)
		 return null;
	return ctxT.listName;
}
function GetCurrentCtx()
{ULSsa6:;
	var ele=document.getElementById("_wpSelected");
	if (ele==null)
		return null;
	var strId=ele.getAttribute("value");
	if (strId==null || strId=="")
		return null;
	strId=strId.substr(12);
	ele=document.getElementById(strId);
	if (ele==null)
		return null;
	var strViewId;
	if (window._spWebPartComponents &&
		_spWebPartComponents[strId] &&
		_spWebPartComponents[strId].storageId)
	{
		strViewId=_spWebPartComponents[strId].storageId;
	}
	else
	{
		strViewId=ele.getAttribute("WebPartID");
	}
	if (strViewId==null)
		return null;
	strViewId=strViewId.toUpperCase();
	var ctxNum=g_ViewIdToViewCounterMap["{"+strViewId+"}"];
	if (ctxNum==null)
		return null;
	var ctxT=window["ctx"+ctxNum];
	return ctxT;
}
function GetLastSelectableRowIdx(elt, fn)
{ULSsa6:;
	if (!elt || !fn)
		return;
	var lastRowIdx;
	var rows=elt.rows;
	for (lastRowIdx=rows.length - 1; lastRowIdx >=0; lastRowIdx--)
	{
		var row=rows[lastRowIdx];
		if (fn(row))
			return lastRowIdx;
	}
	return -1;
}
function UpdateCtxLastSelectableRow(ctxCur, tab)
{ULSsa6:;
	if (!ctxCur || !tab)
		return;
	ctxCur.LastSelectableRowIdx=0;
	var lastIdx=GetLastSelectableRowIdx(tab, ItemIsSelectable)
	if (lastIdx !=-1)
		ctxCur.LastSelectableRowIdx=lastIdx;
}
function DeselectAllWPItems()
{ULSsa6:;
	var ctxCur=GetCurrentCtx();
	if (!ctxCur || !ctxCur.clvp || !ctxCur.clvp.tab)
		 return;
	var tab=ctxCur.clvp.tab;
	var selectAllCbx=getSelectAllCbxFromTable(tab);
	if (!selectAllCbx)
		return;
	selectAllCbx.checked=false;
	if (CountSelectedItems(ctxCur) > 0)
		DeselectAllItems(ctxCur, tab.rows, false );
}
function callOpenBreadcrumbMenu(evt, anchorId, menuId, iconId, anchorOpenCss, textDirection, closeIconUrl, isClustered, x, y, height, width)
{ULSsa6:;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSBreadcrumbStart);
	if(!evt) var evt=window.event;
	evt.cancelBubble=true;
	if(evt.stopPropagation) evt.stopPropagation();
	var fn=function()
	{ULSsa6:;
		SP.UI.PopoutMenu.createPopoutMenuInstanceAndLaunch(anchorId, menuId, iconId, anchorOpenCss, textDirection, closeIconUrl, isClustered, x, y, height, width);
	};
	var defd;	
	try
	{
		defd=typeof(SP.UI.PopoutMenu.createPopoutMenuInstanceAndLaunch);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.js", defd, fn);
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSBreadcrumbEnd);
}
function HasCssClass(e, c, fRemove)
{ULSsa6:;
	var cn=e.className;
	if (cn==null)
		return false;
	var rg=cn.split(" ");
	var i;
	for (i=0; i < rg.length; i++)
	{
		if (rg[i]==c)
		{
			if (fRemove)
			{
				rg.splice(i, 1);
				e.className=rg.join(" ");
			}
			return true;
		}
	}
	return false;
}
function AddSpaceToEmptyTDs(tr)
{ULSsa6:;
	if (browseris.ie7down && tr !=null)
	{
		if (tr.getAttribute("addEmptySpace")==null)
			tr.setAttribute("addEmptySpace", "true");
		else
			return;
		for (i=0; i < tr.childNodes.length; i++)
		{
			var child=tr.childNodes[i];
			if (child.nodeType==1 && child.tagName=="TD" && child.width !="1%")
			{
				if (child.innerHTML=="")
					child.innerHTML="&#8203;"
				else if (child.innerText=="")
				{
					while(child && child.nodeType==1 && child.innerHTML !="")
					{
						child=child.firstChild;
					}
					if (child && child.nodeType==1 && child.innerHTML=="" &&
						(child.tagName=="SPAN" || child.tagName=="DIV" || child.tagName=="NOBR"))
						child.innerHTML="&#8203;"
				}
			}
		}
	}
}
function AddBorderToLastCell(r)
{ULSsa6:;
	if (r.getAttribute("setEdgeBorder") !=null)
		return;
	var cells=r.cells;
	if (cells && cells.length > 0)
	{
		if (browseris.ie7down)
			cells[0].className+="";
		var cell=cells[cells.length-1];
		if (cell)
		{
			if (cell.className !="")
				cell.className+=" ms-vb-lastCell";
			else
				cell.className="ms-vb-lastCell";
		}
	}
	r.setAttribute("setEdgeBorder", "true");
}
function AddCssClassToElement(e, c)
{ULSsa6:;
	var cn=e.className;
	if (cn !=null)
	{
		if (!HasCssClass(e, c))
			e.className=e.className+" "+c;
	}
	else
	{
		e.className=c;
	}
}
function RemoveCssClassFromElement(e, c)
{ULSsa6:;
	HasCssClass(e, c, true);
}
function AddGallery_TypeOf(value)
{ULSsa6:;
	if (value !=null)
	{
		var valueType=typeof(value);
		if (valueType=='object')
		{
			if (valueType.constructor !=null)
			{
				var constructorAsString=value.constructor.toString();
				var firstSpace=constructorAsString.indexOf(' ');
				var firstParen=constructorAsString.indexOf('(');
				var typeName=constructorAsString.substr(firstSpace+1, firstParen - firstSpace - 1)
				return typeName;
			}
		}
		return valueType;
	}
	return null;
}
function IsLanguageSupportedInSilverlight(language)
{ULSsa6:;
	if(language==1025 || language==1037 || language==1054 || language==1081)
	{
		return false;
	}
	return true;
}
function IsSilverlightInstalled(version)
{ULSsa6:;
	if (version==undefined)
		version=null;
	var isVersionSupported=false;
	var container=null;
	try
	{
		var control=null;
		var tryNS=false;
		if (window.ActiveXObject)
		{
			try
			{
				control=new ActiveXObject('AgControl.AgControl');
				if (version===null)
				{
					isVersionSupported=true;
				}
				else if (control.IsVersionSupported(version))
				{
					isVersionSupported=true;
				}
				control=null;
			}
			catch (e)
			{
				tryNS=true;
			}
		}
		else
		{
			tryNS=true;
		}
		if (tryNS)
		{
			var plugin=navigator.plugins["Silverlight Plug-In"];
			if (plugin)
			{
				if (version===null)
				{
					isVersionSupported=true;
				}
				else
				{
					var actualVer=plugin.description;
					if (actualVer==="1.0.30226.2")
						actualVer="2.0.30226.2";
					var actualVerArray=actualVer.split(".");
					while (actualVerArray.length > 3)
					{
						actualVerArray.pop();
					}
					while (actualVerArray.length < 4)
					{
						actualVerArray.push(0);
					}
					var reqVerArray=version.split(".");
					while (reqVerArray.length > 4)
					{
						reqVerArray.pop();
					}
					var requiredVersionPart;
					var actualVersionPart;
					var index=0;
					do
					{
						requiredVersionPart=parseInt(reqVerArray[index]);
						actualVersionPart=parseInt(actualVerArray[index]);
						index++;
					}
					while (index < reqVerArray.length && requiredVersionPart===actualVersionPart);
					if (requiredVersionPart <=actualVersionPart && !isNaN(requiredVersionPart))
					{
						isVersionSupported=true;
					}
				}
			}
		}
	}
	catch (e)
	{
		isVersionSupported=false;
	}
	return isVersionSupported;
}
function IsAddGalleryProviderEnabled(rooturl, providername)
{ULSsa6:;
	var req;
	try
	{
		if (window.XMLHttpRequest)
		{
			req=new XMLHttpRequest();
		}
		else
		{
			req=new ActiveXObject("Microsoft.XMLHTTP");
		}
		req.open("HEAD", rooturl+providername+".deny.xml", false);
		req.send();
		if (req.status==200)
		{
			return false;
		}
		else
		{
			return true;
		}
	}
	catch (e)
	{
		return true;
	}
}
function DownloadSolutionHandler()
{ULSsa6:;
	if(LaunchCreateHandler('Provider:AddGallery.OfficeOnlineProvider'))
	{
		STSNavigate('http://r.office.microsoft.com/r/rlidSPTemplates');		
	}
}
function SilverlightBasedCreateHandler(scope)
{ULSsa6:;
	var curtime=new Date();
	var pageurl;
	var sitecollectionurl;
	var siteurl;
	var serverLanguage;
	var currentLanguage;
	if (typeof(_spPageContextInfo) !="undefined")
	{
		if(_spPageContextInfo.siteServerRelativeUrl)
		{
			sitecollectionurl=_spPageContextInfo.siteServerRelativeUrl;
			if (sitecollectionurl.charAt(sitecollectionurl.length-1) !="/")
			{
				sitecollectionurl=sitecollectionurl+"/";
			}
		}
		else
		{
			return true;
		}
		if(_spPageContextInfo.webServerRelativeUrl)
		{
			siteurl=_spPageContextInfo.webServerRelativeUrl;
			if (siteurl.charAt(siteurl.length-1) !="/")
			{
				siteurl=siteurl+"/";
			}
			pageurl=siteurl+"_layouts/AddGallery.aspx";
		}
		else
		{
			return true;
		}
		if(_spPageContextInfo.webLanguage)
		{
			serverLanguage=_spPageContextInfo.webLanguage;
		}
		else
		{
			return true;
		}
		if(_spPageContextInfo.currentLanguage)
		{
			currentLanguage=_spPageContextInfo.currentLanguage;
		}
		else
		{
			return true;
		}
	}
	else
	{
		return true;
	}
	if (FV4UI() &&
	    IsSilverlightInstalled('3.0.40624.0') &&
	    IsLanguageSupportedInSilverlight(serverLanguage) &&
	    IsLanguageSupportedInSilverlight(currentLanguage))
	{
		if (scope==null)
		{
			scope='All';
		}
		if (AddGallery_TypeOf(scope) !='string')
		{
			return true;
		}
		scope=scope.toLowerCase();
		if (scope=='page' || scope=='publishingpage')
		{
			return true;
		}
		var providerDetails=new Array();
		providerDetails=scope.split(':');
		if (providerDetails.length==2 && providerDetails[0]=='provider')
		{
			if(!IsAddGalleryProviderEnabled(sitecollectionurl+"_layouts/AddGalleryProviders/", providerDetails[1]))
			{
				return true;
			}
		}
		var dialogClosedCallback=function(result, arguments)
		{ULSsa6:;
			if (FV4UI())
			{
				if(result)
				{
					if (arguments)
					{
						window.location=arguments;
					}
					else
					{
						window.location.reload();
					}
				}
			}
			else
			{
				if(result)
				{
					window.location=result;
				}
				else
				{
					window.location.reload();
				}
			}
		}
		var showDialogCallback=function()
		{ULSsa6:;
			var args={ scope: scope, currentWeb: siteurl, currentSiteCollection: sitecollectionurl, clickDateTime: curtime };
			var windowWidth=(scope=='page') ? 660 : 1012;
			var windowHeight=(scope=='page') ? 360 : 600;
			if(FV4UI())
			{
				var options={ width: windowWidth, height: windowHeight, resizable: true, status: false, menubar: false, help: false, url: pageurl, dialogReturnValueCallback: dialogClosedCallback, args: args };
				var dialog=SP.UI.ModalDialog.showModalDialog(options);
			}
			else
			{
				var features;
				if (window.showModalDialog)
				{
					features="dialogWidth:"+windowWidth+"px;dialogHeight:"+windowHeight+"px;resizable:yes;status:no;menubar:no;help:no";
				}
				else
				{
					features="width="+windowWidth+",height="+windowHeight+",resizable=yes,status=no,menubar=no,help=no";
				}
				var result=commonShowModalDialog(pageurl, features, dialogClosedCallback, args);
			}
		}
		var defined;
		try
		{
			defined=typeof (SP.UI.ModalDialog.showModalDialog);
		}
		catch (e)
		{
			defined='undefined';
		}
		EnsureScript('SP.UI.Dialog.js', defined, showDialogCallback);
		return false;
	}
	return true;
}
function LaunchCreateHandler(scope)
{ULSsa6:;
	if ((typeof(__CreateHandler) !="undefined") && (__CreateHandler !=null))
	{
		var result=__CreateHandler(scope);
		return result;
	}
	else
	{
		try
		{
			return SilverlightBasedCreateHandler(scope);
		}
		catch (e)
		{
			return true;
		}
	}
}
if(FV4UI())
{
	var isdlg=window.location.search.match("[?&]IsDlg=1");
	if((_spBodyOnLoadFunctionNames !=null) && (typeof(_spBodyOnLoadFunctionNames) !="undefined"))
	{
		if (!isdlg)
		{
			_spBodyOnLoadFunctionNames.push("FixRibbonAndWorkspaceDimensions");
		}
		_spBodyOnLoadFunctionNames.push("SearchOnBodyLoad");
	}
	if (!isdlg)
	{
		AddEvtHandler(window, "onresize", FixRibbonAndWorkspaceDimensionsForResize);
	}
}
function QstringStruct(strQuery)
{ULSsa6:;
   this.nonFilterParams=new Object();
   this.filterParams=new Object();
   var params=strQuery.split("&");
   var i;
   for (i=0; i<params.length; i++)
   {
	  var keyval=params[i].split("=");
	  if (keyval.length==2)
	  {
		 if (keyval[0].search("^Filter") !=-1)
		 {
			var fieldNumber=keyval[0].match("[0-9]*$");
			var filter;
			if (typeof(this.filterParams[fieldNumber]) !="undefined")
			{
			   filter=this.filterParams[fieldNumber];
			}
			else
			{
			   filter=new Object();
			   this.filterParams[fieldNumber]=filter;
			}
			var fieldName=keyval[0].match("^Filter[^0-9]*");
			filter[fieldName]=keyval[1];
		 }
		 else
		 {
			this.nonFilterParams[keyval[0]]=keyval[1];
		 }
	  }
   }
}
QstringStruct.prototype.toString=QstringStructToString;
function QstringStructToString()
{ULSsa6:;
   var output=new Array();
   var filterIdx=1;
   for (var i=0; i<this.filterParams.length; i++)
   {
	  var filter=this.filterParams[i];
	  for (var key in filter)
	  {
		 var keyValuePair=new Array();
		 keyValuePair.push(key);
		 keyValuePair.push(filterIdx);
		 keyValuePair.push("=");
		 keyValuePair.push(filter[key]);
		 output.push(keyValuePair.join(""));
	  }
	  filterIdx++;
   }
   for (var key in this.nonFilterParams)
   {
	  var keyValuePair=new Array();
	  keyValuePair.push(key);
	  keyValuePair.push("=");
	  keyValuePair.push(this.nonFilterParams[key]);
	  output.push(keyValuePair.join(""));
   }
   return "?"+output.join("&");
}
function ReconcileQstringFilters(strUrl1, strUrl2)
{ULSsa6:;
   var qUrls=new Array();
   qUrls.push(new QstringStruct(strUrl1));
   qUrls.push(new QstringStruct(strUrl2));
   var output=new Array();
   for (var i=0; i<qUrls.length; i++)
   {
	  for (var key in qUrls[i].nonFilterParams)
	  {
		 if(i==0 || ((typeof(qUrls[0].nonFilterParams[key])=='undefined') && i==1))
		 {
			 var keyValuePair=new Array();
			 keyValuePair.push(key);
			 keyValuePair.push("=");
			 keyValuePair.push(qUrls[i].nonFilterParams[key]);
			 output.push(keyValuePair.join(""));
		 }
	  }
   }
   var filterIdx=1;
   var trackEachFilterFieldName=new Object();
   for (var i=0; i<qUrls.length; i++)
   {
	  for (var j in qUrls[i].filterParams)
	  {
		 var filter=qUrls[i].filterParams[j];
		 if(typeof(trackEachFilterFieldName[filter.FilterField])=='undefined')
		 {
			for (var key in filter)
			{
			   var keyValuePair=new Array();
			   keyValuePair.push(key);
			   keyValuePair.push(filterIdx);
			   keyValuePair.push("=");
			   keyValuePair.push(filter[key]);
			   output.push(keyValuePair.join(""));
			}
			filterIdx++;
			trackEachFilterFieldName[filter.FilterField]=filter;
		 }
	  }
   }
   return output.join("&");
}
function PageActionClick(elem)
{ULSsa6:;
	EnsureScript("ribbon", TypeofFullName("SP.Ribbon.PageStateActionButton"),
		function()
		{ULSsa6:;
			SP.Ribbon.PageStateActionButton.sendCommand();
		});
}
function ShowWebPartAdder(zoneId)
{ULSsa6:;
	LoadWPAdderOnDemand();
	ExecuteOrDelayUntilEventNotified(
		function()
		{ULSsa6:;
			var adder=window.WPAdder;
			if (adder !=null)
			{
				adder._showCategoryColumn(true);
				adder._setZone(zoneId);
				adder.show();
			}
		},
		"_spEventWebPartAdderReady");
}
var g_notiIcs=null;
var g_notiNoti=null;
var g_notiAnimationInProgress=false;
var g_notiRetiring=false;
var g_notiQueue=[];
var g_notiFrameCount;
var g_notiAnimationIntervalId;
var g_notiAnimationRight;
var g_notiAnimationOpacity;
var g_notiAnimationSettings;
var g_notiAnimationSettingsInited=false;
function addNotification(strHtml, bSticky, tooltip, onclickHandler, bNoAnimate)
{ULSsa6:;
	if(!g_notiAnimationSettingsInited)
		_initNotiAnimationSettings();
	var span=document.createElement("span");
	var id;
	span.id=id="notification_"+getUniqueIndex();
	if(g_notiAnimationInProgress)
	{
		var objNoti=new Object();
		objNoti.bIsAdd=true;
		objNoti.id=id;
		objNoti.elm=span;
		objNoti.strHtml=strHtml;
		objNoti.bSticky=bSticky;
		objNoti.tooltip=tooltip;
		objNoti.bNoAnimate=bNoAnimate;
		objNoti.onclickHandler=onclickHandler;
		g_notiQueue.push(objNoti);
	}
	else
	{
		g_notiAnimationInProgress=true;
		_addNotificationInternal(span, strHtml, bSticky, tooltip, onclickHandler, bNoAnimate);
	}
	return id;
}
function _initNotiAnimationSettings()
{ULSsa6:;
	var animationSettings=new Object();
	if(browseris.ie)
	{
		animationSettings.frames=14;
		animationSettings.interval=20;
		animationSettings.right=4;
		animationSettings.opacity=7.143;
	}
	else
	{
		animationSettings.frames=28;
		animationSettings.interval=12;
		animationSettings.right=2;
		animationSettings.opacity=3.572;
	}
	g_notiAnimationSettings=animationSettings;
	g_notiAnimationSettingsInited=true;
}
function _addNotificationInternal(span, strHtml, bSticky, tooltip, onclickHandler, bNoAnimate)
{ULSsa6:;
	var ics=g_notiIcs==null ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	if (ics !=null)
	{
		ics.setAttribute("aria-live", "polite");
		ics.setAttribute("aria-relevant", "all");
		var elmInner1=document.createElement("span");
		var elmInner2=document.createElement("span");
		var elmInner3=document.createElement("span");
		span.className="s4-noti-noti";
		elmInner1.className="s4-noti-in1";
		elmInner2.className="s4-noti-in2";
		elmInner3.className="s4-noti-in3"
		elmInner2.appendChild(elmInner3);
		elmInner1.appendChild(elmInner2);
		span.appendChild(elmInner1);
		if (tooltip)
		{
			span.title=tooltip;
		}
		if (onclickHandler)
		{
			var anchor=document.createElement("a");
			anchor.href="javascript:;";
			anchor.onclick=				function()
				{ULSsa6:;
					onclickHandler();
					removeNotification(span.id, bNoAnimate);
					return false;
				}
			anchor.innerHTML=strHtml;
			elmInner3.appendChild(anchor);
		}
		else
			elmInner3.innerHTML=strHtml;
		span.setAttribute("role", "alert");
		var mainarea=document.getElementById("s4-mainarea");
		if (mainarea)
		{
			var top=AbsTop(mainarea);
			ics.style.top=(top+1)+"px";
		}
		_opNotificationInternal(true , span, bSticky, bNoAnimate);
	}
}
function retireNotification()
{ULSsa6:;
	if(g_notiRetiring)
		return;
	g_notiRetiring=true;
	var ics=g_notiIcs==null ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	var spans=ics.getElementsByTagName("span");
	var i;
	var fTimerSet;
	var now=new Date();
	var nowVal=now.valueOf();
	var rgretire=[];
	var bClearTimer=true;
	for (i=0; i < spans.length; i++)
	{
		var span=spans[i];
		var exp=span.getAttribute("expires");
		if (exp !=null)
		{
			if (nowVal > exp)
				rgretire.push(span);
			else
				bClearTimer=false;
		}
	}
	while (rgretire.length > 0)
	{
		var span=rgretire.shift();
		_opNotificationInternal(false, span);
	}
	if (bClearTimer)
	{
		var timerId=ics.getAttribute("timerSet");
		ics.setAttribute("timerSet", "false");
		window.clearInterval(timerId);
	}
	g_notiRetiring=false;
}
function removeNotification(id, bNoAnimate)
{ULSsa6:;
	var i, len, found=false;
	for(i=0, len=g_notiQueue.length; i < len; i++)
	{
		if(id==g_notiQueue[i].id)
		{
			found=true;
			break;
		}
	}
	if(found)
	{
		g_notiQueue.splice(i, 1);
		return;
	}
	var ics=g_notiIcs==null ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	if (ics !=null)
	{
		var noti=document.getElementById(id);
		if (noti !=null)
			_opNotificationInternal(false, noti, false, bNoAnimate);
	}
}
function _opNotificationInternal(bIsAdd, elmNoti, bSticky, bNoAnimate)
{ULSsa6:;
	var ics=g_notiIcs==null ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	if(!bIsAdd && g_notiAnimationInProgress)
	{
		var objNoti=new Object();
		objNoti.elm=elmNoti;
		objNoti.bIsAdd=false;
		objNoti.bSticky=bSticky;
		objNoti.bNoAnimate=bNoAnimate;
		g_notiQueue.push(objNoti);
	}
	else
	{
		if(bIsAdd)
		{
			_doAddNotification(elmNoti, bNoAnimate);
			if (!bSticky)
			{
				_setExpireTimer(elmNoti);
			}
		}
		else
		{
			_doRemoveNotification(elmNoti, bNoAnimate);
		}
	}
}
function _setExpireTimer(elmNoti)
{ULSsa6:;
	var ics=g_notiIcs ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	var now=new Date();
	elmNoti.setAttribute("expires", now.valueOf()+5000);
	var timerSet=ics.getAttribute("timerSet");
	if (timerSet==null || timerSet=="false")
	{
		var timerId=window.setInterval(retireNotification, 750);
		ics.setAttribute("timerSet", timerId);
	}
}
function _doAddNotification(elmNoti, bNoAnimate)
{ULSsa6:;
	var ics=g_notiIcs ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	if(bNoAnimate || IsAccessibilityFeatureEnabled())
	{
		elmNoti.style.right="32px";
		ics.appendChild(elmNoti);
		g_notiAnimationIntervalId=-1;
		_onAnimateComplete();
		return;
	}
	elmNoti.style.right="-24px";
	_setOpacity(elmNoti, 0);
	ics.appendChild(elmNoti);
	g_notiNoti=elmNoti;
	g_notiFrameCount=0;
	g_notiAnimationRight=-24;
	g_notiAnimationOpacity=0;
	g_notiAnimationIntervalId=window.setInterval(_animateAddFrame, g_notiAnimationSettings.interval);
}
function _animateAddFrame()
{ULSsa6:;
	var animationSettings=g_notiAnimationSettings;
	if(++g_notiFrameCount > animationSettings.frames)
	{
		_onAnimateComplete();
		return;
	}
	var elmNoti=g_notiNoti;
	var newRight=g_notiAnimationRight+=animationSettings.right;
	var newOpacity=g_notiAnimationOpacity+=animationSettings.opacity;
	if(newOpacity > 100)
		g_notiAnimationOpacity=newOpacity=100;
	elmNoti.style.right=newRight+"px";
	_setOpacity(elmNoti, newOpacity);
}
function _doRemoveNotification(elmNoti, bNoAnimate)
{ULSsa6:;
	g_notiAnimationInProgress=true;
	var ics=g_notiIcs ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
	if(bNoAnimate || IsAccessibilityFeatureEnabled())
	{
		try
		{
			ics.removeChild(elmNoti);
		}
		catch(e) {}
		g_notiAnimationIntervalId=-1;
		_onAnimateComplete();
		return;
	}
	g_notiNoti=elmNoti;
	g_notiFrameCount=0;
	g_notiAnimationOpacity=100;
	g_notiAnimationIntervalId=window.setInterval(_animateRemoveFrame, g_notiAnimationSettings.interval);
}
function _animateRemoveFrame()
{ULSsa6:;
	var elmNoti=g_notiNoti;
	var animationSettings=g_notiAnimationSettings;
	if(++g_notiFrameCount > animationSettings.frames)
	{
		var ics=g_notiIcs ? g_notiIcs=document.getElementById("notificationArea") : g_notiIcs;
		try
		{
			ics.removeChild(elmNoti);
		}
		catch(e)
		{
			retireNotification();
		}
		_onAnimateComplete();
		return;
	}
	var newOpacity=g_notiAnimationOpacity -=animationSettings.opacity;
	if(newOpacity < 0)
		g_notiAnimationOpacity=newOpacity=0;
	_setOpacity(elmNoti, newOpacity);
}
function _onAnimateComplete()
{ULSsa6:;
	if(g_notiAnimationIntervalId !=-1)
		window.clearInterval(g_notiAnimationIntervalId);
	if(g_notiQueue.length > 0)
	{
		var objNoti=g_notiQueue.shift();
		if(objNoti.bIsAdd)
		{
			_addNotificationInternal(objNoti.elm, objNoti.strHtml, objNoti.bSticky, objNoti.tooltip, objNoti.onclickHandler, objNoti.bNoAnimate);
		}
		else
		{
			_doRemoveNotification(objNoti.elm, objNoti.bNoAnimate);
		}
	}
	else
	{
		g_notiAnimationInProgress=false;
	}
}
function _setOpacity(elm, percent)
{ULSsa6:;
	if(browseris.ie)
	{
		elm.style.filter='alpha(opacity='+percent+')';
	}
	else
	{
		elm.style.opacity=percent / 100;
	}
}
cGCMinimumWidth=400;
cGCMinimumHeight=200;
cGCMaxGCResizeCount=10;
var glGCObjectHeight=0;
var glGCObjectWidth=0;
glGCResizeCounter=0;
function GCComputeSizing(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		var fBIDI=(document.documentElement.currentStyle.direction=="rtl");
		var lGCWindowWidth=document.compatMode=="BackCompat" ? document.documentElement.scrollWidth : document.documentElement.clientWidth;
		var lGCWindowHeight=document.compatMode=="BackCompat" ? document.documentElement.scrollHeight : document.documentElement.clientHeight;
		var lGCObjectOffsetLeft=0;
		var lGCObjectOffsetTop=0;
		if (fBIDI)
			{
			lGCObjectOffsetLeft=-180;
			lGCObjectOffsetTop=120;
			}
		else
			{
			lGCObjectOffsetLeft=32;
			lGCObjectOffsetTop=-2;
			}
		var lGCObjectWalker=GCObject.parentElement;
		while (lGCObjectWalker !=document.body)
		{
			lGCObjectOffsetLeft+=lGCObjectWalker.offsetLeft;
			lGCObjectOffsetTop+=lGCObjectWalker.offsetTop;
			lGCObjectWalker=lGCObjectWalker.offsetParent;
			if (lGCObjectWalker==null)
				break;
			if (fBIDI)
				if (lGCObjectWalker.offsetLeft > 0)
					break;
		}
		lGCObjectOffsetLeft+=GCObject.parentElement.offsetLeft;
		lGCObjectOffsetTop+=GCObject.parentElement.offsetTop;
		glGCObjectHeight=lGCWindowHeight - lGCObjectOffsetTop;
		if (glGCObjectHeight > lGCWindowHeight)
			glGCObjectHeight=lGCWindowHeight
		if (glGCObjectHeight < cGCMinimumHeight)
			glGCObjectHeight=cGCMinimumHeight;
		if (fBIDI)
			{
			glGCObjectWidth=lGCWindowWidth+lGCObjectOffsetLeft;
			}
		else
			glGCObjectWidth=lGCWindowWidth - lGCObjectOffsetLeft;
		if (glGCObjectWidth > lGCWindowWidth)
				glGCObjectWidth=lGCWindowWidth;
		if (glGCObjectWidth < cGCMinimumWidth)
			glGCObjectWidth=cGCMinimumWidth;
	}
}
function GCResizeGridControl(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		var lGCOldObjectHeight=glGCObjectHeight;
		var lGCOldglGCObjectWidth=glGCObjectWidth;
		GCComputeSizing(GCObject);
		if (lGCOldObjectHeight !=glGCObjectHeight)
			GCObject.height=glGCObjectHeight;
		if (lGCOldglGCObjectWidth !=glGCObjectWidth)
			GCObject.width=glGCObjectWidth;
	}
}
function GCWindowResize(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		glGCResizeCounter=0;
		GCResizeGridControl(GCObject);
	}
}
function GCOnResizeGridControl(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		if (glGCResizeCounter < cGCMaxGCResizeCount)
		{
			glGCResizeCounter++;
			GCResizeGridControl(GCObject);
		}
	}
}
function _GCActivateAndFocus(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		GCObject.SetActive;
		GCObject.Focus;
 	}
}
function _GCNavigateToNonGridPage()
{ULSsa6:;
	var strDocUrl=window.location.href;
	gridPart=strDocUrl.match("ShowInGrid=");
	if (gridPart)
	{
		gridSet=/ShowInGrid=\w*/;
		strDocUrl=strDocUrl.replace(gridSet, "");	
	}
   	var idxQuery=strDocUrl.indexOf("?");
	if (idxQuery !=-1)
		{
		var idxQry2=strDocUrl.indexOf("?", idxQuery+1);
		if (idxQry2 !=-1)
			strDocUrl=strDocUrl.slice(0, idxQry2);
		strDocUrl=strDocUrl+"&";
		}
	else
		strDocUrl=strDocUrl+"?";
	strDocUrl=strDocUrl+"ShowInGrid=False";
	document.location.replace(STSPageUrlValidation(strDocUrl));
}
function GCAddNewColumn(GCObject,path)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
	  var source=window.location.href;
	  var listName=GCObject.Name;
	  var colName=GCObject.SelectedColumnUniqueName;
	  var ltr=GCObject.RightToLeft;
	  var viewGUID=GCObject.ViewGUID;
	  var page="FldNew.aspx";
	  var listServerTemplate=GCObject.ServerTemplate;
	  if (listServerTemplate=="102" )
	  {
	    page="QstNew.aspx";
	  }
	  path=path+"/_layouts/"+page+"?List="+listName+"&View="+viewGUID+"&Source="+source+"&RelativeToField="+colName+"&LTR="+ltr;
	  window.location=path
	}
}
function GCEditDeleteColumn(GCObject,path)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		  var source=window.location.href;
		  var colName=GCObject.SelectedColumnUniqueName;
		  var listName=GCObject.Name;
		  var page="FldEdit.aspx";
		  var listServerTemplate=GCObject.ServerTemplate;
		  if (listServerTemplate=="102" )
		  {
		    page="QstEdit.aspx";
		  }
		  path=path+"/_layouts/"+page+"?List="+listName+"&Field="+colName+"&Source="+source;
		  window.location=path
	}
}
var objGCGlobal=null;
function GCShowTaskPane()
{ULSsa6:;
	if (objGCGlobal !=null)
	{
		objGCGlobal.DisplayTaskPane=true;
		objGCGlobal=null;
	}
}
function GCShowHideTaskPane(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		var state=GCObject.DisplayTaskPane;
		GCObject.DisplayTaskPane=!state;
				if (!state)
				{
					objGCGlobal=GCObject;
					window.setTimeout("GCShowTaskPane()", 5);
				}
	}
}
function GCShowHideTotalsRow(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		var state=GCObject.DisplaySheetTotals;
		GCObject.DisplaySheetTotals=!state;
	}
}
function GCGridNewRow(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		GCObject.SelectNewRow();
	}
}
function GCRefresh(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		GCObject.Refresh();
	}
}
function GCNewFolder(GCObject)
{ULSsa6:;
	if (TestGCObject(GCObject))
	{
		GCObject.NewFolder();
	}
}
var L_Edit_Text="Edit";
var L_ViewItem_Text="View Item";
var L_EditItem_Text="Edit Item";
var L_EditSeriesItem_Text="Edit Series";
var L_DeleteItem_Text="Delete Item";
var L_DeleteDocItem_Text="Delete";
var L_ViewProperties_Text="View Properties";
var L_EditProperties_Text="Edit Properties";
var L_ViewResponse_Text="View Response";
var L_EditResponse_Text="Edit Response";
var L_DeleteResponse_Text="Delete Response";
var L_Subscribe_Text="Alert Me";
var L_CustomizeNewButton_Text="Change New Button Order";
var L_Review_Text="Send for Review";
var L_EditIn_Text="Edit in ^1";
var L_EditInApplication_Text="Edit Document"
var L_Checkin_Text="Check In";
var L_Checkout_Text="Check Out";
var L_DiscardCheckou_Text="Discard Check Out";
var L_CreateDWS_Text="Create Document Workspace";
var L_PublishBack_Text="Publish to Source Location";
var L_Versions_Text="Version History";
var L_WorkOffline_Text="Outlook";
var L_Reply_Text="Reply";
var L_ExportContact_Text="Export Contact";
var L_ExportEvent_Text="Export Event";
var L_Reschedule_Text="Rescheduling Options";
var L_Move_Text="Move";
var L_Keep_Text="Keep";
var L_Delete_Text="Delete";
var L_Open_Text="Open";
var L_SiteSettings_Text="Change Site Settings";
var L_ManageUsers_Text="Manage Users";
var L_DeleteSite_Text="Delete Site";
var L_SiteStorage_Text="Manage Site Storage";
var L_MngPerms_Text="Manage Permissions";
var L_Settings_Text="Settings";
var L_Remove_Text="Remove from this list";
var L_ModerateItem_Text="Approve/Reject";
var L_PublishItem_Text="Publish a Major Version";
var L_CancelPublish_Text="Cancel Approval";
var L_UnPublishItem_Text="Unpublish this version";
var L_DownloadOriginal_Text="Download Picture";
var L_EditVersion_Text="Edit";
var L_EditInOIS_Text="Edit Picture";
var L_Workflows_Text="Workflows";
var L_OpenMenu_Text="Open Menu";
var L_Send_Text="Send To";
var L_ExistingCopies_Text="Existing Copies";
var L_OtherLocation_Text="Other Location";
var L_GoToSourceItem_Text="Go to Source Item";
var L_NotifyThisIsCopy_Text="This item was copied from another location and may be receiving updates from there.  You should make sure that the source stops sending updates or this item may get recreated.\n\n";
var L_SendToEmail_Text="E-mail a Link";
var L_DownloadACopy_Text="Download a Copy";
var L_DocTran_Text="Convert Document";
var L_AddToMyLinks_Text="Add to My Links";
var L_AddToCategory_Text="Submit to Portal Area";
var L_VS_DownArrow_Text="Select a View";
var L_ModifyView="Modify this view";
var L_CreateView="Create a new view";
var L_SubmitFileCopyWarning_Text="Are you sure you want to copy this document to ^1?"
var L_SubmitFileMoveWarning_Text="Are you sure you want to move this document to ^1?"
var L_SubmitFileLinkWarning_Text="Are you sure you want to move this document to ^1? A link will be created to the destination document."
var SubmitFileConfirmation=new Array();
SubmitFileConfirmation["Copy"]=L_SubmitFileCopyWarning_Text;
SubmitFileConfirmation["Move"]=L_SubmitFileMoveWarning_Text;
SubmitFileConfirmation["Link"]=L_SubmitFileLinkWarning_Text;
var L_ServerBusyError="The server is busy.  Please try again later.";
var L_ItemGone="This item is no longer available.  It may have been deleted by another user.  Click 'OK' to refresh the page.";
var L_ActivateSolution_Text="Activate";
var L_DeactivateSolution_Text="Deactivate";
var L_UpgradeSolution_Text="Upgrade";
var L_Notification_Delete="Deleting...";
var L_Notification_CheckIn="Checking In...";
var L_Notification_CheckOut="Checking Out...";
var L_Notification_DiscardCheckOut="Discarding Check Out...";
function CUIInfo(menuItem, command, enabledCommands)
{ULSsa6:;
	menuItem.CUICommand=command;
	menuItem.CUIEnabledCommands=enabledCommands;
}
function resetExecutionState()
{ULSsa6:;
	IsMenuShown=false;
	itemTable=null;
	imageCell=null;
	onKeyPress=false;
	currentCtx=null;
	currentEditMenu=null;
	currentItemID=null;
	downArrowText=null;
	resetItemGlobals();
}
function resetItemGlobals()
{ULSsa6:;
	currentItemAppName=null;
	currentItemProgId=null;
	currentItemIcon=null;
	currentItemOpenControl=null;
	currentItemModerationStatus=null;
	currentItemUIString=null;
	currentItemCheckedoutToLocal=null;
	currentItemCanModify=null;
	currentItemFileUrl=null;
	currentItemFSObjType=null;
	currentItemContentTypeId=null;
	currentItemCheckedOutUserId=null;
	currentItemCheckoutExpires=null;
	currentItemPermMaskH=null;
	currentItemPermMaskL=null;
	currentItemIsEventsExcp=null;
	currentItemIsEventsDeletedExcp=null;
}
function IsMenuEnabled()
{ULSsa6:;
	return (browseris.ie55up || browseris.nav6up || browseris.safari125up);
}
function GetSelectedElement(elem, tagName, tagAlt)
{ULSsa6:;
	while(elem !=null && elem.tagName !=tagName && (tagAlt==null || elem.tagName !=tagAlt))
		elem=elem.parentNode;
	return elem;
}
function setupMenuContext(ctx)
{ULSsa6:;
	currentCtx=ctx;
}
function setupMenuContextName(strCtx)
{ULSsa6:;
	try
	{
		eval("var ctx="+strCtx+";");
	}
	catch (e)
	{
		eval("var ctx=g_ctxDict['"+strCtx+"'];");
	}
	setupMenuContext(ctx);
}
function FindSTSMenuTable(elm, strSearch)
{ULSsa6:;
	var str=elm.getAttribute(strSearch);
	while (elm !=null && (str==null ||str==""))
	{
		elm=GetSelectedElement(elm.parentNode, "TABLE", "DIV");
		if (elm !=null)
			str=elm.getAttribute(strSearch);
	}
	return elm;
}
function OnLinkDeferCall(elm)
{ULSsa6:;
	if (!IsMenuEnabled())
		return false;
	elm.onfocusout=OutItem;
	elm.onkeydown=PopMenu;
	var elmTmp=FindSTSMenuTable(elm, "CTXName");
	if (elmTmp==null)
		return false;
	OnItem(elmTmp);
	return false;
}
function StartDeferItem(elm)
{ULSsa6:;
	if (elm !=itemTable)
	{
		itemTableDeferred=elm;
		var isTable=elm.tagName=="TABLE";
		if (isTable)
		{
			elm.onmouseout=EndDeferItem;
			elm.onclick=DeferredOnItem;
			elm.oncontextmenu=DeferredOnItem;
		}
		else
		{
			var par=elm.parentNode;
			par.onmouseout=EndDeferItem;
			par.oncontextmenu=DeferredOnItem;
		}
	}
}
function IsAjaxMenu(e)
{ULSsa6:;
	var eventType=e.getAttribute("eventtype");
	if (eventType !=null &&
		(eventType==5 || eventType==3 || eventType==4))
	  return false;
	var str=e.className;
	if (str !=null && str.length > 0)
	{
		var rg=str.split(" ");
		if (rg !=null && rg.length > 1 && rg[rg.length - 1]=="itx")
			return true;
	}
	return false;
}
function DeferredOnItem(e)
{ULSsa6:;
	var elm=itemTableDeferred;
	if (elm !=null)
	{
		MenuHtc_hide();
		OnItem(elm);
		if (IsAjaxMenu(elm))
			CreateAjaxMenu(e);
		else
			CreateMenu(e);
		return false;
	}
}
function EndDeferItem()
{ULSsa6:;
	var elm=itemTableDeferred;
	if (elm !=null)
	{
		itemTableDeferred=null;
		var isTable=elm.tagName=="TABLE";
		if (isTable)
		{
			elm.onmouseout=null;
			elm.onclick=null;
			elm.oncontextmenu=null;
		}
		else
		{
			var par=elm.parentNode;
			par.onmouseout=null;
			par.onclick=null;
			par.oncontextmenu=null;
		}
	}
}
function GetLastChildElement(e)
{ULSsa6:;
	for (var i=e.childNodes.length-1; i >=0; i--)
	{
		if (e.childNodes[i].nodeType==1)
			return e.childNodes[i];
	}
	return null;
}
function CreateCtxImg(td, outHandler)
{ULSsa6:;
	var div=FindCtxImg(td);
	if ((div !=null) && (div.shown==true))
		return div;
	if (div==null)
	{
		div=document.createElement("DIV");
		div.className="s4-ctx";
		var rg=[];
		rg.push("<span>\u00a0</span>");	
		rg.push("<a onfocus='");
		if (td.tagName=="TD")
		{
			rg.push("OnChildItem(this.parentNode.parentNode); return false;'");
		}
		else	
			if (td.tagName=="TH")
			{
				rg.push("OnChildColumn(this.parentNode.parentNode); return false;'");
			}
			else
			{
				  rg.push("return false;'");
			}
		rg.push("href='javascript:;' onclick='PopMenuFromChevron(event); return false;' title='");
		rg.push(L_OpenMenu_Text+"'></a>");
		rg.push("<span>\u00a0</span>");	
		div.innerHTML=rg.join("");
		delete rg;
		td.appendChild(div);
	}
	if(typeof(div.shown)=="undefined")
	{
		var spans=div.getElementsByTagName("SPAN");
		var spansLen=spans.length;
		for (var i=0; i < spansLen; i++)
		{
			if (browseris.ie && browseris.iever==6)
			spans[i].style.lineHeight="1px";
		}
		var ctxImgLink=div.getElementsByTagName("A")[0];
		ctxImgLink.onfocusout=outHandler;
		var menuImgTag=document.createElement("img");
		menuImgTag.style.visibility="hidden";
		menuImgTag.src="/_layouts/images/ecbarw.png";
		menuImgTag.alt=L_OpenMenu_Text;
		ctxImgLink.appendChild(menuImgTag);
	}
	ShowCtxImg(div, true, td);
	return div;
}
function FindCtxImg(td)
{ULSsa6:;
	var div=null;
	var i;
	var children=td.childNodes;
	var childrenLen=children.length;
	for (i=0; i < childrenLen; i++)
	{
		var child=children[i];
		if (child.nodeType==1 && child.className.indexOf("s4-ctx") !=-1)
		{
			div=child;
			break;
		}
	}
	return div;
}
function RemoveCtxImg(td)
{ULSsa6:;
	var div=FindCtxImg(td);
	if (div !=null)
	{
		ShowCtxImg(div, false, td);
	}
}
function ShowCtxImg(div, flag, td)
{ULSsa6:;
	var link=null;
	var img=null;
	if (div !=null)
		link=div.getElementsByTagName("A")[0];
	if (link !=null)
		img=link.getElementsByTagName("IMG")[0];
	if (img !=null)
	{
		if (flag==true)
		{
			div.className+=" s4-ctx-show";
			PositionCtxImg(div, td, img);
			img.style.visibility="visible";
			div.shown=true;
			ChevronContainer=td;
		}
		else
		{
			img.style.visibility="hidden";
			div.className="s4-ctx";
			div.shown=false;
			ChevronContainer=null;
		}
	}
}
function GetPosition(node)
{ULSsa6:;
	if (node==null)
	{
		return null;
	}
	var left=0;
	var top=0;
	var width=0;
	var height=0;
	var parentNode=null;
	var offsetParent=null;
	offsetParent=node.offsetParent;
	var originalObject=node;
	var el=node;
	while (el.parentNode !=null)
	{
		el=el.parentNode;
		if (el.offsetParent !=null)
		{
			var considerScroll=true;
			if (el.scrollTop && el.scrollTop > 0)
			{
				top -=el.scrollTop;
			}
			if (el.scrollLeft && el.scrollLeft > 0)
			{
				left -=el.scrollLeft;
			}
		}
		if (el==offsetParent)
		{
			left+=node.offsetLeft;
			if (el.clientLeft && el.nodeName !="TABLE")
			{
				left+=el.clientLeft;
			}
			top+=node.offsetTop;
			if (el.clientTop && el.nodeName !="TABLE")
			{
				top+=el.clientTop;
			}
			node=el;
			if (node.offsetParent==null)
			{
				if (node.offsetLeft)
				{
					 left+=node.offsetLeft;
				}
				if (node.offsetTop)
				{
					top+=node.offsetTop;
				}
			}
			offsetParent=node.offsetParent;
		}
	}
	if (originalObject.offsetWidth)
	{
		width=originalObject.offsetWidth;
	}
	if (originalObject.offsetHeight)
	{
		height=originalObject.offsetHeight;
	}
	return {'left':left, 'top':top, 'width':width, 'height':height};
}
function PositionCtxImg(div, td, img)
{ULSsa6:;
	var pos=GetPosition(td);
	var posDiv=GetPosition(div.offsetParent);
	var top=pos.top - posDiv.top;
	var left=pos.left - posDiv.left;
	top=top+td.clientTop;
	var divStyle=div.style;
	divStyle.top=top+"px";
	if (!IsElementRtl(td))
		left=left+td.offsetWidth - div.offsetWidth;
	divStyle.left=left+"px";
	var height=td.clientHeight;
	if(browseris.ie && document.compatMode=="BackCompat" & img !=null)
	{
		 height -=img.offsetHeight;
	}
	divStyle.height=height+"px";
	divStyle.lineHeight=div.style.height;
	divStyle.margin="0px";
}
function IsInCtxImg(obj)
{ULSsa6:;
	while (obj !=null && obj.tagName !="TD" && obj.tagName !="BODY" && obj.className.indexOf("s4-ctx")==-1)
		obj=obj.parentNode;
	if (obj !=null && obj.className.indexOf("s4-ctx") !=-1)
		return obj;
	return null;
}
function OnItemDeferCall(elm)
{ULSsa6:;
	if (!IsMenuEnabled())
	{
		return false;
	}
	if (IsMenuOn())
	{
		StartDeferItem(elm);
		return false;
	}
	if (itemTable==elm)
		return;
	if (itemTable !=null)
		OutItem();
	itemTable=elm;
	currentItemID=GetAttributeFromItemTable(itemTable, "ItemId", "Id");
	var isTable=itemTable.tagName=="TABLE";
	var createCtx=new Function("setupMenuContextName('"+itemTable.getAttribute("CTXName")+"');");
	createCtx();
	var ctx=currentCtx;
	var isAjax=IsAjaxMenu(itemTable);
	if (isTable)
	{
		if (browseris.nav6up)
			itemTable.className="ms-selectedtitlealternative";
		else
			itemTable.className="ms-selectedtitle";
		if (isAjax)
			itemTable.className=itemTable.className+" itx";
	}
	var par=itemTable.parentNode;
	while (par.tagName !="TD" && par.tagName !="BODY")
		par=par.parentNode;
	var divImg=null;
	if (!isTable)
	{
		divImg=CreateCtxImg(par, OutItem);
	}
	if (browseris.ie5up && !browseris.ie55up)
	{
		itemTable.onclick=EditMenuDefaultForOnclick;
		itemTable.oncontextmenu=EditMenuDefaultForOnclick;
	}
	else
	{
		var fnCreate=isAjax ? CreateAjaxMenu : CreateMenu;
		if (isTable)
		{
			itemTable.onclick=fnCreate;
			itemTable.oncontextmenu=fnCreate;
		}
		else
		{
			if (divImg !=null)
				divImg.onclick=fnCreate;
			par.oncontextmenu=fnCreate;
		}
	}
	if (isTable)
		itemTable.onmouseout=OutItem;
	else
		par.onmouseout=OutItem;
	if (isTable)
	{
		var titleRow;
		titleRow=GetFirstChildElement(GetFirstChildElement(itemTable));
		if (titleRow !=null)
		{
			imageCell=GetLastChildElement(titleRow);
		}
		if (ctx.listTemplate==200)
		{
			if (itemTable.getAttribute("menuType")=="Orphaned")
				downArrowText=L_Reschedule_Text;
		}
		else
			downArrowText=L_Edit_Text;
		var imageTag=GetFirstChildElement(imageCell);
		imageTag.src=ctx.imagesPath+"menudark.gif";
		imageTag.alt=downArrowText;
		imageTag.style.visibility="visible";
		imageCell.className="ms-menuimagecell";
	}
	return false;
}
function OutItem(evt)
{ULSsa6:;
	if (!IsMenuOn() && itemTable !=null)
	{
		var isTable=itemTable.tagName=="TABLE";
		if (isTable)
		{
			if (IsAjaxMenu(itemTable))
				itemTable.className="ms-unselectedtitle itx";
			else
				itemTable.className="ms-unselectedtitle";
			itemTable.onclick=null;
			itemTable.oncontextmenu=null;
			itemTable.onmouseout=null;
		}
		else
		{
			var par=itemTable.parentNode;
			var toElem=null;
			if (evt==null)
				evt=window.event;
			if (evt !=null)
			{
				toElem=evt.toElement !=null ? evt.toElement : evt.relatedTarget;
				if ((par !=null) && (toElem !=null) && IsContained(toElem, par))
					return true;
			}
			if (par !=null)
			{
				par.onclick=null;
				par.oncontextmenu=null;
				par.onmouseout=null;
				RemoveCtxImg(par);
			}
		}
		if (isTable && imageCell !=null)
		{
			GetFirstChildElement(imageCell).style.visibility="hidden";
			imageCell.className="";
		}
		resetExecutionState();
	}
}
function IsContained(elem, ancestor)
{ULSsa6:;
	if (elem==ancestor)
		return true;
	var elemArray=ancestor.getElementsByTagName(elem.tagName);
	for (var i=0; i < elemArray.length; i++)
	{
		if (elem==elemArray[i])
			return true;
	}
	return false;
}
function IsMenuOn()
{ULSsa6:;
	if (!IsMenuShown)
		return false;
	var fIsOpen=false;
	fIsOpen=MenuHtc_isOpen(currentEditMenu);
	if (!fIsOpen)
		IsMenuShown=false;
	return fIsOpen;
}
function PopMenuFromChevron(e)
{ULSsa6:;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSFilterSortStart);
	if (e==null)
		e=window.event;
	var srcElement=e.srcElement ? e.srcElement : e.target;
	var itemcell=srcElement.parentNode;
	while((itemcell.tagName !="TD") && (itemcell.tagName !="TH") && (itemcell.tagName !="BODY"))
		itemcell=itemcell.parentNode;
	if (itemcell.tagName=="TD")
	{
		var itemdiv=itemcell.getElementsByTagName("DIV")[0];
		if(itemdiv !=null)
			OnItemDeferCall(itemdiv);
	}
	else
		if (itemcell.tagName=="TH")
		{
			var headerdiv=itemcell.getElementsByTagName("DIV")[0];	
			if(headerdiv !=null)
				OnMouseOverFilterDeferCall(headerdiv);
		}
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSFilterSortEnd);
	return false;
}
function PopMenu(e)
{ULSsa6:;
	if (!IsMenuEnabled())
		return true;
	if (e==null)
		e=window.event;
	var nKeyCode;
	if (e==null)
		return true;
	if (browseris.nav6up)
		nKeyCode=e.which;
	else
		nKeyCode=e.keyCode;
	if (!IsMenuOn() && ((e.shiftKey && nKeyCode==13) || (e.altKey && nKeyCode==40)))
	{
		onKeyPress=true;
		var itemlink=e.srcElement ? e.srcElement : e.target;
		var itemdiv=FindSTSMenuTable(itemlink, "CTXName");
		if(itemdiv==null)
			return false;
		OnItemDeferCall(itemdiv);
		if(IsAjaxMenu(itemdiv))
			CreateAjaxMenu(e);
		else
			CreateMenu(e);
		onKeyPress=false;
		return false;
	}
	else
		return true;
}
function CreateMenuEx(ctx, container, e)
{ULSsa6:;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSECBClickStart);
	if (container==null)
		return;
	IsMenuShown=true;
	document.body.onclick="";
	var m;
	m=BuildMenu(ctx);
	currentEditMenu=m;
	container.onmouseout=null;
	var itemCell=container.tagName=="DIV" ? container.parentNode : container;
	var div=FindCtxImg(itemCell);
	if ((div !=null) && (div.shown==false))
		ShowCtxImg(div, true, itemCell);	
	OMenu(m, itemCell, null, null, -1);
	if (itemTable !=null && itemTable.tagName !="DIV")
		itemTable=GetSelectedElement(container, "TABLE", "DIV");
	if (itemCell.tagName=="TD")
		itemCell.onclick=SingleItemSelect;
	m._onDestroy=OutItem;
	if (e !=null)
		e.cancelBubble=true;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSECBClickEnd);
	return false;
}
function BuildMenuWithInit(ctx)
{ULSsa6:;
	resetItemGlobals();
	setDocType();
	currentItemID=GetAttributeFromItemTable(itemTable, "ItemId", "Id");
	currentItemCheckedOutUserId=itemTable.COUId;
	currentItemCheckedoutToLocal=GetAttributeFromItemTable(itemTable, "COut", "IsCheckedoutToLocal ");
	currentItemModerationStatus=GetAttributeFromItemTable(itemTable, "MS", "MStatus");
	return BuildMenu(ctx);
}
function BuildMenu(ctx)
{ULSsa6:;
	var m=CMenu(currentItemID+"_menu");
	if (!m)
		return;
	else if (ctx.isVersions)
		AddVersionMenuItems(m, ctx);
	else if (ctx.listTemplate==121)
		AddSolutionsCatalogMenuItems(m, ctx);
	else if (ctx.listBaseType==1)
		AddDocLibMenuItems(m, ctx);
	else if (ctx.listTemplate==200)
		AddMeetingMenuItems(m, ctx);
	else
		AddListMenuItems(m, ctx);
	InsertFeatureMenuItems(m, ctx);
	return m;
}
function CreateAjaxMenu(e)
{ULSsa6:;
	if (!IsContextSet())
		return;
	if (e==null)
		e=window.event;
	var srcElement=e.srcElement ? e.srcElement : e.target;
	if (itemTable==null || (itemTable.tagName=="TABLE" && imageCell==null) ||
		(onKeyPress==false && !IsInCtxImg(srcElement) &&
		 (srcElement.tagName=="A" ||
		  srcElement.parentNode.tagName=="A")))
		return;
	var itab=itemTable;
	var p=itab.parentNode;
	if (p !=null && p.getAttribute('creatingAjax')==1)
		return;
	itab.parentNode.setAttribute('creatingAjax', '1');
	var ctx=currentCtx;
	var fn=function(ctx, tab)
	{ULSsa6:;
		itab.parentNode.replaceChild(tab, itab);
		tab.onclick=itab.onclick;
		tab.onmousehover=OnItem;
		OnItemDeferCall(tab);
		CreateMenuEx(ctx, tab, null);
		tab.parentNode.removeAttribute('creatingAjax');
	};
	FetchEcbInfo(ctx, itemTable.id, itemTable.tagName, fn);
	e.cancelBubble=true;
	return false;
}
var nidEcbMenu=null;
function FetchEcbInfo(ctx, id, tagName, fnCallback)
{ULSsa6:;
	var rg=new Array();
	var str=escapeUrlForCallback(ctx.HttpRoot);
	rg.push(str);
	if (str[str.length - 1] !="/")
		rg.push("/");
	rg.push("_layouts/inplview.aspx?Cmd=Ctx&List=");
	rg.push(ctx.listName);
	if (ctx.HasRelatedCascadeLists==1 &&
		ctx.CascadeDeleteWarningMessage==null)
	{
		rg.push("&CascDelWarnMessage=1");
	}
	if (ctx.view !=null)
	{
		rg.push("&View=");
		rg.push(ctx.view);
	}
	rg.push("&ViewCount=");
	rg.push(ctx.ctxId);
	if (typeof(ctx.isXslView) !="undefined" && ctx.isXslView)
	{
		rg.push("&IsXslView=TRUE");
		rg.push("&Field=");
		if (itemTable !=null)
			rg.push(GetAttributeFromItemTable(itemTable, "Field", "Field"));
		else
			rg.push("LinkFilename");
	}
	rg.push("&ID=");
	rg.push(id);
	var strRoot=GetUrlKeyValue("RootFolder", true, document.URL);
	if (strRoot.length > 0)
	{
		rg.push("&RootFolder=");
		rg.push(strRoot);
	}
	rg.push("&ListViewPageUrl=");
	var curl=new CUrl(document.URL);
	str=curl.path;
	rg.push(str);
	if (typeof(ctx.overrideScope) !="undefined")
	{
		rg.push("&OverrideScope=");
		rg.push(escapeProperlyCore(ctx.overrideScope));
	}
	var strUrl=rg.join("");
	if (nidEcbMenu==null)
		nidEcbMenu=addNotification(L_Loading_Text, true);
	var req;
	if (window.XMLHttpRequest)
	{
		req=new XMLHttpRequest();
	}
	else
	{
		req=new ActiveXObject("Microsoft.XMLHTTP");
	}
	req.open("GET", strUrl, true);
	req.onreadystatechange=function ()
	{ULSsa6:;
		if (req.readyState !=4)
			return;
		if (req.status==601)
		{
			if (nidEcbMenu !=null)
			{
				removeNotification(nidEcbMenu);
				nidEcbMenu=null;
			}
			alert(req.responseText);
		}
		else if (req.status==503)
		{
			if (nidEcbMenu !=null)
			{
				removeNotification(nidEcbMenu);
				nidEcbMenu=null;
			}
			alert(L_ServerBusyError);
		}
		else
		{
			var strInner=req.responseText;
			var div=document.createElement("DIV");
			div.style.visibility="hidden";
			if (ctx.HasRelatedCascadeLists==1 &&
				ctx.CascadeDeleteWarningMessage==null)
			{
	        var cdBeginTag='<CascadeDeleteWarningMessage>';
	        var cdEndTag='</CascadeDeleteWarningMessage>';
	        if (strInner.startsWith(cdBeginTag)) {
	            var idx=strInner.indexOf(cdEndTag);
	            if (idx !==-1) {
	                ctx.CascadeDeleteWarningMessage=strInner.substring(cdBeginTag.length, idx);
	                strInner=strInner.substring(idx+cdEndTag.length);
	            }
	        }
			}
			div.innerHTML=strInner;
			var tabs=div.getElementsByTagName(tagName);
			var tab;
			var i;
			for (i=0; i < tabs.length; i++)
			{
				tab=tabs[i];
				if (tab.id==id)
					break;
			}
			if (i==tabs.length)
				tab=null;
			if (tab !=null)
			{
				fnCallback(ctx, tab);
				if (nidEcbMenu !=null)
				{
					removeNotification(nidEcbMenu);
					nidEcbMenu=null;
				}
			}
			else
			{
				if (nidEcbMenu !=null)
				{
					removeNotification(nidEcbMenu);
					nidEcbMenu=null;
				}
				alert(L_ItemGone);
				RefreshPage(1);
			}
		}
	}
	req.send(null);
}
function CreateMenu(e)
{ULSsa6:;
	if (!IsContextSet())
		return;
	var ctx=currentCtx;
	if (e==null)
		e=window.event;
	var srcElement=e.srcElement ? e.srcElement : e.target;
	if (itemTable==null || (itemTable.tagName=="TABLE" && imageCell==null) ||
		(onKeyPress==false && !IsInCtxImg(srcElement) &&
		 (srcElement.tagName=="A" ||
		  srcElement.parentNode.tagName=="A")))
		return;
	return CreateMenuEx(ctx, itemTable, e);
}
function AddSendSubMenu(m,ctx)
{ULSsa6:;
	strDisplayText=L_Send_Text;
	var currentItemUrl=GetAttributeFromItemTable(itemTable, "Url", "ServerUrl");
	var currentItemEscapedFileUrl;
	var currentItenUnescapedUrl;
	var strExtension;
	if (currentItemFileUrl !=null)
   {
	currentItenUnescapedUrl=unescapeProperly(currentItemFileUrl);
	currentItemEscapedFileUrl=escapeProperly(currentItenUnescapedUrl);
	strExtension=SzExtension(currentItenUnescapedUrl);
	if (strExtension !=null && strExtension !="")
		   strExtension=strExtension.toLowerCase();
	}
	var serverFileRedirect=itemTable.getAttribute("SRed");
	var iDefaultIO=itemTable.getAttribute("DefaultIO");
	if (iDefaultIO=="0" && !HasRights(0x0, 0x20))
		iDefaultIO="1";
	var otherLocationMenuItemCondition=(currentItemProgId !="SharePoint.WebPartPage.Document") &&
			(serverFileRedirect==null || serverFileRedirect=="" || HasRights(0x0, 0x20)) && (strExtension !="aspx");
	var sendToEmailMenuItemCondition=HasRights(0x10, 0x0);
	var downloadACopyMenuItemCondition=(currentItemFSObjType !=1) &&
			(ctx.listBaseType==1) && (serverFileRedirect==null || serverFileRedirect=="" || HasRights(0x0, 0x20));
	if((!otherLocationMenuItemCondition) && (!sendToEmailMenuItemCondition) && (!downloadACopyMenuItemCondition))
		return;
	var sm=CASubM(m,strDisplayText,"","",400);
	CUIInfo(sm, "SendTo", ["SendTo", "PopulateSendToMenu"]);
	sm.IsSubMenu=true;
	sm.id="ID_Send";
	var menuOption;
	if (otherLocationMenuItemCondition)
	{
		if (typeof(ctx.SendToLocationName) !="undefined" &&
			ctx.SendToLocationName !=null &&
			ctx.SendToLocationName !="" &&
			typeof(ctx.SendToLocationUrl) !="undefined" &&
			ctx.SendToLocationUrl !=null &&
			ctx.SendToLocationUrl !="")
		{
			strAction="STSNavigate('"+				ctx.HttpRoot+				"/_layouts/copy.aspx?"+				"SourceUrl="+				currentItemEscapedFileUrl+				"&FldUrl="+				escapeProperly(ctx.SendToLocationUrl);
			strAction=AddSourceToUrl(strAction)+"')";
			menuOption=CAMOpt(sm,
								ctx.SendToLocationName,
								strAction,
								"");
			CUIInfo(menuOption, "SendToRecommendedLocation", ["SendToRecommendedLocation"]);
		}
		if (typeof(itemTable.getAttribute("HCD")) !="undefined" && itemTable.getAttribute("HCD")=="1")
		{
			strDisplayText=L_ExistingCopies_Text;
			strAction="STSNavigate('"+ctx.HttpRoot+				"/_layouts/updatecopies.aspx?"+				"SourceUrl="+				currentItemEscapedFileUrl;
			strAction=AddSourceToUrl(strAction)+"')";
			strImagePath=ctx.imagesPath+"existingLocations.gif";
			menuOption=CAMOpt(sm, strDisplayText, strAction, strImagePath);
			menuOption.id="ID_ExistingCopies";
			CUIInfo(menuOption, "SendToExistingCopies", ["SendToExistingCopies"]);
		}
		strDisplayText=L_OtherLocation_Text;
		strAction="NavigateToSendToOtherLocationV4(event, '"+			ctx.HttpRoot+			"/_layouts/copy.aspx?"+			"SourceUrl="+			currentItemEscapedFileUrl;
			strAction=AddSourceToUrl(strAction)+"')";
		strImagePath=ctx.imagesPath+"sendOtherLoc.gif";
		menuOption=CAMOpt(sm, strDisplayText, strAction, strImagePath);
		menuOption.id="ID_OtherLocation";
		CUIInfo(menuOption, "SendToOtherLocation", ["SendToOtherLocation"]);
		if (ctx.OfficialFileNames !=null && ctx.OfficialFileNames !="")
		{
			var ar_officialFileNames=ctx.OfficialFileNames.split("__HOSTSEPARATOR__");
			if(ar_officialFileNames !=null)
			{
				for(var count=0; count < ar_officialFileNames.length; count++)
				{
					var strSerializedText=ar_officialFileNames[count];
					var ar_OfficialFileHost=strSerializedText.split(",");
					strDisplayText=ar_OfficialFileHost[0];
					var index=0;
					var action="Copy";
					if(ar_OfficialFileHost.length==3)
					{
						strDisplayText=ar_OfficialFileHost[0].replace(/%2c/g, ",").replace(/%25/g, "%");
						index=ar_OfficialFileHost[1];
						action=ar_OfficialFileHost[2];
					}
					strAction="if(confirm(\""+StBuildParam(SubmitFileConfirmation[action], STSScriptEncode(strDisplayText))+"\")!=0) SubmitFormPost('"+						ctx.HttpRoot+						"/_layouts/SendToOfficialFile.aspx?"+						"ID="+						escapeProperly(strDisplayText)+						"&Index="+						index+						"&SourceUrl="+						currentItemEscapedFileUrl;
					strAction=AddSourceToUrl(strAction)+"')";
					strImagePath="";
					menuOption=CAMOpt(sm, strDisplayText, strAction, strImagePath);
					var strRibbonCmd="SendToOfficialFile"+count;
					CUIInfo(menuOption, strRibbonCmd, [strRibbonCmd]);
				}
			}
		}
		CAMSep(sm);
	}
	if(sendToEmailMenuItemCondition)
	{
		strDisplayText=L_SendToEmail_Text;
		var currentItemUrl=GetAttributeFromItemTable(itemTable, "Url", "ServerUrl");
		var httpRootWithSlash=ctx.HttpRoot.substr(0);
		if (httpRootWithSlash[httpRootWithSlash.length-1] !='/')
			httpRootWithSlash+='/';
		var slashLoc=-1;
		var fileUrl="";
		slashLoc=httpRootWithSlash.substring(8).indexOf('/')+8;
		fileUrl=httpRootWithSlash.substr(0, slashLoc)+			escapeProperlyCore(unescapeProperly(currentItemUrl), true);
		strAction="javascript:SendEmail('"+fileUrl+"')";
		strImagePath=ctx.imagesPath+"gmailnew.gif";
		menuOption=CAMOpt(sm, strDisplayText, strAction, strImagePath);
		CUIInfo(menuOption, "EmailLink", ["EmailLink"]);
		menuOption.id="ID_SendToEmail";
	}
	if (downloadACopyMenuItemCondition)
	{
		if (ctx.listTemplate !=109 &&
			ctx.listTemplate !=119)
			AddWorkspaceMenuItem(sm, ctx);
		if (ctx.listTemplate !=119)
		{
			strAction="STSNavigate('"+				ctx.HttpRoot+				"/_layouts/download.aspx?"+				"SourceUrl="+				currentItemEscapedFileUrl+				"&FldUrl="+				escapeProperly(ctx.SendToLocationUrl);
			strAction=AddSourceToUrl(strAction)+"')";
			menuOption=CAMOpt(sm, L_DownloadACopy_Text, strAction, "");
			CUIInfo(menuOption, "DownloadCopy", ["DownloadCopy"]);
			menuOption.id="ID_DownloadACopy";
		}
	}
}
function AddDocTransformSubMenu(m, ctx)
{ULSsa6:;
	if (typeof(rgDocTransformers)=="undefined" ||
		rgDocTransformers==null)
	{
		return;
	}
	var sm=null;
	var currentItemUrl=GetAttributeFromItemTable(itemTable, "Url", "ServerUrl");
	var currentItemEscapedFileUrl;
	if (currentItemFileUrl !=null)
		currentItemEscapedFileUrl=escapeProperly(
		unescapeProperly(currentItemFileUrl));
	var iDot=currentItemUrl.lastIndexOf(".");
	if (iDot > 0)
	{
		var strExtension=currentItemUrl.substring(iDot+1, currentItemUrl.length).toLowerCase();
		var iTransformer;
		var fAddedTransformer=false;
		for (iTransformer=0; iTransformer < rgDocTransformers.length; iTransformer++)
		{
			if (rgDocTransformers[iTransformer].ConvertFrom==strExtension)
			{
				var ctid=GetAttributeFromItemTable(itemTable, "CId", "ContentTypeId");
				var re=new RegExp("/\|"+ctid+"\|/");
				if (ctid && !re.test(rgDocTransformers[iTransformer].ExcludedContentTypes))
				{
					if (!fAddedTransformer)
					{
						sm=CASubM(m, L_DocTran_Text, ctx.imagesPath+"ConvertDocument.gif", L_DocTran_Text, 500);
						sm.IsSubMenu=true;
						sm.Id="ID_ConvertDocument";
						fAddedTransformer=true;
					}
					strAction="STSNavigate('"+ctx.HttpRoot+											"/_layouts/"+escapeProperlyCore(rgDocTransformers[iTransformer].TransformUIPage, true)+"?"+											"FileName="+currentItemEscapedFileUrl+											"&TID="+rgDocTransformers[iTransformer].Id;
				   strAction=AddSourceToUrl(strAction)+"')";
					var tm;
					tm=CAMOpt(sm, rgDocTransformers[iTransformer].Name, strAction, "");
					tm.Id="ID_Transform"+rgDocTransformers[iTransformer].Id;
				}
			}
		}
	}
}
function AddMeetingMenuItems(m, ctx)
{ULSsa6:;
	if (itemTable.getAttribute("menuType")=="Orphaned")
	{
		var menuOption;
		var currentInstanceId=GetAttributeFromItemTable(itemTable, "ItemId", "Id");
		strDisplayText=L_Move_Text;
		strAction="GoToMtgMove('"+ctx.listUrlDir+"',"+currentInstanceId+",'"+itemTable.getAttribute("DateTime")+"','"+itemTable.getAttribute("DateTimeISO")+"')";
		strImagePath="";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath);
		menuOption.id="ID_Move";
		strDisplayText=L_Keep_Text;
		strAction="MtgKeep('"+ctx.HttpPath+"','"+ctx.listName+"',"+currentInstanceId+")";
		strImagePath="";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath);
		menuOption.id="ID_Keep";
		strDisplayText=L_Delete_Text;
		strAction="MtgDelete('"+ctx.HttpPath+"','"+ctx.listName+"',"+currentInstanceId+")";
		strImagePath=ctx.imagesPath+"delitem.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath);
		menuOption.id="ID_Delete";
	}
}
function AddListMenuItems(m, ctx)
{ULSsa6:;
	if (typeof(Custom_AddListMenuItems) !="undefined")
	{
		if (Custom_AddListMenuItems(m, ctx))
			return;
	}
	if (currentItemFileUrl==null)
		currentItemFileUrl=GetAttributeFromItemTable(itemTable, "Url", "ServerUrl");
	var currentItemEscapedFileUrl;
	if (currentItemFileUrl !=null)
		currentItemEscapedFileUrl=escapeProperly(unescapeProperly(currentItemFileUrl));
	var fixedItemId=currentItemID;
	if (currentItemIsEventsExcp==null)
	{
		currentItemIsEventsExcp=false;
		currentItemIsEventsDeletedExcp=false;
		currentItemEvtType=itemTable.getAttribute("EventType");
		if(currentItemEvtType !=null &&
			 (currentItemEvtType==2 || currentItemEvtType==3 || currentItemEvtType==4))
		{
			currentItemIsEventsExcp=true;
			if (currentItemEvtType==3)
				currentItemIsEventsDeletedExcp=true;
			if (currentItemID.indexOf(".") !=-1)
				fixedItemId=currentItemID.split(".")[0];
		}
	}
	var menuOption;
	if (ctx.listBaseType==3 && ctx.listTemplate==108)
	{
		strDisplayText=L_Reply_Text;
		if(itemTable.getAttribute("Ordering").length>=504)
		{
			var L_ReplyLimitMsg_Text="Cannot reply to this thread. The reply limit has been reached.";
			strAction="alert('"+L_ReplyLimitMsg_Text+"')";
		}
		else
		{
			strAction="STSNavigate('"+ctx.newFormUrl
+"&Threading="+escapeProperly(itemTable.getAttribute("Ordering"))
+"&Guid="+escapeProperly(itemTable.getAttribute("ThreadID"))
+"&Subject="+escapeProperly(itemTable.getAttribute("Subject"));
			strAction=AddSourceToUrl(strAction)+"')";
		}
		strImagePath=ctx.imagesPath+"reply.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 100);
		menuOption.id="ID_Reply";
	}
	AddSharedNamespaceMenuItems(m, ctx);
	var contentTypeId=itemTable.getAttribute("CId");
	if (contentTypeId !=null && contentTypeId.indexOf("0x0106")==0
			&& HasRights(0x10, 0x0))
	{
		strDisplayText=L_ExportContact_Text;
		strAction="STSNavigate('"+ctx.HttpPath+"&Cmd=Display&CacheControl=1&List="+ctx.listName+"&ID="+currentItemID+"&Using="+escapeProperly(ctx.listUrlDir)+"/vcard.vcf"+"')";
		strImagePath=ctx.imagesPath+"exptitem.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 350);
		CUIInfo(menuOption, "ExportContact", ["ExportContact"]);
		menuOption.id="ID_ExportContact";
	}
	CAMSep(m);
	if (ctx.verEnabled==1)
	{
		AddVersionsMenuItem(m, ctx, currentItemEscapedFileUrl);
	}
	if (ctx.isModerated==true &&
		HasRights(0x0, 0x10) && HasRights(0x0, 0x4) &&
		HasRights(0x0, 0x21000) && ctx.listBaseType !=4 &&
		currentItemID.indexOf(".0.") < 0)
	{
		strDisplayText=L_ModerateItem_Text;
		strAction="NavigateToApproveRejectAspx(event, '"+ctx.HttpRoot+"/_layouts/approve.aspx?List="+ctx.listName
+"&ID="+fixedItemId;
		strAction=AddSourceToUrl(strAction)+"')";
		strImagePath=ctx.imagesPath+"apprj.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 850);
		CUIInfo(menuOption, "Moderate", ["Moderate"]);
		menuOption.id="ID_ModerateItem";
	}
	CAMSep(m);
	AddWorkflowsMenuItem(m, ctx);
	var alertsEnabled=typeof(_spPageContextInfo) !='undefined' && _spPageContextInfo !=null && _spPageContextInfo.alertsEnabled;
	if ((currentItemID.indexOf(".0.") < 0)
		  && HasRights(0x80, 0x0)
		  && !ctx.ExternalDataList
		  && alertsEnabled)
	{
		strDisplayText=L_Subscribe_Text;
		strAction="NavigateToSubNewAspxV4(event, '"+ctx.HttpRoot+"', 'List="+ctx.listName+"&ID="+currentItemID+"')";
		strImagePath="";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1100);
		menuOption.id="ID_Subscribe";
		CUIInfo(menuOption, "Subscribe", ["Subscribe"]);
	}
	if (alertsEnabled || (ctx.WorkflowsAssociated && HasRights(0x0, 0x4)))
	{
		CAMSep(m);
	}
	AddManagePermsMenuItem(m, ctx, ctx.listName, currentItemID);
	if (currentItemID.indexOf(".0.") < 0 && HasRights(0x0, 0x8)
		  && !currentItemIsEventsExcp)
	{
		if (ctx.listBaseType==4)
			strDisplayText=L_DeleteResponse_Text;
		else
			strDisplayText=L_DeleteItem_Text;
		strAction="DeleteListItem()";
		strImagePath=ctx.imagesPath+"delitem.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1180);
		CUIInfo(menuOption, "Delete", ["Delete"]);
		menuOption.id="ID_DeleteItem";
		CUIInfo(menuOption, "Delete", ["Delete"]);
	}
	var hasProgId=(currentItemProgId !=null) && (currentItemProgId !="");
	if (currentItemFSObjType==1 &&
		!hasProgId &&
		ctx.ContentTypesEnabled &&
		ctx.listTemplate !=108)
	{
		strDisplayText=L_CustomizeNewButton_Text;
		strAction="STSNavigate('"+ctx.HttpRoot+"/_layouts/ChangeContentTypeOrder.aspx?List="+ctx.listName+"&RootFolder="+currentItemEscapedFileUrl;
		strAction=AddSourceToUrl(strAction)+"')";
		strImagePath="";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1170);
		CUIInfo(menuOption, "ChangeNewButton", ["ChangeNewButton"]);
		menuOption.id="ID_CustomizeNewButton";
	}
}
function ReplaceUrlTokens(urlWithTokens, ctx)
{ULSsa6:;
	if ((urlWithTokens==null) || (urlWithTokens==undefined) || (urlWithTokens==""))
	{
		urlWithTokens="";
		return urlWithTokens;
	}
	if (currentItemID !=null)
	{
		urlWithTokens=urlWithTokens.replace(/{ItemId}/g, currentItemID);
	}
	var query=null;
	var path=null;
	var qmarkIdx=urlWithTokens.indexOf("?");
	if ((-1 !=qmarkIdx) && ((qmarkIdx+2) < urlWithTokens.length))
	{
		query=urlWithTokens.substr(qmarkIdx+1);
		path=urlWithTokens.substr(0, qmarkIdx+1);
	}
	else
	{
		path=urlWithTokens;
	}
	if (currentItemFileUrl !=null)
	{
		if (null !=query)
		{
			var encodedToken=escapeProperly(unescapeProperly(currentItemFileUrl));
			query=query.replace(/{ItemUrl}/g, encodedToken);
		}
		path=path.replace(/{ItemUrl}/g, currentItemFileUrl);
	}
	if (ctx.HttpRoot !=null)
	{
		if (null !=query)
		{
			var encodedToken=escapeProperly(unescapeProperly(ctx.HttpRoot));
			query=query.replace(/{SiteUrl}/g, encodedToken);
		}
		path=path.replace(/{SiteUrl}/g, ctx.HttpRoot);
	}
	if (ctx.listName !=null)
	{
		if (null !=query)
		{
			var encodedToken=escapeProperly(ctx.listName);
			query=query.replace(/{ListId}/g, encodedToken);
		}
		path=path.replace(/{ListId}/g, ctx.listName);
	}
	if (ctx.listUrlDir !=null)
	{
		if (null !=query)
		{
			var encodedToken=escapeProperly(unescapeProperly(ctx.listUrlDir));
			query=query.replace(/{ListUrlDir}/g, encodedToken);
		}
		path=path.replace(/{ListUrlDir}/g, ctx.listUrlDir);
	}
	var strSource=GetSource();
	path=path.replace(/{Source}/g, strSource);
	if (query !=null)
	{
		if (path.length+query.length+strSource.length > 1950)
		{
			query=query.replace(/{Source}/g,"");
		}
		else
		{
			query=query.replace(/{Source}/g, strSource);
		}
	}
	if (null==query)
	{
		return path;
	}
	else
	{
		return (path+query);
	}
}
var SYSTEM_ACCOUNT_ID=1073741823;
function InsertFeatureMenuItems(m, ctx)
{ULSsa6:;
	CAMSep(m);
	var fileType=GetAttributeFromItemTable(itemTable, "Ext", "FileType");
	var progId=GetAttributeFromItemTable(itemTable, "Type", "HTMLType");
	var contentTypeId=GetAttributeFromItemTable(itemTable, "CId", "ContentTypeId");
	var listTemplateId=null;
	var listName=null;
	var ecbId="ECBItems";
	if (ctx !=null)
	{
		listTemplateId=ctx.listTemplate;
		if((null !=ctx.listName) && (0 < ctx.listName.length))
		{
			listName=ctx.listName.toLowerCase();
			ecbId=ecbId+"_"+listName;
		}
	}
	if (fileType) fileType=fileType.toLowerCase();
	if (progId) progId=progId.toLowerCase();
	if (contentTypeId) contentTypeId=contentTypeId.toLowerCase();
	var menuOption;
	var elemTBody=document.getElementById(ecbId);
	if (elemTBody !=null)
	{
		for (var iMenuItem=0; iMenuItem < elemTBody.childNodes.length; iMenuItem++)
		{
			var elemTR=elemTBody.childNodes[iMenuItem];
			var elemTDRightsH=parseInt(GetInnerText(elemTR.childNodes[3]));
			var elemTDRightsL=parseInt(GetInnerText(elemTR.childNodes[4]));
			var regType=GetInnerText(elemTR.childNodes[5]);
			var regId=GetInnerText(elemTR.childNodes[6]);
			var fInsertMenuItem=false;
			if (regId)
			{
				regId=regId.toLowerCase();
				if (regType=="FileType")
				{
					fInsertMenuItem=						(fileType==regId.toLowerCase());
				}
				else if (regType=="ProgId")
				{
					fInsertMenuItem=						(progId==regId.toLowerCase());
				}
				else if (regType=="ContentType")
				{
					fInsertMenuItem=						(contentTypeId &&
						 contentTypeId.indexOf(regId.toLowerCase())==0);
				}
				else if (regType=="List")
				{
					if ((null !=listTemplateId) && (listTemplateId==regId))
					{
						fInsertMenuItem=true;
					}
					else if ((null !=listName) && (listName==regId))
					{
						fInsertMenuItem=true;
					}
				}
			}
			if (fInsertMenuItem &&
				HasRights(elemTDRightsH, elemTDRightsL) && !IsTrimmedBySystem(elemTDRightsH, elemTDRightsL))
			{
				var elemTDTitle=elemTR.childNodes[0];
				var elemTDImageUrl=elemTR.childNodes[1];
				var elemTDAction=elemTR.childNodes[2];
				var iSequence=parseInt(GetInnerText(elemTR.childNodes[7]));
				var strDisplayText=GetInnerText(elemTDTitle);
				var tdAction=ReplaceUrlTokens(GetInnerText(elemTDAction), ctx);
				var strAction;
				if (tdAction.substr(0,11)=="javascript:")
					strAction=tdAction;
				else
					strAction="STSNavigate('"+STSScriptEncode(tdAction)+"')";
				var strImagePath=ReplaceUrlTokens(GetInnerText(elemTDImageUrl), ctx);
				menuOption=CIMOpt(m, strDisplayText, strAction, strImagePath, null, iSequence);
			}
		}
	}
}
function GetRootFolder2(ctx)
{ULSsa6:;
	var RootFolder=GetUrlKeyValue("RootFolder", false);
	if (ctx.clvp !=null && ctx.clvp.rootFolder !=null)
		RootFolder=ctx.clvp.rootFolder;
	if (RootFolder=="" || bValidSearchTerm)
	{
		var FileDirRef;
		if (itemTable)
			FileDirRef=GetAttributeFromItemTable(itemTable, "DRef", "FileDirRef");
		if (FileDirRef !=null && FileDirRef !="")
		{
			if (FileDirRef.substring(0, 1)=="/")
				RootFolder=FileDirRef;
			else
				RootFolder="/"+FileDirRef;
		}
		 else
			RootFolder=ctx.listUrlDir;
	}
	return RootFolder;
}
function GetRootFolder(ctx)
{ULSsa6:;
	var RootFolder=GetRootFolder2(ctx);
	return "&RootFolder="+escapeProperly(RootFolder);
}
function HasRights(requiredH, requiredL)
{ULSsa6:;
	if(currentItemPermMaskH==null)
	{
		if (itemTable==null) return true;
		var pmStr=GetAttributeFromItemTable(itemTable, "Perm", "PermMask");
		if(pmStr==null) return true;
		var currentItemAuthor=itemTable.getAttribute("Author");
		SetCurrentPermMaskFromString(pmStr, currentItemAuthor);
	}
	if(!currentItemCanModify
		&& (EqualRights(requiredH, requiredL, 0x0, 0x4)
		|| EqualRights(requiredH, requiredL, 0x0, 0x8)
		|| EqualRights(requiredH, requiredL, 0x40000000, 0x0)))
	{
		return false;
	}
	return (((requiredL & currentItemPermMaskL)==requiredL)
	&& ((requiredH & currentItemPermMaskH)==requiredH));
}
function EqualRights(rightsH1, rightsL1, rightsH2, rightsL2)
{ULSsa6:;
	return ((rightsH1==rightsH2) && (rightsL1==rightsL2));
}
function CheckIfHasRights(requiredH, requiredL, actualRightH, actualRightL)
{ULSsa6:;
	  return ((requiredL & actualRightL)==requiredL) &&
			 ((requiredH & actualRightH)==requiredH)
}
function IsTrimmedBySystem(requiredH, requiredL)
{ULSsa6:;
	var isTrimmed=false;
	if(CheckIfHasRights(0x0, 0x4, requiredH, requiredL) && itemTable !=null)
	{
		if (currentItemCheckedOutUserId==null)
		{
			currentItemCheckedOutUserId=itemTable.getAttribute("COUId");
		}
		isTrimmed=((currentItemCheckedOutUserId==SYSTEM_ACCOUNT_ID) && (ctx.CurrentUserId !=SYSTEM_ACCOUNT_ID));
	}
	return isTrimmed;
}
function SetCurrentPermMaskFromString(pmStr, currentItemAuthor)
{ULSsa6:;
	var pmLen=pmStr.length;
	if(pmLen <=10 )
	{
		currentItemPermMaskH=0;
		currentItemPermMaskL=parseInt(pmStr);
	}
	else
	{
		currentItemPermMaskH=parseInt(pmStr.substring(2, pmLen - 8), 16);
		currentItemPermMaskL=parseInt(pmStr.substring(pmLen - 8, pmLen), 16);
	}
	currentItemCanModify=(currentItemAuthor==null)
						  || HasRights(0x0, 0x800)
						  || (ctx.CurrentUserId==currentItemAuthor)
						  || (ctx.CurrentUserId==null)
						  || (ctx.WriteSecurity==1);
}
function AddSharedNamespaceMenuItems(m, ctx)
{ULSsa6:;
	var RootFolder=GetRootFolder(ctx);
	setupMenuContext(ctx);
	if (currentItemFileUrl==null)
		currentItemFileUrl=GetAttributeFromItemTable(itemTable, "Url", "ServerUrl");
	if (currentItemFSObjType==null)
		currentItemFSObjType=GetAttributeFromItemTable(itemTable, "OType", "FSObjType");
	if (currentItemContentTypeId==null)
		currentItemContentTypeId=GetAttributeFromItemTable(itemTable, "CId", "ContentTypeId");
	if (currentItemModerationStatus==null)
		currentItemModerationStatus=GetAttributeFromItemTable(itemTable, "MS", "MStatus");
	if (currentItemCheckedOutUserId==null)
		currentItemCheckedOutUserId=itemTable.getAttribute("COUId");
	if (currentItemCheckedoutToLocal==null)
		currentItemCheckedoutToLocal=GetAttributeFromItemTable(itemTable, "COut", "IsCheckedoutToLocal ");
	if (currentItemCheckedoutToLocal !=1)
		currentItemCheckedoutToLocal=0;
	var systemCheckout=((currentItemCheckedOutUserId==SYSTEM_ACCOUNT_ID) && (ctx.CurrentUserId !=SYSTEM_ACCOUNT_ID))
	bIsCheckout=0;
	if (ctx.isForceCheckout==true &&  currentItemCheckedOutUserId=="" &&
		currentItemFSObjType !=1)
	{
		bIsCheckout=1;
	}
	var currentItemEscapedFileUrl;
	if (currentItemFileUrl !=null)
	{
		currentItemEscapedFileUrl=escapeProperly(
			unescapeProperly(currentItemFileUrl));
	}
	var menuOption;
	if (ctx.listBaseType==1)
		strDisplayText=L_ViewProperties_Text;
	else if (ctx.listBaseType==4)
		strDisplayText=L_ViewResponse_Text;
	else
		strDisplayText=L_ViewItem_Text;
	var contentTypeParam="";
	if (currentItemContentTypeId !=null && currentItemContentTypeId !="")
		contentTypeParam="&ContentTypeID="+currentItemContentTypeId;
	var strSeperator="&";
	if (ctx.displayFormUrl.indexOf("?")==-1)
		strSeperator="?";
	var viewItemUrl=ctx.displayFormUrl+strSeperator+"ID="+currentItemID+							 contentTypeParam ;
	viewItemUrl=AddSourceToUrl(viewItemUrl)+RootFolder;
	if(301==ctx.listTemplate)
	{
		strAction="EditItem('"+viewItemUrl+"')";
	}
	else
	{
		strAction="EditItem2(event, '"+viewItemUrl+"')";
	}
	strImagePath="";
	menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 200);
	CUIInfo(menuOption, "ViewProperties", ["ViewProperties"]);
	if (ctx.listBaseType==1)
	{
		menuOption.id="ID_ViewProperties";
	}
	else
	{
		menuOption.id="ID_ViewItem";
	}
	if (HasRights(0x0, 0x4) &&
		!systemCheckout             &&
		!currentItemIsEventsDeletedExcp)
	{
		if (ctx.listBaseType==1)
			strDisplayText=L_EditProperties_Text;
		else if (ctx.listBaseType==4)
			strDisplayText=L_EditResponse_Text;
		else
			strDisplayText=L_EditItem_Text;
		strSeperator="&";
		if (ctx.editFormUrl.indexOf("?")==-1)
			strSeperator="?";
		if (ctx.listBaseType==1)
		{
			strAction="EditItemWithCheckoutAlert(event, '"+ctx.editFormUrl+strSeperator+"ID="+currentItemID+					   contentTypeParam;
			strAction=AddSourceToUrl(strAction)+RootFolder+"',"+bIsCheckout+",'"
+currentItemCheckedoutToLocal+"','"+STSScriptEncode(currentItemFileUrl)+"','"+ctx.HttpRoot+"')";
		}
		else
		{
			if (FV4UI())
			{
				strAction="EditItem2(event, '"+ctx.editFormUrl+strSeperator+									 "ID="+currentItemID+contentTypeParam+"')";
			}
			else
			{
				 strAction="EditItem('"+ctx.editFormUrl+strSeperator+"ID="+currentItemID+									   contentTypeParam;
				strAction=AddSourceToUrl(strAction)+"')";
			}
		}
		strImagePath=ctx.imagesPath+"edititem.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 220);
		if (ctx.listBaseType==1)
		{
			menuOption.id="ID_EditProperties";
			CUIInfo(menuOption, "EditProperties", ["EditProperties"]);
		}
		else
		{
			menuOption.id="ID_EditItem";
			CUIInfo(menuOption, "EditProperties", ["EditProperties"]);
		}
		if (ctx.listTemplate==106 &&
			currentItemID.indexOf(".0.") > 0)
		{
			var SeriesIdEnd=currentItemID.indexOf(".0.");
			var itemSeriesID=currentItemID.substr(0, SeriesIdEnd);
			strDisplayText=L_EditSeriesItem_Text;
			strAction="EditItem2(event, '"+ctx.editFormUrl+strSeperator+"ID="+itemSeriesID+								contentTypeParam;
			strAction=AddSourceToUrl(strAction)+"')";
			strImagePath=ctx.imagesPath+"recurrence.gif";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 230);
			CUIInfo(menuOption, "EditSeriesItem", ["EditSeriesItem"]);
			menuOption.id="ID_EditSeriesItem";
		}
	}
}
function AddSolutionsCatalogMenuItems(m, ctx)
{ULSsa6:;
	if (HasRights(0x0, 0x4))
	{
		if (currentItemFSObjType !=1)
		{
			var addDelete=true;
			var url=GetAttributeFromItemTable(itemTable, "Url",   null);
			if (url.length > 4)
			{
				var ext=url.substr(url.length - 4).toLowerCase();
				if (ext==".wsp")
				{
					var solutionHash=GetAttributeFromItemTable(itemTable, "SolutionHash",   null);
					var hash=GetAttributeFromItemTable(itemTable, "Hash",           null);
					var solutionItemId=GetAttributeFromItemTable(itemTable, "SolutionItemID", null);
					var status=GetAttributeFromItemTable(itemTable, "Status",         null);
					var id=GetAttributeFromItemTable(itemTable, "id",             null);
					if (solutionHash !="")
					{
						if (status=="")
						{
							AddSolutionMenuActivate(m);
						}
						else if (solutionHash==hash)
						{
							if  (id==solutionItemId)
							{
								if (status=="1")
								{
									addDelete=false;
									AddSolutionMenuDeactivate(m);
								}
								else
								{
									AddSolutionMenuActivate(m);
								}
							}
						}
						else
						{
							AddSolutionMenuUpgrade(m);
						}
					}
					else
					{
						addDelete=false;
					}
				}
			}
			if (addDelete)
			{
				AddSolutionMenuDelete(m, ctx);
			}
		}
	}
}
function AddSolutionMenuHelper(
	m,
	displayText,
	operation,
	imagePath,
	sequence,
	cuiInfo,
	menuOptionId)
{ULSsa6:;
	var menuOption;
	var action="if(event){event.currentItemID="+currentItemID+";}RunSolutionOperation(event, \""+operation+"\")";
	menuOption=CAMOpt(m, displayText, action, imagePath, null, sequence);
	CUIInfo(menuOption, cuiInfo, [cuiInfo]);
	menuOption.id=menuOptionId;
}
function AddSolutionMenuActivate(m)
{ULSsa6:;
	if (window.SPUserCanManageSolutions==true)
	{
		AddSolutionMenuHelper(
			m,
			L_ActivateSolution_Text,
			"ACT",
			"",
			1210,
			"ActivateSolution",
			"ID_ActivateSolution");
	}
}
function AddSolutionMenuDeactivate(m)
{ULSsa6:;
	if (window.SPUserCanManageSolutions==true)
	{
		AddSolutionMenuHelper(
			m,
			L_DeactivateSolution_Text,
			"DEA",
			"",
			1220,
			"DeactivateSolution",
			"ID_DeactivateSolution");
	}
}
function AddSolutionMenuUpgrade(m)
{ULSsa6:;
	if (window.SPUserCanManageSolutions==true)
	{
		AddSolutionMenuHelper(
			m,
			L_UpgradeSolution_Text,
			"UPG",
			"",
			1230,
			"UpgradeSolution",
			"ID_UpgradeSolution");
	}
}
function AddSolutionMenuDelete(m, ctx)
{ULSsa6:;
	var menuOption;
	var currentItemEscapedFileUrl;
	currentItemFileUrl=GetAttributeFromItemTable(itemTable, "Url", "ServerUrl");
	if (currentItemFileUrl !=null)
		currentItemEscapedFileUrl=escapeProperly(unescapeProperly(currentItemFileUrl));
	strDisplayText=L_DeleteDocItem_Text;
	var isCopy="false";
	if (typeof(itemTable.getAttribute("CSrc")) !="undefined" &&
		itemTable.getAttribute("CSrc") !=null &&
		itemTable.getAttribute("CSrc") !="")
	{
		isCopy="true";
	}
	strAction="DeleteDocLibItem('"+ctx.HttpPath+"&Cmd=Delete&List="+ctx.listName+"&ID="+currentItemID+"&owsfileref="+currentItemEscapedFileUrl+"&NextUsing="+GetSource()+"',"+isCopy+")";
	strImagePath=ctx.imagesPath+"delitem.gif";
	menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 310);
	menuOption.id="ID_DeleteDocItem";
	CUIInfo(menuOption, "Delete", ["Delete"]);	
}
function RunSolutionOperation(event, operation)
{ULSsa6:;
	if (!event && !IsContextSet())
	   return;
	var ctx=currentCtx ? currentCtx : event.currentCtx;
	var currentSolutionItemID=currentItemID ? currentItemID : event.currentItemID;
	var RootFolder=ctx.listUrlDir;
	var source=GetSource();
	var editFormUrl=RootFolder+"/Forms/Activate.aspx?"
+"Op="+operation
+"&ID="+currentSolutionItemID
+"&Source="+source;
	if (ctx.listBaseType==1)
		editFormUrl=editFormUrl+GetRootFolder(ctx)
	var callback=function()
	{ULSsa6:;
		var url=window.location.href;
		var iPosition=url.indexOf("#")
		if (iPosition==-1)
			window.location.href=url;
		else
			window.location.href=url.substring(0, iPosition);
	}
	var popup=function()
	{ULSsa6:;
		var dopt={url: editFormUrl, args: null, width: 650, height: 450, dialogReturnValueCallback: callback};
		var dlg=SP.UI.ModalDialog.showModalDialog(dopt);
	}
	var defd;
	try
	{
		defd=typeof(SP.UI.ModalDialog.showModalDialog);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.UI.Dialog.js", defd, popup);
}
function AddDocLibMenuItems(m, ctx)
{ULSsa6:;
	if (typeof(Custom_AddDocLibMenuItems) !="undefined")
	{
		if (Custom_AddDocLibMenuItems(m, ctx))
			return;
	}
	var RootFolder=GetRootFolder(ctx);
	var menuOption;
	AddSharedNamespaceMenuItems(m, ctx);
	CAMSep(m);
	var currentItemEscapedFileUrl;
	if (currentItemFileUrl !=null)
		currentItemEscapedFileUrl=escapeProperly(unescapeProperly(currentItemFileUrl));
	var serverFileRedirect=itemTable.getAttribute("SRed");
	var systemCheckout=((currentItemCheckedOutUserId==SYSTEM_ACCOUNT_ID) && (ctx.CurrentUserId !=SYSTEM_ACCOUNT_ID));
	if (HasRights(0x0, 0x4) && HasRights(0x10, 0x0)
		  && !systemCheckout
		  && (serverFileRedirect==null || serverFileRedirect=="" || HasRights(0x0, 0x20))
		  )
	{
		if (ctx.isWebEditorPreview==0 && ctx.listBaseType==1)
		{
			if (ctx.listTemplate==109 && itemTable.getAttribute("IsImage")=="1")
			{
				if (currentItemFSObjType !=1)
				{
					strDisplayText=L_EditInOIS_Text;
					strAction="EditSingleImage('"+currentItemID+"')";
					strImagePath=ctx.imagesPath+"oisweb.gif";
					menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 260);
					menuOption.id="ID_EditInOIS";
					CUIInfo(menuOption, "EditDocument", ["EditDocument"]);
				}
			}
			else if (ctx.listTemplate !=119)
			{
				setDocType();
				if (currentItemAppName !="" && currentItemOpenControl !="")
				{
					strDisplayText="";
					if (currentItemAppName !=" ")
						strDisplayText=StBuildParam(L_EditIn_Text, currentItemAppName);
					else
					{
						var objEditor=StsOpenEnsureEx2(currentItemOpenControl+".3");
						if (objEditor !=null )
							strDisplayText=L_EditInApplication_Text;
					}
					if (strDisplayText !="")
					{
						strAction="editDocumentWithProgID2('"+currentItemFileUrl+"', '"+currentItemProgId+"', '"
+currentItemOpenControl+"', '"+bIsCheckout+"', '"+ctx.HttpRoot+"', '"+currentItemCheckedoutToLocal+"')";
							strImagePath=ctx.imagesPath+currentItemIcon;
							menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 260);
							menuOption.id="ID_EditIn_"+currentItemAppName;
							CUIInfo(menuOption, "EditDocument", ["EditDocument"]);
					}
				}
			}
		}
	}
	CAMSep(m);
	if (HasRights(0x0, 0x4))
	{
		if (currentItemFSObjType !=1)
		{
			if (ctx.listBaseType==1)
			{
				AddCheckinCheckoutMenuItem(m, ctx, currentItemEscapedFileUrl);
			}
		}
	}
	if ((ctx.verEnabled==1 || ctx.isModerated) &&
		(currentItemFSObjType !=1))
	{
		AddVersionsMenuItem(m, ctx, currentItemEscapedFileUrl);
	}
	if (HasRights(0x0, 0x4))
	{
		if ((ctx.isModerated==true) && HasRights(0x0, 0x10) &&
			   (((currentItemModerationStatus==2) ||
				!ctx.EnableMinorVersions) && currentItemCheckedOutUserId=="" ||currentItemFSObjType==1))
		{
			strDisplayText=L_ModerateItem_Text;
			strAction="NavigateToApproveRejectAspx(event, '"+ctx.HttpRoot+"/_layouts/approve.aspx?List="+ctx.listName
+"&ID="+currentItemID;
			strAction=AddSourceToUrl(strAction)+GetRootFolder(ctx)+"')";
			strImagePath=ctx.imagesPath+"apprj.gif";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 850);
			CUIInfo(menuOption, "Moderate", ["Moderate"]);
			menuOption.id="ID_ModerateItem";
		}
	}
	CAMSep(m);
	AddWorkflowsMenuItem(m, ctx);
	if (currentItemFSObjType !=1)
	{
		if (ctx.PortalUrl !=null)
		{
			strDisplayText=L_AddToMyLinks_Text;
			strAction="Portal_Tasks('PinToMyPage')"; ;
			strImagePath="";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1000);
			CUIInfo(menuOption, "AddToMyLinks", ["AddToMyLinks"]);
			menuOption.id="ID_AddToMyLinks";
		}
	}
	else if (ctx.listBaseType==1
		  && HasRights(0x10, 0x0))
	{
		AddWorkOfflineMenuItem(m, ctx, currentItemFileUrl);
	}
	if (HasRights(0x80, 0x0)
		  && typeof(_spPageContextInfo) !='undefined'
		  && _spPageContextInfo !=null
		  && _spPageContextInfo.alertsEnabled)
	{
		strDisplayText=L_Subscribe_Text;
		strAction="NavigateToSubNewAspxV4(event, '"+ctx.HttpRoot+"', 'List="+ctx.listName+"&ID="+currentItemID+"')";
		strImagePath="";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1100);
		CUIInfo(menuOption, "Subscribe", ["Subscribe"]);
		menuOption.id="ID_Subscribe";
	}
	if (currentItemFSObjType !=1)
	{
		AddSendSubMenu(m,ctx);
		AddGotoSourceItemMenuItem(m, ctx, itemTable, currentItemFSObjType);
		AddDocTransformSubMenu(m,ctx);
	}
	if (currentItemFSObjType !=1 &&
	   ctx.listTemplate==109 &&
	   typeof(DownloadOriginalImage)=="function")
	{
		strAction="DownloadOriginalImage("+currentItemID+")";
		strImagePath=ctx.imagesPath+"download.gif";
		strDisplayText=L_DownloadOriginal_Text;
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 550);
		CUIInfo(menuOption, "DownloadOriginalImage", ["DownloadOriginalImage"]);
		menuOption.id="ID_DownloadOriginal";
	}
	CAMSep(m);
	AddManagePermsMenuItem(m, ctx, ctx.listName, currentItemID);
	if (HasRights(0x0, 0x8) && !systemCheckout)
	{
		strDisplayText=L_DeleteDocItem_Text;
	  var isCopy="false";
		if (typeof(itemTable.getAttribute("CSrc")) !="undefined" &&
			itemTable.getAttribute("CSrc") !=null &&
			itemTable.getAttribute("CSrc") !="")
		{
			isCopy="true";
		}
		strAction="DeleteDocLibItem('"+		ctx.HttpPath+"&Cmd=Delete&List="+ctx.listName+		"&ID="+currentItemID+"&owsfileref="+		currentItemEscapedFileUrl+"&NextUsing="+GetSource()+"',"+		isCopy+")";	
		strImagePath=ctx.imagesPath+"delitem.gif";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1190);
		menuOption.id="ID_DeleteDocItem";
		CUIInfo(menuOption, "Delete", ["Delete"]);
	}
	if (currentItemFSObjType==1 &&
		ctx.ContentTypesEnabled &&
		ctx.listTemplate !=108)
	{
		strDisplayText=L_CustomizeNewButton_Text;
		strAction="STSNavigate('"+ctx.HttpRoot+"/_layouts/ChangeContentTypeOrder.aspx?List="+ctx.listName+"&RootFolder="+currentItemEscapedFileUrl;
		strAction=AddSourceToUrl(strAction)+"')";
		strImagePath="";
		menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1170);
		CUIInfo(menuOption, "ChangeNewButton", ["ChangeNewButton"]);
		menuOption.id="ID_CustomizeNewButton";
	}
}
function AddManagePermsMenuItem(m, ctx, listId, url)
{ULSsa6:;
	if(!HasRights(0x40000000, 0x0) || currentItemIsEventsExcp || ctx.ExternalDataList || currentItemEvtType==5)
		return;
	strDisplayText=L_MngPerms_Text;
	strAction="NavigateToManagePermsPage('"+ctx.HttpRoot+"', '"+listId+"','"+url+"')";
	strImagePath=ctx.imagesPath+"permissions16.png";
	var menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 1160);
	menuOption.id="ID_MngPerms";
	CUIInfo(menuOption, "ManagePermissions", ["ManagePermissions"]);
}
function AddGotoSourceItemMenuItem(m, ctx, itemTable, objtype)
{ULSsa6:;
	if (objtype !=1 &&
		typeof(itemTable.getAttribute("CSrc")) !="undefined" &&
		itemTable.getAttribute("CSrc") !=null &&
		itemTable.getAttribute("CSrc") !="")
	{
		strDisplayText=L_GoToSourceItem_Text;
		strAction="NavigateToSourceItem(event, '"+STSScriptEncode(itemTable.getAttribute("CSrc"))+"')";
		strImagePath=ctx.imagesPath+"goToOriginal.gif";
		var menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 440);
		menuOption.id="ID_GoToSourceItem";
	CUIInfo(menuOption, "GotoSourceItem", ["GotoSourceItem"]);
	}
}
function CheckoutSingleItemFromECB(currentCtx, itemTable)
{ULSsa6:;
	{ var defd; try { defd=typeof(inplview.CheckOutSingleItem); } catch (e) { defd='undefined'; } if (defd !='undefined') { inplview.CheckOutSingleItem(currentCtx, itemTable); } else { var str="inplview.CheckOutSingleItem"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; inplview.CheckOutSingleItem(currentCtx, itemTable); }; EnsureScript(rg[0], defd, fnd); } }};
}
function AddCheckinCheckoutMenuItem(m, ctx, url)
{ULSsa6:;
	var menuOption;
	if(!HasRights(0x0, 0x4))
		return;
	if (currentItemCheckedOutUserId==SYSTEM_ACCOUNT_ID && ctx.CurrentUserId !=SYSTEM_ACCOUNT_ID)
		return;
	if (currentItemCheckedOutUserId==null)
		currentItemCheckedOutUserId=itemTable.getAttribute("COUId");
	if (currentItemCheckedOutUserId !="")
	{
		if(currentItemCheckedOutUserId==ctx.CurrentUserId
		 || ctx.CurrentUserId==null
			|| HasRights(0x0, 0x100))
		{
			strDisplayText=L_Checkin_Text;
			if (!FV4UI() || ctx.listTemplate==109)
				strAction="NavigateToCheckinAspx('"+ctx.HttpRoot+"', 'List="+ctx.listName+"&FileName="+url+"')";
			else
				strAction="CheckInSingleItemFromECB_Stub(event, currentCtx, itemTable)";
			strImagePath=ctx.imagesPath+"checkin.gif";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 300);
			menuOption.id="ID_Checkin";
			CUIInfo(menuOption, "CheckIn", ["CheckIn"]);
			strDisplayText=L_DiscardCheckou_Text;
			strAction="UnDoCheckOutwithNotification('"+ctx.HttpRoot+"', '"+url+"')";
			strImagePath=ctx.imagesPath+"unchkout.gif";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 310);
			menuOption.id="ID_DiscardCheckou";
			CUIInfo(menuOption, "DiscardCheckOut", ["DiscardCheckOut"]);
		}
	}
	else if(typeof(g_disableCheckoutInEditMode)=="undefined" || !g_disableCheckoutInEditMode)
	{
		strDisplayText=L_Checkout_Text;
		if (currentItemOpenControl=="")
			setDocType();
		var opencontrol="";
		if (ctx.listTemplate !=109)
			opencontrol=currentItemOpenControl+".3";
		var serverFileRedirect=itemTable.getAttribute("SRed");
		if(serverFileRedirect==null || serverFileRedirect=="" || HasRights(0x0, 0x20))
		{
			if (!FV4UI() || ctx.listTemplate==109)
				strAction="CheckoutDocument('"+ctx.HttpRoot+"', '"+url+"', '"+opencontrol+"')";
			else
				strAction="CheckoutSingleItemFromECB(currentCtx, itemTable)";
			strImagePath=ctx.imagesPath+"checkout.gif";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 300);
			menuOption.id="ID_Checkout";
			CUIInfo(menuOption, "CheckOut", ["CheckOut"]);
		}
		if (currentItemModerationStatus==null)
			currentItemModerationStatus=GetAttributeFromItemTable(itemTable, "MS", "MStatus");
		if (ctx.EnableMinorVersions)
		{
			if (currentItemUIString==null)
				currentItemUIString=GetAttributeFromItemTable(itemTable, "UIS", "UIString");
			var minorversion=currentItemUIString%512;
			if ((((currentItemModerationStatus==1) ||
				(currentItemModerationStatus==3)) &&
				ctx.isModerated) ||
				(!ctx.isModerated  && minorversion !=0))
			{
				strDisplayText=L_PublishItem_Text;
				strAction="PublishMajorVersion(event, '"+ctx.HttpRoot+"', 'List="+ctx.listName+"&FileName="+url+"&Publish=true')";
				strImagePath=ctx.imagesPath+"pubmajor.gif";
				menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 320);
				CUIInfo(menuOption, "Publish", ["Publish"]);
				menuOption.id="ID_PublishItem";
			}
			else
			{
				var strMenuOptionId;
				var  bCancelApproval=false;
				if ((!ctx.isModerated) || (currentItemModerationStatus==0))
				{
					strDisplayText=L_UnPublishItem_Text;
					strMenuOptionId="ID_UnPublishItem";
					strImagePath=ctx.imagesPath+"unpub.gif";
				}
				else
				{
					strDisplayText=L_CancelPublish_Text;
					strMenuOptionId="ID_CancelPublish";
					strImagePath=ctx.imagesPath+"unapprv.gif";
					bCancelApproval=true;
				}
				strAction="UnPublish('"+ctx.HttpRoot+"', 'FileName="+url+"&UnPublish=true',"+bCancelApproval+")";
				menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 330);
				if (bCancelApproval)
					CUIInfo(menuOption, "CancelApproval", ["CancelApproval"]);
				else
					CUIInfo(menuOption, "Unpublish", ["Unpublish"]);
				menuOption.id=strMenuOptionId;
			}
		}
	}
}
function AddWorkflowsMenuItem(m, ctx)
{ULSsa6:;
	if (ctx.WorkflowsAssociated && HasRights(0x0, 0x4))
	{
		var strCTID=GetAttributeFromItemTable(itemTable, "CId", "ContentTypeId");
		if (strCTID==null || strCTID.substr(0,8) !="0x010801")
		{
			var strImagePath=ctx.imagesPath+"workflows.gif";
			var itemID;
			var SeriesIdEnd=(""+currentItemID).indexOf(".0.");
			if (SeriesIdEnd > 0)
				itemID=currentItemID.substr(0, SeriesIdEnd);
			else
				itemID=currentItemID;
			var strAction="STSNavigate('"+ctx.HttpRoot+"/_layouts/Workflow.aspx?ID="+itemID+"&List="+ctx.listName;
			strAction=AddSourceToUrl(strAction)+"')";
			var menuOption=CAMOpt(m, L_Workflows_Text, strAction, strImagePath, null, 900);
			CUIInfo(menuOption, "ViewWorkflows", ["ViewWorkflows"]);
			menuOption.id="ID_Workflows";
		}
	}
}
function AddWorkspaceMenuItem(m, ctx)
{ULSsa6:;
	var menuOption;
	var strSourceUrl=GetAttributeFromItemTable(itemTable, "SUrl", "SourceUrl");
	if ( strSourceUrl !=null && strSourceUrl !="" && strSourceUrl !="%20")
	{
		if (HasRights(0x0, 0x21000))
		{
			strAction="STSNavigate('"+ctx.HttpRoot+"/_layouts/publishback.aspx?list="+ctx.listName+"&item="+currentItemID+GetRootFolder(ctx)+"')";
			menuOption=CAMOpt(m, L_PublishBack_Text, strAction, "", null, 1140);
			CUIInfo(menuOption, "PublishBack", ["PublishBack"]);
			menuOption.id="ID_PublishBack";
		}
	}
	else
	{
		if (HasRights(0x0, 0x800000) && HasRights(0x0, 0x21000) && HasRights(0x0, 0x4000000))
		{
			strAction="STSNavigate('"+ctx.HttpRoot+"/_layouts/createws.aspx?list="+ctx.listName+"&item="+currentItemID+GetRootFolder(ctx)+"')";
			menuOption=CAMOpt(m, L_CreateDWS_Text, strAction, "", null, 1140);
			CUIInfo(menuOption, "CreateDocumentWorkspace", ["CreateDocumentWorkspace"]);
			menuOption.id="ID_CreateDWS";
		}
	}
}
function AddVersionsMenuItem(m, ctx, url)
{ULSsa6:;
	if (currentItemID !=null)
	{
	   var strCurrentItemID=currentItemID.toString();
	   if (strCurrentItemID.indexOf(".0.") >=0 )
	   return;
	}
	var fixedItemId=currentItemID;
	if (currentItemIsEventsExcp)
	{
		if (currentItemID.indexOf(".") !=-1)
		    fixedItemId=currentItemID.split(".")[0];
	}
	if (!HasRights(0x0, 0x40))
	  return;
	strDisplayText=L_Versions_Text;
	strAction="NavigateToVersionsAspxV4(event, '"+ctx.HttpRoot+"', 'list="+ctx.listName+"&ID="+fixedItemId+"&FileName="+url+"')";
	strImagePath=ctx.imagesPath+"versions.gif";
	var menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath, null, 800);
	CUIInfo(menuOption, "ViewVersions", ["ViewVersions"]);
	menuOption.id="ID_Versions";
}
function AddWorkOfflineMenuItem(m, ctx, url)
{ULSsa6:;
	var stsData=GetStssyncData("documents", L_WorkOffline_Text, ctx.imagesPath+"tbsprsht.gif", ctx.imagesPath);
	if (stsData)
	{
		strDisplayText=stsData.BtnText;
		strImagePath=stsData.BtnImagePath;
		if (strDisplayText)
		{
			var siteTitle="";
			if (ctx.SiteTitle !=null)
				siteTitle=STSScriptEncode(ctx.SiteTitle);
			strAction="javascript:ExportHailStorm('documents','"+ctx.HttpRoot+"','"+				STSScriptEncode(ctx.listName)+"','"+STSScriptEncode(siteTitle)+				"','"+STSScriptEncode(ctx.ListTitle)+"','"+				STSScriptEncode(ctx.listUrlDir)+"','','"+STSScriptEncode(unescapeProperly(ctx.listUrlDir))+"'";
			strAction+=",'"+STSScriptEncode(unescapeProperly(url))+"','"+currentItemID+"')";
			menuOption=CAMOpt(m, strDisplayText, strAction, strImagePath);
			CUIInfo(menuOption, "ConnectFolderToClient", ["ConnectFolderToClient"]);
			menuOption.id="ID_WorkOffline";
		}
	}
}
function AddVersionMenuItems(m, ctx)
{ULSsa6:;
	if (typeof(AddVersionMenuItemsCore)=="function")
	{
		AddVersionMenuItemsCore(m, ctx);
	}
}
function NavigateToApproveRejectAspx(evt, strUrl)
{ULSsa6:;
	if(FV4UI())
	{
		ShowInPopUI(evt, currentCtx, strUrl);
	}
	else
	{
		STSNavigate(strUrl);
	}
}
function PublishMajorVersion(evt, strHttpRoot, strArgs)
{ULSsa6:;
	var url=strHttpRoot+"/_layouts"+"/Checkin.aspx?"+strArgs;
	url=AddSourceToUrl(url);
	if(FV4UI())
	{
		ShowInPopUI(evt, currentCtx, url);
	}
	else
	{
		SubmitFormPost(url);
	}
}
function _NavigateToSubNewAspx(strHttpRoot, strArgs)
{ULSsa6:;
	var navigateUrl=strHttpRoot+"/_layouts/SubNew.aspx?"+strArgs;
	navigateUrl=AddSourceToUrl(navigateUrl);
	STSNavigate(navigateUrl);
}
function NavigateToSubNewAspxV4(evt, strHttpRoot, strArgs)
{ULSsa6:;
	var url=strHttpRoot+"/_layouts/SubNew.aspx?"+strArgs;
	url=AddSourceToUrl(url);
	if(FV4UI())
	{
		ShowInPopUI(evt, currentCtx, url);
	}
	else
	{
		STSNavigate(url);
	}
}
function NavigateToVersionsAspx(strHttpRoot, strArgs)
{ULSsa6:;
	var navigateUrl=strHttpRoot+"/_layouts/Versions.aspx?"+strArgs;
	navigateUrl=AddSourceToUrl(navigateUrl);
	STSNavigate(navigateUrl);
}
function NavigateToVersionsAspxV4(evt, strHttpRoot, strArgs)
{ULSsa6:;
	var url=strHttpRoot+"/_layouts/Versions.aspx?"+strArgs;
	url=AddSourceToUrl(url);
	if(FV4UI())
	{
		ShowInPopUI(evt, currentCtx, url);
	}
	else
	{
		STSNavigate(url);
	}
}
function NavigateToSendToOtherLocationV4(evt, url)
{ULSsa6:;
	if(FV4UI())
	{
		ShowInPopUI(evt, currentCtx, url);
	}
	else
	{
		STSNavigate(url);
	}
}
var L_UndoCheckoutWarning_Text="If you discard your check out, you will lose all changes made to the document.  Are you sure you want to discard your check out?";
var L_UnPublishWarning_Text=" Are you sure you want to unpublish this version of the document?";
var L_CancleApproval_TEXT=" Are you sure that you want to cancel the approval of this document?";
function UnDoCheckOutwithNotification(strHttpRoot, strUrl)
{ULSsa6:;
	var returnVal=UnDoCheckOut(strHttpRoot, strUrl);
	if (returnVal)
	{
		var noti=L_Notification_DiscardCheckOut;
		addNotification(noti, true);
	}
}
function UnDoCheckOut(strHttpRoot, strUrl)
{ULSsa6:;
	try
	{
		var stsOpen=null;
		var strextension=SzExtension(unescapeProperly(strUrl));
		if (FSupportCheckoutToLocal(strextension) )
		 stsOpen=StsOpenEnsureEx2("SharePoint.OpenDocuments.3");
		if (stsOpen !=null)
		{
			var strDocument=unescapeProperly(strUrl);
			if (strDocument.charAt(0)=="/")
				 strDocument=document.location.protocol+"//"+document.location.host+strDocument;
			var fRet=stsOpen.DiscardLocalCheckout(strDocument);
			if (fRet)
			{
				SetWindowRefreshOnFocus();
				return fRet;
			}
			if (IsSupportedMacBrowser() || IsSupportedFirefoxOnWin())
			{	
				if (!confirm(L_UndoCheckoutWarning_Text))
				   {
						return false;
				   }
			}
			else
			{
				return fRet;
			}
		}
		else
		{
			if (!confirm(L_UndoCheckoutWarning_Text))
			{
				return false;
			}
		}
	}
	catch (e)
	{
	}
	NavigateToCheckinAspx(strHttpRoot, "FileName="+strUrl+"&DiscardCheckout=true");
	return true;
}
function UnPublish(strHttpRoot, strArgs, bCancelApproval)
{ULSsa6:;
	var strAlert=L_UnPublishWarning_Text;
	if (bCancelApproval)
	strAlert=L_CancleApproval_TEXT;
	if (!confirm(strAlert))
		return;
   NavigateToCheckinAspx(strHttpRoot, strArgs)
}
function NavigateToCheckinAspx(strHttpRoot, strArgs)
{ULSsa6:;
	var navigateUrl=strHttpRoot+"/_layouts"+"/Checkin.aspx?"+strArgs;
	navigateUrl=AddSourceToUrl(navigateUrl);
	SubmitFormPost(navigateUrl);
}
function CheckInSingleItemFromECB_Stub(evt, ctx, tab)
{ULSsa6:;
	{ var defd; try { defd=typeof(inplview.CheckInSingleItemFromECB); } catch (e) { defd='undefined'; } if (defd !='undefined') { inplview.CheckInSingleItemFromECB(evt, ctx, tab); } else { var str="inplview.CheckInSingleItemFromECB"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; inplview.CheckInSingleItemFromECB(evt, ctx, tab); }; EnsureScript(rg[0], defd, fnd); } }};
}
function _NavigateToManagePermsPage(strHttpRoot, strListId, strFileRef)
{ULSsa6:;
	NavigateToManagePermsPageEx(strHttpRoot, strListId, strFileRef, false);
}
function NavigateToManagePermsPageEx(strHttpRoot, strListId, strFileRef, isPopUI)
{ULSsa6:;
	var strObjType=",LISTITEM";
	var strUrl=strHttpRoot+		"/_layouts/User.aspx?obj="+strListId+","+strFileRef+strObjType+		"&List="+strListId;
	strUrl=AddSourceToUrl(strUrl);
	if (isPopUI)
	{
		window.frameElement.navigateParent(strUrl);
	}
	else
	{
		STSNavigate(strUrl);
	}
}
function NavigateToSourceItem(evt, url)
{ULSsa6:;
	var match=url.match(/[^\/]*\/\/[^\/]*/g);
	var serverUrl=match[0];
	url=escapeProperly(url);
	var destUrl=serverUrl+"/_layouts/copyutil.aspx?GoToDispForm=1&Use=url&ItemUrl="+url;
	destUrl=AddSourceToUrl(destUrl);
	STSNavigate(destUrl);
}
function setDocType()
{ULSsa6:;
	var strArray=GetAttributeFromItemTable(itemTable, "Icon", "DocIcon");
	strArray=strArray ? strArray.split("|") : [];
	currentItemIcon=strArray[0];
	currentItemAppName=strArray[1];
	currentItemOpenControl=strArray[2];
	currentItemProgId=GetAttributeFromItemTable(itemTable, "Type", "HTMLType");
}
function DeleteListItem()
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	var ciid=currentItemID;
	var fsobjType=currentItemFSObjType;
	var strMessage=L_STSRecycleConfirm_Text;
	if (!ctx.RecycleBinEnabled || ctx.ExternalDataList)
		strMessage=L_STSDelConfirm_Text;
	if (ctx.HasRelatedCascadeLists && ctx.CascadeDeleteWarningMessage !=null)
		strMessage=ctx.CascadeDeleteWarningMessage+strMessage;
	if (confirm(strMessage))
	{
		var noti=L_Notification_Delete;
		var nid=addNotification(noti, true);
		var clvp=ctx.clvp;
		if (ctx.ExternalDataList && clvp !=null)
		{
			clvp.DeleteItemCore(ciid, fsobjType, false);
			clvp.pendingItems=[];
			clvp.cctx.executeQueryAsync(
			function () {ULSsa6:;
				if (typeof(clvp.rgehs) !="undefined")
				{
					if (clvp.rgehs.length==1 &&
						clvp.rgehs[0].get_serverErrorCode()==SP.ClientErrorCodes.redirect)
					{
						GoToPage(clvp.rgehs[0].get_serverErrorValue());
						return;
					}
					removeNotification(nid);
					clvp.ShowErrorDialog(RefreshOnDialogClose);
				}
				else
					RefreshPage(SP.UI.DialogResult.OK);
			},
			function () {ULSsa6:;
				removeNotification(nid);
				if (typeof(clvp.rgehs) !="undefined")
					clvp.ShowErrorDialog();
			});
		}
		else
		{
			var urlToPost=ctx.HttpPath+"&Cmd=Delete&List="+ctx.listName+"&ID="+ciid+"&NextUsing="+GetSource();
			if (null !=currentItemContentTypeId)
				urlToPost+="&ContentTypeId="+currentItemContentTypeId;
			SubmitFormPost(urlToPost);
		}
	}
}
function DeleteDocLibItem(delUrl, isCopy)
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	var ciid=currentItemID;
	var fsobjType=currentItemFSObjType;
	var strConfirm;
	var isDocumentSet=false;
	if (currentItemFSObjType==1)
	{
		if (currentItemContentTypeId !=null)
		{
			delUrl+="&ContentTypeId="+currentItemContentTypeId;
			if (currentItemContentTypeId.substr(0,8).toLowerCase()=="0x0120d5")
			{
				isDocumentSet=true;
			}
		}
		if (isDocumentSet)
		{
			strConfirm=(ctx.RecycleBinEnabled ? L_STSRecycleConfirm2_Text : L_STSDelConfirm2_Text);
		}
		else
		{
			strConfirm=(ctx.RecycleBinEnabled ? L_STSRecycleConfirm1_Text : L_STSDelConfirm1_Text);
		}
	}
	else
	{
		strConfirm=(ctx.RecycleBinEnabled ? L_STSRecycleConfirm_Text : L_STSDelConfirm_Text);
	}
	if (ctx.HasRelatedCascadeLists && ctx.CascadeDeleteWarningMessage !=null)
		strConfirm=ctx.CascadeDeleteWarningMessage+strConfirm;
	if (isCopy && currentItemFSObjType !=1)
		strConfirm=L_NotifyThisIsCopy_Text+strConfirm;
	if (confirm(strConfirm))
	{
		var noti=L_Notification_Delete;
		addNotification(noti, true);
		SubmitFormPost(delUrl, false, true);
	}
}
function EditMenuDefaultForOnclick()
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	if (ctx.isVersions)
	{
		STSNavigate(itemTable.getAttribute("verUrl"));
	}
	else if (ctx.listTemplate==200)
	{
		var currentInstanceID=currentItemID;
		MtgNavigate(currentInstanceID);
	}
	else
	{
		EditListItem();
	}
}
function EditListItem()
{ULSsa6:;
	if (event.srcElement.tagName=="A" ||
		event.srcElement.parentNode.tagName=="A")
		return;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	var strSeperator="&";
	if (ctx.editFormUrl.indexOf("?")==-1)
		strSeperator="?";
	var editFormUrl=ctx.editFormUrl+strSeperator+"ID="+currentItemID;
	editFormUrl=AddSourceToUrl(editFormUrl);
	if (ctx.listBaseType==1)
		editFormUrl=editFormUrl+GetRootFolder(ctx)
	STSNavigate2(event, editFormUrl);
}
function _DoNavigateToTemplateGallery(strSaveLocUrl, strTGUrl)
{ULSsa6:;
	document.cookie="MSOffice_AWS_DefSaveLoc="+strSaveLocUrl;
	STSNavigate(strTGUrl);
}
function Portal_Tasks(cmd)
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	var fileRef=unescapeProperly(currentItemFileUrl);
	var idx1=0, idx2=0;
	idx1=fileRef.lastIndexOf("/")
	idx2=fileRef.lastIndexOf(".")
	if (idx1 < 0 || idx2 < 0 || idx1 > idx2)
		return;
	var fileName=fileRef.substr(idx1+1, idx2-idx1-1);
	var serverUrl="";
	idx1=ctx.HttpRoot.indexOf("://");
	if (idx1 > 0)
	{
		idx2=ctx.HttpRoot.indexOf("/", idx1+3);
		if (idx2 > 0)
			serverUrl=ctx.HttpRoot.substring(0, idx2);
		else
			serverUrl=ctx.HttpRoot;
	}
	var currentItemFileFullUrl="";
	if (currentItemFileUrl.charAt(0)=="/"
		|| currentItemFileUrl.substr(0,3).toLowerCase()=="%2f")
	{
		currentItemFileFullUrl=serverUrl+currentItemFileUrl;
	}
	else
	{
		currentItemFileFullUrl=currentItemFileUrl;
	}
	var strParams="";
	if (false==setElementValue("ListViewURL", currentItemFileFullUrl))
	{
		strParams=strParams+"&ListViewURL="+escapeProperly(currentItemFileFullUrl);
	}
	if (false==setElementValue("ListTitle", fileName))
	{
		strParams=strParams+"&ListTitle="+escapeProperly(fileName);
	}
	if (false==setElementValue("ListDescription", ""))
	{
		strParams=strParams+"&ListDescription=";
	}
	if (false==setElementValue("ReturnUrl", window.location.href))
	{
		strParams=strParams+"&ReturnUrl="+escapeProperly(window.location.href);
	}
	if (ctx.PortalUrl.substr(0, 4) !="http")
	{
		ctx.PortalUrl=serverUrl+ctx.PortalUrl;
	}
	var url=ctx.PortalUrl+"_vti_bin/portalapi.aspx?cmd="+cmd;
	url=url+"&IconUrl="+ctx.imagesPath+currentItemIcon+strParams;
	SubmitFormPost(url);
}
function IsContextSet()
{ULSsa6:;
	if (currentCtx==null)
		return false;
	else if (currentCtx.isExplictLogin)
		return true;
	else if (currentCtx.HttpPath==null || currentItemID==null)
		return false;
	return true;
}
function ChangeContentType(id)
{ULSsa6:;
	var obj=document.getElementById(id);
	var strUrl=window.location.href;
	var idxQuery=strUrl.indexOf("?");
	if (strUrl.indexOf("?") <=0)
	{
		strUrl=strUrl+"?ContentTypeId="+obj.value;
	}
	else if (strUrl.indexOf("&ContentTypeId=") <=0)
	{
		strUrl=strUrl+"&ContentTypeId="+obj.value;
	}
	else
	{
		var pattern=/&ContentTypeId=[^&]*/i;
		strUrl=strUrl.replace(pattern,"&ContentTypeId="+obj.value);
	}
	STSNavigate(strUrl);
}
function _TopHelpButtonClick(strParam)
{ULSsa6:;
	if(typeof(navBarHelpOverrideKey) !="undefined")
	   return HelpWindowKey(navBarHelpOverrideKey);
	if (strParam !=null)
		HelpWindowKey(strParam);
	else
		HelpWindowKey("HelpHome");
}
function HelpWindowHelper(strParam)
{ULSsa6:;
	var queryString;
	if (typeof(strParam)=="undefined")
		{queryString="?Lcid="+L_Language_Text ; }
	else
		{queryString="?Lcid="+L_Language_Text+strParam ; }
	var strHelpUrl;
	if((typeof(ctx)=="undefined") || (ctx==null))
	{
		if (typeof(currentCtx) !='undefined' && currentCtx !=null)
			ctx=currentCtx;
		else if (typeof(ctxFilter) !='undefined' && ctxFilter !=null)
			ctx=ctxFilter;
	}
	if((typeof(ctx)!="undefined")&&(ctx!=null)&&(typeof(ctx.HttpRoot)!="undefined")&&(ctx.HttpRoot!=null))
	{
		var siteurl=ctx.HttpRoot;
		if(siteurl.charAt(siteurl.length-1) !='/')
		{
			siteurl=siteurl+"/";
		}
		strHelpUrl=siteurl+"_layouts/help.aspx";
	}
	if((strHelpUrl==null) &&
		(typeof(_spPageContextInfo)!="undefined")&&
		(_spPageContextInfo!=null)&&
		(typeof(_spPageContextInfo.webServerRelativeUrl)!="undefined")&&
		(_spPageContextInfo.webServerRelativeUrl!=null))
	{
		var siteurl=_spPageContextInfo.webServerRelativeUrl;
		if(siteurl.charAt(siteurl.length-1) !='/')
		{
			siteurl=siteurl+"/";
		}
		strHelpUrl=siteurl+"_layouts/help.aspx";
	}
	if(strHelpUrl==null)
	{
		strHelpUrl="/_layouts/help.aspx";
		queryString=queryString+"&Source="+escapeProperly(window.location.href);
	}
	var wndHelp=window.open(strHelpUrl+queryString, "STSHELP",
		"height=500,location=no,menubar=no,resizable=yes,scrollbars=no,status=yes,toolbar=no,width=475"
		);
	wndHelp.focus();
}
function _HelpWindowKey(strKey)
{ULSsa6:;
	if (strKey !=null)
		HelpWindowHelper("&Key="+strKey+"&ShowNav=true");
	else
		HelpWindowHelper("&Key=HelpHome&ShowNav=true");
}
function _HelpWindowUrl(strUrl)
{ULSsa6:;
	HelpWindowHelper("&Url="+strUrl);
}
function _HelpWindow()
{ULSsa6:;
	HelpWindowKey("HelpHome");
}
var L_EmptySlideShow_Text="No pictures found in the library. Add pictures and try again.";
var L_NotOurView_Text="This operation cannot be completed within current view. Please select another view and try again.";
function EditSelectedImages()
{ULSsa6:;
	if (!IsImgLibJssLoaded())
	{
		alert(L_NotOurView_Text);
		return;
	}
	_EditSelectedImages();
}
function DeleteImages()
{ULSsa6:;
	if (!IsImgLibJssLoaded())
	{
		alert(L_NotOurView_Text);
		return;
	}
	_DeleteImages();
}
function SendImages()
{ULSsa6:;
	if (!IsImgLibJssLoaded())
	{
		alert(L_NotOurView_Text);
		return;
	}
	_SendImages();
}
function DownloadImages()
{ULSsa6:;
	if (!IsImgLibJssLoaded())
	{
		alert(L_NotOurView_Text);
		return;
	}
	_DownloadImages();
}
function MtgToggleTimeZone()
{ULSsa6:;
	var timezoneElem=document.getElementById("TimeZoneSection");
	var timezoneLinkElem=document.getElementById("TimeZoneLink");
	var L_ShowTZ_Text="Show time zone";
	var L_HideTZ_Text="Hide time zone";
	if ( timezoneElem.style.display=="none" )
	{
		timezoneElem.style.display="";
		timezoneLinkElem.innerHTML="&lt;&lt;"
		timezoneLinkElem.title=L_HideTZ_Text;
		SetCookie("MtgTimeZone", "1", "");	
	}
	else
	{
		timezoneElem.style.display="none";
		timezoneLinkElem.innerHTML="&gt;&gt;"
		timezoneLinkElem.title=L_ShowTZ_Text;
		SetCookie("MtgTimeZone", "0", "");		
	}
}
function GetPageUrl(fHomePage)
{ULSsa6:;
	return unescapeProperly(fHomePage ? g_webUrl : g_pageUrl);
}
function MtgNavigate(instanceId)
{ULSsa6:;
	if (instanceId==g_instanceId)
		return;
	var fHomePage=!g_fPageGlobal;
	window.location.href=GetPageUrl(fHomePage)+'?InstanceID='+instanceId+'&'+g_thispagedata;
}
function GoToMtgMove(listUrlDir, instanceId, instanceDateTime, instanceDateTimeISO)
{ULSsa6:;
	window.location.href=listUrlDir+'/movetodt.aspx'
+'?FromInstanceID='+instanceId
+'&FromInstanceDate='+escapeProperly(instanceDateTime)
+'&FromInstanceDateISO='+escapeProperly(instanceDateTimeISO)
+'&Source='+escapeProperly(window.location.href);
}
function MtgKeep(httpPath, listId, instanceId)
{ULSsa6:;
	var L_MtgKeepConfirm_Text="The information for this meeting date does not match the information in your calendar and scheduling program. If you keep this meeting date, it will continue to appear in the Meeting Series list in the workspace.";
	if (confirm(L_MtgKeepConfirm_Text))
		SubmitFormPost( httpPath
+'&Cmd=MtgKeep&List='+escapeProperly(listId)
+'&EditInstanceID='+instanceId
+'&NextUsing='+escapeProperly(window.location.href) );
}
function MtgDelete(httpPath, listId, instanceId)
{ULSsa6:;
	var L_MtgDeleteConfirm_Text="This meeting date and the content associated with it will be deleted from the workspace.";
	if (confirm(L_MtgDeleteConfirm_Text))
	{
		var fHomePage=(instanceId==g_instanceId);
		SubmitFormPost( httpPath
+'&Cmd=MtgMove&List='+escapeProperly(listId)
+'&FromInstanceID='+instanceId+'&ToInstanceID=-3'
+'&NextUsing='+escapeProperly(fHomePage ? GetPageUrl(true) : window.location.href) );
	}
}
function SetCookie(name, value, path)
{ULSsa6:;
	document.cookie=name+"="+value+";path="+path;
}
function SetAsLastTabVisited()
{ULSsa6:;
	if (typeof(g_pageUrl) !="undefined" && typeof(g_webUrl) !="undefined")
		SetCookie("MtgLastTabVisited",
			escapeProperly(unescapeProperly(g_pageUrl)),
			escapeProperlyCore(unescapeProperly(g_webUrl),  true));
}
function MtgRedirect()
{ULSsa6:;
	var strServerRelative=GetCookie("MtgLastTabVisited");
	if (strServerRelative==null)
	{
		if (typeof(g_webUrl) !="undefined")
			strServerRelative=g_webUrl;
		else
			strServerRelative="../../";
	}
	else
		strServerRelative=escapeProperlyCore(strServerRelative, true);
	window.location.href=strServerRelative;
}
function MakeMtgInstanceUrl(strUrl, instanceID)
{ULSsa6:;
	if (instanceID !="undefined" && instanceID !='')
	{
		var iQueryString=strUrl.indexOf('?');
		if (iQueryString==-1 || strUrl.indexOf('InstanceID=', iQueryString)==-1)
			strUrl=strUrl+(iQueryString==-1 ? '?' : '&')+'InstanceID='+instanceID;
	}
	return strUrl;
}
var filterTable=null;
var bIsFilterMenuShown=false;
var bIsFilterDataLoaded=false;
var filterImageCell=null;
var currentFilterMenu=null;
var loadingFilterMenu=null;
var ctxFilter=null;
var bIsFilterKeyPress=false;
var filterStr=null;
var strFieldName="";
var bMenuLoadInProgress=false;
var strFilteredValue=null;
var fnOnFilterMouseOut=null;
var L_NotSortable_Text="This column type cannot be sorted";
var L_NotFilterable_Text="This column type cannot be filtered";
var L_AOnTop_Text="A on Top";
var L_ZOnTop_Text="Z on Top";
var L_SmallestOnTop_Text="Smallest on Top";
var L_LargestOnTop_Text="Largest on Top";
var L_OldestOnTop_Text="Oldest on Top";
var L_NewestOnTop_Text="Newest on Top";
var L_AttachmentsOnTop_Text="Attachments on Top";
var L_BlanksOnTop_Text="Blanks on Top";
var L_Ascending_Text="Ascending";
var L_Descending_Text="Descending";
var L_DontFilterBy_Text="Clear Filter from ^1";
var L_Loading_Text="Loading....";
var L_FilterMode_Text="Show Filter Choices";
var L_OpenMenu_Text="Open Menu";
var L_FilterThrottled_Text="Cannot show the value of the filter. The field may not be filterable, or the number of items returned exceeds the list view threshold enforced by the administrator.";
function resetFilterMenuState()
{ULSsa6:;
	if (bMenuLoadInProgress)
		return;
	bIsFilterMenuShown=false;
	bIsFilterDataLoaded=false;
	filterTable=null;
	filterImageCell=null;
	currentFilterMenu=null;
	loadingFilterMenu=null;
	ctxFilter=null;
	bIsFilterKeyPress=false;
	if (fnOnFilterMouseOut !=null)
		fnOnFilterMouseOut();
	fnOnFilterMouseOut=null;
}
function setupFilterMenuContext(ctx)
{ULSsa6:;
	ctxFilter=ctx;
}
function IsFilterMenuOn()
{ULSsa6:;
	if (!bIsFilterMenuShown)
		return false;
	var bIsOpen=false;
	bIsOpen=MenuHtc_isOpen(currentFilterMenu) || MenuHtc_isOpen(loadingFilterMenu);
	if (!bIsOpen)
		bIsFilterMenuShown=false;
	return bIsOpen;
}
function IsFilterMenuEnabled()
{ULSsa6:;
	return true;
}
function OnMouseOverFilterDeferCall(elm)
{ULSsa6:;
	if (!IsFilterMenuEnabled())
		return false;
	if (IsFilterMenuOn() || bMenuLoadInProgress)
	{
		return false;
	}
	if (window.location.href.search("[?&]Filter=1") !=-1)
		return false;
	if (elm.FilterDisable=="TRUE")
		return false;
	if (IsFieldNotFilterable(elm) && IsFieldNotSortable(elm))
		return false;
	if (filterTable==elm)
		return;
	if (filterTable !=null)
		OnMouseOutFilter();
	filterTable=elm;
	var isTable=filterTable.tagName=="TABLE";
	var createCtx=new Function("setupFilterMenuContext(ctx"+filterTable.getAttribute('CtxNum')+");");
	createCtx();
	if (isTable)
	{
		filterTable.className="ms-selectedtitle";
		filterTable.onclick=CreateFilterMenu;
		filterTable.oncontextmenu=CreateFilterMenu;
		filterTable.onmouseout=OnMouseOutFilter;
	}
	else
	{
		var par=filterTable.parentNode;
		par.onclick=CreateFilterMenu;
		par.oncontextmenu=CreateFilterMenu;
		par.onmouseout=OnMouseOutFilter;
		CreateCtxImg(par, OnMouseOutFilter);
	}
	if (isTable)
	{
		var titleRow=filterTable.childNodes[0].childNodes[0];
		filterImageCell=titleRow.childNodes[titleRow.childNodes.length - 1];
		var filterArrow=filterImageCell.childNodes[0];
		filterArrow.src=ctxFilter.imagesPath+"menudark.gif";
		filterArrow.alt=L_OpenMenu_Text;
		filterArrow.style.visibility="visible";
		if (IsElementRtl(filterTable))
		{
			filterImageCell.style.right=null;
			filterImageCell.style.left="1px";
		}
		else
		{
			filterImageCell.style.left=null;
			filterImageCell.style.right="1px";
		}
		filterImageCell.className="ms-menuimagecell";
	}
	return true;
}
function OnMouseOutFilter(evt)
{ULSsa6:;
	if (!IsFilterMenuOn() && filterTable !=null && !bMenuLoadInProgress)
	{
		var isTable=filterTable.tagName=="TABLE";
		var par=filterTable.parentNode;
		if (isTable || par==null)
		{
			filterTable.className="ms-unselectedtitle";
			filterTable.onclick="";
			filterTable.oncontextmenu="";
			filterTable.onmouseout="";
		}
		else
		{
			if (evt==null)
				evt=window.event;
			if (evt !=null)
			{
				var toElem=evt.toElement !=null ? evt.toElement : evt.relatedTarget;
				if ((par !=null) && (toElem !=null) && IsContained(toElem, par))
					return;
			}
			par.onclick="";
			par.oncontextmenu="";
			par.onmouseout="";
			RemoveCtxImg(par)
		}
		if (isTable && filterImageCell !=null && filterImageCell.childNodes.length > 0)
		{
			filterImageCell.childNodes[0].style.visibility="hidden";
			filterImageCell.className="";
		}
		resetFilterMenuState();
	}
}
function _OnFocusFilter(elm)
{ULSsa6:;
	if (window.location.href.search("[?&]Filter=1") !=-1)
		return false;
	if (!IsFilterMenuEnabled())
		return false;
	elm.onfocusout=OnMouseOutFilter;
	elm.onkeydown=PopFilterMenu;
	var filterString=elm.getAttribute('FilterString');
	if (filterString !=null)
		filterStr=filterString;
	var elmTmp=FindSTSMenuTable(elm, "CTXNum");
	if (elmTmp==null)
		return false;
	OnMouseOverFilter(elmTmp);
	return false;
}
function PopFilterMenu(e)
{ULSsa6:;
	if (!IsFilterMenuEnabled())
		return true;
	if (e==null)
		e=window.event;
	var nKeyCode;
	if (browseris.nav6up)
		nKeyCode=e.which;
	else
		nKeyCode=e.keyCode;
	if (!IsFilterMenuOn() && ((e.shiftKey && nKeyCode==13) || (e.altKey && nKeyCode==40)))
	{
		var headerlink=e.srcElement ? e.srcElement : e.target;
		var headerdiv=FindSTSMenuTable(headerlink, "CTXNum");
		if (headerdiv==null)
			return false;
		OnMouseOverFilterDeferCall(headerdiv);
		CreateFilterMenu(e);
		return false;
	}
	else
		return true;
}
function CreateFilterMenu(e)
{ULSsa6:;
	if (filterTable==null || (filterTable.tagName=="TABLE" && filterImageCell==null))
		return true;
	var headerCell=filterTable.tagName=="DIV" ? filterTable.parentNode : filterTable;
	var div=FindCtxImg(headerCell);
	if ((div !=null) && (div.shown==false))
		ShowCtxImg(div, true, headerCell);	
	if (e==null)
		e=window.event;
	bIsFilterMenuShown=true;
	window.document.body.onclick="";
	currentFilterMenu=CMenu("filter_menu");
	loadingFilterMenu=CMenu("filter_menu_loading");
	currentFilterMenu.setAttribute("CompactMode", "true");
	addSortMenuItems(currentFilterMenu, loadingFilterMenu);
	if (filterStr==null)
		addFilterMenuItems(currentFilterMenu, loadingFilterMenu);
	else
		addAdHocFilterMenuItems(currentFilterMenu, loadingFilterMenu);
	e.cancelBubble=true;
	return false;
}
function GetUrlWithNoSortParameters(strSortFields)
{ULSsa6:;
	var url=window.location.href;
	var curl=new CUrl(url);
	curl.hash="";
	url=curl.ToString();
	var strT;
	var ichStart=0;
	var ichEqual;
	var ichAmp;
	do
	{
		ichEqual=strSortFields.indexOf("=", ichStart);
		if (ichEqual==-1)
			return url;
		strT=strSortFields.substring(ichStart, ichEqual);
		if (strT !="");
			url=RemoveQueryParameterFromUrl(url, strT);
		if (typeof(strT)=="string" &&
			strT.length > "FilterField".length &&
			strT.substring(0,"FilterField".length)=="FilterField")
		{
			var filterFieldNumString=strT.substring("FilterField".length);
			url=RemoveQueryParameterFromUrl(url, "FilterValue"+filterFieldNumString);
			url=RemoveQueryParameterFromUrl(url, "FilterLookupId"+filterFieldNumString);
			url=RemoveQueryParameterFromUrl(url, "FilterOp"+filterFieldNumString);
			url=RemoveQueryParameterFromUrl(url, "FilterData"+filterFieldNumString);
		}
		ichAmp=strSortFields.indexOf("&", ichEqual+1);
		if (ichAmp==-1)
			return url;
		ichStart=ichAmp+1;
	} while (strT !="");
	return url;
}
function IsFieldNotSortable(elm)
{ULSsa6:;
	if (elm.getAttribute('Sortable')=="FALSE" || elm.getAttribute('SortDisable')=="TRUE" ||
		elm.getAttribute('FieldType')=="MultiChoice")
	{
		return true;
	}
	return false;
}
function addSortMenuItems(menu, menuLoading)
{ULSsa6:;
	if (IsFieldNotSortable(filterTable))
	{
		CAMOptFilter(menu, menuLoading, L_NotSortable_Text, "", "", false, "fmi_ns");
		CAMSep(menu);
		CAMSep(menuLoading);
		return;
	}
	var strSortAsc="";
	var strSortDesc="";
	var strFieldType="";
	var strImageAZ="/_layouts/"+L_Language_Text+"/images/SORTAZLang.gif";
	var strImageZA="/_layouts/"+L_Language_Text+"/images/SORTZALang.gif";
	if (filterStr==null)
	{
		var str=filterTable.getAttribute('SortFields');
		var curl=new CUrl(str);
		if (curl.query.length > 0)
			str=curl.query.substr(1);
		var ichSort=str.indexOf("&SortDir");
		if (ichSort==-1)
		{
			CAMOptFilter(menu, menuLoading, L_NotSortable_Text, "", "", false, "fmi_ns");
			CAMSep(menu);
			CAMSep(menuLoading);
			return;
		}
		var ichSortMac=str.indexOf("&", ichSort+1);
		var url=GetUrlWithNoSortParameters(str);
		url=RemovePagingArgs(url);
		curl=new CUrl(url);
		var strQ=curl.query;
		if (strQ.length > 1)
			strQ+='&';
		else if (strQ.length==0)
			strQ+='?';
		var strQSav=strQ;
		if (ichSortMac < 0)
			ichSortMac=str.length;
		strQ+=str.substr(0, ichSort)+"&SortDir=Asc"+str.substr(ichSortMac);
		curl.query=strQ;
		strSortAsc="HandleFilter(event, '"+STSScriptEncode(curl.ToString())+"');";
		strQ=strQSav;
		strQ+=str.substr(0, ichSort)+"&SortDir=Desc"+str.substr(ichSortMac);
		curl.query=strQ;
		strSortDesc="HandleFilter(event, '"+STSScriptEncode(curl.ToString())+"');";
		if (strSortAsc.indexOf('?') >=0)
			if (strSortAsc.substr(strSortAsc.indexOf('?')+1).indexOf('?') >=0)
		var strFieldType=filterTable.getAttribute('FieldType');
		strFieldName=filterTable.getAttribute('Name');
	}
	else
	{
		var separator=' ';
		var index=filterStr.lastIndexOf(separator);
		strFieldType=filterStr.substring(index+1);
		if (strFieldType.substring(0, 2)=="x:")
			strFieldType=strFieldType.substring(2);
		var curStr=filterStr.substring(0, index);
		index=curStr.lastIndexOf(separator);
		strFieldName=curStr.substring(index+1);
		if(strFieldName.substring(0, 1)=='@')
			strFieldName=strFieldName.substring(1);
		curStr=filterStr.substring(0, index);
		index=curStr.lastIndexOf(separator);
		if (index > 0)
		{
			strFieldName=curStr.substring(0, index);
		}
		var isTable=filterTable.tagName=="TABLE";		
		var filterATag=null;
		if (isTable)
		{
			var titleRow=filterTable.childNodes[0].childNodes[0];
			var filterATag=titleRow.childNodes[0].childNodes[0];
			if (filterATag.tagName=="TABLE")
				filterATag=filterATag.childNodes[0].childNodes[0].childNodes[1].childNodes[0];
		}
		else
		{
			filterATag=filterTable.firstChild;		
		}
		if (filterATag.tagName=="DIV")
			filterATag=filterATag.childNodes[0];
		var strSort=filterATag.href;
		strSort=strSort.replace(/%20/g, " ");
		if (strSort.indexOf("'ascending'") > 0)
		{
			strSortAsc=strSort;
			strSortDesc=strSort.replace("'ascending'", "'descending'");
		}
		else
		{
			strSortDesc=strSort;
			strSortAsc=strSort.replace("'descending'", "'ascending'");
		}
	}
	strFieldType=strFieldType.toLowerCase();
	if (strFieldType=="dateTime")
	{
		CAMOptFilter(menu, menuLoading, L_OldestOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
		CAMOptFilter(menu, menuLoading, L_NewestOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
	}
	else if (strFieldType=="integer" || strFieldType=="number" || strFieldType=="currency")
	{
		CAMOptFilter(menu, menuLoading, L_SmallestOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
		CAMOptFilter(menu, menuLoading, L_LargestOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
	}
	else if (strFieldType=="text" || strFieldType=="user" || strFieldType=="string")
	{
		CAMOptFilter(menu, menuLoading, L_AOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
		CAMOptFilter(menu, menuLoading, L_ZOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
	}
	else if (strFieldType=="calculated")
	{
		var strResultType=filterTable.getAttribute('ResultType');
		if (strResultType=="Number" || strResultType=="Currency")
		{
			CAMOptFilter(menu, menuLoading, L_SmallestOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
			CAMOptFilter(menu, menuLoading, L_LargestOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
		}
		else if (strResultType=="dateTime")
		{
			CAMOptFilter(menu, menuLoading, L_OldestOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
			CAMOptFilter(menu, menuLoading, L_NewestOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
		}
		else if (strResultType=="boolean")
		{
			CAMOptFilter(menu, menuLoading, L_Ascending_Text, strSortAsc, strImageAZ, true, "fmi_asc");
			CAMOptFilter(menu, menuLoading, L_Descending_Text, strSortDesc, strImageZA, true, "fmi_desc");
		}
		else
		{
			CAMOptFilter(menu, menuLoading, L_AOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
			CAMOptFilter(menu, menuLoading, L_ZOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
		}
	}
	else if (strFieldType=="attachments")
	{
		CAMOptFilter(menu, menuLoading, L_BlanksOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
		CAMOptFilter(menu, menuLoading, L_AttachmentsOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
	}
	else if (strFieldType=="lookup")
	{
		var curFieldName=filterTable.getAttribute('Name');
		if (curFieldName=="Last_x0020_Modified" || curFieldName=="Created_x0020_Date")
		{
			CAMOptFilter(menu, menuLoading, L_OldestOnTop_Text, strSortAsc, strImageAZ, true, "fmi_asc");
			CAMOptFilter(menu, menuLoading, L_NewestOnTop_Text, strSortDesc, strImageZA, true, "fmi_desc");
		}
		else
		{
			CAMOptFilter(menu, menuLoading, L_Ascending_Text, strSortAsc, strImageAZ, true, "fmi_asc");
			CAMOptFilter(menu, menuLoading, L_Descending_Text, strSortDesc, strImageZA, true, "fmi_desc");
		}
	}
	else
	{
		CAMOptFilter(menu, menuLoading, L_Ascending_Text, strSortAsc, strImageAZ, true, "fmi_asc");
		CAMOptFilter(menu, menuLoading, L_Descending_Text, strSortDesc, strImageZA, true, "fmi_desc");
	}
	CAMSep(menu);
	CAMSep(menuLoading);
}
function CAMOptFilter(menu, menuLoading, wzText, wzAct, wzImage, bEnabled, strId)
{ULSsa6:;
	var mi;
	mi=CAMOpt(menu, wzText, wzAct, wzImage);
	mi.id=strId;
	if (!bEnabled)
		mi.setAttribute("enabled", "false");
	mi=CAMOpt(menuLoading, wzText, wzAct, wzImage);
	mi.id=strId+"_p";
	if (!bEnabled)
		mi.setAttribute("enabled", "false");
}
function ShowFilterLoadingMenu()
{ULSsa6:;
	if (!bIsFilterDataLoaded && filterTable !=null)
		FilterOMenu(loadingFilterMenu, filterTable);
}
function getFilterQueryParam()
{ULSsa6:;
	var iframe=document.getElementById("FilterIframe"+filterTable.getAttribute('CtxNum'));
	if (iframe==null)
		return;
	var strDocUrl=iframe.getAttribute('FilterLink');
	var strFilterField=escapeProperly(filterTable.getAttribute('Name'));
	var strFilterQuery="";
	var i=0;
	var arrayField;
	do
	{
		i++;
		arrayField=strDocUrl.match("FilterField"+i+"=[^&]*"+			"&FilterValue"+i+"=[^&]*");
		if (arrayField !=null)
			strFilterQuery=strFilterQuery+"&"+arrayField;
	} while (arrayField);
	return strFilterQuery;
}
function IsFieldNotFilterable(elm)
{ULSsa6:;
	if (elm.getAttribute('Filterable')=="FALSE"  || elm.getAttribute('FilterDisable')=="TRUE" ||
		elm.getAttribute('FieldType ')=="Note"  || elm.getAttribute('FieldType ')=="URL")
	{
		return true;
	}
	return false;
}
function addFilteringDisabledMenuItem(menu)
{ULSsa6:;
	var strMessage=filterTable.getAttribute('FilterDisableMessage');
	if (strMessage==null || strMessage.length==0)
		strMessage=L_NotFilterable_Text;
	var mi=CAMOpt(menu, strMessage, "");
	mi.setAttribute("enabled", "false");
	FilterOMenu(menu, filterTable);
	menu._onDestroy=OnMouseOutFilter;
}
function addFilterMenuItems(menu, menuLoading)
{ULSsa6:;
	if (IsFieldNotFilterable(filterTable))
	{
		addFilteringDisabledMenuItem(menu);
		return;
	}
	var iframe=document.getElementById("FilterIframe"+filterTable.getAttribute('CtxNum'));
	if (iframe==null)
		return;
	var strDocUrl=iframe.getAttribute('FilterLink');
	if (!strDocUrl || strDocUrl=="")
	{
		strDocUrl=CanonicalizeUrlEncodingCase(window.location.href);
	}
	var strFilterField=escapeProperly(filterTable.getAttribute('Name'));
	strFilteredValue=null;
	var strFilterQuery="";
	var filterNo=0;
	var arrayField;
	var arrayValue;
	do
	{
		filterNo++;
		arrayField=strDocUrl.match("FilterField"+filterNo+"=[^&#]*");
		arrayValue=strDocUrl.match("&FilterValue"+filterNo+"=[^&#]*");
		if (arrayField !=null && arrayValue !=null)
		{
			if (strFilteredValue==null)
				strFilteredValue=getFilterValueFromUrl(arrayField.toString()+arrayValue.toString(), strFilterField);
			strFilterQuery=strFilterQuery+"&"+arrayField+arrayValue;
			var arrayOp=strDocUrl.match("&FilterOp"+filterNo+"=[^&#]*");
			if(arrayOp !=null)
				strFilterQuery=strFilterQuery+arrayOp;
			var arrayLookupId=strDocUrl.match("&FilterLookupId"+filterNo+"=[^&#]*");
			if(arrayLookupId !=null)
				strFilterQuery=strFilterQuery+arrayLookupId;
			var arrayData=strDocUrl.match("&FilterData"+filterNo+"=[^&#]*");
			if(arrayData !=null)
				strFilterQuery=strFilterQuery+arrayData;
			if (arrayLookupId !=null && arrayData==null && strFilteredValue !=null)
			{
				addFilteringDisabledMenuItem(menu);
				return;
			}
		}
	} while (arrayField);
	var bFiltered=(strFilteredValue !=null);
	strDisplayText=StBuildParam(L_DontFilterBy_Text, filterTable.getAttribute('DisplayName'));
	var strFilterUrl="javascript:HandleFilter(event, '"+		STSScriptEncode(FilterFieldV3(ctxFilter.view, strFilterField, "", 0, true))+"')";
	var strImageUrl;
	if (bFiltered)
		strImageUrl=ctxFilter.imagesPath+"FILTEROFF.gif";
	else
		strImageUrl=ctxFilter.imagesPath+"FILTEROFFDISABLED.gif";
	CAMOptFilter(menu, menuLoading, strDisplayText, strFilterUrl, strImageUrl, bFiltered, "fmi_clr");
	var mi=CAMOpt(menuLoading, L_Loading_Text, "");
	mi.setAttribute("enabled", "false");
	setTimeout("ShowFilterLoadingMenu()", 500);
	menuLoading._onDestroy=OnMouseOutFilter;
	arrayField=strDocUrl.match("MembershipGroupId=[^&]*");
	if (arrayField !=null)
	{
		strFilterQuery=strFilterQuery+"&"+arrayField;
	}
	arrayField=strDocUrl.match("InstanceID=[^&]*");
	if (arrayField !=null)
	{
		strFilterQuery=strFilterQuery+"&"+arrayField;
	}
	if (strFilterQuery !=null && strFilterQuery.length > 0)
	{
		if (ctxFilter.overrideFilterQstring !=null && ctxFilter.overrideFilterQstring.length >0)
		{
			strFilterQuery="&"+ReconcileQstringFilters(strFilterQuery.substring(1),
														   ctxFilter.overrideFilterQstring);
		}
	}
	else
	{
		if (ctxFilter.overrideFilterQstring !=null && ctxFilter.overrideFilterQstring.length >0)
		{
			strFilterQuery="&"+ctxFilter.overrideFilterQstring;
		}
	}
	var strRootFolder="";
	if (ctxFilter !=null && ctxFilter.clvp !=null && ctxFilter.clvp.rootFolder !=null && ctxFilter.clvp.rootFolder.length > 0)
	{
		strRootFolder="&RootFolder="+escapeProperlyCore(ctxFilter.clvp.rootFolder, true);
	}
	else
	{
		arrayField=strDocUrl.match("RootFolder=[^&]*");
		if (arrayField !=null)
			strRootFolder="&"+arrayField;
	}
	var strOverrideScope="";
	arrayField=strFilterQuery.match("OverrideScope=[^&]*");
	if (ctxFilter !=null && typeof(ctxFilter.overrideScope) !="undefined" && arrayField==null)
	{
		strOverrideScope="&OverrideScope="+escapeProperlyCore(ctxFilter.overrideScope);
	}
	if (browseris.safari)
	{
		iframe.src="/_layouts/blank.htm";
		iframe.style.offsetLeft="-550px";
		iframe.style.offsetTop="-550px";
		iframe.style.display="block";
	}
	iframe.src=ctxFilter.HttpRoot+"/_layouts/filter.aspx?ListId="+ctxFilter.listName+		strRootFolder+		strOverrideScope+		"&FieldInternalName="+strFilterField+		"&ViewId="+ctxFilter.view+"&FilterOnly=1&Filter=1"+strFilterQuery;
	bMenuLoadInProgress=true;
}
function getFilterValueFromUrl(strUrl, strFilterField)
{ULSsa6:;
	var ichStart, ichEnd;
	var strFilterFieldUrl;
	ichStart=strUrl.indexOf("=");
	if (ichStart==-1)
		return;
	ichEnd=strUrl.indexOf("&");
	if (ichEnd==-1)
		return;
	if (ichEnd < ichStart)
		return;
	strUrl=CanonicalizeUrlEncodingCase(strUrl);
	strFilterFieldUrl=strUrl.substring(ichStart+1, ichEnd);
	if (strFilterFieldUrl==strFilterField)
	{
		var strUnescaped;
		ichStart=strUrl.indexOf("=", ichEnd+1);
		if (ichStart==-1)
			return;
		strUnescaped=strUrl.substr(ichStart+1);
		strUnescaped=unescapeProperly(strUnescaped);
		return strUnescaped;
	}
	return null;
}
function _OnIframeLoad()
{ULSsa6:;
	bMenuLoadInProgress=false;
	if (filterTable !=null && filterTable.getAttribute('Name') !=null)
	{
		var iframe=null;
		iframe=document.getElementById("FilterIframe"+filterTable.getAttribute('CtxNum'));
		if (iframe !=null)
		{
			var iframeDoc=null;
			var strFieldName=filterTable.getAttribute('Name');
			if (iframe.contentDocument)
				iframeDoc=iframe.contentDocument;
			else if (iframe.contentWindow && iframe.contentWindow.document)
				iframeDoc=iframe.contentWindow.document;
			else if (iframe.document)
				iframeDoc=iframe.document;
			if (iframeDoc !=null)
			{
				var customFilterTable=iframeDoc.getElementById("diidFilterCustomTable");
				if (customFilterTable !=null &&
					((iframeDoc.parentWindow && iframeDoc.parentWindow.CustomPopulateFilterMenu !=null) ||
					(iframeDoc.defaultView && iframeDoc.defaultView.CustomPopulateFilterMenu !=null)))
				{
				   if (iframeDoc.parentWindow)
					{
					   iframeDoc.parentWindow.CustomPopulateFilterMenu(currentFilterMenu, customFilterTable, "FilterIframe"+filterTable.getAttribute('CtxNum'), ctxFilter.view, strFieldName);
					}
					else
					{
						iframeDoc.defaultView.CustomPopulateFilterMenu(currentFilterMenu, customFilterTable, "FilterIframe"+filterTable.getAttribute('CtxNum'), ctxFilter.view, strFieldName);
					}
				}
				else
				{
					var select=iframeDoc.getElementById("diidFilter"+strFieldName);
					strFieldName=escapeProperly(strFieldName);
					if (select !=null)
					{
						var c=select.childNodes.length;
						if (c > 500)
						{
							addFilterOptionMenuItem();
						}
						else
						{
							var rgChoices=select.childNodes;
							for (var i=1; i < c; i++)
							{
								var strMenuText;
								if (rgChoices[i].innerText)
								   strMenuText=rgChoices[i].innerText;
								else if (rgChoices[i].textContent)
									strMenuText=rgChoices[i].textContent;
								else
									strMenuText=rgChoices[i].innerHTML;
								var strFilterUrl="javascript:HandleFilter(event, '"+									STSScriptEncode(FilterFieldV3(ctxFilter.view, strFieldName, rgChoices[i].value, i, true))+"')";
								var mi=CAMOpt(currentFilterMenu, strMenuText, strFilterUrl);
								if (strFilteredValue !=null && strFilteredValue==rgChoices[i].value)
									mi.setAttribute("checked", "true");
							   }
						}
					}
					else
					{
						alert(L_FilterThrottled_Text);
						return;
					}
				}
				bIsFilterDataLoaded=true;
				if (loadingFilterMenu !=null)
					loadingFilterMenu._onDestroy=null;
				if (currentFilterMenu !=null)
				{
					currentFilterMenu._onDestroy=OnMouseOutFilter;
					FilterOMenu(currentFilterMenu, filterTable);
				}
			}
		}
	}
}
function addFilterOptionMenuItem()
{ULSsa6:;
	var strUrl=window.location.href;
	strUrl=StURLSetVar2(strUrl, "Filter", "1");
	strUrl=StURLSetVar2(strUrl, "View", ctxFilter.view);
	strUrl="javascript:SubmitFormPost('"+strUrl+"')";
	CAMOpt(currentFilterMenu, L_FilterMode_Text, strUrl);
}
function OnMouseOverAdHocFilterDeferCall(elm, fieldStr)
{ULSsa6:;
	filterStr=fieldStr;
	if (IsFilterMenuOn())
		return false;
	if (filterTable !=null)
		OnMouseOutFilter();
	filterTable=elm;
	var isTable=filterTable.tagName=="TABLE";
	if (isTable)
	{
		filterTable.className="ms-selectedtitle";
		filterTable.onclick=CreateFilterMenu;
		filterTable.oncontextmenu=CreateFilterMenu;
		filterTable.onmouseout=OnMouseOutFilter;
	}
	else
	{
		var par=filterTable.parentNode;
		par.onclick=CreateFilterMenu;
		par.oncontextmenu=CreateFilterMenu;
		par.onmouseout=OnMouseOutFilter;
		CreateCtxImg(par, OnMouseOutFilter);
	}
	if (isTable)
	{
		var titleRow=filterTable.childNodes[0].childNodes[0];
		filterImageCell=titleRow.childNodes[titleRow.childNodes.length - 1];
		var filterArrow=filterImageCell.childNodes[0];
		filterArrow.src="/_layouts/images/menudark.gif";
		filterArrow.alt=L_OpenMenu_Text;
		filterArrow.style.visibility="visible";
		if (IsElementRtl(filterTable))
		{
			filterImageCell.style.right=null;
			filterImageCell.style.left="1px";
		}
		else
		{
			filterImageCell.style.left=null;
			filterImageCell.style.right="1px";
		}
		filterImageCell.className="ms-menuimagecell";
	}
	return true;
}
function addAdHocFilterMenuItems(menu, menuLoading)
{ULSsa6:;
	if (IsFieldNotFilterable(filterTable))
	{
		addFilteringDisabledMenuItem(menu);
		return;
	}
	var mi=CAMOpt(menuLoading, L_Loading_Text, "");
	mi.setAttribute("enabled", "false");
	FilterOMenu(menuLoading, filterTable);	
	menuLoading._onDestroy=OnMouseOutFilter;
	DoCallBack("__filter={"+filterStr+"}");
	filterStr=null;
}
function UpdateFilterCallback(filterHTML, foo)
{ULSsa6:;
	var select="</OPTION>";
	var i=-1;
	i=filterHTML.indexOf(select, i+1);
	var j=filterHTML.lastIndexOf('>', i);
	var strDisplayText=StBuildParam(L_DontFilterBy_Text, strFieldName);
	var strImageUrl;
	var strFilterUrl="";
	if (j < i - 1)
	{
		var index=filterHTML.lastIndexOf('\"', i);
		if (index > 0)
		{
			var index2=filterHTML.lastIndexOf('\"', index - 1);
			if (index2 > 0)
			{
				strFilterUrl=filterHTML.substring(index2+1, index);
			}
		}
	}
	if (j==i - 1)
		strImageUrl="/_layouts/images/FILTEROFFDISABLED.gif";
	else
		strImageUrl="/_layouts/images/FILTEROFF.gif";
	if (i > 0)
	{
	    var mi=CAMOpt(currentFilterMenu, strDisplayText, strFilterUrl, strImageUrl);
		mi.setAttribute("enabled", j==i - 1 ? "false" : "true");
		var index=i;
		var optionStart="<OPTION href=\"";
		i=filterHTML.indexOf(select, i+8);
		while ( i > 0)
		{
			j=filterHTML.indexOf(optionStart, index+8);
			j=filterHTML.indexOf('\"', j+20);
			if (j > 0 && j < i)
			{
				var tagEndIndex=filterHTML.indexOf('>', j);
				var strMenuText=filterHTML.substring(tagEndIndex+1, i);
				var strFilterUrl='';
				index=filterHTML.lastIndexOf('\"', j);
				if (index > 0)
				{
					var index2=filterHTML.lastIndexOf('\"', index - 1);
					if (index2 > 0)
					{
						strFilterUrl=filterHTML.substring(index2+1, index);
						strFilterUrl=strFilterUrl.replace(/&amp;/g, "&");
					}
				}
				if (strMenuText.length > 40)
					strMenuText=strMenuText.substring(0, 40)+"...";
				if (strMenuText.length > 0)
				{
					var mi=CAMOpt(currentFilterMenu, strMenuText, strFilterUrl);
					if (tagEndIndex > j+1)
						mi.setAttribute("checked", "true");
				}
			}
			index=i;
			i=filterHTML.indexOf(select, i+8);
		}
	}
	else
	{
		var mi=CAMOpt(currentFilterMenu, L_NotFilterable_Text, "");
		mi.setAttribute("enabled", "false");
		FilterOMenu(currentFilterMenu, filterTable);
		return;
	}
	loadingFilterMenu._onDestroy=null;
	FilterOMenu(currentFilterMenu, filterTable);
	currentFilterMenu._onDestroy=OnMouseOutFilter;
}
function FilterOMenu(menu, container)
{ULSsa6:;
	if (container==null)
		return;
	var anchor=container.tagName=="DIV" ? container.parentNode : container;
	OMenu(menu, anchor, null, null, -1);
}
function _OnClickFilter(obj, e)
{ULSsa6:;
	if (FV4UI())
	{
		if (browseris.ie)
		{
			e.cancelBubble=true;
			e.returnValue=false;
		}
		else
		{
			e.stopPropagation();
		}
		{ var defd; try { defd=typeof(inplview.OnClickFilterV4); } catch (e) { defd='undefined'; } if (defd !='undefined') { inplview.OnClickFilterV4(obj); } else { var str="inplview.OnClickFilterV4"; var rg=str.split('.'); if (rg.length > 1) { var fnd=function () {ULSsa6:; inplview.OnClickFilterV4(obj); }; EnsureScript(rg[0], defd, fnd); } }};
		return false;
	}
	var o=FindSTSMenuTable(obj, "CTXNum");
	if (o !=null && o.getAttribute("SortFields") !=null)
	{
		var strSortFields=o.getAttribute("SortFields");
		var url=GetUrlWithNoSortParameters(strSortFields);
		url=RemovePagingArgs(url);
		if (url.indexOf("?") < 0)
			url+="?";
		else
			url+="&";
		SubmitFormPost(url+strSortFields);
	}
	if (!bIsFileDialogView)
		e.cancelBubble=true;
	return false;
}
function ToggleSelectionAllUsers(viewCounter)
{ULSsa6:;
	var chkToggle=document.getElementById("spToggleUserSelectionCheckBox_"+viewCounter.toString());
	if (chkToggle !=null)
	{
		var name="spUserSelectionCheckBox_"+viewCounter.toString();
		var users=document.getElementsByName(name);
		chkToggle.checked=!chkToggle.checked;
		for (var i=0; i < users.length; i++)
		{
			var chkBox=users[i];
			chkBox.checked=chkToggle.checked;
		}
		var imageId="cbxUserSelectAll"+viewCounter.toString();
		var img=document.getElementById(imageId);
		if (img !=null)
		{
			if (chkToggle.checked)
				img.src='/_layouts/images/checkall.gif';
			else
				img.src='/_layouts/images/unchecka.gif';
		}
	}
}
function _UserSelectionOnClick(chk, viewCounter)
{ULSsa6:;
	var imageId="cbxUserSelectAll"+viewCounter.toString();
	var img=document.getElementById(imageId);
	var chkToggle=document.getElementById("spToggleUserSelectionCheckBox_"+viewCounter.toString());
	if (!chk.checked)
	{
		if (chkToggle !=null)
		{
			chkToggle.checked=false;
		}
		if (img !=null)
		{
			img.src='/_layouts/images/unchecka.gif';
		}
	}
	else
	{
		var name="spUserSelectionCheckBox_"+viewCounter.toString();
		var users=document.getElementsByName(name);
		var bAllChecked=true;
		for (var i=0; i < users.length; i++)
		{
			var chkBox=users[i];
			if (!chkBox.checked)
			{
				bAllChecked=false;
				break;
			}
		}
		if (bAllChecked)
		{
			if (img)
				img.src='/_layouts/images/checkall.gif';
			if (chkToggle)
				chkToggle.checked=true;
		}
	}
}
function initPageRequestManagerForDFWP()
{ULSsa6:;
	var prm=Sys.WebForms.PageRequestManager.getInstance();
	prm.add_beginRequest(hideMRBForRequest);
}
function hideMRBForRequest(sender, args)
{ULSsa6:;
	var elem=args.get_postBackElement();
	if (elem==undefined)
	    return;
	else if (elem.value==undefined || elem.value=="")
		return;
	var updateProgress=$get(elem.value);
	if (updateProgress==undefined || updateProgress==null)
	    return;
	hideMRB(updateProgress.parentElement);
}
function hideMRB(elem)
{ULSsa6:;
	if (elem==undefined || elem==null)
		return;
	var allChildren=elem.all;
	for(i=0; i< allChildren.length; i++)
	{
		if (allChildren[i].tagName=='IMG')
		{
			regEx=new RegExp('ManualRefresh', 'i');
			if ( allChildren[i].id !=undefined && regEx.test(allChildren[i].id) )
			{
				hideElement(allChildren[i]);
				break;
			}
		}
	}
}
function hideElement(elem)
{ULSsa6:;
	if (elem==null || elem==undefined)
		return;
	elem.style.visibility='hidden';
	elem.style.display='none';
}
function MSOWebPartPage_GetLocalizedStrings()
{ULSsa6:;
	var L_ResetPagePersonalizationDialog_TXT="You are about to reset all personalized Web Parts to their shared values and delete any private Web Parts. Click OK to complete this operation. Click Cancel to keep your personalized Web Part settings and private Web Parts.";
	var L_ResetPartPersonalizationDialog_TXT="Resetting this Web Part will cause you to lose any changes you made.  Are you sure you want to do this? To reset this Web Part, click OK. To keep your changes, click Cancel.";
	var L_RemoveConnection_TXT="Are you sure you want to remove the connection between the %0 Web Part and the %1 Web Part? To remove the connection, click OK. To keep the connection, click Cancel.";
	var L_ExportPersonalization_TXT="This Web Part Page has been personalized. As a result, one or more Web Part properties may contain confidential information. Make sure the properties contain information that is safe for others to read. After exporting this Web Part, view properties in the Web Part description file (.webpart or .dwp) by using a text editor, such as Microsoft Notepad.";
	var L_GetPropertiesFailure_ERR="Cannot retrieve properties at this time.";
	var L_SaveDirtyParts_TXT="Changes have been made to the contents of one or more Web Parts on this page. To save the changes, press OK.  To discard the changes, press Cancel.";
	var L_ToolPaneWidenToolTip_TXT="Widen";
	var L_ToolPaneShrinkToolTip_TXT="Narrow";
	var L_ToolPartExpandToolTip_TXT="Expand Toolpart: %0";
	var L_ToolPartCollapseToolTip_TXT="Collapse Toolpart: %0";
	var L_WebPartBackgroundColor_TXT="Web Part Background Color";
	var L_TransparentTooltip_TXT="Transparent Web Part Background Color";
	var L_InvalidURLPath_ERR="The URL is not valid for the %0 property. Check the URL spelling and path and try again.";
	var L_InvalidFolderPath_ERR="The path to the folder is not valid for the %0 property. Check the path name and try again.";
	var L_InvalidFilePath_ERR="The path to the file or folder is not valid. Check the path and try again.";
	var L_FileOrFolderUnsupported_ERR="The current browser does not support links to files or folders. To specify a link to a file or folder, you must use Microsoft Internet Explorer 5.0 or later";
	var L_Link_TXT="Link";
	var L_TransparentLiteral_TXT="Transparent";
	var L_ContentEditorSaveFailed_ERR="Cannot save your changes.";
	var L_AccessDenied_ERR="Access Denied saving Web Part properties: either the Web Part is embedded directly in the page, or you do not have sufficient permissions to save properties.";
	var L_NoInitArgs_ERR="Cannot create or modify the connection. One of the Web Parts does not have any data fields.";
	var L_PageNotYetSaved_ERR="page not yet saved";
	var s=new Object();
	s.ResetPagePersonalizationDialogText=L_ResetPagePersonalizationDialog_TXT;
	s.ResetPartPersonalizationDialogText=L_ResetPartPersonalizationDialog_TXT;
	s.RemoveConnection=L_RemoveConnection_TXT;
	s.ExportPersonalizationDialogText=L_ExportPersonalization_TXT;
	s.GetPropertiesFailure=L_GetPropertiesFailure_ERR;
	s.SaveDirtyPartsDialogText=L_SaveDirtyParts_TXT;
	s.ToolPaneWidenToolTip=L_ToolPaneWidenToolTip_TXT
	s.ToolPaneShrinkToolTip=L_ToolPaneShrinkToolTip_TXT;
	s.ToolPartExpandToolTip=L_ToolPartExpandToolTip_TXT;
	s.ToolPartCollapseToolTip=L_ToolPartCollapseToolTip_TXT;
	s.WebPartBackgroundColor=L_WebPartBackgroundColor_TXT;
	s.TransparentTooltip=L_TransparentTooltip_TXT;
	s.InvalidURLPath=L_InvalidURLPath_ERR;
	s.InvalidFolderPath=L_InvalidFolderPath_ERR;
	s.InvalidFilePath=L_InvalidFilePath_ERR;
	s.FileOrFolderUnsupported=L_FileOrFolderUnsupported_ERR;
	s.Link=L_Link_TXT;
	s.TransparentLiteral=L_TransparentLiteral_TXT;
	s.ContentEditorSaveFailed=L_ContentEditorSaveFailed_ERR;
	s.AccessDenied=L_AccessDenied_ERR;
	s.NoInitArgs=L_NoInitArgs_ERR;
	s.PageNotYetSaved=L_PageNotYetSaved_ERR;
	return s;
}
var MSOStrings=MSOWebPartPage_GetLocalizedStrings();
var L_AccessibleMenu_Text="Menu";
if( typeof(Sys) !="undefined" && Sys && Sys.Application )
{
   Sys.Application.notifyScriptLoaded();
}
if (typeof(NotifyScriptLoadedAndExecuteWaitingJobs) !="undefined")
{
	NotifyScriptLoadedAndExecuteWaitingJobs("msstring.js");
}
function FNEmpWz(wz)
{ULSsa6:;
	return (wz&&wz!="");
}
function AChld(p,c)
{ULSsa6:;
	if(p&&c)p.appendChild(c);
}
function AImg(mi,wzISrc,wzIAlt)
{ULSsa6:;
	if(!mi)return;
	if(FNEmpWz(wzISrc))mi.setAttribute("iconSrc",wzISrc);
	if(FNEmpWz(wzIAlt))
		mi.setAttribute("iconAltText",wzIAlt);
	else
		mi.setAttribute("iconAltText","");
}
function CMenu(wzID)
{ULSsa6:;
	var m=document.getElementById(wzID);
	if (m)
	{
		m._initialized=false;
		m._oContents=null;
		m.innerHTML="";
		return m;
	}
	m=document.createElement("MENU");
	if(!m)return null;
	if(wzID)m.id=wzID;
	m.className="ms-SrvMenuUI";
	AChld(document.body,m);
	return m;
}
function CMItm(wzType)
{ULSsa6:;
	var mi=document.createElement("SPAN");
	if(!mi)return null;
	mi.setAttribute("type",wzType);
	return mi;
}
function SetInnerText(oNode, wzText)
{ULSsa6:;
	if (document.createTextNode !=null)
	{
		var parsedText=document.createTextNode(wzText);
		oNode.innerHTML="";
		oNode.appendChild( parsedText );
	}
	else
	{
		oNode.innerText=wzText;
	}
}
function CMOpt(wzText,wzAct,wzISrc,wzIAlt,wzISeq,wzDesc)
{ULSsa6:;
	var mo=CMItm("option");
	if(!mo)return null;
	mo.setAttribute("text", wzText);
	mo.setAttribute("onMenuClick", wzAct);
	if (wzDesc)mo.setAttribute("description", wzDesc);
	AImg(mo,wzISrc,wzIAlt);
	if(FNEmpWz(wzISeq))mo.setAttribute("sequence",wzISeq);
	return mo;
}
function CAMOpt(p,wzText,wzAct,wzISrc,wzIAlt,wzISeq,wzDesc)
{ULSsa6:;
	var mo=CMOpt(wzText,wzAct,wzISrc,wzIAlt,wzISeq,wzDesc);
	if(!mo)return null;
	AChld(p,mo);
	return mo;
}
function CIMOpt(p,wzText,wzAct,wzISrc,wzIAlt,wzISeq)
{ULSsa6:;
	var mo=CMOpt(wzText,wzAct,wzISrc,wzIAlt,wzISeq);
	if(!mo)return null;
	for (var i=0;i<p.childNodes.length;i++)
	{
		var iSeq=p.childNodes[i].getAttribute("sequence");
		if (iSeq)
		{
			if (iSeq > wzISeq)
			{
				p.childNodes[i].parentNode.insertBefore(mo, p.childNodes[i]);
				return mo;
			}
		}
	}
	AChld(p,mo);
	return mo;
}
function CMSep()
{ULSsa6:;
	var sep=CMItm("separator");
	SetInnerText(sep, "");
	return sep;
}
function CAMSep(p)
{ULSsa6:;
	var ms=CMSep();
	if(!ms)return null;
	AChld(p,ms);
	return ms;
}
function CSubM(wzText,wzISrc,wzIAlt,wzISeq,wzDesc)
{ULSsa6:;
	var sm=CMItm("submenu");
	if(!sm)return null;
	sm.setAttribute("text", wzText);
	if (wzDesc)sm.setAttribute("description", wzDesc);
	AImg(sm,wzISrc,wzIAlt);
	if(FNEmpWz(wzISeq))sm.setAttribute("sequence",wzISeq);
	return sm;
}
function CASubM(p,wzText,wzISrc,wzIAlt,wzISeq,wzDesc)
{ULSsa6:;
	var sm=CSubM(wzText,wzISrc,wzIAlt,wzISeq,wzDesc);
	if(!sm)return null;
	AChld(p,sm);
	return sm;
}
function FRdy(o)
{ULSsa6:;
	if (!o) return false;
	if (o.readyState==null)
		return true;
	switch (o.readyState)
		{
		case "loaded": case "interactive": case "complete": return true;
		default: return false;
		}
}
function OMenu(m,r,fr,ft,yoff)
{ULSsa6:;
	if(typeof(m)=="string")m=document.getElementById(m);
	if(m)
		{
			OMenuInt(m,r,fr,ft,yoff);
		}
	return false;
}
function OMenuInt(m,r,fr,ft,yoff)
{ULSsa6:;
	if((m&&!MenuHtc_isOpen(m)) || (m&&fr)) MenuHtc_show(m,r,fr,ft,yoff);
}
function OMenuEvnt()
{ULSsa6:;
	var m=event.srcElement;
	if(m&&FRdy(document)&&FRdy(m))
		{
		var r=m.getAttribute("relativeTo");
		var fr=m.getAttribute("forceRefresh");
		var ft=m.getAttribute("flipTop");
		var yoff=m.getAttribute("yOffsetTop");
		if(r!=null)m.removeAttribute("relativeTo");
		if(fr!=null)m.removeAttribute("forceRefresh");
		if(ft!=null)m.removeAttribute("flipTop");
		if(yoff!=null)m.removeAttribute("yOffsetTop");
		m.onreadystatechange=null;
		OMenuInt(m,r,fr,ft,yoff);
		}
}
var kfnDisableEvent=new Function("return false");
var g_menuHtc_lastMenu=null;
var g_uniqueNumber=0;
var g_MenuEndOfDOM=false;
function RenderECBBackwardCompatibilityMode(fEndOfDOM)
{ULSsa6:;
	g_MenuEndOfDOM=fEndOfDOM;
}
function IsAccessibilityFeatureEnabledProxy()
{ULSsa6:;
	if (typeof(IsAccessibilityFeatureEnabled) !="undefined")
		return IsAccessibilityFeatureEnabled();
	return false;
}
function MenuHtc_show(oMaster, oParent, fForceRefresh, fFlipTop, yOffset)
{ULSsa6:;
	if (!(browseris.ie55up || browseris.nav6up || browseris.safari125up))
		return false;
	MenuHtc_hide();
	MenuHtc_init(oMaster);
	oMaster._oParent=oParent;
	oMaster._fIsRtL=IsElementRtl(oMaster._oParent);
	if ((browseris.ie || browseris.nav) && IsAccessibilityFeatureEnabledProxy())
	{
		var menu=null;
		if(oParent.foa !=null)
		{
			menu=byid(oParent.foa);			
			if(menu==null)
			{
				menu=eval(oParent.foa);	
			}
		}
		if (menu !=null && menu.onblur !=null)
		{
			menu.onblur();
		}
		RenderAccessibleMenu(oMaster, fForceRefresh);
		g_menuHtc_lastMenu=oMaster;
	}
	else
	{
		SetBodyEventHandlers(null);
		AssureId(oParent);
		var result=ShowRoot(oMaster, oParent, fForceRefresh, fFlipTop, yOffset);
		g_menuHtc_lastMenu=oMaster;
		if (!(typeof(_fV4UI) !="undefined" && _fV4UI))
			NavigateToMenu(oMaster);
		SetBodyEventHandlers(HandleDocumentBodyClick);
	}
	if (browseris.ie)
	{
		if (window.event !=null)
			window.event.cancelBubble=true;
	}
	return false;
}
function MenuHtc_hide()
{ULSsa6:;
	ClearTimeOutToHideMenu();
	var oMaster=g_menuHtc_lastMenu;
	if (oMaster !=null)
	{
		if (oMaster._accessibleMenu !=null)
		{
			CloseAccessibleMenu(oMaster);
		}
		else
		{
			HideMenu(oMaster);
		}
	}
	g_menuHtc_lastMenu=null;
}
function MenuHtc_isOpen(oMaster)
{ULSsa6:;
	if (!oMaster || !oMaster._initialized)
		return false;
	var result=IsOpen(oMaster);
	return result;
}
function MenuHtc_item(oMaster, nLevel, nIndex)
{ULSsa6:;
	MenuHtc_init(oMaster);
	var result=GetItem(oMaster, nLevel, nIndex);
	return result;
}
function TrapMenuClick(e)
{ULSsa6:;
	if (e !=null)
		e.cancelBubble=true;
	return false;
}
function SetBodyEventHandlers(h)
{ULSsa6:;
	document.body.onclick=h;
}
function HandleDocumentBodyClick(e)
{ULSsa6:;
	if (g_menuHtc_lastMenu !=null)
	{
		var oMaster=g_menuHtc_lastMenu;
		if (oMaster !=null)
		{
			HideMenu(oMaster);
		}
	}
	return false;
}
function GetEventPopup(e)
{ULSsa6:;
	var obj=GetEventSrcElement(e);
	while (obj !=null)
	{
		if (obj.master !=null)
			return obj;
		obj=obj.parentNode;
	}
	return null;
}
function GetUniqueNumber()
{ULSsa6:;
	g_uniqueNumber++;
	return g_uniqueNumber;
}
function MenuHtc_init(oMaster)
{ULSsa6:;
	if (oMaster._initialized)
		return;
	oMaster._initialized=true;
	oMaster._wzPrefixID="mp"+GetUniqueNumber();
	if (oMaster.id==null)
		oMaster.id=oMaster._wzPrefixID+"_id";
	oMaster._nLevel=0;
	oMaster._arrPopup=new Array();
	oMaster._arrSelected=new Array();
	if (typeof(oMaster._onDestroy)=="undefined")
		oMaster._onDestroy=null;
	oMaster._fLargeIconMode=false;
	oMaster._fCompactItemsWithoutIcons=false;
}
function PrepContents(oMaster)
{ULSsa6:;
	oMaster._fLargeIconMode=(oMaster.getAttribute("largeIconMode")=="true");
	oMaster._fCompactItemsWithoutIcons=(oMaster.getAttribute("CompactMode")=="true");
	if (!browseris.safari)
	{
		oMaster._oContents=document.createElement("span");
		oMaster._oContents.style.display="none";
		var str=oMaster.innerHTML;
		if (str.indexOf("<IE:MENUITEM ") < 0 && str.indexOf("<MENUITEM ") >=0)
		{
			str="<?XML:NAMESPACE PREFIX=IE />"+str;
			str=str.replace(/<MENUITEM/g, "<IE:MENUITEM");
			str=str.replace(/<\/MENUITEM/g, "</IE:MENUITEM");
		}
		oMaster._oContents.innerHTML=str;
	}
	else
	{
		oMaster._oContents=oMaster.cloneNode(true);
		oMaster._oContents.style.display="none";
	}
	if (oMaster._fLargeIconMode)
	{
		if (oMaster._fIsRtL)
			oMaster._wzMenuStyle="ms-MenuUILargeRtL";
		else
			oMaster._wzMenuStyle="ms-MenuUILarge";
	}
	else
	{
		if (oMaster._fIsRtL)
			oMaster._wzMenuStyle="ms-MenuUIRtL";
		else
			oMaster._wzMenuStyle="ms-MenuUI";
	}
	oMaster._wzChkMrkPath="/_layouts/images/ChkMrk.gif";
	oMaster._wzMArrPath="/_layouts/images/MArr.gif";
	oMaster._wzMArrPathRtL="/_layouts/images/MArrRtL.gif";
}
function FixUpMenuStructure(oMaster)
{ULSsa6:;
	var menuNodes=oMaster._oRoot.childNodes;
	var lastGroupId=null;
	var lastMenuSeparatorRow=null;
	var separatorExplicit=false;
	for (var nIndex=0; nIndex < menuNodes.length; nIndex++)
	{
		var menuRow=menuNodes[nIndex];
		if (menuRow.nodeType !=1)
			continue;
		var deleteRow=false;
		var displayNone=menuRow.style !=null && menuRow.style.display=='none';
		var jsHidden=FIsIHidden(menuRow);
		if (displayNone || jsHidden)
		{
			deleteRow=true;
		}
		else if (FIsIType(menuRow, "separator"))
		{
			if (lastMenuSeparatorRow !=null || nIndex==0)
				deleteRow=true;
			else
			{
				lastMenuSeparatorRow=menuRow;
				separatorExplicit=true;
			}
		}
		else
		{
			var cGroupId=menuRow.getAttribute("menuGroupId");
			if (cGroupId !=lastGroupId &&
				lastMenuSeparatorRow==null &&
				nIndex !=0)
			{
				var lastMenuSeparatorRow=document.createElement("ie:menuitem");
				lastMenuSeparatorRow.setAttribute("type","separator");
				oMaster._oRoot.insertBefore(lastMenuSeparatorRow,menuRow);
			}
			else if (FIsIType(menuRow, "submenu") && lastMenuSeparatorRow !=null && !separatorExplicit)
			{
				menuRow.parentNode.removeChild(lastMenuSeparatorRow);
				lastMenuSeparatorRow=null;
			}
			else
			{
				lastMenuSeparatorRow=null;
			}
			lastGroupId=cGroupId;
			separatorExplicit=false;
		}
		if (deleteRow)
		{
			menuRow.parentNode.removeChild(menuRow);
			nIndex--;
		}
	}
	if(lastMenuSeparatorRow !=null)
		lastMenuSeparatorRow.parentNode.removeChild(lastMenuSeparatorRow);
}
function IsElementRtl(oCurrent)
{ULSsa6:;
	while (oCurrent !=null && oCurrent.tagName !=null)
	{
		var dir=oCurrent.getAttribute("dir");
		if ((dir==null || dir=="") && oCurrent.style !=null)
		{
			dir=oCurrent.style.direction;
		}
		if (dir=="rtl")
			return true;
		else if (dir=="ltr")
			return false;
		oCurrent=oCurrent.parentNode;
	}
	return false;
}
function getElementOverFlowStyle(element)
{ULSsa6:;
	try
	{
		var currentStyle=element.currentStyle;
		if (currentStyle=='undefined' || currentStyle==null)
		{
			return document.defaultView.getComputedStyle(element, null).getPropertyValue("overflow").toLowerCase();
		}
		else
		{
			return currentStyle.overflow.toLowerCase();
		}
	}
	catch(e)
	{
		return "";
	}
}
function AdjustScrollPosition(element, relativeToElement, result)
{ULSsa6:;
	var oCurrent=element;
	while (oCurrent !=null &&
		oCurrent !=relativeToElement &&
		oCurrent !=element.offsetParent &&
		oCurrent.tagName !=null &&
		oCurrent.tagName.toLowerCase() !="body" &&
		oCurrent.tagName.toLowerCase() !="html" &&
		!(getElementOverFlowStyle(oCurrent)=="hidden"))
	{
		if (oCurrent.scrollWidth > oCurrent.clientWidth &&
			oCurrent.offsetWidth >=oCurrent.clientWidth &&
			oCurrent.clientWidth !=0)
		{
			if (!IsElementRtl(oCurrent))		
			{
				if (oCurrent.scrollLeft > 0)
					result.x -=oCurrent.scrollLeft;
			}
			else					
			{
				if (browseris.ie8standard) 	
				{
					result.x+=oCurrent.scrollLeft;
				}	
				else
				{
					if (browseris.firefox) 	
					{
						result.x -=oCurrent.scrollLeft;
					}
					else  			
					{
						var oCurrentOverFlowStyle=getElementOverFlowStyle(oCurrent);
						if (browseris.ie || (browseris.safari && (oCurrentOverFlowStyle=="auto" || oCurrentOverFlowStyle=="scroll")))
							result.x+=(oCurrent.scrollWidth - oCurrent.clientWidth - oCurrent.scrollLeft);
					}
				}
			}
		}
		if (oCurrent.scrollTop > 0)
			result.y -=oCurrent.scrollTop;
		oCurrent=oCurrent.parentNode;
	}
}
function MenuHtc_GetElementPosition(element, relativeToElement)
{ULSsa6:;
	var result=new Object();
	result.x=0;
	result.y=0;
	result.width=0;
	result.height=0;
	if (element.offsetParent) {		
		var parent=element;
		while (parent !=null &&
			parent !=relativeToElement)
		{
			result.x+=parent.offsetLeft;
			result.y+=parent.offsetTop;
			AdjustScrollPosition(parent, relativeToElement, result);
			var parentTagName=parent.tagName.toLowerCase();
			if (parentTagName !="body" &&
				parentTagName !="html" &&
				parent.clientTop !=null &&
				parent.clientLeft !=null &&
				parent !=element) {
				result.x+=parent.clientLeft;
				result.y+=parent.clientTop;
			}
			parent=parent.offsetParent;
		}
	}
	else if (element.offsetLeft || element.offsetTop) {
		result.x=element.offsetLeft;
		result.y=element.offsetTop;
	}
	else {
		if (element.x) {
			result.x=element.x;
		}
		if (element.y) {
			result.y=element.y;
		}
	}
	if (element.offsetWidth && element.offsetHeight) {
		result.width=element.offsetWidth;
		result.height=element.offsetHeight;
	}
	else if (element.style && element.style.pixelWidth && element.style.pixelHeight) {
		result.width=element.style.pixelWidth;
		result.height=element.style.pixelHeight;
	}
	return result;
}
function MenuTag(tagName, className)
{ULSsa6:;
	this.tagName=tagName;
	this.className=className;
}
function CreateMenuTag(menuTag)
{ULSsa6:;
	if (menuTag.tagName !=null)
	{
		var tag=document.createElement(menuTag.tagName);
		if (menuTag.className !=null)
			tag.className=menuTag.className;
		return tag;
	}
	return null;
}
function TransferEventToMenu(oPopup, event)
{ULSsa6:;
	var evt;
	if (browseris.ie)
		evt={"srcElement" : oPopup, "keyCode" : event.keyCode };
	else
		evt={"target" : oPopup, "which" : event.which};
	PopupKeyDown(evt);	
}
function MenuHtcInternal_Show(oMaster, oParent, y, fFlipTop)
{ULSsa6:;
	var MenuTagArray=new Object();
	if (!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		MenuTagArray.popup=new MenuTag("div", "ms-MenuUIPopupBody");
		MenuTagArray.inner=new MenuTag("div", null);
		MenuTagArray.section=new MenuTag("table", null);
		MenuTagArray.menubody=new MenuTag("tbody", null);
	}
	else
	{
		MenuTagArray.popup=new MenuTag("div", "ms-MenuUIPopupBody ms-MenuUIPopupScreen");
		MenuTagArray.inner=new MenuTag("div", "ms-MenuUIPopupInner");
		MenuTagArray.section=new MenuTag("div", null);
		MenuTagArray.menubody=new MenuTag("ul", "ms-MenuUIUL");
	}
	var oPopup=oMaster._arrPopup[oMaster._nLevel];	
	var oInner;
	if (!oMaster._oContents) PrepContents(oMaster);
	if (!oMaster._oContents || IsOpen(oMaster)) return;
	if (!oPopup && !oMaster._oRoot)
	{
		oMaster._nLevel=0;
		oMaster._oRoot=oMaster._oContents;
	}
	var fTopLevel=oMaster._nLevel==0;
	fFlipTop=fFlipTop && fTopLevel;
	if (!oPopup)
	{
		oPopup=CreateMenuTag(MenuTagArray.popup);
		if (browseris.ie || browseris.safari)
			oPopup.title="";
		else
			if (browseris.nav)
				oPopup.title=" ";		
		oMaster._arrPopup[oMaster._nLevel]=oPopup;
		oPopup.isMenu=true;
		oPopup.master=oMaster;
		oPopup.level=oMaster._nLevel;
		oInner=CreateMenuTag(MenuTagArray.inner);
		var oSection=CreateMenuTag(MenuTagArray.section);
		var oMenubody=CreateMenuTag(MenuTagArray.menubody);
		oInner.isInner=true;
		oPopup.style.position="absolute";
		if (oMaster._fIsRtL)
			oPopup.setAttribute("dir", "rtl");
		else
			oPopup.setAttribute("dir", "ltr");
		oPopup.style.visibility="hidden";
		oInner.style.overflow="visible";
		oSection.className=oMaster._wzMenuStyle;
		if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		{
			oSection.cellSpacing=0;
			oSection.cellPadding=0;
		}
		oSection.appendChild(oMenubody);
		oInner.appendChild(oSection);
		oPopup.appendChild(oInner);
		if((!(typeof(_fV4UI) !="undefined" && _fV4UI)) || (g_MenuEndOfDOM==true))
		{
			document.body.appendChild(oPopup);
		}
		else
		{
			if(oParent.tagName=="TABLE")
				oParent.parentNode.appendChild(oPopup);
			else
				oParent.appendChild(oPopup);
		}
		FixUpMenuStructure(oMaster);
		var id=0;
		var childNodeLength=oMaster._oRoot.childNodes.length;
		for (var nIndex=0; nIndex < childNodeLength; nIndex++)
		{
			var oNode=oMaster._oRoot.childNodes[nIndex];
			if (oNode.nodeType !=1)
				continue;
			if (!FIsIType(oNode, "label"))
			{
				var oItem=CreateMenuItem(oMaster, oNode, MakeID(oMaster, oMaster._nLevel, id));
				if (oItem)
				{
					oMenubody.appendChild(oItem);
				}
				id++;
			}
		}
		if ((typeof(_fV4UI) !="undefined" && _fV4UI) && (!oMaster._fLargeIconMode))
		{
			var menuItemWidth=0;
			var anchors=oMenubody.getElementsByTagName("a");
			var itemIndex=null;
			var anchorWidth=0;
			for (var i=0; i < anchors.length; i++)
			{
				anchorWidth=anchors[i].childNodes[1].offsetWidth;
				if (anchorWidth > menuItemWidth)
				{
					itemIndex=i;
					menuItemWidth=anchorWidth;
				}
			}
			menuItemWidth=0;
			if(itemIndex==null) menuItemWidth=200;
			else
			{
			    var anchor=anchors[itemIndex];
			    var childLen=anchor.childNodes.length;
			    for (var j=0; j < childLen; j++)
				    menuItemWidth+=anchor.childNodes[j].offsetWidth;
			}
			menuItemWidth+=16+5;
			oMenubody.style.width=menuItemWidth+"px";
			oSection.style.width=menuItemWidth+4+"px";
		}
		oPopup.oncontextmenu=kfnDisableEvent;
		oPopup.ondragstart=kfnDisableEvent;
		oPopup.onselectstart=kfnDisableEvent;
		if (oParent._onmouseover==null)
			oParent._onmouseover=oParent.onmouseover;
		if (oParent._onmouseout==null)
			oParent._onmouseout=oParent.onmouseout;
		if (oParent._onmousedown==null)
			oParent._onmousedown=oParent.onmousedown;
		if (oParent._onclick==null)
			oParent._onclick=oParent.onclick;
		if (oParent._oncontextmenu==null)
			oParent._oncontextmenu=oParent.oncontextmenu;
		if ((typeof(_fV4UI) !="undefined" && _fV4UI) && fTopLevel)
		{
			if (oParent._onkeydown==null)
				oParent._onkeydown=oParent.onkeydown;
		}
		if (browseris.nav)
		{
			oPopup.onkeypress=function(e) {ULSsa6:;return false; };
			oPopup.onkeyup=function(e) {ULSsa6:;return false; };
			oPopup.onkeydown=function(e) {ULSsa6:;PopupKeyDown(e); e.cancelBubble=true; return false; };
			oPopup.onmousedown=function(e) {ULSsa6:;TrapMenuClick(e); return false; };
			oPopup.onmouseover=function(e) {ULSsa6:;PopupMouseOver(e); return false; };
			oPopup.onmouseout=function(e) {ULSsa6:;PopupMouseLeave(e); return false; };
			oPopup.onclick=function(e) {ULSsa6:;PopupMouseClick(e); TrapMenuClick(e); return false; };
			oParent.onmouseover=function (e) {ULSsa6:;PopupMouseOverParent(e); return false; };
			oParent.onmouseout=function(e) {ULSsa6:;PopupMouseLeaveParent(e); return false; };
			oParent.onmousedown=function(e) {ULSsa6:;TrapMenuClick(e); return false; };
			oParent.onclick=function(e) {ULSsa6:;TrapMenuClick(e); return false; };
			oParent.oncontextmenu=function(e) {ULSsa6:;TrapMenuClick(e); return false; };
			if ((typeof(_fV4UI) !="undefined" && _fV4UI) && fTopLevel)
			{
				oParent.onkeydown=function (e) {ULSsa6:;TransferEventToMenu(oPopup, e); return false; };
			}
		}
		else
		{
			oPopup.onkeydown=new Function("PopupKeyDown(event); event.cancelBubble=true; return false;");
			oPopup.onmousedown=new Function("TrapMenuClick(event); return false;");
			oPopup.onmouseover=new Function("PopupMouseOver(event); return false;");
			oPopup.onmouseout=new Function("PopupMouseLeave(event); return false;");
			oPopup.onclick=new Function("PopupMouseClick(event); TrapMenuClick(event); return false;");
			oParent.onmouseover=new Function("PopupMouseOverParent(event); return false;");
			oParent.onmouseout=new Function("PopupMouseLeaveParent(event); return false;");
			oParent.onmousedown=new Function("TrapMenuClick(event); return false;");
			oParent.onclick=new Function("TrapMenuClick(event); return false;");
			oParent.oncontextmenu=new Function("TrapMenuClick(event); return false;");
			if ((typeof(_fV4UI) !="undefined" && _fV4UI) && fTopLevel)
			{
				oParent.onkeydown=function () {ULSsa6:;TransferEventToMenu(oPopup, event); return false; };
			}
		}
		if (fTopLevel)
		{
			var wzOnUnload=oMaster.getAttribute("onunloadtext");
			if (wzOnUnload) oPopup.onunload=new Function(wzOnUnload);
		}
	}
	else
	{
		var oOld=oMaster._arrSelected[oMaster._nLevel];
		if (oOld) UnselectItem(oOld);
	}
	oMaster._arrSelected[oMaster._nLevel]=null;
		var oBackFrame;
	if (browseris.ie)
	{
		var originalScrollLeft=document.body.scrollLeft;
		oBackFrame=document.createElement("iframe");
		AssureId(oBackFrame);
		oBackFrame.src="/_layouts/blank.htm";
		oBackFrame.style.position="absolute";
		oBackFrame.style.display="none";
		oBackFrame.scrolling="no";
		oBackFrame.frameBorder="0";
		if((!(typeof(_fV4UI) !="undefined" && _fV4UI)) || (g_MenuEndOfDOM==true))
			document.body.appendChild(oBackFrame);
		else
		{
			if(oParent.tagName=="TABLE")
				oParent.parentNode.appendChild(oBackFrame);
			else
				oParent.appendChild(oBackFrame);
		}
		oPopup.style.zIndex=103;
		oPopup._backgroundFrameId=oBackFrame.id;
		if (originalScrollLeft !=document.body.scrollLeft)
		{
			document.body.scrollLeft=originalScrollLeft;
		}
	}
	SetMenuPosition(oMaster, oParent, oPopup, oInner, fFlipTop, fTopLevel);	
	oPopup.style.visibility="visible";
	if (browseris.ie)
	{
		SetBackFrameSize(null, oPopup);
		oPopup.onresize=new Function("SetBackFrameSize(event, null);");
		oBackFrame.style.display="block";
		oBackFrame.style.zIndex=101;
	}
}
function SetMenuPosition(oMaster, oParent, oPopup, oInnerDiv, fFlipTop, fTopLevel)
{ULSsa6:;
	var maxWidth=window.screen.width;
	var maxHeight=window.screen.height;
	if (self.innerHeight)
	{
		maxWidth=self.innerWidth;
		maxHeight=self.innerHeight;
	}	
	else if (document.documentElement && document.documentElement.clientHeight)
	{
		maxWidth=document.documentElement.clientWidth;
		maxHeight=document.documentElement.clientHeight;
	}
	else if (document.body)
	{
		maxWidth=document.body.clientWidth;
		maxHeight=document.body.clientHeight;
	}
	var nRealWidth=oPopup.offsetWidth;
	var nRealHeight=oPopup.offsetHeight;
	var widthTooBig=false;
	var heightTooBig=false;
	if (nRealWidth > maxWidth - 50)
	{
		widthTooBig=true;
		nRealWidth=(maxWidth - 50) < 0 ? 0 : (maxWidth - 50);
	}
	if (oMaster._fCompactItemsWithoutIcons && nRealHeight >=375)
	{
		heightTooBig=true;
		nRealHeight=375;
	}
	if (nRealHeight >=maxHeight - 50)
	{
		heightTooBig=true;
		nRealHeight=(maxHeight - 50) < 0 ? 0 : (maxHeight - 50);
	}
	if (!widthTooBig && !heightTooBig)
	{
		oInnerDiv.style.overflow="visible";
	}
	else
	{
		if (browseris.ie)
		{
			if (widthTooBig)
			{
				oPopup.style.width=nRealWidth+"px";
				oInnerDiv.style.width=nRealWidth+"px";
				oInnerDiv.style.overflowX="scroll";
			}
			else
			{
				oInnerDiv.style.width=nRealWidth+"px";
				oInnerDiv.style.overflowX="visible";
			}
			if (heightTooBig)
			{
				oPopup.style.height=nRealHeight+"px";
				oInnerDiv.style.height=nRealHeight+"px";
				oInnerDiv.style.overflowY="scroll";
			}
			else
			{
				oInnerDiv.style.height=nRealHeight+"px";
				oInnerDiv.style.overflowY="visible";
			}
		}
		else
		{
			oPopup.style.height=nRealHeight+"px";
			oInnerDiv.style.height=nRealHeight+"px";
			oPopup.style.width=nRealWidth+"px";
			oInnerDiv.style.width=nRealWidth+"px";
			oInnerDiv.style.overflow="auto";
		}
	}
	nRealWidth=oPopup.offsetWidth;
	nRealHeight=oPopup.offsetHeight;
	var EdgeLeft=0;
	var EdgeRight=maxWidth;
	var ParentLeft=0;
	var EdgeTop=0;
	var ParentTop=0;
	var oCurrent=oParent;
	if (browseris.safari)
	{
		if (oCurrent.tagName=="TR" && oCurrent.childNodes.length > 0)
			oCurrent=oCurrent.childNodes[0];
	}
	var p=MenuHtc_GetElementPosition(oCurrent);
	ParentLeft=p.x;
	ParentTop=p.y;
	var nParentWidth;
	if (fTopLevel)
	{
		nParentWidth=p.width;
		ParentTop+=p.height;
	}
	else
	{
		nParentWidth=p.width+1;
	}
	var fTryGoDefault=!fFlipTop && !document.body.getAttribute("flipped");
	var fFlippedDefault, fFlippedNonDefault;
	var xDefault, xFlipped;
	if (!oMaster._fIsRtL)
	{
		var MenuRightDefault;
		var MenuLeftFlipped;
		if (fTopLevel)
		{
			xDefault=ParentLeft;
			MenuRightDefault=ParentLeft+nRealWidth;
			MenuLeftFlipped=ParentLeft+nParentWidth - nRealWidth;
		}
		else
		{
			xDefault=ParentLeft+nParentWidth;
			MenuRightDefault=ParentLeft+nParentWidth+nRealWidth;
			MenuLeftFlipped=ParentLeft - nRealWidth;
		}
		xFlipped=MenuLeftFlipped;
		fFlippedDefault=MenuRightDefault > EdgeRight && MenuLeftFlipped > EdgeLeft;
		fFlippedNonDefault=!(MenuLeftFlipped < EdgeLeft && MenuRightDefault < EdgeRight);
	}
	else
	{
		var MenuLeftDefault;
		var MenuRightFlipped;
		if (fTopLevel)
		{
			MenuLeftDefault=ParentLeft+nParentWidth - nRealWidth;
			MenuRightFlipped=ParentLeft+nRealWidth;
			xFlipped=ParentLeft;
		}
		else
		{
			MenuLeftDefault=ParentLeft - nRealWidth;
			MenuRightFlipped=ParentLeft+nParentWidth+nRealWidth;
			xFlipped=ParentLeft+nParentWidth;
		}
		xDefault=MenuLeftDefault;
		fFlippedDefault=MenuLeftDefault < EdgeLeft && MenuRightFlipped < EdgeRight;
		fFlippedNonDefault=!(MenuRightFlipped > EdgeRight && MenuLeftDefault > EdgeLeft);
	}
	var fFlipped=fTryGoDefault ? fFlippedDefault : fFlippedNonDefault;
	var x=fFlipped ? xFlipped : xDefault;
	var xOffset;
	var yOffset;
	if (browseris.firefox)
	{
		xOffset=window.pageXOffset;
		yOffset=window.pageYOffset;
	}
	else
	{
		var htmlElement=document.body.parentElement;
		if (!IsElementRtl(document.body))		
		{
			xOffset=document.body.scrollLeft;
			xOffset+=htmlElement.scrollLeft;
		}
		else						
		{
			if (browseris.ie8standard)		
			{
				xOffset=-document.body.scrollLeft;
				xOffset+=-htmlElement.scrollLeft;				
			}
			else					
			{
				var bodyOverFlowStyle=getElementOverFlowStyle(document.body);
				if (browseris.ie || (browseris.safari && (bodyOverFlowStyle=="auto" || bodyOverFlowStyle=="scroll")))
					xOffset=-document.body.scrollWidth+document.body.clientWidth+document.body.scrollLeft;
				xOffset+=-htmlElement.scrollWidth+htmlElement.offsetWidth+htmlElement.scrollLeft;
			}
		}
		yOffset=document.body.scrollTop;
		yOffset+=htmlElement.scrollTop;
	}
	if (nRealWidth >=maxWidth)
	{
		x=xOffset;
	}
	else if (x - xOffset+nRealWidth >=maxWidth)
	{
		x=xOffset+maxWidth - nRealWidth;
	}
	var y;
	if (nRealHeight >=maxHeight)
	{
		y=yOffset;
	}
	else if (ParentTop+nRealHeight - yOffset >=maxHeight)
	{
		y=yOffset+maxHeight - nRealHeight;
	}
	else
	{
		y=ParentTop;
	}
	if (browseris.safari)
		y+=window.pageYOffset;
	else
		y+=document.documentElement.scrollTop;
	oPopup.setAttribute("flipped", fFlipTop ? fFlipped && fFlippedDefault : fFlipped);
	var posLeft=x;
	var posTop=y;
	if (browseris.safari)
		posTop -=window.pageYOffset;
	else
		posTop -=document.documentElement.scrollTop;
	if (((typeof(_fV4UI) !="undefined" && _fV4UI)) && (g_MenuEndOfDOM==false))
	{
		if (!fTopLevel)
		{
			if (oMaster._fIsRtL)
			{
				if (browseris.ie)
				{
					if (fFlipped)
						posLeft=posLeft - ParentLeft;
					else
						posLeft=posLeft - ParentLeft+1;
				}				
				else
				{
					if (fFlipped)
						posLeft=posLeft - ParentLeft;
					else
						posLeft=posLeft - ParentLeft+3;
				}	
			}
			else
			{
				if (browseris.ie)
				{
					if (fFlipped)
						posLeft=posLeft - ParentLeft+1;
					else
						posLeft=posLeft - ParentLeft;
				}
				else
				{
					if (fFlipped)
						posLeft=posLeft - ParentLeft+3;
					else
						posLeft=posLeft - ParentLeft;
				}					
			}
			if (posTop==0)
				posTop=oParent.offsetTop - oPopup.offsetParent.firstChild.scrollTop;
			else
				posTop=posTop - ParentTop+oParent.offsetTop - oPopup.offsetParent.firstChild.scrollTop;
			if (browseris.ie8standard)
				posTop=posTop - 1;	
		}
		else
		{
			if ((oPopup.offsetParent !=null) && (oPopup.offsetParent.tagName.toLowerCase() !="body"))
			{
				var offsetParentLeft;
				var offsetParentTop;
				var offsetParentP=MenuHtc_GetElementPosition(oPopup.offsetParent);			
				offsetParentLeft=offsetParentP.x;
				offsetParentTop=offsetParentP.y;
				posTop=posTop - offsetParentTop;
				posLeft=posLeft - offsetParentLeft;
				if (!oMaster._fLargeIconMode)
					posTop=posTop -1;
			}
		}
	}	
	oPopup.style.left=posLeft+"px";
	oPopup.style.top=posTop+"px";
	oPopup.LeftForBackIframe=posLeft;
	oPopup.TopForBackIframe=posTop;
}
function SetBackFrameSize(e, oPopup)
{ULSsa6:;
	if (oPopup==null)
		oPopup=GetEventSrcElement(e);
	var nRealWidth=oPopup.offsetWidth;
	var nRealHeight=oPopup.offsetHeight;
	var oBackFrame=document.getElementById(oPopup._backgroundFrameId);
	if (oBackFrame !=null)
	{
		oBackFrame.style.left=oPopup.LeftForBackIframe+"px";
		oBackFrame.style.top=oPopup.TopForBackIframe+"px";
		oBackFrame.style.width=nRealWidth+"px";
		oBackFrame.style.height=nRealHeight+"px";
	}
}
function HideMenu(oMaster, nPhase)
{ULSsa6:;
	ClearTimeOutToHideMenu();
	if (nPhase==null)
		nPhase=0;
	if (nPhase==2)
	{
		if (oMaster._onDestroy !=null)
		{
			oMaster._onDestroy();
			oMaster._onDestroy=null;
		}
		return;
	}
	if (IsOpen(oMaster) && !IsAccessibilityFeatureEnabledProxy())
	{
		if (oMaster._oParent !=null)
		{
			oMaster._oParent.onclick=oMaster._oParent._onclick;
			oMaster._oParent.onmouseover=oMaster._oParent._onmouseover;
			oMaster._oParent.onmouseout=oMaster._oParent._onmouseout;
			oMaster._oParent.onmousedown=oMaster._oParent._onmousedown;
			oMaster._oParent.oncontextmenu=oMaster._oParent._oncontextmenu;
			if ((typeof(_fV4UI) !="undefined" && _fV4UI))
			{
				oMaster._oParent.onkeydown=oMaster._oParent._onkeydown;
			}
		}
		SetBodyEventHandlers(null);
		UpdateLevel(oMaster, 0);
		var oPopup=oMaster._arrPopup[0];
		if (oPopup !=null)
		{
			var oBackFrame=document.getElementById(oPopup._backgroundFrameId);
			if (oBackFrame !=null)
				oBackFrame.parentNode.removeChild(oBackFrame);
			if (oPopup.parentNode !=null)
				oPopup.parentNode.removeChild(oPopup);
			oMaster._arrPopup[0]=null;
			if (nPhase==0)
			{
				if (oMaster._onDestroy !=null && typeof(oMaster._onDestroy)=="function")
				{
					oMaster._onDestroy();
					oMaster._onDestroy=null;
				}
			}
		}
		g_menuHtc_lastMenu=null;
		RenderECBBackwardCompatibilityMode(false);
	}
}
function IsOpen(oMaster)
{ULSsa6:;
	if ((oMaster._accessibleMenuInProgress) || (oMaster._accessibleMenu && !oMaster._accessibleMenu.closed))
		return true;
	if (!oMaster._arrPopup)
		return false;
	var oPopup=oMaster._arrPopup[oMaster._nLevel];
	return oPopup;
}
function FindLabel(oParent)
{ULSsa6:;
	var arrNodes=oParent ? oParent.childNodes : null;
	if (arrNodes)
		{
		for (var nIndex=0; nIndex < arrNodes.length; nIndex++)
			{
			var oNode=arrNodes[nIndex];
			if (oNode.nodeType !=1)
				continue;
			if (FIsIType(oNode, "label")) return oNode;
			}
		}
	return null;
}
function ShowRoot(oMaster, oParent, fForceRefresh, fFlipTop, yOffset)
{ULSsa6:;
	UpdateLevel(oMaster, 0);
	if (fForceRefresh)
		{
		oMaster._oContents=null;
		oMaster._oRoot=null;
		oMaster._nLevel=0;
		oMaster._arrPopup=new Array();
		oMaster._arrSelected=new Array();
		}
	else
		{
		oMaster._oRoot=oMaster._oContents;
		}
	var y=0;
	if (oParent) y+=oParent.offsetHeight;
	if (browseris.safari)
	{
		if (oParent.tagName=="TR" && oParent.childNodes.length > 0)
		{
			y+=(oParent.childNodes[0].offsetTop+oParent.childNodes[0].offsetHeight
				- oParent.offsetTop);
		}
	}
	if (yOffset) y+=yOffset;
	fFlipTop=fFlipTop !=false;
	MenuHtcInternal_Show(oMaster, oParent, y, fFlipTop);
}
function ShowSubMenu(oMaster, nLevel, oParent)
{ULSsa6:;
	if (!oParent) return;
	if (oParent.submenuRoot==null) return;
	UpdateLevel(oMaster, nLevel);
	oMaster._oRoot=oParent.submenuRoot;
	oMaster._nLevel=oMaster._nLevel+1;
	MenuHtcInternal_Show(oMaster, oParent, -1);
}
function ShowSubMenuEvnt(oMaster)
{ULSsa6:;
	if (oMaster !=null)
	{
		var oPopup=oMaster._arrPopup[oMaster._nLevel];
		if (oPopup)
		{
			oPopup.removeAttribute("timeoutID");
			ShowSubMenu(oMaster, oMaster._nLevel, oMaster._arrSelected[oMaster._nLevel]);
		}
	}
}
function SetShowSubMenuEvnt(oMaster)
{ULSsa6:;
	var oPopup=oMaster._arrPopup[oMaster._nLevel];
	if (oPopup)
	{
		ClearTimeOut("timeoutID");
		document.body.setAttribute("timeoutID", window.setTimeout(function(){ULSsa6:;ShowSubMenuEvnt(oMaster);}, 100));
	}
}
function ClearTimeOut(oAttribute)
{ULSsa6:;
	var id=document.body.getAttribute(oAttribute);
	if (id !=null)
	{
		window.clearTimeout(id);
	}
	document.body.removeAttribute(oAttribute);
}
function ClearShowSubMenuEvnt(oPopup)
{ULSsa6:;
	ClearTimeOut("timeoutID");
}
function GetEventSrcItem(oMaster, srcElement)
{ULSsa6:;
	var tag=null;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		tag="tr";
	else
	{
		if ((srcElement !=null) && FIStringEquals(srcElement.tagName, "div") && srcElement.className.indexOf("ms-MenuUIPopupInner") !=-1)
			return null;
		tag="li";
	}
	for (var oSrc=srcElement;
		oSrc && !FIStringEquals(oSrc.tagName, "body");
		oSrc=oSrc.parentNode)
	{
		if (FIStringEquals(oSrc.tagName, tag) &&
			oSrc.id.substring(0, oMaster._wzPrefixID.length)==oMaster._wzPrefixID)
		{
			return oSrc;
		}
	}
	return null;
}
function UpdateLevel(oMaster, nLevel)
{ULSsa6:;
	var oPopup;
	while (oMaster._nLevel > nLevel)
		{
		if (oMaster._arrPopup !=null)
			oPopup=oMaster._arrPopup[oMaster._nLevel];
		if (oPopup)
			{
			ClearShowSubMenuEvnt(oPopup);
			var oBackFrame=document.getElementById(oPopup._backgroundFrameId);
			if (oBackFrame !=null)
				oBackFrame.parentNode.removeChild(oBackFrame);
			oPopup.parentNode.removeChild(oPopup);
			}
		oMaster._arrPopup[oMaster._nLevel]=null;
		oMaster._arrSelected[oMaster._nLevel]=null;
		oMaster._oRoot=oMaster._oRoot.parentNode;
		oMaster._nLevel--;
		}
	if (oMaster._arrPopup !=null)
		oPopup=oMaster._arrPopup[oMaster._nLevel];
	if (oPopup) ClearShowSubMenuEvnt(oPopup);
}
function PopupMouseOver(e)
{ULSsa6:;
	var oPopup=GetEventPopup(e);
	if (oPopup !=null)
	{
		var oMaster=oPopup.master;
		var nLevel=oPopup.level;
		if (nLevel < 0) return;
		var oSrcElem=GetEventSrcItem(oMaster, GetEventSrcElement(e));
		if (oSrcElem)
		{
			if (oSrcElem !=oMaster._arrSelected[nLevel])
			{
				if (FIsIType(oSrcElem, "separator"))
					return;
				ToggleMenuItem(oMaster, nLevel, oSrcElem);
				if (FIsIType(oSrcElem, "submenu"))
					EngageSelection(oMaster, true, true, false);
			}
			else if (nLevel < oMaster._nLevel)
			{
				UnselectCurrentOption(oMaster);
			}
		}
		ClearTimeOutToHideMenu();
	}
}
function PopupMouseLeave(e)
{ULSsa6:;
	var oPopup;
	oPopup=GetEventPopup(e);
	if (oPopup !=null)
	{
		UnselectCurrentOption(oPopup.master);
		SetTimeOutToHideMenu();
	}
	return false;
}
function PopupMouseOverParent(e)
{ULSsa6:;
	if (g_menuHtc_lastMenu !=null)
	{
		ClearTimeOutToHideMenu();
		if (g_menuHtc_lastMenu._oParent !=null && g_menuHtc_lastMenu._oParent._onmouseover !=null && typeof(g_menuHtc_lastMenu._oParent._onmouseover)=="function")
		{
			g_menuHtc_lastMenu._oParent._onmouseover();
		}
	}
}
function PopupMouseLeaveParent(e)
{ULSsa6:;
	if (g_menuHtc_lastMenu !=null)
	{
		if (g_menuHtc_lastMenu._oParent !=null && g_menuHtc_lastMenu._oParent._onmouseout !=null && typeof(g_menuHtc_lastMenu._oParent._onmouseout)=="function")
		{
				g_menuHtc_lastMenu._oParent._onmouseout();
		}		
		SetTimeOutToHideMenu();		
	}
}
function ClearTimeOutToHideMenu()
{ULSsa6:;
	if (document.body.getAttribute("HideMenuTimeOut") !=null)
	{
		ClearTimeOut("HideMenuTimeOut");
	}
}
function SetTimeOutToHideMenu()
{ULSsa6:;
	ClearTimeOut("HideMenuTimeOut");
	document.body.setAttribute("HideMenuTimeOut", window.setTimeout(MenuHtc_hide, 5000));
}
function PopupMouseClick(e)
{ULSsa6:;
	var oPopup=GetEventPopup(e);
	var oMaster=oPopup.master;
	var nLevel=oPopup.level;
	if (nLevel < 0) return;
	var oItem=oMaster._arrSelected[nLevel];
	var oSrcItem=GetEventSrcItem(oMaster, GetEventSrcElement(e));
	if (oItem !=oSrcItem)
	{
		if(oSrcItem)
			oMaster._arrSelected[nLevel]=oSrcItem;		
	}
	UpdateLevel(oMaster, nLevel);
	var onExpand;
	var fExpand;
	if (browseris.nav)
	{
		fExpand=(e && e.target && e.target.className=="hierarchy");
		onExpand=(e && e.target && e.target.getAttribute("onExpand"));
	}
	else
	{
		fExpand=(e && e.srcElement && e.srcElement.className=="hierarchy");
		onExpand=(e && e.srcElement && e.srcElement.getAttribute("onExpand"));
	}	
	EngageSelection(oMaster, true, false, false, fExpand, onExpand );
}
function PopupKeyDown(e)
{ULSsa6:;
	var oPopup=GetEventPopup(e);
	var oMaster=oPopup.master;
	var nLevel=oPopup.level;
	if (nLevel < 0)
		return;
	var nKeyCode=GetEventKeyCode(e);
	var shiftKey=e.shiftKey;
	if (oMaster._fIsRtL)
		{
		if (nKeyCode==37) nKeyCode=39;
		else if (nKeyCode==39) nKeyCode=37;
		}
	if (nKeyCode==9) nKeyCode=!shiftKey ? 40 : 38;
	ClearShowSubMenuEvnt(oPopup);
	switch (nKeyCode)
		{
	case 38:	
		MoveMenuSelection(oMaster, -1);
		break;
	case 40:	
		MoveMenuSelection(oMaster, 1);
		break;
	case 37:	
	case 27:	
		CloseCurrentLevel(oMaster, nKeyCode==27);
		break;
	case 39:	
	case 13:	
		EngageSelection(oMaster, nKeyCode==13, false, true);
		break;
		}
	e.returnValue=false;
}
function SetNewId(obj)
{ULSsa6:;
	obj.id="msomenuid"+GetUniqueNumber();
	return obj.id;
}
function AssureId(obj)
{ULSsa6:;
	if (obj.id==null || obj.id=="")
		obj.id="msomenuid"+GetUniqueNumber();
	return obj.id;
}
function NavigateToMenu(oMaster)
{ULSsa6:;
	if (IsAccessibilityFeatureEnabledProxy())
		return;
	var oMenu=null;
	oMenu=oMaster._arrPopup[oMaster._nLevel].firstChild;
	AssureId(oMenu);
	try
	{		
		var oFirstItem=oMenu.firstChild.firstChild.firstChild;
		if (!(typeof(_fV4UI) !="undefined" && _fV4UI))
			oFirstItem.tabIndex=0;
		else
			oFirstItem=oFirstItem.getElementsByTagName("A")[0];
		if (oFirstItem !=null)
		{
			if (oFirstItem.setActive !=null)
				oFirstItem.setActive();
			else if (oFirstItem.focus !=null)
				oFirstItem.focus();
		}		
	}
	catch (e)
	{
	}
}
function ExecuteOnClick(fnOnClick, oMaster)
{ULSsa6:;
	try
	{
		if (browseris.safari)
		{
			if (FIStringEquals(typeof(fnOnClick), "string"))
				eval("var document=window.document; {"+fnOnClick+"}");
			else
				fnOnClick();
		}
		else
		{
			if (FIStringEquals(typeof(fnOnClick), "string"))
			{
				fnOnClick=new Function("event", "var document=window.document; {"+fnOnClick+"}");
			}
			var oTemp=window.document.body.appendChild(window.document.createElement("span"));
			oTemp.master=oMaster;
			oTemp.onclick=fnOnClick;
			var evt;
			var ctx=null;
			if (typeof(currentCtx) !='undefined' && currentCtx !=null)
				ctx=currentCtx;
			else if (typeof(ctxFilter) !='undefined' && ctxFilter !=null)
					ctx=ctxFilter;
			if (browseris.ie)
				evt={ "srcElement" : oTemp , "fakeEvent" : 1, "currentCtx" : ctx};
			else
				evt={ "target" : oTemp , "fakeEvent" : 1, "currentCtx" : ctx};			
			oTemp.onclick(evt);
			oTemp.parentNode.removeChild(oTemp);
		}
	}
	catch (e)
	{
	}
}
function EngageSelection(oMaster, fDoSelection, fDelayExpandSM, fEnterSM, fExpand, fCommand)
{ULSsa6:;
	var oItem=oMaster._arrSelected[oMaster._nLevel];
	if (!oItem || oItem.optionDisabled) return;
	if (FIsIType(oItem, "submenu"))
	{
		if (fDelayExpandSM)
		{
			SetShowSubMenuEvnt(oMaster);
		}
		else
		{
			ShowSubMenu(oMaster, oMaster._nLevel, oItem);
			if (fEnterSM) MoveMenuSelection(oMaster, 1);
		}
	}
	else if (fDoSelection)
	{
		var fEnabled=oItem.getAttribute("enabled");
		if (fEnabled !="false")
		{
			if (!fExpand)
			{
				var fnOnClick=oItem.getAttribute("onMenuClick");
				if (fnOnClick)
				{
					HideMenu(oMaster, 1);
					ExecuteOnClick(fnOnClick, oMaster);
					HideMenu(oMaster, 2);
				}
			}
			else
			{
				eval(fCommand);
			}
		}
	}
}
function CloseCurrentLevel(oMaster, fAllowHideRoot)
{ULSsa6:;
	if (oMaster._nLevel > 0)
	{
		UpdateLevel(oMaster, oMaster._nLevel - 1);
		var obj=oMaster._arrSelected[oMaster._nLevel];
		if (obj !=null && obj.onclick !=null)
			obj.onclick=obj._onclick;
		if (obj !=null)
		{
			if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
			{
				if (browseris.nav)
				{
					obj=obj.firstChild.firstChild.firstChild.firstChild.firstChild.nextSibling.firstChild.firstChild;
					if (obj.focus !=null)
						obj.focus();
				}
				else
				{
					if (obj.focus !=null)
						obj.focus();
				}
			}
			else
			{
				obj=obj.getElementsByTagName("a")[0];
				if (obj !=null)
				{	
					if (obj.setActive !=null)
					{
						obj.setActive();
					}
					else
			 		{
						if (obj.focus !=null)
							obj.focus();
					}
				}
			}
		}
	}
	else if (fAllowHideRoot)
	{
		HideMenu(oMaster);
		var oParent=oMaster._oParent;
		while (oParent !=null &&
			oParent.tagName=="SPAN" &&
			oParent.getAttribute("contentEditable")=="true")
		{
			oParent=oParent.parentElement;
		}
		if (oParent !=null)
		{
			var focusElement=oParent;
			var foastr=oParent.getAttribute("foa");
			if (foastr !=null)
			{
				var foa=null;
				foa=eval(foastr);
				if(foa==null)
				{
					foa=byid(foastr);
				}
				if (foa !=null)
				{
					focusElement=foa;
				}
			}
			else
			{
				if (focusElement.tagName !="A")
				{
					var anchorList=focusElement.getElementsByTagName("a");
					var anchorListLen=anchorList.length;
					if (anchorListLen > 0)
						focusElement=anchorList[anchorListLen-1];
				}
			}
			if (focusElement !=null)
			{
				if (focusElement.setActive !=null)
				{
					focusElement.setActive();
				}
				else if (focusElement.focus !=null)
				{
					focusElement.focus();
				}
			}
		}
	}
}
function UnselectCurrentOption(oMaster)
{ULSsa6:;
	if (oMaster._nLevel >=0)
		{
		var oItem=oMaster._arrSelected[oMaster._nLevel];
		if (FIsIType(oItem, "option"))
			{
			UnselectItem(oItem);
			oMaster._arrSelected[oMaster._nLevel]=null;
			}
		}
}
function MakeID(oMaster, nLevel, nIndex)
{ULSsa6:;
	return oMaster._wzPrefixID+"_"+nLevel+"_"+nIndex;
}
function GetItem(oMaster, nLevel, nIndex)
{ULSsa6:;
	var oPopup=oMaster._arrPopup[nLevel];
	return oPopup ? document.getElementById(MakeID(oMaster, nLevel, nIndex)) : null;
}
function MoveMenuSelection(oMaster, iDir)
{ULSsa6:;
	var nIndex=-1;
	var nNumItems=oMaster._oRoot.childNodes.length;
	var oSelected=oMaster._arrSelected[oMaster._nLevel];
	if (oSelected)
	{
		var wzSelectedID=oSelected ? oSelected.id : null;
		if (wzSelectedID)
		{
			var nCurIndex=parseInt(wzSelectedID.substring(wzSelectedID.lastIndexOf("_")+1, wzSelectedID.length));
			nIndex=(nCurIndex+nNumItems+iDir) % nNumItems;
		}
	}
	if (nIndex < 0)
		nIndex=iDir > 0 ? 0 : (nNumItems - 1);
	var oItem;
	var nIndexStart=nIndex;
	do
	{
		oItem=GetItem(oMaster, oMaster._nLevel, nIndex);
		nIndex=(nIndex+nNumItems+iDir) % nNumItems;
	}
	while (nIndex !=nIndexStart &&
			 (!oItem || oItem.style.display=="none" ||
			  !(FIsIType(oItem, "option") || FIsIType(oItem, "submenu"))));
	ToggleMenuItem(oMaster, oMaster._nLevel, oItem);
}
function ToggleMenuItem(oMaster, nLevel, oItem)
{ULSsa6:;
	var oOld=oMaster._arrSelected[nLevel];
	if (!oItem || (oOld && oItem.id==oOld.id)) return;
	if (oOld)
	{
		UnselectItem(oOld);
		oOld.onkeydown=null;
		oOld.onmousedown=null;
		oOld.onmouseover=null;
		oOld.onmouseout=null;
		oOld.oncontextmenu=null;
	}
	UpdateLevel(oMaster, nLevel);
	SelectItem(oItem);
	oMaster._arrSelected[nLevel]=oItem;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		oItem.tabIndex=0;
		if (oItem.setActive !=null)
			oItem.setActive();
		else if (oItem.focus !=null)
			oItem.focus();
	}
	else	
	{
		var oItemAnchor=oItem.firstChild.firstChild;
		if (oItemAnchor !=null)
		{
			if (oItemAnchor.setActive !=null)
				oItemAnchor.setActive();
			else if (oItemAnchor.focus !=null)
				oItemAnchor.focus();
		}
	}
}
function SelectItem(oItem)
{ULSsa6:;
	if (!oItem) return;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		var oItemTableCell=oItem.firstChild;
		var oItemTable=oItemTableCell.firstChild;
		if (oItemTableCell.className=="ms-MenuUIItemTableCellCompact")
			oItemTableCell.className="ms-MenuUIItemTableCellCompactHover";	
		else
			oItemTableCell.className="ms-MenuUIItemTableCellHover";
		oItemTable.className="ms-MenuUIItemTableHover";
	}
	else
	{
		var oDiv=oItem.firstChild;
		if (oDiv.className.indexOf("ms-MenuUISeparator")==-1)
		{
			oDiv.className="ms-MenuUIULItemHover";
		}
	}
}
function UnselectItem(oItem)
{ULSsa6:;
	if (!oItem) return;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		var oItemTableCell=oItem.firstChild;
		var oItemTable=oItemTableCell.firstChild;
		if (oItemTableCell.className=="ms-MenuUIItemTableCellCompactHover")
			oItemTableCell.className="ms-MenuUIItemTableCellCompact";
		else
			oItemTableCell.className="ms-MenuUIItemTableCell";
		oItemTable.className="ms-MenuUIItemTable";
	}
	else
	{
		var oDiv=oItem.firstChild;
		if (oDiv.className.indexOf("ms-MenuUISeparator")==-1)
		{
			oDiv.className="ms-MenuUIULItem";
		}
	}
}
function SetImageSize(oMaster, oImg, oSize)
{ULSsa6:;
	if (oSize==null)
	{
		if (oMaster._fLargeIconMode)
			oSize=32;
		else
			oSize=16;
	}
	oImg.width=oSize;
	oImg.height=oSize;
}
function CreateMenuOption(oMaster, oMenuitem, oNode, wzID, wzHtml)
{ULSsa6:;
	var MenuTagArray=new Object();
	if (!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		MenuTagArray.icon=new MenuTag("td", null);
		MenuTagArray.label=new MenuTag("td", null);
		MenuTagArray.accKey=new MenuTag("td", null);
		MenuTagArray.arrow=new MenuTag("td", null);
	}
	else
	{
		MenuTagArray.icon=new MenuTag("span", null);
		MenuTagArray.label=new MenuTag("span", null);
		MenuTagArray.accKey=new MenuTag("span", null);
		MenuTagArray.arrow=new MenuTag("span", null);
	}
	var oAnchor=null;
	var oIcon=CreateMenuTag(MenuTagArray.icon);
	var oLabel=CreateMenuTag(MenuTagArray.label);
	var oAccKey=CreateMenuTag(MenuTagArray.accKey);
	var oArrow=CreateMenuTag(MenuTagArray.arrow);
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		oMenuitem.appendChild(oIcon);
		oMenuitem.appendChild(oLabel);
		oMenuitem.appendChild(oAccKey);
		oMenuitem.appendChild(oArrow);
	}
	else
	{
		oAnchor=document.createElement("a");
		oAnchor.className="ms-MenuUIULLink";
		oAnchor.id=wzID+"_"+"Anchor";
		oAnchor.appendChild(oIcon);
		oAnchor.appendChild(oLabel);
		oAnchor.appendChild(oAccKey);
		oAnchor.appendChild(oArrow);
		if(!oMaster._fIsRtL)
			oAccKey.style.cssFloat="left";
		else
			oAccKey.style.cssFloat="right";
		oAccKey.style.width="auto";
		oAnchor.href="javascript:;";
		oAnchor.setAttribute("onclick", "return false;");
	}
	if (oMaster._fLargeIconMode)
		oIcon.className=!oMaster._fIsRtL ? "ms-MenuUIIconLarge" : "ms-MenuUIIconLargeRtl";
	else
		oIcon.className=!oMaster._fIsRtL ? "ms-MenuUIIcon" : "ms-MenuUIIconRtL";
	oIcon.align="center";
	if (oMaster._fCompactItemsWithoutIcons && !oNode.getAttribute("iconSrc"))
		oLabel.className=!oMaster._fIsRtL ? "ms-menuuilabelcompact" : "ms-menuuilabelcompactRtl";
	else
		oLabel.className=!oMaster._fIsRtL ? "ms-MenuUILabel" : "ms-MenuUILabelRtL";
	oAccKey.className="ms-MenuUIAccessKey";
	oArrow.className="ms-MenuUISubmenuArrow";
	if (!oMaster._fLargeIconMode)
	{
		oLabel.style.whiteSpace="nowrap";
	}
	oIcon.style.whiteSpace="nowrap";
	oAccKey.style.whiteSpace="nowrap";
	oArrow.style.whiteSpace="nowrap";
	oArrow.style.display="none";
	oLabel.id=oNode.id;
	if (oNode.getAttribute("enabled")=="false")
	{
		oMenuitem.disabled=true;
		if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
			oLabel.className+=" ms-MenuUIItemTableCellDisabled";
	}
	var wzIconSrc=null, wzIconAlt=null;
	if (oNode.getAttribute("checked")=="true")
	{
		wzIconSrc=oMaster._wzChkMrkPath;
		wzIconAlt="*";
	}
	else
	{
		wzIconSrc=EvalAttributeValue(oNode, "iconSrc", "iconScript");
		wzIconAlt=oNode.getAttribute("iconAltText");
	}
	var innerHtml;
	if (wzHtml)
		innerHtml=wzHtml;
	else
		innerHtml="";
	var sText=EvalAttributeValue(oNode, "text", "textScript");
	if ((sText==null) || (sText==""))
	{
		var innerNode=oNode.firstChild;
		if ((innerNode !=null) && (innerNode.nodeType==3))
			sText=innerNode.nodeValue;
	}
	var sDescription=EvalAttributeValue(oNode, "description", "descriptionScript");
	var oMenuItemBody=null;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		oMenuItemBody=document.createElement("div");
	if (sDescription !=null && oMaster._fLargeIconMode)
	{
		var oTextSpan=document.createElement("span");
		var oTextNode=document.createTextNode(sText);
		var oBr=document.createElement("br");
		var oDescSpan=document.createElement("span");
		var oDescNode=document.createTextNode(sDescription);
		oTextSpan.style.whiteSpace="normal";
		oDescSpan.className="ms-menuitemdescription";
		oDescSpan.style.whiteSpace="normal";
		if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		{
			oMenuItemBody.appendChild(oTextSpan);
			oTextSpan.appendChild(oTextNode);
			oMenuItemBody.appendChild(oBr);
			oMenuItemBody.appendChild(oDescSpan);
			oDescSpan.appendChild(oDescNode);
		}
		else
		{
			oLabel.appendChild(oTextSpan);
			oTextSpan.appendChild(oTextNode);			
			oLabel.appendChild(oBr);
			oLabel.appendChild(oDescSpan);
			oDescSpan.appendChild(oDescNode);
		}
	}
	else if (sText !=null)
	{
		var oTextSpan=document.createElement("span");
		var hierarchy=oNode.getAttribute("hierarchy");
		if (hierarchy !=null)
		{
			var myTextSpan=document.createElement("span");
			myTextSpan.setAttribute("style","white-space: nowrap;");
			var command=oNode.getAttribute("onExpand");
			if (command !=null)
			{
				myTextSpan.setAttribute("onExpand", command);
			}
			myTextSpan.className="hierarchy";
			if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
			{
				oMenuItemBody.appendChild(myTextSpan);
				myTextSpan.innerHTML=hierarchy;
				oTextSpan.setAttribute("style","white-space: nowrap;");
				oMenuItemBody.appendChild(oTextSpan);
				oTextSpan.innerHTML=sText;
			}
			else
			{
				oLabel.appendChild(myTextSpan);
				myTextSpan.innerHTML=hierarchy;
				oTextSpan.setAttribute("style","white-space: nowrap;");
				oLabel.appendChild(oTextSpan);
				oTextSpan.innerHTML=sText;
			}
		}
		else
		{
			var oTextNode=document.createTextNode(sText);
			oTextSpan.setAttribute("style","white-space: nowrap;");
			if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
				oMenuItemBody.appendChild(oTextSpan);
			else
				oLabel.appendChild(oTextSpan);
			oTextSpan.appendChild(oTextNode);
		}
	}
	var htmlSpan=document.createElement("span");
	htmlSpan.innerHTML=innerHtml;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		oMenuItemBody.appendChild(htmlSpan);
	else
		oLabel.appendChild(htmlSpan);
	var wzIconId=wzID+"_"+"ICON";
	var oImg=document.createElement("img");
	oImg.className="ms-MenuUIULImg";
	SetImageSize(oMaster, oImg);
	oIcon.appendChild(oImg);
	oImg.id=wzIconId;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		var oImgLbl=document.createElement("LABEL");
		oLabel.appendChild(oImgLbl);
		oImgLbl.htmlFor=wzIconId;
		oImgLbl.appendChild(oMenuItemBody);
	}
	if (wzIconSrc)
	{
		oImg.src=wzIconSrc;
		oImg.alt=wzIconAlt ? wzIconAlt : "";
		oImg.title=wzIconAlt ? wzIconAlt : "";
	}
	else
	{
		oImg.src="/_layouts/images/blank.gif";
		oImg.alt="";
		oImg.title="";
	}
	var wzAccKey=oNode.getAttribute("accessKeyText");
	if (wzAccKey)
		oAccKey.innerHTML=wzAccKey;
	else
		oAccKey.style.display="none";
	SetIType(oMenuitem, "option");
	if ((typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		oMenuitem.appendChild(oAnchor);
	}
}
function CreateMenuSeparator(oMaster, oMenuitem)
{ULSsa6:;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		var oCell=document.createElement("td");
		var oDiv=document.createElement("div");
		oMenuitem.appendChild(oCell);
		oCell.appendChild(oDiv);
		if (oMaster._fLargeIconMode)
			oDiv.className=!oMaster._fIsRtL ? "ms-MenuUISeparatorLarge" : "ms-MenuUISeparatorLargeRtl";
		else
			oDiv.className=!oMaster._fIsRtL ? "ms-MenuUISeparator" : "ms-MenuUISeparatorRtL";
		oDiv.innerHTML="&nbsp;";
	}
	else
	{
		if (oMaster._fLargeIconMode)
			oMenuitem.className=!oMaster._fIsRtL ? "ms-MenuUISeparatorLarge" : "ms-MenuUISeparatorLargeRtl";
		else
			oMenuitem.className=!oMaster._fIsRtL ? "ms-MenuUISeparator" : "ms-MenuUISeparatorRtL";
		oMenuitem.innerHTML="&nbsp;";
	}
	SetIType(oMenuitem, "separator");
}
function CreateSubmenu(oMaster, oMenuitem, oNode, wzID)
{ULSsa6:;
	var oLabelNode=FindLabel(oNode);
	CreateMenuOption(oMaster, oMenuitem, oNode, wzID, oLabelNode ? oLabelNode.innerHTML : null);
	var oArrow=null;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		oArrow=oMenuitem.childNodes[3];
	else
		oArrow=oMenuitem.childNodes[0].childNodes[3];	
	oArrow.style.display="inline";
	var oArrowImg=document.createElement("img");
	oArrowImg.className="ms-MenuUIULImg";
	SetImageSize(oMaster, oArrowImg, 16);
	oArrow.appendChild(oArrowImg);
	oArrowImg.src=!oMaster._fIsRtL ? oMaster._wzMArrPath : oMaster._wzMArrPathRtL;
	oArrowImg.alt=L_SubMenu_Text;
	oArrowImg.title="";
	SetIType(oMenuitem, "submenu");
	oMenuitem.submenuRoot=oNode;
}
function MergeAttributes(oTarget, oSource)
{ULSsa6:;
	if (browseris.nav || oTarget.mergeAttributes==null)
	{
		var oAttributes=oSource.attributes;
		for (var i=0; i < oAttributes.length; i++)
		{
			var oAttrib=oAttributes[i];
			if (oAttrib !=null &&
				oAttrib.specified &&
				oAttrib.nodeName !="id" &&
				oAttrib.nodeName !="ID" &&
				oAttrib.nodeName !="name")
			{
				oTarget.setAttribute(oAttrib.nodeName, oAttrib.nodeValue);
			}
		}
		if (oSource.getAttribute("type") !=null)
			oTarget.setAttribute("type", oSource.getAttribute("type"));
		if (oSource.submenuRoot !=null)
			oTarget.submenuRoot=oSource.submenuRoot;
	}
	else
	{
		oTarget.mergeAttributes(oSource);
	}
}
function CreateMenuItem(oMaster, oNode, wzID, wzHtml)
{ULSsa6:;
	if (FIsIType(oNode, "label")) return;
	var MenuTagArray=new Object();
	if (!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		MenuTagArray.menuitem=new MenuTag("tr", null);
	}
	else
	{
		MenuTagArray.menuitem=new MenuTag("div", "ms-MenuUIULItem");
	}
	var oMenuitem=CreateMenuTag(MenuTagArray.menuitem);
	MergeAttributes(oMenuitem, oNode);
	if (FIsIType(oNode, "separator"))
	{
		if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
		{
			CreateMenuSeparator(oMaster, oMenuitem);
			return oMenuitem;
		}
		else
		{
			var oLi=document.createElement("li");
			MergeAttributes(oLi, oMenuitem);
			CreateMenuSeparator(oMaster, oMenuitem);
			oLi.appendChild(oMenuitem);
			oLi.id=wzID;
			return oLi;
		}
	}
	if (!GetIType(oNode)) SetIType(oNode, "option");
	var oFmtTableRow=null;
	var oFmtTableCell=null;
	var oFmtTable=null;
	var oFmtTableBody=null;
	var oLi=null;
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		oFmtTableRow=document.createElement("tr");
		oFmtTableCell=document.createElement("td");
		oFmtTable=document.createElement("table");
		oFmtTableBody=document.createElement("tbody");
		oFmtTableRow.appendChild(oFmtTableCell);
		oFmtTableCell.appendChild(oFmtTable);
		oFmtTable.appendChild(oFmtTableBody);
		oFmtTableBody.appendChild(oMenuitem);
		if (oMaster._fCompactItemsWithoutIcons && !oNode.getAttribute("iconSrc"))
			oFmtTableCell.className="ms-MenuUIItemTableCellCompact";
		else
			oFmtTableCell.className="ms-MenuUIItemTableCell";
		oFmtTable.className="ms-MenuUIItemTable";
		oFmtTable.width="100%";
		oFmtTable.cellSpacing=0;
		oFmtTable.cellPadding=0;
		if (oMenuitem.disabled==true ||oMenuitem.getAttribute("enabled")=="false")
			oFmtTableCell.className+=" ms-MenuUIItemTableCellDisabled";
	}
	else
	{
		oLi=document.createElement("li");
		oLi.appendChild(oMenuitem);
	}
	if (FIsIType(oNode, "submenu"))
		CreateSubmenu(oMaster, oMenuitem, oNode, wzID);
	else if (FIsIType(oNode, "option"))
		CreateMenuOption(oMaster, oMenuitem, oNode, wzID, wzHtml);
	if (oMenuitem.disabled==true ||
		oMenuitem.getAttribute("enabled")=="false")
	{
		oMenuitem.disabled=false;
		oMenuitem.className+=" ms-MenuUIDisabled";
		oMenuitem.disabled=false;
		var childLen=oMenuitem.childNodes.length;
		for (var nIndex=0; nIndex < childLen; nIndex++)
		{
			var childNode=oMenuitem.childNodes[nIndex];
			if (childNode.nodeType !=1 || childNode.tagName=="A")
				continue;
			childNode.disabled=true;
		}
		oMenuitem.optionDisabled=true;
	}
	if(!(typeof(_fV4UI) !="undefined" && _fV4UI))
	{
		MergeAttributes(oFmtTableRow, oMenuitem);
		if (oMenuitem.optionDisabled !=null)
			oFmtTableRow.optionDisabled=oMenuitem.optionDisabled;
		oFmtTableRow.id=wzID;
		SetIType(oFmtTableRow, GetIType(oMenuitem));
		return oFmtTableRow;
	}
	else
	{
		MergeAttributes(oLi, oMenuitem);
		if (oMenuitem.optionDisabled !=null)
			oLi.optionDisabled=oMenuitem.optionDisabled;
		oLi.id=wzID;	
		SetIType(oLi, GetIType(oMenuitem));
		return oLi;
	}
}
function GetItems(oMaster)
{ULSsa6:;
	if (!oMaster._oContents) PrepContents(oMaster);
	return oMaster._oContents.childNodes;
}
function GetIType(oItem)
{ULSsa6:;
	return oItem ? oItem.getAttribute("type") : null;
}
function FIsIType(oItem, wzType)
{ULSsa6:;
	return FIStringEquals(GetIType(oItem), wzType);
}
function SetIType(oItem, wzType)
{ULSsa6:;
	if (oItem) oItem.setAttribute("type", wzType);
}
function FIStringEquals(wzX, wzY)
{ULSsa6:;
	return wzX !=null && wzY !=null && wzX.toLowerCase()==wzY.toLowerCase();
}
function RenderAccessibleMenu(oMaster, fForceRefresh)
{ULSsa6:;
	if (fForceRefresh)
	{
		oMaster._oContents=null;
		oMaster._oRoot=null;
		oMaster._nLevel=0;
		oMaster._arrPopup=new Array();
		oMaster._arrSelected=new Array();
	}
	else
	{
		oMaster._oRoot=oMaster._oContents;
	}
	if (!oMaster._oContents) PrepContents(oMaster);
	if (!oMaster._oContents) return;
	if (!oMaster._oRoot)
	{
		oMaster._nLevel=0;
		oMaster._oRoot=oMaster._oContents;
	}
	FixUpMenuStructure(oMaster);
	var menuDir=oMaster._fIsRtL ? "rtl" : "ltr";
	g_menuHtc_html="<html dir='"+menuDir+"'><head><title>"+L_AccessibleMenu_Text+"</title></head><body><ul id='root'>";
	RenderMenuLevel(oMaster, oMaster._oRoot, true);
	g_menuHtc_html=g_menuHtc_html+"</ul></body></html>";
	oMaster._accessibleMenuInProgress=true;
	var oNewWindow=window.open("/_layouts/blank.htm", "_blank", "status=no,toolbar=no,menubar=no,location=no");	
	oMaster._accessibleMenu=oNewWindow;
	oNewWindow.document.write(g_menuHtc_html);
	oNewWindow.document.close();
		oNewWindow.onunload=MenuHtc_hide;
	oNewWindow.focus();
}
function CloseAccessibleMenu(oMaster, n)
{ULSsa6:;
	if (n==null)
		n=0;
	if (oMaster !=null)
	{
		oMaster._accessibleMenuInProgress=false;
		if (n==0 || n==1)
		{
			if (oMaster._accessibleMenu !=null)
			{
				oMaster._accessibleMenu.close();
				try
				{
					if (oMaster._accessibleMenu.opener !=null)
						oMaster._accessibleMenu.opener.focus();					
				}
				catch(e)
				{
				}
				oMaster._accessibleMenu=null;
			}
		}
		if (n==0 || n==2)
		{
			if (oMaster._onDestroy !=null)
			{
				oMaster._onDestroy();
				oMaster._onDestroy=null;
			}
		}
	}
}
function GetMenuItemText(oMaster, oNode, s)
{ULSsa6:;
	if (s=="")
	{
		s=EvalAttributeValue(oNode, "text", "textScript");
		var description=EvalAttributeValue(oNode, "description", "descriptionScript");
		if (description !=null &&
			description !="" &&
			oMaster._fLargeIconMode)
		{
			if (s !="")
				s=s+": ";
			s=s+description;
		}
	}
	if (oNode.getAttribute("checked")=="true")
		s="* "+s;
	if (oNode.title !=null && oNode.title !="")
		s=s+": "+oNode.title;
	return s;
}
function GetMenuItemEnabled(oNode, fEnabled)
{ULSsa6:;
	if (!fEnabled)
		return false;
	if (oNode.getAttribute("enabled")=="false")
		return false;
	if (oNode.getAttribute("disabled") !=null && oNode.getAttribute("disabled") !="")
		return false;
	return true;
}
var g_menuHtc_html;
function RenderMenuLevel(oMaster, oRoot, fEnabled)
{ULSsa6:;
	for (var nIndex=0; nIndex < oRoot.childNodes.length; nIndex++)
	{
		var oNode=oRoot.childNodes[nIndex];
		if (oNode.nodeType !=1)
			continue;
		if (oNode.style.display=="none")
			continue;
		if (FIsIType(oNode, "option"))
		{
			var s=GetMenuItemText(oMaster, oNode, oNode.innerHTML.trim());
			if (!GetMenuItemEnabled(oNode, fEnabled))
			{
				g_menuHtc_html=g_menuHtc_html+"<li><span id=\""
+oNode.id+"\">"
+s+"</span></li>";
			}
			else
			{
				g_menuHtc_html=g_menuHtc_html+"<li><a href=\"#\" id=\""
+oNode.id+"\" "
+"onMenuClick"
+"=\""
+oNode.getAttribute("onMenuClick")
+"\" onclick=\""
+"javascript:opener.ExecuteOnAccessibleClick(this.getAttribute('"+"onMenuClick"+"')); return false;"
+"\">"
+s
+"</a></li>";
			}
		}
		else if (FIsIType(oNode, "submenu"))
		{
			var s=GetMenuItemText(oMaster, oNode, "");
			g_menuHtc_html=g_menuHtc_html+"<li><span id=\""+oNode.id+"\">"+s;
			for (var n=0; n < oNode.childNodes.length; n++)
			{
				var oLabelNode=oNode.childNodes[n];
				if (oLabelNode.nodeType !=1)
					continue;
				if (oLabelNode.style.display=="none")
					continue;
				if (FIsIType(oLabelNode, "label"))
				{
					g_menuHtc_html=g_menuHtc_html+" "+oLabelNode.innerHTML;
					break;
				}
			}
			g_menuHtc_html=g_menuHtc_html+"</span><ul>";
			RenderMenuLevel(oMaster, oNode, GetMenuItemEnabled(oNode, fEnabled));
			g_menuHtc_html=g_menuHtc_html+"</ul></li>";
		}
	}
}
function ExecuteOnAccessibleClick(fnOnClick)
{ULSsa6:;
	var oMaster=g_menuHtc_lastMenu;
	if (oMaster !=null)
	{
		CloseAccessibleMenu(oMaster, 1);
		ExecuteOnClick(fnOnClick, oMaster);
		CloseAccessibleMenu(oMaster, 2);
	}
}
function FIsIHidden(oItem)
{ULSsa6:;
	if (oItem)
	{
		var hiddenFunc=oItem.getAttribute("hidden");
		if (!hiddenFunc) return false;
		return eval(hiddenFunc);
	}
	else
		return false;
}
function EvalAttributeValue(oNode, sAttribute1, sAttribute2)
{ULSsa6:;
	var result=oNode.getAttribute(sAttribute2);
	if (result !=null &&
		result.toLowerCase().indexOf("javascript:")==0)
	{
		result=eval(result.substring(11));
		if (result !=null && result !="")
			return result;
	}
	var result=oNode.getAttribute(sAttribute1);
	if (result==null)
		return "";
	return result;
}
var MMU_chDelim=",";
var MMU_chDelimEnc="%2c";
var MMU_postbackPrefix="javascript:__doPostBack(";
var MMU_chDelim2="%";
var MMU_chDelim2Enc="%25";
function MHash_New()
{ULSsa6:;
	var oMaster=new Object();
	oMaster._keys=new Array();
	oMaster._values=new Array();
	return oMaster;
}
function MHash_Add(oMaster, oKey, oValue)
{ULSsa6:;
	oMaster._keys.push(oKey);
	oMaster._values.push(oValue);
}
function MHash_Count(oMaster)
{ULSsa6:;
	return oMaster._keys.length;
}
function MHash_Keys(oMaster)
{ULSsa6:;
	return oMaster._keys;
}
function MHash_Values(oMaster)
{ULSsa6:;
	return oMaster._values;
}
function MHash_Exists(oMaster, oKey)
{ULSsa6:;
	for (var i=0; i < oMaster._keys.length; i++)
	{
		if (oMaster._keys[i]==oKey)
			return true;
	}
	return false;
}
function MHash_Item(oMaster, oKey)
{ULSsa6:;
	for (var i=0; i < oMaster._keys.length; i++)
	{
		if (oMaster._keys[i]==oKey)
			return oMaster._values[i];
	}
	return null;
}
var MMU_reDelimEnc=new RegExp(MMU_chDelimEnc, "g");
var MMU_reDelim2Enc=new RegExp(MMU_chDelim2Enc, "g");
var MMU_reDelimDec=new RegExp(MMU_chDelim, "g");
var MMU_reDelim2Dec=new RegExp(MMU_chDelim2, "g");
function MMU_EncVal(strDec)
{ULSsa6:;
	return strDec.replace(MMU_reDelimDec, MMU_chDelimEnc).replace(MMU_reDelim2Dec, MMU_chDelim2Enc);
}
function MMU_DecVal(strEnc)
{ULSsa6:;
	return strEnc.replace(MMU_reDelim2Enc, MMU_chDelim2).replace(MMU_reDelimEnc, MMU_chDelim);
}
function MMU_ParseNV(rgnv)
{ULSsa6:;
	var dictNV=MHash_New();
	var rgstrNV=rgnv.split(MMU_chDelim);
	if (rgstrNV !=null)
	{
		var i;
		for (i=0; i < rgstrNV.length; i++)
		{
			var strNV=rgstrNV[i];
			var iEq=strNV.indexOf("=");
			if (iEq==0)
			{
				continue;
			}
			var name=null;
			var value=null;
			if (iEq < 0)
			{
				name=strNV;
			}
			else
			{
				name=strNV.substr(0, iEq);
				if (iEq < strNV.length - 1)
				{
					value=MMU_DecVal(strNV.substr(iEq+1));
				}
				else
				{
					value="";
				}
			}
			MHash_Add(dictNV, name, value);
		}
	}
	return dictNV;
}
function MMU_ParseNVAttr(elem, attr)
{ULSsa6:;
	var val=elem.getAttribute(attr);
	if (val==null && elem.childNodes.length > 0 && elem.childNodes[0].nodeType==1)
	{
		val=elem.childNodes[0].getAttribute(attr);
	}
	if (val==null)
	{
		return MHash_New();
	}
	return MMU_ParseNV(val);
}
function MMU_ResetMenuState(menu, dis, hid, chk, tokval)
{ULSsa6:;
	var i;
	for (i=0; i < menu.childNodes.length; i++)
	{
		var mnu=menu.childNodes[i];
		if (mnu.nodeType !=1)
			continue;
		var mnuId=mnu.getAttribute("id");
		if ((mnu !=null) && (mnuId !=null) && (mnuId.length > 0))
		{
			if (mnu.childNodes.length > 0)
			{
				MMU_ResetMenuState(mnu, dis, hid, chk, tokval);
				continue;
			}
			if (MHash_Exists(hid, mnuId))
			{
				mnu.style.display="none";
			}
			else
			{
				mnu.style.display="";
				var enabledOverride=mnu.getAttribute("enabledOverride");
				if ((enabledOverride !=null) && (enabledOverride.length >0))
				{
					mnu.setAttribute("enabled", enabledOverride, 0);
				}
				else
				{
					if (MHash_Exists(dis, mnuId))
					{
						mnu.setAttribute("enabled", "false", 0);
					}
					else
					{
						mnu.setAttribute("enabled", "true", 0);
						if (MHash_Exists(chk, mnuId))
						{
							mnu.setAttribute("checked", "true", 0);
						}
						else
						{
							mnu.setAttribute("checked", "false", 0);
						}
					}
				}
			}
			MMU_ReplTokValAttr(mnu, "onMenuClick", tokval);
			MMU_ReplTokValAttr(mnu, "text", tokval);
			MMU_ReplTokValAttr(mnu, "description", tokval);
			MMU_ReplTokValVal(mnu, tokval)
		}
	}
}
function MMU_ReplTokValAttr(elem, attr, tokval)
{ULSsa6:;
	var val=elem.getAttribute(attr);
	var orig=elem.getAttribute(attr+"_Original");
	if ((val !=null) && (orig==null) && (MHash_Count(tokval) > 0))
	{
		elem.setAttribute(attr+"_Original", val, 0);
	}
	else if ((val !=null) && (orig !=null) && (val !=orig))
	{
		val=orig;
	}
	if ((val==null) || (val.length <=0))
	{
		return;
	}
	var newVal=MMU_ReplTokVal(val,  tokval);
	if (newVal !=val)
	{
		elem.setAttribute(attr, newVal, 0);
	}
}
function MMU_ReplTokValVal(item, tokval)
{ULSsa6:;
	if(item.nextSibling==null)
	{
		return;
	}
	var val=item.nextSibling.nodeValue;
	var orig=item.getAttribute("valOrig");
	if ((val !=null) && (orig==null) && (MHash_Count(tokval) > 0))
	{
		orig=val;
		item.setAttribute("valOrig", orig, 0);
	}
	else if ((val !=null) && (orig !=null) && (val !=orig))
	{
		val=orig;
	}
   var newVal=MMU_ReplTokVal(val,  tokval);
	if ((val !=null) && (newVal !=null) && (newVal !=val))
	{
		item.nextSibling.nodeValue=newVal;
	}
}
function MMU_ReplTokVal(toFix, tokval)
{ULSsa6:;
	if ((toFix !=null) && (toFix.indexOf("%") >=0) && (tokval !=null) && (MHash_Count(tokval) > 0))
	{
		var toks=MHash_Keys(tokval);
		var vals=MHash_Values(tokval);
		var i;
		for (i=0; i < toks.length; i++)
		{
			var tok=toks[i];
			var val=vals[i];
			toFix=toFix.replace("%"+tok+"%", val);
		}
	}
   return toFix;
}
var g_MMU_HighlightedEcbTable=null;
var g_MMU_HighlightedEcbTableOpen=null;
var g_MMU_OpenTimeoutHandle=null;
function MMU_Open(menu, ecbLink, e, fAlignRight, alignId, delay)
{ULSsa6:;
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSMMUOpenStart);
	try
	{
		if ((menu==null) || (ecbLink==null))
		{
			return;
		}
		if ((ecbLink.getAttribute("suppressBubbleIfPostback") !=null) && (e !=null) && (e.srcElement !=null) && (e.srcElement.href !=null) &&
			(e.srcElement.href.substr(0, MMU_postbackPrefix.length)==MMU_postbackPrefix))
		{
			event.cancelBubble=true;
			return;
		}
		ClearHighlightedEcbTableOpen();
		if (fAlignRight==null)
		{
			fAlignRight=true;
		}
		MMU_ResetMenuState(menu, MMU_ParseNVAttr(ecbLink, "menuItemsDisabled"), MMU_ParseNVAttr(ecbLink, "menuItemsHidden"),
			MMU_ParseNVAttr(ecbLink, "menuItemsChecked"), MMU_ParseNVAttr(ecbLink, "menuTokenValues"));
		var elemAlign=null;
		if ((alignId !=null) && (alignId.length > 0))
		{
			elemAlign=document.getElementById(alignId);
		}
		if (elemAlign==null)
		{
			elemAlign=document.getElementById(ecbLink.id+"_t");
		}
		if (elemAlign==null)
		{
			elemAlign=ecbLink;
		}
		MMU_EcbHighlight(MMU_GetHighlightElement(ecbLink), true);
		var openMenuScript="MenuHtc_show(document.getElementById('"+menu.id+"'), document.getElementById('"+elemAlign.id+				"'), true, "+fAlignRight+", null);";
		openMenuScript+="SetEcbMouseOutAndDestroy('"+menu.id+"');"
		if ((delay !=null) && (delay > 0))
		{
			openMenuScript+=" g_MMU_OpenTimeoutHandle=null;";
			g_MMU_OpenTimeoutHandle=window.setTimeout(openMenuScript, delay, "javascript");
		}
		else
		{
			eval(openMenuScript);
		}
		if (e !=null)
			e.cancelBubble=true;
	}
	catch (ex)
	{
		alert(L_Loading_Error_Text);
	}
	if(IsFullNameDefined("CUI.PMetrics.perfMark"))
		CUI.PMetrics.perfMark(CUI.PMarker.perfWSSMMUOpenEnd);
}
function SetEcbMouseOutAndDestroy(menuId)
{ULSsa6:;
		if (g_MMU_HighlightedEcbTable !=null)
		{
			g_MMU_HighlightedEcbTable.onmouseout=null;
			g_MMU_HighlightedEcbTableOpen=g_MMU_HighlightedEcbTable;
			document.getElementById(menuId)._onDestroy=ClearHighlightedEcbTableOpen;
		}
}
function ClearHighlightedEcbTableOpen()
{ULSsa6:;
	if (g_MMU_HighlightedEcbTableOpen !=null)
	{
		MMU_EcbHighlight(g_MMU_HighlightedEcbTableOpen, false);
		g_MMU_HighlightedEcbTableOpen=null;
	}
}
function MMU_EcbLinkOnFocusBlurDeferCall(menu, ecbLink, fOnFocus)
{ULSsa6:;
	if (fOnFocus)
	{
		ecbLink.onblur=fOnFocus ? new Function("MMU_EcbLinkOnFocusBlurDeferCall(null, this, false)") : null;
	}
	if (g_MMU_HighlightedEcbTableOpen !=null)
		return;
	var ecbTable=document.getElementById(ecbLink.id+"_t");
	if (ecbTable !=null)
	{
		MMU_EcbHighlight(ecbTable, fOnFocus);
	}
}
function MMU_EcbTableMouseOverOutDeferCall(ecbTable, fMouseOver)
{ULSsa6:;
	if (fMouseOver)
	{
		if (ecbTable==g_MMU_HighlightedEcbTableOpen)
		{
			return;
		}
		ecbTable.onmouseout=fMouseOver ? new Function("MMU_EcbTableMouseOverOut(this, false)") : null;
	}
	MMU_EcbHighlight(ecbTable, fMouseOver);
}
function MMU_EcbHighlight(ecbTable, fHighlight)
{ULSsa6:;
	if ((ecbTable==null) && (!fHighlight))
	{
		ecbTable=g_MMU_HighlightedEcbTableOpen;
	}
	if (ecbTable==null)
	{
		return;
	}
	if (fHighlight==null)
	{
		fHighlight=false;
	}
	var hoverActive=ecbTable.getAttribute("hoverActive");
	var hoverInactive=ecbTable.getAttribute("hoverInactive");
	if ((hoverActive==null))
	{
		hoverActive="ms-selectedtitle";
	}
	if ((hoverInactive==null))
	{
		hoverInactive="ms-unselectedtitle";
	}
	if (fHighlight)
	{
		ecbTable.className=hoverActive;
		g_MMU_HighlightedEcbTable=ecbTable;
	}
	else
	{
		ecbTable.className=hoverInactive;
	}
	var menuFormat=ecbTable.getAttribute("menuformat");
	var imageCell=document.getElementById(ecbTable.id+"i");
	if (imageCell !=null && menuFormat!=null && menuFormat=="ArrowOnHover")
	{
		imageCell.style.visibility=fHighlight ? "visible" : "hidden";
	}
	if (!fHighlight)
	{
		g_MMU_HighlightedEcbTable=null;
	}
}
function MMU_PopMenuIfShowingDeferCall(menuElement)
{ULSsa6:;
	if (!IsAccessibilityFeatureEnabledProxy() && g_menuHtc_lastMenu)
	{
		var menuType=g_menuHtc_lastMenu.getAttribute("type");
		if (menuType && menuType=="ServerMenu")
			menuElement.onclick();
	}
}
function MMU_HandleArrowSplitButtonKeyDown(e, id, a ,t)
{ULSsa6:;
	if (!e.shiftKey &&
		!e.altKey &&
		!e.ctrlKey &&
		(GetEventKeyCode(e)==13))
	{
		return;
	}
	if(a) return MMU_EcbLinkOnKeyDown(byid(id), a, e);
}
function MMU_HandleArrowOnHoverKeyDown(menu, ecbLink, e)
{ULSsa6:;
	if (!e.shiftKey &&
		!e.altKey &&
		!e.ctrlKey &&
		(GetEventKeyCode(e)==13))
	{
		return;
	}
	if(ecbLink) return MMU_EcbLinkOnKeyDown(menu, ecbLink, e);
}
function MMU_GetHighlightElement(elem)
{ULSsa6:;
	var highlightElement=null
	highlightElement=document.getElementById(elem.id+"_t");
	if (highlightElement !=null)
		return highlightElement;
	else
		return elem;
}
var g_MMU_theFormActionAtPageLoad=null;
var g_MMU_theFormActionAtPreMenuOpen=null;
var g_MMU_Form0ActionAtPageLoad=null;
var g_MMU_Form0ActionAtPreMenuOpen=null;
function MMU_CallbackPreMenuOpen(templateClientId, menuClientId, callbackEventReference, timeoutLength, timeoutMessage, e)
{ULSsa6:;
	try
	{
		g_MMU_theFormActionAtPreMenuOpen=(theForm !=null ? theForm.action : "null");
		g_MMU_Form0ActionAtPreMenuOpen=(document.forms !=null && document.forms.length > 0 ? document.forms[0].action : "null");
		var menuTemplate=document.getElementById(templateClientId);
		var menuLink=document.getElementById(menuClientId);
		if ((menuLink.getAttribute("suppressBubbleIfPostback") !=null) && (e !=null) && (e.srcElement !=null) && (e.srcElement.href !=null) &&
			(e.srcElement.href.substr(0, MMU_postbackPrefix.length)==MMU_postbackPrefix))
		{
			event.cancelBubble=true;
			return;
		}
		MMU_StopPendingTimerEventsFromCallback();
		MMU_RemoveCallbackItemsFromMenuTemplate(menuTemplate);
		var menu=document.getElementById(menuClientId);
		menu.setAttribute("callbackInProgress", "true", 0);
		var loadingMessageMenuItem=CAMOpt(menuTemplate, L_Loading_Text, "null");
		if (loadingMessageMenuItem !=null)
		{
			loadingMessageMenuItem.setAttribute("callbackitem", "true", 0);
			loadingMessageMenuItem.setAttribute("enabled", "false", 0);
		}
		var callbackContext=templateClientId+";"+menuClientId+";"+timeoutMessage.replace(/;/g, "%semi%").replace(/\'/g, "%quot%");
		callbackEventReference=callbackEventReference.replace(/__CALLBACKCONTEXT__/g, callbackContext);
		eval(callbackEventReference);
		g_MMU_RequestTimeoutTimeoutHandle=window.setTimeout("MMU_CallbackErrHandler('timeout', '"+callbackContext+"')", timeoutLength, "javascript");
	}
	catch (ex)
	{
		alert(L_Loading_Error_Text);
	}
}
var g_MMU_RequestTimeoutTimeoutHandle=null;
function MMU_RemoveCallbackItemsFromMenuTemplate(menuTemplate)
{ULSsa6:;
	try
	{
		for (var menuChildIndex=0; menuChildIndex < menuTemplate.childNodes.length; menuChildIndex++)
		{
			var menuChild=menuTemplate.childNodes[menuChildIndex];
			if ((menuChild.nodeType==1) && (menuChild.getAttribute("callbackitem")=="true"))
			{
				menuTemplate.removeChild(menuChild);
				--menuChildIndex;
			}
		}
	}
	catch (ex)
	{
		alert(L_Loading_Error_Text);
	}
}
function MMU_StopPendingTimerEventsFromCallback()
{ULSsa6:;
	if (g_MMU_OpenTimeoutHandle !=null)
	{
		window.clearTimeout(g_MMU_OpenTimeoutHandle);
		g_MMU_OpenTimeoutHandle=null;
	}
	if (g_MMU_RequestTimeoutTimeoutHandle !=null)
	{
		window.clearTimeout(g_MMU_RequestTimeoutTimeoutHandle);
		g_MMU_RequestTimeoutTimeoutHandle=null;
	}
}
function MMU_UpdateMenuTemplateWithErrorItem(menuTemplate, errorString)
{ULSsa6:;
	MMU_RemoveCallbackItemsFromMenuTemplate(menuTemplate);
	var errorMenuItem=CAMOpt(menuTemplate, errorString, "null");
	if (loadingMessageMenuItem !=null)
	{
		loadingMessageMenuItem.setAttribute("callbackitem", "true", 0);
		loadingMessageMenuItem.setAttribute("enabled", "false", 0);
	}
}
function MMU_UpdateOpenedMenuWithErrorItem(menu, menuTemplate, errorString)
{ULSsa6:;
	MMU_UpdateMenuTemplateWithErrorItem(menuTemplate, errorString);
	HideMenu(menuTemplate);
	MMU_Open(menuTemplate, menu);
}
function MMU_CallbackHandler(result, contextString)
{ULSsa6:;
	{
		MMU_StopPendingTimerEventsFromCallback();
		var context=MMU_ParseContext(contextString);
		var menuTemplate=document.getElementById(context.TemplateClientId);
		if (menuTemplate==null) { alert(L_Loading_Error_Text); return; }
		var menu=document.getElementById(context.MenuClientId);
		if (menu==null) { alert(L_Loading_Error_Text); return; }
		var disabledIds="";
		var hiddenIds="";
		var checkedIds="";
		var tokensAndValues="";
		var menuItemsHtml="";
		var parts=result.split(MMU_chDelim);
		if ((parts==null) || (parts.length !=5))
		{
			menuItemsHtml=MMU_GenerateErrorMenuItem(L_Loading_Error_Text);
		}
		else
		{
			var re=new RegExp(MMU_chDelimEnc,"g");
			disabledIds=parts[0].replace(re, MMU_chDelim);
			hiddenIds=parts[1].replace(re, MMU_chDelim);
			checkedIds=parts[2].replace(re, MMU_chDelim);
			tokensAndValues=parts[3].replace(re, MMU_chDelim);
			menuItemsHtml=parts[4].replace(re, MMU_chDelim);
		}
		menu.setAttribute("menuItemsDisabled", disabledIds, 0);
		menu.setAttribute("menuItemsHidden", hiddenIds, 0);
		menu.setAttribute("menuItemsChecked", checkedIds, 0);
		menu.setAttribute("menuTokenValues", tokensAndValues, 0);
		MMU_RemoveCallbackItemsFromMenuTemplate(menuTemplate);
		menuTemplate.innerHTML=menuTemplate.innerHTML+menuItemsHtml;
		HideMenu(menuTemplate);
		MMU_Open(menuTemplate, menu);
		menu.setAttribute("callbackInProgress", "", 0);
	}
	{
	}
}
function MMU_CallbackErrHandler(result, contextString)
{ULSsa6:;
	try
	{
		alert(L_Loading_Error_Text);
		var context=MMU_ParseContext(contextString);
		var menuTemplate=document.getElementById(context.TemplateClientId);
		if (menuTemplate==null) { alert(L_Loading_Error_Text); return; }
		var menu=document.getElementById(context.MenuClientId);
		if (menu==null) { alert(L_Loading_Error_Text); return; }
		menu.setAttribute("callbackInProgress", "", 0);
		var errorMessage=L_Loading_Error_Text;
		if ((result=="timeout") && (context.TimeoutMessage !=null) && (context.TimeoutMessage.length > 0))
		{
			errorMessage=context.TimeoutMessage;
		}
		MMU_UpdateOpenedMenuWithErrorItem(menu, menuTemplate, errorMessage);
		;
	}
	catch (ex)
	{
		alert(L_Loading_Error_Text);
	}
}
function MMU_ParseContext(contextString)
{ULSsa6:;
	try
	{
		var context=new Object();
		var values=contextString.split(';');
		context.TemplateClientId=values[0];
		context.MenuClientId=values[1];
		context.TimeoutMessage=values[2].replace(/%semi%/g, ";").replace(/%quot%/g, "\'");
		return context;
	}
	catch (ex)
	{
		alert(L_Loading_Error_Text);
	}
}
var L_NewFormLibTb3_Text="The document(s) could not be merged.\nThe required application may not be installed properly, or the template for this document library cannot be opened.\n\nPlease try the following:\n1. Check the General Settings for this document library for the name of the template, and install the application necessary for opening the template. If the application was set to install on first use, run the application and then try creating a new document again.\n\n2.  If you have permission to modify this document library, go to General Settings for the library and configure a new template.";
var L_NewFormLibTb4_Text="Select the document(s) you want to merge, and then click 'Merge Selected Documents' on the toolbar.";
function combineDocuments(strProgID, strTemplate, strSaveLocation)
{ULSsa6:;
	fNewDoc=false;
	{
		if ((browseris.w3c) && (!browseris.ie))
			document.all=document.getElementsByTagName("*");
		var fSelectionError=true;
		var strTemplateUrl;
		var strProgID2;
		try
		{
			var chkCombineCollection=document.all.chkCombine;
			for (i=0; fSelectionError && i<chkCombineCollection.length; i++)
				if (chkCombineCollection[i].checked && fSelectionError)
				{
					fSelectionError=false;
					strTemplateUrl=document.all.chkUrl[i].getAttribute("href");
					strProgID2=document.all.chkProgID[i].getAttribute("href");
				}
		}
		catch(ex)
		{
		}
		try
		{
			if (fSelectionError && document.all.chkCombine.checked)
			{
				fSelectionError=false;
				strTemplateUrl=document.all.chkUrl.getAttribute("href");
				strProgID2=document.all.chkProgID.getAttribute("href");
			}
		}
		catch(ex)
		{
		}
		if (!fSelectionError)
		{
			var bSuccess=false;
			try
				{
				NewDocumentButton=new ActiveXObject(strProgID2);
				fNewDoc=NewDocumentButton !=null;
				}
			catch(ex)
				{
				}
			if (!fNewDoc)
				alert(L_NewFormLibTb3_Text);
			else
			{
				try
				{					
					bSuccess=NewDocumentButton.MergeDocuments(strTemplateUrl, document.all.chkCombine, makeAbsUrl(strSaveLocation));
				}
				catch(e)
				{
				}
				if (!bSuccess)
					alert(L_NewFormLibTb3_Text);
				else
					window.onfocus=RefreshOnFocus;
			}
		}
		else
			alert(L_NewFormLibTb4_Text);
	}
}
var L_NewFormLibTb5_Text="Select the document(s) you want to relink, and then click 'Relink Selected Documents' on the toolbar.";
var L_NewFormLibTb6_Text="Only 500 documents can be relinked at a time. Modify your selection and then try again.";
function repairLinks(strRootFolder, strList, strVDir)
{ULSsa6:;
	if ((browseris.w3c) && (!browseris.ie))
		document.all=document.getElementsByTagName("*");
	var cntChecked=0;	
	var inputSubmitRepairDocs=document.all.SubmitRepairDocs;
	inputSubmitRepairDocs.value="";
	var inputs=document.getElementsByTagName('input');
	for (var i=0; i < inputs.length; i++)
	{
		if (inputs[i].id=='chkRepair')
		{
			if (inputs[i].checked)
			{
				inputSubmitRepairDocs.value+=inputs[i].getAttribute('docID');
				inputSubmitRepairDocs.value+=" ";
				cntChecked++;
			}
		}
	}
	if (cntChecked > 0 && cntChecked <=500)
	{
	  document.all.SubmitRepairRedirectList.value=strList;
	  document.all.SubmitRepairRedirectFolder.value=strRootFolder;
	  document.all.SubmitRepairDocsForm.action=strVDir+"/submitrepair.aspx";
	  document.all.SubmitRepairDocsForm.submit();
	}
	else
	  alert(cntChecked==0 ? L_NewFormLibTb5_Text : L_NewFormLibTb6_Text);
}
function repairAllLinks(strRootFolder, strList, strVDir)
{ULSsa6:;
	if ((browseris.w3c) && (!browseris.ie))
		document.all=document.getElementsByTagName("*");
	document.all.SubmitRepairDocs.value="*";
	document.all.SubmitRepairRedirectList.value=strList;
	document.all.SubmitRepairRedirectFolder.value=strRootFolder;
	document.all.SubmitRepairDocsForm.action=strVDir+"/submitrepair.aspx";
	document.all.SubmitRepairDocsForm.submit();
}
function NavigateToManageCopiesPage(strHttpRoot, strFileRef)
{ULSsa6:;
	STSNavigate(strHttpRoot+"/_layouts"+		"/managecopies.aspx?ItemUrl="+strFileRef+	"&Source="+GetSource());
}
var L_ViewVersion_Text="View";
var L_RestoreVersion_Text="Restore";
var L_DeleteVersion_Text="Delete";
var L_DenyVersion_Text="Reject this version";
var L_UnPublishVersion_Text="Unpublish this version";
function AddVersionMenuItemsCore(m, ctx)
{ULSsa6:;
	if (currentItemID !=null)
	{
	   var strCurrentItemID=currentItemID.toString();
	   if (strCurrentItemID.indexOf(".0.") >=0 )
	   return;
	}
	if (!HasRights(0x0, 0x40))
	  return;
	var menuOption;
	var IsCurrent=itemTable.getAttribute("isCur");
	var iLevel=itemTable.getAttribute("Level");
	var canViewProperty=itemTable.getAttribute("canViewProperty");
	if (currentItemFSObjType==null)
		currentItemFSObjType=GetAttributeFromItemTable(itemTable, "OType", "FSObjType");
	if (canViewProperty !="0")
	{
	menuOption=CAMOpt(m, L_ViewVersion_Text, "javascript:ViewVersion()", "");
		menuOption.id="ID_ViewVersion";
	}
	if (HasRights(0x0, 0x4))
	{
		menuOption=CAMOpt(m, L_RestoreVersion_Text, "javascript:RestoreVersion()", "");
		menuOption.id="ID_RestoreVersion";
	}
	if (HasRights(0x0, 0x80) && IsCurrent !="1")
	{
		menuOption=CAMOpt(m, L_DeleteVersion_Text, "javascript:DeleteVersion()", "");
		menuOption.id="ID_DeleteVersion";
	}
	if (HasRights(0x0, 0x10) && HasRights(0x0, 0x4))
	{
		if ((ctx.isModerated || ctx.EnableMinorVersions) && (currentItemFSObjType !=1)  &&
			(iLevel==1 && IsCurrent=="1"))
		{
			var menustring=L_DenyVersion_Text;
			if (ctx.EnableMinorVersions)
				menustring=L_UnPublishVersion_Text;
			menuOption=CAMOpt(m, menustring, "javascript:TakeOfflineVersion()", "");
			menuOption.id="ID_TakeOfflineVersion";
		}
	}
}
function ViewVersion()
{ULSsa6:;
	if (! IsContextSet())
		return;
	STSNavigate(itemTable.getAttribute("verUrl"));
}
var L_Version_Restore_Confirm_Text="You are about to replace the current version with the selected version.";
var L_Version_RestoreVersioningOff_Confirm_Text="Versioning is currently disabled. As a result, you are about to overwrite the current version. All changes to this version will be lost.";
var L_Version_NoRestore_Current_ERR="Cannot restore the current version.";
function RestoreVersion()
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	if (itemTable.getAttribute("isMostCur") !="0")
	{
		alert(L_Version_NoRestore_Current_ERR);
	}
	else
	{
		var path=ctx.HttpPath+"&op=Restore&ver="+itemTable.getAttribute("verId")
		if (confirm(ctx.verEnabled ? L_Version_Restore_Confirm_Text : L_Version_RestoreVersioningOff_Confirm_Text))
		{
			if (window.frameElement && window.frameElement.overrideDialogResult)
				window.frameElement.overrideDialogResult(1);
			SubmitFormPost(path);
		}
	}
}
var L_Version_NoOffline_NonCurrent_ERR="You can only take offline the current published or approved version";
var L_Version_unpublish_Confirm_Text="Are you sure you want to unpublish this version of the document?";
var L_Version_deny_Confirm_Text="Are you sure you want to deny this version of the document?";
function TakeOfflineVersion()
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	var confrimstr=L_Version_deny_Confirm_Text;
	if (ctx.EnableMinorVersions)
		confrimstr=L_Version_unpublish_Confirm_Text
	if (itemTable.getAttribute("isCur") !="1" || itemTable.getAttribute("Level") !=1)
	{
		alert(L_Version_NoOffline_NonCurrent_ERR);
	}
	else if (confirm(confrimstr))
	{
		SubmitFormPost(ctx.HttpPath+"&op=TakeOffline");
	}
}
var L_Version_Delete_Confirm_Text="Are you sure you want to delete this version?";
var L_Version_Recycle_Confirm_Text="Are you sure you want to send this version to the site Recycle Bin?";
var L_Version_NoDelete_Current_ERR="You cannot delete the current checked in version, major version, or approved version.";
function DeleteVersion()
{ULSsa6:;
	if (! IsContextSet())
		return;
	var ctx=currentCtx;
	if (itemTable.getAttribute("isCur") !="0")
	{
		alert(L_Version_NoDelete_Current_ERR);
	}
	else
	{
		var path=ctx.HttpPath+"&op=Delete&ver="+itemTable.getAttribute("verId");
		if (confirm(ctx.RecycleBinEnabled ? L_Version_Recycle_Confirm_Text : L_Version_Delete_Confirm_Text))
		{
			SubmitFormPost(path);
		}
	}
}
var L_Version_DeleteAll_Confirm_Text="Are you sure you want to delete all previous versions associated with this file?";
var L_Version_RecycleAll_Confirm_Text="Are you sure you want to send all previous versions associated with this file to the site Recycle Bin?";
var L_Version_DeleteAllMinor_Confirm_Text="Are you sure you want to delete all previous draft versions of this file?";
var L_Version_RecycleAllMinor_Confirm_Text="Are you sure you want to send all previous draft versions of this file to the site Recycle Bin?";
var L_Version_NoDeleteAll_None_ERR="There are no previous versions to delete.";
function DeleteAllVersions(nVers, ctx)
{ULSsa6:;
	if (nVers <=1)
	{
		alert(L_Version_NoDeleteAll_None_ERR);
	}
	else
	{
		if (confirm(ctx.RecycleBinEnabled ? L_Version_RecycleAll_Confirm_Text : L_Version_DeleteAll_Confirm_Text))
		{
			SubmitFormPost(ctx.HttpPath+"&op=DeleteAll");
		}
	}
}
function DeleteAllMinorVersions(nVers, ctx)
{ULSsa6:;
	if (nVers <=1)
	{
		alert(L_Version_NoDeleteAll_None_ERR);
	}
	else if (confirm(ctx.RecycleBinEnabled ? L_Version_RecycleAllMinor_Confirm_Text : L_Version_DeleteAllMinor_Confirm_Text))
	{
		SubmitFormPost(ctx.HttpPath+"&op=DeleteAllMinor");
	}
}
function EditInGrid(using, viewguid)
{ULSsa6:;
	EnsureListControl();
	if (fListControl)
	{
		encViewId=escapeProperly(viewguid);
		strDocUrl=using+"?ShowInGrid=True&View="+encViewId;
		pageView=GetUrlKeyValue("PageView", true);
		if (pageView !="")
		{
			strDocUrl=strDocUrl+"&PageView="+pageView;
		}
		showWebPart=GetUrlKeyValue("ShowWebPart", true);
		if (showWebPart !="")
		{
			strDocUrl=strDocUrl+"&ShowWebPart="+showWebPart;
		}
		viewId=GetUrlKeyValue("View", true);
		if ((viewId=="") ||
		   ((viewId.toUpperCase()==viewguid.toUpperCase()) || (viewId.toUpperCase()==encViewId.toUpperCase())))
		{
			rootFolder=GetUrlKeyValue("RootFolder", true);
			if (rootFolder !="")
			{
				strDocUrl=strDocUrl+"&RootFolder="+rootFolder;
			}
		}
		SubmitFormPost(strDocUrl);
	}
	else
	{
		if (!fListErrorShown)
			{
			alert(L_EditInGrid_Text);
			fListErrorShown=true;
			}
	}
}
function ExitGrid(using)
{ULSsa6:;
	var strDocUrl;
	var pageView;
	var viewId;
	var rootFolder;
	strDocUrl=using;
	pageView=GetUrlKeyValue("PageView", true);
	viewId=GetUrlKeyValue("View", true);
	if (viewId !="")
	{
		strDocUrl=strDocUrl+"?View="+viewId;
		rootFolder=GetUrlKeyValue("RootFolder", true);
		if (rootFolder !="")
		{
			strDocUrl=strDocUrl+"&RootFolder="+rootFolder;
		}
		if (pageView !="")
		{
			strDocUrl=strDocUrl+"&PageView="+pageView;
		}
		showWebPart=GetUrlKeyValue("ShowWebPart", true);
		if (showWebPart !="")
		{
			strDocUrl=strDocUrl+"&ShowWebPart="+showWebPart;
		}
		strDocUrl=strDocUrl+"&ShowInGrid=HTML";
	}
	else
	{
		strDocUrl=strDocUrl+"?ShowInGrid=HTML";
		if (pageView !="")
		{
			strDocUrl=strDocUrl+"&PageView="+pageView;
		}
		showWebPart=GetUrlKeyValue("ShowWebPart", true);
		if (showWebPart !="")
		{
			strDocUrl=strDocUrl+"&ShowWebPart="+showWebPart;
		}
	}
	SubmitFormPost(strDocUrl);
}
function _AddSilverlightWebPart(item, zoneNum, zoneIndex)
{ULSsa6:;
	var popup=new _AddSilverlightWebPartPopupUI(item, zoneNum, zoneIndex);
	popup.show();
}
function _AddSilverlightWebPartPopupUI(item, zoneNum, zoneIndex)
{ULSsa6:;
	this.item=item;
	this.zoneNum=zoneNum;
	this.zoneIndex=zoneIndex;
}
function _AddSilverlightWebPartPopupUI_show()
{ULSsa6:;
	var thisObj=this;
	var fn=function ()
	{ULSsa6:;
		var options=new Object();
		options.url=_spExternalApplicationRegistrationInformation.dialogUrl;
		options.width=_spExternalApplicationRegistrationInformation.dialogWidth;
		options.height=_spExternalApplicationRegistrationInformation.dialogHeight;
		options.dialogReturnValueCallback=Function.createDelegate(thisObj, thisObj.dialogCallback);
		SP.UI.ModalDialog.showModalDialog(options);
	};
	var defd;
	try
	{
		defd=typeof(SP.UI.ModalDialog.showModalDialog);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.js", defd, fn);
}
function _AddSilverlightWebPartPopupUI_dialogCallback(dialogResult, returnValue)
{ULSsa6:;
	if (dialogResult==1)
	{
		var hid=WPAdder._getHiddenField('wpVal');
		if (hid)
		{
			if (returnValue.applicationXml)
			{
				hid.value=returnValue.applicationXml;
			}
			else
			{
				hid.value=returnValue.url;
			}
		}
		WPAdder.addItemToPage(this.item, this.zoneNum, this.zoneIndex);
	}
}
_AddSilverlightWebPartPopupUI.prototype.show=_AddSilverlightWebPartPopupUI_show;
_AddSilverlightWebPartPopupUI.prototype.dialogCallback=_AddSilverlightWebPartPopupUI_dialogCallback;
function _ConfigSilverlightWebpart(urlElementId, appXmlElementId, dialogUrl, width, height)
{ULSsa6:;
	var popup=new _ConfigSilverlightWebpartPopupUI(urlElementId, appXmlElementId, dialogUrl, width, height);
	popup.show();
}
function _ConfigSilverlightWebpartPopupUI(urlElementId, appXmlElementId, dialogUrl, width, height)
{ULSsa6:;
	this.urlElementId=urlElementId;
	this.appXmlElementId=appXmlElementId;
	this.dialogUrl=dialogUrl;
	this.dialogWidth=width;
	this.dialogHeight=height;
}
function _ConfigSilverlightWebpartPopupUI_show()
{ULSsa6:;
	var thisObj=this;
	var fn=function ()
	{ULSsa6:;
		var options=new Object();
		options.url=thisObj.dialogUrl;
		options.width=thisObj.dialogWidth;
		options.height=thisObj.dialogHeight;
		var args=new Object();
		args.url=document.getElementById(thisObj.urlElementId).value;
		args.applicationXml=document.getElementById(thisObj.appXmlElementId).value;
		options.args=args;
		options.dialogReturnValueCallback=Function.createDelegate(thisObj, thisObj.dialogCallback);
		SP.UI.ModalDialog.showModalDialog(options);
	};
	var defd;
	try
	{
		defd=typeof(SP.UI.ModalDialog.showModalDialog);
	}
	catch (e)
	{
		defd="undefined"
	}
	EnsureScript("SP.js", defd, fn);
}
function _ConfigSilverlightWebpartPopupUI_dialogCallback(dialogResult, returnValue)
{ULSsa6:;
	if (dialogResult==1)
	{
		var hid=document.getElementById(this.urlElementId);
		if (hid)
		{
			if (returnValue.url !=null)
			{
				hid.value=returnValue.url;
			}
			else
			{
				hid.value='';
			}
		}
		hid=document.getElementById(this.appXmlElementId);
		if (hid)
		{
			if (returnValue.applicationXml !=null)
			{
				hid.value=returnValue.applicationXml;
			}
			else
			{
				hid.value='';
			}
		}
	}
}
_ConfigSilverlightWebpartPopupUI.prototype.show=_ConfigSilverlightWebpartPopupUI_show;
_ConfigSilverlightWebpartPopupUI.prototype.dialogCallback=_ConfigSilverlightWebpartPopupUI_dialogCallback;
if (typeof(NotifyScriptLoadedAndExecuteWaitingJobs)=="function")
{
	NotifyScriptLoadedAndExecuteWaitingJobs("core.js");
}

