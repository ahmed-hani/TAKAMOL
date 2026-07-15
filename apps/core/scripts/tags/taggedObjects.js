	
	function modalWin(url, winName, left, top, width, height) {
	if (window.showModalDialog) {
        var features = 'dialogHeight:' + height + 'px';
        features += ';dialogLeft:' + left + 'px';
        features += ';dialogTop:' + top + 'px';
        features += ';dialogWidth:' + width + 'px';
        features += ';status:no';
        features += ';help:no';
        wd = window.showModalDialog(url, this, features);
    } else {
        var features = 'left=' +left+ ',top='+ top;
        features+= ',width=' + width + ',height=' + height;
        features+= ',toolbar=no,menubar=no,status=no,resizable=no,modal=yes';
        wd = window.open(url, winName, features);
        wd.focus();
    }
	} 

	function showPage(pageFirstUriIndex) {
		var formSend = document.forms.send;
		formSend.target = "";
		formSend.nextUriIndex.value=pageFirstUriIndex;
		formSend.srvAction.value = "getTaggedObjects";
		formSend.Template.value = "apps/core/templates/tags/taggedObjects.htm";
		formSend.maxRows.value=document.getElementById('input_MaxRows').value;
		parent.frames['frmTags_tree'].document.getElementById('nextFirstUriIndex').value = pageFirstUriIndex*1 + formSend.maxRows.value*1;
		parent.frames['frmTags_tree'].document.getElementById('prevFirstUriIndex').value = pageFirstUriIndex*1 - formSend.maxRows.value*1;
		formSend.submit();
	}
	
	function showNextPage(){
		var nextIndex = parent.frames['frmTags_tree'].document.getElementById('nextFirstUriIndex').value;
		if(nextIndex=="0"){
		
			nextIndex = document.getElementById('input_MaxRows').value;
		}
		showPage(nextIndex);
				
	}

	function showPrevPage(){
		showPage(parent.frames['frmTags_tree'].document.getElementById('prevFirstUriIndex').value);
	}
	
	function verifyNumeric(event) {
		var ret = false;
		if (event == undefined) {
			event = window.event;
		}
		if (event.keyCode == 13) {
			refresh();
		}
		else if (event.keyCode == 8) {
			ret = true;
		}
		else {
			var obj = document.getElementById('input_MaxRows');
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
	
	function refresh()
	{
		
		var formSend = document.forms.send;
        var inputMaxRow = document.getElementById('input_MaxRows');
		var maxRows=inputMaxRow.value;
		if (maxRows!="" && maxRows!="0") {
			formSend.srvAction.value = "getTaggedObjects";
			formSend.Template.value = "apps/core/templates/tags/taggedObjects.htm";
			formSend.maxRows.value = maxRows;
			parent.frames['frmTags_tree'].document.getElementById('nextFirstUriIndex').value = "0" ;
			parent.frames['frmTags_tree'].document.getElementById('prevFirstUriIndex').value = "0";
			formSend.nextUriIndex.value = "0";
			formSend.target = "";
			formSend.submit();	
		}
	}