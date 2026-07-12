
function LinkControl(window,document)
{
	this.ownerWin 	= window;
	this.ownerDoc 	= document;
	this.obj  		= null;
	this.values  	= null;
	this.selectedValues = null;
	this.ctrlType 	= "";
	this.linkType	= "";
	this.translatedName	= "";
	this.isMand		= "";
	this.name		= "";
	this.language	= "";
	this.objectValue 	= "";
	this.readonly 	= "";
	this.DBName 	= "";
	this.TableName 	= "";
	this.param1 	= "";
	this.param2 	= "";
	this.SrcFields 	= "";
	this.ReturnField 	= "";
	this.filleddata	= "";
	this.Default = "";
	this.filterOption  	= null;
	this.allowClear = "";
	this.tags = "";
	this.newOption="";
	this.parent="";
	this.url="";
	this.multiple="";
	this.extraParams = null;
	this.SendingRules = null;
	this.filterQuery = null;
	this.minimumInputLength = 0;
}

LinkControl.prototype.setUrl=function(value)
{
	this.url=value;
}

LinkControl.prototype.setFilterOption=function(value)
{
	this.filterOption = value;
}

LinkControl.prototype.setFilterQuery=function(value)
{
	this.filterQuery = value;
}

LinkControl.prototype.setDefault=function(value)
{
	this.Default = value;
}

LinkControl.prototype.setObjectValue=function(value)
{
	this.objectValue = value;
}

LinkControl.prototype.setreadonly=function(value)
{
	this.readonly = value;
}

LinkControl.prototype.setTranslatedName=function(value)
{
	this.translatedName = value;
}

LinkControl.prototype.setLanguage=function(value)
{
	this.language = value;
}

LinkControl.prototype.setParent=function(value)
{
	this.parent = value;
}

LinkControl.prototype.setName=function(value)
{
	this.name=value;
}

LinkControl.prototype.setId=function(value)
{
	this.obj=value;
}

LinkControl.prototype.setIsMand=function(value)
{
	this.isMand=value;
}

LinkControl.prototype.setValues=function(value)
{
	this.values=value;
}

LinkControl.prototype.setSelectedValues=function(value)
{
	this.selectedValues=value;
}

LinkControl.prototype.setCtrlType=function(value)
{
	this.ctrlType=value;
}

LinkControl.prototype.setLinkType=function(value)
{
	this.linkType=value;
}

LinkControl.prototype.setDBName=function(value)
{
	this.DBName=value;
}

LinkControl.prototype.setparam1=function(value)
{
	this.param1=value;
}

LinkControl.prototype.setTableName=function(value)
{
	this.TableName=value;
}

LinkControl.prototype.setparam2=function(value)
{
	this.param2=value;
}

LinkControl.prototype.setSrcFields=function(value)
{
	this.SrcFields=value;
}

LinkControl.prototype.setReturnField=function(value)
{
	this.ReturnField=value;
}

LinkControl.prototype.setFilleddata=function(value)
{
	this.filleddata=value;
}


LinkControl.prototype.setAllowClear=function(value)
{
	this.allowClear=value;
}


LinkControl.prototype.setTags=function(value)
{
	this.tags=value;
}

LinkControl.prototype.setNewOption=function(value)
{
	this.newOption=value;
}

LinkControl.prototype.setMultiple=function(value)
{
	this.multiple=value;
}

LinkControl.prototype.setExtraParams=function(value)
{
	this.extraParams=value;
}

LinkControl.prototype.setSendingRules=function(value)
{
	this.SendingRules=value;
}

LinkControl.prototype.setMinimumInputLength=function(value)
{
	this.minimumInputLength=value;
}


