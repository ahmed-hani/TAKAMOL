package es.esci.connector;

import java.util.Date;

public class LogItem {
    public enum Operation {
        Add, Update, Delete
    }
    private Date date;
    private String docId;
    private Operation operation;
    
    /**
     * Simple constructor
     */
    public LogItem() {
        
    }
    
    /**
     * @param date
     * @param docId
     * @param operation
     */
    public LogItem(Date date, String docId, Operation operation) {
        super();
        this.date = date;
        this.docId = docId;
        this.operation = operation;
    }

    /**
     * @return the date
     */
    public Date getDate() {
        return date;
    }

    /**
     * @param date the date to set
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * @return the docId
     */
    public String getDocId() {
        return docId;
    }

    /**
     * @param docId the docId to set
     */
    public void setDocId(String docId) {
        this.docId = docId;
    }

    /**
     * @return the operation
     */
    public Operation getOperation() {
        return operation;
    }

    /**
     * @param operation the operation to set
     */
    public void setOperation(Operation operation) {
        this.operation = operation;
    }
    
}
