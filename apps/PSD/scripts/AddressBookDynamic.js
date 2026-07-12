
function AddressBookDynamic(window,document)
{
	this.ownerWin = window;
	this.ownerDoc = document;
	this.obj  =null;
	this.isMulti = false;
	this.isInternal=false;
	this.showContacts= false;
	this.activateSendingRules=false;
	this.name="";
	this.inputId="";
	this.isMand="";
	this.translatedName="";
	this.ojbectValue="";
	this.readOnly="";
}


AddressBookDynamic.prototype.setReadOnly=function(value)
{
	this.readOnly = value;
}

AddressBookDynamic.prototype.setTranslatedName=function(value)
{
	this.translatedName = value;
	
}

AddressBookDynamic.prototype.setShowContacts=function(value)
{
	this.showContacts = value;
	
}

AddressBookDynamic.prototype.setIsMulti=function(value)
{
	this.isMulti = value;
	
}

AddressBookDynamic.prototype.setIsInternal=function(value)
{
	this.isInternal=value;
}

AddressBookDynamic.prototype.setObjectValue=function(value)
{
	this.ojbectValue=value;
}


AddressBookDynamic.prototype.setName=function(value)
{
	this.name=value;
}

AddressBookDynamic.prototype.setId=function(value)
{
	this.obj=value;
}

AddressBookDynamic.prototype.setIsMand=function(value)
{
	this.isMand=value;
}

AddressBookDynamic.prototype.setActivateSendingRules=function(value)
{
	this.activateSendingRules = value;
}

