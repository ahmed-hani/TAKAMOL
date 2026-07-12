    var colors = new Array("lightblue", "#FF0000","#FF9900","#FFFF99","#00FF00","#00FF99","#99FFFF","#0000FF","#9900FF","#FF99FF");


    function mouseOverPath( id, i) {
    	var td = getRelatedTD(id, i);

    	td.style.backgroundColor = colors[i%colors.length];
    }

    function mouseOutPath( id, i) {
    	var td = getRelatedTD(id, i);

    	td.style.backgroundColor = "white";
    }


    function getRelatedTD(id, i) {
    	var tdid = id + "_" + i;
    	return document.getElementById(tdid);
    }


    function showPieForTable(table) {
    	var vals = new Array();
    	var names = new Array();
    	var nodes = table.childNodes;
    	var tbody = null;
    	for (var i = 0, ii = nodes.length; (i < ii) && (tbody == null); i++) {
    		if ('TBODY' == nodes[i].nodeName) {
    			tbody = nodes[i]
    		}
    	}
    	nodes = tbody.childNodes;
    	var a = 0;
    	var skipRow = 0;
        var val = 0;
        var name = null;
    	for (var i = 0, ii = nodes.length; (i < ii) ; i++) {
    		if ('TR' == nodes[i].nodeName) {
    			if (skipRow == 0) {
    	            name = null;
                    val = 0;
    			}

    			var tds = nodes[i].childNodes;
    			for (var u = 0, uu = tds.length; (u < uu) ; u++) {
    				if ('TD' == tds[u].nodeName) {
    					if (name == null) {
    						var rspn = parseInt(tds[u].getAttribute('rowspan'));
    						if (rspn > 1) {
    							skipRow = rspn;
    						}
    						name = tds[u].childNodes[0].nodeValue;

    						var span = document.createElement("SPAN");
    						tds[u].id = table.id + "_" + a;
    						tds[u].insertBefore(span, tds[u].childNodes[0]);
    						writeSquare(span, colors[a%colors.length]);

    					}
    					else {
    						var tmp = parseInt(tds[u].childNodes[0].nodeValue);
    						if (tmp >= 0) {
        						val = val + tmp;
    						}
    					}
    				}
    			}
        		if (skipRow > 0) {
        			skipRow = skipRow - 1;
        		}
        		if ((skipRow <= 0) || (i == (ii-1)))  {
        			skipRow = 0;
        			names.push(name);
        			vals.push(val);
        			a = a+1;
        		}
    		}
    	}

    	writePieSVG(table.id , names, vals)
    }


    function writeSquare(elt, color) {
      var txtSVG='<svg xmlns="http://www.w3.org/2000/svg" version="1.1" width="12" height="12" viewbox="0 0 10 10" preserveAspectRatio="xMidYMid Slice"><g transform="scale(0.3)">';

      txtSVG=txtSVG+'<rect x="0" y="0" width="30" height="30" stroke="black" stroke-width="1"   fill="'+color+'"/>';
      txtSVG=txtSVG+'</g></svg>';


        elt.innerHTML = txtSVG;
    }

    function writePieSVG(idtable, names, vals) {
    //  var data = document.getElementById(id).innerHTML;
      var idDiv = idtable + "SVG";
      var tot = 0;
      for (var i = 0; i < vals.length; i++) {
        tot += vals[i];
        vals[i] = tot;
      }
      var sum = 0;
      for (var i = 0; i < vals.length; i++) {
        vals[i] = ((vals[i] * 3.1415296 * 2) / tot);
      }
      var txt="";
      var txtSVG='<svg xmlns="http://www.w3.org/2000/svg" version="1.1" width="150" height="150" viewbox="0 0 100 100" preserveAspectRatio="xMidYMid Slice"><g transform="translate(50,50) scale(0.3, 0.2)">';

      var limite = vals[vals.length-1]/2;
      for (var i = 0; i < vals.length; i++) {
    	if (i == 0) {
         	 txtSVG=txtSVG+'<path  d="M -100 0 L -100,0 L -100,10 A 100 100 0 0 0 100,10 L 100,0 Z" stroke="black" stroke-width="1" fill="lightgrey" />';
     		if (vals[0] > limite) {
	   			 txtSVG=txtSVG+'<path onmouseover="mouseOverPath( \''+idtable+'\', \''+i+'\')"  onmouseout="mouseOutPath( \''+idtable+'\', \''+i+'\')"  d="M 0 0 L 0,100 A 100 100 0 1 0 '+100*Math.sin(vals[i])+','+100*Math.cos(vals[i])+' Z" stroke="black" stroke-width="1" fill="'+colors[i%colors.length]+'" >';
	   		}
	   		else {
	   			 txtSVG=txtSVG+'<path onmouseover="mouseOverPath( \''+idtable+'\', \''+i+'\')"  onmouseout="mouseOutPath( \''+idtable+'\', \''+i+'\')"  d="M 0 0 L 0,100 A 100 100 0 0 0 '+100*Math.sin(vals[i])+','+100*Math.cos(vals[i])+' Z" stroke="black" stroke-width="1" fill="'+colors[i%colors.length]+'" >';
	   		}
    	}
    	else {
    		if ((vals[i]-vals[i-1]) > limite) {
    			 txtSVG=txtSVG+'<path onmouseover="mouseOverPath( \''+idtable+'\', \''+i+'\')"  onmouseout="mouseOutPath( \''+idtable+'\', \''+i+'\')"  d="M 0 0 L '+100*Math.sin(vals[i-1])+','+100*Math.cos(vals[i-1])+' A 100 100 0 1 0 '+100*Math.sin(vals[i])+','+100*Math.cos(vals[i])+' Z" stroke="black" stroke-width="1" fill="'+colors[i%colors.length]+'" >';
    		}
    		else {
    			 txtSVG=txtSVG+'<path onmouseover="mouseOverPath( \''+idtable+'\', \''+i+'\')"  onmouseout="mouseOutPath( \''+idtable+'\', \''+i+'\')"  d="M 0 0 L '+100*Math.sin(vals[i-1])+','+100*Math.cos(vals[i-1])+' A 100 100 0 0 0 '+100*Math.sin(vals[i])+','+100*Math.cos(vals[i])+' Z" stroke="black" stroke-width="1" fill="'+colors[i%colors.length]+'" >';
        	}
    	}
    	txtSVG=txtSVG+'<animateTransform begin="mouseover" attributeName="transform" attributeType="XML" type="scale" from="1" to="1.5" dur="0.6s" fill="freeze" />';
    	txtSVG=txtSVG+'<animateTransform begin="mouseout" attributeName="transform" attributeType="XML" type="scale" from="1.5" to="1" dur="0.2s" fill="freeze" />';
    	txtSVG=txtSVG+'</path>';
        txt += names[i] + "\r\n";
      }
    txtSVG=txtSVG+'</g></svg>';


        document.getElementById(idDiv).innerHTML = txtSVG;
    }

    function showSVG() {
    	var docs = document.getElementsByTagName('TABLE');
    	for(var i = 0; i < docs.length; i++) {
    		if (docs[i].id.substring(0,5) == "workt") {
    			showPieForTable(docs[i]);
    		}
    	}
    }

