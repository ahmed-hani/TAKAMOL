
function HtmlEditor(window,document)
{
	/*
	 * 			add.setShowTable(values.showTable);
			add.setReadonly(values.readonly);
			add.setName(i);
			add.setLanguage("${se.language1}");
			add.setId("MainForm");
	 */
	this.ownerWin = window;
	this.ownerDoc = document;
	this.obj  =null;
	this.showTable = "";
	this.readonly="";
	this.name="";
	this.language="";
	this.objectValue = "";
	this.isMand="";
	this.translatedName="";
}

HtmlEditor.prototype.setIsMand=function(value)
{
	this.isMand=value;
}

HtmlEditor.prototype.setTranslatedName=function(value)
{
	this.translatedName = value;
}

HtmlEditor.prototype.setObjectValue=function(value)
{
	this.objectValue = value;
}

HtmlEditor.prototype.setReadonly=function(value)
{
	this.readonly = value;
}

HtmlEditor.prototype.setShowTable=function(value)
{
	this.showTable = value;
}

HtmlEditor.prototype.setLanguage=function(value)
{
	this.language = value;
}

HtmlEditor.prototype.setName=function(value)
{
	this.name=value;
}

HtmlEditor.prototype.setId=function(value)
{
	this.obj=value;
}

HtmlEditor.prototype.initiate=function()
{
	var tr = document.createElement("tr");
	tr.id="tr_"+this.name;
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
	
	var div1 = document.createElement("div");
	div1.id="summernote_main";
	div1.className = "summernote_main";
	
	var div2 = document.createElement("div");
	div2.id="summernote_"+this.name;
	div2.style.width = "400px";
	
	td2.append(div1);
	td2.append(div2);
	
	var inputReal = document.createElement("input");
	inputReal.id=this.name;
	inputReal.setAttribute("type","textarea");
	inputReal.setAttribute("isMand",this.isMand)
	
	td2.append(inputReal);
	
	this.ownerWin.document.getElementById(this.obj).append(tr);
    $('#'+this.name).css("display","none");
    
	var direction = "ltr";
	if(this.language=="AR"){
		direction = "rtl";
	}
	
	
     $('#summernote_'+this.name).froalaEditor({
		toolbarButtons: 
			['bold', 'italic', 'underline','color', 
			'strikeThrough',
			'insertTable',
			'|','outdent', 'indent','clearFormatting','formatOL', 'formatUL','align', 'paragraphFormat', 'fontSize', 'fullscreen','insertLink','fontFamily','specialCharacters','codeView'],
			heightMax: 450,
			direction: direction,
			language: 'ar'
		});
     $('.summernote_main').css("width","calc(100% - 45px)");
     $('.summernote_main').css("margin-bottom","10px");
     
		if(this.objectValue != null && this.objectValue != "")
		{
			$('#'+this.name).val(this.objectValue);
    		$('#summernote_'+this.name).froalaEditor('html.set', this.objectValue);
		}
		
		
			
    $('#summernote_'+this.name).on('froalaEditor.blur', { id: this.name, language: this.language }, function(event) {
    	var val = $('#summernote_'+event.data.id).froalaEditor('html.get');
    	if(event.data.language=="AR"){
			var styleP = val.indexOf("<style>*{direction:rtl;}table{width:100% !important;}</style>");
			if(styleP < 0){
				val += "<style>*{direction:rtl;}table{width:100% !important;}</style>";
			}
		}
    	var n = val.indexOf("<table border");
    	if(n < 0)
			val = val.replace("<table","<table border='1'");
    	
    	$('#'+event.data.id).val(val);
//    	$('#'+event.data.id).val($('#summernote_'+event.data.id).summernote('code'));
    	});
    if(this.readonly == 'true')  $('#summernote_'+this.name).froalaEditor('edit.off');
    
}