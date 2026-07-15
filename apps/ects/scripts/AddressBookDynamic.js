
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
	this.id=""
	this.parent = null;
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


AddressBookDynamic.prototype.setParent=function(value)
{
	this.parent = value;
}
AddressBookDynamic.prototype.setId=function(value)
{
	this.id = value;
}

AddressBookDynamic.prototype.initiate=function()
{

	debugger;
	var singleInput = document.createElement("select");		
	singleInput.setAttribute("type","text")	
	singleInput.setAttribute("id",this.id);
	singleInput.setAttribute("name",this.name);
	singleInput.setAttribute("isInternal",this.isInternal);	
	singleInput.setAttribute("isMand",this.isMand);	
	singleInput.className = " select2_demo_1 form-control";
	this.parent.appendChild(singleInput);		
		
	//Initialize Select 	
	initializeSelect(singleInput, this.isInternal)	
	fillSelect(singleInput ,this.ojbectValue);

}

function fillSelect(element,value)
{
	debugger;
	for(var i = 0; i < value.length; i++)
	{
		$(element).append("<option selected value='"+value[i].KEY+"'>"+value[i].VALUE+'-'+value[i].KEY+"</option>");
	}
	$(element).trigger('change.select2');

}

function initializeSelect(element,isInternal)
{
	debugger;
	if(isInternal == "true")
	{
		
		$(element).select2({
			theme: 'bootstrap4',
	        language: 'ar',
	        dir: "rtl",
			minimumInputLength: 1,
			ajax: { 
		        url:  ActionsUrlHidden + "getdeptsbybranchandsubbranchid",
		        params: { contentType: 'application/json; charset=utf-8' },
		        dataType: 'json',
		        type:'POST',
		        delay: 250,
		        data: function (params) {
		            var query = {
		              search: params.term,
		              page: params.page || 1
		            } 
		            return query;
		          },
		        processResults: function (result) { 
		           
		        	debugger;
		        	var form = element.closest("form");
		        	var roleId = "";
		        	
		        	if(form.elements.ROLE_ID)		        	
		        		var roleId = form.elements.ROLE_ID.value ;
		        	
		        	deptartments = [];
		        	deptartments.push({ id: '0', text: " ", selected: true });
		            for (var i = 0; i < result.length ; i++) {
		            	
		            	if(roleId != result[i].id)
		            	   deptartments.push({ id: result[i].id, text: result[i].description + "-" + result[i].code, value: true});
		            }
		            return { results: deptartments };
		        }
		    }
	});
	}
	else
	{
		$(element).select2({
	        minimumInputLength: 3,
	        dir: rtlVal,
	        ajax: { 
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
	                } 
	                return query;
	              },
	            processResults: function (result) { 	            
	                transfersContacts = [];
	                for (var i = 0; i < result.length ; i++) {
	                    if(result[i].Disabled !="true"){
	                                if(isInternal == "true")
	                            	{
	                                    var name = result[i].FullName;
	                                      name = result[i].FullNameAr;
	                                      transfersContacts.push({ id: result[i].GctId, text: name + " - " + result[i].roleNumber   , isContact: result[i].IsContact.toString() , forGrouping : result[i].ForGrouping});
	                            	}
	                                else
	                            	{
	                                	transfersContacts.push({ id: result[i].id, text: result[i].name});
	                            	}
	                   }
	                }
	                return { results: transfersContacts };
	            },
	            cache: true
	        }
	    });
	}
}

