/*
 * Created on 7 mars 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.rest;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Message {

    private String type;
    private String text;
    private int value;
    
    public Message() {
        // TODO Auto-generated constructor stub
    }

    /**
     * @param type
     * @param text
     * @param value
     */
    public Message(String type, String text, int value) {
        super();
        this.type = type;
        this.text = text;
        this.value = value;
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

    /**
     * @return the text
     */
    public String getText() {
        return text;
    }

    /**
     * @param text the text to set
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * @return the value
     */
    public int getValue() {
        return value;
    }

    /**
     * @param value the value to set
     */
    public void setValue(int value) {
        this.value = value;
    }

    
}