LinkControl.prototype.initiate=function()
{
	var singleInput = document.createElement("select");
	singleInput.classList.add("select2_normal");
	singleInput.classList.add("form-control");
	
	if(this.isMand == 'true')
	{
		singleInput.setAttribute("required", true);
		singleInput.setAttribute("aria-required", "true");
	}
	singleInput.id=this.name;
	singleInput.setAttribute("name", this.name);
	
	if(this.multiple == true)
	{
		singleInput.setAttribute("multiple", "multiple");
	}
	
	$(this.parent).append(singleInput);
	
	if(this.linkType == "combo" || this.ctrlType == "list")
	{
		var values = this.values!=null?this.values:"";
		var data = [];
		for(var j in values)
		{
			if(j == 0)
			{
				continue;
			}
			
			var item = {};
			item.id = j;
			item.text = values[j];
			
			if(this.extraParams)
			{
				for(var i in this.extraParams)
				{
					if(i == j)
					{
						for(var k in this.extraParams[i])
						{
							item[k] = this.extraParams[i][k];
						}
					}
				}
			}
			
			data.push(item);
		}
		initializeComboList(singleInput,data);
		
		if(this.selectedValues)
		{
			for(var j in this.selectedValues)
			{
				var selectedItem = this.selectedValues[j];
				for(var key in selectedItem){
					$(singleInput).val(selectedItem[key]);
					$(singleInput).trigger('change.select2');
				}
			}
		}
		
		if(this.Default)
		{
			$(singleInput).val(this.Default);
			$(singleInput).trigger('change.select2');
		}
	}
	else if(this.linkType == "autocomplete")
	{
		
		if(this.DBName == '' || this.DBName ==undefined){
			this.DBName = this.param1;
		}
		if(this.TableName == '' || this.TableName ==undefined){
			this.TableName = this.param2;
		}
		initializeSelectLink(singleInput,this.DBName,this.SrcFields,this.ReturnField,this.TableName,this.filterOption,this.SendingRules,this.filterQuery,this.minimumInputLength);
		
		if(this.selectedValues)
		{
			for(var j in this.selectedValues)
			{
				var selectedItem = this.selectedValues[j];
				for(var key in selectedItem){
					$(singleInput).append("<option selected value='"+key+"'>"+selectedItem[key]+"</option>");
					$(singleInput).trigger('change.select2');
				}
			}
		}
	}
	else if(this.linkType == "addressbook") {
		initializeAddressBookSelectLink(singleInput, this.url, this.SrcFields, this.ReturnField, this.values, this.extraParams);
	}
	if(this.readonly == 'true')
	{
		singleInput.disabled = true;
	}
}

function initializeComboList(element,data)
{
	$(element).select2({
        theme: 'bootstrap4',
        language: 'ar',
        data: data,
    }).on('change', function() {
       // $(this).valid();
    });
}

function initializeSelectLink(element,DBName,SrcFields,ReturnField,TableName,filterOption,SendingRules,filterQuery,minimumInputLength)
{
	var rtlVal = "rtl";
	var operator  =  '';
	var mainField =  '';
	var linkField =  '';
//	var select 	= "SELECT "+SrcFields+","+ReturnField+" FROM "+TableName;
	
//	var filter	= "";
	if(filterOption != null)
	{
		operator  =  filterOption.operator;
		mainField =  filterOption.mainField;
		linkField =  filterOption.linkField;
	}
	
//	if(filter != "")
//	{
//		select = select + filter;
//	}
	
	var onlyDeptsUnderGeneralDept = $(element).attr('id') == 'DRAFT_APPROVE_DEPT';
	$(element).select2({
		theme: 'bootstrap4',
		 dir: "rtl",
        language: 'ar',
        minimumInputLength: 0,
        ajax: { 
            url: onlyDeptsUnderGeneralDept ? "CTSC?C=getdeptsundercurrentgeneraldept": "CTSC?C=GetLinkComboData",
    		dataType: "json",
    		data: function (params) {
    			var mainFieldValue = '';
    			if(mainField)
    			{
    				if(mainField == 'LINKED_FOLDER_TYPE')
    				{
	    				var linkTypeValue = $("#" + mainField).val();
	    				switch(linkTypeValue)
	    				{
	    					case "1":
	    					case "2":
	    					{
	    						mainFieldValue = 'Incoming';
	    						break;
	    					}
	    					case "3":
	    					case "4":
	    					{
	    						mainFieldValue = 'Outgoing';
	    						break;
	    					}
	    					case "5":
	    					{
	    						mainFieldValue = 'Internal';
	    						break;
	    					}
	    					case "6":
	    					{
	    						mainFieldValue = 'Circular';
	    						break;
	    					}
	    					case "7":
	    					{
	    						mainFieldValue = 'Internal_Draft';
	    						break;
	    					}
	    					default: break;
	    				}

	    			//	var filterQuery = ' YEAR = ' + $("#link-Year").find('#year').val();
					var yearValue = parseInt($("#link-Year").find('#year').val(), 10); // get value as integer
				//	var filterQuery;

					if (yearValue > 2000) {
					    filterQuery = 'GREGORIAN_YEAR = ' + yearValue;
					} else {
					    filterQuery = 'YEAR = ' + yearValue;
					}

    				}
    				else
    				{
    					mainFieldValue = $("#" + mainField).val();
    				}
    			}
    			
                var query = {
                        search: params.term,
                        page: params.page || 1,
                        SrcFields:SrcFields,
                        ReturnField:ReturnField,
                        DBName:DBName,
                        TableName:TableName,
                        operator:operator,
                        linkField:linkField,
                        mainField: mainFieldValue,
                        SendingRules:SendingRules,
						filterQuery: filterQuery,
						type: mainField
                      } 
                
                      return query;
                    }
    		,
    		cache: true ,
    		async:   false,
    		params: { contentType: 'application/json; charset=utf-8' },
    		processResults: function (result) { 
                var valuesObj 	= [];
                for (var i = 0; i < result.length ; i++) 
                {
                	valuesObj.push({ id: result[i].rtrnfld, text: result[i].srcfld});
                }
                return { results: valuesObj };
            },
        }
    });

}

