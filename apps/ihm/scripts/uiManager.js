	var screenWidth;
	var screenHeight;
 	if( typeof( window.innerWidth ) == 'number' ) {
		//Non-IE & IE9 (Document Mode : IE9)
		screenWidth = window.innerWidth;
		screenHeight = window.innerHeight;
	} else if( document.documentElement && ( document.documentElement.clientWidth || document.documentElement.clientHeight ) ) {
		//IE 6+ in 'standards compliant mode'
		screenWidth = document.documentElement.clientWidth;
		screenHeight = document.documentElement.clientHeight;
	} else if( document.body && ( document.body.clientWidth || document.body.clientHeight ) ) {
		//IE 4 compatible
		screenWidth = document.body.clientWidth;
		screenHeight = document.body.clientHeight;
	}
 	
 	function doResize(){
 	 	if( typeof( window.innerWidth ) == 'number' ) {
 			//Non-IE & IE9 (Document Mode : IE9)
 			screenWidth = window.innerWidth;
 			screenHeight = window.innerHeight;
 		} else if( document.documentElement && ( document.documentElement.clientWidth || document.documentElement.clientHeight ) ) {
 			//IE 6+ in 'standards compliant mode'
 			screenWidth = document.documentElement.clientWidth;
 			screenHeight = document.documentElement.clientHeight;
 		} else if( document.body && ( document.body.clientWidth || document.body.clientHeight ) ) {
 			//IE 4 compatible
 			screenWidth = document.body.clientWidth;
 			screenHeight = document.body.clientHeight;
 		}		
 	}