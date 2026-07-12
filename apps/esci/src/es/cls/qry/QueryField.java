/*
 * Created on 10 mars 2014
 *
 */
package es.cls.qry;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class QueryField {
    
    private String name;
    private String label;
    private String type;

    public QueryField() {
    }

    /**
     * @param name
     * @param label
     * @param type
     */
    public QueryField(String name, String label, String type) {
        super();
        this.name = name;
        this.label = label;
        this.type = type;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * @param label the label to set
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * @return the type
     */
    public String getType() {
        return type;
    }

    /**
     * @param type the type to set
     */
    public void setType(String type) {
        this.type = type;
    }
    

}
