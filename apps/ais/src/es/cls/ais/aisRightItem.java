/*
 * Created on 27 nov. 2004
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais;

public class aisRightItem {

    String         user      = null;

    String         role      = null;

    String         rightName = null;

    private String value     = null;

    public aisRightItem(String user, String role, String rightName, boolean value) {
        this.user = user;
        this.role = role;
        this.rightName = rightName;
        if (value)
            this.value = "true";
        else
            this.value = "false";
    }

    public String getUser() {
        return user;
    }

    public String getRole() {
        return role;
    }

    public String getRightName() {
        return rightName;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setRightName(String rightName) {
        this.rightName = rightName;
    }

    public String getValue() {
        return value;
    }

    public static void main(String[] args) {
    }
}
