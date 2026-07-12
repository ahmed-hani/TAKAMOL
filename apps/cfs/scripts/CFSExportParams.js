        function CFSExportParams() {
            this.attsDEM = [];
            this.attsTRE = [];
            this.attsHIS = [];
            this.attsANN = [];
            this.attsDOCS = [];
        }   

        CFSExportParams.TYPE_DEMAND = "DEMAND";
        CFSExportParams.TYPE_TREATMENT = "TREATMENT";
        CFSExportParams.TYPE_HISTORY = "HISTORY";
        CFSExportParams.TYPE_ANNOTATION = "ANNOTATION";
        CFSExportParams.TYPE_DOCUMENTS = "DOCUMENTS";


        CFSExportParams.prototype.getAttributes = function(type) {
           var attributes = null; 
           switch (type) {
                case CFSExportParams.TYPE_DEMAND :
                    attributes =  this.attsDEM;
                    break;
                case CFSExportParams.TYPE_TREATMENT :
                    attributes =  this.attsTRE;
                    break;
                case CFSExportParams.TYPE_HISTORY :
                    attributes =  this.attsHIS;
                    break;
                case CFSExportParams.TYPE_ANNOTATION :
                    attributes =  this.attsANN;
                    break;
           }
           return attributes;
        }
        
        CFSExportParams.prototype.setAttributes = function(type, attributes) {
            var atts = this.getAttributes(type);
            
            while (atts.pop()) {}
            for (var i=0; i<attributes.length; i++) {
                atts.push(attributes[i]);
            }
        }

        CFSExportParams.prototype.addAttribute = function(type, attribute) {
            var attributes = this.getAttributes(type)
            attributes.push(attribute);   
        }

        CFSExportParams.prototype.setDocumentAttributes = function(typeDoc, attributes) {
            this.attsDOCS[typeDoc] = attributes;
        }

        CFSExportParams.prototype.addDocumentAttribute = function(typeDoc, attribute) {
            var attributes = this.attsDOCS[typeDoc];
            if (!attributes) {
                attributes = [];
                this.attsDOCS[typeDoc] = attributes;
            }
            attributes.push(attribute);   
        }
        
        
        CFSExportParams.prototype.toQueryString = function() {
            var qs = CFSExportParams.TYPE_DEMAND +".Attributes=" +  this.getAttributes(CFSExportParams.TYPE_DEMAND)
            + "&" + CFSExportParams.TYPE_TREATMENT +".Attributes=" +  this.getAttributes(CFSExportParams.TYPE_TREATMENT)
            + "&" + CFSExportParams.TYPE_HISTORY +".Attributes=" +  this.getAttributes(CFSExportParams.TYPE_HISTORY)
            + "&" + CFSExportParams.TYPE_ANNOTATION +".Attributes=" +  this.getAttributes(CFSExportParams.TYPE_ANNOTATION)
            for (var i in this.attsDOCS) {
                qs += "&" + CFSExportParams.TYPE_DOCUMENTS + "." + i + "=" + this.attsDOCS[i];
            }   
            return qs;
        }