function initializeAddressBookSelectLink(element, url, SrcFields, ReturnField, values, extraParams) {
	
	$(element).select2({
		theme: 'bootstrap4',
		 dir: "rtl",
        language: 'ar',
        placeholder: resources_SelectAddressbook+" ...",
        minimumInputLength: 0,
        ajax: { 
        	url: function () {
                return getcurrentUrl(extraParams);
            },
    		dataType: "json",
    		type: "POST",
    		delay: 250,
			data: function (params) {
                var query = {
                    search: params.term,
                    page: params.page || 1
				}
                
                if(extraParams)
                {
                	var isDraft = extraParams.isDraft;
                    if(isDraft)
                    {
                    	query["creatorDeptType"] = extraParams.creatorDeptType;
                    }
                }
                return query;
			}
    		,
    		cache: true ,
    		async:   false,
    		params: { contentType: 'application/json; charset=utf-8' },
    		processResults: function (result) {
				var array = [];
				for (var i = 0; i < result.length ; i++) {
					if(result[i].Disabled!="true"){
						//var contactGctId = 'terek';
						if (result[i].ForGrouping !== true 
								&& result[i].Code != '') {
							var name = result[i][ReturnField.split("-")[0]];
							if(result[i][ReturnField.split("-")[1]] && result[i][ReturnField.split("-")[1]] != 'null') {
								name += " - " + result[i][ReturnField.split("-")[1]];
							}
							var isExternalOrg = "0";
							if("1" == result[i].isExternal)
							{
								name = result[i].name;
								isExternalOrg = "1";
							}
							var currentSrcField=getcurrentSrcField();
							if(result[i].IsContact=="false"){
								array.push({ id: result[i][currentSrcField.split("-")[0]], text: name, isContact: result[i].IsContact.toString(), forGrouping : result[i].ForGrouping, ParentId: result[i].ParentId, isExternal: isExternalOrg });
							}else{
								array.push({ id: result[i][currentSrcField.split("-")[1]], text: name, isContact: result[i].IsContact.toString(), forGrouping : result[i].ForGrouping, ParentId: result[i].ParentId, isExternal: isExternalOrg });
							}
						}
				   }
				}
				return { results: array };
            },
        }
    });
	
	function getcurrentUrl(extraParams){
		
		if(extraParams && extraParams.url)
		{
			return extraParams.url;
		}
		else
		{
			var isExternal = false
			if($('#ExternalOrganizationChk').length != 0)
			{
				if(document.getElementById("ExternalOrganizationChk").checked != false)
				{
					isExternal=true;
				}
			}
			
			var url = "CTSC?C=AddressBookAllInternalStructuresAndContacts";
			var documentType = $("#category").val();
			
			var documentType = $("#category").val();
			if(documentType && documentType == 'Internal_Draft' && $("#deptType").val() == '5')
			{
				//url = "Correspondence?C=getdraftsendingrules";
				
				var extraParams = {
					"creatorDeptType": 	$("#creatorDeptType").val(),
					"isDraft": 'true'
				};
			}
			
			if(isExternal == true)
			{
				url = "CTSC?C=comboexternalorganizations";
				this.SrcFields = "id";
			}
			return url;
		}
	}
	
	function getcurrentSrcField(){
			
			var isExternal = false
			if($('#ExternalOrganizationChk').length != 0)
			{
				if(document.getElementById("ExternalOrganizationChk").checked != false)
				{
					isExternal=true;
				}
			}
			
			var SrcFields ="GctId-Id";
			if(isExternal == true)
			{
				SrcFields = "id";
			}
			return SrcFields;
		}
	}
