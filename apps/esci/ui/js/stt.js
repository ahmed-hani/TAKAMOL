var currentScroll = 0;
var currentWord =-1;
var autoScroll = true;

$(document).ready(function(){
	$("#media").bind('timeupdate', playing);
	
	$("#stt-text").click(function(event) {
		var elt = event.target;
		var stime = elt.id;
		if (stime) {
			seekMedia(stime);
		}
	});
});

function seekMedia(i){
	 $('#media')[0].currentTime = i;
}

function playing() {
	var oldWord = currentWord;
	if (currentWord == -1) {
		currentWord = 0;
	}

	var loop = true;
	while (loop) {
		loop = false;
		if (currentWord + 4 < $('span').length) {
			if ($('span')[currentWord].id < this.currentTime) {
				currentWord++;
				loop = true;
			}
		}
		if (currentWord > 0) {
			if ($('span')[currentWord - 1].id > this.currentTime) {
				currentWord--;
				loop = true;
			}
		}
	}
	if (currentWord != oldWord) {
		colors(oldWord, currentWord);
	}
	if (autoScroll) {
		var div = $("#stt-text");
		if (div.length == 0) return;
		
		currentScroll = div.scrollTop() + ($("span")[currentWord].offsetTop - (div[0].offsetTop + div.scrollTop() + div.height() / 2));
		if (currentScroll < 0) {
			currentScroll = 0;
		}
		div.scrollTop(currentScroll);
	}
}


function  colors(oldWord, currentWord ){
	if(oldWord != -1){
		$('span')[oldWord].style.backgroundColor = "white";
	}
	$('span')[currentWord].style.backgroundColor= "silver";
}

function changeAutoScroll(){
	if(autoScroll){
		autoScroll = false;
		$('.autoScroll').val("start auto-scroll");
	}
	else {
		autoScroll = true;
		$('.autoScroll').val("stop auto-scroll");
		
	}
	
}