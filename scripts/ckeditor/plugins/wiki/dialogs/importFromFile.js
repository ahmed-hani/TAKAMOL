CKEDITOR.dialog.add( 'importFromFile', function( editor ) {  

   return {  
	title : 'import From File', 
	minWidth : 300, 
	minHeight : 100,  
	contents :[{  
		 id : 'tab2',
		 label : '',
		 title : '',
		 expand : true,
		 padding : 0,
		 elements :[{  
			type : 'iframe',  
			src : editor.config.baseHref+"ShowPage?Template=apps/everlinked/templates/wiki/viewEdition/ImportTextFromFile.htm&CKEDITOR="+editor.name,
			width : 300, height : 100 - (CKEDITOR.env.ie ? 10 : 0)  
			}]  
		 }], 
	  buttons : []  

    };  

 } ); 
function endsWith(str, suffix) {
    return str.indexOf(suffix, str.length - suffix.length) !== -1;
}