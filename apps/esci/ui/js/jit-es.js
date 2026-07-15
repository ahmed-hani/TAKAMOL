$jit.ForceDirected.Plot.NodeTypes.implement( {
	'esCircle' : {
		'render' : function(node, canvas) {
    		var pos = node.pos.getc(true), 
    			dim = node.getData('dim');
    		var	color = node.getData('color'),
    			color2 = node.getData('color2') || '#fff';
    		var ctx = canvas.getCtx();
    		var grad = ctx.createRadialGradient(pos.x, pos.y, dim / 5, pos.x, pos.y, dim);
			grad.addColorStop(0, color);
			grad.addColorStop(1, color2);
			ctx.fillStyle = grad;
			this.nodeHelper.circle.render('fill', pos, dim, canvas);
		},
		'contains' : function(node, pos) {
	        var npos = node.pos.getc(true), 
            	dim = node.getData('dim');
	        return this.nodeHelper.circle.contains(npos, pos, dim);
		}
	},
	'esSquare' : {
		'render' : function(node, canvas) {
	        var pos = node.pos.getc(true), 
	        	dim = node.getData('dim');
		    var	color = node.getData('color'),
		    	color2 = node.getData('color2');
		    var ctx = canvas.getCtx();
		    var lingrad = ctx.createLinearGradient(pos.x, pos.y, pos.x, pos.y + dim);
		    lingrad.addColorStop(0, color);  //00ABEB '#0080ff' 
		    lingrad.addColorStop(1, color2);
			ctx.lineJoin = "round";
		    ctx.fillStyle = lingrad;
		    this.nodeHelper.square.render('fill', pos, dim, canvas);
		},
		'contains' : function(node, pos) {
	        var npos = node.pos.getc(true), 
            	dim = node.getData('dim');
	        return this.nodeHelper.square.contains(npos, pos, dim);
		}
	}
});
