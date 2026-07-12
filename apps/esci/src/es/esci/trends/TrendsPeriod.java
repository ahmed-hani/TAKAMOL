/*
 * Created on 17 oct. 2012
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.trends;

import java.util.Map;

public class TrendsPeriod  extends TrendsCommon {
    private String start;
    private String end;

    private String gap;
    private int nbr;
    private String minus;
    
    public TrendsPeriod(Map<String, String[]> params) {
        gap = getParam(params, "trends.gap", "DAY");
        nbr = Integer.parseInt(getParam(params, "trends.nbr", "5"));
        minus = getParam(params, "trends.minus", "0");
        calcLimits();
    }
    
    public TrendsPeriod(String gap, int nbr, String minus) {
        this.gap = gap;
        this.nbr = nbr;
        this.minus = minus;
        calcLimits();
    }
    
    public void calcLimits() {
        int rs = 0;
        try {
            rs = Integer.parseInt(minus);
        }
        catch (Exception e) {
            rs = 0;
        }
        start = "NOW/" + gap + "-" + (nbr + rs) + gap;
        end = "NOW/" + gap + "-" + rs + gap;
    }

    /**
     * @return the gap
     */
    public String getGap() {
        return gap;
    }

    /**
     * @param gap the gap to set
     */
    public void setGap(String gap) {
        this.gap = gap;
    }

    /**
     * @return the nbr
     */
    public int getNbr() {
        return nbr;
    }

    /**
     * @param nbr the nbr to set
     */
    public void setNbr(int nbr) {
        this.nbr = nbr;
    }

    /**
     * @return the minus
     */
    public String getMinus() {
        return minus;
    }

    /**
     * @param minus the minus to set
     */
    public void setMinus(String minus) {
        this.minus = minus;
    }

    /**
     * @return the start
     */
    public String getStart() {
        return start;
    }

    /**
     * @return the end
     */
    public String getEnd() {
        return end;
    }

}
