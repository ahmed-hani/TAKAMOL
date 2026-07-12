CKEDITOR.dialog.add( 'linkWiki', function( editor ) {  

   return {  
	title : 'link Wiki', 
	minWidth : 600, 
	minHeight : 400,  
	contents :[{  
		 id : 'tab1',
		 label : '',
		 title : '',
		 expand : true,
		 padding : 0,
		 elements :[{  
			type : 'iframe',  
			src : editor.config.baseHref + "/ELUtilities?action=getWikiSpaces&Service=Wiki&Template=apps/everlinked/templates/wiki/viewEdition/listWikiLinks.htm&CKEDITOR="+editor.name,  
			width : 600, height : 400 - (CKEDITOR.env.ie ? 10 : 0)  
			}]  
		 }], 
	  buttons : []  

    };  

 } ); 
