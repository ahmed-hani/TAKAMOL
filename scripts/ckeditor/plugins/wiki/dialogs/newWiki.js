CKEDITOR.dialog.add( 'newWiki', function( editor ) {  

   return {  
	title : 'new Wiki', 
	minWidth : 800, 
	minHeight : 400,  
	contents :[{  
		 id : 'tab1',
		 label : '',
		 title : '',
		 expand : true,
		 padding : 0,
		 elements :[{  
			type : 'iframe',  
			src : editor.config.baseHref + "/ELUtilities?SpaceId="+editor.config.SPACE_ID+"&Service=Wiki&action=newWiki&removeSysCat=false&Template=apps/everlinked/templates/wiki/viewEdition/newWiki.htm&UseFM=yes&CKEDITOR="+editor.name,  
			width : 800, height : 400 - (CKEDITOR.env.ie ? 10 : 0)  
			}]  
		 }], 
	  buttons : []  

    };  

 } ); 
