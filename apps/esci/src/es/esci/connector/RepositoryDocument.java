package es.esci.connector;

import java.util.HashMap;

public class RepositoryDocument {
    // the document uri / id
    private String id = null;
    
    // the document text
    private String text = null;
    
    // the metadata <fieldName, fieldValue>
    private HashMap<String, String> metadata = null;
    
    /**
     * Simple constructor
     */
    public RepositoryDocument() {
        
    }
    
    /**
     * @param id
     * @param text
     * @param metadata
     */
    public RepositoryDocument(String id, String text, HashMap<String, String> metadata) {
        this.id = id;
        this.text = text;
        this.metadata = metadata;
    }

    /**
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(String id) {
        this.id = id;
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
     * @return the metadata
     */
    public HashMap<String, String> getMetadata() {
        return metadata;
    }

    /**
     * @param metadata the metadata to set
     */
    public void setMetadata(HashMap<String, String> metadata) {
        this.metadata = metadata;
    }

}
