function resizeIframe(ifr, margin, isIcon) {
	if (typeof (window.innerWidth) == 'number') {
		// Non-IE & IE9 (Document Mode : IE9)
		myHeight = window.innerHeight;
	} else if (document.documentElement
			&& (document.documentElement.clientWidth || document.documentElement.clientHeight)) {
		// IE 6+ in 'standards compliant mode'
		myHeight = document.documentElement.clientHeight;
	} else if (document.body
			&& (document.body.clientWidth || document.body.clientHeight)) {
		// IE 4 compatible
		myHeight = document.body.clientHeight;
	}

	myHeight = (myHeight) * 1 - (margin) * 1;

	var mframe = document.getElementById(ifr);
	mframe.style.height = (myHeight) * 1 + "px";

	if (isIcon == true) {
		var iconPos = myHeight / 2;
		document.getElementById("iconPos").style.top = (iconPos) * 1 + "px";
	}
}

function loaderManage() {
	document.getElementById("container_loading").style.display = "none";
	document.getElementById("container_loaded").style.display = "block";
}
