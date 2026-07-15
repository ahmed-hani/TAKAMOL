function initSlots() {
    var doc = XmlDocument.create();
    var xml = $F("Predicates");
    doc.loadXML(xml);
    
    var root = doc.firstChild;
    if (root) {
    var preds = root.getElementsByTagName("predicate");
    for (var i = 0; i < preds.length; i++) {
        var pred = preds[i];
        var predName = pred.getAttribute("name");
        if (predName == inPrefix + "_" + type) {
            var slots = pred.getElementsByTagName("slot");
            for (var j = 0; j < slots.length; j++) {
                var slotName = slots[j].getAttribute("name");
                var cb = $("inp-pred").down("input[name=" + slotName + "]" );
                cb.checked = true;
            }
        } else if (predName == outPrefix + "_" + type) {
            var slots = pred.getElementsByTagName("slot");
            if (slots.length > 2) {
                var rows = $("out-pred").rows;
                for (var j = 2; j < slots.length; j++) {
                    var slot = slots[j];
                    var slotName = slot.getAttribute("name");
                    var slotType = slot.text || slot.textContent;
                    var t = "String";
                    if (slotName == "java.lang.Integer") {
                        t = "Numeric";
                    } else if (slotName == "java.lang.Date") {
                        t = "Date";
                    }
                    var tr = rows[j + 1];
                    $(tr.cells[1]).down("input").value = slotName;
                    $(tr.cells[2]).down("select").value = t;
                }
            }
            
        }
    }  
    }  
}

function saveBase() {
    var slots = [];
    $("inp-pred").select("input[type=checkbox]").each(function(cb) {
        if (cb.checked) {
            slots.push(cb);
        }
    })
    if (slots.length == 0) {
        alert("Veuillez sélectionner un ou plusieurs champs");
    } else {
        var xml = buildXML(slots);
        $("Predicates").value = xml;
        $("save").submit();        
    }
}

function buildXML(slots) {
    var a = [];
    a.push('<predicates>');
    a.push('  <predicate type="normal" name="' + inPrefix + '_' + type +  '">');
    a.push('    <key>es-' + inPrefix + '_' + type + '</key>');
    a.push('    <slots>');
    slots.each(function (cb) {
        var tdName = cb.up("td").next();
        var slotName = tdName.getAttribute("csName");
        var tdType = tdName.next();
        var t = tdType.innerHTML;
        var slotType = calcType(t);
        a.push('<slot name="' + slotName + '">' + slotType + '</slot>');
    })
    a.push('    </slots>');
    a.push('  </predicate>');
    
    var out = [];
    $("out-pred").select("input").each(function (tb) {
        if (!tb.value.blank()) {
            out.push(tb);
        }
    })
    
    a.push('  <predicate type="normal" name="' + outPrefix + '_' + type +  '">');
    a.push('    <key>es-' + outPrefix + '_' + type + '</key>');
    a.push('    <slots>');
    a.push('<slot name="CORBEILLE_ID">java.lang.String</slot>');
    out.each(function(tb) {
        var slotName = tb.value;
        var t = tb.up("tr").down("select").value;
        var slotType = calcType(t);
        a.push('<slot name="' + slotName + '">' + slotType + '</slot>');
    })
    a.push('    </slots>');
    a.push('  </predicate>');
    
    a.push('</predicates>');
    return a.join("\n");
}

function calcType(t) {
    var slotType = "java.lang.String";
    if (t == "Numeric") {
        slotType = "java.lang.Integer";
    } else if (t == "Date") {
        slotType = "java.util.Date";
    }
    return slotType;
}
