
var actualWinWidth;
var actualWinHeight;
var actualDocHeight;

function simulateRefresh(){}
function savedRefresh(){
    fDoRefresh();
}
function timedRefresh( cmd ){
    lastCmd = cmd;
    fRefreshPage = savedRefresh;
    setTimeout('fRefreshPage()',5000);
}
function fRefreshPage() {
    fDoRefresh();
}


var lastCmd;
function fDoRefresh( WinWidth ) {
    // Replace "document.location.href = document.location" which produces error 403
    $.ajax( {
        type : 'POST',
        url : "Capture?Action=Run&Cmd=" + lastCmd + "&Template=/apps/capture/templates/jobexecution&UseFM=yes",
        success : function(result) {
            $(window).html(result);
            },
        dataType : "html"
    });
}


function GetElt(id){
    
    return document.getElementById(id);
}

function move(e) {
    
   	var cursor = GetElt("cursor");
   	if (cursor) {
   	
	    if (navigator.appName!="Microsoft Internet Explorer") {
	        cursor.style.left=e.pageX + 5+"px";
	        cursor.style.top=e.pageY + 10+"px";
	    }
	    else {
	        cursor.style.left=20+event.x+document.body.scrollLeft+"px";
	        cursor.style.top=10+event.y+document.body.scrollTop+"px";
	    }
	}
}

document.onmousemove = move; 

function fShow(text) {
    fRefreshPage = simulateRefresh;
   	var cursor = GetElt("cursor");
   	if (cursor) {
   	
	    cursor.innerHTML = text;
	    cursor.style.display = "block";
	}
}

function fHide() {

   	var cursor = GetElt("cursor");
   	if (cursor) {
   	
	    cursor.style.display ="none";
	}
  fRefreshPage = savedRefresh;
  timedRefresh();
}

// Au chargement, stocker la taille de la fenetre
function fGetWinSize() {
    
    if (document.all) {
        // Alors IE ...
        actualWinWidth = (document.body.offsetWidth);
        actualWinHeight = (document.body.offsetHeight);
        actualDocHeight = (document.body.scrollHeight);
    }
    else {
        // Netscape, Firefox
        actualWinWidth = (window.innerWidth);
        actualWinHeight = (window.innerHeight);
        actualDocHeight = (document.height);
    }
    setTimeout("fCheckWinSize()",500);
}


// Verifier regulierement si l'utilisateur a modifie la taille de la fenetre
function fCheckWinSize() {
    
    if (document.all) {
        // Alors IE ...
        var WinWidth = (document.body.offsetWidth);
        if(WinWidth != actualWinWidth){
            fDoRefresh();
        }
    }
    else {
        // Netscape, Firefox
        var WinWidth = (window.innerWidth);
        if(WinWidth != actualWinWidth){
            fDoRefresh();
        }
    }
    setTimeout("fCheckWinSize()",500);
}

