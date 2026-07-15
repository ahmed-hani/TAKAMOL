CKEDITOR.dialog.add( 'linkDoc', function( editor ) {  

   return {  
	title : 'add doc link', 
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
			src : editor.config.baseHref + "/ELUtilities?action=getDocuments&Service=Documents&SpaceId="+editor.config.SPACE_ID+"&Template=apps/everlinked/templates/wiki/viewEdition/listDocLinks.htm&CKEDITOR="+editor.name+"&uploadDoc=false",  
			width : 600, height : 400 - (CKEDITOR.env.ie ? 10 : 0)  
			}]  
		 }], 
	  buttons : []  

    };  

 } ); 