AddressBookDynamic.prototype.initiate=function()
{
	
	if(this.isMulti == "false")
	{
		var tr = document.createElement("tr");
		tr.id="SingleEntity_"+this.name;
		
		 var td1 = document.createElement("td")
		 tr.append(td1);
		 var span = document.createElement("span");
		 span.setAttribute("class","title_span");
		 span.innerHTML=this.translatedName;
		 td1.append(span);
		 
			if(element.isMand =="1")
			{
				var man = document.createElement("span");
				man.setAttribute("class","sp_mandatory");
				man.innerHTML="*";
				td1.append(man)
			}
		 
		var td2 = document.createElement("td");
		tr.append(td2);
		td2.className ="custom-td";
		var singleInput = document.createElement("select");
		singleInput.setAttribute("type","text")
		singleInput.id=this.name;
		this.inputId=this.name;
		singleInput.setAttribute("isInternal",this.isInternal);
		singleInput.setAttribute("isMand",this.isMand);
		singleInput.setAttribute("showContacts",this.showContacts);
		singleInput.className = "slelecttoCustomClass";
		td2.append(singleInput);
		this.ownerWin.document.getElementById(this.obj).append(tr);
		
		//Initialize Select 
		initializeSelect(this.inputId, this.isMulti,this.isInternal,this.showContacts)
		fillSelect(this.inputId ,this.ojbectValue);
		
		var t3 = document.createElement("td");
		tr.append(t3);
		var img = document.createElement("img");
		img.setAttribute("src","apps/ctsc/images/Resources/AddPerson.png");
		img.id = "AddSendingEntityBtn_"+this.name;
		img.setAttribute("resourceattribute","title");
		img.setAttribute("resourcekey","resources_SendingEntityAddressBook");
		img.setAttribute("isMulti",this.isMulti);
		t3.append(img);
		img.setAttribute("isInternal",this.isInternal);
		img.setAttribute("inputid",this.name)
		img.setAttribute("isMulti",this.isMulti);
		img.addEventListener("click", function(e) {
//			window.open(document.getElementById(this.id).name + '&breadCrumb=' + document.getElementById(this.id).getAttribute("titleText"),'_self');
			var internal 	  = document.getElementById(this.id).getAttribute("isinternal");//controlParams.IsInternal;
		    var multi 		  = document.getElementById(this.id).getAttribute("isMulti");//controlParams.IsMulti;
		    var inputid       = document.getElementById(this.id).getAttribute("inputid");//controlParams.IsMulti;
			var showContacts  = ""//controlParams.ShowContacts;
			var sendingRules  = ""//controlParams.SendingRules;
			var IsCC 		  = ""//controlParams.IsCC;
//				var url = 'ShowPage?Template=apps/ctsc/templates/Templates/Controls/AddressBook/AddressBookTree.html&UseFM=yes&FrameName=' + window.name + '&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + "&FieldName=" + fieldName;
				if(internal == "false")
				{
					var url="ShowPageCustom?Template=apps/PSD/templates/Controls/AddressBook/ExternalAddressBook.html&NodeName=CTS_ORGANIZATION_EXT&JSONCTS=true&UseFM=yes&iconsToDisplay=0&UseFM=yes&hideToolbar=true&DocCount=yes&HideDocs=false&HideSearch=false&JSADDON=apps/PSD/scripts/ExtOrg_Addon.js&isInternal="+internal+"&Multi="+multi+"&FrameName=" + window.name+"&inputid="+inputid;
					window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_SendingEntityAddressBook, false, false);
				}
				else
				{
					var url="ShowPage?Template=apps/PSD/templates/Controls/AddressBook/AddressBookTreeDynamic.html&UseFM=yes&isInternal="+internal+"&Multi="+multi+"&FrameName=" + window.name+"&inputid="+inputid;
					window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_SendingEntityAddressBook, false, false);
				}
				
		});
		
		if(this.readOnly == 'true') 
		{
			singleInput.disabled = true;
			img.setAttribute("hidden",'true');
		}
	}
	else
	{
		var tr = document.createElement("tr");
		tr.id="MultipleEntity_"+this.name;
		tr.className="select2-multiple";
		
		 var td1 = document.createElement("td")
		 tr.append(td1);
		 var span = document.createElement("span");
		 span.setAttribute("class","title_span");
		 span.innerHTML=this.translatedName;
		 td1.append(span);
		 
		var td2 = document.createElement("td");
		tr.append(td2);
		td2.className ="custom-td";
		var multipleInput = document.createElement("select");
		multipleInput.setAttribute("type","text")
		multipleInput.id=this.name;
		this.inputId=this.name;
		multipleInput.setAttribute("isInternal",this.isInternal);
		multipleInput.setAttribute("multiple","multiple");
		multipleInput.setAttribute("isMand",this.isMand);
		td2.append(multipleInput);
		this.ownerWin.document.getElementById(this.obj).append(tr);
		//Initialize Select
		initializeSelect(this.inputId, this.isMulti,this.isInternal)
		fillSelect(this.inputId ,this.ojbectValue);
		var t3 = document.createElement("td");
		tr.append(t3);
		var img = document.createElement("img");
		img.setAttribute("src","apps/ctsc/images/Resources/AddPerson.png");
		img.id = "AddSendingEntityBtn_"+this.name;
		img.setAttribute("resourceattribute","title");
		img.setAttribute("resourcekey","resources_SendingEntityAddressBook");
		img.setAttribute("isMulti",this.isMulti);
		img.setAttribute("inputid",this.name)
		t3.append(img);
		img.setAttribute("isInternal",this.isInternal);
		img.setAttribute("isMulti",this.isMulti);
		img.addEventListener("click", function(e) {
//			window.open(document.getElementById(this.id).name + '&breadCrumb=' + document.getElementById(this.id).getAttribute("titleText"),'_self');
			var internal 	  = document.getElementById(this.id).getAttribute("isinternal");//controlParams.IsInternal;
		    var multi 		  = document.getElementById(this.id).getAttribute("isMulti");//controlParams.IsMulti;
		    var inputid       = document.getElementById(this.id).getAttribute("inputid");//controlParams.IsMulti;
			var showContacts  = ""//controlParams.ShowContacts;
			var sendingRules  = ""//controlParams.SendingRules;
			var IsCC 		  = ""//controlParams.IsCC;
//				var url = 'ShowPage?Template=apps/ctsc/templates/Templates/Controls/AddressBook/AddressBookTree.html&UseFM=yes&FrameName=' + window.name + '&ShowContact=' + showContact + '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&DocumentCategoryId=' + $('#DocumentCatgeoryHidden').val() + "&FieldName=" + fieldName;
				if(internal == "false")
				{
					var url="ShowPageCustom?Template=apps/PSD/templates/Controls/AddressBook/ExternalAddressBook.html&NodeName=CTS_ORGANIZATION_EXT&JSONCTS=true&UseFM=yes&iconsToDisplay=0&UseFM=yes&hideToolbar=true&DocCount=yes&HideDocs=true&HideSearch=false&JSADDON=apps/PSD/scripts/ExtOrg_Addon.js&isInternal="+internal+"&Multi="+multi+"&FrameName=" + window.name+"&inputid="+inputid;
					window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_SendingEntityAddressBook, false, false);
				}
				else
				{
					var url="ShowPage?Template=apps/PSD/templates/Controls/AddressBook/AddressBookTreeDynamic.html&UseFM=yes&isInternal="+internal+"&Multi="+multi+"&FrameName=" + window.name+"&inputid="+inputid;
					window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_SendingEntityAddressBook, false, false);
				}
			
		});
		if(this.readOnly == 'true') 
		{
			multipleInput.disabled = true;
			img.setAttribute("hidden",'true');
		}
	}
		
	
}

