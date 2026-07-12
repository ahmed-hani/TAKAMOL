package ects.cls.bo.workflow_management.v2;

public enum ConnectionType {
    DENY("deny"),
    ACCEPT("accept"),
    SEND("send");
    
    private final String value;
    
    private ConnectionType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
}
