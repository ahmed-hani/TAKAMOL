function ESencode(text){
	return escape(text);
}

function ESdecode(text){
	return decodeURIComponent(text);
}
function ESformat(text,number){

	if(text.length>number){
		return text.substr(0,number)+"~";
	}else{
		return text;
	}
}	