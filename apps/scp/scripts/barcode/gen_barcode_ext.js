var BCodeType = "";
var viewport;

Ext.BLANK_IMAGE_URL = "apps/core/scripts/lib/ext-3.4.0/resources/images/default/s.gif";
Ext.onReady(function(){
	Ext.QuickTips.init();    
	toolbar = new Ext.Toolbar({
                id:'tbr',
                region:'north',
                height: 25,
                items:[new Ext.Toolbar.TextItem(tr_GenerateBarcode)]
		});

	
	panelConfig = new Ext.Panel({ // panel to contain tabs
				id:'panelConfig',
                region:'west',
				width:300,
				bodyStyle:{"background-color":"#D3E1F1"}, 
				html: document.getElementById('div_toDo').innerHTML
	});
	
	panelPdf = new Ext.Panel({ // panel to contain tabs
				id:'panelPdf',
                region:'center',
				html: "<iframe src=''  width='100%' height='100%' name='frame_pdf' id='frame_pdf' frameborder=0 name='name'/>"
	});
			
    viewport = new Ext.Viewport({ //viewport contains the toolbar and the panel
				layout:'border',
				items:[	
					toolbar,
					panelConfig,
					panelPdf
				]
    }); 
    
    init();
});

function numericFct(event)
{
	var key =  event.keyCode ? event.keyCode : event.which ? event.which : event.charCode;
	
	if ((key > 47 && key < 58) || key == 8 || key == 9 || key == 37 || key == 39 || key == 46)
		return true;
	return false;
}

function onButtonClick(btn){ //when a button in the toolbar is clicked, it check its name to launch the action
	switch(btn.id){  
		case 'btn_generate' 	: GenerateBarcode();
								  break;
		case 'btn_new'	 		: newBarcode();
								  break;							
	}
}  

function newBarcode(){
	document.getElementById("BCodes").value = "";
	document.getElementById("BCodeType").value = "";
	document.getElementById("BCodeValue").value = "";
	document.getElementById("BCodeWidth").value = "";
	document.getElementById("BCodeHeight").value = "";
}

function init(){
	BCodeType = document.getElementById("BCodeType").outerHTML;
	getValues();
}

function getValues(){
	var bcodes = document.getElementById("BCodes").options[document.getElementById("BCodes").selectedIndex];
	if(bcodes.getAttribute("cstype") == ""){
		document.getElementById("BCodeNotSupported").style.display = "block";
		document.getElementById("BCodeType").outerHTML = BCodeType;
	} else {
		document.getElementById("BCodeNotSupported").style.display = "none";
	}
	document.getElementById("BCodeType").value = bcodes.getAttribute("cstype");
	document.getElementById("BCodeValue").value = bcodes.getAttribute("cstext");
	document.getElementById("BCodeWidth").value = bcodes.getAttribute("cswidth");
	document.getElementById("BCodeHeight").value = bcodes.getAttribute("csheight");

	if(readOnly == "true"){
		document.getElementById("BCodeValue").readOnly = "true";
		document.getElementById("BCodeWidth").readOnly = "true";
		document.getElementById("BCodeHeight").readOnly = "true";
		if(document.getElementById("BCodeType").value != ""){
			document.getElementById("BCodeType").outerHTML = "<input type='text' id='BCodeType' name='BCodeType' readOnly='true' value='" + bcodes.getAttribute("cstype") + "' />";
		}
	} else {
		document.getElementById("divBtn_add").style.display = "block";
	}
}

function GenerateBarcode(){
	document.getElementById('send').submit();
}
