package es.esci.admin;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class TableField {
    private String  name;

    private String  type;

    private String  label;

    private boolean indexed;

    private boolean stored;

    private boolean multivalued;

    private String  defaultValue;

    private boolean extractible;
    
    public TableField() {
        
    }
    
    public TableField(String name, String type, String label, boolean indexed, boolean stored, boolean multi) {
        this.name = name;
        this.type = type;
        this.label = label;
        this.indexed = indexed;
        this.stored = stored;
        this.multivalued = multi;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isIndexed() {
        return indexed;
    }

    public void setIndexed(boolean indexed) {
        this.indexed = indexed;
    }

    public boolean isStored() {
        return stored;
    }

    public void setStored(boolean stored) {
        this.stored = stored;
    }

    public boolean isMultivalued() {
        return multivalued;
    }

    public void setMultivalued(boolean multivalued) {
        this.multivalued = multivalued;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public boolean isExtractible() {
        return extractible;
    }

    public void setExtractible(boolean extractible) {
        this.extractible = extractible;
    }

}