function fTimeAndScale( sec_time_duration, sec_current_marker ) {
    
    // Stocker la taille actuelle de la fenetre
    if (document.all) {
        // Alors IE ...
        var winwidth = (document.body.offsetWidth);
    }
    else {
        // Netscape, Firefox
        var winwidth = (window.innerWidth);     
    }

    // Renseigner la legende de l'axe des Y avec le ratio temps/pixel
    var scale = sec_time_duration / actualWinWidth;
    var preciseScale = scale;
    scale = Math.round(scale);
    var obj = document.getElementById('YaxisLegend');
    if (obj) {
        obj.innerHTML = "<font size='font-size:0.8em'><b>Temps pr�sent</b><br/><i>�chelle : " + scale + " secondes/pixels</i></font>";
    }

    // Positionner la l�gende de l'axe du temps
    var yaxis = document.getElementById("YaxisLegend");
    var esposition = yaxis.getAttribute("esPosition");
    esposition = esposition / scale;
    yaxis.style.left = esposition;   

    // Enlever 5px a la hauteur parce que IE n'aime pas faire comme tout le monde

    document.getElementById('pix').height = actualDocHeight*1 - 17 ;

    if(document.all){
      //Rectifier la position pour IE 
      var vIE_DivPos = Math.round( sec_current_marker / preciseScale * 0.95 );
      document.getElementById('YaxisDiv').style.left = vIE_DivPos;
    }else{
      document.getElementById('YaxisDiv').style.left = Math.round(sec_current_marker / preciseScale);
      document.getElementById('YaxisDiv').style.left = Math.round(sec_current_marker / preciseScale) + "px";
    }

    // Attribuer la largeur globale a la Table
    var maintable = document.getElementById('maintable');
    var tablesize = winwidth - 17;
    maintable.setAttribute('width', tablesize);

    // Lister tous les div, puis les retailler
    var divlist = document.getElementsByTagName("div");
    for (i=0; i < divlist.length; i++) {
        
        if (divlist[i].getAttribute("csName") == "jobdiv"){
            var divWidth = divlist[i].getAttribute("eswidth");
            divWidth = divWidth / scale;
            divlist[i].style.left = divWidth;
        }
    }      

    // Lister tous les elements TD dont la taille est relative a la taille de l'ecran
    var list = document.getElementsByTagName("td");
    for (i=0; i < list.length; i++) {

        if (list[i].getAttribute("csName")) {
            var eswidth = list[i].getAttribute("eswidth");
            var ratiosize = winwidth * eswidth;
            ratiosize = ratiosize / sec_time_duration;
            ratiosize = Math.round(ratiosize);

            // On interdit les valeurs inferieures a 1 pour avoir une valeur de width
            // coherente
            
            if ((list[i].getAttribute("csName") == "stepCell")) {
                if (ratiosize < 10) {
                    ratiosize = 10;
                }
            }
            else {
                if (ratiosize < 4) {
                    ratiosize = 4;
                }
            }

            // Attribuer le ratio a chaque element
            if (document.all) {
                // Alors IE ...
                list[i].setAttribute("width" , ratiosize*1); // *1 pour forcer un nombre
            }
            else {
                // Netscape, Firefox
                list[i].width = ratiosize*1; // *1 pour forcer un nombre
            }               
        }
    }          
}

function fResizeCells() {
    if (document.all) {
        // Alors IE ...
        var screenWidth = (document.body.offsetWidth);
        var screenHeight = (document.body.offsetHeight);
    }
    else {
        // Netscape, Firefox
        var screenWidth = (window.innerWidth);
        var screenHeight = (window.innerHeight);
    }

    var cellWidth = screenWidth / 24;
    cellWidth = Math.round(cellWidth);
    var cells = document.getElementsByTagName('td');
    for (var j=0 ; j<cells.length ; j++) {
        if (cells[j].className == "tdHourNight" || cells[j].className == "tdHour") {
            cells[j].setAttribute("width", cellWidth);
        }
    }
    // Maintenant, on g�re la hauteur de la table
    var globalHeight = document.getElementById('globalHeight').innerHTML;
    if (globalHeight <= screenHeight) {
        // il n'y a pas de scroll
        document.getElementById('hoursTable').setAttribute('height', "100%");
    }
    else {
        // il y a un scroll
        document.getElementById('hoursTable').setAttribute('height', globalHeight);
    }  
}

function findFrame() {
    // trouver le header
    var targetFrame;
    if (window.parent.frames['Header']) {
        targetFrame = window.parent.frames['Header'];
    }
    else if (window.parent.parent.frames['Header']) {
        targetFrame = window.parent.parent.frames['Header'];
    }
    return targetFrame;
}

function fGetScrollPos() {
    // r�cup�rer la position actuelle du scroll
    var actualScrollPosition;
    if (document.all) {
        // sous IE ...
        actualScrollPosition = document.body.scrollTop;
    }
    else {
        // sous firefox et momo
        actualScrollPosition = window.pageYOffset;
    }
    // la sauvegarder dans la frame top
    var headers = findFrame();
    if (headers) {
        headers.fSaveScrollPos( actualScrollPosition );
    }
}

function fScrollToSavedPos() {
    // charger la position du scroll depuis la frame Header ou elle a �t� stock�e
    var headers = findFrame();
    if (headers) {
        var savedPos = headers.fSaveScrollPos();
        window.scrollTo( 0, savedPos );
    }
}
