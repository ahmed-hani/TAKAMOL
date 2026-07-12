
      function changestyle(img)
            {
       img.style.borderLeftColor="white";
       img.style.borderTopColor="white";
       img.style.borderRightColor="black";
       img.style.borderBottomColor="black";
       }

       function changestyleout(img)
       {
       img.style.borderColor="#c6c3c6";
       }

       function changestyleclick(img)
       {
       img.style.borderLeftColor="black";
       img.style.borderTopColor="black";
       img.style.borderRightColor="white";
       img.style.borderBottomColor="white";
       }
       


						
function fhelp(vNom, vDiv, vVal)
{
	if (vDiv.innerHTML!="")
		vDiv.innerHTML="";
	else
	{
		vDiv.innerHTML="<iframe name=cwindow src=ghelp.asp?ctr=" + vNom + "&sql=" + vVal + " width=550 height=200></iframe>";
	}
}
	
function fdoc()
{
	if (doc.innerHTML!="")
		doc.innerHTML="";
	else
	{
		var vFr="<iframe name=cwindow src=gattach.asp?code=" + frm1.locRow.value + "&table=" +  frm1.locTab.value + " width=550 height=250></iframe>";
		doc.innerHTML=vFr;
	}
}
	
function fnCheck(vVal)
{ 
  var vInp = document.all.tags("INPUT");
	for (var i=0; i<vInp.length; i++)
	{
		if (vInp[i].type=='checkbox')
			 vInp[i].checked=vVal;
	}
}

function fIconSel(vAct)
{
	if (window.event.srcElement.name!="logo" && window.event.srcElement.name != null)
	{
		window.open('gSubMenu.asp?name=' + window.event.srcElement.name, 'sub');
		for (var i=0; i<document.images.length;i++)
		{
			if (document.images[i].name!="logo")
			{
				document.images[i].filters.alpha.opacity=30;
				document.images[i].Selected=0;
			}
		}
		window.event.srcElement.filters.alpha.opacity=100;
		window.event.srcElement.Selected=1;
	}
}

function fnValidateForm(vFrm)
{
	vInp = document.all.tags("INPUT");	
	var vFld="";
	var vMand=0;
	var nl=String.fromCharCode(13,10);
	for (var i=0; i<vInp.length; i++)
	{
		if (vInp[i].className.match('Mand')!=null && vInp[i].value=="")
		{
			vMand=1;
			vFld=vFld + vInp[i].name + nl;
		}
	}
	vInp = document.all.tags("TEXTAREA");	
	for (var i=0; i<vInp.length; i++)
	{
		if (vInp[i].className.match('Mand')!=null && vInp[i].value=="")
		{
			vMand=1
			vFld=vFld + vInp[i].name + nl;
		}
	}
	if (vMand>0)
		alert(vFld + ' : Saisie obligatoire');
	else
		vFrm.submit();
}

		
function fAdmIconSel(vAct)
{
	if (window.event.srcElement.name!="logo" && window.event.srcElement.name != null)
	{
		window.open('gAdmSubMenu.asp?name=' + window.event.srcElement.name, 'sub');
		for (var i=0; i<document.images.length;i++)
		{
			if (document.images[i].name!="logo")
			{
				document.images[i].filters.alpha.opacity=30;
				document.images[i].Selected=0;
			}
		}
		window.event.srcElement.filters.alpha.opacity=100;
		window.event.srcElement.Selected=1;
	}
}

function makevisible(cur,which)
{
	if (which==0)
		cur.filters.alpha.opacity=100;
	else
	{
		if (cur.Selected!=1)
			cur.filters.alpha.opacity=30;
	}	
}

function ShowContent()
{
    var i=0;
    var s='';
    for (i=0;i<document.all.length;i++) {
      if (document.all(i).tagName == 'TD') {
        s += document.all(i).innerText;
      }
    }
    alert(s);
  }

  function MakeBold()
  {
    document.execCommand('bold');
  }


var win=null;
function OpenWindow(mypage)
{
	win=window.open(mypage);
}

//////////////
var win=null;

function NewWindow(mypage,myname,w,h,scroll,pos)
{
	if(pos=="random")
	{
		LeftPosition=(screen.width)?Math.floor(Math.random()*(screen.width-w)):100;
		TopPosition=(screen.height)?Math.floor(Math.random()*((screen.height-h)-75)):100;
	}
	if(pos=="center")
	{
		LeftPosition=(screen.width)?(screen.width-w)/2:100;
		TopPosition=(screen.height)?(screen.height-h)/2:100;
	}
	else if((pos!="center" && pos!="random") || pos==null)
	{
		LeftPosition=0;TopPosition=20
	}
	settings='width='+w+',height='+h+',top='+TopPosition+',left='+LeftPosition+',scrollbars='+scroll+',location=no,directories=no,status=no,menubar=no,toolbar=no,resizable=yes';
	win=window.open(mypage,myname,settings);
}

var rector=3
var stopit=0 
var a=1
function init(which)
{
	stopit=0
	shake=which
	shake.style.left=0
	shake.style.top=0
}

function rattleimage()
{
	if ((!document.all&&!document.getElementById)||stopit==1)
	return
	if (a==1)
	{
		shake.style.top=parseInt(shake.style.top)+rector
	}
	else if (a==2)
	{
		shake.style.left=parseInt(shake.style.left)+rector
	}
	else if (a==3)
	{
		shake.style.top=parseInt(shake.style.top)-rector
	}
	else
	{
		shake.style.left=parseInt(shake.style.left)-rector
	}
	if (a<4)
		a++
	else
		a=1
	setTimeout("rattleimage()",150)
}

function stoprattle(which)
{
	stopit=1
	which.style.left=0
	which.style.top=0
}


function checkrequired(which)
{
	var pass=true
	if (document.images)
	{
		for (i=0;i<which.length;i++)
		{
			var tempobj=which.elements[i]
			if (tempobj.name.substring(0,8)=="required")
			{
				if (((tempobj.type=="text"||tempobj.type=="textarea")&&tempobj.value=='')||(tempobj.type.toString().charAt(0)=="s"&&tempobj.selectedIndex==-1))
				{
					pass=false
					break
				}
			}
		}
	}
	if (!pass)
	{
		alert("One or more of the required elements are not completed. Please complete them, then submit again!")
		return false
	}
	else
	return true
}

function fnMultiDoc(vTarget)
{
	var vInp = document.all.tags("INPUT");	
	var nl=String.fromCharCode(13,10);
	var sep="/";
	var res="";
	for (var i=0; i<vInp.length; i++)
	{
		if (vInp[i].type=='checkbox' && vInp[i].checked==true)
		{
			if (res=="")
				res=vInp[i].name;
			else
				res=res + sep + vInp[i].name;
		}
	}
	if(res!="")
	{
		window.open('pcDoc.asp?Code=' + res,vTarget);
	}
}

