package es.cls.core.mig;

import java.util.StringTokenizer;
import java.util.Vector;


/**
 * </br>$Date: 2015/08/27 13:26:10 $
 * </br>$Revision: 1.2 $
 */
public class ServiceVersion implements Comparable<ServiceVersion> {



    private Integer                      maj, min, modif;

    /**
     * Constructor
     * 
     * @param maj
     * @param min
     * @param modif
     */
    public ServiceVersion(int maj, int min, int modif) {

        this.maj = maj;
        this.min = min;
        this.modif = modif;
    }

    /**
     * Constructor
     * 
     * @param version
     * @throws MigrationException
     */
    public ServiceVersion(String version) throws MigrationException {
System.out.print("\n\n version: "+version+"\n\n");
if(version.equals("Zone")){
	version="5.2.7";
}
        StringTokenizer st = new StringTokenizer(version, ".");
        maj = min = modif = null;
        if (st.hasMoreTokens()) {
            maj = new Integer(st.nextToken());
            if (st.hasMoreTokens()) {
                min = new Integer(st.nextToken());
                if (st.hasMoreTokens()) {
                    modif = new Integer(st.nextToken());
                }
                else {
                    modif = 0;
                }
            }
            else {
                min = 0;
                modif = 0;
            }
        }

        if (maj == null || min == null || modif == null) {
            throw new MigrationException(
                    MigrationException.ERR_INVALIDVERSION,
                    new Object[] { version });
        }
    }

    /**
     * @return maj of service version
     */
    public Integer getMaj() {
        return maj;
    }

    /**
     * @return min of service version
     */
    public Integer getMin() {
        return min;
    }

    /**
     * @return modif of service version
     */
    public Integer getModif() {
        return modif;
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    public String toString() {
        return maj + "." + min + "." + modif;
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     */
    public int compareTo(ServiceVersion o) {
        int comp;
        if (maj.equals(o.maj)) {
            if (min.equals(o.min)) {
                comp = modif.compareTo(o.modif);
            }
            else {
                comp = min.compareTo(o.min);
            }
        }
        else {
            comp = maj.compareTo(o.maj);
        }
        return comp;
    }

    /**
     * Check if a version is contained in a vector of versions
     * 
     * @param vectVersions
     * @return true if version contained in vector
     */
    public boolean containsIn(Vector<ServiceVersion> vectVersions) {
        boolean contain = false;
        for (int i = 0; i < vectVersions.size(); i++) {
            ServiceVersion version = vectVersions.get(i);
            if (maj.equals(version.maj)) {
                if (min.equals(version.min)) {
                    if (modif.equals(version.modif)) {
                        contain = true;
                    }
                }
            }
        }
        return contain;
    }
}