function fillSelect(id,value)
{
	for(var i = 0; i < value.length; i++)
	{
		$("#"+id).append("<option selected value='"+value[i].KEY+"'>"+value[i].VALUE+"</option>");
	}
	 $("#"+id).trigger('change.select2');

}

function initializeSelect(id,isMulti,isInternal,showContacts)
{
	var rtlVal = "rtl";
	if(isInternal == "true")
	{
		$("#"+id).select2({
	        minimumInputLength: 3,
//	        placeholder: TransferSearchStruCont ,
	        dir: rtlVal,
	        ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
	            url: "ADMINC?C=AddressBookAllInternalStructuresAndContacts",
	            params: { contentType: 'application/json; charset=utf-8' },
	            dataType: 'json',
	            type:'POST',
	            delay: 250,
	            data: function (params) {
	                var query = {
	                  search: params.term,
	                  page: params.page || 1,
	                  IsInternal:isInternal,
	                  showContacts:showContacts
	                } // Query parameters will be ?search=[term]&page=[page]
	                return query;
	              },
	            processResults: function (result) { // parse the results into the format expected by Select2.
	                // since we are using custom formatting functions we do not need to alter the remote JSON data
//	              transfersContacts.push({ id: '0', text: " ", selected: true });
	                // bea - issue m225 ->
	            	
	                transfersContacts = [];
	                for (var i = 0; i < result.length ; i++) {
	                    if(result[i].Disabled !="true"){
	                        // bea - issue m225
	                        //if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
//	                        if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
//	                                && result[i].Code != delegationGctId) {
	                        
	                                if(isInternal == "true")
	                            	{
	                                    var name = result[i].FullName;
//	                                  if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
	                                      name = result[i].FullNameAr;
//	                                  }
	                                      transfersContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
	                            	}
	                                else
	                            	{
	                                	transfersContacts.push({ id: result[i].id, text: result[i].name});
	                            	}
	                            
//	                        }
	                   }
	                }
	                return { results: transfersContacts };
	            },
//	            error: function() {
//	               alert("error fetching data"); 
//	            },
	            cache: true
	        }
	    });
	}
	else
	{
		$("#"+id).select2({
	        minimumInputLength: 3,
//	        placeholder: TransferSearchStruCont ,
	        dir: rtlVal,
	        ajax: { // instead of writing the function to execute the request we use Select2's convenient helper
	            url: "CTSC?C=externalorganizations",
	            params: { contentType: 'application/json; charset=utf-8' },
	            dataType: 'json',
	            type:'POST',
	            delay: 250,
	            data: function (params) {
	                var query = {
	                  search: params.term,
	                  page: params.page || 1,
	                  IsInternal:isInternal
	                } // Query parameters will be ?search=[term]&page=[page]
	                return query;
	              },
	            processResults: function (result) { // parse the results into the format expected by Select2.
	                // since we are using custom formatting functions we do not need to alter the remote JSON data
//	              transfersContacts.push({ id: '0', text: " ", selected: true });
	                // bea - issue m225 ->
	            	
	                transfersContacts = [];
	                for (var i = 0; i < result.length ; i++) {
	                    if(result[i].Disabled !="true"){
	                        // bea - issue m225
	                        //if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()) {
//	                        if (result[i].ForGrouping !== true && $('#ContactGcIdHidden').val() !== result[i].GctId.toString()
//	                                && result[i].Code != delegationGctId) {
	                        
	                                if(isInternal == "true")
	                            	{
	                                    var name = result[i].FullName;
//	                                  if ($('#LanguageHidden').val().toLocaleLowerCase() === 'ar') {
	                                      name = result[i].FullNameAr;
//	                                  }
	                                      transfersContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
	                            	}
	                                else
	                            	{
	                                	transfersContacts.push({ id: result[i].id, text: result[i].name});
	                            	}
	                            
//	                        }
	                   }
	                }
	                return { results: transfersContacts };
	            },
//	            error: function() {
//	               alert("error fetching data"); 
//	            },
	            cache: true
	        }
	    });
	}
	

}

