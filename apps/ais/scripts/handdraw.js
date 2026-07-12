var __handdraw;

function getHandDraw() {

	return __handdraw;
}

function ESHandDraw(container, image,width,height) {
	this.id = "eshanddraw_id";
	this.container;
	this.image;
	this.canvas;
	this.w=width;
	this.h=height;
	this.color = "blue";
	this.lineWidth = 4;
	this.prevX = 0;
	this.currX = 0;
	this.prevY = 0;
	this.currY = 0;
	this.dot_flag = false;
	this.flag = false;
	this.init(container, image);
	this.mode = "pen";
	this.dirty = false;
	this.annotation = null;
	__handdraw = this;
}

ESHandDraw.prototype.init = function(containerID, imageID) {
	var container = document.getElementById(containerID);
	var image = document.getElementById(imageID);
	this.container = container;
	this.image = image;
	this.canvas = document.getElementById(this.id);
	if (!this.canvas) {
		this.canvas = document.createElement('canvas');
		this.canvas.id = "eshanddraw_id";
		this.canvas.width = this.w;//image.clientWidth;
		this.canvas.height = this.h;//image.clientHeight;
		this.canvas.style.setProperty('width', ''+this.w+'px') ;
		this.canvas.style.setProperty('height', ''+this.h+'px') ;
		this.canvas.style.zIndex = 100;
		this.canvas.style.cursor = "crosshair";
		this.canvas.style.position = "absolute";
		this.canvas.style.top = 0;// image.getBoundingClientRect().top;
		this.canvas.style.left = 0;// image.getBoundingClientRect().left;
		this.canvas.style.border = "2px solid red";
		container.appendChild(this.canvas);

		this.canvas.addEventListener("mousemove", function(e) {
			getHandDraw().findxy('move', e, false)
		}, false);
		this.canvas.addEventListener("mousedown", function(e) {
			getHandDraw().findxy('down', e, false)
		}, false);
		this.canvas.addEventListener("mouseup", function(e) {
			getHandDraw().findxy('up', e, false)
		}, false);
		this.canvas.addEventListener("mouseout", function(e) {
			getHandDraw().findxy('out', e, false)
		}, false);
		this.canvas.addEventListener("touchmove", function(e) {
			getHandDraw().findxy('move', e, true)
		}, false);
		this.canvas.addEventListener("touchstart", function(e) {
			getHandDraw().findxy('down', e, true)
		}, false);
		this.canvas.addEventListener("touchend", function(e) {
			getHandDraw().findxy('up', e, true)
		}, false);
	}

//	this.w = this.canvas.width;
//	this.h = this.canvas.height;
	this.clear();
	

}
ESHandDraw.prototype.resize = function() {

	this.canvas.style.width = this.image.clientWidth;
	this.canvas.style.height = this.image.clientHeight;

	this.w = this.canvas.width;
	this.h = this.canvas.height;
}
ESHandDraw.prototype.getCanvas = function() {
	return this.canvas;
}

ESHandDraw.prototype.getContext = function() {
	return this.getCanvas().getContext("2d");
}

ESHandDraw.prototype.clear = function() {
	if(!this.annotation){
		this.dirty = false;
	}else{
		this.dirty = true;
	}
	
	return this.getContext().clearRect(0, 0, this.w, this.h);
}

ESHandDraw.prototype.show = function(annotation) {

	this.canvas.style.display = "";
	this.clear();
	this.resize();
	this.annotation = annotation;
	if(annotation){
		this.editAnnotation(annotation);
		$("#"+annotation.divId).hide();
	}
	

}
ESHandDraw.prototype.hide = function() {
	this.getCanvas().style.display = "none";
//	this.getCanvas().remove();
	this.getCanvas().parentNode.removeChild(this.getCanvas());//IE issue, doesnt support remove
	if(this.annotation){		
		$("#"+this.annotation.divId).show();
		this.annotation=null;
	}
	__handdraw = null;

}
ESHandDraw.prototype.findxy = function(res, e, isTouch) {
	if (res == 'up' || res == "out") {
		this.flag = false;
	}
	
	var ctx = this.getContext();
	var canvas = this.getCanvas();
	var mouseX;
	var mouseY;

	var rx = this.canvas.width - parseFloat(0.1+this.canvas.style.width.replace("px", ""));
	var ry = this.canvas.height - parseFloat(0.1+this.canvas.style.height.replace("px", ""));
	
	if(isTouch){
		e.preventDefault();
		rect = this.canvas.getBoundingClientRect();
		mouseX = e.targetTouches[0].pageX - rect.left;
		mouseY = e.targetTouches[0].pageY - rect.top;
	}
	else{
		if (e.offsetX) {
			mouseX = e.offsetX;
			mouseY = e.offsetY;
		} else if (e.layerX) {
			mouseX = e.layerX;
			mouseY = e.layerY;
		}
	}
	
	// take into consideration the resize
	mouseX = mouseX; //* this.canvas.width / parseFloat(this.canvas.style.width.replace("px", ""));
	mouseY = mouseY; //* this.canvas.height / parseFloat(this.canvas.style.height.replace("px", ""));

	if (res == 'down') {
		this.prevX = this.currX;
		this.prevY = this.currY;
		this.currX = mouseX - canvas.offsetLeft;
		this.currY = mouseY - canvas.offsetTop;

		this.flag = true;
		this.dot_flag = true;
		if (this.dot_flag) {
			ctx.beginPath();
			ctx.fillStyle = this.color;
			ctx.fillRect(this.currX, this.currY, this.lineWidth, this.lineWidth);
			ctx.closePath();
			this.dirty = true;
			this.dot_flag = false;
		}
	}
	if (res == 'move') {
		if (this.flag) {
			this.prevX = this.currX;
			this.prevY = this.currY;
			this.currX = mouseX - canvas.offsetLeft;
			this.currY = mouseY - canvas.offsetTop;
			this.draw();
		}
	}

}
ESHandDraw.prototype.draw = function() {
	var ctx = this.getContext();
	this.dirty = true;

	if (this.mode == "pen") {
		ctx.beginPath();
		ctx.globalCompositeOperation = "source-over";
		ctx.moveTo(this.prevX, this.prevY);
		ctx.lineTo(this.currX, this.currY);
		ctx.strokeStyle = this.color;
		ctx.lineWidth = this.lineWidth;
		ctx.lineJoin = "round";
		ctx.closePath();

		ctx.stroke();
	} else {
		ctx.beginPath();
		ctx.globalCompositeOperation = "destination-out";
		ctx.arc(this.prevX, this.prevY, 50, 0, Math.PI * 2, false);
		ctx.fill();
		ctx.closePath();
	}
	ctx.globalCompositeOperation = "source-over";
}

ESHandDraw.prototype.penMode = function() {
	this.mode = "pen";
}

ESHandDraw.prototype.eraserMode = function() {
	this.mode = "eraser";
}

ESHandDraw.prototype.changeColor = function(c) {
	this.color = c;
}

ESHandDraw.prototype.changeLineWidth = function(width) {
	this.lineWidth = width;
}

ESHandDraw.prototype.isActive = function() {
	var c = this.getCanvas();
	return c && c.style.display == "";
}

ESHandDraw.prototype.isDirty = function() {
	return this.dirty;
}

ESHandDraw.prototype.editAnnotation = function(annotationProperties) {
	this.drawImageFromBase64(annotationProperties.ANNOTATION_DATA.image);
}

ESHandDraw.prototype.drawImageFromBase64 = function(base64) {
	var image = new Image();
	image.onload=function(){
		getHandDraw().drawImage(this);
	}
	image.src = "data:image/png;base64," + base64;
	
}
ESHandDraw.prototype.drawImage = function(image) {
	this.getContext().drawImage(image, 0, 0);
	//this.dirty = true;
}

ESHandDraw.prototype.getWidth = function() {
	return parseFloat(this.canvas.style.width.replace("px", ""));
}
ESHandDraw.prototype.getHeight = function() {
	return parseFloat(this.canvas.style.height.replace("px", ""));
}

ESHandDraw.prototype.getBase64Data = function() {
	var base64Img = this.canvas.toDataURL('image/png', 1);
	base64Img = base64Img.replace(/^data\:image\/\w+\;base64\,/, '');
	return base64Img;
}

ESHandDraw.prototype.getAnnotationProperties = function() {	
	return this.annotation;
}

